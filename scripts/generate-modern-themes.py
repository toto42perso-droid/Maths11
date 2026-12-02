#!/usr/bin/env python3
# -*- coding: utf-8 -*-
#
# Copyright (C) 2026 Les contributeurs de Maths11 - https://github.com/toto42perso-droid/Maths11
# Part of Maths11, a derivative work of MathEOS. Distributed under the GNU General Public License
# version 3 with the additional terms of MathEOS (see LICENSE.TXT and LICENSE_FR.TXT).
#
"""Maths11 - writes the two modern theme files, Themes/clair.th and Themes/sombre.th.

The two files are built from one template and two palettes (the dictionary T at
the end of this file): only the look and feel block, the colours of the
interface and the icon list differ between the light and the dark theme. The
colours used on the pages of the notebooks (CONTENT) are the same in both.

The icon list (section ICONES) is kept as it is: it is written by
scripts/generate-modern-icons.py --themes.

Usage, from the repository root:
    python3 scripts/generate-modern-themes.py

This file is part of Maths11, a fork of MathEOS, distributed under the
GNU General Public License version 3 with the additional terms of MathEOS
(see LICENSE.TXT and LICENSE_FR.TXT).
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def hx(c):
    return '0xff' + c[1:]


PAPER = '''TextPane.background::#ffffff
TextPane.foreground::#000000
TextPane.caretForeground::#000000
TextPane.selectionBackground::#cfe4f7
TextPane.selectionForeground::#000000
TextPane.inactiveForeground::#6e6e6e
EditorPane.background::#ffffff
EditorPane.foreground::#000000
EditorPane.caretForeground::#000000
EditorPane.selectionBackground::#cfe4f7
EditorPane.selectionForeground::#000000
'''
CONTENT = '''-- contenu --
Le contenu des cahiers est du papier : ces couleurs sont les mêmes dans le thème clair et dans le thème sombre.
Les couleurs absentes de cette liste (encres, retenues, figures) sont celles du thème par défaut.
color panel operation::0xfff5f7fa
color chiffre background::0xffffffff
color table::0xfff5f7fa
color cell focused::0xffcfe4f7
color cell editing border::0xff0f6cbd
color focused::0xff0f6cbd
color element background::0xffe9eef5
'''


def theme(name, laf, t):
    path = os.path.join(ROOT, 'Themes', name + '.th')
    old=open(path,encoding='utf-8').read()
    icons=old[old.index('=== ICONES ==='):old.index('===== COLOR ======')]
    g=lambda k:t[k]
    laf_block=f'''@background::{g('bg')}
@foreground::{g('fg')}
@accentColor::{g('accent')}
@accentTint::{g('selected')}
@menuBackground::{g('menu')}
@buttonBackground::{g('button')}
@componentBackground::{g('field')}
@disabledForeground::{g('disabled')}
@selectionInactiveBackground::{g('hover')}
Component.borderColor::{g('border')}
Component.disabledBorderColor::{g('border')}
Button.borderColor::{g('buttonBorder')}
Button.hoverBackground::{g('hover')}
Button.pressedBackground::{g('pressed')}
Button.toolbar.hoverBackground::{g('hover')}
Button.toolbar.pressedBackground::{g('pressed')}
Button.toolbar.selectedBackground::@accentTint
ToggleButton.toolbar.hoverBackground::{g('hover')}
ToggleButton.toolbar.pressedBackground::{g('pressed')}
ToggleButton.toolbar.selectedBackground::@accentTint
ToggleButton.selectedBackground::@accentTint
ToggleButton.selectedForeground::{g('fg')}
ToggleButton.hoverBackground::{g('hover')}
ToggleButton.pressedBackground::{g('pressed')}
MenuBar.background::{g('bg')}
MenuBar.borderColor::{g('bg')}
MenuBar.hoverBackground::{g('hover')}
MenuBar.selectionBackground::{g('pressed')}
MenuBar.selectionForeground::{g('fg')}
Menu.selectionBackground::{g('hover')}
Menu.selectionForeground::{g('fg')}
MenuItem.selectionBackground::{g('hover')}
MenuItem.selectionForeground::{g('fg')}
MenuItem.acceleratorForeground::{g('muted')}
MenuItem.acceleratorSelectionForeground::{g('muted')}
CheckBoxMenuItem.selectionBackground::{g('hover')}
CheckBoxMenuItem.selectionForeground::{g('fg')}
RadioButtonMenuItem.selectionBackground::{g('hover')}
RadioButtonMenuItem.selectionForeground::{g('fg')}
PopupMenu.borderColor::{g('border')}
Separator.foreground::{g('border')}
TitlePane.background::{g('bg')}
TitlePane.unifiedBackground::false
TabbedPane.background::{g('bg')}
TabbedPane.contentAreaColor::{g('border')}
TabbedPane.underlineColor::@accentColor
TabbedPane.inactiveUnderlineColor::@accentColor
TabbedPane.hoverColor::{g('hover')}
TabbedPane.focusColor::{g('hover')}
TabbedPane.selectedBackground::{g('surface')}
TabbedPane.tabHeight::40
TabbedPane.tabSelectionHeight::3
TabbedPane.showTabSeparators::false
TabbedPane.tabArc::8
TabbedPane.tabSelectionArc::3
SplitPane.background::{g('bg')}
SplitPaneDivider.draggingColor::@accentColor
SplitPaneDivider.gripColor::{g('muted')}
ScrollBar.track::{g('bg')}
ScrollBar.thumb::{g('thumb')}
ScrollBar.hoverThumbColor::{g('thumbHover')}
ScrollBar.pressedThumbColor::{g('thumbHover')}
ScrollBar.thumbArc::999
ScrollBar.thumbInsets::3,3,3,3
ScrollBar.width::14
ScrollBar.showButtons::false
ToolTip.background::{g('menu')}
ToolTip.foreground::{g('fg')}
ToolTip.border::6,10,6,10,{g('border')}
Component.arc::8
Button.arc::8
CheckBox.arc::6
TextComponent.arc::6
Component.focusWidth::1
Component.innerFocusWidth::1
Component.focusColor::@accentColor
Button.default.boldText::false
PopupMenu.borderCornerRadius::8
MenuItem.selectionArc::6
MenuItem.selectionInsets::2,4,2,4
MenuBar.selectionArc::6
MenuBar.selectionInsets::4,2,4,2
'''
    return f'''=== PARAMETERS ===
laf::{laf}
button style::flat
content palette::light
accent::{g('accent')}

Couleur d'accentuation : les couleurs ci-dessous suivent celle que l'utilisateur a choisie (Options > Affichage),
ainsi que les variables @accentColor et @accentTint du bloc laf et les icônes de images/moderne.
accent colors<
color button foreground rollover
color button selected border
>
accent tints<
color button selected
>

{icons}===== COLOR ======
-- laf --
Les clés commençant par @ sont les couleurs de base du look and feel : les autres couleurs en sont dérivées.
Les autres clés sont des réglages Swing.
laf<
{laf_block}{PAPER}>

-- interface --
Habillage de l'interface : seules ces couleurs (avec le bloc laf et les icônes) diffèrent entre le thème clair et le thème sombre.
color window background::{hx(g('bg'))}
color splitpane border::{hx(g('border'))}
color down bar::{hx(g('bg'))}
color down bar border::{hx(g('border'))}
color menu bar background::{hx(g('bg'))}
color menu background::{hx(g('bg'))}
color menu foreground::{hx(g('fg'))}
color menu border::{hx(g('bg'))}
color tool bar background::{hx(g('surface'))}
color tool bar border::{hx(g('border'))}
color separator::{hx(g('border'))}
color button fill::{hx(g('button'))}
color button border::{hx(g('frame'))}
color button foreground::{hx(g('fg'))}
color button foreground rollover::{hx(g('accent'))}
color button hover::{hx(g('hover'))}
color button pressed::{hx(g('pressed'))}
color button selected::{hx(g('selected'))}
color button selected border::{hx(g('accent'))}
color keyboard border::{hx(g('frame'))}

{CONTENT}'''
T={
 'clair': dict(bg='#f3f3f3', surface='#fbfbfb', menu='#fbfbfb', field='#ffffff', button='#ffffff', buttonBorder='#d1d1d1',
               border='#e0e0e0', fg='#1f1f1f', muted='#616161', disabled='#a0a0a0', accent='#0f6cbd',
               frame='#c4c4c4', hover='#e6e6e6', pressed='#dadada', selected='#d3e6f8', thumb='#c2c2c2', thumbHover='#8f8f8f'),
 'sombre': dict(bg='#202020', surface='#2b2b2b', menu='#2b2b2b', field='#1b1b1b', button='#333333', buttonBorder='#474747',
               border='#3b3b3b', fg='#f0f0f0', muted='#a8a8a8', disabled='#737373', accent='#4cc2ff',
               frame='#4d4d4d', hover='#383838', pressed='#444444', selected='#153e59', thumb='#5a5a5a', thumbHover='#8a8a8a'),
}
if __name__=='__main__':
    for n,laf in (('clair','flatlaf-light'),('sombre','flatlaf-dark')):
        s=theme(n,laf,T[n])
        open(os.path.join(ROOT, 'Themes', n + '.th'), 'w', encoding='utf-8', newline='\n').write(s)
    print('ok')
