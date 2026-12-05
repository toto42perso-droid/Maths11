# Liste des tâches Maths11

## À faire ensuite

- [ ] Relire sur un PC Windows 11 les sous-menus `Fichier > Importer` / `Exporter` dans les trois cahiers, avec un profil d'élève et un profil d'enseignant (devoir, corrigé).
- [ ] Les titres déjà remplacés par une ligne vide dans un fichier ne peuvent pas être reconstitués : proposer d'ouvrir la copie datée la plus récente de `Documents\Autosave-Maths11` qui les contient encore.
- [x] **Importer et enregistrer les profils avec les boîtes de dialogue natives de Windows** (Explorateur Windows : Ouvrir/Enregistrer sous), avec filtre `.mts` / `.bmc`.
- [x] Permettre plusieurs cahiers indépendants par matière, avec gestion des chapitres (`Fichier > Mes cahiers...`).
- [x] Proposer un thème clair et un thème sombre au style de Windows 11, avec un thème automatique qui suit le réglage de Windows.
- [x] Ajouter des préférences visuelles (`Options > Affichage...` : thème, taille des textes) et rendre les animations désactivables.
- [x] Fournir les outils de mesure : mode diagnostic, `scripts/measure-windows.ps1`, procédure dans `docs/MESURES.md`.
- [ ] **Mesurer la stabilité, la mémoire et l'impact batterie sur de vrais PC Windows** en suivant `docs/MESURES.md`. Les seuls chiffres disponibles viennent de la machine de construction (machine virtuelle, sans batterie, 40 secondes).
- [x] Suivre un changement clair/sombre de Windows pendant que Maths11 est ouvert : changement sur place, sans reconstruire l'interface ni proposer d'enregistrer (vérifié à chaque construction sur une machine Windows).
- [x] Dessiner un jeu d'icônes pour les thèmes clair et sombre (`scripts/generate-modern-icons.py`) et retirer les tuiles claires placées derrière les icônes d'origine.
- [x] Refondre les palettes des thèmes clair et sombre : boutons de barre sans cadre, menus, onglets, claviers, calculatrice, zones de travail.
- [ ] Relire les thèmes clair et sombre et les nouvelles icônes sur un PC Windows 11 : barre de titre, mise à l'échelle 125 % / 150 %, tous les outils (géométrie, fonctions, évaluations).
- [x] Encadrer les boutons des barres d'outils dans les thèmes clair et sombre (réglable dans `Options > Affichage...`).
- [x] Retirer tous les curseurs dessinés : Maths11 utilise les pointeurs de Windows.
- [x] Personnalisation : couleur d'accentuation de Windows suivie en direct, ou couleur choisie dans `Options > Affichage...`.
- [x] Aide intégrée décrivant la nouvelle interface, en français et en anglais (`F1`).
- [x] Mettre à jour les mentions de droits d'auteur : « Les contributeurs de Maths11 » et adresse du dépôt, auteurs de MathEOS conservés.
- [ ] Redessiner les deux images des boutons des opérations (« modifier », « remise à zéro »), restées celles de MathEOS.
- [ ] Signer numériquement `Maths11.exe` pour éviter l'avertissement de Windows au premier lancement.
- [ ] Traduire le nuancier « Autre couleur... » (onglets et boutons du nuancier de Java).
- [ ] Relire l'aide sur un PC Windows 11 et refaire ses captures d'écran sur un vrai écran ; détailler les pages des outils de mathématiques (aujourd'hui, le détail reste dans le guide PDF de MathEOS).
- [ ] Onglet « Fonctions » : il n'a pas pu être ouvert pendant les contrôles sur écran virtuel (désactivé pour le profil d'essai) ; à regarder dans les deux thèmes.

## Corrigé dans cette passe

- [x] Démarrage impossible (`ClassNotFoundException : org.w3c.dom.ls.DocumentLS`) et formules indessinables sous Java 17 : analyseurs XML de Java imposés, classes relues par `ChargeurMaths11`. Vérifié à chaque construction avec le jar et le Java livrés.
- [x] Titres et sous-titres remplacés par des lignes vides dans les pages contenant des formules : le chargement continue après un élément illisible, le garde intact et le réécrit tel quel ; un seul message de bilan.
- [x] Imports et exports réunis dans `Fichier > Importer` et `Fichier > Exporter`.
- [x] Icônes inutilisées supprimées (93 fichiers) ; `IconesTest` empêche qu'il en revienne.
- [x] Ne publier que des versions portables Windows.
- [x] Inclure l'API et l'implémentation JAXB requises par Java 17 (MathEOS utilise `javax.xml.bind`).
- [x] Ajouter un test qui échoue si JAXB ou son fournisseur ne peut pas s'initialiser.
- [x] Une sélection de fichier de profil invalide affiche désormais une erreur au lieu d'échouer silencieusement.
- [x] Sur Windows, l'ouverture et l'enregistrement des profils utilisent les dialogues standard de l'Explorateur Windows via les boîtes de dialogue Windows Forms ; le repli Swing reste disponible sur les autres plateformes de développement.
- [x] Les fenêtres transmettent plusieurs tailles d'icône à Windows ; les tailles réduites utilisent un dessin Maths11 simplifié.
- [x] Annuler l'enregistrement pendant la création d'un profil interrompt proprement le flux et revient au choix de départ.
- [x] L'artefact téléchargeable GitHub contient directement le dossier portable. Pas de ZIP portable imbriqué dans l'archive d'artefact.
- [x] Le paquet Windows embarque un runtime Java autonome.
- [x] Lanceur `Maths11.exe` sans fenêtre de terminal ; `run-windows.bat` ne garde plus sa fenêtre ouverte ; les messages vont dans `Maths11\maths11.log` et une erreur de démarrage s'affiche dans une fenêtre.
- [x] Dialogue Windows « Ouvrir un profil » : il échouait quand aucun nom de fichier n'était proposé (`Changer d'utilisateur`). En cas d'échec du dialogue de Windows, celui de Maths11 prend désormais le relais.
