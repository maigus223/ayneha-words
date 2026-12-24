// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Partage d'un texte AYNEHA en image (comme le clavier AYNEHA, adapté à l'appli) :
 * - fond blanc, texte AYNEHA en noir, de droite à gauche ;
 * - en haut : « AYNEHA Words » en orange chaud #FF6600 (pour distinguer ces images de celles
 *   du clavier et du Carnet) ;
 * - en bas : le pseudo (facultatif) et l'horodatage (activable), indépendants l'un de l'autre.
 * L'image est écrite dans le cache de l'appli et partagée par FileProvider : aucune permission.
 */
object Partage {

    private const val LARGEUR = 1080
    private const val MARGE = 72f
    private const val ORANGE_PARTAGE = 0xFFFF6600.toInt()

    /** [paragraphes] : paragraphes -> mots -> points de code (ordre de lecture). */
    fun partager(context: Context, paragraphes: List<List<List<Int>>>, reglages: Reglages) {
        if (paragraphes.all { it.isEmpty() }) {
            Toast.makeText(context, "Rien à partager pour l'instant.", Toast.LENGTH_SHORT).show()
            return
        }
        val image = dessiner(context, paragraphes, reglages.pseudo.trim(), reglages.horodatage)
        envoyer(context, image)
    }

    /** Écrit l'image dans le cache et ouvre le choix de l'application de partage. */
    private fun envoyer(context: Context, image: Bitmap) {
        val dossier = File(context.cacheDir, "partage").apply { mkdirs() }
        dossier.listFiles()?.forEach { it.delete() } // on ne garde que la dernière image
        val nom = "ayneha_words_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(Date()) + ".png"
        val fichier = File(dossier, nom)
        FileOutputStream(fichier).use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()

        val uri = FileProvider.getUriForFile(context, context.packageName + ".partage", fichier)
        val envoi = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(envoi, "Partager l'image AYNEHA").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    /**
     * Image d'un trophée : le mot en AYNEHA en grand, sa transcription et son sens.
     * Même charte que les autres images : fond blanc, « AYNEHA Words » en orange #FF6600 en haut,
     * pseudo et horodatage (facultatifs) en bas.
     */
    fun partagerTrophee(context: Context, mot: Mot, reglages: Reglages) {
        envoyer(context, dessinerTrophee(context, mot, reglages.pseudo.trim(), reglages.horodatage))
    }

    fun dessinerTrophee(context: Context, mot: Mot, pseudo: String, horodatage: Boolean): Bitmap {
        val police = ResourcesCompat.getFont(context, R.font.ayneha_pro) ?: Typeface.DEFAULT
        val titre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PARTAGE; textSize = 54f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sousTitre = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B6B6B.toInt(); textSize = 34f }
        val ay = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = police; color = Color.BLACK; textSize = 190f }
        val latin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PARTAGE; textSize = 64f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sens = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF222222.toInt(); textSize = 44f }
        val pied = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B6B6B.toInt(); textSize = 32f }

        val visuel = Ayneha.visuel(mot.points)
        val r = android.graphics.Rect()
        ay.getTextBounds(visuel, 0, visuel.length, r)
        if (r.width() > LARGEUR - 2 * MARGE) {
            ay.textSize *= (LARGEUR - 2 * MARGE) / r.width()
            ay.getTextBounds(visuel, 0, visuel.length, r)
        }
        val lignesSens = mot.sens.flatMap { couper(it, sens, LARGEUR - 2 * MARGE) }
        val textesPied = listOfNotNull(
            pseudo.takeIf { it.isNotEmpty() },
            if (horodatage) SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date()) else null
        )
        val hauteur = (200f + r.height() + 80f + 90f + lignesSens.size * 58f + 60f + (if (textesPied.isEmpty()) 40f else 120f)).toInt()

        val bmp = Bitmap.createBitmap(LARGEUR, hauteur, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        fun centre(t: String, p: Paint, y: Float) = c.drawText(t, (LARGEUR - p.measureText(t)) / 2f, y, p)

        centre("AYNEHA Words", titre, 96f)
        val trait = Paint().apply { color = ORANGE_PARTAGE; strokeWidth = 4f }
        c.drawLine(LARGEUR * 0.3f, 122f, LARGEUR * 0.7f, 122f, trait)
        centre("Trophée", sousTitre, 172f)

        var y = 210f
        c.drawText(visuel, (LARGEUR - r.width()) / 2f - r.left, y - r.top, ay)
        y += r.height() + 80f
        centre(mot.latin, latin, y)
        y += 80f
        for (l in lignesSens) { centre(l, sens, y); y += 58f }

        if (textesPied.isNotEmpty()) {
            val yp = hauteur - 50f
            c.drawLine(MARGE, yp - 50f, LARGEUR - MARGE, yp - 50f, Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 2f })
            if (pseudo.isNotEmpty()) c.drawText(pseudo, LARGEUR - MARGE - pied.measureText(pseudo), yp, pied)
            if (horodatage) c.drawText(textesPied.last(), MARGE, yp, pied)
        }
        return bmp
    }

    /** Coupe un texte latin en lignes qui tiennent dans [largeur]. */
    private fun couper(texte: String, p: Paint, largeur: Float): List<String> {
        val out = ArrayList<String>()
        var ligne = ""
        for (m in texte.split(" ")) {
            val essai = if (ligne.isEmpty()) m else "$ligne $m"
            if (p.measureText(essai) > largeur && ligne.isNotEmpty()) { out.add(ligne); ligne = m } else ligne = essai
        }
        if (ligne.isNotEmpty()) out.add(ligne)
        return out
    }

    fun dessiner(context: Context, paragraphes: List<List<List<Int>>>, pseudo: String, horodatage: Boolean): Bitmap {
        val police = ResourcesCompat.getFont(context, R.font.ayneha_pro) ?: Typeface.DEFAULT
        val ay = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = police; color = Color.BLACK; textSize = 78f; isFakeBoldText = false
        }
        val titre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PARTAGE; textSize = 54f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val pied = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B6B6B.toInt(); textSize = 32f }

        // Mise en lignes, de droite à gauche : chaque ligne = liste de mots (déjà inversés pour le dessin).
        val largeurUtile = LARGEUR - 2 * MARGE
        val espace = ay.measureText(" ") * 1.4f
        val lignes = ArrayList<List<String>>()
        for (p in paragraphes) {
            var courante = ArrayList<String>()
            var largeur = 0f
            for (m in p) {
                val v = Ayneha.visuel(m)
                val w = ay.measureText(v)
                if (courante.isNotEmpty() && largeur + espace + w > largeurUtile) {
                    lignes.add(courante); courante = ArrayList(); largeur = 0f
                }
                largeur += (if (courante.isEmpty()) 0f else espace) + w
                courante.add(v)
            }
            lignes.add(courante)
        }

        val fm = ay.fontMetrics
        val hauteurLigne = (fm.descent - fm.ascent) * 1.35f
        val hautTitre = 150f
        val textesPied = listOfNotNull(
            pseudo.takeIf { it.isNotEmpty() },
            if (horodatage) SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date()) else null
        )
        val hautPied = if (textesPied.isEmpty()) 60f else 130f
        val hauteur = (hautTitre + lignes.size * hauteurLigne + hautPied + 40f).toInt()

        val bmp = Bitmap.createBitmap(LARGEUR, hauteur, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)

        // En-tête
        val t = "AYNEHA Words"
        c.drawText(t, (LARGEUR - titre.measureText(t)) / 2f, 96f, titre)
        val trait = Paint().apply { color = ORANGE_PARTAGE; strokeWidth = 4f }
        c.drawLine(LARGEUR * 0.3f, 122f, LARGEUR * 0.7f, 122f, trait)

        // Texte AYNEHA, aligné à droite
        var y = hautTitre + 20f - fm.ascent
        for (l in lignes) {
            var x = LARGEUR - MARGE
            for (v in l) {
                val w = ay.measureText(v)
                x -= w
                c.drawText(v, x, y, ay)
                x -= espace
            }
            y += hauteurLigne
        }

        // Pied de page : pseudo à droite, horodatage à gauche
        if (textesPied.isNotEmpty()) {
            val yp = hauteur - 50f
            c.drawLine(MARGE, yp - 50f, LARGEUR - MARGE, yp - 50f, Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 2f })
            if (pseudo.isNotEmpty()) c.drawText(pseudo, LARGEUR - MARGE - pied.measureText(pseudo), yp, pied)
            if (horodatage) c.drawText(textesPied.last(), MARGE, yp, pied)
        }
        return bmp
    }

    /**
     * Image de toute la grille du mot mêlé (version 1.1.0) : la grille avec chaque mot trouvé surligné
     * de sa couleur, puis la liste des mots (couleur, AYNEHA, transcription, sens).
     * Même charte que les autres images : fond blanc, « AYNEHA Words » en orange #FF6600,
     * pseudo et horodatage (facultatifs) en bas.
     */
    fun partagerGrille(
        context: Context, grille: GrilleMots, niveau: NiveauMele, trouves: List<Placement>,
        secondes: Long, reglages: Reglages,
    ) {
        envoyer(context, dessinerGrille(context, grille, niveau, trouves, secondes, reglages.pseudo.trim(), reglages.horodatage))
    }

    private val COULEURS_MOTS = intArrayOf(
        0xFFF07C22.toInt(), 0xFF3E9A72.toInt(), 0xFF2F6FB0.toInt(), 0xFFB0428C.toInt(),
        0xFFC9A227.toInt(), 0xFFD9534F.toInt(), 0xFF6A5ACD.toInt(), 0xFF2A9DB0.toInt(),
    )

    fun dessinerGrille(
        context: Context, grille: GrilleMots, niveau: NiveauMele, trouves: List<Placement>,
        secondes: Long, pseudo: String, horodatage: Boolean,
    ): Bitmap {
        val police = ResourcesCompat.getFont(context, R.font.ayneha_pro) ?: Typeface.DEFAULT
        val titre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PARTAGE; textSize = 54f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sousTitre = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B6B6B.toInt(); textSize = 32f }
        val lettre = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = police; color = Color.BLACK }
        val ayListe = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = police; color = Color.BLACK; textSize = 70f }
        val latin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PARTAGE; textSize = 38f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sens = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF222222.toInt(); textSize = 30f }
        val pied = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6B6B6B.toInt(); textSize = 32f }
        val traitGris = Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 2f; style = Paint.Style.STROKE }

        val n = grille.taille
        val cote = (LARGEUR - 2 * MARGE) / n
        val hautGrille = 200f
        val hauteurLigneMot = 120f
        val textesPied = listOfNotNull(
            pseudo.takeIf { it.isNotEmpty() },
            if (horodatage) SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date()) else null
        )
        val hauteur = (hautGrille + cote * n + 50f + trouves.size * hauteurLigneMot + (if (textesPied.isEmpty()) 40f else 130f)).toInt()

        val bmp = Bitmap.createBitmap(LARGEUR, hauteur, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        fun centre(t: String, p: Paint, y: Float) = c.drawText(t, (LARGEUR - p.measureText(t)) / 2f, y, p)
        centre("AYNEHA Words", titre, 96f)
        val temps = "%d:%02d".format(secondes / 60, secondes % 60)
        centre("Mot mêlé · ${niveau.nom} ${n}×${n} · ${trouves.size} mots trouvés sur ${grille.placements.size} · $temps", sousTitre, 150f)

        // Surlignage des mots trouvés (bandes de couleur transparentes)
        trouves.forEachIndexed { i, p ->
            val coul = COULEURS_MOTS[i % COULEURS_MOTS.size]
            val bande = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (coul and 0x00FFFFFF) or 0x55000000
                strokeWidth = cote * 0.78f; strokeCap = Paint.Cap.ROUND
            }
            val a = p.cases.first(); val b = p.cases.last()
            c.drawLine(
                MARGE + (a.col + 0.5f) * cote, hautGrille + (a.ligne + 0.5f) * cote,
                MARGE + (b.col + 0.5f) * cote, hautGrille + (b.ligne + 0.5f) * cote, bande
            )
        }
        // Cases et lettres
        val rect = android.graphics.Rect()
        for (l in 0 until n) for (col in 0 until n) {
            val x0 = MARGE + col * cote; val y0 = hautGrille + l * cote
            c.drawRect(x0, y0, x0 + cote, y0 + cote, traitGris)
            val s = Ayneha.str(grille.lettres[l][col])
            lettre.textSize = cote * 0.62f
            lettre.getTextBounds(s, 0, s.length, rect)
            val trop = maxOf(rect.width() / (cote * 0.86f), rect.height() / (cote * 0.86f))
            if (trop > 1f) { lettre.textSize /= trop; lettre.getTextBounds(s, 0, s.length, rect) }
            c.drawText(s, x0 + (cote - rect.width()) / 2f - rect.left, y0 + (cote - rect.height()) / 2f - rect.top, lettre)
        }

        // Liste des mots trouvés : couleur et AYNEHA à droite, transcription et sens à gauche
        var y = hautGrille + cote * n + 50f
        trouves.forEachIndexed { i, p ->
            val coul = Paint().apply { color = COULEURS_MOTS[i % COULEURS_MOTS.size] }
            c.drawRoundRect(LARGEUR - MARGE - 16f, y + 18f, LARGEUR - MARGE, y + 70f, 4f, 4f, coul)
            val v = Ayneha.visuel(p.mot.points)
            ayListe.textSize = 70f
            val maxAy = LARGEUR * 0.45f
            if (ayListe.measureText(v) > maxAy) ayListe.textSize *= maxAy / ayListe.measureText(v)
            ayListe.getTextBounds(v, 0, v.length, rect)
            c.drawText(v, LARGEUR - MARGE - 32f - ayListe.measureText(v), y + 44f - rect.exactCenterY(), ayListe)
            c.drawText(p.mot.latin, MARGE, y + 44f, latin)
            val s = p.mot.sens.joinToString(" - ")
            var t = s
            while (t.length > 3 && sens.measureText(t) > LARGEUR * 0.45f) t = t.dropLast(2)
            c.drawText(if (t == s) t else t.trimEnd() + "…", MARGE, y + 90f, sens)
            y += hauteurLigneMot
        }

        if (textesPied.isNotEmpty()) {
            val yp = hauteur - 50f
            c.drawLine(MARGE, yp - 50f, LARGEUR - MARGE, yp - 50f, Paint().apply { color = 0xFFDDDDDD.toInt(); strokeWidth = 2f })
            if (pseudo.isNotEmpty()) c.drawText(pseudo, LARGEUR - MARGE - pied.measureText(pseudo), yp, pied)
            if (horodatage) c.drawText(textesPied.last(), MARGE, yp, pied)
        }
        return bmp
    }
}
