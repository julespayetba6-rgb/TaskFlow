package taskflow.persistance;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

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
    private static final String SEPARATEUR = "|";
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
        List<String> lignes = new ArrayList<>();
        for (Tache t : taches) {
            lignes.add(t.getId() + SEPARATEUR
                    + t.getPriorite().name() + SEPARATEUR
                    + (t.aUneEcheance() ? t.getEcheance().toString() : "") + SEPARATEUR
                    + t.getStatut().name() + SEPARATEUR
                    + t.getTitre());
        }

        Path dossier = chemin.toAbsolutePath().getParent();
        if (dossier != null) {
            Files.createDirectories(dossier);          // crée data/ au premier lancement
        }

        // On écrit d'abord dans un fichier temporaire : si l'écriture plante,
        // l'ancien fichier de sauvegarde reste intact.
        Path temporaire = chemin.resolveSibling(chemin.getFileName() + ".tmp");
        try {
            Files.write(temporaire, lignes, StandardCharsets.UTF_8);
            Files.move(temporaire, chemin, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(temporaire);
            throw e;
        }
    }
}