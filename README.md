# AYNEHA Words - application Android

Jeux de mots en écriture **AYNEHA** (langue songhay), conçue et créée par
**Mahamadou Issiaka MAIGA (MAIGUS)**. Logiciel conçu et développé par MAIGUS.

Entièrement hors connexion (seule exception : la mise à jour depuis ayneha.org, quand on tire le
bandeau de l'accueil vers le bas). Construite sur la base d'AYNEHA School (même moteur de
transcription, même police `ayneha_pro.ttf`, même thème bleu nuit et orange).

## Ouvrir et compiler

1. Android Studio : **File → Open** → choisir le dossier `ayneha-words`.
2. Laisser Gradle se synchroniser (AGP 8.1.4, Kotlin 1.9.22, Compose BOM 2024.02.00, Gradle 8.4, JDK 17).
3. **Build → Clean Project**, puis lancer sur un téléphone (Android 8.0 / API 26 minimum).

Paquet : `com.maigus.aynehawords` - version 1.1.0 (versionCode 2).

## Les jeux

| Écran | Ce qu'il contient |
|---|---|
| Accueil | Tient sur un écran : petite grille (logo), « AYNEHA Words », Mot mélangé, Mot mêlé, Mes trophées, À propos, Réglages, « By MAIGUS » |
| Mot mélangé | Le sens du mot est donné, ses lettres AYNEHA sont mélangées : on les touche pour les remettre dans l'ordre, de droite à gauche. Série de 10 mots, 10 points par mot (moins 3 par indice). Niveaux : Facile (2-3 lettres), Moyen (4-5), Difficile (6 et plus) |
| Mot mêlé | Des mots AYNEHA sont cachés dans une grille. On les trace du doigt depuis leur première lettre : de droite à gauche, de haut en bas, ou en diagonale (vers le bas, de droite à gauche). Débutant 6×6 (4 mots, sans diagonale), Moyen 8×8 (6 mots), Expert 10×10 (8 mots). Un mot tracé à l'envers n'est pas validé : l'appli rappelle le sens de lecture |
| Partager la grille | À la fin d'un mot mêlé : image de toute la grille, chaque mot trouvé surligné de sa couleur, avec la liste des mots (AYNEHA, transcription, sens) |
| Trophée | Quand un mot est trouvé et bien tracé, sa **transcription** et son **sens** apparaissent comme un trophée (carte animée, rayons de soleil). Bouton « Partager » : image du trophée |
| Mes trophées | La collection des mots trouvés, par thème, avec la progression (ex. 37 sur 399) |
| Réglages | Thème (automatique, clair, sombre), pseudo et horodatage des images partagées |
| À propos | Les jeux, les mots, la confidentialité, la licence, le contact |

Chaque case de grille = une lettre AYNEHA avec son accent éventuel (un point de code de la plage
U+10FF7C - U+10FFDD). L'AYNEHA de chaque mot est calculée par `Transcripteur.kt` (copie de celui
d'AYNEHA School).

## Les mots (`Mots.kt`)

Fichier généré à partir du lexique de référence de l'auteur, « LEXIQUE-GLOBAL-LATIN-SONGHAY-04-AYNEHA »
(lexique 04, décembre 2026) : environ 1 030 mots, en 31 thèmes (ceux du lexique, plus « Localités du Mali »).

- L'écriture AYNEHA de chaque mot est celle du lexique 04 (aucun recalcul).
- Les variantes écrites ensemble (« cɛrɛ, baakaw ») deviennent des mots séparés.
- Les verbes sont donnés sans « ka » (« ka ŋaa » -> « ŋaa »).
- Les expressions en plusieurs mots et les noms avec un trait d'union sont écartés : une case = une lettre.
- Le thème « Lexique informatique » (approximations des applis) n'est **pas** utilisé.
- Les mots de même écriture sont fusionnés : tous leurs sens s'affichent ensemble.

## Tests

`app/src/test` : tous les mots donnent bien de l'AYNEHA, chaque grille générée contient ses mots
à la bonne place et dans le sens de lecture, le mélange garde les mêmes lettres.

## Licence

GPL v3 ou ultérieure. Police AYNEHA : SIL Open Font License 1.1.
