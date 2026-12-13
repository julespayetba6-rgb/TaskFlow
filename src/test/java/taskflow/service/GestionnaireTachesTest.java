package taskflow.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.persistance.DepotTaches;
import taskflow.persistance.FichierCorrompuException;

@DisplayName("GestionnaireTaches : règles sur les tâches")
class GestionnaireTachesTest {

    private static final LocalDate ECHEANCE = LocalDate.of(2026, 12, 31);

    /** Faux dépôt en mémoire : aucun fichier n'est touché par ces tests. */
    private static class DepotEnMemoire implements DepotTaches {
        private final List<Tache> contenu = new ArrayList<>();
        private int nombreSauvegardes = 0;

        @Override
        public List<Tache> charger() throws FichierCorrompuException {
            return new ArrayList<>(contenu);
        }

        @Override
        public void sauvegarder(List<Tache> taches) throws IOException {
            nombreSauvegardes++;
            contenu.clear();
            contenu.addAll(taches);
        }
    }

    private DepotEnMemoire depot;
    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void preparer() {
        depot = new DepotEnMemoire();
        gestionnaire = new GestionnaireTaches(depot);
    }

    // ----- Ajout -----

    @Test
    @DisplayName("Ajouter une tâche valide : identifiant 1, statut « À faire », titre conservé")
    void ajouterTacheValide() {
        // Arrange (le gestionnaire vide est préparé dans @BeforeEach)

        // Act
        Tache tache = gestionnaire.ajouterTache("Écrire le rapport", Priorite.ELEVEE, ECHEANCE);

        // Assert
        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Écrire le rapport", tache.getTitre()),
                () -> assertEquals(Priorite.ELEVEE, tache.getPriorite()),
                () -> assertEquals(ECHEANCE, tache.getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertEquals(1, gestionnaire.getTaches().size()));
    }

    @Test
    @DisplayName("Sans priorité (null), la priorité par défaut est « Normale »")
    void prioriteParDefautNormale() {
        // Arrange : rien de plus

        // Act
        Tache tache = gestionnaire.ajouterTache("Tâche simple", null, null);

        // Assert
        assertEquals(Priorite.NORMALE, tache.getPriorite());
    }

    @Test
    @DisplayName("Sans échéance (null), la tâche n'a pas d'échéance")
    void ajouterSansEcheance() {
        // Arrange : rien de plus

        // Act
        Tache tache = gestionnaire.ajouterTache("Tâche sans date", Priorite.BASSE, null);

        // Assert
        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Le titre est nettoyé : les espaces avant et après sont retirés")
    void titreNettoye() {
        // Arrange : rien de plus

        // Act
        Tache tache = gestionnaire.ajouterTache("   Appeler le client   ", null, null);

        // Assert
        assertEquals("Appeler le client", tache.getTitre());
    }

    @Test
    @DisplayName("Les identifiants des tâches ajoutées se suivent : 1, 2, 3")
    void identifiantsSuccessifs() {
        // Arrange : rien de plus

        // Act
        Tache premiere = gestionnaire.ajouterTache("A", null, null);
        Tache deuxieme = gestionnaire.ajouterTache("B", null, null);
        Tache troisieme = gestionnaire.ajouterTache("C", null, null);

        // Assert
        assertAll(
                () -> assertEquals(1, premiere.getId()),
                () -> assertEquals(2, deuxieme.getId()),
                () -> assertEquals(3, troisieme.getId()));
    }

    // ----- Cas invalides (assertThrows) -----

    @ParameterizedTest(name = "Le titre « {0} » est refusé")
    @DisplayName("Un titre vide ou composé d'espaces est refusé")
    @CsvSource({
            "''",
            "'   '",
            "'          '"
    })
    void titreVideRefuse(String titreInvalide) {
        // Arrange : le gestionnaire est prêt

        // Act
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(titreInvalide, null, null));

        // Assert
        assertAll(
                () -> assertTrue(erreur.getMessage().contains("titre")),
                () -> assertTrue(gestionnaire.getTaches().isEmpty()));
    }

