# Maths11

Maths11 est une version portable et modernisée du logiciel de mathématiques MathEOS, destinée à la prise de cours au collège. L'application est écrite en Java Swing et conserve le format de profil MathEOS (`.mts`/`.bmc`) afin de faciliter la récupération des documents existants.

## Origine du code et licence

Le socle de cette version est le code source exact du tag public **MathEOS v1.4.4**, récupéré depuis [Sharcoux/MathEOS](https://github.com/Sharcoux/MathEOS/tree/v1.4.4), commit `7b6290fee895d8801a8eb921703a710dde6daeed` (tag GitHub `v1.4.4`). Le tag `v1.4.5` existe également, mais n'a pas été utilisé : la demande portait précisément sur la version 1.4.4.

MathEOS a été réalisé par **François Billioud**, avec la participation de **Guillaume Varoquaux**, sur une idée originale de **Ludovic Faubourg** et **Frédéric Marinoni**. Les mentions et conditions supplémentaires d'attribution associées au code d'origine sont conservées dans les fichiers et dans `LICENSE.TXT` / `LICENSE_FR.TXT`. Maths11 reste distribué sous GPL-3.0 avec ces conditions additionnelles applicables au code repris.

## Fonctions Maths11 ajoutées dans cette branche

- Nom de fenêtre, nom du paquet et icône Maths11 ; les profils MathEOS existants restent lisibles.
- Les espaces de travail « cours » et « outils » sont affichés l'un après l'autre en plein espace, plutôt qu'en deux colonnes simultanées. `Ctrl+Maj+Tab` bascule entre les deux espaces.
- Un onglet **Règles personnelles** indépendant est ajouté. Son sommaire permet d'ajouter, renommer, déplacer et supprimer ses chapitres ; les profils existants continuent d'être ouverts et enregistrés en `.mts`.
- Recherche dans la page active (`Ctrl+F` ou bouton **Rechercher**), avec sélection et défilement jusqu'au prochain résultat ; la recherche revient au début après la fin de page.
- Import et export de la page active en Markdown (`.md`). Les titres, paragraphes, emphases, listes simples, liens, citations et blocs de code courants sont pris en charge. Les objets mathématiques/illustrations propres à MathEOS ne sont pas représentés dans le Markdown.
- Sauvegarde automatique du profil actif toutes les dix minutes et à la fermeture, avec copies horodatées sous `Documents/Autosave-Maths11`.
- Scripts de lancement et de fabrication d'une archive portable, et construction/test automatisés via GitHub Actions.

Les thèmes et dessins de l'interface hérités de MathEOS ne sont pas encore entièrement adaptés aux codes visuels de Windows 11. La gestion de plusieurs cahiers distincts par matière (au-delà du cahier de règles autonome), l'import/export des profils depuis un écran dédié (les profils peuvent toutefois déjà être ouverts et enregistrés au format `.mts`), le suivi automatisé de la consommation RAM/batterie ainsi qu'un thème système clair/sombre et des animations désactivables restent des chantiers à réaliser. Ces fonctions ne sont pas présentées comme terminées.

## Construire et exécuter

**Prérequis de développement :** JDK 8 et Maven 3. Le JDK est nécessaire pour compiler ; seul Java est requis pour lancer l'application portable.

Linux/macOS :

```sh
./scripts/package-portable.sh
```

Windows (PowerShell) :

```powershell
mvn -B clean package
```

L'archive générée par le script est `target/Maths11-1.4.4.1-portable.zip`. Extraire directement son contenu puis lancer `run-linux.sh` ou `run-macos.command`. Une fois le JAR construit, il peut aussi être lancé avec `java -jar Maths11.jar` si Java est installé. Le workflow GitHub publie deux dossiers prêts à extraire dans **Actions → Artifacts** : `Maths11-portable-Windows` contient son propre runtime Java et se lance avec `run-windows.bat` ; `Maths11-portable-Linux` utilise le Java installé sur la machine. Chaque artefact est un seul téléchargement ZIP contenant directement les fichiers du dossier, sans ZIP Maths11 imbriqué.

L'archive contient `Maths11.jar`, les dossiers `Langues`, `Themes`, `images` et les licences. Les données utilisateur et les fichiers de sauvegarde restent hors de ce dossier portable.

## Tests et vérifications

`mvn test` exécute les tests de conversion Markdown. Le workflow GitHub Actions construit l'archive portable et publie le ZIP comme artefact de build. Les tests de stabilité prolongés, de consommation mémoire/batterie et de fermeture réelle doivent encore être effectués sur des postes Windows, macOS et Linux ; le dépôt ne prétend pas remplacer ces tests matériels.

## Licence

Voir `LICENSE.TXT` et `LICENSE_FR.TXT`. Les conditions additionnelles de redistribution d'origine s'appliquent aux composants issus de MathEOS.
