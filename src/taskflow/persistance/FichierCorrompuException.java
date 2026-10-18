package taskflow.persistance;

/**
 * Alarme déclenchée quand le fichier de données existe
 * mais est illisible ou mal formé (voir US-15).
 */
public class FichierCorrompuException extends Exception {

    public FichierCorrompuException(String message) {
        super(message);
    }

    public FichierCorrompuException(String message, Throwable cause) {
        super(message, cause);
    }
}