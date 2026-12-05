package taskflow.persistance;

import taskflow.modele.Tache;

import java.io.IOException;
import java.util.List;

/**
 * Contrat du « garde-manger » : charger et sauvegarder les tâches.
 */
public interface DepotTaches {

    /**
     * Charge les tâches sauvegardées.
     * Retourne une liste vide si le fichier n'existe pas (US-14).
     *
     * @throws FichierCorrompuException si le fichier est illisible ou mal formé (US-15)
     */
    List<Tache> charger() throws FichierCorrompuException;

    /**
     * Sauvegarde toutes les tâches.
     *
     * @throws IOException si l'écriture échoue (US-11)
     */
    void sauvegarder(List<Tache> taches) throws IOException;
}