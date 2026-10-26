package taskflow.console;

import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;
import taskflow.modele.Tache;
import taskflow.modele.Priorite;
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
                        // US-03 : afficher un message clair pour un choix invalide
                        System.out.println("Choix invalide : tapez un chiffre entre 0 et 6.");
                    }
                }
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                // Les « alarmes » du GestionnaireTaches arrivent ici
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        // US-03 : afficher un message d'au revoir
        System.out.println("Au revoir ! Fermeture de TaskFlow.");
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

    /**
     * US-02 : ajouter une tâche avec titre, priorité et échéance (facultatives).
     */
    private void ajouterTache() {
        try {
            System.out.print("Titre de la tâche : ");
            String titre = scanner.nextLine().trim();

            Priorite priorite = lirePriorite();
            LocalDate echeance = lireEcheance();

            Tache tache = gestionnaire.ajouterTache(titre, priorite, echeance);
            System.out.println("Tâche ajoutée avec l'identifiant " + tache.getId() + ".");
        } catch (AnnulationSaisie e) {
            System.out.println("Ajout annulé : aucune tâche n'a été créée.");
        }
    }

    /**
     * US-04 : afficher la liste des tâches de façon lisible.
     */
    private void afficherTaches() {
        // TODO US-04 : afficher gestionnaire.getTaches() de façon lisible
        pasEncoreDisponible("US-04");
        var taches = gestionnaire.getTaches();

        if (taches.isEmpty()) {
            System.out.println("Aucune tâche pour le moment.");
            return;
        }


        }
    /**
     * US-05 : marquer une tâche comme terminée.
     */
    private void marquerTerminee() {
        // TODO US-05 : lire l'identifiant, puis appeler gestionnaire.marquerTerminee(id)
        pasEncoreDisponible("US-05");
    }

    /**
     * US-06 : modifier la priorité d'une tâche existante.
     */
    private void modifierPriorite() {
        // TODO US-06 : lire l'identifiant et la priorité, puis appeler gestionnaire.changerPriorite(...)
        pasEncoreDisponible("US-06");
    }

    /**
     * US-07 : attribuer une échéance à une tâche existante.
     */
    private void gererEcheance() {
        try {
            System.out.print("Identifiant de la tâche : ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("1. Attribuer une échéance");
            System.out.println("2. Modifier l'échéance");
            System.out.println("3. Retirer l'échéance");
            System.out.print("Votre choix : ");
            String choix = scanner.nextLine().trim();

            if (!choix.equals("1") && !choix.equals("2") && !choix.equals("3")) {
                System.out.println("Erreur : choix invalide.");
                return;
            }

            // US-09 : retirer l'échéance d'une tâche existante
            if (choix.equals("3")) {
                gestionnaire.retirerEcheance(id);
                System.out.println("Échéance retirée.");
                return;
            }
            System.out.print("Échéance (AAAA-MM-JJ) : ");
            String echeanceStr = scanner.nextLine().trim();
            LocalDate echeance = LocalDate.parse(echeanceStr);

            if (choix.equals("1")) {
                gestionnaire.definirEcheance(id, echeance);
                System.out.println("Échéance enregistrée.");
            } else {
                gestionnaire.modifierEcheance(id, echeance);
                System.out.println("Échéance modifiée.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Erreur : l'identifiant doit être un nombre entier.");
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : la date doit être au format AAAA-MM-JJ.");
        } catch (IllegalArgumentException e) {
            // ID inexistant, ou modification (US-08) d'une tâche sans échéance préalable
            System.out.println("Erreur : " + e.getMessage());
        }
        // TODO US-09 : retirer l'échéance integre le alors

}


    /**
     * US-10 : sauvegarder les données.
     */
    private void sauvegarder() {
        // TODO US-10, US-11 : appeler gestionnaire.sauvegarder() et gérer l'échec
        pasEncoreDisponible("US-10");
    }

    private void pasEncoreDisponible(String recit) {
        System.out.println("Cette fonctionnalité n'est pas encore disponible (" + recit + ").");
    }

    // ----- Outils de saisie (US-02) -----

    /**
     * Signal interne : l'utilisateur a choisi d'annuler la saisie.
     */
    private static class AnnulationSaisie extends RuntimeException {
    }

    /**
     * Demande la priorité jusqu'à obtenir une réponse valide (Entrée = Normale).
     */
    private Priorite lirePriorite() {
        while (true) {
            System.out.print("Priorité (B = Basse, N = Normale, E = Élevée) [Entrée = Normale, A = annuler] : ");
            String saisie = scanner.nextLine().trim().toUpperCase();

            switch (saisie) {
                case "", "N" -> {
                    return Priorite.NORMALE;
                }
                case "B" -> {
                    return Priorite.BASSE;
                }
                case "E" -> {
                    return Priorite.ELEVEE;
                }
                case "A" -> throw new AnnulationSaisie();
                default -> System.out.println("Priorité inconnue : tapez B, N, E ou A.");
            }
        }
    }

    /**
     * Demande l'échéance jusqu'à obtenir une date valide (Entrée = aucune échéance).
     */
    private LocalDate lireEcheance() {
        while (true) {
            System.out.print("Échéance AAAA-MM-JJ [Entrée = aucune, A = annuler] : ");
            String saisie = scanner.nextLine().trim();

            if (saisie.isEmpty()) {
                return null;
            }
            if (saisie.equalsIgnoreCase("A")) {
                throw new AnnulationSaisie();
            }
            try {
                return LocalDate.parse(saisie);
            } catch (DateTimeParseException e) {
                System.out.println("Date invalide : utilisez le format AAAA-MM-JJ avec une date qui existe (ex. 2026-11-30).");
            }
        }
    }
}
