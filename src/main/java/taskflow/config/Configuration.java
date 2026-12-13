package taskflow.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Configuration de TaskFlow, lue au démarrage.
 *
 * Ordre de priorité, du plus fort au plus faible :
 *   1. paramètre -D (ex. -Drapports.url=...)
 *   2. variable d'environnement (ex. RAPPORTS_URL)
 *   3. fichier de l'environnement (application-dev/test/prod.properties)
 *   4. fichier de base (application.properties)
 *
 * L'environnement est choisi par APP_ENV (dev par défaut).
 * La clé secrète rapports.cle n'est JAMAIS dans un fichier du dépôt :
 * elle vient d'une variable d'environnement (RAPPORTS_CLE) ou d'un -D.
 */
public final class Configuration {

    public static final String DONNEES = "taskflow.donnees";
    public static final String EXPORTS = "taskflow.exports";
    public static final String RAPPORTS_URL = "rapports.url";
    public static final String RAPPORTS_CLE = "rapports.cle";

    public static final String VARIABLE_ENVIRONNEMENT = "APP_ENV";
    public static final String ENVIRONNEMENT_PAR_DEFAUT = "dev";
    public static final List<String> ENVIRONNEMENTS = List.of("dev", "test", "prod");

    private static final int CARACTERES_VISIBLES = 4;

    private final String environnement;
    private final Properties valeurs;

    private Configuration(String environnement, Properties valeurs) {
        this.environnement = environnement;
        this.valeurs = valeurs;
    }

    /**
     * Charge la configuration. On reçoit les variables d'environnement et les
     * paramètres en arguments (et pas System.getenv() en dur) : les tests
     * peuvent ainsi fournir leurs propres valeurs.
     *
     * @param variables  variables d'environnement (en vrai : System.getenv())
     * @param parametres paramètres -D (en vrai : System.getProperties())
     * @throws ConfigurationException si APP_ENV est inconnu ou si rapports.cle manque
     */
    public static Configuration charger(Map<String, String> variables, Properties parametres) {
        String environnement = choisirEnvironnement(variables);

        Properties fusion = new Properties();
        fusion.putAll(lireFichier("application.properties", true));                       // 4
        fusion.putAll(lireFichier("application-" + environnement + ".properties", true)); // 3

        for (String cle : List.of(DONNEES, EXPORTS, RAPPORTS_URL, RAPPORTS_CLE)) {
            String variable = nomVariable(cle);
            if (estRenseigne(variables.get(variable))) {                                   // 2
                fusion.setProperty(cle, variables.get(variable).trim());
            }
            if (estRenseigne(parametres.getProperty(cle))) {                               // 1
                fusion.setProperty(cle, parametres.getProperty(cle).trim());
            }
        }

        if (!estRenseigne(fusion.getProperty(RAPPORTS_CLE))) {
            throw new ConfigurationException("la clé secrète est absente : définissez la variable d'environnement "
                    + nomVariable(RAPPORTS_CLE) + " (ou le paramètre -D" + RAPPORTS_CLE + ").");
        }
        return new Configuration(environnement, fusion);
    }

    /** taskflow.donnees -> TASKFLOW_DONNEES, rapports.cle -> RAPPORTS_CLE */
    public static String nomVariable(String cle) {
        return cle.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static String choisirEnvironnement(Map<String, String> variables) {
        String valeur = variables.get(VARIABLE_ENVIRONNEMENT);
        if (!estRenseigne(valeur)) {
            return ENVIRONNEMENT_PAR_DEFAUT;
        }
        String environnement = valeur.trim().toLowerCase(Locale.ROOT);
        if (!ENVIRONNEMENTS.contains(environnement)) {
            throw new ConfigurationException("environnement inconnu : " + VARIABLE_ENVIRONNEMENT + "=" + valeur
                    + " (valeurs possibles : " + String.join(", ", ENVIRONNEMENTS) + ").");
        }
        return environnement;
    }

    private static Properties lireFichier(String nom, boolean obligatoire) {
        Properties proprietes = new Properties();
        try (InputStream flux = Configuration.class.getResourceAsStream("/" + nom)) {
            if (flux == null) {
                if (obligatoire) {
                    throw new ConfigurationException("fichier de configuration introuvable : " + nom + ".");
                }
                return proprietes;
            }
            proprietes.load(new InputStreamReader(flux, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ConfigurationException("lecture impossible du fichier " + nom + " : " + e.getMessage());
        }
        return proprietes;
    }

    private static boolean estRenseigne(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    // ----- Accès aux valeurs -----

    public String getEnvironnement() {
        return environnement;
    }

    public Path getDonnees() {
        return Path.of(valeurs.getProperty(DONNEES));
    }

    public Path getExports() {
        return Path.of(valeurs.getProperty(EXPORTS));
    }

    public String getRapportsUrl() {
        return valeurs.getProperty(RAPPORTS_URL);
    }

    public String getRapportsCle() {
        return valeurs.getProperty(RAPPORTS_CLE);
    }

    /** Clé à afficher : 4 premiers caractères + « **** ». Ne jamais afficher getRapportsCle(). */
    public String getRapportsCleMasquee() {
        String cle = getRapportsCle();
        String debut = cle.length() <= CARACTERES_VISIBLES ? "" : cle.substring(0, CARACTERES_VISIBLES);
        return debut + "****";
    }
}