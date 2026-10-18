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
*(à compléter par US-10)*

## Limites et anomalies connues
*(à compléter)*