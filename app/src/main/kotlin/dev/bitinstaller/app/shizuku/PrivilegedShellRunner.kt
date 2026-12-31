package dev.bitinstaller.app.shizuku

import android.content.pm.PackageManager
import dev.bitinstaller.app.targets.PatchTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.io.IOException
import java.util.concurrent.CompletableFuture

private const val ROOT_UID = 0

internal data class ShellResult(
    val exitCode: Int,
    val output: String,
    val error: String,
) {
    val isSuccess: Boolean = exitCode == 0

    fun errorSummary(): String =
        error.trim().ifEmpty {
            "exit $exitCode"
        }
}

internal data class ShellBytesResult(
    val exitCode: Int,
    val output: ByteArray,
    val error: String,
) {
    val isSuccess: Boolean = exitCode == 0

    fun errorSummary(): String =
        error.trim().ifEmpty {
            "exit $exitCode"
        }
}

internal fun resolvePrivilegedStatus(
    rootExecutor: RootShellExecutor,
    shizukuStatusProvider: () -> ShizukuSnapshot,
    forceRootRetry: Boolean,
): ShizukuSnapshot {
    val rootBinaryAvailable = rootExecutor.hasSuBinary()
    val shouldProbeRoot = forceRootRetry || rootBinaryAvailable
    val rootGranted = if (shouldProbeRoot) rootExecutor.ensureProbed(forceRetry = forceRootRetry) else false
    val shizukuSnapshot = shizukuStatusProvider()
    val shizukuAvailable = shizukuSnapshot.status != ShizukuAccessStatus.UNAVAILABLE

    return when {
        rootGranted -> {
            ShizukuSnapshot(
                status = ShizukuAccessStatus.READY,
                uid = ROOT_UID,
                backend = PrivilegedBackend.ROOT,
                rootBinaryAvailable = true,
                shizukuAvailable = shizukuAvailable,
            )
        }

        shizukuSnapshot.status == ShizukuAccessStatus.READY -> {
            shizukuSnapshot.copy(
                backend = PrivilegedBackend.SHIZUKU,
                rootBinaryAvailable = rootBinaryAvailable,
                shizukuAvailable = true,
            )
        }

        rootBinaryAvailable -> {
            ShizukuSnapshot(
                status = ShizukuAccessStatus.PERMISSION_REQUIRED,
                uid = null,
                backend = PrivilegedBackend.ROOT,
                rootBinaryAvailable = true,
                shizukuAvailable = shizukuAvailable,
            )
        }

        shizukuSnapshot.status == ShizukuAccessStatus.PERMISSION_REQUIRED -> {
            shizukuSnapshot.copy(
                backend = PrivilegedBackend.SHIZUKU,
                rootBinaryAvailable = false,
                shizukuAvailable = true,
            )
        }

        else -> {
            ShizukuSnapshot(
                status = ShizukuAccessStatus.UNAVAILABLE,
                uid = null,
                backend = PrivilegedBackend.NONE,
                rootBinaryAvailable = false,
                shizukuAvailable = false,
            )
        }
    }
}

internal fun probeShizukuStatus(): ShizukuSnapshot {
    if (!isBinderAlive()) {
        return ShizukuSnapshot(status = ShizukuAccessStatus.UNAVAILABLE, uid = null)
    }

    val hasPermission =
        runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
            .getOrDefault(false)

    return if (hasPermission) {
        ShizukuSnapshot(
            status = ShizukuAccessStatus.READY,
            uid = runCatching { Shizuku.getUid() }.getOrNull(),
            backend = PrivilegedBackend.SHIZUKU,
            shizukuAvailable = true,
        )
    } else {
        ShizukuSnapshot(
            status = ShizukuAccessStatus.PERMISSION_REQUIRED,
            uid = null,
            backend = PrivilegedBackend.SHIZUKU,
            shizukuAvailable = true,
        )
    }
}

internal fun startPrivilegedProcess(
    backend: PrivilegedBackend,
    rootExecutor: RootShellExecutor,
    command: String,
): Process =
    when (backend) {
        PrivilegedBackend.ROOT -> rootExecutor.startProcess(command)
        PrivilegedBackend.SHIZUKU -> newShizukuShellProcess(command)
        PrivilegedBackend.NONE -> error("No privileged backend is active")
    }

