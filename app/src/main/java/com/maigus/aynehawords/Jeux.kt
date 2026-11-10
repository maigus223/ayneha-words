// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
// AYNEHA Words - logiciel conçu et développé par Mahamadou Issiaka MAIGA (MAIGUS)
// Écriture AYNEHA conçue et créée par Mahamadou Issiaka MAIGA (MAIGUS)
package com.maigus.aynehawords

import kotlin.random.Random

/*
 * Logique des deux jeux, sans dépendance à Android (testée à part, voir test/).
 * Une case = un point de code AYNEHA (lettre avec son accent éventuel).
 */

/** Sens dans lequel un mot est caché dans la grille. L'AYNEHA se lit de droite à gauche. */
enum class Direction(val dl: Int, val dc: Int, val nom: String) {
    DROITE_GAUCHE(0, -1, "de droite à gauche"),
    HAUT_BAS(1, 0, "de haut en bas"),
    DIAGONALE(1, -1, "en diagonale (vers le bas, de droite à gauche)"),
}

/** Niveaux du mot mêlé. */
enum class NiveauMele(val nom: String, val taille: Int, val nombre: Int, val directions: List<Direction>) {
    DEBUTANT("Débutant", 6, 4, listOf(Direction.DROITE_GAUCHE, Direction.HAUT_BAS)),
    MOYEN("Moyen", 8, 6, listOf(Direction.DROITE_GAUCHE, Direction.HAUT_BAS, Direction.DIAGONALE)),
    EXPERT("Expert", 10, 8, listOf(Direction.DROITE_GAUCHE, Direction.HAUT_BAS, Direction.DIAGONALE)),
}

/** Niveaux du mot mélangé (longueur des mots en lettres AYNEHA). */
enum class NiveauMelange(val nom: String, val min: Int, val max: Int) {
    FACILE("Facile", 2, 3),
    MOYEN("Moyen", 4, 5),
    DIFFICILE("Difficile", 6, 30),
}

data class Case(val ligne: Int, val col: Int)

/** Un mot posé dans la grille. */
data class Placement(val mot: Mot, val depart: Case, val direction: Direction) {
    val cases: List<Case> = List(mot.longueur) { i ->
        Case(depart.ligne + i * direction.dl, depart.col + i * direction.dc)
    }
}

class GrilleMots(val taille: Int, val lettres: Array<IntArray>, val placements: List<Placement>) {
    fun lettre(c: Case): Int = lettres[c.ligne][c.col]
}

/** Résultat d'un tracé du doigt sur la grille. */
sealed class Trace {
    data class Trouve(val placement: Placement, val cases: List<Case>) : Trace()
    /** Le bon mot, mais tracé à l'envers : on rappelle le sens de lecture. */
    object AlEnvers : Trace()
    object Rien : Trace()
}

object MotMele {

    /** Cases d'un tracé en ligne droite (horizontal, vertical ou diagonal), sinon null. */
    fun casesEntre(a: Case, b: Case): List<Case>? {
        val dl = b.ligne - a.ligne
        val dc = b.col - a.col
        if (dl != 0 && dc != 0 && kotlin.math.abs(dl) != kotlin.math.abs(dc)) return null
        val n = maxOf(kotlin.math.abs(dl), kotlin.math.abs(dc))
        val sl = Integer.signum(dl)
        val sc = Integer.signum(dc)
        return List(n + 1) { i -> Case(a.ligne + i * sl, a.col + i * sc) }
    }

    /** Ramène un point quelconque du doigt sur la ligne droite la plus proche depuis [a]. */
    fun aligner(a: Case, b: Case, taille: Int): Case {
        val dl = b.ligne - a.ligne
        val dc = b.col - a.col
        val adl = kotlin.math.abs(dl)
        val adc = kotlin.math.abs(dc)
        val c = when {
            adl == 0 || adc == 0 -> b
            adl >= 2 * adc -> Case(b.ligne, a.col)
            adc >= 2 * adl -> Case(a.ligne, b.col)
            else -> {
                val n = minOf(adl, adc)
                Case(a.ligne + n * Integer.signum(dl), a.col + n * Integer.signum(dc))
            }
        }
        return Case(c.ligne.coerceIn(0, taille - 1), c.col.coerceIn(0, taille - 1))
    }

