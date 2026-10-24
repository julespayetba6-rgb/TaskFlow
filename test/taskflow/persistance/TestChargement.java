package taskflow.persistance;

import taskflow.modele.Tache;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tests de US-14, sans bibliothèque externe.
 * Exécution : java -cp out taskflow.persistance.TestChargement
 */
public class TestChargement {

    private static int echecs = 0;

    public static void main(String[] args) throws Exception {
        Path dossier = Files.createTempDirectory("taskflow-test");

        // US-14 : fichier absent -> liste vide, sans erreur
        List<Tache> vide = new FichierTaches(dossier.resolve("absent.txt")).charger();
        verifier("US-14 liste vide", vide.isEmpty());

        System.out.println(echecs == 0 ? "Tous les tests passent." : echecs + " test(s) en échec.");
        if (echecs > 0) {
            System.exit(1);
        }
    }

    private static void verifier(String nom, boolean condition) {
        if (!condition) {
            echecs++;
            System.out.println("ÉCHEC : " + nom);
        }
    }
}