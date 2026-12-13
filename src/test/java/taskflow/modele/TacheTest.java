package taskflow.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TacheTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 11);

    @Test
    @DisplayName("Une tâche non terminée dont l'échéance est dépassée est en retard")
    void estEnRetardSiEcheanceDepasseEtNonTerminee() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertTrue(resultat);
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est aujourd'hui n'est pas en retard")
    void pasEnRetardSiEcheanceAujourdhui() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI, Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est demain n'est pas en retard")
    void pasEnRetardSiEcheanceDemain() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.plusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas en retard, même si son échéance est passée")
    void pasEnRetardSiTerminéeMêmeSiEcheancePassee() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.TERMINEE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void pasEnRetardSiPasDEcheance() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, null, Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Sans date de référence (null), une tâche n'est jamais signalée en retard")
    void pasEnRetardSiAujourdhuiEstNull() {
        // Arrange
        Tache tache = new Tache(1, "Tâche test", null, AUJOURDHUI.minusDays(1), Statut.A_FAIRE);

        // Act
        boolean resultat = tache.estEnRetard(null);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("aUneEcheance() renvoie vrai seulement si une date d'échéance est définie")
    void aUneEcheanceSelonLaPresenceDeDate() {
        // Arrange
        Tache avecEcheance = new Tache(1, "Tâche test", null, AUJOURDHUI, Statut.A_FAIRE);
        Tache sansEcheance = new Tache(2, "Tâche test", null, null, Statut.A_FAIRE);

        // Act & Assert
        assertTrue(avecEcheance.aUneEcheance());
        assertFalse(sansEcheance.aUneEcheance());
    }
}
