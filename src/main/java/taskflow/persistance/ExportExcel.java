package taskflow.persistance;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import taskflow.modele.Tache;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exporte la liste des tâches dans un classeur Excel (.xlsx) avec Apache POI (#62).
 * Une ligne d'en-tête, puis une ligne par tâche, une colonne par information.
 * Cette classe ne fait aucun affichage : c'est InterfaceConsole qui parle à l'utilisateur.
 */
public class ExportExcel {

    /** Nom du fichier proposé quand l'utilisateur appuie sur Entrée (documenté dans le README). */
    public static final String FICHIER_PAR_DEFAUT = "taches.xlsx";

    private static final String EXTENSION = ".xlsx";
    private static final String NOM_FEUILLE = "Tâches";
    private static final String[] EN_TETES = {"Identifiant", "Titre", "Priorité", "Échéance", "Statut"};

    private static final int COL_ID = 0;
    private static final int COL_TITRE = 1;
    private static final int COL_PRIORITE = 2;
    private static final int COL_ECHEANCE = 3;
    private static final int COL_STATUT = 4;

    /** Marge ajoutée après autoSizeColumn (en 1/256 de caractère) : le gras de l'en-tête est plus large. */
    private static final int MARGE_COLONNE = 2 * 256;

    /**
     * Écrit les tâches dans le fichier indiqué (remplacé s'il existe déjà).
     *
     * @return le nombre de tâches exportées
     * @throws IOException si le fichier ne peut pas être écrit
     */
    public int exporter(List<Tache> taches, Path fichier) throws IOException {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet(NOM_FEUILLE);

            ecrireEnTete(classeur, feuille);

            int numeroLigne = 1;
            for (Tache tache : taches) {
                ecrireTache(feuille.createRow(numeroLigne), tache);
                numeroLigne++;
            }

            for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
                feuille.autoSizeColumn(colonne);
                feuille.setColumnWidth(colonne, feuille.getColumnWidth(colonne) + MARGE_COLONNE);
            }

            // Le fichier n'est créé qu'une fois le classeur complet : pas de fichier à moitié écrit.
            try (OutputStream sortie = Files.newOutputStream(fichier)) {
                classeur.write(sortie);
            }
        }
        return taches.size();
    }

    /**
     * Ajoute l'extension .xlsx si l'utilisateur l'a oubliée
     * (sinon Windows ne sait pas ouvrir le fichier avec Excel).
     */
    public static String avecExtension(String nomFichier) {
        return nomFichier.toLowerCase().endsWith(EXTENSION) ? nomFichier : nomFichier + EXTENSION;
    }

    private void ecrireEnTete(Workbook classeur, Sheet feuille) {
        Font gras = classeur.createFont();
        gras.setBold(true);
        CellStyle styleEnTete = classeur.createCellStyle();
        styleEnTete.setFont(gras);

        Row ligne = feuille.createRow(0);
        for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
            Cell cellule = ligne.createCell(colonne);
            cellule.setCellValue(EN_TETES[colonne]);
            cellule.setCellStyle(styleEnTete);
        }
    }

    private void ecrireTache(Row ligne, Tache tache) {
        ligne.createCell(COL_ID).setCellValue(tache.getId());
        ligne.createCell(COL_TITRE).setCellValue(tache.getTitre());
        ligne.createCell(COL_PRIORITE).setCellValue(tache.getPriorite().getLibelle());
        if (tache.aUneEcheance()) {
            ligne.createCell(COL_ECHEANCE).setCellValue(tache.getEcheance().toString());
        }
        // Sans échéance : on ne crée pas la cellule, elle reste vide dans Excel (critère de #62).
        ligne.createCell(COL_STATUT).setCellValue(tache.getStatut().getLibelle());
    }
}