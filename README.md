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

Les thèmes et dessins de l'interface hérités de MathEOS ne sont pas encore entièrement adaptés aux codes visuels de Windows 11. La gestion de plusieurs cahiers distincts par matière (au-delà du cahier de règles autonome), l'import/export des profils depuis un écran dédié (les profils peuvent toutefois déjà être ouverts et enregistrés au format `.mts`), le suivi automatisé de la consommation RAM/batterie ainsi qu'un thème système clair/sombre et des animations désactivables restent des chantiers à réaliser. Ces fonctions ne sont pas présentées comme terminées.

## Construire et exécuter

**Prérequis de développement :** JDK 8 et Maven 3. Le JDK est nécessaire pour compiler ; seul Java est requis pour lancer l'application portable.

**Compilation locale :**

```sh
mvn -B clean package
```

Les versions portables publiées par ce dépôt ciblent **Windows uniquement**. Le workflow GitHub Actions publie l'artefact `Maths11-portable-Windows` dans **Actions → Artifacts**. Il contient `Maths11.jar`, les dossiers `Langues`, `Themes`, `images`, le script de dialogue Windows, les licences et son runtime Java 17 autonome. Extraire une seule fois l'artefact puis lancer `run-windows.bat` ; aucune installation préalable de Java n'est requise. Les dialogues de profils utilisent Windows PowerShell et Windows Forms, intégrés aux versions Windows prises en charge. Le fichier `.bat` conserve la fenêtre ouverte pour afficher les erreurs. Les ZIP d'artefact contiennent directement les fichiers de Maths11, sans ZIP Maths11 imbriqué.

Les données utilisateur et les fichiers de sauvegarde restent hors du dossier portable.

## Tests et vérifications

`mvn test` exécute les tests de conversion Markdown et de présence de JAXB. Le workflow Windows compile sous Java 8, construit le runtime autonome Java 17 et publie l'artefact Windows. Les tests interactifs de l'interface et les tests prolongés de stabilité, mémoire/batterie et fermeture doivent encore être effectués sur un vrai PC Windows ; le dépôt ne prétend pas remplacer ces vérifications matérielles.

## Licence

Voir `LICENSE.TXT` et `LICENSE_FR.TXT`. Les conditions additionnelles de redistribution d'origine s'appliquent aux composants issus de MathEOS.
