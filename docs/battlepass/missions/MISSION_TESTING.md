# Procédure de contrôle

Depuis la racine, JDK 17 dans PATH et Python 3 standard, exécuter `bash tools/battlepass/check.sh`. Le script compile les outils strictement, recrée les huit exports dans un répertoire temporaire, compare chaque octet, lit les JSON et exécute les assertions et simulations. Pour comparer également les identifiants de cibles et icônes à l'[index 1.20.1](https://raw.githubusercontent.com/misode/mcmeta/1.20.1-summary/registries/data.json), passer le chemin local du fichier comme premier argument. Le contrôle CI sans ce fichier n'effectue pas cette comparaison.

Avant livraison :

1. Valider chaque définition dans les registres Forge réels, ressources, langues, icônes, poids, plages, objectifs, quantités, récompenses, systèmes, prérequis et faisabilité (notamment monde, mode et temps restant). Repérer les variantes artificielles et combinaisons peu intéressantes par revue de gameplay.
2. Tester tous les gestionnaires, conditions, ordre des étapes, délais, combinaisons, légendaires et découverte secrète. Vérifier les sources illégitimes et chaque scénario de [sécurité](MISSION_SECURITY.md).
3. Simuler plusieurs saisons successives par profil avec historique persistant, calendriers modifiés, périodes hors ligne, redémarrages et rechargements invalides. Vérifier diversité, quotas, remplacements, statistiques, archives et file de récupération.
4. Capturer les paquets et l'écran pour vérifier la limite de 25 et l'absence de missions non attribuées. Tester suivi et notifications. Comparer temps serveur, allocations, charge réseau, sauvegardes et latence pour 1, 10, 50, 100 joueurs sur serveur dédié. Distinguer simulations séquentielles et charge simultanée.
5. Appliquer [la matrice générale](../../TESTING.md). Inscrire les preuves dans le [rapport](MISSION_VALIDATION_REPORT.md).
