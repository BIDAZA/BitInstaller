package dev.bitinstaller.app

import android.content.Context
import android.content.Intent
import dev.bitinstaller.app.shizuku.PrivilegedBackend
import dev.bitinstaller.app.shizuku.ShizukuAccessStatus
import dev.bitinstaller.app.shizuku.ShizukuMonetizationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SHIZUKU_PACKAGE_NAME = "moe.shizuku.privileged.api"

internal fun openShizukuApp(
    context: Context,
    onError: (String?) -> Unit,
) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE_NAME)
    if (launchIntent == null) {
        onError("Shizuku app is not installed")
        return
    }
    context.startActivity(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

internal fun handleDashboardPrimaryAction(
    context: Context,
    deps: AppFlowDeps,
) {
    val snapshot = deps.appState.snapshot
    when (snapshot.status) {
        ShizukuAccessStatus.READY -> {
            if (snapshot.backend == PrivilegedBackend.ROOT) {
                deps.coroutineScope.launchRootAccessRequest(
                    repository = deps.repository,
                    appState = deps.appState,
                )
            } else {
                openShizukuApp(
                    context = context,
                    onError = { error -> deps.appState.showBusyNotice(error ?: "Could not open Shizuku") },
                )
            }
        }

        ShizukuAccessStatus.PERMISSION_REQUIRED -> {
            if (snapshot.backend == PrivilegedBackend.ROOT) {
                deps.coroutineScope.launchRootAccessRequest(
                    repository = deps.repository,
                    appState = deps.appState,
                )
            } else {
                requestShizukuPermission(
                    onError = { error ->
                        deps.appState.showBusyNotice(error ?: "Could not request Shizuku permission")
                    },
                )
            }
        }

        ShizukuAccessStatus.UNAVAILABLE -> {
            deps.coroutineScope.launchRootAccessRequest(
                repository = deps.repository,
                appState = deps.appState,
            )
        }
    }
}

internal fun handleDashboardSecondaryAction(
    context: Context,
    deps: AppFlowDeps,
) {
    val snapshot = deps.appState.snapshot
    if (snapshot.status == ShizukuAccessStatus.PERMISSION_REQUIRED && snapshot.backend == PrivilegedBackend.SHIZUKU) {
        deps.coroutineScope.launchRootAccessRequest(
            repository = deps.repository,
            appState = deps.appState,
        )
        return
    }
    openShizukuApp(
        context = context,
        onError = { error -> deps.appState.showBusyNotice(error ?: "Could not open Shizuku") },
    )
}

private fun CoroutineScope.launchRootAccessRequest(
    repository: ShizukuMonetizationRepository,
    appState: BitInstallerAppState,
) {
    launch {
        val updated = withContext(Dispatchers.IO) { repository.requestRootAccess() }
        appState.snapshot = updated
        val message =
            when {
                updated.status == ShizukuAccessStatus.READY && updated.backend == PrivilegedBackend.ROOT -> {
                    "Root access granted (uid 0)"
                }

                updated.rootBinaryAvailable -> {
                    "Approve BitInstaller in Magisk or your superuser manager"
                }

                else -> {
                    "No root access detected. Grant root in Magisk/KernelSU or open Shizuku."
                }
            }
        appState.showBusyNotice(message)
    }
}
