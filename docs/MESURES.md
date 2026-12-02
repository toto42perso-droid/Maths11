# Mesurer la stabilité, la mémoire et la batterie de Maths11

Ce document décrit comment relever des chiffres sur un vrai PC Windows. Les outils sont fournis avec le dossier portable ; les relevés eux-mêmes restent à faire sur les ordinateurs des élèves (voir « Ce qui reste à faire » à la fin).

## Les deux outils

| Outil | Ce qu'il relève | Où il écrit |
| --- | --- | --- |
| Mode diagnostic de Maths11 | Mémoire Java, fils d'exécution, temps processeur, ramasse-miettes, délai de réponse de l'interface, erreurs non rattrapées | `maths11-<date>-mesures.csv`, `-erreurs.log`, `-resume.txt` |
| `scripts\measure-windows.ps1` | Mémoire du processus vue par Windows, temps processeur, fils, handles, charge de la batterie | `windows-<date>-mesures.csv`, `-resume.txt` |

Le script lance Maths11 en mode diagnostic : les deux séries de fichiers arrivent dans le même dossier (par défaut `Documents\Maths11-mesures`).

Le mode diagnostic est inactif en utilisation normale. Il peut aussi être demandé seul, sans le script :

- en ajoutant `-Dmaths11.diagnostic=true` à la ligne de commande Java ;
- ou en définissant la variable d'environnement `MATHS11_DIAGNOSTIC=1` avant de lancer Maths11 (`Maths11.exe` ou `run-windows.bat`).

Sans autre réglage, il écrit dans `Maths11\diagnostic` du dossier de l'utilisateur, une ligne toutes les 10 secondes. `-Dmaths11.diagnostic.periode=<secondes>` et `-Dmaths11.diagnostic.dossier=<dossier>` changent ces deux réglages.

## Lancer une mesure

Depuis le dossier portable, dans une fenêtre PowerShell :

```powershell
powershell -ExecutionPolicy Bypass -File scripts\measure-windows.ps1 -DurationSeconds 1800
```

Options utiles :

- `-DurationSeconds` : durée de la mesure (600 par défaut) ; `-IntervalSeconds` : écart entre deux relevés (5 par défaut).
- `-ProfilePath C:\chemin\eleve.mts` : ouvre directement un profil.
- `-OutputFolder` : dossier des relevés.
- `-JavaOptions '-Dmaths11.theme.systeme=sombre'` : force le thème automatique en sombre (ou `clair`) pour comparer les deux. Avec cette option, Maths11 ne surveille plus le réglage de Windows.
- `-ProcessId 1234` : mesure un Maths11 déjà lancé (sans les fichiers du mode diagnostic s'il n'a pas été demandé au lancement).
- `-ScreenshotPath` : enregistre une capture d'écran à la fin.

À la fin de la durée, le script affiche le résumé et laisse Maths11 ouvert. L'option `-StopAtEnd` ferme l'application ; elle est prévue pour les essais automatiques, pas pour une séance de travail.

## Scénarios proposés

Faire chaque scénario sur batterie (secteur débranché, luminosité fixe, Wi-Fi dans son état habituel, aucune autre application), en partant d'une batterie chargée à plus de 80 %.

1. **Repos, animations activées** — ouvrir un profil, placer le curseur dans la page, ne plus toucher l'ordinateur pendant 30 minutes.
2. **Repos, animations désactivées** — même chose après avoir décoché « Animations » dans Options > Affichage. La comparaison avec le scénario 1 donne le coût du curseur clignotant.
3. **Prise de cours** — 45 à 60 minutes de saisie réelle : texte, une formule, une figure, un tableau, une opération, changements d'onglet, insertion dans le cours, enregistrement.
4. **Longue durée** — laisser l'application ouverte une demi-journée avec quelques retours pour écrire. Au moins trois sauvegardes automatiques ont lieu (une toutes les dix minutes).
5. **Thème clair puis thème sombre** — refaire le scénario 1 avec chaque thème si l'écran est de type OLED ; sur un écran LCD la différence attendue est négligeable.

Pour avoir un point de comparaison, relever aussi la décharge de la batterie pendant 30 minutes sans Maths11, dans les mêmes conditions.

## Lire les résultats

Dans `windows-<date>-resume.txt` :

- `arret_inattendu` : 1 si Maths11 s'est fermé avant la fin de la mesure (avec `code_de_sortie`).
- `memoire_travail_max_mo` et `memoire_privee_max_mo` : mémoire maximale vue par Windows.
- `cpu_moyen_pct_un_coeur` : part d'un cœur utilisée en moyenne ; `cpu_moyen_pct_machine` : la même valeur ramenée à tous les cœurs.
- `batterie_perdue_pct_par_heure` : rempli seulement si l'ordinateur est resté sur batterie pendant toute la mesure.

Dans `maths11-<date>-resume.txt` :

- `tas_utilise_max_mo` : mémoire Java réellement occupée, au plus haut.
- `interface_delai_max_ms` : plus long délai de réponse de l'interface relevé par un sondage.
- `interface_attente_max_ms` : plus long blocage observé (un sondage resté sans réponse au relevé suivant).
- `erreurs` : nombre d'erreurs non rattrapées ; leur détail est dans `maths11-<date>-erreurs.log`.

Points à regarder dans les fichiers CSV :

- **Stabilité** : `erreurs` reste à 0, `arret_inattendu` à 0, `interface_attente_ms` à 0.
- **Fuite de mémoire** : sur le scénario 4, `tas_utilise_mo` doit redescendre après chaque passage du ramasse-miettes (`gc_nombre` augmente) au lieu de monter sans fin ; `fils` doit rester stable.
- **Repos** : dans les scénarios 1 et 2, `cpu_pct_un_coeur` doit rester proche de zéro entre deux sauvegardes automatiques.

Les relevés du mode diagnostic réveillent l'application une fois par période : pour une mesure de batterie fine, garder la période par défaut (10 s) ou l'allonger.

Windows fournit aussi un rapport complet de la batterie, utile pour vérifier la capacité réelle de celle-ci :

```powershell
powercfg /batteryreport /output "$env:USERPROFILE\Documents\rapport-batterie.html"
```

## Ce qui reste à faire

Aucune mesure n'a encore été faite sur un PC portable réel : les scénarios ci-dessus restent à exécuter, et leurs chiffres à noter ici.

Les outils sont exécutés à chaque construction du dépôt sur une machine virtuelle Windows (4 cœurs, pas de batterie), où ils servent de test de démarrage : un profil de démonstration est ouvert pendant 40 secondes, sans aucune saisie. Relevé du 2 décembre 2026, à titre d'ordre de grandeur seulement :

| Thème | Mémoire de travail max. | Mémoire privée max. | Tas Java utilisé (fin) | Processeur moyen (démarrage compris) | Processeur au dernier relevé | Délai max. de l'interface | Erreurs |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Clair | 172,9 Mo | 199,6 Mo | 41,7 Mo | 14,4 % d'un cœur | 1,2 % d'un cœur | 58 ms | 0 |
| Sombre | 186,7 Mo | 213,9 Mo | 31,9 Mo | 14,8 % d'un cœur | 0,3 % d'un cœur | 72 ms | 0 |

D'une construction à l'autre, ces valeurs bougent : sur deux exécutions du même jour, le processeur moyen est allé de 14 % à 21 % d'un cœur et le délai maximal de l'interface de 58 ms à 82 ms. Elles ne disent rien de la batterie, d'une séance longue ni d'un ordinateur d'élève.
