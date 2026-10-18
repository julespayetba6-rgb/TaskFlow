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

    public static void main(String[] args) {
        Path fichier = args.length > 0 ? Path.of(args[0]) : Path.of("data", "taches.txt");

        GestionnaireTaches gestionnaire = new GestionnaireTaches(new FichierTaches(fichier));

        try {
            gestionnaire.charger();
        } catch (FichierCorrompuException e) {
            System.out.println("Impossible de démarrer TaskFlow : " + e.getMessage());
            return;
        }

        new InterfaceConsole(gestionnaire).demarrer();
    }
}