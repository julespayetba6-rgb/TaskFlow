package taskflow.service;

/**
 * Résumé des tâches envoyé au service de rapports (US « résumé des tâches », #81).
 *
 * @param aFaire    nombre de tâches au statut « À faire »
 * @param terminees nombre de tâches au statut « Terminée »
 * @param enRetard  nombre de tâches en retard (échéance passée et non terminées)
 */
public record ResumeTaches(int aFaire, int terminees, int enRetard) {

    /** Nombre total de tâches. */
    public int total() {
        return aFaire + terminees;
    }
}
