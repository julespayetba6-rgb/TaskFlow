package taskflow.persistance;

import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;

/**
 * Sauvegarde les tâches dans un fichier texte local.
 * Format : une tâche par ligne, "id;priorite;echeance;statut;titre"
 * (échéance vide si absente ; voir le README).
 */
public class FichierTaches implements DepotTaches {
    private static final String SEPARATEUR = ";";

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