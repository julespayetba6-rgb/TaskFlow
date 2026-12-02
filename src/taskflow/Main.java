package taskflow;
import taskflow.console.InterfaceConsole;
import taskflow.persistance.FichierCorrompuException;
import taskflow.persistance.FichierTaches;
import taskflow.service.GestionnaireTaches;
import java.nio.file.Path;

/**
 * Point d'entrée de TaskFlow : assemble les couches et lance le menu.
 * Utilisation : java -cp out taskflow.Main [chemin du fichier de données]
 */
public class Main {
    
    private static final Path FICHIER_PAR_DEFAUT = Path.of("data", "taches.txt");

    public static void main(String[] args) {
        Path fichier = args.length > 0 ? Path.of(args[0]) : FICHIER_PAR_DEFAUT;

        GestionnaireTaches gestionnaire = new GestionnaireTaches(new FichierTaches(fichier));

        try {
            gestionnaire.charger();
        } catch (FichierCorrompuException e) {
            System.out.println("Impossible de démarrer TaskFlow : " + e.getMessage());
            System.exit(1); // US-15 : on s'arrête avec un code d'erreur, sans lancer le menu
        }

        new InterfaceConsole(gestionnaire).demarrer();
    }
}