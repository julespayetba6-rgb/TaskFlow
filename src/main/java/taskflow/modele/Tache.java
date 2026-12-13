package taskflow.modele;

import java.time.LocalDate;

/**
 * Une tâche gérée par TaskFlow.
 * L'identifiant et le titre ne changent jamais après la création.
 * L'échéance est facultative : null signifie « pas d'échéance ».
 */
public class Tache {

    private final int id;
    private final String titre;
    private Priorite priorite;
    private LocalDate echeance;
    private Statut statut;

    public Tache(int id, String titre, Priorite priorite, LocalDate echeance, Statut statut) {
        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.echeance = echeance;
        this.statut = statut;
    }

    // ----- Lecture des informations (getters) -----

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public Statut getStatut() {
        return statut;
    }

    /** Vrai si la tâche possède une échéance. */
    public boolean aUneEcheance() {
        return echeance != null;
    }

    /** Vrai si l'échéance est passée et que la tâche n'est pas terminée. */
    public boolean estEnRetard(LocalDate aujourdHui) {
        if (echeance == null || aujourdHui == null) {
            return false;
        }
        return echeance.isBefore(aujourdHui) && statut != Statut.TERMINEE;
    }

    // ----- Modification des informations (setters) -----

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    /** Passer null pour retirer l'échéance. */
    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }
}
