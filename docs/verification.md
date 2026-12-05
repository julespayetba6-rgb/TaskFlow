# Vérification manuelle de TaskFlow

Ce document présente les scénarios réellement exécutés, avec des données fictives uniquement.

- **Environnement** : Windows, JDK 23, exécution depuis IntelliJ IDEA (scénario 12 : JDK 17).
- **Version vérifiée** : branche `main` après la fusion de tous les récits (US-01 à US-15).
- **Point de départ** : sauf mention contraire, le dossier `data/` est retiré avant le test pour partir d'un fichier absent.
- Les scénarios marqués « (revue PR #…) » ont été exécutés pendant la revue de la pull request indiquée, avant sa fusion.

## Tableau des scénarios

| # | Scénario | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | Liste vide | Aucun fichier `data/` ; option `2` | Message indiquant qu'aucune tâche n'est présente | « Aucune tâche pour le moment. » | Conforme |
| 2 | Ajout valide | `1` → « Courses » → Entrée → Entrée | Identifiant attribué ; priorité Normale, aucune échéance, statut À faire | « Tâche ajoutée avec l'identifiant 2. » ; affichage `[ ] #2 Courses \| priorité : Normale \| échéance : aucune` | Conforme |
| 3 | Titre invalide | `1` → titre composé de 3 espaces → Entrée → Entrée | Titre refusé, aucune tâche ajoutée | Aucune tâche ajoutée (la tâche créée ensuite reçoit l'identifiant 1). Le refus n'arrive qu'après la saisie de la priorité et de l'échéance | Conforme, avec anomalie A2 |
| 4 | Liste de plusieurs tâches | Tâches « Rapport » (Élevée, terminée) et « Courses » (Basse) ; option `2` | Toutes les tâches avec toutes leurs informations | `[x] #1 Rapport \| priorité : Élevée \| échéance : aucune` et `[ ] #2 Courses \| priorité : Basse \| échéance : aucune` | Conforme |
| 5 | Tâche terminée | Tâche #1 ; `3` → `1`, puis de nouveau `3` → `1` | Seul le statut de la tâche #1 change ; une tâche déjà terminée est signalée | 1ʳᵉ fois : « La tâche #1 est maintenant terminée. », affichage `[x]`. 2ᵉ fois : même message, rien ne signale qu'elle l'était déjà | Partiellement conforme : anomalie A1 |
| 6 | Identifiant inconnu | `3` → `99` (revue PR #35) ; `4` → `99` (revue PR #38) ; `5` → `3` → `99` (revue PR #37) | Message, données conservées | « Erreur : Aucune tâche ne porte l'identifiant 99. » ; les tâches existantes sont inchangées | Conforme |
| 7 | Priorité | `4` → `2` → `B` ; puis `4` → `1` → `Z` → `A` | Valeur autorisée acceptée ; valeur invalide refusée sans changer la priorité | « La priorité de la tâche #2 est maintenant : Basse. » ; pour `Z` : « Priorité inconnue : tapez B, N, E ou A. », puis « Opération annulée. » ; la tâche #1 reste Normale | Conforme |
| 8 | Échéance | Ajout avec `2026-11-30` ; `5` → `1` → `1` → `2026-12-15` ; `5` → `3` → `1` ; dates `2026-12--15` et `2026-02-30` | Ajout, modification et retrait fonctionnent ; format incorrect et date impossible refusés | Échéances enregistrées puis affichées ; retrait → « échéance : aucune » ; les deux dates invalides → « Erreur : la date doit être au format AAAA-MM-JJ. » | Conforme, avec anomalie A3 |
| 9 | Sauvegarde et redémarrage | 2 tâches (une terminée, sans échéance) ; `6`, `0`, relance, `2` | Toutes les informations retrouvées | « Sauvegarde réussie : 2 tâches enregistrées. » ; après relance, les 2 tâches sont identiques (identifiants, statuts, priorités, échéances absentes) | Conforme |
| 10 | Ajout après rechargement | Fichier contenant les identifiants 1 et 2 ; ajout de « Sport » | Identifiant distinct des tâches chargées | « Tâche ajoutée avec l'identifiant 3. » | Conforme |
| 11-A | Fichier absent | Dossier `data/` retiré ; lancement | Démarrage avec une liste vide | Le menu s'affiche sans erreur ; option `2` → « Aucune tâche pour le moment. » | Conforme |
| 11-B | Fichier mal formé | Ligne ajoutée `4;URGENT;;A_FAIRE;Test` ; lancement | Message, arrêt du démarrage, fichier non modifié | « Impossible de démarrer TaskFlow : le fichier data\taches.txt est mal formé (ligne 4 : priorité inconnue « URGENT ») » ; arrêt sans menu, code de sortie 1 ; fichier inchangé | Conforme |
| 11-C | Fichier mal formé (autres cas) | Identifiant en double `1;BASSE;;A_FAIRE;Tache C` (revue PR #29) ; ligne `abc` (revue PR #28) | Message précis, arrêt | « …mal formé (ligne 3 : l'identifiant 1 est en double) » ; pour `abc` : arrêt avec message ; fichier inchangé | Conforme |
| 12-A | Échec d'écriture | 1 tâche ajoutée ; `data/taches.txt` mis en lecture seule (`attrib +R`) ; option `6` | Échec signalé, jamais « Sauvegarde réussie » | « Erreur : impossible d'écrire dans le fichier de données. Les modifications n'ont pas été sauvegardées. » | Conforme |
| 12-A (suite) | Pas de fichier temporaire restant | `dir data` après l'échec | Seul `taches.txt` est présent | Aucun fichier `.tmp` | Conforme |
| 12-A (reprise) | Lecture seule retirée | `attrib -R` ; option `6` | La sauvegarde réussit, rien n'est perdu | « Sauvegarde réussie » avec le même nombre de tâches | Conforme |
| 12-B | Échec d'écriture (autre cas) | Un **fichier** nommé `data` à la place du dossier ; 1 tâche ; option `6`, puis `2` | Même message d'échec ; le menu reste utilisable | Message d'erreur affiché ; `2` affiche toujours la tâche | Conforme |

## Tests automatisés

`test/taskflow/persistance/TestChargement.java` (lancé comme un programme `main`) vérifie le chargement : fichier absent → liste vide ; relecture de toutes les informations, y compris un titre contenant `;` et une échéance absente ; 7 cas de fichier mal formé. Résultat observé : « Tous les tests passent. »

## Anomalies connues non corrigées

| Id | Scénario | Description | Impact |
|---|---|---|---|
| A1 | 5 | Marquer une tâche déjà terminée affiche « est maintenant terminée » au lieu de signaler qu'elle l'était déjà | Faible : aucune donnée n'est modifiée, mais le critère « correctement signalée » n'est pas respecté |
| A2 | 3 | Le titre vide est refusé seulement après la saisie de la priorité et de l'échéance | Faible : aucune tâche invalide n'est créée |
| A3 | 8 | Une date impossible (`2026-02-30`) est refusée avec un message qui parle du format | Faible : la date est bien refusée |
| A4 | 8 | Sous-menu Échéance : les choix 1 et 2 font la même opération ; retirer une échéance absente affiche une confirmation | Faible |

Ces anomalies sont reprises dans la section « Limites et anomalies connues » du README et pourront être traitées dans la partie suivante du projet.


## Mini-projet 2 (version 1.1.0)

Exécuté sous Windows, JDK 23, à partir d'une copie neuve de `main` (aucun fichier `target/` ni `logs/`).

| # | Scénario | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | Non-régression | `bash verification/rejouer.sh` (9 scénarios, références v1.0.0) | Sortie identique | 9/9 après chaque refactoring et à la livraison | Conforme |
| 2 | Données de la 1.0.0 | `verification/donnees/taches-v1.txt` (sauvegardé par v1.0.0), scénario 07 | Rechargé sans perte | Les 2 tâches reviennent, nouvel identifiant 3 | Conforme |
| 3 | Construction depuis une copie neuve | `./mvnw clean package` puis `java -jar target/…jar` | Build réussi, le JAR se lance | BUILD SUCCESS, le menu s'affiche | Conforme |
| 4 | JAR de la release | `java -jar taskflow-1.1.0.jar` téléchargé depuis la release | Démarre avec seulement Java | Voir la note ci-dessous | Conforme |
| 5 | Export nominal | 1 tâche « Rapport », option 7, nom `ok` | Classeur avec en-tête et la tâche | « Export réussi : 1 tâche exportée dans ok.xlsx » | Conforme |
| 6 | Export d'une liste vide | Aucune tâche, option 7, nom `vide` | En-tête seul | « Export réussi : 0 tâche exportée dans vide.xlsx » | Conforme |
| 7 | Échec d'export | Nom `dossier-inexistant/x` | Message clair, journalisé, pas de succès | « Erreur : impossible d'exporter vers dossier-inexistant/x.xlsx. », exception dans le journal | Conforme |
| 8 | Journal | `logs/taskflow.log` après les scénarios | Événements INFO / WARN / ERROR, identifiants seulement | Démarrage, arrêt, tâches chargées, sauvegarde, export (INFO) ; choix invalide, identifiant inconnu, déjà terminée (WARN) ; fichier mal formé, échec d'export (ERROR) | Conforme |
| 9 | Message Log4j | Export avec POI | Aucun message Log4j ni SLF4J dans la console | Aucun (pont `log4j-to-slf4j`, voir `docs/build.md`) | Conforme |

Note sur le scénario 4 : le JAR joint à la release est celui produit par `./mvnw clean package` sur l'étiquette `v1.1.0`, puis relancé avec `java -jar` après téléchargement.