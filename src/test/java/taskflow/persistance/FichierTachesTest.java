package taskflow.persistance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FichierTaches : sauvegarde et rechargement du fichier de données")
class FichierTachesTest {

    /** Dossier temporaire créé par JUnit avant chaque test et supprimé après. */
    @TempDir
    Path dossier;

    private Path fichier;
    private FichierTaches depot;

    @BeforeEach
    void preparer() {
        fichier = dossier.resolve("taches.txt");
        depot = new FichierTaches(fichier);
    }

    // ----- Sauvegarde puis rechargement -----

    @Test
    @DisplayName("Des tâches sauvegardées puis rechargées sont identiques aux originales")
    void sauvegarderPuisChargerRendLesMemesTaches() throws Exception {
        // Arrange
        Tache avecEcheance = new Tache(1, "Préparer le rapport", Priorite.ELEVEE,
                LocalDate.of(2026, 12, 15), Statut.A_FAIRE);
        Tache sansEcheance = new Tache(2, "Appeler le client", Priorite.BASSE,
                null, Statut.TERMINEE);

        // Act
        depot.sauvegarder(List.of(avecEcheance, sansEcheance));
        List<Tache> rechargees = depot.charger();

        // Assert
        assertEquals(2, rechargees.size());
        verifierMemeTache(avecEcheance, rechargees.get(0));
        verifierMemeTache(sansEcheance, rechargees.get(1));
    }

    @Test
    @DisplayName("Un titre contenant un point-virgule est conservé après rechargement")
    void titreAvecPointVirguleConserve() throws Exception {
        // Arrange
        Tache tache = new Tache(1, "Acheter : stylos; papier; agrafes", Priorite.NORMALE,
                null, Statut.A_FAIRE);

        // Act
        depot.sauvegarder(List.of(tache));
        List<Tache> rechargees = depot.charger();

        // Assert
        assertEquals("Acheter : stylos; papier; agrafes", rechargees.get(0).getTitre());
    }

    @Test
    @DisplayName("La sauvegarde crée le dossier du fichier s'il n'existe pas")
    void sauvegardeCreeLeDossier() throws Exception {
        // Arrange
        Path fichierDansSousDossier = dossier.resolve("data").resolve("taches.txt");
        FichierTaches depotSousDossier = new FichierTaches(fichierDansSousDossier);

        // Act
        depotSousDossier.sauvegarder(List.of(
                new Tache(1, "Tâche", Priorite.NORMALE, null, Statut.A_FAIRE)));

        // Assert
        assertTrue(Files.exists(fichierDansSousDossier));
    }

    @Test
    @DisplayName("Une nouvelle sauvegarde remplace l'ancienne sans laisser de fichier temporaire")
    void sauvegardeRemplaceLAncienContenu() throws Exception {
        // Arrange
        depot.sauvegarder(List.of(
                new Tache(1, "Ancienne", Priorite.NORMALE, null, Statut.A_FAIRE),
                new Tache(2, "Ancienne aussi", Priorite.NORMALE, null, Statut.A_FAIRE)));

        // Act
        depot.sauvegarder(List.of(
                new Tache(5, "Nouvelle", Priorite.BASSE, null, Statut.A_FAIRE)));
        List<Tache> rechargees = depot.charger();

        // Assert
        assertAll(
                () -> assertEquals(1, rechargees.size()),
                () -> assertEquals("Nouvelle", rechargees.get(0).getTitre()),
                () -> assertFalse(Files.exists(dossier.resolve("taches.txt.tmp")))
        );
    }

    // ----- Chargement de fichiers particuliers -----

    @Test
    @DisplayName("Un fichier absent donne une liste vide sans créer le fichier")
    void fichierAbsentDonneListeVide() throws Exception {
        // Arrange : aucun fichier n'est écrit

        // Act
        List<Tache> taches = depot.charger();

        // Assert
        assertAll(
                () -> assertTrue(taches.isEmpty()),
                () -> assertFalse(Files.exists(fichier))
        );
    }

