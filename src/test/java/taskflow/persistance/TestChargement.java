package taskflow.persistance;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Tests de US-13, US-14 et US-15, sans bibliothèque externe.
 * Exécution : java -cp out taskflow.persistance.TestChargement
 */
public class TestChargement {

    private static int echecs = 0;

    public static void main(String[] args) throws Exception {
        Path dossier = Files.createTempDirectory("taskflow-test");

        // US-13 : toutes les informations sont retrouvées, y compris l'absence d'échéance
        Path valide = ecrire(dossier, "valide.txt",
                "1;ELEVEE;2026-11-15;A_FAIRE;Remettre le rapport\n"
                        + "2;BASSE;;TERMINEE;Acheter du café; du lait\n");
        List<Tache> taches = new FichierTaches(valide).charger();
        verifier("US-13 nombre de tâches", taches.size() == 2);
        Tache t1 = taches.get(0);
        verifier("US-13 id", t1.getId() == 1);
        verifier("US-13 titre", t1.getTitre().equals("Remettre le rapport"));
        verifier("US-13 priorité", t1.getPriorite() == Priorite.ELEVEE);
        verifier("US-13 statut", t1.getStatut() == Statut.A_FAIRE);
        verifier("US-13 échéance", LocalDate.of(2026, 11, 15).equals(t1.getEcheance()));
        Tache t2 = taches.get(1);
        verifier("US-13 absence d'échéance", !t2.aUneEcheance());
        verifier("US-13 titre avec ;", t2.getTitre().equals("Acheter du café; du lait"));
        verifier("US-13 statut terminé", t2.getStatut() == Statut.TERMINEE);

        // US-14 : fichier absent -> liste vide, sans erreur
        List<Tache> vide = new FichierTaches(dossier.resolve("absent.txt")).charger();
        verifier("US-14 liste vide", vide.isEmpty());

        // US-15 : chaque cas de fichier mal formé déclenche l'alarme et ne modifie pas le fichier
        verifierCorrompu(dossier, "ligne incomplète", "1;ELEVEE;;A_FAIRE\n");
        verifierCorrompu(dossier, "priorité inconnue", "1;URGENTE;;A_FAIRE;Titre\n");
        verifierCorrompu(dossier, "statut inconnu", "1;BASSE;;EN_COURS;Titre\n");
        verifierCorrompu(dossier, "date invalide", "1;BASSE;2026-13-45;A_FAIRE;Titre\n");
        verifierCorrompu(dossier, "id non numérique", "abc;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu(dossier, "id négatif", "-1;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu(dossier, "id égal à 0", "0;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu(dossier, "id en double", "1;BASSE;;A_FAIRE;A\n1;BASSE;;A_FAIRE;B\n");
        verifierCorrompu(dossier, "titre vide", "1;BASSE;;A_FAIRE;\n");

        System.out.println(echecs == 0 ? "Tous les tests passent." : echecs + " test(s) en échec.");
        if (echecs > 0) {
            System.exit(1);
        }
    }

    private static void verifierCorrompu(Path dossier, String cas, String contenu) throws Exception {
        Path fichier = ecrire(dossier, "corrompu.txt", contenu);
        try {
            new FichierTaches(fichier).charger();
            verifier("US-15 " + cas + " : exception attendue", false);
        } catch (FichierCorrompuException e) {
            verifier("US-15 " + cas + " : message clair", e.getMessage().contains("mal formé (ligne "));
        }
        String apres = Files.readString(fichier, StandardCharsets.UTF_8);
        verifier("US-15 " + cas + " : fichier non modifié", apres.equals(contenu));
    }

    private static Path ecrire(Path dossier, String nom, String contenu) throws Exception {
        Path fichier = dossier.resolve(nom);
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);
        return fichier;
    }

    private static void verifier(String nom, boolean condition) {
        if (!condition) {
            echecs++;
            System.out.println("ÉCHEC : " + nom);
        }
    }
}