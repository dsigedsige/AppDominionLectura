package com.dsige.dominion.lectura.helper

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.appbar.AppBarLayout

/**
 * Configura la actividad para usar edge-to-edge.
 * 
 * El color de la barra de estado y los iconos se configuran automáticamente
 * desde el tema de la aplicación (AppTheme) en styles.xml.
 */
fun AppCompatActivity.setupEdgeToEdge() {
    enableEdgeToEdge()
}