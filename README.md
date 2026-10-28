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
*(à compléter au fil des récits)*

## Format du fichier de données
- Emplacement par défaut : `data/taches.txt` (un autre chemin peut être passé en argument).
- Format : une tâche par ligne, `id;priorite;echeance;statut;titre`
- Priorités : BASSE, NORMALE, ELEVEE. Statuts : A_FAIRE, TERMINEE.
- L'échéance est vide quand la tâche n'en a pas. Le titre est en dernier, il peut donc contenir des `;`.
- Exemple : `2;BASSE;;A_FAIRE;Mettre à jour le guide utilisateur`
- La sauvegarde écrit d'abord dans un fichier temporaire, puis le renomme, pour ne pas perdre l'ancienne sauvegarde en cas d'échec.

## Limites et anomalies connues
*(à compléter)*