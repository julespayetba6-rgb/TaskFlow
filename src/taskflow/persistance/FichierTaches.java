package taskflow.persistance;

import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Sauvegarde les tâches dans un fichier texte local.
 * Format du fichier : voir le README (à compléter par US-10).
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
        // TODO US-13, US-14, US-15 : lire le fichier et reconstruire les tâches.
        return new ArrayList<>();
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {
        // TODO US-10, US-11 : écrire les tâches dans le fichier.
        throw new IOException("La sauvegarde n'est pas encore disponible (US-10).");
    }
}