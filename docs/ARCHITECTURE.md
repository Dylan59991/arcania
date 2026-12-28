# Arcania V2 — architecture et reprise

## Inventaire vérifié

Au commit 3fe1a70, unique branche distante main, README.md seul. Aucun code, Wrapper, descripteur Forge, identifiant, package, configuration, économie, onglet créatif, HUD, sauvegarde, réseau, interface implémentée ni ressource. Aucun fichier existant à modifier à ce stade. Le titre du dépôt ne prouve pas le Mod ID. Ne pas initialiser un autre projet sans accord du propriétaire (règle 2). La référence est analysée dans [la fiche UI](ui/DESIGN_RULES.md).

Les outils dans tools/battlepass sont indépendants de Forge. Catalog produit les données candidates. Rotation calcule des fenêtres temporelles et effectue des tirages pondérés. SeasonStudy exécute des assertions et une étude d'XP. Aucun lien au jeu pour l'instant.

## Plan d'intégration et critères de sortie

| Phase | Travaux et preuve requise | État |
|---|---|---|
| 1 | Inventorier Git, instructions, références, dépendances, conflits et permissions. Vérifier la base choisie et archiver le fichier image original. | Analyse et règles écrites, base à confirmer |
| 2 | Partir de la base approuvée. Séparer api, server, client, data, config, network et event dans battlepass. Stockage versionné par UUID, migrations testées sur copie, synchronisation minimale, rejet des requêtes invalides. Démarrer client et serveur dédié. | En attente |
| 3 | season, progression, prestige, archive, statistics. Calendrier serveur, courbe paramétrable, palier 100, bascule idempotente et archives. Tester les bornes, redémarrages et soldes. | Calcul préliminaire hors jeu |
| 4 | reward, premium. Définir les 200 cases, prix et gains en jeu, confirmer, débiter une fois, ouvrir rétroactivement et distribuer. Valider inventaire plein, rejeu et interruption. | À réaliser |
| 5 | Créer fonds, cadres, boutons, textures, icônes et effets PNG séparés. Contrôler alpha, proportions et conformité au visuel. | Mesures uniquement |
| 6 | client/screen, widget, renderer, tooltip et animation. Brancher XP, onglets, grille, aperçu, contrôles et touche. Comparer les captures par résolution. | À réaliser |
| 7 | Registres, objets utilisables, équipement, cosmétiques et rendu 3D. Tester chaque objet, l'équipement complet et la visibilité distante. | À réaliser |
| 8A | mission/registry, definition, objective, handler, validation, security. Index, chargement atomique, événements réels, persistance et tests de chaque gestionnaire. | Modèle éditorial seul |
| 8B | Intégrer le catalogue dans le vrai namespace. Valider les 2 500 missions contre registres, traductions, progression, icônes et faisabilité. | Données candidates contrôlées partiellement |
| 8C | selection, rotation, history, progression. Brancher éligibilité réelle, tirage persistant, expiration, file d'attente et anti-répétition. | Tirage et fenêtres hors jeu |
| 8D | tracking et interface des quatre catégories. Filtres, décompte, suivi, notifications, récupération et remplacement optionnel. Vérifier qu'aucune donnée non attribuée ne fuit. | À réaliser |
| 8E | Saison, Prestige, Archives, Statistiques, Aide et Paramètres, commandes et permissions. Tester chaque entrée. | À réaliser |
| 8F | Ajuster XP, variété et difficulté selon profils réels. Tester abus, charge et plusieurs saisons. | Simulation initiale |
| 9 | Finaliser transitions, animations, sons, lumières et particules. Mesurer leur coût et tester les options. | À réaliser |
| 10 | Exécuter [la matrice](TESTING.md), recueillir les preuves, compiler, publier, vérifier le téléchargement et fournir rapport et dix idées. | Non livrable |

**Point de reprise** — Obtenir soit les sources Forge officielles, soit l'accord d'initialiser Forge 1.20.1 avec Java 17, Gradle Wrapper, Mod ID et package confirmés. Relire le dépôt et comparer l'état distant avant tout ajout. Conserver les données et tests actuels. Aucune phase complète revendiquée. Actualiser le suivi après chaque étape avec les résultats effectifs.
