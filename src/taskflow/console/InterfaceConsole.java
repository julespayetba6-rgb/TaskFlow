package taskflow.console;

import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;
import java.io.IOException;

import java.util.Scanner;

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
        System.out.print("Titre de la tâche : ");
        String titre = scanner.nextLine();

        // TODO US-02 : demander aussi la priorité et l'échéance (facultatives)
        Tache tache = gestionnaire.ajouterTache(titre, null, null);

        System.out.println("Tâche ajoutée avec l'identifiant " + tache.getId() + ".");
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
        // TODO US-07, US-08, US-09 : attribuer, modifier ou retirer l'échéance
        pasEncoreDisponible("US-07");
    }

    private void sauvegarder() {
        try {
            gestionnaire.sauvegarder();
            // Affiché seulement si la sauvegarde n'a pas échoué.
            int nombre = gestionnaire.getTaches().size();
            System.out.println("Sauvegarde réussie : " + nombre
                    + (nombre > 1 ? " tâches enregistrées." : " tâche enregistrée."));
        } catch (IOException e) {
            System.out.println("Erreur : impossible d'écrire dans le fichier de données.");
            System.out.println("Les modifications n'ont pas été sauvegardées.");
        }
    }


    private void pasEncoreDisponible(String recit) {
        System.out.println("Cette fonctionnalité n'est pas encore disponible (" + recit + ").");
    }
}