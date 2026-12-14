# Organisation de l'équipe — TaskFlow (Mini-projet 1)

## Objectif du produit

TaskFlow est un outil interne, en ligne de commande, pour l'équipe de soutien d'une entreprise de services informatiques. Il permet de conserver une liste de tâches, de leur attribuer une priorité et une échéance, de les marquer comme terminées, et de retrouver les données à la prochaine utilisation.

## Équipe et rôles

| Membre | Compte GitHub | Rôle |
|---|---|---|
| Souleymane Ba | `julespayetba6-rgb` | Coordination : création du dépôt, des Issues et du tableau, squelette du projet, suivi des revues et des fusions |
| Moussa Camara | `MoCa55` | Développement : affichage, statut et priorité |
| Elhadj Mamadou Malick Barry | `elhadjmamadoumalickbarry-tech` | Développement : gestion des échéances |
| Alpha Ibrahima Sow | `sowalphaibrahima100-cpu` | Développement : sauvegarde et identifiants |
| Astrid Ivan Kamto | `astridkamto-cyber` | Développement : chargement du fichier et cas d'erreur |

La coordination ne remplace pas la contribution : chaque membre est l'auteur d'au moins deux récits et a relu des pull requests d'autres membres.

## Règles de fonctionnement

- **Communication** : groupe de discussion de l'équipe pour les questions rapides ; commentaires dans les Issues et les pull requests pour tout ce qui concerne un récit.
- **Prise de décision** : les choix qui touchent tout le projet (architecture en couches, format du fichier, règle d'erreurs) sont décidés en équipe, puis notés dans le README ou dans les Issues.
- **Signalement des blocages** : capture d'écran dans le groupe dès qu'un membre bloque ; un autre membre aide sans modifier la branche de la personne bloquée.
- **Vérification** : chaque pull request est relue **et testée** par un autre membre, qui décrit dans sa revue ce qu'il a essayé.
- **Intégration** : une branche par récit (`feature/US-XX-…`), une pull request avec `Closes #N`, fusion après approbation, suppression de la branche.
- **Règles de code** : le service (`GestionnaireTaches`) n'affiche jamais rien ; seule la console affiche. Une donnée invalide ou un identifiant inconnu lance une `IllegalArgumentException` avec un message clair, affiché par la console.

## Backlog

Le backlog est constitué des **Issues GitHub** : https://github.com/julespayetba6-rgb/TaskFlow/issues?q=is%3Aissue

- 15 récits utilisateurs (US-01 à US-15), label « récit utilisateur », chacun avec son récit, au moins deux critères d'acceptation (dont un cas d'erreur), sa priorité et son estimation.
- 1 tâche technique (T-01 : squelette du projet), distinguée des récits.

Tableau de suivi (GitHub Projects) : https://github.com/users/julespayetba6-rgb/projects/3

## Priorités et estimations

Les récits sont ordonnés selon la demande du client : d'abord pouvoir ajouter et voir ses tâches, ensuite les gérer, puis les retrouver après fermeture, et enfin traiter les cas d'erreur.

Échelle d'estimation relative : 1 = très petit, 2 = petit, 3 = moyen, 5 = gros.

| Ordre | Récit | Estimation | Justification |
|---|---|---|---|
| 1 | US-01 Ajouter une tâche | 3 | Base de toute l'application |
| 2 | US-02 Priorité et échéance à l'ajout | 3 | Au cœur de la demande du client |
| 3 | US-04 Afficher la liste | 2 | Nécessaire pour vérifier les autres récits |
| 4 | US-03 Quitter proprement | 1 | Indispensable mais très simple |
| 5 | US-05 Marquer terminée | 2 | But principal du suivi des tâches |
| 6 | US-06 Modifier la priorité | 2 | Utile, l'application reste utilisable sans |
| 7–9 | US-07, US-08, US-09 Échéances | 2, 1, 1 | Complètent la gestion des échéances, du plus fréquent au moins fréquent |
| 10–11 | US-10 Sauvegarder, US-13 Recharger | 3, 3 | « Retrouver nos données » : demande explicite du client |
| 12–13 | US-12 Identifiants uniques, US-14 Fichier absent | 2, 1 | Cohérence des données, première utilisation |
| 14–15 | US-11 Échec de sauvegarde, US-15 Fichier corrompu | 2, 3 | Cas d'erreur, après le fonctionnement normal |

## Définition de terminé

Un récit passe dans la colonne **Terminé** seulement si :

1. tous ses critères d'acceptation sont vérifiés ;
2. le programme compile et a été testé manuellement, et les `// TODO` et messages « pas encore disponible » du récit ont été retirés ;
3. la règle des couches est respectée (aucun affichage dans le service) ;
4. une pull request avec `Closes #N` a été relue **et testée** par un autre membre, qui a approuvé en décrivant ses vérifications ;
5. la pull request est fusionnée dans `main` sans conflit et la version commune a été relancée ;
6. la documentation utile est à jour (README, format du fichier, vérifications).

## Itérations

### Itération 1 — Ajouter, afficher et quitter

