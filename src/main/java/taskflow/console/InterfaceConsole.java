package taskflow.console;
import taskflow.config.Configuration;
import taskflow.persistance.ExportExcel;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taskflow.modele.Priorite;
import taskflow.console.LecteurSaisies.AnnulationSaisie;
import taskflow.modele.Tache;
import taskflow.service.GestionnaireTaches;
import taskflow.service.ResumeTaches;
import java.io.IOException;

import taskflow.modele.Statut;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * La « salle » de TaskFlow : affiche le menu, lit les saisies
 * et transmet les demandes au GestionnaireTaches.
 * Seule cette classe utilise System.out et le clavier.
 */
public class InterfaceConsole {
    private static final Logger LOG = LoggerFactory.getLogger(InterfaceConsole.class);

    // Sous-menu « Gérer l'échéance »
    private static final int ACTION_DEFINIR = 1;
    private static final int ACTION_MODIFIER = 2;
    private static final int ACTION_RETIRER = 3;

    private final GestionnaireTaches gestionnaire;
    private final Configuration configuration;
    private final LecteurSaisies lecteur = new LecteurSaisies();

    public InterfaceConsole(GestionnaireTaches gestionnaire, Configuration configuration) {
        this.gestionnaire = gestionnaire;
        this.configuration = configuration;
    }

    /**
     * Boucle principale : affiche le menu jusqu'à ce que l'utilisateur quitte.
     */
    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            String choix = lecteur.lireLigne().trim();
            try {
                OptionMenu option = OptionMenu.depuisCode(choix);
                if (option == null) {
                    LOG.warn("Choix de menu invalide : {}", choix);
                    // Codes de 0 à N : N = nombre d'options - 1 (plus de chiffre écrit en dur)
                    System.out.println("Choix invalide : tapez un chiffre entre 0 et "
                            + (OptionMenu.values().length - 1) + ".");
                } else {
                    switch (option) {
                        case AJOUTER -> ajouterTache();
                        case AFFICHER -> afficherTaches();
                        case MARQUER_TERMINEE -> marquerTerminee();
                        case MODIFIER_PRIORITE -> modifierPriorite();
                        case GERER_ECHEANCE -> gererEcheance();
                        case SAUVEGARDER -> sauvegarder();
                        case EXPORTER -> exporterExcel();
                        case RESUME -> envoyerResume();
                        case QUITTER -> continuer = false;
                    }
                }
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                // Les « alarmes » du GestionnaireTaches arrivent ici
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Au revoir ! Fermeture de TaskFlow.");
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== TaskFlow =====");
        for (OptionMenu option : OptionMenu.values()) {
            System.out.println(option.getCode() + ". " + option.getLibelle());
        }
        System.out.print("Votre choix : ");
    }

    // ----- Une méthode par option du menu -----

    private void ajouterTache() {
        System.out.print("Titre de la tâche : ");
        String titre = lecteur.lireLigne();

        try {
            Priorite priorite = lecteur.lirePriorite();
            LocalDate echeance = lecteur.lireEcheance();

            Tache tache = gestionnaire.ajouterTache(titre, priorite, echeance);
            System.out.println("Tâche ajoutée avec l'identifiant " + tache.getId() + ".");
        } catch (AnnulationSaisie e) {
            System.out.println("Ajout annulé : aucune tâche n'a été créée.");
        }
    }

    private void afficherTaches() {
        var taches = gestionnaire.getTaches();
        if (taches.isEmpty()) {
            System.out.println("Aucune tâche pour le moment.");
            return;
        }

        System.out.println();
        System.out.println("----- Vos tâches -----");
        for (var tache : taches) {
            String statut = (tache.getStatut() == Statut.TERMINEE) ? "[x]" : "[ ]";
            String echeance = tache.getEcheance() != null ? tache.getEcheance().toString() : "aucune";
            System.out.printf("%s #%d %s | priorité : %s | échéance : %s%n",
                    statut, tache.getId(), tache.getTitre(), tache.getPriorite().getLibelle(), echeance);

        }
    }

