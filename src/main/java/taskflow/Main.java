package taskflow;
import taskflow.config.Configuration;
import taskflow.config.ConfigurationException;
import taskflow.console.InterfaceConsole;
import taskflow.persistance.FichierCorrompuException;
import taskflow.persistance.FichierTaches;
import taskflow.service.GestionnaireTaches;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée de TaskFlow : lit la configuration, assemble les couches et lance le menu.
 * Utilisation : java -jar taskflow.jar [chemin du fichier de données]
 * (sans argument, le fichier vient de taskflow.donnees / TASKFLOW_DONNEES)
 */
public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Configuration configuration;
        try {
            configuration = Configuration.charger(System.getenv(), System.getProperties());
        } catch (ConfigurationException e) {
            // Fail fast : on s'arrête tout de suite, avec un message qui nomme la variable
            System.err.println("Impossible de démarrer TaskFlow : " + e.getMessage());
            LOG.error("Configuration invalide : {}", e.getMessage());
            System.exit(1);
            return;
        }
        LOG.info("Environnement : {}", configuration.getEnvironnement()); // jamais la clé !

        Path fichier = args.length > 0 ? Path.of(args[0]) : configuration.getDonnees();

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

        new InterfaceConsole(gestionnaire, configuration).demarrer();
        LOG.info("Arrêt de TaskFlow");
    }
}