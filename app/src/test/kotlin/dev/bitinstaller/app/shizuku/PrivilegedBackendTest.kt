package dev.bitinstaller.app.shizuku

import dev.bitinstaller.app.targets.ALL_TARGETS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivilegedBackendTest {
    @Test
    fun rootGrantedWorksWithoutShizuku() {
        val calls = mutableListOf<List<String>>()
        val executor =
            RootShellExecutor(
                probeRunner = { prefix, _ ->
                    calls += prefix
                    RootCommandResult(exitCode = 0, output = "uid=0(root) gid=0(root)")
                },
                suBinaryDetector = { true },
            )
        val repository =
            ShizukuMonetizationRepository(
                rootExecutor = executor,
                shizukuStatusProvider = { ShizukuSnapshot(ShizukuAccessStatus.UNAVAILABLE, null) },
            )

        val snapshot = repository.checkStatus()

        assertEquals(ShizukuAccessStatus.READY, snapshot.status)
        assertEquals(PrivilegedBackend.ROOT, snapshot.backend)
        assertEquals(0, snapshot.uid)
        assertTrue(snapshot.rootBinaryAvailable)
        assertFalse(snapshot.shizukuAvailable)
        assertEquals(listOf(listOf("su", "--mount-master")), calls)
    }

    @Test
    fun rootFallsBackToLegacySuWhenMountMasterFails() {
        val calls = mutableListOf<List<String>>()
        val executor =
            RootShellExecutor(
                probeRunner = { prefix, _ ->
                    calls += prefix
                    if (prefix.contains("--mount-master")) {
                        RootCommandResult(exitCode = 1, output = "")
                    } else {
                        RootCommandResult(exitCode = 0, output = "uid=0(root)")
                    }
                },
                suBinaryDetector = { true },
            )
        val repository =
            ShizukuMonetizationRepository(
                rootExecutor = executor,
                shizukuStatusProvider = { ShizukuSnapshot(ShizukuAccessStatus.UNAVAILABLE, null) },
            )

        val snapshot = repository.checkStatus()

        assertEquals(ShizukuAccessStatus.READY, snapshot.status)
        assertEquals(PrivilegedBackend.ROOT, snapshot.backend)
        assertEquals(listOf(listOf("su", "--mount-master"), listOf("su")), calls)
    }

    @Test
    fun deniedRootCachesProbeAndAllowsExplicitRetry() {
        var grantNow = false
        var probeCount = 0
        val executor =
            RootShellExecutor(
                probeRunner = { _, _ ->
                    probeCount++
                    if (grantNow) {
                        RootCommandResult(exitCode = 0, output = "uid=0(root)")
                    } else {
                        RootCommandResult(exitCode = 1, output = "")
                    }
                },
                suBinaryDetector = { true },
            )
        val repository =
            ShizukuMonetizationRepository(
                rootExecutor = executor,
                shizukuStatusProvider = { ShizukuSnapshot(ShizukuAccessStatus.UNAVAILABLE, null) },
            )

        val first = repository.checkStatus()
        val second = repository.checkStatus()
        assertEquals(ShizukuAccessStatus.PERMISSION_REQUIRED, first.status)
        assertEquals(PrivilegedBackend.ROOT, first.backend)
        assertEquals(ShizukuAccessStatus.PERMISSION_REQUIRED, second.status)
        assertEquals(2, probeCount)

        grantNow = true
        val retried = repository.requestRootAccess()
        assertEquals(ShizukuAccessStatus.READY, retried.status)
        assertEquals(PrivilegedBackend.ROOT, retried.backend)
    }

    @Test
    fun nonRootedDeviceDelegatesToShizukuWithoutRunningSu() {
        var suCalled = false
        val executor =
            RootShellExecutor(
                probeRunner = { _, _ ->
                    suCalled = true
                    RootCommandResult(exitCode = 1, output = "")
                },
                suBinaryDetector = { false },
            )
        val repository =
            ShizukuMonetizationRepository(
                rootExecutor = executor,
                shizukuStatusProvider = {
                    ShizukuSnapshot(
                        status = ShizukuAccessStatus.READY,
                        uid = 2000,
                        backend = PrivilegedBackend.SHIZUKU,
                        shizukuAvailable = true,
                    )
                },
            )

        val snapshot = repository.checkStatus()

        assertFalse(suCalled)
        assertEquals(ShizukuAccessStatus.READY, snapshot.status)
        assertEquals(PrivilegedBackend.SHIZUKU, snapshot.backend)
        assertEquals(2000, snapshot.uid)
    }

    @Test
    fun allTargetsHaveDistinctRealLogos() {
        val logoIds = ALL_TARGETS.map { it.iconResId }
        assertEquals(ALL_TARGETS.size, logoIds.distinct().size)
        assertTrue(logoIds.all { it != 0 })
    }
}
