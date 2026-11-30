package taskflow.console;

import taskflow.modele.Priorite;
import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;
import java.io.IOException;

import taskflow.modele.Statut;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * La « salle » de TaskFlow : affiche le menu, lit les saisies
 * et transmet les demandes au GestionnaireTaches.
 * Seule cette classe utilise System.out et le clavier.
 */
public class InterfaceConsole {

    // Sous-menu « Gérer l'échéance »
    private static final int ACTION_DEFINIR = 1;
    private static final int ACTION_MODIFIER = 2;
    private static final int ACTION_RETIRER = 3;
    // Saisie qui annule l'opération en cours
    private static final String ANNULER = "A";

    private final GestionnaireTaches gestionnaire;
    private final Scanner scanner = new Scanner(System.in);

    public InterfaceConsole(GestionnaireTaches gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    /**
     * Boucle principale : affiche le menu jusqu'à ce que l'utilisateur quitte.
     */
    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            String choix = scanner.nextLine().trim();
            try {
                OptionMenu option = OptionMenu.depuisCode(choix);
                if (option == null) {
                    System.out.println("Choix invalide : tapez un chiffre entre 0 et 6.");
                } else {
                    switch (option) {
                        case AJOUTER -> ajouterTache();
                        case AFFICHER -> afficherTaches();
                        case MARQUER_TERMINEE -> marquerTerminee();
                        case MODIFIER_PRIORITE -> modifierPriorite();
                        case GERER_ECHEANCE -> gererEcheance();
                        case SAUVEGARDER -> sauvegarder();
                        case QUITTER -> continuer = false;
                    }
                }
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                // Les « alarmes » du GestionnaireTaches arrivent ici
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Au revoir ! Fermeture de TaskFlow.");
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== TaskFlow =====");
        for (OptionMenu option : OptionMenu.values()) {
            System.out.println(option.getCode() + ". " + option.getLibelle());
        }
        System.out.print("Votre choix : ");
    }

    // ----- Une méthode par option du menu -----

    private void ajouterTache() {
        System.out.print("Titre de la tâche : ");
        String titre = scanner.nextLine();

        try {
            Priorite priorite = lirePriorite();
            LocalDate echeance = lireEcheance();

            Tache tache = gestionnaire.ajouterTache(titre, priorite, echeance);
            System.out.println("Tâche ajoutée avec l'identifiant " + tache.getId() + ".");
        } catch (AnnulationSaisie e) {
            System.out.println("Ajout annulé : aucune tâche n'a été créée.");
        }
    }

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

    private void marquerTerminee() {
    
        if (gestionnaire.getTaches().isEmpty()) {
            System.out.println("Aucune tâche à marquer comme terminée.");
            return;
        }
        System.out.print("Identifiant de la tâche terminée [A = annuler] : ");
        String saisie = scanner.nextLine().trim();

        if (saisie.equalsIgnoreCase(ANNULER)) {
            System.out.println("Opération annulée.");
            return;
        }
        try {
            int id = Integer.parseInt(saisie);
            gestionnaire.marquerTerminee(id);
            System.out.println("La tâche #" + id + " est maintenant terminée.");
        } catch (NumberFormatException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    
    }

    private void modifierPriorite() {
    if (gestionnaire.getTaches().isEmpty()) {
        System.out.println("Aucune tâche à modifier.");
        return;
    }

    System.out.print("Identifiant de la tâche [A = annuler] : ");
    String saisie = scanner.nextLine().trim();

        if (saisie.equalsIgnoreCase(ANNULER)) {
        System.out.println("Opération annulée.");
        return;
    }

    try {
        int id = Integer.parseInt(saisie);
        Priorite priorite = lirePriorite();

        gestionnaire.changerPriorite(id, priorite);
        System.out.println("La priorité de la tâche #" + id + " est maintenant : "
                + priorite.getLibelle() + ".");
    } catch (NumberFormatException e) {
        System.out.println("Erreur : l'identifiant doit être un nombre entier.");
    } catch (AnnulationSaisie e) {
        System.out.println("Opération annulée.");
    }
}

    private void gererEcheance() {
        System.out.println("----- Gestion des Échéances -----");
        System.out.println("Choisissez une action :");
        System.out.println(ACTION_DEFINIR + ". Définir une échéance pour une nouvelle tâche.");
        System.out.println(ACTION_MODIFIER + ". Modifier l'échéance d'une tâche existante.");
        System.out.println(ACTION_RETIRER + ". Retirer l'échéance d'une tâche existante.");

        try {
            System.out.print("Votre choix : ");
            int action = Integer.parseInt(scanner.nextLine().trim());

            // Vérification de l'action choisie
            if (action < ACTION_DEFINIR || action > ACTION_RETIRER) {
                System.out.println("Action invalide. Veuillez choisir entre "
                        + ACTION_DEFINIR + " et " + ACTION_RETIRER + ".");
                return;
            }

            System.out.print("Identifiant de la tâche : ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            if (action == ACTION_DEFINIR || action == ACTION_MODIFIER) {
                // Demande d'échéance uniquement pour définir ou modifier
                System.out.print("Échéance (AAAA-MM-JJ) : ");
                LocalDate echeance = LocalDate.parse(scanner.nextLine().trim());

                // Appel approprié dans le Gestionnaire
                if (action == ACTION_DEFINIR) {
                    gestionnaire.definirEcheance(id, echeance);
                    System.out.println("Échéance enregistrée.");
                } else if (action == ACTION_MODIFIER) {
                    gestionnaire.definirEcheance(id, echeance);  // Utilisation de la même méthode
                    System.out.println("Échéance modifiée."); // Message de confirmation
                }
            } else if (action == ACTION_RETIRER) {
                // Retirer l'échéance
                gestionnaire.retirerEcheance(id);
                System.out.println("L'échéance de la tâche avec l'identifiant " + id + " a été retirée. Échéance actuelle : aucune.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Erreur : l'identifiant et l'action doivent être des nombres entiers.");
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : la date doit être au format AAAA-MM-JJ.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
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
                case ANNULER -> throw new AnnulationSaisie();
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
            if (saisie.equalsIgnoreCase(ANNULER)) {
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
