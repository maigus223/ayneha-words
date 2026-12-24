// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp

/**
 * Mot mélangé : le sens du mot est donné, ses lettres AYNEHA sont mélangées.
 * On les remet dans l'ordre, de droite à gauche. Mot juste = trophée (transcription + sens).
 */
@Composable
fun EcranMelange(retour: () -> Unit) {
    var theme by remember { mutableStateOf<String?>(null) }
    var niveau by remember { mutableStateOf(NiveauMelange.FACILE) }
    var serie by remember { mutableStateOf<List<Mot>?>(null) }

    Column(Modifier.fillMaxSize()) {
        Entete("Mot mélangé", if (serie != null) ({ serie = null }) else retour)
        val s = serie
        if (s == null) {
            Reglage(
                explication = "Le sens du mot s'affiche. Ses lettres AYNEHA sont mélangées : touche-les pour " +
                    "les remettre dans l'ordre, de droite à gauche. Un mot juste = un trophée.",
                theme = theme, onTheme = { theme = it },
                niveaux = NiveauMelange.values().map { it.nom }, niveau = niveau.ordinal,
                onNiveau = { niveau = NiveauMelange.values()[it] },
                nombreMots = MotMelange.serie(Mots.duTheme(theme), niveau, nombre = 999).size,
                onJouer = { serie = MotMelange.serie(Mots.duTheme(theme), niveau) },
            )
        } else {
            PartieMelange(s, cleRecord = "melange_${niveau.name}", onRejouer = {
                serie = MotMelange.serie(Mots.duTheme(theme), niveau)
            }, onChanger = { serie = null })
        }
    }
}

/** Écran de réglage d'une partie (commun aux deux jeux). */
@Composable
fun Reglage(
    explication: String,
    theme: String?,
    onTheme: (String?) -> Unit,
    niveaux: List<String>,
    niveau: Int,
    onNiveau: (Int) -> Unit,
    nombreMots: Int,
    onJouer: () -> Unit,
    minimum: Int = 1,
) {
    val c = Teinte
    Column(
        Modifier
            .fillMaxSize()
            .padding(14.dp)
            .navigationBarsPadding()
    ) {
        Paragraphe(explication)
        TitreSection("Niveau")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            niveaux.forEachIndexed { i, n -> Puce(n, i == niveau, { onNiveau(i) }, Modifier.weight(1f)) }
        }
        TitreSection("Thème")
        ChoixTheme(theme, onTheme)
        Spacer(Modifier.weight(1f))
        Text(
            if (nombreMots >= minimum) "$nombreMots mot${if (nombreMots > 1) "s" else ""} possibles pour ce choix"
            else "Pas assez de mots pour ce choix : prends un autre thème ou un autre niveau.",
            color = c.texte2, fontSize = 13.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Bouton("Jouer", onJouer, Modifier.fillMaxWidth(), actif = nombreMots >= minimum)
    }
}

/** Une lettre mélangée : son point de code et sa place d'origine dans la réserve. */
private data class Tuile(val id: Int, val point: Int)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PartieMelange(serie: List<Mot>, cleRecord: String, onRejouer: () -> Unit, onChanger: () -> Unit) {
    val r = LocalReglages.current
    val c = Teinte
    var index by remember(serie) { mutableIntStateOf(0) }
    var score by remember(serie) { mutableIntStateOf(0) }
    var trouves by remember(serie) { mutableIntStateOf(0) }
    var fini by remember(serie) { mutableStateOf(false) }

    if (fini || serie.isEmpty()) {
        val record = r.record(cleRecord)
        Fin(
            titre = "Partie terminée !",
            lignes = listOf(
                "$trouves mot${if (trouves > 1) "s" else ""} trouvé${if (trouves > 1) "s" else ""} sur ${serie.size}",
                "Score : $score points",
                if (score >= record && score > 0) "Nouveau record !" else "Record : $record points",
            ),
            onRejouer = onRejouer, onChanger = onChanger
        )
        return
    }

    val mot = serie[index]
    val tuiles = remember(mot) { MotMelange.melanger(mot.points).mapIndexed { i, p -> Tuile(i, p) } }
    // cases[i] = tuile posée dans la i-ème case (la case 0 est tout à droite : début du mot)
    val cases = remember(mot) { mutableStateListOf<Tuile?>().apply { repeat(mot.longueur) { add(null) } } }
    var indices by remember(mot) { mutableIntStateOf(0) }
    var trophee by remember(mot) { mutableStateOf<Pair<Mot, Boolean>?>(null) }
    val plein = cases.all { it != null }
    val juste = plein && cases.map { it!!.point } == mot.points

