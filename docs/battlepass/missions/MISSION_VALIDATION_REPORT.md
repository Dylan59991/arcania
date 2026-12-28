# Rapport V2 — partiel, hors jeu

JDK Temurin 17.0.21.1. Compilation stricte des outils et reproduction des exports réussies. 2 500 définitions candidates (1 200 / 700 / 500 / 100), 2 500 conformes aux contrôles statiques exécutés, 0 rejetée après correction d'une collision entre chasse normale et nocturne. Aucune mission validée en jeu. Le nombre de missions réellement impossibles reste inconnu.

Les contrôles couvrent lecture JSON, catégories, fenêtres, noms et descriptions français non vides, quantités, modes, bornes XP, poids, icônes et cibles comparées à l'index externe 1.20.1. Unicité des ID et ensembles de couples événement/cible indépendamment de l'ordre, des noms et des quantités. Ne garantit pas la diversité ressentie ni l'obtention effective.

Fenêtres testées à 180 dates par catégorie et juste avant expiration. Repli sous contrainte, absence de doublons actifs et de répétition immédiate dans le profil ouvert, 25 places et graines individuelles vérifiés. Poids 5 contre 2 sur 10 000 tirages, 7 145 choix du plus lourd. Voir [étude](MISSION_BALANCING.md).

| Saisons individuelles séquentielles | Temps observé sur une exécution |
|---:|---:|
| 1 | 72,2 ms |
| 10 | 757,2 ms |
| 50 | 1 534,7 ms |
| 100 | 2 214,8 ms |

Les lots partagent leurs premières graines. Mesure ponctuelle de calcul Java, sans concurrence, monde, IO serveur ou réseau. Aucune capacité multijoueur démontrée. Non exécutés : intégration Forge, détection réelle, sauvegarde, traductions de jeu, distribution anti-duplication, progression individuelle en jeu, performances serveur, client et captures. Aucune acceptation finale.

## Contrôle complémentaire de la base Forge 0.1.0

Le statut d'intégration initial est remplacé par les résultats suivants. Les 2 500 entrées sont dans le JAR, réparties en quatre tableaux JSON. Le test Java PassChecks relit les données et soumet les quantités requises aux 2 500 attributions en mémoire. Il teste aussi ordre, expiration, XP, seuils, changement de saison, achat interne, prérequis et répétition de demande.

Deux tests obligatoires réussis sur le serveur de test Forge 47.4.32, dans un monde de développement :

1. Chargement du catalogue contre les registres Minecraft, 25 attributions sur un profil de test, relecture NBT, capacité de chunk et injection d'un événement de fabrication de quatre torches.
2. Permissions Brigadier 0 et 2, refus d'une position déjà marquée après sérialisation, refus d'une remise anticipée puis d'une deuxième remise après relecture NBT.

Ce sont des scénarios automatiques avec joueur construit par le test. Aucune preuve d'une partie complète pour chaque mission, de sauvegarde sur coupure brutale, de sécurité absolue, de 100 utilisateurs simultanés ou de connexion authentifiée. L'accès aux clés de session Mojang a échoué dans l'environnement de test. L'authentification n'a pas été désactivée pour contourner ce problème.