internal suspend fun runProcessText(
    processFactory: () -> Process,
    stdin: String? = null,
): ShellResult =
    withContext(Dispatchers.IO) {
        val process = processFactory()
        try {
            if (stdin == null) {
                process.outputStream.close()
            } else {
                process.outputStream.bufferedWriter().use { writer ->
                    writer.write(stdin)
                }
            }

            val errorFuture =
                CompletableFuture.supplyAsync {
                    process.errorStream.bufferedReader().readText()
                }
            val output = process.inputStream.bufferedReader().readText()
            val error = errorFuture.get()
            ShellResult(exitCode = process.waitFor(), output = output, error = error)
        } finally {
            process.destroy()
        }
    }

internal suspend fun runProcessBytes(
    processFactory: () -> Process,
    stdin: ByteArray? = null,
): ShellBytesResult =
    withContext(Dispatchers.IO) {
        val process = processFactory()
        try {
            if (stdin == null) {
                process.outputStream.close()
            } else {
                process.outputStream.use { output -> output.write(stdin) }
            }

            val errorFuture =
                CompletableFuture.supplyAsync {
                    process.errorStream.bufferedReader().readText()
                }
            val output = process.inputStream.readBytes()
            val error = errorFuture.get()
            ShellBytesResult(exitCode = process.waitFor(), output = output, error = error)
        } finally {
            process.destroy()
        }
    }

internal fun liveDictionaryStateCommand(target: PatchTarget): String =
    buildString {
        append("if [ -d ${shellQuote(target.liveDictionaryPath)} ]; then printf directory; ")
        append("elif [ -e ${shellQuote(target.liveDictionaryPath)} ]; then printf not_directory; ")
        append("else printf missing; fi")
    }

internal fun replaceLiveDictionaryCommand(
    target: PatchTarget,
    backupPath: String,
): String =
    buildString {
        append("if [ -d ${shellQuote(target.liveDictionaryPath)} ]; then printf ready; ")
        append("elif [ -e ${shellQuote(target.liveDictionaryPath)} ]; then ")
        append("rm -rf ${shellQuote(backupPath)} && ")
        append("mv -f ${shellQuote(target.liveDictionaryPath)} ${shellQuote(backupPath)} && ")
        append("mkdir -p ${shellQuote(target.liveDictionaryPath)} && printf replaced; ")
        append("else mkdir -p ${shellQuote(target.liveDictionaryPath)} && printf created; fi")
    }

internal fun requireLiveDictionaryPresent(
    target: PatchTarget,
    state: LiveDictionaryState,
) {
    val failureMessage =
        when (state.status) {
            LiveDictionaryStatus.DIRECTORY -> {
                null
            }

            LiveDictionaryStatus.NOT_DIRECTORY -> {
                buildString {
                    append("${target.displayName} LiveDictionary exists but is not a folder. ")
                    append("Fix LiveDictionary before saving, ")
                    append("or ${target.displayName} can reset MonetizationVars back to defaults.")
                }
            }

            LiveDictionaryStatus.MISSING -> {
                buildString {
                    append("${target.displayName} LiveDictionary folder is missing. ")
                    append("Open ${target.displayName} once and make sure ")
                    append("LiveDictionary exists before patching, or MonetizationVars can reset to defaults.")
                }
            }
        }

    if (failureMessage != null) {
        throw IOException(failureMessage)
    }
}

internal fun shellQuote(value: String): String = "'${value.replace("'", "'\"'\"'")}'"

private fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

/**
 * Launch a shell via Shizuku's internal `newProcess` method.
 *
 * The public Shizuku API does not expose a stable process-creation method;
 * `Shizuku.newProcess` is `@hide`. We use reflection to reach it when running
 * through the Shizuku backend.
 */
private fun newShizukuShellProcess(command: String): ShizukuRemoteProcess {
    val newProcess =
        Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java,
        )
    newProcess.isAccessible = true
    return newProcess.invoke(null, arrayOf("sh", "-c", command), null, null) as ShizukuRemoteProcess
}
