#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Maths11 - generates the icon set of the modern themes (light and dark).

Every icon is described once, as a small SVG drawing on a 24 x 24 grid whose
colours are roles (ink, accent, paper...). The script renders the drawings
twice, with the light palette and with the dark palette, into
images/moderne/clair and images/moderne/sombre.

Icons shown on the page of a notebook (controls around a table) stay on light
paper in both themes: they are rendered with the light palette in both sets.

Requirements (development only, nothing is needed at run time):
    pip install resvg-py pillow
Usage, from the repository root:
    python3 scripts/generate-modern-icons.py            # images only
    python3 scripts/generate-modern-icons.py --themes   # images + icon lists of the two theme files

This file is part of Maths11, a fork of MathEOS, distributed under the
GNU General Public License version 3 with the additional terms of MathEOS
(see LICENSE.TXT and LICENSE_FR.TXT).
"""
import io
import os
import sys

import resvg_py
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'images', 'moderne')
FONT = os.path.join(ROOT, 'images', 'Lato-Regular.ttf')

PALETTES = {
    'clair': dict(fg='#242424', mute='#7a7a7a', paper='#ffffff', on='#ffffff',
                  acc='#0f6cbd', accf='#d3e6f8', green='#0e7a0d', greenf='#d9efd8',
                  red='#c42b1c', redf='#f8dcd9', pen='#c25e00', penf='#fbe2c6',
                  yellow='#e8a600', purple='#8a3fc7'),
    'sombre': dict(fg='#f0f0f0', mute='#a3a3a3', paper='#2e2e2e', on='#1b1b1b',
                   acc='#4cc2ff', accf='#153e59', green='#6ccb5f', greenf='#1e3f1b',
                   red='#ff7b84', redf='#4d2125', pen='#ffb454', penf='#4b3315',
                   yellow='#fcd53f', purple='#c9a0f5'),
}

SW = 1.7            # default stroke width, in grid units
P = PALETTES['clair']
MASK = False        # True while a drawing is rendered as a cut-out mask
CUT = 2.4           # width of the gap cut around a badge


def C(role):
    if role is None or role == 'none':
        return 'none'
    if MASK:
        return 'black'
    return P.get(role, role)


def _w(w):
    return (w + CUT) if MASK else w


def p(d, c='fg', w=SW, f=None, dash=None):
    fill = C(f)
    extra = ' stroke-dasharray="%s"' % dash if dash else ''
    return '<path d="%s" stroke="%s" stroke-width="%.2f" fill="%s"%s/>' % (d, C(c), _w(w), fill, extra)


def fillp(d, c='fg'):
    if MASK:
        return '<path d="%s" fill="black" stroke="black" stroke-width="%.2f"/>' % (d, CUT)
    return '<path d="%s" fill="%s" stroke="none"/>' % (d, C(c))


def line(x1, y1, x2, y2, c='fg', w=SW, dash=None):
    return p('M%s %s L%s %s' % (x1, y1, x2, y2), c, w, dash=dash)


def circ(cx, cy, r, c='fg', w=SW, f=None):
    return '<circle cx="%s" cy="%s" r="%s" stroke="%s" stroke-width="%.2f" fill="%s"/>' % (cx, cy, r, C(c), _w(w), C(f))


def dot(cx, cy, r, c='fg'):
    if MASK:
        return '<circle cx="%s" cy="%s" r="%s" fill="black" stroke="black" stroke-width="%.2f"/>' % (cx, cy, r, CUT)
    return '<circle cx="%s" cy="%s" r="%s" fill="%s" stroke="none"/>' % (cx, cy, r, C(c))


def rect(x, y, w, h, r=0, c='fg', sw=SW, f=None, dash=None):
    extra = ' stroke-dasharray="%s"' % dash if dash else ''
    return '<rect x="%s" y="%s" width="%s" height="%s" rx="%s" stroke="%s" stroke-width="%.2f" fill="%s"%s/>' % (
        x, y, w, h, r, C(c), _w(sw), C(f), extra)


def txt(s, x, y, size, c='fg', bold=0.0, italic=False, anchor='middle'):
    tr = ' transform="translate(%s %s) skewX(-13) translate(%s %s)"' % (x, y, -x, -y) if italic else ''
    stroke = ' stroke="%s" stroke-width="%.2f" stroke-linejoin="round"' % (C(c), _w(bold)) if (bold or MASK) else ' stroke="none"'
    return '<text x="%s" y="%s" font-family="Lato" font-size="%s" text-anchor="%s" fill="%s"%s%s>%s</text>' % (
        x, y, size, anchor, C(c), stroke, tr, s)


def over(base, badge):
    """Draws badge() above base() and cuts a gap around it in the base."""
    global MASK
    b = base() if callable(base) else base
    top = badge()
    MASK = True
    try:
        hole = badge()
    finally:
        MASK = False
    return ('<mask id="k" maskUnits="userSpaceOnUse" x="-4" y="-4" width="32" height="48">'
            '<rect x="-4" y="-4" width="32" height="48" fill="white"/>%s</mask>'
            '<g mask="url(#k)">%s</g>%s' % (hole, b, top))


# ---------------------------------------------------------------- shared shapes

def doc(x=3.5, y=2.5, w=12.5, h=18.5, fold=4.0, lines='mute', fill='paper', c='fg', n=3):
    d = ('M%s %s H%s L%s %s V%s a1.6 1.6 0 0 1 -1.6 1.6 H%s a1.6 1.6 0 0 1 -1.6 -1.6 V%s a1.6 1.6 0 0 1 1.6 -1.6 Z'
         % (x + 1.6, y, x + w - fold, x + w, y + fold, y + h - 1.6, x + 1.6, y + 1.6))
    s = p(d, c, f=fill) + p('M%s %s V%s H%s' % (x + w - fold, y, y + fold, x + w), c)
    if lines:
        for i in range(n):
            yy = y + 8.2 + 3.4 * i
            s += line(x + 3, yy, x + w - 3, yy, lines, 1.5)
    return s


def soldoc(**kw):
    """A document holding a solution: a green tick instead of text lines."""
    return doc(lines=None, **kw) + p('M6.6 13.2 L9 15.6 L13 10.6', 'green', 2.0)


def badge_plus(cx=18, cy=17.5, r=4.6, c='green'):
    return dot(cx, cy, r, c) + line(cx - 2.3, cy, cx + 2.3, cy, 'on', 1.7) + line(cx, cy - 2.3, cx, cy + 2.3, 'on', 1.7)


def badge_cross(cx=18, cy=17.5, r=4.6, c='red'):
    return dot(cx, cy, r, c) + line(cx - 1.7, cy - 1.7, cx + 1.7, cy + 1.7, 'on', 1.7) + line(cx + 1.7, cy - 1.7, cx - 1.7, cy + 1.7, 'on', 1.7)


def arrow_out(c='acc', y=13.5):
    return line(12.5, y, 21, y, c, 2.0) + p('M17.8 %s L21.3 %s L17.8 %s' % (y - 3.4, y, y + 3.4), c, 2.0)


def arrow_in(c='green', y=13.5):
    return line(22, y, 13.6, y, c, 2.0) + p('M17 %s L13.5 %s L17 %s' % (y - 3.4, y, y + 3.4), c, 2.0)


def pencil():
    return (p('M17.4 8 L20.9 11.5 L13.4 19 L9.4 20 L10.4 16 Z', 'pen', 1.6, 'penf')
            + line(15.6, 9.8, 19.1, 13.3, 'pen', 1.4))


def big_check(c='green'):
    return p('M10.8 15.6 L14.2 19 L21 11.2', c, 2.5)


def floppy(c='acc', f='accf', w=SW):
    return (p('M5.2 3.5 H15.8 L20.5 8.2 V18.8 a1.7 1.7 0 0 1 -1.7 1.7 H5.2 a1.7 1.7 0 0 1 -1.7 -1.7 V5.2 a1.7 1.7 0 0 1 1.7 -1.7 Z', c, w, f)
            + p('M7.6 3.5 V8 H14.4 V3.5', c, w) + p('M7 20.5 V13.6 H17 V20.5', c, w))


def palette():
    return (p('M12 3.2 C6.9 3.2 3 6.9 3 11.6 C3 16.2 6.8 20.2 11.8 20.2 C13.3 20.2 14 19.3 14 18.3 '
              'C14 17.4 13.3 16.9 13.3 15.9 C13.3 14.8 14.2 14.1 15.3 14.1 H17.1 C19.3 14.1 21 12.5 21 10.3 '
              'C21 6.3 17 3.2 12 3.2 Z', f='paper')
            + dot(7.6, 9.2, 1.45, 'red') + dot(11.8, 6.9, 1.45, 'yellow') + dot(16.3, 8.8, 1.45, 'green') + dot(7.2, 13.6, 1.45, 'acc'))


def grid():
    return (rect(3, 4, 15.5, 13.5, 1.6, f='paper') + line(3, 8.5, 18.5, 8.5, w=1.4)
            + line(8.2, 4, 8.2, 17.5, w=1.4) + line(13.4, 4, 13.4, 17.5, w=1.4))


def prop_arrow(c='acc'):
    return p('M3.5 16.5 C5.5 6.5 15.5 5 19.4 12.6', c, 2.0) + p('M20.6 7.4 L19.6 12.9 L14.3 11.6', c, 2.0)


def magnifier(sign=None):
    s = circ(10.3, 10.3, 6.6, f='paper') + line(15.3, 15.3, 20.6, 20.6, w=2.3)
    if sign:
        s += line(7.4, 10.3, 13.2, 10.3, 'acc', 1.9)
    if sign == '+':
        s += line(10.3, 7.4, 10.3, 13.2, 'acc', 1.9)
    return s


def down_arrow(c='green', w=2.9):
    return line(12, 4, 12, 19, c, w) + p('M5.6 12.8 L12 19.4 L18.4 12.8', c, w)


def halo(state):
    """Background of the controls drawn on the page: hovered or pressed."""
    if state == 'r':
        return dot(12, 12, 11.6, '#dbe9f7')
    if state == 's':
        return dot(12, 12, 11.6, '#a9cdf0')
    return ''


def keyboard(c='fg', f='paper'):
    s = rect(2, 5.5, 20, 13, 2.6, c, f=f)
    for yy in (9.2, 12.2):
        for xx in (5.6, 8.8, 12, 15.2, 18.4):
            s += dot(xx, yy, 0.95, c)
    return s + line(8, 15.4, 16, 15.4, c, 1.6)


def md_logo():
    return (rect(2, 9, 17, 11.5, 2.2, f='paper') + p('M5.2 17.2 V12.3 L7.6 15.2 L10 12.3 V17.2', w=1.5)
            + line(14.3, 12.3, 14.3, 17, w=1.5) + p('M12.3 15.1 L14.3 17.2 L16.3 15.1', w=1.5))


def person():
    return circ(10, 8, 3.7, f='paper') + p('M3.4 20.2 C3.4 16.2 6.4 14.2 10 14.2 C13.6 14.2 16.6 16.2 16.6 20.2')


def tray():
    return p('M4 14.8 V18 a2 2 0 0 0 2 2 H18 a2 2 0 0 0 2 -2 V14.8')


def label_doc(text, c, size):
    def badge():
        s = rect(8.2, 11.6, 13.3, 7.8, 1.6, c, 0.1, c)
        if not MASK:
            s += txt(text, 14.85, 17.6, size, 'on', 0.35)
        return s
    return over(lambda: doc(lines=None), badge)


# ---------------------------------------------------------------- the icons

def table_control(drawing, state):
    return halo(state) + drawing


ICONS = {}       # key in the theme file -> drawing function
PAPER = set()    # keys of the icons shown on the page of a notebook
SIZES = {}       # key -> (viewBox, width, height) when not the standard square


def icon(key, paper=False):
    def register(fn):
        ICONS[key] = fn
        if paper:
            PAPER.add(key)
        return fn
    return register


def add(key, fn, paper=False):
    ICONS[key] = fn
    if paper:
        PAPER.add(key)


# -- edition
add('undo', lambda: p('M8.6 5 L4 9.6 L8.6 14.2', w=2.0) + p('M4 9.6 H14 A5.2 5.2 0 0 1 14 20 H10.5', w=2.0))
add('redo', lambda: p('M15.4 5 L20 9.6 L15.4 14.2', w=2.0) + p('M20 9.6 H10 A5.2 5.2 0 0 0 10 20 H13.5', w=2.0))
add('cut', lambda: circ(6.5, 17.6, 2.7) + circ(17.5, 17.6, 2.7) + line(8.1, 15.4, 17, 3.5) + line(15.9, 15.4, 7, 3.5))
add('copy', lambda: p('M15.5 7.5 V5.6 a2 2 0 0 0 -2 -2 H6 a2 2 0 0 0 -2 2 V14 a2 2 0 0 0 2 2 H8.5')
    + rect(8.5, 7.5, 11.5, 13, 2, f='paper') + line(11.5, 12, 17, 12, 'mute', 1.5) + line(11.5, 15.6, 17, 15.6, 'mute', 1.5))
add('overwright icon', ICONS['copy'])
add('paste', lambda: rect(4.5, 4.2, 15, 16.8, 2.2, f='paper') + rect(8.5, 2.3, 7, 3.9, 1.2, 'acc', f='accf')
    + line(8.3, 11.4, 15.7, 11.4, 'mute', 1.5) + line(8.3, 15, 15.7, 15, 'mute', 1.5))

# -- main toolbar
add('save all', floppy)
add('edit tp', lambda: p('M19.6 11.6 A7.6 7.6 0 0 0 6.3 7', 'acc', 2.0) + p('M6 3.2 V7.3 H10.1', 'acc', 2.0)
    + p('M4.4 12.4 A7.6 7.6 0 0 0 17.7 17', 'acc', 2.0) + p('M18 20.8 V16.7 H13.9', 'acc', 2.0))
add('insert', lambda: over(lambda: doc(x=2.5, y=2.8, w=11.5, h=18.4),
                           lambda: line(22, 13, 12.6, 13, 'acc', 2.2) + p('M16.2 9.2 L12.4 13 L16.2 16.8', 'acc', 2.2)))
add('new chapter', lambda: over(doc, badge_plus))
add('new exercise', lambda: over(lambda: doc(lines=None) + dot(7, 10.7, 1.0, 'acc') + dot(7, 14.3, 1.0, 'acc')
                                 + line(9.5, 10.7, 13, 10.7, 'mute', 1.5) + line(9.5, 14.3, 13, 14.3, 'mute', 1.5), badge_plus))
add('new test', lambda: over(soldoc, badge_plus))
add('special character', lambda: rect(3, 3, 18, 18, 3.6, f='paper')
    + p('M7 17 H10.2 V15.5 C8.6 14.6 7.6 13 7.6 11.2 C7.6 8.7 9.5 6.8 12 6.8 C14.5 6.8 16.4 8.7 16.4 11.2 '
        'C16.4 13 15.4 14.6 13.8 15.5 V17 H17', w=1.6))

# -- bottom bar
add('contents', lambda: ''.join(dot(5, yy, 1.45, 'acc') + line(9.5, yy, 20.5, yy, w=1.9) for yy in (6.2, 12, 17.8)))
add('zoom+', lambda: magnifier('+'))
add('zoom-', lambda: magnifier('-'))
add('consultation', lambda: over(lambda: doc(x=3, y=2.5, w=12.5, h=17.5),
                                 lambda: circ(15.3, 15.3, 3.7, 'acc', 1.9, 'accf') + line(18.1, 18.1, 21.4, 21.4, 'acc', 2.2)))
add('calculator', lambda: rect(5, 2.5, 14, 19, 2.6, f='paper') + rect(7.8, 5.3, 8.4, 3.7, 0.9, 'acc', 1.4, 'accf')
    + ''.join(dot(xx, yy, 1.05) for yy in (12.1, 15.1, 18.1) for xx in (8.6, 12, 15.4)))
add('numeric keyboard', keyboard)
add('numeric keyboard selected', lambda: keyboard('acc', 'accf'))
add('right arrow', lambda: line(4, 12, 19.6, 12, 'acc', 2.5) + p('M13 5.2 L19.8 12 L13 18.8', 'acc', 2.5))
add('left arrow', lambda: line(20, 12, 4.4, 12, 'acc', 2.5) + p('M11 5.2 L4.2 12 L11 18.8', 'acc', 2.5))

# -- drawing tools (geometry and functions)
add('graphic dot', lambda: line(12, 5.5, 12, 18.5) + line(5.5, 12, 18.5, 12) + dot(12, 12, 2.3, 'acc'))
add('graphic segment', lambda: line(5.5, 17.5, 18.5, 6.5, w=1.9) + dot(5.5, 17.5, 2.2, 'acc') + dot(18.5, 6.5, 2.2, 'acc'))
add('graphic line', lambda: line(2.5, 20, 21.5, 4, w=1.9) + dot(8.2, 15.2, 2.0, 'acc') + dot(15.8, 8.8, 2.0, 'acc'))
add('geometry half-line', lambda: line(6, 17.5, 21.5, 4.6, w=1.9) + dot(6, 17.5, 2.3, 'acc'))
add('geometry arc', lambda: line(18.5, 19, 5, 19, 'mute', 1.2, '1.6 2.2') + line(18.5, 19, 18.5, 5.5, 'mute', 1.2, '1.6 2.2')
    + p('M5 19 A13.5 13.5 0 0 1 18.5 5.5', w=1.9) + dot(18.5, 19, 2.0, 'acc'))
add('geometry mark', lambda: p('M4.5 19.5 H21', w=1.8) + p('M18.6 17.1 L21 19.5 L18.6 21.9', w=1.8)
    + p('M4.5 19.5 V3', w=1.8) + p('M2.1 5.4 L4.5 3 L6.9 5.4', w=1.8)
    + ''.join(line(xx, 18.3, xx, 20.7, w=1.3) for xx in (9.3, 14.1)) + ''.join(line(3.3, yy, 5.7, yy, w=1.3) for yy in (9.9, 14.7)))
add('graphic paint', palette)
add('graphic remove', lambda: line(6, 6, 18, 18, 'red', 2.7) + line(18, 6, 6, 18, 'red', 2.7))
add('graphic rename', lambda: p('M3.2 18 L7.8 6 L12.4 18', w=1.9) + line(4.9, 13.8, 10.7, 13.8, w=1.9)
    + line(17.5, 5, 17.5, 19, 'acc', 1.8) + line(15.4, 5, 19.6, 5, 'acc', 1.8) + line(15.4, 19, 19.6, 19, 'acc', 1.8))
add('graphic text', lambda: over(lambda: rect(3, 3.5, 15, 14, 1.6, 'mute', 1.3, dash='2 2.2') + p('M6.6 7.6 H14.4 M10.5 7.6 V14.6', w=2.0),
                                 badge_plus))
add('geometry previous', lambda: p('M15.6 6 L7.4 12 L15.6 18 Z', 'acc', 1.8, 'acc'))
add('geometry next', lambda: p('M8.4 6 L16.6 12 L8.4 18 Z', 'acc', 1.8, 'acc'))
add('geometry restart', lambda: line(5.8, 6, 5.8, 18, 'acc', 2.4) + p('M18 6 L9.8 12 L18 18 Z', 'acc', 1.8, 'acc'))
add('geometry last', lambda: line(18.2, 6, 18.2, 18, 'acc', 2.4) + p('M6 6 L14.2 12 L6 18 Z', 'acc', 1.8, 'acc'))
add('function linear regression', lambda: line(3.5, 18.8, 20.5, 5.2, 'acc', 2.0)
    + ''.join(dot(x, y, 1.5) for x, y in ((5.6, 14.2), (9.4, 16.2), (11.6, 10), (15.6, 11.6), (17.4, 5.2))))
add('function interpolation', lambda: p('M4.5 7.5 C6 13 7.3 16.2 9 16.2 C11 16.2 12 13.6 14 12.6 C16.4 11.4 18 8.6 19.5 5', 'acc', 2.0)
    + ''.join(dot(x, y, 1.7) for x, y in ((4.5, 7.5), (9, 16.2), (14, 12.6), (19.5, 5))))

# -- text formatting
add('text bold', lambda: txt('a', 12, 19, 23, bold=1.5))
add('text italic', lambda: txt('a', 12, 19, 23, italic=True, bold=0.2))
add('text underline', lambda: txt('a', 12, 16, 20, bold=0.3) + line(5.5, 20.6, 18.5, 20.6, w=1.9))
add('text strike', lambda: txt('a', 12, 19, 23, bold=0.3) + line(3.5, 12.6, 20.5, 12.6, 'red', 1.9))
add('text left align', lambda: line(3.5, 5.5, 20.5, 5.5, w=1.9) + line(3.5, 10, 13.5, 10, w=1.9)
    + line(3.5, 14.5, 20.5, 14.5, w=1.9) + line(3.5, 19, 11, 19, w=1.9))
add('text center align', lambda: line(3.5, 5.5, 20.5, 5.5, w=1.9) + line(7, 10, 17, 10, w=1.9)
    + line(3.5, 14.5, 20.5, 14.5, w=1.9) + line(8.2, 19, 15.8, 19, w=1.9))
add('text title button', lambda: p('M5 4.6 H19 M12 4.6 V17.4', w=2.5) + line(5, 21, 19, 21, 'red', 1.7))
add('text subtitle button', lambda: p('M7.6 8.6 H16.4 M12 8.6 V17.4', w=2.0) + line(7.6, 21, 16.4, 21, 'green', 1.7))
add('text correct', lambda: p('M15 4.6 L18.6 8.2 L8.6 18.2 L4.2 19.2 L5.2 14.8 Z', 'red', 1.7, 'redf') + line(13, 6.6, 16.6, 10.2, 'red', 1.5)
    + p('M14.4 18.2 L16.7 20.5 L21 15.6', 'green', 2.1))
add('text insert mark', lambda: txt('1', 7.4, 12, 12.5, bold=0.5) + line(16.6, 4, 7.4, 20, 'acc', 1.8) + txt('2', 16.6, 20.6, 12.5, bold=0.5))
add('text insert image', lambda: rect(3, 4.5, 18, 15, 2.3, f='paper') + dot(8.4, 9.4, 1.8, 'yellow')
    + p('M3.6 17 L9 12 L12.6 15.3 L15.4 12.8 L20.4 17.2', 'acc', 1.7))
add('text search', lambda: circ(10.3, 10.3, 6.6, f='paper') + line(15.3, 15.3, 20.6, 20.6, w=2.3))
add('markdown import', lambda: over(md_logo, lambda: line(21.5, 2.5, 15.6, 8.4, 'green', 2.0) + p('M15.5 4 V8.5 H20', 'green', 2.0)))
add('markdown export', lambda: over(md_logo, lambda: line(15, 8.6, 21, 2.6, 'acc', 2.0) + p('M16.5 2.5 H21.1 V7.1', 'acc', 2.0)))

# -- colour swatches of the ink and drawing colour lists (the colours are those of the theme files)
def swatch(colour):
    return lambda: rect(1, 1, 38, 18, 4, 'mute', 1.2, colour)


SWATCHES = {'icon color ink1': '#000000', 'icon color ink2': '#ff0000', 'icon color ink3': '#0000ff', 'icon color ink4': '#009600',
            'icon color drawing1': '#0000ff', 'icon color drawing2': '#606060', 'icon color drawing3': '#ff0000',
            'icon color drawing4': '#009600', 'icon color drawing5': '#000000'}
for _key, _colour in SWATCHES.items():
    add(_key, swatch(_colour))
    SIZES[_key] = ('0 0 40 20', 80, 40)

# -- notebooks: import and export
add('lesson export', lambda: over(doc, arrow_out))
add('lesson import', lambda: over(doc, arrow_in))
add('exercise export', lambda: over(lambda: doc(fill='accf', lines='acc'), arrow_out))
add('exercise import', lambda: over(lambda: doc(fill='accf', lines='acc'), arrow_in))

# -- tests
add('test comments', lambda: p('M5 4.5 H19 a2 2 0 0 1 2 2 V14.5 a2 2 0 0 1 -2 2 H11.2 L6.6 20.6 V16.5 H5 a2 2 0 0 1 -2 -2 V6.5 a2 2 0 0 1 2 -2 Z', f='paper')
    + line(7, 8.9, 17, 8.9, 'mute', 1.5) + line(7, 12.2, 14, 12.2, 'mute', 1.5))
add('test add solution', lambda: over(soldoc, lambda: arrow_in('acc')))
add('test change solution', ICONS['test add solution'])
add('test check solution', lambda: over(lambda: doc(lines='mute', n=2), big_check))
add('test edit solution', lambda: over(soldoc, pencil))
add('test edit test', lambda: over(doc, pencil))
add('test export test', lambda: over(doc, arrow_out))
add('test export solution', lambda: over(soldoc, arrow_out))
add('test remove solution', lambda: over(soldoc, badge_cross))
add('test select test folder', lambda: p('M3 7 a2 2 0 0 1 2 -2 H9.2 L11.5 7.4 H19 a2 2 0 0 1 2 2 V17.5 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 Z', 'acc', f='accf'))
add('test open student list', lambda: rect(3.5, 3.5, 17, 17, 2.6, f='paper')
    + ''.join(dot(7.3, yy, 1.1, 'acc') + line(10.2, yy, 17, yy, 'mute', 1.5) for yy in (8, 12, 16)))
add('test save and next', lambda: '<g transform="translate(0.6 4.6) scale(0.66)">%s</g>' % floppy(w=SW / 0.66)
    + line(16, 12, 22, 12, 'green', 2.1) + p('M19.2 8.9 L22.3 12 L19.2 15.1', 'green', 2.1))
add('test import statement', lambda: over(doc, arrow_in))
add('test import corrections', lambda: over(lambda: doc(lines='green'), lambda: arrow_in('acc')))

# -- tables: modes (toolbar)
add('table mode insertion', lambda: over(grid, badge_plus))
add('table mode suppression', lambda: over(grid, badge_cross))
add('table mode paint', palette)
add('table mode arrow creation', prop_arrow)
add('table mode arrow suppression', lambda: over(prop_arrow, badge_cross))

# -- tables: controls drawn on the page (always on light paper)
for state, suffix in (('', ''), ('r', ' rollover'), ('s', ' selected')):
    add('table suppression' + suffix, lambda state=state: table_control(line(6.2, 6.2, 17.8, 17.8, 'red', 2.9) + line(17.8, 6.2, 6.2, 17.8, 'red', 2.9), state), True)
    add('table arrow up' + suffix, lambda state=state: table_control(down_arrow(), state), True)
    add('table paint up' + suffix, lambda state=state: table_control(
        over(palette, lambda: line(17, 9.5, 17, 20, 'green', 2.6) + p('M12.6 15.8 L17 20.4 L21.4 15.8', 'green', 2.6)), state), True)
    add('table paint left' + suffix, lambda state=state: table_control(
        over(palette, lambda: line(11, 16.5, 21.5, 16.5, 'green', 2.6) + p('M17.3 12.1 L21.9 16.5 L17.3 20.9', 'green', 2.6)), state), True)
    add('table unpaint up' + suffix, lambda state=state: table_control(
        over(palette, lambda: line(13, 12.5, 20.5, 20, 'red', 2.6) + line(20.5, 12.5, 13, 20, 'red', 2.6)), state), True)
    add('table unpaint left' + suffix, ICONS['table unpaint up' + suffix], True)

# -- operations
add('+', lambda: line(12, 4.5, 12, 19.5, 'green', 3.3) + line(4.5, 12, 19.5, 12, 'green', 3.3))
add('-', lambda: line(4.5, 12, 19.5, 12, 'red', 3.3))
add('*', lambda: line(6.4, 6.4, 17.6, 17.6, 'acc', 3.3) + line(17.6, 6.4, 6.4, 17.6, 'acc', 3.3))
add('/', lambda: line(4.5, 12, 19.5, 12, 'purple', 3.3) + dot(12, 5.8, 2.1, 'purple') + dot(12, 18.2, 2.1, 'purple'))

# -- keys of the special character keyboard
add('special sqrt', lambda: p('M2.8 13 H6 L9.4 20 L13.4 4.4 H21.5', w=1.9))
add('special fraction', lambda: txt('a', 12, 9.6, 11, italic=True, bold=0.3) + line(6, 12, 18, 12, w=1.7) + txt('b', 12, 21.6, 11, italic=True, bold=0.3))
add('special parenthese', lambda: p('M6.6 2.8 C3.2 7.4 3.2 16.6 6.6 21.2', w=1.7) + p('M17.4 2.8 C20.8 7.4 20.8 16.6 17.4 21.2', w=1.7)
    + txt('a', 12, 10, 9, italic=True, bold=0.3) + line(8.8, 12, 15.2, 12, w=1.5) + txt('b', 12, 20, 9, italic=True, bold=0.3))
add('special equation', lambda: p('M9 3 C6.6 3 6.6 5 6.6 7 V9.6 C6.6 11 5.6 12 4 12 C5.6 12 6.6 13 6.6 14.4 V17 C6.6 19 6.6 21 9 21', w=1.7)
    + line(11.4, 7.6, 20.5, 7.6, w=2.0) + line(11.4, 16.4, 20.5, 16.4, w=2.0))
add('special angle mark', lambda: p('M4.6 8.4 L12 3.4 L19.4 8.4', w=1.7) + txt('ABC', 12, 19.6, 9.6, bold=0.5))
add('special right angle', lambda: p('M5 3.8 V19.5 H20.6', w=2.0) + p('M5 14.3 H10.2 V19.5', w=1.4))
add('special angle', lambda: p('M20 5.4 L4.4 19 H20.6', w=2.0) + p('M11.6 12.7 A8.6 8.6 0 0 1 13.2 19', w=1.5))
add('special equals', lambda: line(3.2, 12, 20.8, 12, w=2.0) + line(10.6, 8, 9, 16, w=1.7) + line(14.8, 8, 13.2, 16, w=1.7))
add('numeric x', lambda: txt('x', 12, 18.6, 22, italic=True, bold=0.5))
add('numeric y', lambda: txt('y', 12, 16.6, 22, italic=True, bold=0.5))
add('numeric a', lambda: txt('a', 12, 18.6, 22, italic=True, bold=0.5))

# -- dialogs
add('accolade', lambda: p('M6.6 1 C3.9 1 3.9 3 3.9 5 V16.6 C3.9 18.6 3 20 1.2 20 C3 20 3.9 21.4 3.9 23.4 V35 C3.9 37 3.9 39 6.6 39', w=0.9))
SIZES['accolade'] = ('0 0 8 40', 40, 200)

# -- menus
add('new profile', lambda: over(person, badge_plus))
add('open profile', lambda: p('M3 18.6 V6.6 a1.8 1.8 0 0 1 1.8 -1.8 H9 L11.2 7 H17.2 a1.8 1.8 0 0 1 1.8 1.8 V10.2')
    + p('M3.2 19.4 L5.7 11.4 a1.7 1.7 0 0 1 1.6 -1.2 H20.3 a1.2 1.2 0 0 1 1.1 1.6 L19.1 18.2 a1.7 1.7 0 0 1 -1.6 1.2 Z', 'acc', f='accf'))
add('manage notebooks', lambda: rect(4.5, 3, 15, 18, 2.2, f='paper') + line(8.6, 3, 8.6, 21, w=1.5)
    + line(11.6, 8, 16.4, 8, 'acc', 1.9) + line(11.6, 11.6, 16.4, 11.6, 'mute', 1.5))
add('export docx', lambda: label_doc('W', 'acc', 7.4))
add('export pdf', lambda: label_doc('PDF', 'red', 5.4))
add('import', lambda: tray() + line(12, 3.6, 12, 14.4, 'green', 2.0) + p('M7.6 10.2 L12 14.6 L16.4 10.2', 'green', 2.0))
add('export', lambda: tray() + line(12, 15, 12, 4.2, 'acc', 2.0) + p('M7.6 8.4 L12 4 L16.4 8.4', 'acc', 2.0))
add('layout', lambda: rect(4.5, 2.5, 15, 19, 1.9, f='paper') + rect(7.6, 5.8, 8.8, 12.4, 0.4, 'acc', 1.2, dash='1.8 1.8'))
add('quick view', lambda: p('M2.5 12 C5 7.6 8.4 5.5 12 5.5 C15.6 5.5 19 7.6 21.5 12 C19 16.4 15.6 18.5 12 18.5 C8.4 18.5 5 16.4 2.5 12 Z', f='paper')
    + circ(12, 12, 3.2, 'acc', 1.8, 'accf'))
add('print', lambda: p('M7 8.6 V3.5 H17 V8.6') + rect(3, 8.6, 18, 8.6, 2.1, f='paper') + rect(7, 14, 10, 6.6, 0.8, f='paper') + dot(17.2, 11.6, 1.0, 'acc'))
add('help', lambda: circ(12, 12, 9, 'acc', f='accf')
    + p('M9.2 9.4 C9.2 7.7 10.5 6.7 12 6.7 C13.6 6.7 14.8 7.8 14.8 9.3 C14.8 11.4 12 11.5 12 13.7', 'acc', 1.9) + dot(12, 17, 1.2, 'acc'))
add('language', lambda: circ(12, 12, 9, f='paper') + p('M12 3 C8.4 6.6 8.4 17.4 12 21 C15.6 17.4 15.6 6.6 12 3', w=1.5)
    + line(3.2, 12, 20.8, 12, w=1.5))
add('theme', lambda: circ(12, 12, 8.6, f='paper') + fillp('M12 3.4 A8.6 8.6 0 0 1 12 20.6 Z'))
add('authorization force tool', lambda: p('M8 10.6 V7.6 a4 4 0 0 1 8 0 V10.6') + rect(5, 10.6, 14, 10, 2.2, f='paper') + dot(12, 15.6, 1.5, 'acc'))


# ---------------------------------------------------------------- cursors (same files for both themes)

def cursor_arrow():
    # The application clicks with the top-left pixel of this image: the tip of the arrow sits there.
    return '<path transform="translate(-1.2 -0.8)" d="M2 1.6 L2 20 L6.6 15.8 L9.9 23 L13 21.6 L9.8 14.6 L15.8 14.6 Z" fill="#ffffff" stroke="#111111" stroke-width="1.5" stroke-linejoin="round"/>'


CURSORS = {
    'cursor': cursor_arrow,
    'cursor rightclic': lambda: cursor_arrow()
    + '<text x="22.5" y="15" font-family="Lato" font-size="17" text-anchor="middle" fill="#111111" stroke="#ffffff" stroke-width="3.2" stroke-linejoin="round" paint-order="stroke">?</text>'
    + '<text x="22.5" y="15" font-family="Lato" font-size="17" text-anchor="middle" fill="#111111" stroke="#111111" stroke-width="0.5">?</text>',
    'cursor horizontal': lambda: '<path d="M2.5 16 L9.5 9 V13.4 H22.5 V9 L29.5 16 L22.5 23 V18.6 H9.5 V23 Z" fill="#ffffff" stroke="#111111" stroke-width="1.5" stroke-linejoin="round"/>',
}


# ---------------------------------------------------------------- rendering

def file_name(key):
    names = {'+': 'plus', '-': 'moins', '*': 'fois', '/': 'divise', 'zoom+': 'zoom-plus', 'zoom-': 'zoom-moins'}
    return names.get(key, key.replace(' ', '-')) + '.png'


def render(body, view='0 0 24 24', width=96, height=96):
    svg = ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="%s" width="%d" height="%d" fill="none" '
           'stroke-linecap="round" stroke-linejoin="round">%s</svg>' % (view, width, height, body))
    data = resvg_py.svg_to_bytes(svg_string=svg, width=width, height=height, font_files=[FONT],
                                 skip_system_fonts=True, font_family='Lato')
    return Image.open(io.BytesIO(bytes(data))).convert('RGBA')


def generate():
    global P
    written = 0
    for theme in ('clair', 'sombre'):
        folder = os.path.join(OUT, theme)
        os.makedirs(folder, exist_ok=True)
        for key, fn in ICONS.items():
            P = PALETTES['clair'] if key in PAPER else PALETTES[theme]
            view, width, height = SIZES.get(key, ('0 0 24 24', 96, 96))
            render(fn(), view, width, height).save(os.path.join(folder, file_name(key)), optimize=True)
            written += 1
    folder = os.path.join(OUT, 'curseurs')
    os.makedirs(folder, exist_ok=True)
    for key, fn in CURSORS.items():
        render(fn(), '0 0 32 32', 32, 32).save(os.path.join(folder, file_name(key)), optimize=True)
        written += 1
    return written


def theme_lines(theme):
    """Lines of the ICONES section of a modern theme file."""
    lines = []
    for key in CURSORS:
        lines.append('%s::images/moderne/curseurs/%s' % (key, file_name(key)))
    for key in ICONS:
        lines.append('%s::images/moderne/%s/%s' % (key, theme, file_name(key)))
    return lines


MARK_BEGIN = '=== ICONES ==='
MARK_END = '===== COLOR ======'


def update_themes():
    """Rewrites the ICONES section of Themes/clair.th and Themes/sombre.th."""
    for theme in PALETTES:
        path = os.path.join(ROOT, 'Themes', theme + '.th')
        with open(path, encoding='utf-8') as f:
            text = f.read()
        end = text.index(MARK_END)
        begin = text.index(MARK_BEGIN) if MARK_BEGIN in text else end
        note = ('Section écrite par scripts/generate-modern-icons.py --themes : ne pas la modifier à la main.\n'
                'Les icônes absentes de cette liste sont celles du thème par défaut.\n')
        section = MARK_BEGIN + '\n' + note + '\n'.join(theme_lines(theme)) + '\n\n'
        with open(path, 'w', encoding='utf-8', newline='\n') as f:
            f.write(text[:begin] + section + text[end:])


if __name__ == '__main__':
    count = generate()
    print('%d images written to %s' % (count, os.path.relpath(OUT, ROOT)))
    if '--lines' in sys.argv:
        print('\n'.join(theme_lines('clair')))
    if '--themes' in sys.argv:
        update_themes()
        print('icon sections of Themes/clair.th and Themes/sombre.th updated')
