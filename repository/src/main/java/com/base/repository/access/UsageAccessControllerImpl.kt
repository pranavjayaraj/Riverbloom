package com.base.repository.access

import android.app.AppOpsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.base.model.domain.UsageAccessController
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Probes the PACKAGE_USAGE_STATS special access via [AppOpsManager]. This is not a runtime
 * permission — the user grants it in system Settings (ACTION_USAGE_ACCESS_SETTINGS), so the UI
 * re-checks this on resume after sending them there.
 */
@Singleton
class UsageAccessControllerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : UsageAccessController {

    override fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
