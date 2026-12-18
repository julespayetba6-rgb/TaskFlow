# TaskFlow 1.2.0

Gestionnaire de tâches en Java, en ligne de commande. Projet d'équipe du cours INF1763 (équipe 16), construit au fil des mini-projets 1 à 3.

📘 **Documentation complète : [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx)**. Elle explique comment construire, tester, configurer, lancer avec Docker et installer une version publiée.

## Équipe 16

- Souleymane Ba
- Elhadj Mamadou Malick Barry
- Moussa Camara
- Astrid Ivan Kamto
- Alpha Ibrahima Sow

## Fonctionnalités

| Option | Fonctionnalité |
|---|---|
| 1 | Ajouter une tâche : titre obligatoire, priorité et échéance facultatives |
| 2 | Afficher les tâches (statut, priorité, échéance) |
| 3 | Marquer une tâche comme terminée |
| 4 | Modifier la priorité d'une tâche |
| 5 | Gérer l'échéance : attribuer, modifier ou retirer |
| 6 | Sauvegarder dans le fichier de données |
| 7 | Exporter la liste dans un classeur Excel (`.xlsx`) |
| 8 | Envoyer le résumé au service de rapports (envoi simulé, clé masquée) |
| 0 | Quitter |

Au démarrage, les tâches sont rechargées. Un fichier de données mal formé arrête le démarrage avec un message précis.

## Démarrage rapide (Git Bash)

Prérequis : JDK 17 ou plus récent, Git. Docker Desktop pour la partie conteneurs. Maven n'a pas besoin d'être installé : le Maven Wrapper (`./mvnw`) s'en charge.

```bash
git clone https://github.com/julespayetba6-rgb/TaskFlow.git
cd TaskFlow
cp .env.example .env        # puis écrire une clé de test après RAPPORTS_CLE=
./mvnw clean verify         # compile, lance les tests, produit le JAR et le rapport de couverture
set -a; source .env; set +a
java -jar target/taskflow-1.2.0.jar
```

Sans clé (`RAPPORTS_CLE`), TaskFlow refuse de démarrer avec un message qui nomme la variable à définir.

## Configuration

| Clé | Variable d'environnement | Rôle |
|---|---|---|
| `taskflow.donnees` | `TASKFLOW_DONNEES` | Fichier de données (défaut : `data/taches.txt`) |
| `taskflow.exports` | `TASKFLOW_EXPORTS` | Dossier des exports Excel (défaut : `exports`) |
| `rapports.url` | `RAPPORTS_URL` | Adresse du service de rapports, différente par environnement |
| `rapports.cle` | `RAPPORTS_CLE` | **Secret** : jamais dans le dépôt |

L'environnement est choisi par `APP_ENV` (`dev` par défaut, `test`, `prod`). Priorité : paramètre `-D` > variable d'environnement > `application-<env>.properties` > `application.properties`.

## Docker

```bash
export MSYS_NO_PATHCONV=1                 # Git Bash seulement
docker compose run --rm taskflow          # construit l'image et lance TaskFlow
docker compose down -v                    # ménage, volume des données compris
```

Image publiée : `ghcr.io/julespayetba6-rgb/taskflow:1.2.0` (voir la documentation pour l'installation et le retour arrière).

## Intégration et livraison continues

Le pipeline `.github/workflows/ci.yml` construit et teste chaque pull request et chaque fusion sur `main` (job `build`), puis publie l'image Docker sur ghcr.io après chaque fusion (job `publier`). La branche `main` est protégée : pull request et job `build` vert obligatoires.

## Historique

- **1.0.0** (mini-projet 1) : backlog, user stories, Git et GitHub.
- **1.1.0** (mini-projet 2) : refactoring, Maven, journalisation, export Excel.
- **1.2.0** (mini-projet 3) : tests JUnit et JaCoCo, configuration par environnement, Docker, CI/CD.

Les documents des mini-projets précédents restent dans `docs/` (`build.md`, `refactoring.md`, `verification.md`, `organisation.md`).