    /**
     * Vérifie un tracé : les lettres lues dans l'ordre du tracé doivent former un mot pas encore
     * trouvé. Un mot qui apparaît par hasard ailleurs dans la grille compte aussi.
     */
    fun verifier(grille: GrilleMots, cases: List<Case>, dejaTrouves: Set<Placement>): Trace {
        if (cases.size < 2) return Trace.Rien
        val lu = cases.map { grille.lettre(it) }
        val restants = grille.placements.filter { it !in dejaTrouves }
        restants.firstOrNull { it.mot.points == lu }?.let { return Trace.Trouve(it, cases) }
        if (restants.any { it.mot.points == lu.asReversed() }) return Trace.AlEnvers
        return Trace.Rien
    }

    /** Fabrique une grille avec jusqu'à [niveau].nombre mots tirés de [candidats]. */
    fun generer(candidats: List<Mot>, niveau: NiveauMele, rnd: Random = Random.Default): GrilleMots {
        val n = niveau.taille
        val grille = Array(n) { IntArray(n) { 0 } }
        val places = ArrayList<Placement>()
        val vus = HashSet<List<Int>>()
        val possibles = candidats.filter { it.longueur in 2..n }.shuffled(rnd)

        for (mot in possibles) {
            if (places.size >= niveau.nombre) break
            // Pas deux mots de même écriture, ni un mot caché dans un autre (ambiguïté).
            if (mot.points in vus) continue
            if (vus.any { contient(it, mot.points) || contient(mot.points, it) }) continue
            val p = poser(grille, mot, niveau.directions, rnd) ?: continue
            places.add(p)
            vus.add(mot.points)
        }

        // Cases vides : lettres tirées au hasard parmi celles des mots du jeu (même fréquence).
        val reserve = candidats.flatMap { it.points }.ifEmpty { listOf(Ayneha.lettre("A").base) }
        for (l in 0 until n) for (c in 0 until n) if (grille[l][c] == 0) grille[l][c] = reserve[rnd.nextInt(reserve.size)]
        return GrilleMots(n, grille, places)
    }

    private fun contient(grand: List<Int>, petit: List<Int>): Boolean =
        petit.size < grand.size && grand.windowed(petit.size).any { it == petit }

    private fun poser(g: Array<IntArray>, mot: Mot, dirs: List<Direction>, rnd: Random): Placement? {
        val n = g.size
        repeat(300) {
            val d = dirs[rnd.nextInt(dirs.size)]
            val p = Placement(mot, Case(rnd.nextInt(n), rnd.nextInt(n)), d)
            val ok = p.cases.withIndex().all { (i, c) ->
                c.ligne in 0 until n && c.col in 0 until n &&
                    (g[c.ligne][c.col] == 0 || g[c.ligne][c.col] == mot.points[i])
            }
            if (ok) {
                p.cases.forEachIndexed { i, c -> g[c.ligne][c.col] = mot.points[i] }
                return p
            }
        }
        return null
    }
}

object MotMelange {

    /** Série de mots pour une partie (10 au plus), sans doublon d'écriture. */
    fun serie(candidats: List<Mot>, niveau: NiveauMelange, rnd: Random = Random.Default, nombre: Int = 10): List<Mot> =
        candidats.filter { it.longueur in niveau.min..niveau.max }
            .distinctBy { it.points }
            .shuffled(rnd)
            .take(nombre)

    /** Lettres mélangées (jamais dans l'ordre du mot, quand c'est possible). */
    fun melanger(points: List<Int>, rnd: Random = Random.Default): List<Int> {
        if (points.size < 2 || points.toSet().size == 1) return points
        var m = points.shuffled(rnd)
        var essais = 0
        while (m == points && essais++ < 20) m = points.shuffled(rnd)
        return m
    }

    /** Points gagnés pour un mot : 10, moins 3 par indice, jamais moins de 2. */
    fun points(indices: Int): Int = (10 - 3 * indices).coerceAtLeast(2)
}
