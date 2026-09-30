package com.dsige.dominion.lectura.helper

import android.content.Context
import com.dsige.dominion.lectura.BuildConfig

class PreferencesManager(context: Context) {
    private val mPreferences =
        context.getSharedPreferences(BuildConfig.APPLICATION_ID, Context.MODE_PRIVATE)
    private val mEditor = mPreferences.edit()

    fun setFechaInicio(fechaInicio: String) {
        mEditor.putString("fechaInicio", fechaInicio)
        mEditor.commit()
    }

    fun getFechaInicio(): String? {
        return mPreferences.getString("fechaInicio", "")
    }

}