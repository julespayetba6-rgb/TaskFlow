# Refactoring de TaskFlow (mini-projet 2, volet A)

## 1. Filet de sécurité

Avant toute modification, l'étiquette `v1.0.0` a été posée sur le commit remis au mini-projet 1 (`599baab`).

- `verification/scenarios/` : 9 fichiers de saisies (liste vide, ajout, priorité, échéance, statut, sauvegarde, rechargement, erreurs de saisie, fichier mal formé).
- `verification/donnees/` : `taches-v1.txt` (fichier sauvegardé par la version 1.0.0) et `taches-mal-forme.txt`.
- `verification/references/` : la sortie de chaque scénario, produite avec la version `v1.0.0`.
- `verification/rejouer.sh` : part d'un état de données connu, rejoue chaque scénario et compare sa sortie à la référence avec `diff`.

Utilisation (Git Bash, à la racine) : `bash verification/rejouer.sh` → doit afficher `9/9`.

Après chaque petit pas de refactoring, les 9 scénarios ont été rejoués : aucune ligne ne devait changer.

Limite constatée : aucun scénario ne tape de lettres comme identifiant aux options 3 et 4. Pour R2, ce cas a été vérifié à la main (voir plus bas).

Anomalie du filet corrigée : sous Java 17, les accents ne correspondaient pas aux références ([#56](https://github.com/julespayetba6-rgb/TaskFlow/issues/56)), corrigé dans [#57](https://github.com/julespayetba6-rgb/TaskFlow/pull/57) avec `-Dfile.encoding=UTF-8`.

## 2. Diagnostic des mauvaises odeurs

Emplacements au commit de l'étiquette `v1.0.0`. Chaque membre a confirmé ou commenté au moins une odeur dans l'Issue correspondante.

| Id | Odeur | Emplacement (v1.0.0) | Pourquoi c'est gênant | Refactoring prévu |
|---|---|---|---|---|
| R1 | Nom mystérieux | `InterfaceConsole.afficherTaches` l. 97-101, `GestionnaireTaches.trouverTache` l. 110-111, `FichierTaches.sauvegarder` l. 127-132 : variable `t` | Il faut relire tout le bloc pour comprendre ce que contient `t` | Rename `t` → `tache` |
| R2 | Code dupliqué | `InterfaceConsole.marquerTerminee` l. 107-124 et `modifierPriorite` l. 129-143 | Liste vide, question « Identifiant [A = annuler] », test du « A » et `parseInt` répétés : une correction doit être faite deux fois | Extract Method |
| R3 | Méthode trop longue | `InterfaceConsole.gererEcheance` l. 156-202 (47 lignes) | Affiche le sous-menu, lit le choix, l'identifiant, la date et choisit l'action | Extract Method |
| R4 | Nombres et chaînes magiques | `InterfaceConsole` : options `"1"`…`"6"`, `"0"` (l. 37-46, 59-67), actions `1`, `2`, `3` (l. 168-189), `"A"` (l. 114, 137, 251, 268) | Ajouter une option (Export) obligerait à modifier plusieurs endroits sans rien oublier | Enum `OptionMenu`, constantes |
| R5 | Valeur en dur | `Main.main` l. 15 : `Path.of("data", "taches.txt")` | L'emplacement du fichier est caché dans le code, alors qu'il compte pour le JAR | Constante `FICHIER_PAR_DEFAUT` |
| R6 | Code mort, commentaires parasites | `InterfaceConsole` : `pasEncoreDisponible` jamais appelée (l. 220-222), commentaires l. 160, 186-187, lignes vides l. 203-207 ; `GestionnaireTaches` : `if (tache == null)` impossible (l. 99-101, 121-123) | Du code inutile laisse croire qu'il sert à quelque chose | Supprimer le code mort |
| R7 | Classe trop chargée (faible cohésion) | `InterfaceConsole` (278 lignes) : menu **et** outils de saisie (`Scanner` l. 22, `AnnulationSaisie` l. 230-231, `lirePriorite` l. 236-255, `lireEcheance` l. 260-277) | Deux responsabilités dans une classe ; chaque nouvelle saisie l'alourdit | Extract Class `LecteurSaisies` |
| R8 | Méthode trop longue | `FichierTaches.lireLigne` l. 72-117 (46 lignes) | Cinq vérifications différentes dans une seule méthode | Extract Method (une méthode par champ) |

## 3. Refactorings réalisés

| Id | Issue | Pull request | Auteur |
|---|---|--|---|
| R1 | [#42](https://github.com/julespayetba6-rgb/TaskFlow/issues/42) | [#50](https://github.com/julespayetba6-rgb/TaskFlow/pull/50) | Elhadj Mamadou Malick Barry |
| R2 | [#43](https://github.com/julespayetba6-rgb/TaskFlow/issues/43) | [#59](https://github.com/julespayetba6-rgb/TaskFlow/pull/59) | Elhadj Mamadou Malick Barry |
| R4 | [#45](https://github.com/julespayetba6-rgb/TaskFlow/issues/45) | [#58](https://github.com/julespayetba6-rgb/TaskFlow/pull/58) | Astrid Ivan Kamto |
| R5 | [#46](https://github.com/julespayetba6-rgb/TaskFlow/issues/46) | [#51](https://github.com/julespayetba6-rgb/TaskFlow/pull/51) | Moussa Camara |
| R6 | [#47](https://github.com/julespayetba6-rgb/TaskFlow/issues/47) | [#55](https://github.com/julespayetba6-rgb/TaskFlow/pull/55) | Alpha Ibrahima Sow |
| R7 | [#48](https://github.com/julespayetba6-rgb/TaskFlow/issues/48) | [#65](https://github.com/julespayetba6-rgb/TaskFlow/pull/65) | Souleymane Ba |
| R8 | [#49](https://github.com/julespayetba6-rgb/TaskFlow/issues/49) | [#54](https://github.com/julespayetba6-rgb/TaskFlow/pull/54) | Souleymane Ba |

R3 n'a pas été réalisé faute de temps ; il reste au backlog.

## 4. Avant / après

### R8 — Extract Method : découper `FichierTaches.lireLigne` ([#54](https://github.com/julespayetba6-rgb/TaskFlow/pull/54))

Avant (46 lignes, extrait) :

```java
int id;
try {
    id = Integer.parseInt(champs[0].trim());
} catch (NumberFormatException e) {
    throw erreur(numero, "identifiant non numérique « " + champs[0] + " »");
}
if (id <= 0) { ... }
Priorite priorite;
try {
    priorite = Priorite.valueOf(champs[1].trim());
} catch (IllegalArgumentException e) { ... }
// … même chose pour l'échéance, le statut et le titre
```

Après :

```java
int id = lireIdentifiant(numero, champs);
Priorite priorite = lirePriorite(numero, champs);
LocalDate echeance = lireEcheance(numero, champs);
Statut statut = lireStatut(numero, champs);
String titre = lireTitre(numero, champs);
return new Tache(id, titre, priorite, echeance, statut);
```

Ce que ça facilite : `lireLigne` se lit comme une recette. Ajouter un champ ou modifier une vérification ne touche plus qu'une petite méthode. Un commit par méthode extraite, 9/9 après chacun.

### R1 — Rename : `t` → `tache` ([#50](https://github.com/julespayetba6-rgb/TaskFlow/pull/50))

Avant :

```java
for (Tache t : taches) {
    lignes.add(t.getId() + SEPARATEUR + t.getPriorite().name() + SEPARATEUR ...
```

Après :

```java
for (Tache tache : taches) {
    lignes.add(tache.getId() + SEPARATEUR + tache.getPriorite().name() + SEPARATEUR ...
```

Ce que ça facilite : le code se lit sans deviner ce que contient la variable, dans les trois classes concernées.

### R2 — Extract Method : lecture de l'identifiant ([#59](https://github.com/julespayetba6-rgb/TaskFlow/pull/59))

Avant (dans `marquerTerminee`, et presque pareil dans `modifierPriorite`) :

```java
System.out.print("Identifiant de la tâche terminée [A = annuler] : ");
String saisie = scanner.nextLine().trim();
if (saisie.equalsIgnoreCase("A")) { ... return; }
try {
    int id = Integer.parseInt(saisie);
    gestionnaire.marquerTerminee(id);
    System.out.println("La tâche #" + id + " est maintenant terminée.");
} catch (NumberFormatException e) { ... }
```

Après :

```java
Integer id = lireIdentifiantMarquerTerminee();
if (id == null) return;
gestionnaire.marquerTerminee(id);
System.out.println("La tâche #" + id + " est maintenant terminée.");
```

Point d'attention : en v1.0.0, une saisie non numérique affiche deux messages différents selon l'option (« For input string: "abc" » à l'option 3, « l'identifiant doit être un nombre entier » à l'option 4). Les unifier aurait été un changement de comportement : les deux messages ont été conservés et vérifiés à la main, puisque le filet ne couvre pas ce cas. La duplication est réduite mais pas supprimée (deux méthodes proches) : une méthode unique paramétrée est une amélioration possible.

### R4 — Enum et constantes : options du menu ([#58](https://github.com/julespayetba6-rgb/TaskFlow/pull/58))

Avant :

```java
switch (choix) {
    case "1" -> ajouterTache();
    case "2" -> afficherTaches();
    // …
    case "0" -> continuer = false;
}
// et ailleurs : System.out.println("1. Ajouter une tâche"); …
```

Après :

```java
enum OptionMenu {
    AJOUTER("1", "Ajouter une tâche"),
    // …
    QUITTER("0", "Quitter");
}

for (OptionMenu option : OptionMenu.values()) {
    System.out.println(option.getCode() + ". " + option.getLibelle());
}
```

Ce que ça facilite : le menu est défini à un seul endroit. Ajouter l'option « Exporter vers Excel » (volet C) revient à ajouter une ligne dans l'enum et un `case`.

### R7 — Extract Class : `LecteurSaisies`

Avant : `InterfaceConsole` (278 lignes) faisait deux métiers : le menu et les messages, mais aussi la lecture des saisies.

```java
public class InterfaceConsole {
    private final Scanner scanner = new Scanner(System.in);
    // … menu, messages …
    private static class AnnulationSaisie extends RuntimeException { }
    private Priorite lirePriorite() { … scanner.nextLine() … }
    private LocalDate lireEcheance() { … scanner.nextLine() … }
}
```

Après : une classe dédiée, seule propriétaire du `Scanner`.

```java
class LecteurSaisies {
    static class AnnulationSaisie extends RuntimeException { }
    private final Scanner scanner = new Scanner(System.in);
    String lireLigne() { … }
    Priorite lirePriorite() { … }
    LocalDate lireEcheance() { … }
}

public class InterfaceConsole {
    private final LecteurSaisies lecteur = new LecteurSaisies();
    // … menu et messages uniquement …
}
```

Réalisé à la main en 3 petits pas (créer la classe et y déplacer le `Scanner`, puis `AnnulationSaisie`, puis `lirePriorite` et `lireEcheance`), 9/9 après chacun.

Ce que ça facilite : une nouvelle saisie (par exemple le nom du fichier d'export du volet C) se range dans `LecteurSaisies`, sans alourdir le menu.