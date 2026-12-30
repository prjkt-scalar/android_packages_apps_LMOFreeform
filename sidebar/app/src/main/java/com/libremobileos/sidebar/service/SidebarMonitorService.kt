/*
 * SPDX-FileCopyrightText: DerpFest AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.sidebar.service

import android.app.ActivityTaskManager
import android.app.Service
import android.app.TaskStackListener
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.content.edit
import com.libremobileos.sidebar.app.SidebarApplication
import com.libremobileos.sidebar.ui.sidebar.SidebarPerAppConfigFragment
import com.libremobileos.sidebar.utils.ForegroundAppDetector
import com.libremobileos.sidebar.utils.Logger

/**
 * Service that monitors foreground apps and automatically enables/disables sidebar
 * based on per-app configuration
 */
class SidebarMonitorService : Service() {
    private val logger = Logger("SidebarMonitorService")
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = Runnable { updateForegroundApp() }
    private val sharedPrefs by lazy {
        applicationContext.getSharedPreferences(SidebarApplication.CONFIG, Context.MODE_PRIVATE)
    }

    private val taskStackListener = object : TaskStackListener() {
        override fun onTaskStackChanged() {
            handler.removeCallbacks(updateRunnable)
            handler.post(updateRunnable)
        }
    }

    override fun onCreate() {
        super.onCreate()
        logger.d("onCreate")
        ActivityTaskManager.getService().registerTaskStackListener(taskStackListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        logger.d("onStartCommand")
        updateForegroundApp()
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        logger.d("onDestroy")
        ActivityTaskManager.getService().unregisterTaskStackListener(taskStackListener)
        handler.removeCallbacks(updateRunnable)
        setAutoEnabled(false)
    }

    private fun updateForegroundApp() {
        val foregroundPackage = ForegroundAppDetector.getForegroundPackageName(this) ?: return
        val autoApps = sharedPrefs.getStringSet(SidebarPerAppConfigFragment.PREF_AUTO_APPS, null)
        logger.d("Foreground app: $foregroundPackage")
        setAutoEnabled(autoApps?.contains(foregroundPackage) == true)
    }

    private fun setAutoEnabled(enabled: Boolean) {
        if (sharedPrefs.getBoolean(KEY_AUTO_ENABLED_TEMP, false) != enabled) {
            sharedPrefs.edit { putBoolean(KEY_AUTO_ENABLED_TEMP, enabled) }
        }
    }

    companion object {
        const val KEY_AUTO_ENABLE_SELECTED_APPS = "sidebar_auto_enable_selected_apps"
        const val KEY_AUTO_ENABLED_TEMP = "sidebar_auto_enabled_temp"
    }
}
