package dev.bitinstaller.app.shizuku

import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

private const val ROOT_PROBE_TIMEOUT_SECONDS = 15L
private const val ROOT_UID_TOKEN = "uid=0"
private const val PATH_ENV_VAR = "PATH"

private val STANDARD_SU_PATHS: List<String> =
    listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/vendor/bin/su",
        "/debug_ramdisk/su",
        "/data/adb/ksu/bin/su",
        "/data/adb/ap/bin/su",
    )

private val MOUNT_MASTER_SU_PREFIX: List<String> = listOf("su", "--mount-master")
private val LEGACY_SU_PREFIX: List<String> = listOf("su")

internal data class RootProbeResult(
    val granted: Boolean,
    val suPrefix: List<String>,
)

/**
 * Direct root (`su`) backend for Magisk, KernelSU, APatch, and compatible superuser managers.
 *
 * Probing tries `su --mount-master -c id` first so Android 12+ FUSE mounts under
 * `/storage/emulated/0/Android/data` resolve in the global mount namespace, then falls
 * back to plain `su -c id` for older `su` implementations.
 */
internal class RootShellExecutor(
    private val probeRunner: (List<String>, String) -> RootCommandResult = ::runRootProbeCommand,
    private val suBinaryDetector: () -> Boolean = ::detectSuBinary,
) {
    @Volatile
    private var cachedPrefix: List<String>? = null

    @Volatile
    private var probeAttempted: Boolean = false

    @Volatile
    private var granted: Boolean = false

    fun hasSuBinary(): Boolean = suBinaryDetector()

    fun isGranted(): Boolean = granted

    fun ensureProbed(forceRetry: Boolean = false): Boolean {
        if (forceRetry || !probeAttempted) {
            synchronized(this) {
                if (forceRetry || !probeAttempted) {
                    val result = probeRootAccess()
                    granted = result.granted
                    cachedPrefix = if (result.granted) result.suPrefix else null
                    probeAttempted = true
                }
            }
        }
        return granted
    }

    fun startProcess(command: String): Process {
        val prefix = cachedPrefix ?: MOUNT_MASTER_SU_PREFIX
        return ProcessBuilder(prefix + listOf("-c", command)).start()
    }

    private fun probeRootAccess(): RootProbeResult {
        val mountMaster = probeRunner(MOUNT_MASTER_SU_PREFIX, "id")
        return if (mountMaster.isRootSuccess) {
            RootProbeResult(granted = true, suPrefix = MOUNT_MASTER_SU_PREFIX)
        } else {
            val legacy = probeRunner(LEGACY_SU_PREFIX, "id")
            RootProbeResult(
                granted = legacy.isRootSuccess,
                suPrefix = if (legacy.isRootSuccess) LEGACY_SU_PREFIX else MOUNT_MASTER_SU_PREFIX,
            )
        }
    }
}

internal data class RootCommandResult(
    val exitCode: Int,
    val output: String,
) {
    val isRootSuccess: Boolean
        get() = exitCode == 0 && output.contains(ROOT_UID_TOKEN)
}

internal fun detectSuBinary(): Boolean {
    if (STANDARD_SU_PATHS.any { path -> File(path).exists() }) {
        return true
    }
    val envPath = System.getenv(PATH_ENV_VAR).orEmpty()
    return envPath
        .split(File.pathSeparatorChar)
        .asSequence()
        .filter { it.isNotBlank() }
        .any { dir -> File(dir, "su").exists() }
}

private fun runRootProbeCommand(
    suPrefix: List<String>,
    command: String,
): RootCommandResult =
    runCatching {
        val process = ProcessBuilder(suPrefix + listOf("-c", command)).start()
        try {
            process.outputStream.close()
            val errorDrain =
                CompletableFuture.supplyAsync {
                    runCatching { process.errorStream.bufferedReader().readText() }.getOrDefault("")
                }
            val outputFuture =
                CompletableFuture.supplyAsync {
                    runCatching { process.inputStream.bufferedReader().readText() }.getOrDefault("")
                }
            val finished = process.waitFor(ROOT_PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return@runCatching RootCommandResult(exitCode = -1, output = "")
            }
            val output = outputFuture.get(1L, TimeUnit.SECONDS)
            runCatching { errorDrain.get(1L, TimeUnit.SECONDS) }
            RootCommandResult(exitCode = process.exitValue(), output = output)
        } finally {
            process.destroy()
        }
    }.getOrDefault(RootCommandResult(exitCode = -1, output = ""))
