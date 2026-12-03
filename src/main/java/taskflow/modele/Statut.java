package taskflow.modele;

/**
 * Statut d'une tâche : À faire ou Terminée.
 * Une nouvelle tâche a toujours le statut A_FAIRE.
 */
public enum Statut {
    A_FAIRE("À faire"),
    TERMINEE("Terminée");

    private final String libelle;

    Statut(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiché à l'utilisateur (avec accents). */
    public String getLibelle() {
        return libelle;
    }
}