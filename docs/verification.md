# Vérification manuelle de TaskFlow

Ce document présente les scénarios réellement exécutés. Données fictives uniquement.
Environnement : JDK 17, Windows, exécution depuis IntelliJ.

## Scénario 12 : échec d'écriture (US-11)

| # | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 12-A | 1 tâche ajoutée ; `data/taches.txt` mis en lecture seule (`attrib +R`) ; option 6 | Message « Erreur : impossible d'écrire dans le fichier de données. Les modifications n'ont pas été sauvegardées. » ; jamais « Sauvegarde réussie » | Message d'erreur affiché, pas de message de réussite | Conforme |
| 12-A (suite) | Aucun fichier `.tmp` après l'échec (`dir data`) | `data/` ne contient que `taches.txt` | Seul `taches.txt` est présent | Conforme |
| 12-A (reprise) | Lecture seule retirée (`attrib -R`) ; option 6 | « Sauvegarde réussie » avec le même nombre de tâches (rien perdu en mémoire) | Sauvegarde réussie, l'application a continué à fonctionner | Conforme |
| 12-B | Un fichier nommé `data` à la place du dossier ; 1 tâche ajoutée ; option 6 | Même message d'échec ; le menu reste utilisable | Message d'erreur affiché, menu utilisable | Conforme |

Anomalies connues : aucune pour ce scénario.