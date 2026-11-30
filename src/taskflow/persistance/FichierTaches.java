package taskflow.persistance;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

/**
 * Sauvegarde les tâches dans un fichier texte local.
 * Format : une tâche par ligne, "id;priorite;echeance;statut;titre"
 * (échéance vide si absente ; voir le README).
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

        // US-15 : on ne fait que lire, le fichier n'est jamais modifié ici
        List<String> lignes;
        try {
            lignes = Files.readAllLines(chemin, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FichierCorrompuException("le fichier " + chemin + " est illisible.", e);
        }

        // US-13 : on reconstruit chaque tâche
        Set<Integer> idsVus = new HashSet<>();
        for (int i = 0; i < lignes.size(); i++) {
            String ligne = lignes.get(i);
            if (ligne.isBlank()) {
                continue;
            }
            Tache tache = lireLigne(ligne, i + 1);
            if (!idsVus.add(tache.getId())) {
                throw erreur(i + 1, "l'identifiant " + tache.getId() + " est en double");
            }
            taches.add(tache);
        }
        return taches;
    }

    /** Transforme une ligne du fichier en tâche, ou déclenche l'alarme si elle est mal formée. */
    private Tache lireLigne(String ligne, int numero) throws FichierCorrompuException {
        String[] champs = ligne.split(SEPARATEUR, NB_CHAMPS);
        if (champs.length < NB_CHAMPS) {
            throw erreur(numero, "ligne incomplète (" + NB_CHAMPS + " champs attendus)");
        }

        int id = lireIdentifiant(numero, champs);

        Priorite priorite = lirePriorite(numero, champs);

        LocalDate echeance = lireEcheance(numero, champs);

        Statut statut = lireStatut(numero, champs);

        String titre = lireTitre(numero, champs);

        return new Tache(id, titre, priorite, echeance, statut);
    }

    private String lireTitre(int numero, String[] champs) throws FichierCorrompuException {
        String titre = champs[4];
        if (titre.isBlank()) {
            throw erreur(numero, "titre vide");
        }
        return titre;
    }

    private Statut lireStatut(int numero, String[] champs) throws FichierCorrompuException {
        Statut statut;
        try {
            statut = Statut.valueOf(champs[3].trim());
        } catch (IllegalArgumentException e) {
            throw erreur(numero, "statut inconnu « " + champs[3] + " »");
        }
        return statut;
    }

    private LocalDate lireEcheance(int numero, String[] champs) throws FichierCorrompuException {
        LocalDate echeance = null; // vide = pas d'échéance
        if (!champs[2].isBlank()) {
            try {
                echeance = LocalDate.parse(champs[2].trim());
            } catch (DateTimeParseException e) {
                throw erreur(numero, "date invalide « " + champs[2] + " »");
            }
        }
        return echeance;
    }

    private Priorite lirePriorite(int numero, String[] champs) throws FichierCorrompuException {
        Priorite priorite;
        try {
            priorite = Priorite.valueOf(champs[1].trim());
        } catch (IllegalArgumentException e) {
            throw erreur(numero, "priorité inconnue « " + champs[1] + " »");
        }
        return priorite;
    }

    private int lireIdentifiant(int numero, String[] champs) throws FichierCorrompuException {
        int id;
        try {
            id = Integer.parseInt(champs[0].trim());
        } catch (NumberFormatException e) {
            throw erreur(numero, "identifiant non numérique « " + champs[0] + " »");
        }
        if (id <= 0) {
            throw erreur(numero, "identifiant non positif « " + champs[0] + " »");
        }
        return id;
    }

    private FichierCorrompuException erreur(int numero, String probleme) {
        return new FichierCorrompuException(
                "le fichier " + chemin + " est mal formé (ligne " + numero + " : " + probleme + ").");
    }

    @Override
    public void sauvegarder(List<Tache> taches) throws IOException {
        List<String> lignes = new ArrayList<>();
        for (Tache tache : taches) {
            lignes.add(tache.getId() + SEPARATEUR
                    + tache.getPriorite().name() + SEPARATEUR
                    + (tache.aUneEcheance() ? tache.getEcheance().toString() : "") + SEPARATEUR
                    + tache.getStatut().name() + SEPARATEUR
                    + tache.getTitre());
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