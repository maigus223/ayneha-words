// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EcranAPropos(retour: () -> Unit) {
    val c = Teinte
    Column(Modifier.fillMaxSize()) {
        Entete("À propos", retour)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.Start
        ) {
            CarteSable(Modifier.fillMaxWidth()) {
                AynehaMot(Transcripteur.mot("ayneha"), Modifier.fillMaxWidth().height(70.dp), taille = 0.6f)
            }

            TitreSection("L'écriture AYNEHA")
            Paragraphe(
                "L'AYNEHA est un alphabet original pour écrire la langue songhay, conçu et créé par " +
                    "Mahamadou Issiaka MAIGA (MAIGUS), originaire de Gao. Il s'écrit de droite à gauche, " +
                    "sans majuscules ni minuscules : 5 voyelles, 22 consonnes, 4 accents, 10 chiffres."
            )

            TitreSection("Les jeux")
            Paragraphe(
                "Mot mélangé : le sens d'un mot s'affiche, ses lettres AYNEHA sont mélangées ; remets-les dans " +
                    "l'ordre, de droite à gauche. Mot mêlé : des mots AYNEHA sont cachés dans une grille ; trace-les " +
                    "du doigt dans le sens de lecture. Chaque mot trouvé révèle sa transcription et son sens : " +
                    "c'est un trophée, rangé dans « Mes trophées »."
            )

            TitreSection("Les mots")
            Paragraphe(
                "Tous les mots sont de vrais mots songhay (songhay de Gao), choisis et transcrits par l'auteur : " +
                    "la vie de tous les jours, les verbes, les nombres, les noms de famille songhay et les localités du Mali. " +
                    "Ils viennent du lexique de référence de l'auteur (lexique 04), avec leur écriture AYNEHA."
            )

            TitreSection("Confidentialité")
            Paragraphe(
                "L'application fonctionne sans internet et ne collecte aucune donnée. " +
                    "Tes réglages, tes trophées et tes meilleurs scores restent sur ton téléphone. Les images que tu partages " +
                    "sont créées sur ton téléphone et envoyées uniquement là où tu le choisis. " +
                    "Mise à jour depuis ayneha.org : seulement quand tu tires le bandeau de l'accueil vers le bas, " +
                    "l'application lit sur ayneha.org un petit fichier qui indique la dernière version. Si une " +
                    "version plus récente existe, elle peut la télécharger depuis ayneha.org ; son empreinte est " +
                    "vérifiée et c'est toi qui confirmes l'installation. Les permissions Internet et installation " +
                    "d'applications servent uniquement à cela. Aucune donnée personnelle n'est envoyée."
            )

            TitreSection("Logiciel libre")
            Paragraphe(
                "AYNEHA Words est un logiciel libre, développé par MAIGUS avec " +
                    "l'aide d'outils d'IA (Claude, Anthropic). Il est publié sous licence " +
                    "GPL v3 ou ultérieure : vous pouvez l'utiliser, l'étudier, le modifier " +
                    "et le partager. Toute version modifiée distribuée doit rester libre, " +
                    "sous la même licence. Polices : SIL Open Font License 1.1. Logos et " +
                    "images : CC BY-SA 4.0. Code source : https://github.com/maigus223/ayneha-words"
            )

            TitreSection("Contact")
            Paragraphe("Développé par MAIGUS : gwokmt2q@duck.com")

            Spacer(Modifier.height(24.dp))
            Text(
                "AYNEHA Words ${BuildConfig.VERSION_NAME}  -  By MAIGUS",
                color = c.texte2, fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