    @Test
    @DisplayName("Un titre null est refusé")
    void titreNullRefuse() {
        // Arrange : le gestionnaire est prêt

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(null, Priorite.NORMALE, null));
    }

    @Test
    @DisplayName("Marquer terminée une tâche à l'identifiant inconnu lève une erreur claire")
    void marquerTermineeIdentifiantInconnu() {
        // Arrange
        gestionnaire.ajouterTache("Seule tâche", null, null);

        // Act
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.marquerTerminee(99));

        // Assert : le message nomme l'identifiant fautif
        assertTrue(erreur.getMessage().contains("99"));
    }

    @Test
    @DisplayName("Changer la priorité d'une tâche à l'identifiant inconnu lève une erreur")
    void changerPrioriteIdentifiantInconnu() {
        // Arrange : aucune tâche

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.changerPriorite(5, Priorite.ELEVEE));
    }

    @Test
    @DisplayName("Définir une échéance vide (null) est refusé")
    void definirEcheanceNullRefusee() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Tâche", null, ECHEANCE);

        // Act
        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.definirEcheance(tache.getId(), null));

        // Assert : l'ancienne échéance est conservée
        assertEquals(ECHEANCE, tache.getEcheance());
    }

    @Test
    @DisplayName("Retirer l'échéance d'une tâche à l'identifiant inconnu lève une erreur")
    void retirerEcheanceIdentifiantInconnu() {
        // Arrange : aucune tâche

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.retirerEcheance(1));
    }

    @Test
    @DisplayName("La liste retournée par getTaches() est en lecture seule")
    void listeEnLectureSeule() {
        // Arrange
        gestionnaire.ajouterTache("Tâche", null, null);
        List<Tache> liste = gestionnaire.getTaches();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, liste::clear);
    }

    // ----- Modifications -----

    @ParameterizedTest(name = "Priorité {0} appliquée")
    @DisplayName("Changer la priorité d'une tâche existante, pour chaque priorité")
    @CsvSource({
            "BASSE",
            "NORMALE",
            "ELEVEE"
    })
    void changerPriorite(Priorite nouvelle) {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Tâche", Priorite.NORMALE, null);

        // Act
        gestionnaire.changerPriorite(tache.getId(), nouvelle);

        // Assert
        assertEquals(nouvelle, tache.getPriorite());
    }

    @Test
    @DisplayName("Marquer une tâche terminée change son statut en « Terminée »")
    void marquerTerminee() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("À finir", null, null);

        // Act
        gestionnaire.marquerTerminee(tache.getId());

        // Assert
        assertEquals(Statut.TERMINEE, tache.getStatut());
    }

    @Test
    @DisplayName("Marquer terminée une tâche déjà terminée ne change rien et ne plante pas")
    void marquerTermineeDeuxFois() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("À finir", null, null);
        gestionnaire.marquerTerminee(tache.getId());

        // Act
        gestionnaire.marquerTerminee(tache.getId());

        // Assert
        assertEquals(Statut.TERMINEE, tache.getStatut());
    }

    @Test
    @DisplayName("Définir puis retirer une échéance")
    void definirPuisRetirerEcheance() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Tâche", null, null);

        // Act
        gestionnaire.definirEcheance(tache.getId(), ECHEANCE);
        LocalDate apresDefinition = tache.getEcheance();
        gestionnaire.retirerEcheance(tache.getId());

        // Assert
        assertAll(
                () -> assertEquals(ECHEANCE, apresDefinition),
                () -> assertNull(tache.getEcheance()));
    }

    // ----- Détection des tâches en retard (règle de #5) -----

    @Test
    @DisplayName("Une tâche ajoutée avec une échéance passée est en retard, jusqu'à ce qu'elle soit terminée")
    void tacheEnRetardPuisTerminee() {
        // Arrange
        LocalDate aujourdHui = LocalDate.of(2026, 12, 13);
        Tache tache = gestionnaire.ajouterTache("En retard", null, aujourdHui.minusDays(1));

        // Act
        boolean avant = tache.estEnRetard(aujourdHui);
        gestionnaire.marquerTerminee(tache.getId());
        boolean apres = tache.estEnRetard(aujourdHui);

        // Assert
        assertAll(
                () -> assertTrue(avant),
                () -> assertFalse(apres));
    }

    // ----- Chargement et sauvegarde -----

    @Test
    @DisplayName("Après chargement d'une liste vide, la numérotation repart à 1")
    void chargerListeVide() throws FichierCorrompuException {
        // Arrange : dépôt vide

        // Act
        gestionnaire.charger();
        Tache tache = gestionnaire.ajouterTache("Première", null, null);

        // Assert
        assertAll(
                () -> assertEquals(1, gestionnaire.getTaches().size()),
                () -> assertEquals(1, tache.getId()));
    }

    @Test
    @DisplayName("Après chargement, le prochain identifiant suit le plus grand identifiant chargé")
    void prochainIdentifiantApresChargement() throws IOException, FichierCorrompuException {
        // Arrange : le dépôt contient les tâches 3 et 7
        List<Tache> existantes = List.of(
                new Tache(3, "Ancienne A", Priorite.BASSE, null, Statut.A_FAIRE),
                new Tache(7, "Ancienne B", Priorite.ELEVEE, ECHEANCE, Statut.TERMINEE));
        depot.sauvegarder(existantes);

        // Act
        gestionnaire.charger();
        Tache nouvelle = gestionnaire.ajouterTache("Nouvelle", null, null);

        // Assert
        assertAll(
                () -> assertEquals(3, gestionnaire.getTaches().size()),
                () -> assertEquals(8, nouvelle.getId()));
    }

    @Test
    @DisplayName("sauvegarder() transmet toutes les tâches au dépôt")
    void sauvegarderTransmetLesTaches() throws IOException {
        // Arrange
        gestionnaire.ajouterTache("A", null, null);
        gestionnaire.ajouterTache("B", null, null);
        int sauvegardesAvant = depot.nombreSauvegardes;

        // Act
        gestionnaire.sauvegarder();

        // Assert
        assertAll(
                () -> assertEquals(sauvegardesAvant + 1, depot.nombreSauvegardes),
                () -> assertEquals(2, depot.contenu.size()));
    }
}
