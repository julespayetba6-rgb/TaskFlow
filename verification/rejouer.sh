#!/usr/bin/env bash
# Rejoue tous les scénarios de verification/scenarios/ et compare leur sortie
# aux références de verification/references/.
#
# Utilisation (depuis n'importe quel dossier, dans Git Bash) :
#   bash verification/rejouer.sh                 -> compare avec les références
#   bash verification/rejouer.sh --references    -> (re)crée les références
#
# Les références ne doivent être créées qu'une seule fois, avec la version v1.0.0.

set -u
cd "$(dirname "$0")/.." || exit 1   # se placer à la racine du projet

# --- Configuration (MP3) : la clé secrète vient du fichier .env (jamais versionné) ---
if [ -f .env ]; then
    set -a; . <(tr -d '\r' < .env); set +a
fi
if [ -z "${RAPPORTS_CLE:-}" ]; then
    echo "RAPPORTS_CLE n'est pas définie : copiez .env.example en .env et mettez-y une clé de test."
    exit 1
fi

# --- Comment compiler et lancer TaskFlow (à adapter après le passage à Maven) ---
compiler() {
    ./mvnw -q clean package || return 1
    # Liste des bibliothèques (Logback, SLF4J…) téléchargées par Maven
    ./mvnw -q org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath \
        -Dmdep.outputFile=target/classpath.txt
}
lancer() {
    # Séparateur de chemins : « ; » sous Windows (Git Bash), « : » sous Mac/Linux
    case "$(uname -s)" in
        MINGW*|MSYS*|CYGWIN*) SEP=";" ;;
        *)                    SEP=":" ;;
    esac
    java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 \
        -cp "target/classes${SEP}$(cat target/classpath.txt)" taskflow.Main "$@"
}

# --- Fichier de données de départ pour chaque scénario (vide = fichier absent) ---
donnees_de_depart() {
    case "$1" in
        07-rechargement)     echo "verification/donnees/taches-v1.txt" ;;
        09-fichier-mal-forme) echo "verification/donnees/taches-mal-forme.txt" ;;
        *)                   echo "" ;;
    esac
}

MODE="comparer"
if [ "${1:-}" = "--references" ]; then MODE="references"; fi

# Attention : ne pas l'appeler TMP, c'est la variable système du dossier temporaire
# (Java s'en sert pour @TempDir pendant les tests).
DOSSIER_TMP="verification/tmp"
FICHIER="$DOSSIER_TMP/taches.txt"

echo "Compilation..."
compiler || { echo "ÉCHEC de la compilation"; exit 1; }

echecs=0
total=0
for scenario in verification/scenarios/*.txt; do
    nom=$(basename "$scenario" .txt)
    total=$((total + 1))

    # État de départ connu : dossier temporaire vide, plus éventuellement un fichier fourni
    rm -rf "$DOSSIER_TMP"
    mkdir -p "$DOSSIER_TMP"
    depart=$(donnees_de_depart "$nom")
    if [ -n "$depart" ]; then
        cp "$depart" "$FICHIER"
    fi

    sortie="$DOSSIER_TMP/sortie.txt"
    lancer "$FICHIER" < "$scenario" > "$sortie" 2>&1

    if [ "$MODE" = "references" ]; then
        cp "$sortie" "verification/references/$nom.txt"
        echo "Référence créée : $nom"
        # Le fichier sauvegardé par le scénario 06 sert de « fichier de la version 1.0.0 »
        if [ "$nom" = "06-sauvegarde" ]; then
            cp "$FICHIER" "verification/donnees/taches-v1.txt"
            echo "  -> verification/donnees/taches-v1.txt créé"
        fi
    else
        if diff --strip-trailing-cr "verification/references/$nom.txt" "$sortie"; then
            echo "OK         $nom"
        else
            echo "DIFFÉRENT  $nom   (voir les lignes ci-dessus)"
            echecs=$((echecs + 1))
        fi
    fi
done

rm -rf "$DOSSIER_TMP"

if [ "$MODE" = "comparer" ]; then
    echo
    if [ "$echecs" -eq 0 ]; then
        echo "Tous les scénarios sont identiques aux références ($total/$total)."
    else
        echo "$echecs scénario(s) différent(s) sur $total."
        exit 1
    fi
fi