# Maths11

Maths11 est une version portable et modernisée du logiciel de mathématiques MathEOS, destinée à la prise de cours au collège. L'application est écrite en Java Swing et conserve le format de profil MathEOS (`.mts`/`.bmc`) afin de faciliter la récupération des documents existants.

## Origine du code et licence

Le socle de cette version est le code source exact du tag public **MathEOS v1.4.4**, récupéré depuis [Sharcoux/MathEOS](https://github.com/Sharcoux/MathEOS/tree/v1.4.4), commit `7b6290fee895d8801a8eb921703a710dde6daeed` (tag GitHub `v1.4.4`). Le tag `v1.4.5` existe également, mais n'a pas été utilisé : la demande portait précisément sur la version 1.4.4.

MathEOS a été réalisé par **François Billioud**, avec la participation de **Guillaume Varoquaux**, sur une idée originale de **Ludovic Faubourg** et **Frédéric Marinoni**. Les mentions et conditions supplémentaires d'attribution associées au code d'origine sont conservées dans les fichiers et dans `LICENSE.TXT` / `LICENSE_FR.TXT`. Maths11 reste distribué sous GPL-3.0 avec ces conditions additionnelles applicables au code repris.

## Fonctions Maths11 ajoutées dans cette branche

- Nom de fenêtre, nom du paquet et icône Maths11 ; les profils MathEOS existants restent lisibles.
- Ouverture et enregistrement des profils `.mts` / `.bmc` avec les dialogues standard de l'Explorateur Windows (Windows Forms). L'icône transmet plusieurs résolutions, avec un monogramme simplifié pour les petites tailles.
- Les espaces de travail « cours » et « outils » sont affichés l'un après l'autre en plein espace, plutôt qu'en deux colonnes simultanées. `Ctrl+Maj+Tab` bascule entre les deux espaces.
- Un onglet **Règles personnelles** indépendant est ajouté. Son sommaire permet d'ajouter, renommer, déplacer et supprimer ses chapitres ; les profils existants continuent d'être ouverts et enregistrés en `.mts`.
- Recherche dans la page active (`Ctrl+F` ou bouton **Rechercher**), avec sélection et défilement jusqu'au prochain résultat ; la recherche revient au début après la fin de page.
- Import et export de la page active en Markdown (`.md`). Les titres, paragraphes, emphases, listes simples, liens, citations et blocs de code courants sont pris en charge. Les objets mathématiques/illustrations propres à MathEOS ne sont pas représentés dans le Markdown.
- Sauvegarde automatique du profil actif toutes les dix minutes et à la fermeture, avec copies horodatées sous `Documents/Autosave-Maths11`.
- Lanceur Windows autonome avec runtime Java inclus ; le workflow de livraison cible Windows uniquement.
- **Plusieurs cahiers par matière** : `Fichier > Mes cahiers...` (`Ctrl+Maj+O`) permet de créer, ouvrir, renommer et supprimer des cahiers. Chaque cahier a ses propres chapitres de cours, d'exercices, d'évaluations et de règles ; le travail en cours est enregistré avant de changer de cahier. Un profil qui n'a qu'un cahier garde l'ancien format de fichier.
- **Thèmes clair et sombre** au style de Windows 11 (bibliothèque FlatLaf), avec leur propre jeu d'icônes : chaque icône est dessinée une fois et rendue dans les deux palettes (`scripts/generate-modern-icons.py`, images dans `images/moderne`). Les thèmes d'origine restent disponibles sous les noms « Classique ».
  Aperçu des deux thèmes (capture d'un écran virtuel, sans la barre de titre de Windows) : `docs/apercu-themes.png`.
- **Thème « Automatique »**, choisi par défaut : il suit le réglage clair/sombre de Windows, au lancement comme pendant que Maths11 est ouvert. Le changement se fait sur place, en moins d'une seconde, sans rien demander : le texte en cours, le curseur et l'historique d'annulation restent en place. Choisir « Clair » ou « Sombre » dans les préférences fixe le thème ; le passage de l'un à l'autre se fait lui aussi sur place.
- **Options > Affichage...** : choix du thème, taille des textes de l'interface (quatre tailles) et animations. Sans animation, le curseur de saisie et le cadre d'aide du bouton de création ne clignotent plus.
- Les boutons des dialogues standard (Oui / Non / Annuler) suivent la langue du logiciel.
- **Mode diagnostic** et script `scripts\measure-windows.ps1` pour relever mémoire, processeur, réactivité, erreurs et batterie ; la procédure est décrite dans `docs/MESURES.md`.

### Limites connues

- Sous Windows, Maths11 est prévenu du changement de réglage par le registre (bibliothèque JNA) et ne fait rien tant que le réglage ne bouge pas. Si cet accès est indisponible, et sous macOS ou Linux (GNOME), le réglage est relu toutes les 4 secondes. Passer d'un thème moderne à un thème « Classique » (ou l'inverse) reconstruit toujours l'interface, après proposition d'enregistrer.
- Dans les thèmes clair et sombre, la page des cahiers et les zones de travail (opérations, tableaux, figures) ont les mêmes couleurs claires : les couleurs d'encre sont enregistrées dans les documents de l'élève. Les commandes dessinées sur la page (flèches et croix des tableaux) restent donc en couleurs claires sous le thème sombre.
- Les curseurs de texte, d'attente et de main sont ceux de MathEOS ; seuls la flèche, le clic droit et le redimensionnement ont été redessinés. Les deux images des boutons « modifier » et « remise à zéro » des opérations sont aussi celles d'origine.
- Les éléments des menus déroulants ne sont pas agrandis par la taille « Grande » ou « Très grande », pour que les menus tiennent sur l'écran.
- Les thèmes et les icônes ont été contrôlés sur un écran virtuel pendant le développement ; le changement sur place y donne, au pixel près, la même fenêtre principale qu'un lancement direct dans le thème d'arrivée (page de texte, opération, tableau, géométrie, claviers et calculatrice ouverts). Sur une machine Windows, chaque construction vérifie le démarrage en clair et en sombre, puis modifie le réglage de Windows pendant que Maths11 tourne et vérifie qu'il change quatre fois de thème sans s'arrêter. Aucune relecture visuelle n'a encore été faite sur un PC Windows 11 : la barre de titre, les écrans à forte mise à l'échelle et le rendu des nouvelles icônes sur un vrai écran restent à regarder.
- Les mesures de stabilité, de mémoire et de batterie sur de vrais PC portables restent à faire ; seuls les outils sont livrés.
- L'import/export des profils depuis un écran dédié n'existe pas (les profils s'ouvrent et s'enregistrent au format `.mts`).

## Construire et exécuter

**Prérequis de développement :** JDK 8 et Maven 3. Le JDK est nécessaire pour compiler ; seul Java est requis pour lancer l'application portable.

**Compilation locale :**

```sh
mvn -B clean package
```

Les versions portables publiées par ce dépôt ciblent **Windows uniquement**. Le workflow GitHub Actions publie l'artefact `Maths11-portable-Windows` dans **Actions → Artifacts**. Il contient `Maths11.jar`, les dossiers `Langues`, `Themes`, `images`, les scripts Windows (dialogue de fichiers, mesures), les licences et son runtime Java 17 autonome. Extraire une seule fois l'artefact puis lancer `run-windows.bat` ; aucune installation préalable de Java n'est requise. Les dialogues de profils utilisent Windows PowerShell et Windows Forms, intégrés aux versions Windows prises en charge. Le fichier `.bat` conserve la fenêtre ouverte pour afficher les erreurs. Les ZIP d'artefact contiennent directement les fichiers de Maths11, sans ZIP Maths11 imbriqué.

Les données utilisateur et les fichiers de sauvegarde restent hors du dossier portable.

## Tests et vérifications

`mvn test` exécute les tests automatiques : conversion Markdown, présence de JAXB, fichiers de profil, cahiers multiples, thèmes (mêmes clés et même contenu en clair et en sombre, présence de chaque icône), détection et suivi du réglage clair/sombre, couleurs qui suivent le thème, taille des textes, mode diagnostic.

Le workflow Windows compile et teste sous Java 8, construit le runtime autonome Java 17, puis lance l'application portable sur le bureau de la machine de construction, une fois en thème clair et une fois en thème sombre, pendant 40 secondes. Il échoue si l'application s'arrête ou si le look and feel moderne ne s'installe pas, et publie les relevés et les captures d'écran dans l'artefact `Maths11-desktop-check`. Il relance ensuite Maths11 avec le thème automatique, bascule quatre fois le réglage clair/sombre de Windows dans le registre et échoue si Maths11 n'écoute pas le registre, ne change pas de thème à chaque fois ou s'arrête ; le délai entre le changement du réglage et la fenêtre rhabillée est publié dans le journal (0,6 à 0,9 seconde sur la machine de construction).

Ces contrôles ne remplacent pas un essai sur un vrai PC : les séances prolongées, la batterie et la relecture visuelle sous Windows 11 restent à faire (voir `docs/MESURES.md` et `TODO.md`).

## Licence

Voir `LICENSE.TXT` et `LICENSE_FR.TXT`. Les conditions additionnelles de redistribution d'origine s'appliquent aux composants issus de MathEOS.
