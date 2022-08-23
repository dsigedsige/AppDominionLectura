package com.dsige.lectura.dominion.helper

import android.content.Context
import com.dsige.lectura.dominion.BuildConfig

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