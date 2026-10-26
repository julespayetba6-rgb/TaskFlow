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
public class GestionnaireTaches {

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
        // TODO US-12 : prochainId = (plus grand identifiant chargé) + 1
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
        return nouvelle;
    }

    /** Marque une tâche comme terminée (US-05). */
    public void marquerTerminee(int id) {
        // TODO US-05
        throw new UnsupportedOperationException("Pas encore disponible (US-05).");
    }

    /** Change la priorité d'une tâche (US-06). */
    public void changerPriorite(int id, Priorite nouvellePriorite) {
        // TODO US-06
        throw new UnsupportedOperationException("Pas encore disponible (US-06).");
    }

    /** Attribue ou modifie l'échéance d'une tâche (US-07, US-08). */
    /** Modifie l'échéance d'une tâche qui en a déjà une (US-08). */
    public void modifierEcheance(int id, LocalDate nouvelleEcheance) {
        Tache tache = trouverTache(id);
        if (tache.getEcheance() == null) {
            throw new IllegalArgumentException("La tâche " + id + " n'a pas d'échéance à modifier (utiliser US-07).");
        }
        definirEcheance(id, nouvelleEcheance); // réutilise la validation de US-07
    }



    /** Recherche une tâche par son identifiant ; lève une exception si elle n'existe pas. */
    private Tache trouverTache(int id) {
        for (Tache t : taches) {
            if (t.getId() == id) {
                return t;
            }
        }
        throw new IllegalArgumentException("Aucune tâche ne porte l'identifiant " + id + ".");
    }
    /** Attribue une échéance à une tâche existante (US-07). Sert aussi à la modification (US-08). */
    public void definirEcheance(int id, LocalDate echeance) {
        Tache tache = trouverTache(id); // lève déjà une IllegalArgumentException si l'ID est inconnu
        if (echeance == null) {
            throw new IllegalArgumentException("La date d'échéance est obligatoire (format AAAA-MM-JJ).");
        }
        tache.setEcheance(echeance); // vérifier le nom réel du setter dans Tache.java
    }


    // TODO US-07, US-08

    /** Retire l'échéance d'une tâche (US-09). */
    /** Retire l'échéance d'une tâche existante (US-09). */
    public void retirerEcheance(int id) {
        Tache tache = trouverTache(id); // lève IllegalArgumentException si l'ID est inconnu
        if (tache.getEcheance() == null) {
            throw new IllegalArgumentException("La tâche " + id + " n'a pas d'échéance à retirer.");
        }
        tache.setEcheance(null);
    }



}

