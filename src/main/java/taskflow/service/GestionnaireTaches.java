package taskflow.service;

import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;
import taskflow.persistance.DepotTaches;
import taskflow.persistance.FichierCorrompuException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestionnaireTaches {
    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireTaches.class);

    /**
     * La « cuisine » de TaskFlow : applique les règles sur les tâches.
     * Règle d'équipe pour les erreurs :
     * - donnée invalide ou identifiant inconnu : IllegalArgumentException("message clair")
     * - fonctionnalité pas encore codée : UnsupportedOperationException("... (US-xx)")
     * Le message est affiché tel quel à l'utilisateur par la console.
     */

    private final DepotTaches depot;
    private final List<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    public GestionnaireTaches(DepotTaches depot) {
        this.depot = depot;
    }

    // ----- Chargement et sauvegarde -----

    /** Charge les tâches au démarrage (US-13, US-14, US-15). */
    public void charger() throws FichierCorrompuException {
        taches.clear();
        taches.addAll(depot.charger());
        // US-12 : le prochain identifiant suit le plus grand identifiant chargé.
        prochainId = taches.stream().mapToInt(Tache::getId).max().orElse(0) + 1;
    }

    /** Sauvegarde toutes les tâches (US-10, US-11). */
    public void sauvegarder() throws IOException {
        depot.sauvegarder(taches);
    }

    // ----- Consultation -----

    /** Toutes les tâches, en lecture seule (US-04). */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }

    /**
     * Calcule le résumé des tâches : nombre par statut et nombre en retard.
     * La date du jour est passée en argument pour que le calcul soit testable
     * (la règle « en retard » est celle de Tache.estEnRetard).
     */
    public ResumeTaches resumer(LocalDate aujourdHui) {
        int aFaire = 0;
        int terminees = 0;
        int enRetard = 0;
        for (Tache tache : taches) {
            if (tache.getStatut() == Statut.TERMINEE) {
                terminees++;
            } else {
                aFaire++;
            }
            if (tache.estEnRetard(aujourdHui)) {
                enRetard++;
            }
        }
        return new ResumeTaches(aFaire, terminees, enRetard);
    }

    // ----- Actions sur les tâches -----

    /**
     * Ajoute une tâche et la retourne (US-01, US-02).
     * Si la priorité est null, la priorité NORMALE est utilisée.
     * Si l'échéance est null, la tâche n'a pas d'échéance.
     *
     * @throws IllegalArgumentException si le titre est vide ou composé uniquement d'espaces
     */
    public Tache ajouterTache(String titre, Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire et ne peut pas être vide.");
        }

        Priorite prioriteFinale = (priorite == null) ? Priorite.NORMALE : priorite;

        Tache nouvelle = new Tache(prochainId, titre.trim(), prioriteFinale, echeance, Statut.A_FAIRE);
        prochainId++;
        taches.add(nouvelle);
        LOG.info("Tâche {} ajoutée", nouvelle.getId());
        return nouvelle;
    }


    public void marquerTerminee(int id) {
        Tache tache = trouverTache(id);
        if (tache.getStatut() == Statut.TERMINEE) {
            LOG.warn("Tâche {} déjà terminée", id);
        }
        tache.setStatut(Statut.TERMINEE);
    }




    /**
     * Change la priorité d'une tâche (US-06).
     *
     * @throws IllegalArgumentException si la priorité est absente (null) ou si l'identifiant est inconnu
     */
    public void changerPriorite(int id, Priorite nouvellePriorite) {
        // Correctif #77 : sans ce contrôle, la tâche restait sans priorité et l'affichage plantait
        if (nouvellePriorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire : choisissez Basse, Normale ou Élevée.");
        }

        Tache tache = trouverTache(id);
        tache.setPriorite(nouvellePriorite);
    }

    /** Attribue ou modifie l'échéance d'une tâche (US-07, US-08). */
    public void definirEcheance(int id, LocalDate echeance) {
        if (echeance == null) {
            throw new IllegalArgumentException("L'échéance ne peut pas être vide.");
        }

        // Recherche de la tâche par son identifiant
        Tache tache = trouverTache(id);

        // Définit la nouvelle échéance
        tache.setEcheance(echeance);
    }


    /** Recherche une tâche par son identifiant ; lève une exception si elle n'existe pas. */
    private Tache trouverTache(int id) {
        for (Tache tache : taches) {
            if (tache.getId() == id) {
                return tache;
            }
        }
        LOG.warn("Identifiant inconnu : {}", id);
        throw new IllegalArgumentException("Aucune tâche ne porte l'identifiant " + id + ".");
    }

    /** Retire l'échéance d'une tâche (US-09). */
    public void retirerEcheance(int id) {
        Tache tache = trouverTache(id);

        tache.setEcheance(null);  // Suppression de l'échéance

    }


}