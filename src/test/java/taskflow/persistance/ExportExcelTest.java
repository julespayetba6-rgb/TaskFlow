package taskflow.persistance;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import taskflow.modele.Priorite;
import taskflow.modele.Statut;
import taskflow.modele.Tache;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ExportExcel : export de la liste des tâches dans un classeur .xlsx")
class ExportExcelTest {

    /** Colonne « Échéance » dans le classeur (0 = Identifiant). */
    private static final int COL_ECHEANCE = 3;

    /** Dossier temporaire créé par JUnit avant chaque test et supprimé après. */
    @TempDir
    Path dossier;

    private Path fichier;
    private ExportExcel export;

    @BeforeEach
    void preparer() {
        fichier = dossier.resolve("taches.xlsx");
        export = new ExportExcel();
    }

    /** Relit le fichier exporté avec POI et renvoie sa première feuille. */
    private Sheet relireFeuille(Workbook classeur) {
        return classeur.getSheetAt(0);
    }

    // ----- En-têtes -----

    @Test
    @DisplayName("La première ligne contient les cinq en-têtes dans l'ordre")
    void premiereLigneContientLesEnTetes() throws IOException {
        // Arrange
        List<Tache> taches = List.of(
                new Tache(1, "Préparer le rapport", Priorite.ELEVEE, LocalDate.of(2026, 12, 15), Statut.A_FAIRE));

        // Act
        export.exporter(taches, fichier);

        // Assert
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            Row enTete = relireFeuille(classeur).getRow(0);
            assertAll("en-têtes",
                    () -> assertEquals("Identifiant", enTete.getCell(0).getStringCellValue()),
                    () -> assertEquals("Titre", enTete.getCell(1).getStringCellValue()),
                    () -> assertEquals("Priorité", enTete.getCell(2).getStringCellValue()),
                    () -> assertEquals("Échéance", enTete.getCell(3).getStringCellValue()),
                    () -> assertEquals("Statut", enTete.getCell(4).getStringCellValue()));
        }
    }

    // ----- Nombre de lignes -----

    @Test
    @DisplayName("Le classeur a une ligne d'en-tête plus une ligne par tâche")
    void uneLigneParTache() throws IOException {
        // Arrange
        List<Tache> taches = List.of(
                new Tache(1, "Préparer le rapport", Priorite.ELEVEE, LocalDate.of(2026, 12, 15), Statut.A_FAIRE),
                new Tache(2, "Appeler le client", Priorite.BASSE, null, Statut.TERMINEE),
                new Tache(3, "Réserver la salle", Priorite.NORMALE, LocalDate.of(2027, 1, 10), Statut.A_FAIRE));

        // Act
        int nombreExporte = export.exporter(taches, fichier);

        // Assert
        assertEquals(3, nombreExporte);
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            // getLastRowNum() commence à 0 : en-tête (0) + 3 tâches => dernière ligne = 3
            assertEquals(3, relireFeuille(classeur).getLastRowNum());
        }
    }

    @Test
    @DisplayName("Une liste vide donne un classeur avec seulement la ligne d'en-tête")
    void listeVideDonneSeulementEnTete() throws IOException {
        // Arrange
        List<Tache> taches = List.of();

        // Act
        int nombreExporte = export.exporter(taches, fichier);

        // Assert
        assertEquals(0, nombreExporte);
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            Sheet feuille = relireFeuille(classeur);
            assertNotNull(feuille.getRow(0));
            assertEquals(0, feuille.getLastRowNum());
        }
    }

    // ----- Contenu d'une ligne et cellule vide sans échéance -----

    @Test
    @DisplayName("Une tâche est écrite avec ses libellés en français")
    void tacheEcriteAvecSesLibelles() throws IOException {
        // Arrange
        List<Tache> taches = List.of(
                new Tache(7, "Préparer le rapport", Priorite.ELEVEE, LocalDate.of(2026, 12, 15), Statut.A_FAIRE));

        // Act
        export.exporter(taches, fichier);

        // Assert
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            Row ligne = relireFeuille(classeur).getRow(1);
            assertAll("ligne de la tâche",
                    () -> assertEquals(7, (int) ligne.getCell(0).getNumericCellValue()),
                    () -> assertEquals("Préparer le rapport", ligne.getCell(1).getStringCellValue()),
                    () -> assertEquals("Élevée", ligne.getCell(2).getStringCellValue()),
                    () -> assertEquals("2026-12-15", ligne.getCell(3).getStringCellValue()),
                    () -> assertEquals("À faire", ligne.getCell(4).getStringCellValue()));
        }
    }

    @Test
    @DisplayName("Une tâche sans échéance laisse la cellule Échéance vide")
    void sansEcheanceCelluleVide() throws IOException {
        // Arrange
        List<Tache> taches = List.of(
                new Tache(2, "Appeler le client", Priorite.BASSE, null, Statut.TERMINEE));

        // Act
        export.exporter(taches, fichier);

        // Assert
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            Row ligne = relireFeuille(classeur).getRow(1);
            assertNull(ligne.getCell(COL_ECHEANCE), "la cellule Échéance doit rester vide");
            assertEquals("Terminée", ligne.getCell(4).getStringCellValue());
        }
    }

    // ----- Fichier existant -----

    @Test
    @DisplayName("Un fichier existant est remplacé par le nouvel export")
    void fichierExistantRemplace() throws IOException {
        // Arrange
        Files.writeString(fichier, "ancien contenu");
        List<Tache> taches = List.of(
                new Tache(1, "Préparer le rapport", Priorite.NORMALE, null, Statut.A_FAIRE));

        // Act
        export.exporter(taches, fichier);

        // Assert
        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {
            assertEquals("Préparer le rapport", relireFeuille(classeur).getRow(1).getCell(1).getStringCellValue());
        }
    }

    // ----- Ajout de l'extension .xlsx -----

    @ParameterizedTest(name = "« {0} » devient « {1} »")
    @CsvSource({
            "taches,           taches.xlsx",
            "taches.xlsx,      taches.xlsx",
            "TACHES.XLSX,      TACHES.XLSX",
            "rapport.txt,      rapport.txt.xlsx"
    })
    @DisplayName("L'extension .xlsx est ajoutée seulement si elle manque")
    void extensionAjouteeSiAbsente(String nomSaisi, String nomAttendu) {
        // Arrange : le nom saisi vient de @CsvSource

        // Act
        String resultat = ExportExcel.avecExtension(nomSaisi);

        // Assert
        assertEquals(nomAttendu, resultat);
    }
}
