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

# --- Comment compiler et lancer TaskFlow (à adapter après le passage à Maven) ---
compiler() {
    rm -rf out
    javac -encoding UTF-8 -d out $(find src -name '*.java')
}
lancer() {
    java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out taskflow.Main "$@"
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

TMP="verification/tmp"
FICHIER="$TMP/taches.txt"

echo "Compilation..."
compiler || { echo "ÉCHEC de la compilation"; exit 1; }

echecs=0
total=0
for scenario in verification/scenarios/*.txt; do
    nom=$(basename "$scenario" .txt)
    total=$((total + 1))

    # État de départ connu : dossier temporaire vide, plus éventuellement un fichier fourni
    rm -rf "$TMP"
    mkdir -p "$TMP"
    depart=$(donnees_de_depart "$nom")
    if [ -n "$depart" ]; then
        cp "$depart" "$FICHIER"
    fi

    sortie="$TMP/sortie.txt"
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

rm -rf "$TMP"

if [ "$MODE" = "comparer" ]; then
    echo
    if [ "$echecs" -eq 0 ]; then
        echo "Tous les scénarios sont identiques aux références ($total/$total)."
    else
        echo "$echecs scénario(s) différent(s) sur $total."
        exit 1
    fi
fi