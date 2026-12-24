// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Mot mêlé : des mots AYNEHA sont cachés dans une grille. On les trace du doigt dans le sens de
 * lecture (de droite à gauche, de haut en bas, ou en diagonale). Mot bien tracé = trophée.
 */
@Composable
fun EcranMele(retour: () -> Unit) {
    var theme by remember { mutableStateOf<String?>(null) }
    var niveau by remember { mutableStateOf(NiveauMele.DEBUTANT) }
    var grille by remember { mutableStateOf<GrilleMots?>(null) }

    Column(Modifier.fillMaxSize()) {
        Entete("Mot mêlé", if (grille != null) ({ grille = null }) else retour)
        val g = grille
        if (g == null) {
            val possibles = Mots.duTheme(theme).count { it.longueur in 2..niveau.taille }
            Reglage(
                explication = "Des mots AYNEHA sont cachés dans la grille. Trace-les du doigt dans le sens de " +
                    "lecture : de droite à gauche, de haut en bas" +
                    (if (niveau.directions.contains(Direction.DIAGONALE)) " ou en diagonale" else "") +
                    ". Chaque mot bien tracé révèle son sens et sa transcription : c'est ton trophée.",
                theme = theme, onTheme = { theme = it },
                niveaux = NiveauMele.values().map { it.nom },
                niveau = niveau.ordinal,
                onNiveau = { niveau = NiveauMele.values()[it] },
                nombreMots = possibles,
                minimum = 3,
                onJouer = { grille = MotMele.generer(Mots.duTheme(theme), niveau) },
            )
        } else {
            PartieMele(g, niveau, onRejouer = { grille = MotMele.generer(Mots.duTheme(theme), niveau) }, onChanger = { grille = null })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PartieMele(grille: GrilleMots, niveau: NiveauMele, onRejouer: () -> Unit, onChanger: () -> Unit) {
    val r = LocalReglages.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val c = Teinte
    val tf = rememberAynehaTypeface()
    val trouves = remember(grille) { mutableStateListOf<Trace.Trouve>() }
    var depart by remember(grille) { mutableStateOf<Case?>(null) }
    var arrivee by remember(grille) { mutableStateOf<Case?>(null) }
    var message by remember(grille) { mutableStateOf("") }
    var trophee by remember(grille) { mutableStateOf<Pair<Mot, Boolean>?>(null) }
    var revoir by remember(grille) { mutableStateOf<Mot?>(null) }
    val debut = remember(grille) { System.currentTimeMillis() }
    var secondes by remember(grille) { mutableLongStateOf(0L) }
    val fini = trouves.size == grille.placements.size

    LaunchedEffect(grille, fini) {
        while (!fini) { secondes = (System.currentTimeMillis() - debut) / 1000; delay(1000) }
    }

    if (fini && trophee == null) {
        val cle = "mele_${niveau.name}"
        val ancien = remember(grille) { r.record(cle) } // meilleur temps en secondes (0 = aucun)
        val nouveauRecord = ancien == 0 || secondes < ancien
        LaunchedEffect(grille) { if (nouveauRecord) r.ecrireRecord(cle, secondes.toInt()) }
        Fin(
            titre = "Grille terminée !",
            lignes = listOf(
                "${grille.placements.size} mots trouvés en ${duree(secondes)}",
                if (nouveauRecord) "Nouveau record de temps !" else "Meilleur temps : ${duree(ancien.toLong())}",
            ),
            onRejouer = onRejouer, onChanger = onChanger,
            onPartager = {
                Partage.partagerGrille(context, grille, niveau, trouves.map { it.placement }, secondes, r)
            }
        )
        return
    }

    val selection = depart?.let { d -> arrivee?.let { a -> MotMele.casesEntre(d, a) } } ?: emptyList()

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${trouves.size} / ${grille.placements.size} mots",
                    color = c.texte, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)
                )
                Text(duree(secondes), color = c.lien, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))

            // ---- La grille ----
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Palette.Sable)
                    .border(1.dp, Palette.SableFonce, RoundedCornerShape(14.dp))
                    .pointerInput(grille) {
                        val n = grille.taille
                        fun caseSous(o: Offset): Case {
                            val cote = size.width.toFloat() / n
                            return Case(
                                (o.y / cote).toInt().coerceIn(0, n - 1),
                                (o.x / cote).toInt().coerceIn(0, n - 1)
                            )
                        }
                        detectDragGestures(
                            onDragStart = { o ->
                                val k = caseSous(o); depart = k; arrivee = k; message = ""
                            },
                            onDrag = { change, _ ->
                                val d = depart
                                if (d != null) arrivee = MotMele.aligner(d, caseSous(change.position), n)
                                change.consume()
                            },
                            onDragEnd = {
                                val d = depart
                                val a = arrivee
                                if (d != null && a != null) {
                                    val cases = MotMele.casesEntre(d, a) ?: emptyList()
                                    when (val t = MotMele.verifier(grille, cases, trouves.map { it.placement }.toSet())) {
                                        is Trace.Trouve -> {
                                            trouves.add(t)
                                            trophee = t.placement.mot to r.gagnerTrophee(t.placement.mot.latin)
                                        }
                                        Trace.AlEnvers -> message =
                                            "Bien vu ! Mais trace-le dans le sens de lecture : depuis sa première lettre."
                                        Trace.Rien -> if (cases.size > 1) message = "Pas de mot ici. Essaie encore !"
                                    }
                                }
                                depart = null; arrivee = null
                            },
                            onDragCancel = { depart = null; arrivee = null },
                        )
                    }
            ) {
                val n = grille.taille
                val cote = size.width / n
                // Mots trouvés : bandes orange
                trouves.forEach { t -> bande(t.cases, cote, Palette.Orange.copy(alpha = 0.45f)) }
                // Tracé en cours
                if (selection.isNotEmpty()) bande(selection, cote, Palette.NuitAskia.copy(alpha = 0.55f))
                // Quadrillage léger
                for (i in 1 until n) {
                    drawLine(Palette.SableFonce, Offset(i * cote, 0f), Offset(i * cote, size.height), 1f)
                    drawLine(Palette.SableFonce, Offset(0f, i * cote), Offset(size.width, i * cote), 1f)
                }
                // Lettres
                // Lettres plus grandes quand les cases sont petites (Moyen 8×8, Expert 10×10).
                val base = cote * when {
                    n <= 6 -> 0.60f
                    n <= 8 -> 0.76f
                    else -> 0.84f
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = tf; color = Palette.Encre.toArgb(); textSize = base
                }
                val rect = Rect()
                for (l in 0 until n) for (col in 0 until n) {
                    val s = Ayneha.str(grille.lettres[l][col])
                    paint.textSize = base
                    paint.getTextBounds(s, 0, s.length, rect)
                    // Une lettre large (avec son accent) ne doit jamais déborder de sa case.
                    val limite = cote * 0.86f
                    val trop = maxOf(rect.width() / limite, rect.height() / limite)
                    if (trop > 1f) {
                        paint.textSize = base / trop
                        paint.getTextBounds(s, 0, s.length, rect)
                    }
                    val x = col * cote + (cote - rect.width()) / 2f - rect.left
                    val y = l * cote + (cote - rect.height()) / 2f - rect.top
                    drawContext.canvas.nativeCanvas.drawText(s, x, y, paint)
                }
            }

            Text(
                message.ifEmpty { "Trace chaque mot depuis sa première lettre (à droite pour un mot couché)." },
                color = if (message.isEmpty()) c.texte2 else Palette.OrangeDoux,
                fontSize = 12.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            )

            // ---- Les mots à trouver (en AYNEHA ; sens et transcription = trophée) ----
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    grille.placements.forEach { p ->
                        val ok = trouves.any { it.placement == p }
                        Box(
                            Modifier
                                .width((28 + 18 * p.mot.longueur).coerceAtMost(170).dp)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (ok) Palette.Orange else Palette.Sable)
                                .border(1.dp, if (ok) Palette.OrangeFonce else Palette.SableFonce, RoundedCornerShape(10.dp))
                                .clickable(enabled = ok) { revoir = p.mot }
                        ) {
                            AynehaMot(
                                p.mot.points, Modifier.fillMaxSize(),
                                couleur = if (ok) Palette.Blanc else Palette.Encre, taille = 0.62f
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Touche un mot trouvé pour revoir son trophée.",
                color = c.texte2, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }

        trophee?.let { (m, nouveau) ->
            Trophee(
                m, nouveau,
                onContinuer = { trophee = null },
                libelleContinuer = if (trouves.size == grille.placements.size) "Terminer" else "Continuer"
            )
        }
        revoir?.let { m ->
            Trophee(m, nouveau = false, onContinuer = { revoir = null }, titre = "Mon trophée", libelleContinuer = "Fermer")
        }
    }
}

/** Bande arrondie qui relie la première et la dernière case d'un tracé. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.bande(
    cases: List<Case>, cote: Float, couleur: androidx.compose.ui.graphics.Color,
) {
    if (cases.isEmpty()) return
    val a = cases.first()
    val b = cases.last()
    val pa = Offset((a.col + 0.5f) * cote, (a.ligne + 0.5f) * cote)
    val pb = Offset((b.col + 0.5f) * cote, (b.ligne + 0.5f) * cote)
    if (cases.size == 1) {
        drawRoundRect(
            couleur, Offset(a.col * cote + cote * 0.08f, a.ligne * cote + cote * 0.08f),
            Size(cote * 0.84f, cote * 0.84f), CornerRadius(cote * 0.42f)
        )
    } else {
        drawLine(couleur, pa, pb, strokeWidth = cote * 0.8f, cap = StrokeCap.Round)
    }
}

private fun duree(s: Long): String = "%d:%02d".format(s / 60, s % 60)
