package taskflow.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TacheTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 11);

    @Test
    void estEnRetardSiEcheanceDepasseEtNonTerminee() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertTrue(resultat);
    }

    @Test
    void pasEnRetardSiEcheanceAujourdhui() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI, Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    void pasEnRetardSiEcheanceDemain() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.plusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    void pasEnRetardSiTerminéeMêmeSiEcheancePassee() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.TERMINEE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    void pasEnRetardSiPasDEcheance() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, null, Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    void pasEnRetardSiAujourdhuiEstNull() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(null);

        // Assert
        assertFalse(resultat);
    }

    @Test
    void aUneEcheanceSelonLaPresenceDeDate() {
        // Arrange
        Tache avecEcheance = new Tache(1, "Tâche test", null, AUJOURDHUI, Statut.A_FAIRE);
        Tache sansEcheance = new Tache(2, "Tâche test", null, null, Statut.A_FAIRE);

        // Act & Assert
        assertTrue(avecEcheance.aUneEcheance());
        assertFalse(sansEcheance.aUneEcheance());
    }
}
