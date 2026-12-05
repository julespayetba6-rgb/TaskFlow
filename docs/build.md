# Construction et dépendances de TaskFlow

## Export Excel : Apache POI et pont Log4j (#62)

### Dépendances ajoutées

| Dépendance | Version | Rôle |
|---|---|---|
| `org.apache.poi:poi-ooxml` | 6.0.0 | Écrire le classeur `.xlsx` de l'option 7 (classe `ExportExcel`) |
| `org.apache.logging.log4j:log4j-to-slf4j` | 2.26.1 | Rediriger les journaux de POI vers SLF4J (voir plus bas) |

### Choix des versions (gestion sémantique de version)

Une version s'écrit `MAJEURE.MINEURE.CORRECTIF` : la majeure change quand la compatibilité est rompue, la mineure pour des ajouts compatibles, le correctif pour des corrections.

- **POI 6.0.0** : dernière version stable sur Maven Central au début du mini-projet. Le passage de 5.x à 6.0.0 est une version **majeure** : POI 6 exige maintenant **Java 17 au minimum** (Java 8 pour POI 5). Notre `pom.xml` compile en Java 17 (`maven.compiler.release`), donc nous pouvons l'utiliser.
- **log4j-to-slf4j 2.26.1** : Maven Central annonce une version plus récente, `3.0.0-beta2`, mais c'est une **préversion** (comme `3.0.0-alpha1` et `3.0.0-beta1`). Les préversions sont refusées par l'énoncé ; la dernière version **stable** est 2.26.1.

### Le problème des journaux de POI et sa solution

POI écrit ses propres messages de journal avec l'API **Log4j** (`log4j-api`, qui arrive dans le projet comme dépendance **transitive** de POI, sans que nous l'ayons déclarée). Notre application, elle, utilise l'API **SLF4J** avec **Logback** comme implémentation (#61). Sans précaution, l'application aurait donc deux systèmes de journalisation, et POI afficherait un message de Log4j dans la console lors d'un export, faute d'implémentation Log4j.

**Solution utilisée en entreprise : un seul système de journal.** On ajoute le **pont** `log4j-to-slf4j`. Il implémente l'API Log4j en transmettant chaque message à SLF4J. Le chemin devient :

    POI → API Log4j → pont log4j-to-slf4j → SLF4J → Logback → logs/taskflow.log

Ainsi, tous les journaux (ceux de TaskFlow et ceux de POI) passent par une seule implémentation, Logback, et sont configurés au même endroit (`logback.xml`).

**Observation pendant le développement** : avant l'intégration de Logback (#61), le pont transmettait bien les messages à SLF4J, mais SLF4J ne trouvait encore aucune implémentation et affichait à chaque export :

    SLF4J(W): No SLF4J providers were found.
    SLF4J(W): Defaulting to no-operation (NOP) logger implementation

Une fois Logback présent, ce message disparaît : plus aucun message de journal ne s'affiche dans la console pendant un export (scénario 9 de la vérification).