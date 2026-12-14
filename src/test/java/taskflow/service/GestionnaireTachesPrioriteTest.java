package taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import taskflow.modele.Priorite;
import taskflow.modele.Tache;
import taskflow.persistance.DepotTaches;

/**
 * Correctif (#77) : changerPriorite acceptait une priorité null.
 * La tâche se retrouvait sans priorité, et l'affichage de la liste plantait
 * ensuite (NullPointerException sur getPriorite().getLibelle()).
 */
@DisplayName("GestionnaireTaches : une priorité absente est refusée")
class GestionnaireTachesPrioriteTest {

    private GestionnaireTaches gestionnaire;
    private Tache tache;

    @BeforeEach
    void preparer() {
        // Dépôt « factice » : rien n'est lu ni écrit sur le disque
        DepotTaches depotVide = new DepotTaches() {
            @Override
            public List<Tache> charger() {
                return List.of();
            }

            @Override
            public void sauvegarder(List<Tache> taches) {
                // rien à faire pour ces tests
            }
        };
        gestionnaire = new GestionnaireTaches(depotVide);
        tache = gestionnaire.ajouterTache("Remettre le rapport", Priorite.ELEVEE, null);
    }

    @Test
    @DisplayName("Changer la priorité vers « aucune » (null) est refusé avec un message clair")
    void prioriteNulleRefusee() {
        // Act
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.changerPriorite(tache.getId(), null));

        // Assert
        assertTrue(erreur.getMessage().contains("priorité"));
    }

    @Test
    @DisplayName("Après un refus, la tâche garde sa priorité d'avant")
    void prioriteConserveeApresRefus() {
        // Act
        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.changerPriorite(tache.getId(), null));

        // Assert
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }
}