    @Test
    @DisplayName("Les lignes vides du fichier sont ignorées")
    void lignesVidesIgnorees() throws Exception {
        // Arrange
        ecrire("1;NORMALE;;A_FAIRE;Première", "", "   ", "2;BASSE;;TERMINEE;Deuxième");

        // Act
        List<Tache> taches = depot.charger();

        // Assert
        assertEquals(2, taches.size());
    }

    // ----- Fichiers mal formés -----

    @Test
    @DisplayName("Une priorité inconnue déclenche une erreur qui indique le numéro de la ligne")
    void prioriteInconnueIndiqueLaLigne() throws Exception {
        // Arrange
        ecrire("1;NORMALE;;A_FAIRE;Correcte", "2;URGENT;;A_FAIRE;Mal formée");

        // Act
        FichierCorrompuException e = assertThrows(FichierCorrompuException.class,
                () -> depot.charger());

        // Assert
        assertTrue(e.getMessage().contains("ligne 2"), e.getMessage());
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource({
            "'1;NORMALE;;A_FAIRE',                     ligne incomplète",
            "'abc;NORMALE;;A_FAIRE;Titre',             identifiant non numérique",
            "'1;URGENTE;;A_FAIRE;Titre',               priorité inconnue",
            "'1;NORMALE;2026-13-45;A_FAIRE;Titre',     date invalide",
            "'1;NORMALE;;EN_PAUSE;Titre',              statut inconnu",
            "'1;NORMALE;;A_FAIRE;   ',                 titre vide"
    })
    @DisplayName("Une ligne mal formée est refusée avec un message qui nomme le problème")
    void ligneMalFormeeRefusee(String ligne, String problemeAttendu) throws Exception {
        // Arrange
        ecrire(ligne);

        // Act
        FichierCorrompuException e = assertThrows(FichierCorrompuException.class,
                () -> depot.charger());

        // Assert
        assertTrue(e.getMessage().contains(problemeAttendu), e.getMessage());
    }

    @Test
    @DisplayName("Un identifiant présent deux fois dans le fichier est refusé")
    void identifiantEnDoubleRefuse() throws Exception {
        // Arrange
        ecrire("1;NORMALE;;A_FAIRE;Première", "1;BASSE;;A_FAIRE;Doublon");

        // Act
        FichierCorrompuException e = assertThrows(FichierCorrompuException.class,
                () -> depot.charger());

        // Assert
        assertTrue(e.getMessage().contains("en double"), e.getMessage());
    }

    // ----- Valeurs limites de l'identifiant (doit être > 0) -----

    @Test
    @DisplayName("Identifiant 0, juste avant la limite : refusé")
    void identifiantZeroRefuse() throws Exception {
        // Arrange
        ecrire("0;NORMALE;;A_FAIRE;Titre");

        // Act
        FichierCorrompuException e = assertThrows(FichierCorrompuException.class,
                () -> depot.charger());

        // Assert
        assertTrue(e.getMessage().contains("non positif"), e.getMessage());
    }

    @ParameterizedTest(name = "identifiant {0}")
    @ValueSource(ints = {1, 2})
    @DisplayName("Identifiant 1 (sur la limite) et 2 (juste après) : acceptés")
    void identifiantPositifAccepte(int id) throws Exception {
        // Arrange
        ecrire(id + ";NORMALE;;A_FAIRE;Titre");

        // Act
        List<Tache> taches = depot.charger();

        // Assert
        assertEquals(id, taches.get(0).getId());
    }

    // ----- Outils -----

    private void ecrire(String... lignes) throws IOException {
        Files.write(fichier, List.of(lignes), StandardCharsets.UTF_8);
    }

    private void verifierMemeTache(Tache attendue, Tache obtenue) {
        assertAll("tâche " + attendue.getId(),
                () -> assertEquals(attendue.getId(), obtenue.getId()),
                () -> assertEquals(attendue.getTitre(), obtenue.getTitre()),
                () -> assertEquals(attendue.getPriorite(), obtenue.getPriorite()),
                () -> assertEquals(attendue.getEcheance(), obtenue.getEcheance()),
                () -> assertEquals(attendue.getStatut(), obtenue.getStatut())
        );
    }
}