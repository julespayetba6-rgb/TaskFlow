package taskflow.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import taskflow.modele.Tache;
import taskflow.persistance.DepotTaches;
import taskflow.persistance.FichierCorrompuException;

@DisplayName("Résumé des tâches : nombre par statut et nombre en retard (#81)")
class ResumeTachesTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 13);

    /** Faux dépôt : le résumé ne touche à aucun fichier. */
    private static class DepotVide implements DepotTaches {
        @Override
        public List<Tache> charger() throws FichierCorrompuException {
            return new ArrayList<>();
        }

        @Override
        public void sauvegarder(List<Tache> taches) throws IOException {
            // rien à faire
        }
    }

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void preparer() {
        gestionnaire = new GestionnaireTaches(new DepotVide());
    }

    @Test
    @DisplayName("Sans aucune tâche, le résumé est à zéro")
    void resumeListeVide() {
        // Arrange : gestionnaire vide

        // Act
        ResumeTaches resume = gestionnaire.resumer(AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(0, resume.aFaire()),
                () -> assertEquals(0, resume.terminees()),
                () -> assertEquals(0, resume.enRetard()),
                () -> assertEquals(0, resume.total()));
    }

    @Test
    @DisplayName("Le résumé compte les tâches par statut")
    void resumeParStatut() {
        // Arrange : 3 tâches dont 1 terminée
        gestionnaire.ajouterTache("A", null, null);
        gestionnaire.ajouterTache("B", null, null);
        Tache c = gestionnaire.ajouterTache("C", null, null);
        gestionnaire.marquerTerminee(c.getId());

        // Act
        ResumeTaches resume = gestionnaire.resumer(AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(2, resume.aFaire()),
                () -> assertEquals(1, resume.terminees()),
                () -> assertEquals(3, resume.total()));
    }

    @Test
    @DisplayName("Valeurs limites : échéance hier = en retard, aujourd'hui et demain = pas en retard")
    void resumeEnRetardValeursLimites() {
        // Arrange
        gestionnaire.ajouterTache("Hier", null, AUJOURDHUI.minusDays(1));
        gestionnaire.ajouterTache("Aujourd'hui", null, AUJOURDHUI);
        gestionnaire.ajouterTache("Demain", null, AUJOURDHUI.plusDays(1));
        gestionnaire.ajouterTache("Sans échéance", null, null);

        // Act
        ResumeTaches resume = gestionnaire.resumer(AUJOURDHUI);

        // Assert : seule la tâche d'hier est en retard
        assertEquals(1, resume.enRetard());
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas comptée en retard, même si son échéance est passée")
    void resumeTermineeNonEnRetard() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Finie", null, AUJOURDHUI.minusDays(10));
        gestionnaire.marquerTerminee(tache.getId());

        // Act
        ResumeTaches resume = gestionnaire.resumer(AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(0, resume.enRetard()),
                () -> assertEquals(1, resume.terminees()),
                () -> assertEquals(0, resume.aFaire()));
    }
}
