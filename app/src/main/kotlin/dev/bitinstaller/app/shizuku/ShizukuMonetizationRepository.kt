package dev.bitinstaller.app.shizuku

import android.util.Log
import dev.bitinstaller.app.targets.PatchTarget
import java.io.IOException

private const val TAG = "PrivilegedRepo"

enum class PrivilegedBackend {
    NONE,
    ROOT,
    SHIZUKU,
}

enum class ShizukuAccessStatus {
    UNAVAILABLE,
    PERMISSION_REQUIRED,
    READY,
}

data class ShizukuSnapshot(
    val status: ShizukuAccessStatus,
    val uid: Int?,
    val backend: PrivilegedBackend = PrivilegedBackend.NONE,
    val rootBinaryAvailable: Boolean = false,
    val shizukuAvailable: Boolean = false,
)

data class MonetizationVarsFile(
    val path: String,
    val content: String,
)

data class MonetizationVarsWriteResult(
    val path: String,
    val backupPath: String,
)

data class LifeSaveFile(
    val path: String,
    val sizeBytes: Long,
)

data class LifeSaveWriteResult(
    val path: String,
    val backupPath: String,
)

enum class LiveDictionaryStatus {
    DIRECTORY,
    MISSING,
    NOT_DIRECTORY,
}

data class LiveDictionaryState(
    val status: LiveDictionaryStatus,
)

class ShizukuMonetizationRepository internal constructor(
    private val rootExecutor: RootShellExecutor = RootShellExecutor(),
    private val shizukuStatusProvider: () -> ShizukuSnapshot = ::probeShizukuStatus,
) {
    constructor() : this(
        rootExecutor = RootShellExecutor(),
        shizukuStatusProvider = ::probeShizukuStatus,
    )

    /**
     * Probe available privileged backends, preferring direct root (`su` via Magisk/KernelSU/APatch)
     * when granted, and falling back to Shizuku on non-rooted devices.
     */
    fun checkStatus(): ShizukuSnapshot =
        resolvePrivilegedStatus(
            rootExecutor = rootExecutor,
            shizukuStatusProvider = shizukuStatusProvider,
            forceRootRetry = false,
        )

    /**
     * Explicitly request or re-probe root (`su`) access, triggering the Magisk or superuser dialog
     * if approval has not been granted yet.
     */
    fun requestRootAccess(): ShizukuSnapshot =
        resolvePrivilegedStatus(
            rootExecutor = rootExecutor,
            shizukuStatusProvider = shizukuStatusProvider,
            forceRootRetry = true,
        )

    internal suspend fun runPrivilegedShellBytes(
        command: String,
        stdin: ByteArray? = null,
    ): ShellBytesResult {
        val backend = checkStatus().requireActiveBackend()
        return runProcessBytes(
            processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
            stdin = stdin,
        )
    }

    suspend fun readMonetizationVars(target: PatchTarget): MonetizationVarsFile {
        val backend = checkStatus().requireActiveBackend()
        requireLiveDictionaryPresent(target = target, state = liveDictionaryState(target))

        val path = target.monetizationVarsPath
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, "cat ${shellQuote(path)}") },
            )
        if (result.isSuccess) {
            return MonetizationVarsFile(path = path, content = result.output)
        }

        throw IOException(
            buildString {
                append("Could not read ${target.displayName} MonetizationVars. ")
                append("Open ${target.displayName} once, then ensure Root or Shizuku can access Android/data. ")
                append("$path: ${result.errorSummary()}")
            },
        )
    }

    suspend fun writeMonetizationVars(
        path: String,
        content: String,
    ): MonetizationVarsWriteResult {
        val backend = checkStatus().requireActiveBackend()
        val backupPath = "$path.bitinstaller.bak"
        val command = "cp -f ${shellQuote(path)} ${shellQuote(backupPath)} && cat > ${shellQuote(path)}"
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
                stdin = content,
            )
        if (!result.isSuccess) {
            throw IOException("Could not write MonetizationVars: ${result.errorSummary()}")
        }

        return MonetizationVarsWriteResult(path = path, backupPath = backupPath)
    }

    suspend fun liveDictionaryState(target: PatchTarget): LiveDictionaryState {
        val backend = checkStatus().requireActiveBackend()
        val command = liveDictionaryStateCommand(target)
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
            )
        if (!result.isSuccess) {
            throw IOException("Could not check ${target.displayName} LiveDictionary: ${result.errorSummary()}")
        }

        val status =
            when (result.output.trim()) {
                "directory" -> LiveDictionaryStatus.DIRECTORY
                "not_directory" -> LiveDictionaryStatus.NOT_DIRECTORY
                else -> LiveDictionaryStatus.MISSING
            }

        return LiveDictionaryState(status = status)
    }

    suspend fun replaceLiveDictionary(target: PatchTarget) {
        val backend = checkStatus().requireActiveBackend()
        val backupPath = "${target.liveDictionaryPath}.bitinstaller.bak"
        val command = replaceLiveDictionaryCommand(target, backupPath)
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
            )
        if (!result.isSuccess) {
            throw IOException("Could not prepare ${target.displayName} LiveDictionary: ${result.errorSummary()}")
        }
    }

    /**
     * Read the BitInstaller patch manifest from the target app's external storage.
     * Returns null (with a warning log) if the manifest does not exist or is unreadable.
     */
    suspend fun readManifest(target: PatchTarget): String? {
        val backend = checkStatus().requireActiveBackend()
        val command = "cat ${shellQuote(target.manifestPath)}"
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
            )
        if (!result.isSuccess) {
            Log.w(TAG, "Manifest unreadable for ${target.packageName}: ${result.errorSummary()}")
        }
        return if (result.isSuccess) result.output else null
    }

    suspend fun writeManifest(
        target: PatchTarget,
        content: String,
    ) {
        val backend = checkStatus().requireActiveBackend()
        val command = "cat > ${shellQuote(target.manifestPath)}"
        val result =
            runProcessText(
                processFactory = { startPrivilegedProcess(backend, rootExecutor, command) },
                stdin = content,
            )
        if (!result.isSuccess) {
            throw IOException("Could not write manifest: ${result.errorSummary()}")
        }
    }
}

private fun ShizukuSnapshot.requireActiveBackend(): PrivilegedBackend {
    check(status == ShizukuAccessStatus.READY && backend != PrivilegedBackend.NONE) {
        "Root or Shizuku is not ready. Current status: ${status.name.lowercase()}"
    }
    return backend
}