    private void marquerTerminee() {

        if (gestionnaire.getTaches().isEmpty()) {
            System.out.println("Aucune tâche à marquer comme terminée.");
            return;
        }

        Integer id = lireIdentifiantMarquerTerminee();
        if (id == null) return;

        gestionnaire.marquerTerminee(id);
        System.out.println("La tâche #" + id + " est maintenant terminée.");
    }

    private Integer lireIdentifiantMarquerTerminee() {
        System.out.print("Identifiant de la tâche terminée [A = annuler] : ");
        String saisie = lecteur.lireLigne().trim();

        if (saisie.equalsIgnoreCase(LecteurSaisies.ANNULER)) {
            System.out.println("Opération annulée.");
            return null;
        }

        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : " + e.getMessage());
            return null;
        }
    }

    private Integer lireIdentifiantModifierPriorite() {
        System.out.print("Identifiant de la tâche [A = annuler] : ");
        String saisie = lecteur.lireLigne().trim();

        if (saisie.equalsIgnoreCase(LecteurSaisies.ANNULER)) {
            System.out.println("Opération annulée.");
            return null;
        }

        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : l'identifiant doit être un nombre entier.");
            return null;
        }
    }

    private void modifierPriorite() {
        if (gestionnaire.getTaches().isEmpty()) {
            System.out.println("Aucune tâche à modifier.");
            return;
        }

        Integer id = lireIdentifiantModifierPriorite();
        if (id == null) return;

        try {
            Priorite priorite = lecteur.lirePriorite();

            gestionnaire.changerPriorite(id, priorite);
            System.out.println("La priorité de la tâche #" + id + " est maintenant : "
                    + priorite.getLibelle() + ".");
        } catch (AnnulationSaisie e) {
            System.out.println("Opération annulée.");
        }
    }

    private void gererEcheance() {
        afficherSousMenuEcheance();

        try {
            int action = lireActionEcheance();

            // Vérification de l'action choisie
            if (action < ACTION_DEFINIR || action > ACTION_RETIRER) {
                System.out.println("Action invalide. Veuillez choisir entre "
                        + ACTION_DEFINIR + " et " + ACTION_RETIRER + ".");
                return;
            }

            int id = lireIdentifiantEcheance();

            if (action == ACTION_DEFINIR) {
                enregistrerEcheance(id, "Échéance enregistrée.");
            } else if (action == ACTION_MODIFIER) {
                enregistrerEcheance(id, "Échéance modifiée.");
            } else {
                retirerEcheance(id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Erreur : l'identifiant et l'action doivent être des nombres entiers.");
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : la date doit être au format AAAA-MM-JJ.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /** Affiche le titre et les 3 actions du sous-menu « Gérer l'échéance ». */
    private void afficherSousMenuEcheance() {
        System.out.println("----- Gestion des Échéances -----");
        System.out.println("Choisissez une action :");
        System.out.println(ACTION_DEFINIR + ". Définir une échéance pour une nouvelle tâche.");
        System.out.println(ACTION_MODIFIER + ". Modifier l'échéance d'une tâche existante.");
        System.out.println(ACTION_RETIRER + ". Retirer l'échéance d'une tâche existante.");
    }

    /**
     * Lit le numéro de l'action choisie dans le sous-menu.
     * @throws NumberFormatException si la saisie n'est pas un nombre entier
     */
    private int lireActionEcheance() {
        System.out.print("Votre choix : ");
        return Integer.parseInt(lecteur.lireLigne().trim());
    }

    /**
     * Lit l'identifiant de la tâche dont on gère l'échéance.
     * @throws NumberFormatException si la saisie n'est pas un nombre entier
     */
    private int lireIdentifiantEcheance() {
        System.out.print("Identifiant de la tâche : ");
        return Integer.parseInt(lecteur.lireLigne().trim());
    }

    /** Action 3 du sous-menu : retire l'échéance de la tâche. */
    private void retirerEcheance(int id) {
        gestionnaire.retirerEcheance(id);
        System.out.println("L'échéance de la tâche avec l'identifiant " + id + " a été retirée. Échéance actuelle : aucune.");
    }

    /**
     * Actions 1 et 2 du sous-menu : lit la date puis l'enregistre pour la tâche.
     * Définir et modifier font la même chose, seul le message de confirmation change.
     * @throws DateTimeParseException si la date n'est pas au format AAAA-MM-JJ
     */
    private void enregistrerEcheance(int id, String confirmation) {
        System.out.print("Échéance (AAAA-MM-JJ) : ");
        LocalDate echeance = LocalDate.parse(lecteur.lireLigne().trim());
        gestionnaire.definirEcheance(id, echeance);
        System.out.println(confirmation);
    }

    private void sauvegarder() {
        try {
            gestionnaire.sauvegarder();
            // Affiché seulement si la sauvegarde n'a pas échoué.
            int nombre = gestionnaire.getTaches().size();
            LOG.info("Sauvegarde réussie : {} tâche(s)", nombre);
            System.out.println("Sauvegarde réussie : " + nombre
                    + (nombre > 1 ? " tâches enregistrées." : " tâche enregistrée."));
        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde", e);
            System.out.println("Erreur : impossible d'écrire dans le fichier de données.");
            System.out.println("Les modifications n'ont pas été sauvegardées.");
        }
    }

    private void exporterExcel() {
        System.out.print("Nom du fichier Excel [Entrée = " + ExportExcel.FICHIER_PAR_DEFAUT + "] : ");
        String saisie = lecteur.lireLigne().trim();
        String nomFichier = saisie.isEmpty()
                ? ExportExcel.FICHIER_PAR_DEFAUT
                : ExportExcel.avecExtension(saisie);
        // Le dossier des exports vient de la configuration (taskflow.exports / TASKFLOW_EXPORTS)
        Path cible = configuration.getExports().resolve(nomFichier);

        try {
            Files.createDirectories(configuration.getExports());
            // Créé ici, et pas en attribut : POI n'est chargé que si l'utilisateur exporte.
            int nombre = new ExportExcel().exporter(gestionnaire.getTaches(), cible);
            LOG.info("Export Excel réussi : {} tâche(s) dans {}", nombre, cible);
            System.out.println("Export réussi : " + nombre
                    + (nombre > 1 ? " tâches exportées" : " tâche exportée")
                    + " dans " + cible + ".");
        } catch (IOException e) {
            LOG.error("Échec de l'export Excel vers {}", cible, e);
            System.out.println("Erreur : impossible d'exporter vers " + cible + ".");
        }
    }

    /**
     * Résumé des tâches envoyé au service de rapports (envoi simulé : aucun appel réseau).
     * On affiche l'adresse du service et la clé MASQUÉE, jamais la clé complète.
     */
    private void envoyerResume() {
        ResumeTaches resume = gestionnaire.resumer(LocalDate.now());

        System.out.println();
        System.out.println("----- Résumé des tâches -----");
        System.out.println(Statut.A_FAIRE.getLibelle() + " : " + resume.aFaire());
        System.out.println(Statut.TERMINEE.getLibelle() + " : " + resume.terminees());
        System.out.println("En retard : " + resume.enRetard());
        System.out.println("Service de rapports : " + configuration.getRapportsUrl());
        System.out.println("Clé d'accès : " + configuration.getRapportsCleMasquee());
        System.out.println("Envoi simulé : aucune donnée n'a été transmise.");
        LOG.info("Résumé envoyé (simulation) vers {} : {} à faire, {} terminée(s), {} en retard",
                configuration.getRapportsUrl(), resume.aFaire(), resume.terminees(), resume.enRetard());
    }

}