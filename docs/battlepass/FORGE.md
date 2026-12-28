# Arcania 0.1.0 — socle Forge en développement

Accord du propriétaire pour initialiser la base vide à partir du MDK officiel Forge 1.20.1-47.4.32, package fr.arcania, Mod ID arcania. Aucun système jouable antérieur à migrer. Cette note actualise l'inventaire historique du commit f63b627.

## Reproduire

Depuis la racine avec un JDK 17 et JAVA_HOME correspondant, exécuter :

```sh
bash tools/battlepass/check.sh
./gradlew -PgameTests runGameTestServer
./gradlew clean build
```

Sous Windows utiliser gradlew.bat. Le Wrapper Gradle 9.8.2 vérifie le SHA-256 de sa distribution. ForgeGradle 7.0.42 utilise le résolveur Foojay du MDK pour les outils de préparation (dont Java 25 et 8). Les sources, tests et configurations de lancement du jeu ciblent Java 17. Le premier lancement demande Internet, du temps et plusieurs Go de cache. Le dossier run reste local. Lancer le client de développement avec `./gradlew runClient`. Tester le serveur dédié avec `./gradlew runServer` dans un environnement dont le responsable a accepté les conditions de Minecraft.

Utiliser le seul JAR remappé dans build/libs. Ne pas distribuer le fichier intermédiaire de build/intermediates. Ne jamais fabriquer une livraison avec -PgameTests. Les fixtures de test sont isolées dans src/gametest.

## Contrat effectivement implémenté

- Arcania enregistre les écouteurs communs, sans importer de classe graphique côté serveur.
- PassData conserve l'origine UTC du monde dans l'Overworld. Un profil de schéma 1 par joueur est sérialisé en octets UTF-8 dans Forge PlayerPersisted. Les définitions attribuées, délais, historique, compteurs, XP, solde et archives sont inclus. Un profil illisible est refusé à la connexion. Sauvegarder une copie des mondes avant les essais.
- La bibliothèque charge les quatre fichiers JSON de docs/battlepass/missions/data via processResources. Dans le JAR, les chemins sont data/arcania/battlepass/missions/*.json. Les ajouts par datapack suivent le même format de tableau sous un nom distinct. season.json contient les coûts des 100 paliers, les durées, quotas, prix, prestige et la taille de l'historique. Charger le datapack via Minecraft, puis exécuter /pass admin reload. Une bibliothèque invalide ne doit pas remplacer la précédente. Éviter les changements de calendrier en pleine saison, la migration reste à tester.
- Library filtre et pondère les tirages, Profile conserve les attributions et indexe les objectifs actifs. Les échéances sont recalculées au prochain accès serveur, sans gain rétroactif pour les fenêtres manquées. Les XP et pièces virtuelles gagnées sont créditées à la demande ou soldées avant expiration et archivage. Le taux préliminaire est une pièce par tranche entière de 100 XP, minimum une. Le code interne d'achat n'est pas exposé tant que la confirmation et les pistes de récompenses manquent.
- Gameplay reçoit les événements Forge. PlacementHistory mémorise les positions placées par joueur par section de chunk. Un nouvel usage du même emplacement ne recompte pas. Tester les faux positifs en rénovation et les déplacements par piston avant validation de cette protection.

## Commandes disponibles

| Commande | Fonction |
|---|---|
| /pass, /pass info | Résumé textuel personnel |
| /pass missions [daily, weekly, seasonal ou legendary] | Attributions, progression et action de récupération |
| /pass missions claim <id> | Crédit unique d'une attribution personnelle terminée |
| /pass admin reload | Relecture des données serveur |
| /pass admin mission count, list [page], validate, reload | Contrôle du catalogue, dix ID par page |
| /pass admin mission inspect, history ou debug <joueur> | Attributions, dix derniers ID ou diagnostic |
| /pass admin addxp, removexp, setlevel ou prestige <joueur> <nombre> | Action administrative sur un joueur connecté |
| /pass admin premium <joueur> <true ou false> | Définir le droit de la saison |

Les alternatives séparées par une virgule utilisent le même préfixe. Les commandes administratives exigent le niveau 2. Le chat permet de tester le serveur. Il ne valide aucune interface graphique.

## Essai client et limites de la préversion

Client de développement Forge 47.4.32 en solo, joueur local Dev, rendu logiciel OpenGL 4.5, 1 180 × 812, GUI Scale 2. Chargement du monde intégré, exécution de /pass info et des quatre filtres, contrôle des compteurs 5/7/10/3 et sauvegarde des dimensions à la fermeture. Captures F2 originales :

[Profil](../screenshots/battlepass/missions/info.png) · [Quotidiennes](../screenshots/battlepass/missions/daily.png) · [Hebdomadaires](../screenshots/battlepass/missions/weekly.png) · [Saisonnières](../screenshots/battlepass/missions/seasonal.png) · [Légendaires](../screenshots/battlepass/missions/legendary.png)

Les longues listes nécessitent de faire défiler le chat. Ce contrôle n'inclut ni les menus RPG ni l'accomplissement manuel des 2 500 missions. Les tests utilisent les classes de développement. Le JAR remappé doit encore être testé sur installation Forge autonome. Téléchargement des ressources client optionnelles omis pour le test local, icône de fenêtre indisponible, pas de périphérique audio OpenAL. La requête des clés publiques Mojang a échoué. Le serveur GameTest est distinct d'un serveur multijoueur authentifié.

Les événements d'enchantement et de préparation de potions reposent sur l'observation du menu ouvert. L'attribution en cas de plusieurs observateurs et la provenance exacte doivent être consolidées. L'historique de pose n'identifie pas tous les déplacements de blocs. La liste des biomes visités et les statistiques ne garantissent pas la disponibilité actuelle de toutes les ressources. Aucun inventaire physique n'est modifié par la récupération des missions. Ne pas utiliser cette préversion sur un monde de production.

## Publier une préversion validée

En cas de refus d'envoi direct des pièces jointes, le workflow manuel arcania-prerelease.yml réutilise un artefact du workflow Arcania après réussite sur push vers main. Exiger le SHA complet testé, le numéro du run correspondant, un tag inédit vX.Y.Z-alpha.N et des notes précisant les limites. Il contrôle COMMIT, SHA256SUMS, l'archive et le Mod ID, publie en préversion puis compare le fichier téléchargé à l'artefact. Il ne remplace ni le workflow de compilation ni la validation obligatoire d'une version finale.
