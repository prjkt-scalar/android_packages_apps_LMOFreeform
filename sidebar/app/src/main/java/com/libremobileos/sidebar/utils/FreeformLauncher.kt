/*
 * SPDX-FileCopyrightText: The Scalar Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.sidebar.utils

import android.content.Context
import android.os.ServiceManager
import com.libremobileos.freeform.ILMOFreeformUIService
import com.libremobileos.sidebar.bean.AppInfo
import kotlin.math.roundToInt

object FreeformLauncher {
    private const val SERVICE_NAME = "lmo_freeform"
    private val logger = Logger("FreeformLauncher")

    fun start(context: Context, appInfo: AppInfo) {
        // The window sizes itself from the display, only the density is used.
        val metrics = context.resources.displayMetrics
        runCatching {
            ILMOFreeformUIService.Stub.asInterface(
                ServiceManager.getServiceOrThrow(SERVICE_NAME)
            ).startAppInFreeform(
                appInfo.packageName,
                appInfo.activityName,
                appInfo.userId,
                -1,
                null,
                (metrics.widthPixels * 0.7f).roundToInt(),
                (metrics.heightPixels * 0.4f).roundToInt(),
                metrics.densityDpi
            )
        }.onFailure { e ->
            logger.e("failed to start ${appInfo.packageName}: ", e)
        }
    }
}
