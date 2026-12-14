package taskflow.config;

/**
 * Configuration invalide : TaskFlow doit s'arrêter tout de suite (« fail fast »).
 * Le message nomme toujours la variable à corriger.
 */
public class ConfigurationException extends RuntimeException {
    public ConfigurationException(String message) {
        super(message);
    }
}