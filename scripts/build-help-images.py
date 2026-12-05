#!/usr/bin/env python3
# Maths11 - images de l'aide intégrée.
#
# Copyright (C) 2026 Les contributeurs de Maths11
# https://github.com/toto42perso-droid/Maths11
#
# Ce fichier fait partie de Maths11, logiciel dérivé de MathEOS. Il est distribué sous les termes de la
# licence publique générale GNU (GPL) version 3, avec les conditions additionnelles de MathEOS
# (voir LICENSE.TXT et LICENSE_FR.TXT).
"""Fabrique les images de l'aide (Langues/<langue>/aide/images/<theme>/) à partir de captures d'écran.

Les captures sont celles de la fenêtre de Maths11, de 1092 x 614 points, placée en haut à gauche de
l'écran, dans chaque thème (clair, sombre) et chaque langue (fr, en) :

    <dossier>/h-<theme>-<langue>-fenetre.png     un cahier de cours avec quelques lignes
    <dossier>/h-<theme>-<langue>-claviers.png    caractères spéciaux et clavier numérique ouverts
    <dossier>/h-<theme>-<langue>-cahiers.png     Fichier > Mes cahiers...
    <dossier>/h-<theme>-<langue>-affichage.png   Options > Affichage...
    <dossier>/h-<theme>-<langue>-outils.png      l'espace des outils, onglet Géométrie, avec un triangle

Le script les recadre, les réduit et y pose les repères numérotés que les pages de l'aide commentent.
Les pages donnent la largeur et la hauteur de chaque image : les essais (AideTest) vérifient qu'elles
correspondent aux fichiers produits ici.

Usage : python3 scripts/build-help-images.py <dossier des captures>
Dépendance : Pillow.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

RACINE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FENETRE = (0, 0, 1092, 614)
LARGEUR = 700
POLICE = os.path.join(RACINE, 'images', 'Lato-Regular.ttf')

# Couleur des repères : la couleur d'accentuation de chaque thème, et l'encre du chiffre.
REPERES = {'clair': ((0x0f, 0x6c, 0xbd), (255, 255, 255)), 'sombre': ((0x4c, 0xc2, 0xff), (0x10, 0x10, 0x10))}

# Emplacement des dialogues dans la capture (x, y, largeur, hauteur) : il dépend de la longueur des libellés.
DIALOGUES = {
    'fr': {'cahiers': (80, 98, 932, 418), 'affichage': (137, 114, 817, 385)},
    'en': {'cahiers': (83, 98, 925, 418), 'affichage': (206, 114, 680, 385)},
}


def reduire(image, echelle):
    taille = (round(image.width * echelle), round(image.height * echelle))
    return image.resize(taille, Image.LANCZOS)


def poser(image, theme, reperes, traits=()):
    """Pose des pastilles numérotées (numéro, x, y) et des traits (x1, y1, x2, y2), en points de l'image."""
    fond, encre = REPERES[theme]
    k = 4  # dessin agrandi puis réduit, pour des bords lisses
    calque = Image.new('RGBA', (image.width * k, image.height * k), (0, 0, 0, 0))
    d = ImageDraw.Draw(calque)
    police = ImageFont.truetype(POLICE, 15 * k)
    for (x1, y1, x2, y2) in traits:
        d.line((x1 * k, y1 * k, x2 * k, y2 * k), fill=fond + (255,), width=2 * k)
    r = 11
    for (numero, x, y) in reperes:
        d.ellipse(((x - r) * k, (y - r) * k, (x + r) * k, (y + r) * k), fill=fond + (255,), outline=encre + (255,), width=k)
        d.text((x * k, y * k - k), str(numero), font=police, fill=encre + (255,), anchor='mm', stroke_width=k // 3, stroke_fill=encre + (255,))
    calque = calque.resize(image.size, Image.LANCZOS)
    resultat = image.convert('RGBA')
    resultat.alpha_composite(calque)
    return resultat.convert('RGB')


def fabriquer(captures, theme, langue):
    def capture(nom):
        return Image.open(os.path.join(captures, 'h-%s-%s-%s.png' % (theme, langue, nom))).convert('RGB')

    def disponible(nom):
        # Une capture absente laisse en place les images qui en dépendent : on peut n'en refaire qu'une partie.
        present = os.path.isfile(os.path.join(captures, 'h-%s-%s-%s.png' % (theme, langue, nom)))
        if not present:
            print('capture absente, images gardées : h-%s-%s-%s.png' % (theme, langue, nom))
        return present

    e = LARGEUR / 1092.0
    images = {}

    def p(x, y):  # point de la fenêtre -> point de l'image réduite
        return (round(x * e), round(y * e))

    # La fenêtre : menus, barre d'outils, onglets, page, barre du bas.
    if disponible('fenetre'):
        image = reduire(capture('fenetre').crop(FENETRE), e)
        images['fenetre'] = poser(image, theme, [(1, *p(555, 50)), (2, *p(766, 95)), (3, *p(840, 140)), (4, *p(546, 340)), (5, *p(462, 592))])

        # La barre d'outils d'un cahier : une accolade et un numéro sous chaque groupe de boutons.
        haut, bas = 68, 122
        bande = reduire(capture('fenetre').crop((0, haut, 1092, bas)), e)
        image = Image.new('RGB', (bande.width, bande.height + 34), bande.getpixel((2, 2)))
        image.paste(bande, (0, 0))
        groupes = [(8, 168), (192, 294), (318, 398), (408, 510), (520, 624), (634, 682), (908, 958), (980, 1082)]
        reperes, traits = [], []
        y = bande.height + 3
        for numero, (gauche, droite) in enumerate(groupes, 1):
            g, dr = round(gauche * e), round(droite * e)
            traits.append((g, y, dr, y))
            reperes.append((numero, (g + dr) // 2, y + 17))
        images['barre-texte'] = poser(image, theme, reperes, traits)

    # Caractères spéciaux et clavier numérique.
    if disponible('claviers'):
        images['claviers'] = reduire(capture('claviers').crop((500, 70, 1092, 614)), 0.64)

    # Mes cahiers et Affichage : le dialogue seul.
    if disponible('cahiers'):
        x, y, l, h = DIALOGUES[langue]['cahiers']
        images['cahiers'] = reduire(capture('cahiers').crop((x, y, x + l, y + h)), 560.0 / l)
    if disponible('affichage'):
        x, y, l, h = DIALOGUES[langue]['affichage']
        images['affichage'] = reduire(capture('affichage').crop((x, y, x + l, y + h)), 700.0 / 817)

    # L'espace des outils : onglets, barre de l'outil, Nouveau, Insérer, flèche de retour.
    if disponible('outils'):
        image = reduire(capture('outils').crop(FENETRE), e)
        reperes = [(1, *p(560, 140)), (2, *p(680, 141)), (3, *p(876, 141)), (4, *p(1008, 141)), (5, *p(462, 592))]
        traits = [(*p(x, 121), *p(x, 132)) for x in (680, 876, 1008)]
        images['outils'] = poser(image, theme, reperes, traits)

    dossier = os.path.join(RACINE, 'Langues', langue, 'aide', 'images', theme)
    os.makedirs(dossier, exist_ok=True)
    for nom, image in sorted(images.items()):
        # 96 couleurs suffisent à des captures d'interface et divisent le poids par trois.
        image = image.quantize(colors=96, method=Image.MEDIANCUT, dither=Image.NONE)
        chemin = os.path.join(dossier, nom + '.png')
        image.save(chemin, optimize=True)
        print('%s %dx%d %d octets' % (os.path.relpath(chemin, RACINE), image.width, image.height, os.path.getsize(chemin)))


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    for theme in ('clair', 'sombre'):
        for langue in ('fr', 'en'):
            fabriquer(sys.argv[1], theme, langue)


if __name__ == '__main__':
    main()
