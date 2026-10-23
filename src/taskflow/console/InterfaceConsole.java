package taskflow.console;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;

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

       /** US-04 : affiche toutes les tâches, une par ligne. */
    private void afficherTaches() {
        var taches = gestionnaire.getTaches();

        if (taches.isEmpty()) {
            System.out.println("Aucune tâche pour le moment.");
            return;
        }

        System.out.println();
        System.out.println("----- Vos tâches -----");
        for (var t : taches) {
            String statut = (t.getStatut() == Statut.TERMINEE) ? "[x]" : "[ ]";
            String echeance = t.getEcheance() != null ? t.getEcheance().toString() : "aucune";
            System.out.printf("%s #%d %s | priorité : %s | échéance : %s%n",
                    statut, t.getId(), t.getTitre(), t.getPriorite().getLibelle(), echeance);
        }
    }

    /** US-05 : marque une tâche comme terminée. */
    private void marquerTerminee() {
        int id = lireEntier("Identifiant de la tâche à terminer : ", "l'identifiant doit être un nombre entier.");
        if (id == -1) {
            return;
        }

        gestionnaire.marquerTerminee(id);
        System.out.println("Tâche #" + id + " marquée comme terminée.");
    }

    /** US-06 : modifie la priorité d'une tâche. */
    private void modifierPriorite() {
        int id = lireEntier("Identifiant de la tâche : ", "l'identifiant doit être un nombre entier.");
        if (id == -1) {
            return;
        }

        Priorite[] priorites = Priorite.values();
        System.out.println("Priorités disponibles :");
        for (int i = 0; i < priorites.length; i++) {
            System.out.println((i + 1) + ". " + priorites[i].getLibelle());
        }

        int choix = lireEntier("Votre choix : ", "la priorité doit être un numéro de la liste.");
        if (choix == -1) {
            return;
        }
        if (choix < 1 || choix > priorites.length) {
            System.out.println("Erreur : choisissez un numéro entre 1 et " + priorites.length + ".");
            return;
        }

        gestionnaire.changerPriorite(id, priorites[choix - 1]);
        System.out.println("Priorité de la tâche #" + id + " modifiée.");
    }

    private void gererEcheance() {
        // TODO US-07, US-08, US-09 : attribuer, modifier ou retirer l'échéance
        pasEncoreDisponible("US-07");
    }

    private void sauvegarder() {
        // TODO US-10, US-11 : appeler gestionnaire.sauvegarder() et gérer l'échec
        pasEncoreDisponible("US-10");
    }

    // ----- Méthodes utilitaires -----

    private int lireEntier(String question, String messageErreur) {
        System.out.print(question);
        String saisie = scanner.nextLine().trim();
        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : " + messageErreur);
            return -1;
        }
    }

    private void pasEncoreDisponible(String recit) {
        System.out.println("Cette fonctionnalité n'est pas encore disponible (" + recit + ").");
    }
}