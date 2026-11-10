// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS
package com.maigus.aynehawords

import org.junit.Assert.assertTrue
import org.junit.Test

class MotsTest {
    @Test
    fun tousLesMotsSontEnAyneha() {
        val longueurs = HashMap<Int, Int>()
        for (m in Mots.TOUS) {
            assertTrue("${m.latin} : vide", m.points.isNotEmpty())
            for (cp in m.points) assertTrue("${m.latin} : caractère hors AYNEHA ${cp.toString(16)}", Ayneha.estAyneha(cp))
            longueurs[m.longueur] = (longueurs[m.longueur] ?: 0) + 1
        }
        println("Longueurs (cases) : " + longueurs.toSortedMap())
        println("Thèmes : " + Mots.TOUS.groupingBy { it.theme }.eachCount())
    }
}

class JeuxTest {
    @Test
    fun grillesValides() {
        for (niveau in NiveauMele.values()) for (theme in listOf<String?>(null) + Mots.THEMES) {
            repeat(30) { essai ->
                val g = MotMele.generer(Mots.duTheme(theme), niveau, kotlin.random.Random(essai * 31 + niveau.ordinal))
                if (g.placements.size < 3) println("Peu de mots : $theme / ${niveau.nom} -> ${g.placements.size}")
                for (p in g.placements) {
                    assertTrue(p.direction in niveau.directions)
                    // le mot se relit bien à sa place, dans le sens de lecture
                    assertTrue(p.cases.map { g.lettre(it) } == p.mot.points)
                    // et le tracé du joueur dans le bon sens le trouve
                    val t = MotMele.verifier(g, p.cases, emptySet())
                    assertTrue("${p.mot.latin}", t is Trace.Trouve)
                    // à l'envers : rappel du sens de lecture (sauf palindrome)
                    if (p.mot.points != p.mot.points.reversed()) {
                        val inv = MotMele.verifier(g, p.cases.reversed(), emptySet())
                        assertTrue(inv is Trace.AlEnvers || inv is Trace.Trouve)
                    }
                }
                for (l in 0 until g.taille) for (c in 0 until g.taille) assertTrue(Ayneha.estAyneha(g.lettres[l][c]))
            }
        }
    }

    @Test
    fun melange() {
        for (n in NiveauMelange.values()) for (theme in listOf<String?>(null) + Mots.THEMES) {
            val s = MotMelange.serie(Mots.duTheme(theme), n)
            println("Mélange ${n.nom} / $theme : ${s.size} mots")
            s.forEach { m ->
                assertTrue(m.longueur in n.min..n.max)
                val x = MotMelange.melanger(m.points)
                assertTrue(x.sorted() == m.points.sorted())
            }
        }
    }

    @Test
    fun alignement() {
        val a = Case(2, 5)
        assertTrue(MotMele.aligner(a, Case(2, 1), 8) == Case(2, 1))
        assertTrue(MotMele.aligner(a, Case(6, 4), 8) == Case(6, 5))
        assertTrue(MotMele.aligner(a, Case(5, 2), 8) == Case(5, 2))
        assertTrue(MotMele.casesEntre(a, Case(4, 2)) == null)
        assertTrue(MotMele.casesEntre(a, Case(4, 3))!!.size == 3)
    }
}
