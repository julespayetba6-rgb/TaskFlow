package taskflow.persistance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import taskflow.console.InterfaceConsole;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestChargement {

    @TempDir
    Path dossier;

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void setUp() throws Exception {
        DepotTaches depotFake = new DepotTaches() {
            @Override
            public List<Tache> charger() throws FichierCorrompuException {
                return List.of();
            }

            @Override
            public void sauvegarder(List<Tache> taches) throws IOException {
                // no-op
            }
        };

        gestionnaire = new GestionnaireTaches(depotFake);
        gestionnaire.charger();
    }

    // =========================
    // US-13 / US-14 / US-15
    // =========================

    @Test
    void US13_chargement_valide_inclutEcheanceEtTitreAvecPointVirgule() throws Exception {
        Path valide = ecrire(dossier, "valide.txt",
                "1;ELEVEE;2026-11-15;A_FAIRE;Remettre le rapport\n"
                        + "2;BASSE;;TERMINEE;Acheter du café; du lait\n");

        List<Tache> taches = new FichierTaches(valide).charger();
        assertEquals(2, taches.size());

        Tache t1 = taches.get(0);
        assertEquals(1, t1.getId());
        assertEquals("Remettre le rapport", t1.getTitre());
        assertEquals(Priorite.ELEVEE, t1.getPriorite());
        assertEquals(Statut.A_FAIRE, t1.getStatut());
        assertEquals(LocalDate.of(2026, 11, 15), t1.getEcheance());

        Tache t2 = taches.get(1);
        assertFalse(t2.aUneEcheance());
        assertEquals("Acheter du café; du lait", t2.getTitre());
        assertEquals(Statut.TERMINEE, t2.getStatut());
    }

    @Test
    void US14_fichier_absent_retourne_liste_vide() {
        assertDoesNotThrow(() -> {
            List<Tache> vide = new FichierTaches(dossier.resolve("absent.txt")).charger();
            assertTrue(vide.isEmpty());
        });
    }

    @Test
    void US15_fichier_mal_forme_declenche_FichierCorrompuException_et_ne_modifie_pas() throws Exception {
        verifierCorrompu("ligne incomplète", "1;ELEVEE;;A_FAIRE\n");
        verifierCorrompu("priorité inconnue", "1;URGENTE;;A_FAIRE;Titre\n");
        verifierCorrompu("statut inconnu", "1;BASSE;;EN_COURS;Titre\n");
        verifierCorrompu("date invalide", "1;BASSE;2026-13-45;A_FAIRE;Titre\n");
        verifierCorrompu("id non numérique", "abc;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu("id négatif", "-1;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu("id égal à 0", "0;BASSE;;A_FAIRE;Titre\n");
        verifierCorrompu("id en double", "1;BASSE;;A_FAIRE;A\n1;BASSE;;A_FAIRE;B\n");
        verifierCorrompu("titre vide", "1;BASSE;;A_FAIRE;\n");
    }

    // =========================
    // Tests GestionnaireTaches
    // =========================

    @Test
    void US01_ajouterTache_valide_creeTache() {
        Tache t = gestionnaire.ajouterTache("Titre", Priorite.ELEVEE, LocalDate.of(2026, 11, 30));
        assertNotNull(t);
        assertEquals("Titre", t.getTitre());
        assertEquals(Priorite.ELEVEE, t.getPriorite());
        assertEquals(Statut.A_FAIRE, t.getStatut());
        assertEquals(LocalDate.of(2026, 11, 30), t.getEcheance());
    }

    @Test
    void US01_ajouterTache_titreVide_exception() {
        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache("   ", Priorite.NORMALE, null));
    }

    @Test
    void US05_marquerTerminee_changeStatut() {
        Tache t = gestionnaire.ajouterTache("T1", Priorite.NORMALE, null);
        assertEquals(Statut.A_FAIRE, t.getStatut());

        gestionnaire.marquerTerminee(t.getId());
        assertEquals(Statut.TERMINEE, t.getStatut());
    }

    // =========================
    // Tests InterfaceConsole
    // =========================

    @Test
    void InterfaceConsole_megasession_ajouter_afficher_marquer_modifier_echeance_sauvegarder_quitter() {
        String entree = ""
                + "1\n"
                + "Tâche 1\n"
                + "E\n"
                + "2026-11-30\n"
                + "2\n"
                + "3\n"
                + "1\n"
                + "4\n"
                + "1\n"
                + "B\n"
                + "5\n"
                + "1\n"
                + "1\n"
                + "2026-12-01\n"
                + "6\n"
                + "0\n";

        InputStream sysInOrig = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)));

            InterfaceConsole console = new InterfaceConsole(gestionnaire, taskflow.config.Configuration.charger(java.util.Map.of("RAPPORTS_CLE", "cle-factice-pour-tests"), new java.util.Properties()));
            console.demarrer();
        } finally {
            System.setIn(sysInOrig);
        }

        assertFalse(gestionnaire.getTaches().isEmpty());
        assertEquals(Statut.TERMINEE, gestionnaire.getTaches().get(0).getStatut());
        assertEquals(Priorite.BASSE, gestionnaire.getTaches().get(0).getPriorite());
        assertEquals(LocalDate.of(2026, 12, 1), gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    void InterfaceConsole_erreurs_parse_et_annulation() {
        String entree = ""
                + "1\n"
                + "TitreX\n"
                + "A\n"
                + "3\n"
                + "abc\n"
                + "5\n"
                + "xyz\n"
                + "999\n"
                + "0\n";

        InputStream sysInOrig = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)));

            InterfaceConsole console = new InterfaceConsole(gestionnaire, taskflow.config.Configuration.charger(java.util.Map.of("RAPPORTS_CLE", "cle-factice-pour-tests"), new java.util.Properties()));
            console.demarrer();
        } finally {
            System.setIn(sysInOrig);
        }

        assertTrue(gestionnaire.getTaches().isEmpty(), "Ajout annulé => aucune tâche ajoutée.");
    }

    @Test
    void InterfaceConsole_gereEcheance_date_invalide() {
        String entree = ""
                + "1\n"
                + "T1\n"
                + "N\n"
                + "2026-11-10\n"
                + "5\n"
                + "1\n"
                + "1\n"
                + "2026-99-99\n"
                + "0\n";

        InputStream sysInOrig = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)));

            InterfaceConsole console = new InterfaceConsole(gestionnaire, taskflow.config.Configuration.charger(java.util.Map.of("RAPPORTS_CLE", "cle-factice-pour-tests"), new java.util.Properties()));
            console.demarrer();
        } finally {
            System.setIn(sysInOrig);
        }

        assertEquals(LocalDate.of(2026, 11, 10), gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    void InterfaceConsole_gererEcheance_modifierPuisRetirer() {
        // 1) AJOUTER une tâche avec échéance
        // 2) GERER_ECHEANCE action=2 (modifier)
        // 3) GERER_ECHEANCE action=3 (retirer)
        String entree = ""
                + "1\n"
                + "T1\n"
                + "N\n"
                + "2026-10-10\n"
                + "5\n"
                + "2\n"
                + "1\n"
                + "2026-10-20\n"
                + "5\n"
                + "3\n"
                + "1\n"
                + "0\n";

        InputStream sysInOrig = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)));

            InterfaceConsole console = new InterfaceConsole(gestionnaire, taskflow.config.Configuration.charger(java.util.Map.of("RAPPORTS_CLE", "cle-factice-pour-tests"), new java.util.Properties()));
            console.demarrer();
        } finally {
            System.setIn(sysInOrig);
        }

        assertFalse(gestionnaire.getTaches().isEmpty());
        assertFalse(gestionnaire.getTaches().get(0).aUneEcheance());
    }

    @Test
    void InterfaceConsole_annulerMarquerEtAnnulerModifierPriorite() {
        // 1) AJOUTER pour que les opérations ne quittent pas sur "liste vide"
        // 2) MARQUER_TERMINEE puis annulation via 'A'
        // 3) MODIFIER_PRIORITE puis annulation via 'A'
        String entree = ""
                + "1\n"
                + "T1\n"
                + "N\n"
                + "2026-10-10\n"
                + "3\n"
                + "A\n"
                + "4\n"
                + "A\n"
                + "0\n";

        InputStream sysInOrig = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entree.getBytes(StandardCharsets.UTF_8)));

            InterfaceConsole console = new InterfaceConsole(gestionnaire, taskflow.config.Configuration.charger(java.util.Map.of("RAPPORTS_CLE", "cle-factice-pour-tests"), new java.util.Properties()));
            console.demarrer();
        } finally {
            System.setIn(sysInOrig);
        }

        assertFalse(gestionnaire.getTaches().isEmpty());
        assertEquals(Statut.A_FAIRE, gestionnaire.getTaches().get(0).getStatut());
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    // =========================
    // Helpers
    // =========================

    private void verifierCorrompu(String cas, String contenu) throws Exception {
        Path fichier = ecrire(dossier,
                "corrompu_" + cas.replaceAll("\\s+", "_") + ".txt",
                contenu);

        Exception ex = assertThrows(FichierCorrompuException.class,
                () -> new FichierTaches(fichier).charger(),
                "US-15 " + cas + " : exception attendue");

        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("mal formé (ligne "),
                "US-15 " + cas + " : message clair");

        String apres = Files.readString(fichier, StandardCharsets.UTF_8);
        assertEquals(contenu, apres, "US-15 " + cas + " : fichier non modifié");
    }

    private static Path ecrire(Path dossier, String nom, String contenu) throws Exception {
        Path fichier = dossier.resolve(nom);
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);
        return fichier;
    }
}