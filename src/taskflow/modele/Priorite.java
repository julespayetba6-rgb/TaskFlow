package taskflow.modele;

/**
 * Priorité d'une tâche : Basse, Normale ou Élevée.
 * La valeur par défaut d'une nouvelle tâche est NORMALE.
 */
public enum Priorite {
    BASSE("Basse"),
    NORMALE("Normale"),
    ELEVEE("Élevée");

    private final String libelle;

    Priorite(String libelle) {
        this.libelle = libelle;
    }

    /** Texte affiché à l'utilisateur (avec accents). */
    public String getLibelle() {
        return libelle;
    }
}