# TaskFlow

Gestionnaire de tâches en Java console — INF1763, Mini-projet 1.

## Équipe
- Souleymane Ba
- Elhadj Mamadou Malick Barry
- Moussa Camara
- Astrid Ivan Kamto 
- Alpha Ibrahima Sow

## Prérequis
- JDK 17 ou plus récent (testé avec **JDK 23**)
- Git

## Compiler et exécuter

Depuis la racine du projet :

**Windows (PowerShell)**
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out taskflow.Main
```

**macOS / Linux**
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out taskflow.Main
```

Par défaut, les données sont enregistrées dans `data/taches.txt`.
On peut indiquer un autre fichier : `java -cp out taskflow.Main mon_fichier.txt`

## Structure du code

```
src/taskflow/
├── Main.java          → point d'entrée
├── console/           → menu, saisies et affichage (seule couche qui utilise la console)
├── service/           → règles métier (GestionnaireTaches)
├── persistance/       → lecture et écriture du fichier de données
└── modele/            → Tache, Priorite, Statut
```

## Fonctionnalités
| Option du menu | Fonctionnalité | Récit |
|---|---|---|
| 1 | Ajouter une tâche : titre obligatoire, priorité (Normale par défaut) et échéance facultatives, `A` pour annuler | US-01, US-02 |
| 2 | Afficher les tâches : statut `[ ]` / `[x]`, priorité, échéance (ou « aucune »), message si la liste est vide | US-04 |
| 3 | Marquer une tâche comme terminée | US-05 |
| 4 | Modifier la priorité d'une tâche | US-06 |
| 5 | Gérer l'échéance : attribuer, modifier ou retirer | US-07, US-08, US-09 |
| 6 | Sauvegarder, avec un message clair si l'écriture échoue | US-10, US-11 |
| 8 | Envoyer le résumé des tâches au service de rapports (envoi simulé) — voir [Résumé des tâches](#résumé-des-tâches) | #81 |
| 0 | Quitter avec un message d'au revoir ; un choix invalide affiche un message | US-03 |
- Exporter la liste des tâches dans un classeur Excel (`.xlsx`) — voir [Export Excel](#export-excel)

Au démarrage, les tâches sont rechargées depuis le fichier (US-13). Si le fichier est absent, la liste est vide (US-14). Les nouveaux identifiants suivent le plus grand identifiant chargé (US-12). Si le fichier est mal formé, le programme indique la ligne et le problème, puis s'arrête sans modifier le fichier (US-15).

## Exemple d'utilisation

```
Votre choix : 1
Titre de la tâche : Rapport
Priorité (B = Basse, N = Normale, E = Élevée) [Entrée = Normale, A = annuler] : E
Échéance AAAA-MM-JJ [Entrée = aucune, A = annuler] : 2026-11-30
Tâche ajoutée avec l'identifiant 1.

Votre choix : 3
Identifiant de la tâche terminée [A = annuler] : 1
La tâche #1 est maintenant terminée.

Votre choix : 2
----- Vos tâches -----
[x] #1 Rapport | priorité : Élevée | échéance : 2026-11-30

Votre choix : 6
Sauvegarde réussie : 1 tâches enregistrées.

Votre choix : 0
Au revoir ! Fermeture de TaskFlow.
```

## Sauvegarde et rechargement

- La sauvegarde se fait avec l'option **6**. Si l'écriture échoue (dossier protégé, fichier en lecture seule…), le programme affiche « Erreur : impossible d'écrire dans le fichier de données… » et jamais « Sauvegarde réussie ». Les tâches restent en mémoire et le menu reste utilisable.
- Au démarrage suivant, toutes les tâches sont relues : identifiants, titres, priorités, statuts et échéances (y compris les échéances absentes).
- Un fichier mal formé arrête le démarrage avec un message précis (par exemple « ligne 4 : priorité inconnue « URGENT » ») et le code de sortie 1, sans modifier le fichier.

## Format du fichier de données
- Emplacement par défaut : `data/taches.txt` (un autre chemin peut être passé en argument).
- Format : une tâche par ligne, `id;priorite;echeance;statut;titre`
- Priorités : BASSE, NORMALE, ELEVEE. Statuts : A_FAIRE, TERMINEE.
- L'échéance est vide quand la tâche n'en a pas. Le titre est en dernier, il peut donc contenir des `;`.
- Exemple : `2;BASSE;;A_FAIRE;Mettre à jour le guide utilisateur`
- La sauvegarde écrit d'abord dans un fichier temporaire, puis le renomme, pour ne pas perdre l'ancienne sauvegarde en cas d'échec.
## Export Excel

L'option **7. Exporter vers Excel** du menu enregistre la liste des tâches dans un classeur Excel (`.xlsx`), lisible dans Excel ou LibreOffice.

- **Nom du fichier** : TaskFlow le demande. En appuyant sur **Entrée**, le nom par défaut est `taches.xlsx`. Si l'extension `.xlsx` est oubliée, elle est ajoutée automatiquement (`rapport` → `rapport.xlsx`).
- **Emplacement** : le nom est relatif au **dossier depuis lequel TaskFlow est lancé** (par exemple la racine du projet). On peut aussi donner un chemin, comme `exports/rapport.xlsx` ou `C:\Rapports\taches.xlsx`.
- **Fichier existant** : il est remplacé.
- **Contenu** : une feuille « Tâches » avec une ligne d'en-tête en gras (Identifiant, Titre, Priorité, Échéance, Statut), puis une ligne par tâche. Une tâche sans échéance a une cellule Échéance vide. La priorité et le statut utilisent les mêmes libellés qu'à l'écran (« Élevée », « À faire »…).
## Résumé des tâches

L'option **8. Envoyer le résumé au service de rapports** affiche :

- le nombre de tâches **à faire** et **terminées** ;
- le nombre de tâches **en retard** (échéance passée et tâche non terminée) ;
- l'adresse du service de rapports (`rapports.url`, différente selon l'environnement) ;
- la clé d'accès **masquée** : les 4 premiers caractères suivis de `****` (la clé complète n'est jamais affichée ni écrite dans le journal).

