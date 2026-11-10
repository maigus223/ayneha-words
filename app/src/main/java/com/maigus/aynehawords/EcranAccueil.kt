// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EcranAccueil(ouvrir: (Ecran) -> Unit) {
    val r = LocalReglages.current
    val c = Teinte
    val total = Mots.TOUS.size
    val gagnes = Mots.TOUS.count { it.latin in r.trophees }

    // Tout l'accueil tient sur un seul écran, sans défilement.
    Column(Modifier.fillMaxSize()) {
        // ---- Bandeau d'accueil ----
        // Mise à jour depuis ayneha.org : tirer le bandeau vers le bas (MiseAJourUi.kt).
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Palette.NuitCarte2, Palette.NuitBarre)))
                .pointerInput(Unit) {
                    var tire = 0f
                    detectVerticalDragGestures(
                        onDragStart = { tire = 0f },
                        onDragEnd = { if (tire > 0f) MiseAJourUi.courant?.lacher(); tire = 0f },
                        onDragCancel = { tire = 0f; MiseAJourUi.courant?.tirer(0f); MiseAJourUi.courant?.lacher() },
                        onVerticalDrag = { change, dy ->
                            tire = (tire + dy).coerceAtLeast(0f)
                            MiseAJourUi.courant?.tirer(tire)
                            change.consume()
                        }
                    )
                }
                .statusBarsPadding()
        ) {
            TombeauAskia(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.72f)
                    .height(96.dp)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MiniGrille(Modifier.size(56.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    buildAnnotatedString {
                        append("AYNEHA ")
                        withStyle(SpanStyle(color = Palette.Orange)) { append("Words") }
                    },
                    color = Palette.Sable,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text("Jeux de mots songhay", color = Palette.TexteClair2, fontSize = 13.sp)
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Palette.Blanc.copy(alpha = 0.08f))
                    .clickable { ouvrir(Ecran.Reglages) },
                contentAlignment = Alignment.Center
            ) {
                IconeReglages(Modifier.size(20.dp))
            }
        }
        Frise(hauteur = 12.dp)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarteJeu(
                "Mot mélangé",
                "Le sens est donné : remets les lettres AYNEHA dans l'ordre.",
                Ayneha.visuel(MotMelange.melanger(Transcripteur.mot("hari"), kotlin.random.Random(3))),
                Modifier.weight(1f)
            ) { ouvrir(Ecran.Melange) }
            CarteJeu(
                "Mot mêlé",
                "Trouve les mots cachés dans la grille et trace-les du doigt.",
                Ayneha.visuel(Transcripteur.mot("isa")),
                Modifier.weight(1f)
            ) { ouvrir(Ecran.Mele) }

            // Mes trophées
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.carte)
                    .border(1.dp, Palette.Orange, RoundedCornerShape(16.dp))
                    .clickable { ouvrir(Ecran.Trophees) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Medaille(Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Mes trophées", color = c.texte, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("$gagnes mot${if (gagnes > 1) "s" else ""} trouvé${if (gagnes > 1) "s" else ""} sur $total", color = c.texte2, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    BarreProgression(gagnes.toFloat() / total)
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, c.trait, RoundedCornerShape(14.dp))
                    .clickable { ouvrir(Ecran.APropos) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("À propos", color = c.texte, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Les jeux, l'auteur, les licences, la confidentialité", color = c.texte2, fontSize = 11.sp)
            }
        }

        Text(
            "By MAIGUS",
            color = c.texte2,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun CarteJeu(titre: String, detail: String, visuel: String, modifier: Modifier, onClick: () -> Unit) {
    val c = Teinte
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.carte)
            .border(1.dp, c.trait, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .size(width = 110.dp, height = 70.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Palette.Sable),
            contentAlignment = Alignment.Center
        ) {
            AynehaTexte(visuel, Modifier.fillMaxSize(), taille = 0.55f)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(titre, color = c.texte, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(detail, color = c.texte2, fontSize = 13.sp, lineHeight = 17.sp)
        }
        Box(
            Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(Palette.Orange)
        )
    }
}

/** Petite grille de mot mêlé (logo de l'accueil) : une ligne de cases orange au milieu. */
@Composable
fun MiniGrille(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val n = 4
        val cote = size.width / n
        for (l in 0 until n) for (col in 0 until n) {
            val surligne = l == 1 || (l + col == 3 && l >= 2)
            drawRoundRect(
                if (surligne) Palette.Orange else Palette.Sable.copy(alpha = 0.85f),
                topLeft = Offset(col * cote + cote * 0.08f, l * cote + cote * 0.08f),
                size = androidx.compose.ui.geometry.Size(cote * 0.84f, cote * 0.84f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cote * 0.2f)
            )
        }
    }
}

/** Silhouette du Tombeau des Askia (Gao) : pyramide de banco hérissée de ses pieux (toron). */
@Composable
fun TombeauAskia(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val coul = Palette.NuitAskia.copy(alpha = 0.22f)
        val cx = w / 2f
        val corps = Path().apply {
            moveTo(cx - h * 0.85f, h)
            lineTo(cx - h * 0.5f, h * 0.32f)
            lineTo(cx + h * 0.5f, h * 0.32f)
            lineTo(cx + h * 0.85f, h)
            close()
        }
        val tete = Path().apply {
            moveTo(cx - h * 0.3f, h * 0.32f)
            lineTo(cx - h * 0.22f, h * 0.06f)
            lineTo(cx + h * 0.22f, h * 0.06f)
            lineTo(cx + h * 0.3f, h * 0.32f)
            close()
        }
        drawPath(corps, coul)
        drawPath(tete, coul)
        listOf(0.42f, 0.58f, 0.76f).forEach { f ->
            val y = h * f
            val dx = h * (0.5f + (f - 0.32f) / 0.68f * 0.35f)
            drawLine(coul, Offset(cx - dx - h * 0.14f, y), Offset(cx - dx + h * 0.06f, y), strokeWidth = h * 0.035f)
            drawLine(coul, Offset(cx + dx - h * 0.06f, y), Offset(cx + dx + h * 0.14f, y), strokeWidth = h * 0.035f)
        }
        drawRect(coul, topLeft = Offset(0f, h * 0.96f), size = androidx.compose.ui.geometry.Size(w, h * 0.04f))
    }
}
