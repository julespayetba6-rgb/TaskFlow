package taskflow.console;

import taskflow.modele.Priorite;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Lit et vérifie les saisies de l'utilisateur au clavier.
 * C'est le seul endroit de TaskFlow qui possède le Scanner.
 */
class LecteurSaisies {

    /**
     * Signal interne : l'utilisateur a choisi d'annuler la saisie.
     */
    static class AnnulationSaisie extends RuntimeException {
    }

    /** Saisie qui annule l'opération en cours (comparée sans tenir compte des majuscules). */
    static final String ANNULER = "A";

    private final Scanner scanner = new Scanner(System.in);

    /** Lit une ligne tapée par l'utilisateur. */
    String lireLigne() {
        return scanner.nextLine();
    }

    /**
     * Demande la priorité jusqu'à obtenir une réponse valide (Entrée = Normale).
     */
    Priorite lirePriorite() {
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
    LocalDate lireEcheance() {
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