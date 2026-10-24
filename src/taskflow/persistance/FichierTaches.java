package taskflow.persistance;

import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Sauvegarde les tâches dans un fichier texte local.
 * Format du fichier (défini par US-10) : texte UTF-8, une tâche par ligne,
 *   id;priorite;echeance;statut;titre
 * avec l'échéance au format AAAA-MM-JJ, ou vide si la tâche n'en a pas.
 * Exemple : 2;BASSE;;A_FAIRE;Mettre à jour le guide
 */
public class FichierTaches implements DepotTaches {

    private final Path chemin;

    public FichierTaches(Path chemin) {
        this.chemin = chemin;
    }

    public Path getChemin() {
        return chemin;
    }

    @Override
    public List<Tache> charger() throws FichierCorrompuException {
        List<Tache> taches = new ArrayList<>();

        // US-14 : pas encore de fichier, on démarre avec une liste vide
        if (!Files.exists(chemin)) {
            return taches;
        }

        // TODO US-13 : lire le fichier et reconstruire les tâches.
        return taches;
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {
        // TODO US-10, US-11 : écrire les tâches dans le fichier.
        throw new IOException("La sauvegarde n'est pas encore disponible (US-10).");
    }
}