package taskflow.config;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests de la configuration : choix de l'environnement, ordre de priorité,
 * arrêt immédiat (fail fast) et masquage de la clé.
 * Les variables d'environnement et les paramètres -D sont fournis par le test :
 * aucun test ne dépend de la machine qui l'exécute.
 */
@DisplayName("Configuration : environnements, priorités et clé secrète")
class ConfigurationTest {

    // Fausse clé, utilisée seulement par les tests (ce n'est pas un vrai secret)
    private static final String CLE_FACTICE = "abcd1234";

    private Properties aucunParametre;

    @BeforeEach
    void preparer() {
        aucunParametre = new Properties();
    }

    @Test
    @DisplayName("Sans APP_ENV, l'environnement dev est choisi avec les valeurs des fichiers")
    void sansAppEnvOnUtiliseDev() {
        // Arrange
        Map<String, String> variables = Map.of("RAPPORTS_CLE", CLE_FACTICE);

        // Act
        Configuration configuration = Configuration.charger(variables, aucunParametre);

        // Assert
        assertAll(
                () -> assertEquals("dev", configuration.getEnvironnement()),
                () -> assertEquals("http://localhost:8080/rapports", configuration.getRapportsUrl()),
                () -> assertEquals(Path.of("data", "taches.txt"), configuration.getDonnees()),
                () -> assertEquals(Path.of("exports"), configuration.getExports()));
    }

    @ParameterizedTest(name = "APP_ENV={0} -> {1}")
    @CsvSource({
            "dev,  http://localhost:8080/rapports",
            "test, https://rapports-test.taskflow.example/api",
            "prod, https://rapports.taskflow.example/api",
            "TEST, https://rapports-test.taskflow.example/api"
    })
    @DisplayName("Chaque environnement a sa propre URL de rapports")
    void chaqueEnvironnementASonUrl(String environnement, String urlAttendue) {
        // Arrange
        Map<String, String> variables = Map.of("APP_ENV", environnement, "RAPPORTS_CLE", CLE_FACTICE);

        // Act
        Configuration configuration = Configuration.charger(variables, aucunParametre);

        // Assert
        assertEquals(urlAttendue, configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Une variable d'environnement remplace la valeur du fichier")
    void variableRemplaceFichier() {
        // Arrange
        Map<String, String> variables = Map.of(
                "RAPPORTS_CLE", CLE_FACTICE,
                "RAPPORTS_URL", "http://depuis-variable",
                "TASKFLOW_DONNEES", "/donnees/taches.txt");

        // Act
        Configuration configuration = Configuration.charger(variables, aucunParametre);

        // Assert
        assertAll(
                () -> assertEquals("http://depuis-variable", configuration.getRapportsUrl()),
                () -> assertEquals(Path.of("/donnees/taches.txt"), configuration.getDonnees()));
    }

    @Test
    @DisplayName("Un paramètre -D l'emporte sur la variable d'environnement")
    void parametreRemplaceVariable() {
        // Arrange
        Map<String, String> variables = Map.of(
                "RAPPORTS_CLE", CLE_FACTICE,
                "RAPPORTS_URL", "http://depuis-variable");
        Properties parametres = new Properties();
        parametres.setProperty("rapports.url", "http://depuis-parametre");

        // Act
        Configuration configuration = Configuration.charger(variables, parametres);

        // Assert
        assertEquals("http://depuis-parametre", configuration.getRapportsUrl());
    }

    @Test
    @DisplayName("Sans clé secrète, le démarrage est refusé avec un message qui nomme RAPPORTS_CLE")
    void cleAbsenteRefusee() {
        // Arrange
        Map<String, String> variables = Map.of();

        // Act
        ConfigurationException erreur = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variables, aucunParametre));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Une clé secrète composée seulement d'espaces est refusée")
    void cleVideRefusee() {
        // Arrange
        Map<String, String> variables = Map.of("RAPPORTS_CLE", "   ");

        // Act + Assert
        assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variables, aucunParametre));
    }

    @Test
    @DisplayName("Un APP_ENV inconnu est refusé avec un message qui nomme APP_ENV")
    void environnementInconnuRefuse() {
        // Arrange
        Map<String, String> variables = Map.of("APP_ENV", "qa", "RAPPORTS_CLE", CLE_FACTICE);

        // Act
        ConfigurationException erreur = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variables, aucunParametre));

        // Assert
        assertTrue(erreur.getMessage().contains("APP_ENV=qa"));
    }

    @Test
    @DisplayName("La clé affichée ne montre que ses 4 premiers caractères")
    void cleMasquee() {
        // Arrange
        Map<String, String> variables = Map.of("RAPPORTS_CLE", CLE_FACTICE);

        // Act
        String affichee = Configuration.charger(variables, aucunParametre).getRapportsCleMasquee();

        // Assert
        assertAll(
                () -> assertEquals("abcd****", affichee),
                () -> assertFalse(affichee.contains("1234")));
    }

    @Test
    @DisplayName("Une clé de 4 caractères ou moins est entièrement masquée")
    void cleCourteEntierementMasquee() {
        // Arrange
        Map<String, String> variables = Map.of("RAPPORTS_CLE", "ab");

        // Act
        String affichee = Configuration.charger(variables, aucunParametre).getRapportsCleMasquee();

        // Assert
        assertEquals("****", affichee);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "taskflow.donnees, TASKFLOW_DONNEES",
            "taskflow.exports, TASKFLOW_EXPORTS",
            "rapports.url,     RAPPORTS_URL",
            "rapports.cle,     RAPPORTS_CLE"
    })
    @DisplayName("Chaque clé a sa variable d'environnement (majuscules, points remplacés par _)")
    void nomDeLaVariable(String cle, String variableAttendue) {
        // Act + Assert
        assertEquals(variableAttendue, Configuration.nomVariable(cle));
    }
}