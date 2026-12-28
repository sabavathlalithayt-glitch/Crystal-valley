package com.example.data

import android.content.Context

object ControlPrefs {
    private const val PREFS_NAME = "crystal_valley_prefs"
    private const val KEY_CONTROL_MODE = "control_mode"

    const val MODE_BUTTONS = "buttons"
    const val MODE_STEERING = "steering"

    fun getControlMode(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return when (prefs.getString(KEY_CONTROL_MODE, MODE_BUTTONS)) {
            MODE_STEERING -> MODE_STEERING
            else -> MODE_BUTTONS
        }
    }

    fun setControlMode(context: Context, mode: String) {
        val safe = if (mode == MODE_STEERING) MODE_STEERING else MODE_BUTTONS
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CONTROL_MODE, safe).apply()
    }
}