L'envoi est **simulé** : aucun appel réseau n'est fait, TaskFlow indique seulement « Envoi simulé ».

## Limites et anomalies connues
Anomalies observées pendant les vérifications et non corrigées dans cette version (détails dans [docs/verification.md](docs/verification.md)) :

- **Tâche déjà terminée** : marquer une seconde fois la même tâche affiche encore « La tâche #1 est maintenant terminée. » au lieu de signaler qu'elle l'était déjà (aucune donnée n'est modifiée).
- **Titre vide** : le titre est refusé, mais seulement après la saisie de la priorité et de l'échéance.
- **Date impossible** (ex. `2026-02-30`) : elle est bien refusée, mais le message parle du format (« la date doit être au format AAAA-MM-JJ ») au lieu de dire que la date n'existe pas.
- **Sous-menu Échéance** : les choix 1 (définir) et 2 (modifier) font la même opération ; retirer l'échéance d'une tâche qui n'en a pas affiche quand même une confirmation ; le libellé « pour une nouvelle tâche » vise en fait une tâche existante sans échéance.

Limites :

- On ne peut ni supprimer une tâche ni modifier son titre (hors du périmètre demandé).
- Les tests automatiques se limitent au chargement du fichier (`test/taskflow/persistance/TestChargement.java`) ; les tests JUnit sont prévus pour la suite du cours.


## Version 1.1.0 (mini-projet 2)

Release : https://github.com/julespayetba6-rgb/TaskFlow/releases/tag/v1.1.0

### Prérequis et construction

- JDK 17 ou plus récent. **Maven n'a pas besoin d'être installé** : le Maven Wrapper le télécharge.
- Construire : `./mvnw clean package` (Windows : `mvnw.cmd clean package`)
- Lancer : `java -jar target/taskflow-1.1.0.jar` (ou le JAR téléchargé depuis la release : `java -jar taskflow-1.1.0.jar`)

### Emplacements

- Données : `data/taches.txt`, **relatif au dossier depuis lequel on lance** le programme (aussi avec le JAR). Format inchangé depuis la version 1.0.0 : un fichier créé par la 1.0.0 est rechargé sans perte.
- Journal : `logs/taskflow.log` (date, niveau, classe, message). Rien ne s'affiche dans la console.
- Export Excel : option **7**. Nom saisi par l'utilisateur (`.xlsx` ajouté si besoin), ou `taches.xlsx` par défaut, dans le dossier courant. Colonnes : Identifiant, Titre, Priorité, Échéance, Statut ; une tâche sans échéance a une cellule vide. Liste vide : le classeur ne contient que l'en-tête. Export impossible : message d'erreur clair, journalisé, sans annonce de succès.

### Limites connues (1.1.0)

- R3 (découper `gererEcheance`) n'a pas été réalisé.
- Les anomalies A1 à A4 du mini-projet 1 ne sont pas corrigées (voir `docs/verification.md`).
- 