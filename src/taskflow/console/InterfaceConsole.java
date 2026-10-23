package taskflow.console;

import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;
import java.time.LocalDate;
import java.time.LocalDate;
import java.util.Scanner;
import java.time.format.DateTimeParseException;

/**
 * La « salle » de TaskFlow : affiche le menu, lit les saisies
 * et transmet les demandes au GestionnaireTaches.
 * Seule cette classe utilise System.out et le clavier.
 */
public class InterfaceConsole {

    private final GestionnaireTaches gestionnaire;
    private final Scanner scanner = new Scanner(System.in);

    public InterfaceConsole(GestionnaireTaches gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    /** Boucle principale : affiche le menu jusqu'à ce que l'utilisateur quitte. */
    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> ajouterTache();
                    case "2" -> afficherTaches();
                    case "3" -> marquerTerminee();
                    case "4" -> modifierPriorite();
                    case "5" -> gererEcheance();
                    case "6" -> sauvegarder();
                    case "0" -> continuer = false;
                    default -> {
                        // TODO US-03 : afficher un message clair pour un choix invalide
                    }
                }
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                // Les « alarmes » du GestionnaireTaches arrivent ici
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        // TODO US-03 : afficher un message d'au revoir
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== TaskFlow =====");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer l'échéance d'une tâche");
        System.out.println("6. Sauvegarder");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    // ----- Une méthode par option du menu -----

    private void ajouterTache() {
        // TODO US-01, US-02 : lire le titre, la priorité et l'échéance,
    }

    private void afficherTaches() {
        // TODO US-04 : afficher gestionnaire.getTaches() de façon lisible

        pasEncoreDisponible("US-04");
    }

    private void marquerTerminee() {
        // TODO US-05 : lire l'identifiant, puis appeler gestionnaire.marquerTerminee(id)
        pasEncoreDisponible("US-05");
    }

    private void modifierPriorite() {
        // TODO US-06 : lire l'identifiant et la priorité, puis appeler gestionnaire.changerPriorite(...)
        pasEncoreDisponible("US-06");
    }

    private void gererEcheance() {
        // US-07 : attribuer une échéance à une tâche existante
        try {
            System.out.print("Identifiant de la tâche : ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Échéance (AAAA-MM-JJ) : ");
            LocalDate echeance = LocalDate.parse(scanner.nextLine().trim());
            gestionnaire.definirEcheance(id, echeance);
            System.out.println("Échéance enregistrée.");
        } catch (NumberFormatException e) {
            System.out.println("Erreur : l'identifiant doit être un nombre entier.");
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : la date doit être au format AAAA-MM-JJ.");
        }
        // TODO US-07, US-08, US-09 : attribuer, modifier ou retirer l'échéance
        // Attribuer une échéance à une tâche existante
    }

    private void sauvegarder() {
        // TODO US-10, US-11 : appeler gestionnaire.sauvegarder() et gérer l'échec
        pasEncoreDisponible("US-10");
    }

    private void pasEncoreDisponible(String recit) {
        System.out.println("Cette fonctionnalité n'est pas encore disponible (" + recit + ").");
    }
}
