// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
// Écriture AYNEHA conçue et créée par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** Les écrans de l'appli. */
sealed class Ecran {
    object Accueil : Ecran()
    object Melange : Ecran()
    object Mele : Ecran()
    object Trophees : Ecran()
    object Reglages : Ecran()
    object APropos : Ecran()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reglages = Reglages(applicationContext)
        setContent {
            val sombre = when (reglages.theme) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            // Barres système transparentes : la barre du haut est toujours bleu nuit (icônes claires),
            // celle du bas suit le thème.
            DisposableEffect(sombre) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                    navigationBarStyle = if (sombre) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                )
                onDispose { }
            }
            CompositionLocalProvider(LocalReglages provides reglages) {
                ThemeAyneha(sombre) { Appli() }
            }
        }
        // Mise à jour depuis ayneha.org : tirer le bandeau de l'accueil vers le bas (voir MiseAJourUi.kt).
        maj = MiseAJourUi(
            this,
            accent = 0xFFF07C22.toInt(),
            fond = 0xFF182B4D.toInt(),
            encre = 0xFFF5EDDF.toInt(),
            police = androidx.core.content.res.ResourcesCompat.getFont(this, R.font.ayneha_pro),
            geste = false
        )
        MiseAJourUi.courant = maj
    }

    private lateinit var maj: MiseAJourUi

    override fun onResume() {
        super.onResume()
        if (::maj.isInitialized) { MiseAJourUi.courant = maj; maj.surReprise() }
    }

    override fun onDestroy() {
        if (MiseAJourUi.courant === maj) MiseAJourUi.courant = null
        super.onDestroy()
    }
}

@Composable
fun Appli() {
    val pile = remember { mutableStateListOf<Ecran>(Ecran.Accueil) }
    val ouvrir: (Ecran) -> Unit = { pile.add(it) }
    val retour: () -> Unit = { if (pile.size > 1) pile.removeAt(pile.lastIndex) }

    BackHandler(enabled = pile.size > 1) { retour() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Teinte.fond)
    ) {
        when (pile.last()) {
            Ecran.Accueil -> EcranAccueil(ouvrir)
            Ecran.Melange -> EcranMelange(retour)
            Ecran.Mele -> EcranMele(retour)
            Ecran.Trophees -> EcranTrophees(retour)
            Ecran.Reglages -> EcranReglages(retour)
            Ecran.APropos -> EcranAPropos(retour)
        }
    }
}
