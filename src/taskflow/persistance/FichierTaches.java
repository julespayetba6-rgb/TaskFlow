package taskflow.persistance;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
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

    private static final String SEPARATEUR = ";";
    private static final int NB_CHAMPS = 5;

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

        // US-13 : on reconstruit chaque tâche
        try {
            for (String ligne : Files.readAllLines(chemin, StandardCharsets.UTF_8)) {
                if (!ligne.isBlank()) {
                    taches.add(lireLigne(ligne));
                }
            }
        } catch (IOException | RuntimeException e) {
            // TODO US-15 : message plus précis selon le problème
            throw new FichierCorrompuException("le fichier " + chemin + " ne peut pas être lu.", e);
        }
        return taches;
    }

    /** Transforme une ligne du fichier en tâche. */
    private Tache lireLigne(String ligne) {
        String[] champs = ligne.split(SEPARATEUR, NB_CHAMPS);
        int id = Integer.parseInt(champs[0].trim());
        Priorite priorite = Priorite.valueOf(champs[1].trim());
        LocalDate echeance = champs[2].isBlank() ? null : LocalDate.parse(champs[2].trim()); // vide = pas d'échéance
        Statut statut = Statut.valueOf(champs[3].trim());
        String titre = champs[4];
        return new Tache(id, titre, priorite, echeance, statut);
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {
        // TODO US-10, US-11 : écrire les tâches dans le fichier.
        throw new IOException("La sauvegarde n'est pas encore disponible (US-10).");
    }
}