package taskflow;
import taskflow.console.InterfaceConsole;
import taskflow.persistance.FichierCorrompuException;
import taskflow.persistance.FichierTaches;
import taskflow.service.GestionnaireTaches;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée de TaskFlow : assemble les couches et lance le menu.
 * Utilisation : java -cp out taskflow.Main [chemin du fichier de données]
 */
public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final Path FICHIER_PAR_DEFAUT = Path.of("data", "taches.txt");

    public static void main(String[] args) {
        Path fichier = args.length > 0 ? Path.of(args[0]) : FICHIER_PAR_DEFAUT;

        GestionnaireTaches gestionnaire = new GestionnaireTaches(new FichierTaches(fichier));
        LOG.info("Démarrage de TaskFlow");
        try {
            gestionnaire.charger();
            LOG.info("{} tâche(s) chargée(s)", gestionnaire.getTaches().size());
        } catch (FichierCorrompuException e) {
            System.out.println("Impossible de démarrer TaskFlow : " + e.getMessage());
            LOG.error("Fichier de données illisible ou mal formé", e);
            System.exit(1); // US-15 : on s'arrête avec un code d'erreur, sans lancer le menu
        }

        new InterfaceConsole(gestionnaire).demarrer();
        LOG.info("Arrêt de TaskFlow");
    }
}