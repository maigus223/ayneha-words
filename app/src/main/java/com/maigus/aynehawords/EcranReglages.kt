// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EcranReglages(retour: () -> Unit) {
    val r = LocalReglages.current
    val c = Teinte
    Column(Modifier.fillMaxSize()) {
        Entete("Réglages", retour)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
                .navigationBarsPadding()
        ) {
            TitreSection("Thème")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Automatique", "Clair", "Sombre").forEachIndexed { i, t ->
                    Puce(t, r.theme == i, { r.changerTheme(i) }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("« Automatique » suit le réglage du téléphone.", color = c.texte2, fontSize = 12.sp)

            TitreSection("Images partagées")
            Paragraphe("Tes trophées peuvent être partagés en image. En haut de chaque image : « AYNEHA Words ». En bas, si tu le souhaites :")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = r.pseudo,
                onValueChange = { r.changerPseudo(it) },
                label = { Text("Pseudo (facultatif, ${Reglages.PSEUDO_MAX} caractères au plus)") },
                singleLine = true,
                colors = couleursChamp(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Horodatage", color = c.texte, fontSize = 15.sp)
                    Text("Date et heure en bas de l'image", color = c.texte2, fontSize = 12.sp)
                }
                Switch(
                    checked = r.horodatage,
                    onCheckedChange = { r.changerHorodatage(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Palette.Blanc,
                        checkedTrackColor = Palette.Orange,
                    )
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