- **Objectif** : une première version utilisable où l'on peut ajouter des tâches, les voir et quitter.
- **Récits** : T-01 (squelette), US-01, US-02, US-03, US-04.
- **Principales tâches** : création du dépôt, des Issues et du tableau ; squelette en couches (modele, service, persistance, console) ; validation du titre, de la priorité et de la date.
- **Version obtenue** : menu fonctionnel, ajout avec valeurs par défaut, affichage de la liste, sortie propre.
- **Vérifications** : scénarios 1 à 4 ; revues et tests des pull requests.
- **Observations et ajustements** :
    - Une pull request (US-02) a été fusionnée sans approbation : on a rappelé que la fusion se fait seulement après une revue approuvée.
    - Des méthodes inexistantes et des accolades mal placées ont été repérées en revue (US-04) : chaque auteur doit lancer le programme avant d'ouvrir sa pull request.
    - Conflits fréquents dans `InterfaceConsole.java` : on a décidé de toujours partir de `main` à jour avant de créer une branche.

### Itération 2 — Gérer les tâches et retrouver les données

- **Objectif** : rendre l'application complète : statut, priorité, échéances, sauvegarde, rechargement et cas d'erreur.
- **Récits** : US-05 à US-15.
- **Principales tâches** : recherche d'une tâche par identifiant (`trouverTache`), sous-menu des échéances, format de fichier `id;priorite;echeance;statut;titre`, écriture via un fichier temporaire, chargement ligne par ligne avec messages précis, calcul du prochain identifiant.
- **Version obtenue** : toutes les fonctionnalités de l'énoncé, vérifiées sur `main` après fusion.
- **Vérifications** : scénarios 5 à 12 (voir [verification.md](verification.md)) et `TestChargement`.
- **Observations et ajustements** :
    - Des pull requests créées sur des branches trop anciennes mélangeaient plusieurs récits (#20, #25, #32, #33) : elles ont été fermées et refaites depuis `main`, **une pull request par récit** (#35, #38, #36, #37).
    - Plusieurs pull requests ne modifiaient que la console et oubliaient le service : ajout à la définition de terminé du retrait des `TODO` et des messages « pas encore disponible ».
    - Un affichage dans le service (double message) a été repéré en revue et corrigé (#37).
    - Les trois récits de chargement (US-13, 14, 15) touchaient la même méthode : ils ont été fusionnés dans l'ordre 14 → 13 → 15, en récupérant `main` dans chaque branche avant la fusion.
    - Amélioration retenue pour la suite : des tests automatisés JUnit pour éviter les régressions.

## Contribution de chaque membre

Liens utiles : [toutes les pull requests](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr) · [toutes les Issues](https://github.com/julespayetba6-rgb/TaskFlow/issues?q=is%3Aissue)

| Membre | Récits réalisés (Issues) | Pull requests | Revues effectuées |
|---|---|---|---|
| Souleymane Ba | T-01, [US-01](https://github.com/julespayetba6-rgb/TaskFlow/issues/1), [US-02](https://github.com/julespayetba6-rgb/TaskFlow/issues/2), [US-03](https://github.com/julespayetba6-rgb/TaskFlow/issues/3) | [PR de Souleymane](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3Ajulespayetba6-rgb) | [Revues](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+reviewed-by%3Ajulespayetba6-rgb), notamment #19, #27, #28, #29, #31, #34, #35, #36, #37, #38 |
| Moussa Camara | [US-04](https://github.com/julespayetba6-rgb/TaskFlow/issues/4), [US-05](https://github.com/julespayetba6-rgb/TaskFlow/issues/5), [US-06](https://github.com/julespayetba6-rgb/TaskFlow/issues/6) | [#18](https://github.com/julespayetba6-rgb/TaskFlow/pull/18), [#35](https://github.com/julespayetba6-rgb/TaskFlow/pull/35), [#38](https://github.com/julespayetba6-rgb/TaskFlow/pull/38) | [Revues](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+reviewed-by%3AMoCa55) |
| Elhadj Mamadou Malick Barry | [US-07](https://github.com/julespayetba6-rgb/TaskFlow/issues/7), [US-08](https://github.com/julespayetba6-rgb/TaskFlow/issues/8), [US-09](https://github.com/julespayetba6-rgb/TaskFlow/issues/9) | [#23](https://github.com/julespayetba6-rgb/TaskFlow/pull/23), [#36](https://github.com/julespayetba6-rgb/TaskFlow/pull/36), [#37](https://github.com/julespayetba6-rgb/TaskFlow/pull/37) | [Revues](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+reviewed-by%3Aelhadjmamadoumalickbarry-tech) |
| Alpha Ibrahima Sow | [US-10](https://github.com/julespayetba6-rgb/TaskFlow/issues/10), [US-11](https://github.com/julespayetba6-rgb/TaskFlow/issues/11), [US-12](https://github.com/julespayetba6-rgb/TaskFlow/issues/12) | [#19](https://github.com/julespayetba6-rgb/TaskFlow/pull/19), [#31](https://github.com/julespayetba6-rgb/TaskFlow/pull/31), [#34](https://github.com/julespayetba6-rgb/TaskFlow/pull/34) | [Revues](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+reviewed-by%3Asowalphaibrahima100-cpu) |
| Astrid Ivan Kamto | [US-13](https://github.com/julespayetba6-rgb/TaskFlow/issues/13), [US-14](https://github.com/julespayetba6-rgb/TaskFlow/issues/14), [US-15](https://github.com/julespayetba6-rgb/TaskFlow/issues/15) | [#28](https://github.com/julespayetba6-rgb/TaskFlow/pull/28), [#27](https://github.com/julespayetba6-rgb/TaskFlow/pull/27), [#29](https://github.com/julespayetba6-rgb/TaskFlow/pull/29) | [Revues](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+reviewed-by%3Aastridkamto-cyber) |


## Mini-projet 2 (version 1.1.0)

### Backlog du mini-projet 2

- Tâches techniques : T-02 filet de sécurité ([#40](https://github.com/julespayetba6-rgb/TaskFlow/issues/40)), T-03 Maven ([#60](https://github.com/julespayetba6-rgb/TaskFlow/issues/60)), T-04 journal ([#61](https://github.com/julespayetba6-rgb/TaskFlow/issues/61)), T-05 JAR et release ([#64](https://github.com/julespayetba6-rgb/TaskFlow/issues/64)).
- Refactorings R1 à R8 ([#42](https://github.com/julespayetba6-rgb/TaskFlow/issues/42) à [#49](https://github.com/julespayetba6-rgb/TaskFlow/issues/49)) : diagnostic et avant/après dans [refactoring.md](refactoring.md). R3 n'a pas été réalisé.
- Nouveaux récits : US-16 export Excel ([#62](https://github.com/julespayetba6-rgb/TaskFlow/issues/62)), US-17 liste vide et échec d'export ([#63](https://github.com/julespayetba6-rgb/TaskFlow/issues/63)).
- Anomalie corrigée : encodage du filet sous Java 17 ([#56](https://github.com/julespayetba6-rgb/TaskFlow/issues/56), PR [#57](https://github.com/julespayetba6-rgb/TaskFlow/pull/57)).

### Ordre de réalisation et ajustements

1. Étiquette `v1.0.0`, puis filet de sécurité (9 scénarios rejouables) avant toute modification.
2. Refactorings, une PR par odeur, `rejouer.sh` → 9/9 après chaque petit pas.
3. Passage à Maven seulement après les refactorings, parce qu'il déplace tous les fichiers (`git mv`).
4. Journal, export Excel, puis JAR exécutable.

Ajustements : les PR ouvertes longtemps ont dû être mises à jour avec `main` après chaque fusion (R4 après R2, R6 et Maven ; US-16 après le journal) ; on a demandé d'attendre avant de pousser pour fusionner dans l'ordre et limiter les conflits.

### Contribution de chaque membre (mini-projet 2)

Les PR de chaque membre : [Souleymane](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3Ajulespayetba6-rgb) · [Moussa](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3AMoCa55) · [Elhadj](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3Aelhadjmamadoumalickbarry-tech) · [Alpha](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3Asowalphaibrahima100-cpu) · [Astrid](https://github.com/julespayetba6-rgb/TaskFlow/pulls?q=is%3Apr+author%3Aastridkamto-cyber)

| Membre | Refactoring | Volets B, C, D | Autre |
|---|---|---|---|
| Souleymane Ba | R7 ([#65](https://github.com/julespayetba6-rgb/TaskFlow/pull/65)), R8 ([#54](https://github.com/julespayetba6-rgb/TaskFlow/pull/54)) | Maven ([#66](https://github.com/julespayetba6-rgb/TaskFlow/pull/66)), journal T-04 | Diagnostic, filet de sécurité, coordination, revues, documentation |
| Elhadj Mamadou Malick Barry | R1 ([#50](https://github.com/julespayetba6-rgb/TaskFlow/pull/50)), R2 ([#59](https://github.com/julespayetba6-rgb/TaskFlow/pull/59)) | JAR exécutable T-05 (maven-shade-plugin) | Diagnostic (R1, R2) |
| Astrid Ivan Kamto | R4 ([#58](https://github.com/julespayetba6-rgb/TaskFlow/pull/58)) | | Diagnostic (R4) |
| Moussa Camara | R5 ([#51](https://github.com/julespayetba6-rgb/TaskFlow/pull/51)) | | Diagnostic (R5) |
| Alpha Ibrahima Sow | R6 ([#55](https://github.com/julespayetba6-rgb/TaskFlow/pull/55)) | Export Excel US-16 ([#67](https://github.com/julespayetba6-rgb/TaskFlow/pull/67)) | Correction du filet ([#57](https://github.com/julespayetba6-rgb/TaskFlow/pull/57)), début de build.md |

US-17 (liste vide et échec d'export) n'a pas été fusionnée à temps. Ses critères sont toutefois couverts par le code de US-16 (classeur avec en-tête seul pour une liste vide, message d'erreur journalisé en cas d'échec), comme le montrent les scénarios 6 et 7 de `verification.md`.