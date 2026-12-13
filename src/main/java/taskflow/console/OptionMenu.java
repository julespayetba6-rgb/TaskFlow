package taskflow.console;

/**
 * Les options du menu principal de TaskFlow.
 * L'ordre des constantes est l'ordre d'affichage dans le menu.
 * Pour ajouter une option, il suffit d'ajouter une ligne ici
 * et un « case » dans InterfaceConsole.demarrer().
 */
enum OptionMenu {
    AJOUTER("1", "Ajouter une tâche"),
    AFFICHER("2", "Afficher les tâches"),
    MARQUER_TERMINEE("3", "Marquer une tâche comme terminée"),
    MODIFIER_PRIORITE("4", "Modifier la priorité d'une tâche"),
    GERER_ECHEANCE("5", "Gérer l'échéance d'une tâche"),
    SAUVEGARDER("6", "Sauvegarder"),
    EXPORTER("7", "Exporter vers Excel"),
    RESUME("8", "Envoyer le résumé au service de rapports"),
    QUITTER("0", "Quitter");

    private final String code;
    private final String libelle;

    OptionMenu(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    /**
     * Retrouve l'option qui correspond à la saisie de l'utilisateur.
     * @return l'option, ou null si la saisie ne correspond à aucune option
     */
    public static OptionMenu depuisCode(String saisie) {
        for (OptionMenu option : values()) {
            if (option.code.equals(saisie)) {
                return option;
            }
        }
        return null;
    }
}