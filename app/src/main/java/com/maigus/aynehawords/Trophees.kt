// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Carte « trophée » : quand un mot est trouvé et bien tracé, son sens et sa transcription
 * apparaissent comme une récompense (rayons de soleil orange, carte qui grandit).
 * [nouveau] : premier trophée pour ce mot (il rejoint la collection « Mes trophées »).
 */
@Composable
fun Trophee(
    mot: Mot,
    nouveau: Boolean,
    onContinuer: () -> Unit,
    titre: String = "Mot trouvé !",
    detail: String? = null,
    libelleContinuer: String = "Continuer",
) {
    val context = LocalContext.current
    val reglages = LocalReglages.current
    val echelle = remember { Animatable(0.4f) }
    val opacite = remember { Animatable(0f) }
    LaunchedEffect(mot) {
        opacite.animateTo(1f, tween(180))
    }
    LaunchedEffect(mot) {
        echelle.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }
    val infini = rememberInfiniteTransition(label = "rayons")
    val angle by infini.animateFloat(
        0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "angle"
    )

    // Voile sombre : un appui dessus ne fait rien (on choisit avec les boutons).
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f * opacite.value))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        // Rayons de soleil derrière la carte
        Canvas(
            Modifier
                .size(460.dp)
                .rotate(angle)
                .graphicsLayer { alpha = opacite.value }
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f
            for (i in 0 until 16) {
                val a0 = Math.toRadians(i * 22.5 - 5.0)
                val a1 = Math.toRadians(i * 22.5 + 5.0)
                val p = Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + r * cos(a0).toFloat(), c.y + r * sin(a0).toFloat())
                    lineTo(c.x + r * cos(a1).toFloat(), c.y + r * sin(a1).toFloat())
                    close()
                }
                drawPath(p, Palette.Orange.copy(alpha = if (i % 2 == 0) 0.30f else 0.16f))
            }
        }

        Column(
            Modifier
                .padding(horizontal = 22.dp)
                .fillMaxWidth()
                .scale(echelle.value)
                .graphicsLayer { alpha = opacite.value }
                .clip(RoundedCornerShape(24.dp))
                .background(Palette.NuitCarte)
                .border(2.dp, Palette.Orange, RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Medaille(Modifier.size(54.dp))
            Spacer(Modifier.height(4.dp))
            Text(titre, color = Palette.Orange, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (nouveau) {
                Text(
                    "Nouveau trophée !",
                    color = Palette.Sable,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Palette.Vert)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            CarteSable(Modifier.fillMaxWidth()) {
                AynehaMot(mot.points, Modifier.fillMaxWidth().height(86.dp), taille = 0.62f)
            }
            Spacer(Modifier.height(10.dp))
            // Transcription
            Text("Transcription", color = Palette.TexteClair2, fontSize = 11.sp, letterSpacing = 1.sp)
            Text(mot.latin, color = Palette.OrangeDoux, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            // Sens
            Text(
                "Sens",
                color = Palette.TexteClair2, fontSize = 11.sp, letterSpacing = 1.sp
            )
            mot.sens.forEach {
                Text(it, color = Palette.Sable, fontSize = 18.sp, textAlign = TextAlign.Center)
            }
            if (mot.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(mot.note, color = Palette.TexteClair2, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(6.dp))
            Text("Thème : ${mot.theme}", color = Palette.TexteClair2, fontSize = 12.sp)
            if (detail != null) {
                Spacer(Modifier.height(4.dp))
                Text(detail, color = Palette.OrangeDoux, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonSecondaire(
                    "Partager",
                    { Partage.partagerTrophee(context, mot, reglages) },
                    Modifier.weight(1f)
                )
                Bouton(libelleContinuer, onContinuer, Modifier.weight(1f))
            }
        }
    }
}

/** Petite médaille orange (le trophée). */
@Composable
fun Medaille(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // Rubans
        drawPath(Path().apply {
            moveTo(w * 0.30f, 0f); lineTo(w * 0.46f, 0f); lineTo(w * 0.56f, h * 0.42f); lineTo(w * 0.40f, h * 0.42f); close()
        }, Palette.Terre)
        drawPath(Path().apply {
            moveTo(w * 0.70f, 0f); lineTo(w * 0.54f, 0f); lineTo(w * 0.44f, h * 0.42f); lineTo(w * 0.60f, h * 0.42f); close()
        }, Palette.NuitAskia)
        // Médaille
        val c = Offset(w / 2f, h * 0.64f)
        drawCircle(Palette.OrangeFonce, radius = w * 0.34f, center = c)
        drawCircle(Palette.Orange, radius = w * 0.28f, center = c)
        // Étoile
        val etoile = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) w * 0.18f else w * 0.08f
            val a = Math.toRadians(-90.0 + i * 36.0)
            val x = c.x + r * cos(a).toFloat()
            val y = c.y + r * sin(a).toFloat()
            if (i == 0) etoile.moveTo(x, y) else etoile.lineTo(x, y)
        }
        etoile.close()
        drawPath(etoile, Palette.Sable)
    }
}

/** « Mes trophées » : la collection des mots trouvés, par thème. */
@Composable
fun EcranTrophees(retour: () -> Unit) {
    val r = LocalReglages.current
    val c = Teinte
    var theme by remember { mutableStateOf<String?>(null) }
    var ouvert by remember { mutableStateOf<Mot?>(null) }
    val total = Mots.duTheme(theme)
    val gagnes = total.filter { it.latin in r.trophees }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Entete("Mes trophées", retour)
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Medaille(Modifier.size(34.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${gagnes.size} mot${if (gagnes.size > 1) "s" else ""} sur ${total.size}",
                            color = c.texte, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text("Chaque mot trouvé dans un jeu rejoint ta collection.", color = c.texte2, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                BarreProgression(if (total.isEmpty()) 0f else gagnes.size.toFloat() / total.size)
                Spacer(Modifier.height(10.dp))
                ChoixTheme(theme) { theme = it }
            }
            if (gagnes.isEmpty()) {
                Text(
                    "Aucun trophée ici pour l'instant. Joue au mot mélangé ou au mot mêlé pour en gagner !",
                    color = c.texte2, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                )
            }
            LazyColumn(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
            ) {
                items(gagnes, key = { it.latin }) { m ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.carte)
                            .border(1.dp, c.trait, RoundedCornerShape(14.dp))
                            .clickable { ouvert = m }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(m.latin, color = c.lien, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text(m.sens.joinToString(" - "), color = c.texte2, fontSize = 13.sp, maxLines = 2)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .width(120.dp)
                                .height(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Palette.Sable)
                        ) {
                            AynehaMot(m.points, Modifier.fillMaxSize(), taille = 0.6f)
                        }
                    }
                }
            }
        }
        ouvert?.let { m ->
            Trophee(m, nouveau = false, onContinuer = { ouvert = null }, titre = "Mon trophée", libelleContinuer = "Fermer")
        }
    }
}

@Composable
fun BarreProgression(part: Float, modifier: Modifier = Modifier) {
    val c = Teinte
    Box(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(c.trait)
    ) {
        Box(
            Modifier
                .fillMaxWidth(part.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Palette.Orange)
        )
    }
}

/** Choix du thème : « Tous » puis chaque thème, sur plusieurs lignes (pas de défilement). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoixTheme(theme: String?, onChoix: (String?) -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Puce("Tous", theme == null, { onChoix(null) })
        Mots.THEMES.forEach { t -> Puce(t, theme == t, { onChoix(t) }) }
    }
}
