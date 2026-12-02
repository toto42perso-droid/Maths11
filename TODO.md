# Liste des tâches Maths11

## À faire ensuite

- [x] **Importer et enregistrer les profils avec les boîtes de dialogue natives de Windows** (Explorateur Windows : Ouvrir/Enregistrer sous), avec filtre `.mts` / `.bmc`.
- [x] Permettre plusieurs cahiers indépendants par matière, avec gestion des chapitres (`Fichier > Mes cahiers...`).
- [x] Proposer un thème clair et un thème sombre au style de Windows 11, avec un thème automatique qui suit le réglage de Windows (lu au lancement).
- [x] Ajouter des préférences visuelles (`Options > Affichage...` : thème, taille des textes) et rendre les animations désactivables.
- [x] Fournir les outils de mesure : mode diagnostic, `scripts/measure-windows.ps1`, procédure dans `docs/MESURES.md`.
- [ ] **Mesurer la stabilité, la mémoire et l'impact batterie sur de vrais PC Windows** en suivant `docs/MESURES.md`. Les seuls chiffres disponibles viennent de la machine de construction (machine virtuelle, sans batterie, 40 secondes).
- [ ] Relire les thèmes clair et sombre sur un PC Windows 11 : barre de titre, mise à l'échelle 125 % / 150 %, tous les outils (géométrie, fonctions, évaluations).
- [ ] Redessiner les icônes héritées de MathEOS dans le style de Windows 11.
- [ ] Suivre un changement clair/sombre de Windows pendant que Maths11 est ouvert (aujourd'hui : au lancement suivant).

## Corrigé dans cette passe

- [x] Ne publier que des versions portables Windows.
- [x] Inclure l'API et l'implémentation JAXB requises par Java 17 (MathEOS utilise `javax.xml.bind`).
- [x] Ajouter un test qui échoue si JAXB ou son fournisseur ne peut pas s'initialiser.
- [x] Une sélection de fichier de profil invalide affiche désormais une erreur au lieu d'échouer silencieusement.
- [x] Sur Windows, l'ouverture et l'enregistrement des profils utilisent les dialogues standard de l'Explorateur Windows via les boîtes de dialogue Windows Forms ; le repli Swing reste disponible sur les autres plateformes de développement.
- [x] Les fenêtres transmettent plusieurs tailles d'icône à Windows ; les tailles réduites utilisent un dessin Maths11 simplifié.
- [x] Annuler l'enregistrement pendant la création d'un profil interrompt proprement le flux et revient au choix de départ.
- [x] L'artefact téléchargeable GitHub contient directement le dossier portable. Pas de ZIP portable imbriqué dans l'archive d'artefact.
- [x] Le paquet Windows embarque désormais un runtime Java autonome ; le lanceur garde la console ouverte et affiche les erreurs.
