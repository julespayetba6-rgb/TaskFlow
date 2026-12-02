package taskflow.console;

import java.util.Scanner;

/**
 * Lit les saisies de l'utilisateur au clavier.
 * C'est le seul endroit de TaskFlow qui possède le Scanner.
 */
class LecteurSaisies {

    /**
     * Signal interne : l'utilisateur a choisi d'annuler la saisie.
     */
    static class AnnulationSaisie extends RuntimeException {
    }

    private final Scanner scanner = new Scanner(System.in);

    /** Lit une ligne tapée par l'utilisateur. */
    String lireLigne() {
        return scanner.nextLine();
    }
}