    fun suivant() {
        if (index + 1 >= serie.size) {
            r.noterRecord(cleRecord, score); fini = true
        } else index++
    }

    fun verifierSiPlein() {
        if (cases.all { it != null } && cases.map { it!!.point } == mot.points) {
            score += MotMelange.points(indices)
            trouves++
            trophee = mot to r.gagnerTrophee(mot.latin)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(14.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Mot ${index + 1} / ${serie.size}", color = c.texte2, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("$score points", color = c.lien, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            BarreProgression(index.toFloat() / serie.size)
            Spacer(Modifier.height(16.dp))

            // Indice : le sens du mot
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.carte)
                    .border(1.dp, c.trait, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Thème : ${mot.theme}  -  ${mot.longueur} lettres", color = c.texte2, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                mot.sens.forEach {
                    Text(it, color = c.texte, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.weight(1f))

            // Les cases du mot, de droite à gauche
            Text("Ton mot (il se lit de droite à gauche)", color = c.texte2, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val n = mot.longueur
                val cote = min(64.dp, (maxWidth - 6.dp * (n - 1)) / n)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                        cases.forEachIndexed { i, t ->
                            val bord = when {
                                juste -> Palette.Vert
                                plein -> Palette.Terre
                                else -> Palette.SableFonce
                            }
                            Box(
                                Modifier
                                    .size(cote)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (t == null) c.carte2 else Palette.Sable)
                                    .border(2.dp, if (t == null) c.trait else bord, RoundedCornerShape(12.dp))
                                    .clickable(enabled = t != null && !juste) { cases[i] = null }
                            ) {
                                if (t != null) AynehaTexte(Ayneha.str(t.point), Modifier.fillMaxSize(), taille = 0.62f)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    juste -> "Bravo !"
                    plein -> "Ce n'est pas encore ça : touche une case pour reprendre sa lettre."
                    else -> " "
                },
                color = if (juste) Palette.Vert else Palette.Terre, fontSize = 13.sp, textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))
            // Les lettres mélangées
            Text("Les lettres mélangées", color = c.texte2, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tuiles.forEach { t ->
                        val posee = cases.any { it?.id == t.id }
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (posee) c.carte2 else Palette.Sable)
                                .border(1.dp, if (posee) c.trait else Palette.OrangeDoux, RoundedCornerShape(12.dp))
                                .clickable(enabled = !posee && !plein) {
                                    val libre = cases.indexOfFirst { it == null }
                                    if (libre >= 0) { cases[libre] = t; verifierSiPlein() }
                                }
                        ) {
                            if (!posee) AynehaTexte(Ayneha.str(t.point), Modifier.fillMaxSize(), taille = 0.62f)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoutonSecondaire("Indice (-3)", {
                    // Pose la bonne lettre dans la première case fausse ou vide.
                    val k = cases.indices.firstOrNull { cases[it]?.point != mot.points[it] } ?: return@BoutonSecondaire
                    for (j in k until cases.size) cases[j] = null
                    val bonne = tuiles.first { t -> t.point == mot.points[k] && cases.none { it?.id == t.id } }
                    cases[k] = bonne
                    indices++
                    verifierSiPlein()
                }, Modifier.weight(1f), actif = !juste)
                BoutonSecondaire("Passer", { suivant() }, Modifier.weight(1f), actif = !juste)
            }
        }

        trophee?.let { (m, nouveau) ->
            Trophee(
                m, nouveau,
                onContinuer = { trophee = null; suivant() },
                detail = "+${MotMelange.points(indices)} points",
                libelleContinuer = if (index + 1 >= serie.size) "Terminer" else "Mot suivant"
            )
        }
    }
}

/** Écran de fin de partie (commun aux deux jeux). */
@Composable
fun Fin(
    titre: String, lignes: List<String>, onRejouer: () -> Unit, onChanger: () -> Unit,
    onPartager: (() -> Unit)? = null,
) {
    val c = Teinte
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Medaille(Modifier.size(80.dp))
        Spacer(Modifier.height(10.dp))
        Text(titre, color = Palette.Orange, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        lignes.forEach { Text(it, color = c.texte, fontSize = 17.sp, textAlign = TextAlign.Center) }
        Spacer(Modifier.height(24.dp))
        if (onPartager != null) {
            Bouton("Partager la grille", onPartager, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        Bouton("Rejouer", onRejouer, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        BoutonSecondaire("Changer de thème ou de niveau", onChanger, Modifier.fillMaxWidth())
    }
}
