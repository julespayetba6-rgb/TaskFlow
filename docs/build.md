
## Arbre des dépendances (./mvnw dependency:tree)

```
ca.inf1763.equipe16:taskflow:jar:1.1.0-SNAPSHOT
\- ch.qos.logback:logback-classic:jar:1.6.8:compile
   +- ch.qos.logback:logback-core:jar:1.6.8:compile
   \- org.slf4j:slf4j-api:jar:2.0.19:compile
```

### Lecture de l'arbre

- **Dépendances directes** (déclarées dans `pom.xml`) : `logback-classic`, `poi-ooxml`, `log4j-to-slf4j`.
- **Dépendances transitives** : toutes les autres lignes (indentées), arrivées automatiquement parce qu'une dépendance directe en a besoin.
- **Pourquoi `slf4j-api` apparaît sans être déclaré** : `logback-classic` en dépend. Maven l'ajoute tout seul, c'est une dépendance transitive.
- **`log4j-api`** arrive avec `poi-ooxml` : c'est l'API de journalisation utilisée par POI. Le pont `log4j-to-slf4j` redirige ses messages vers SLF4J, donc vers Logback.
- **Portée** : toutes sont en `compile`, donc nécessaires à l'exécution.
- **Effet sur le JAR livré** : le `maven-shade-plugin` copie toutes ces bibliothèques dans le JAR. C'est pour ça qu'il pèse plusieurs Mo (POI est la plus lourde), alors que notre code seul ne pèse que quelques Ko.

## Structure Maven et rôle du pom.xml

- `src/main/java` : le code ; `src/main/resources` : `logback.xml` ; `src/test/java` : `TestChargement`.
- `groupId` / `artifactId` / `version` : l'identité du projet (`ca.inf1763.equipe16:taskflow`).
- `maven.compiler.release` = 17 : la version de Java, la même que dans le README ; encodage UTF-8.
- `dependencies` : les bibliothèques, chacune avec une version fixée.
- `maven-compiler-plugin` 3.16.0 : compile le code (phase `compile`).
- `maven-shade-plugin` : à la phase `package`, produit un JAR exécutable (Main-Class `taskflow.Main`) qui contient toutes les dépendances.
- Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`) : télécharge la bonne version de Maven ; aucune installation de Maven n'est nécessaire.

Cycle de vie utilisé par `./mvnw clean package` : `clean` → `compile` → `test` → `package` (création du JAR, puis du JAR exécutable par shade).