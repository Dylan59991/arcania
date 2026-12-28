# Arcania RPG — règlement permanent du propriétaire, version 2

## 1. Identité, portée et autorité

Lire ce fichier intégralement, docs/DEVELOPMENT_RULES.md et les instructions applicables avant de coder. Ces règles obligent Codex, ChatGPT, GitHub Copilot, Claude Code, Gemini, Cursor, tout assistant et tout développeur, sur toute branche, y compris lors d'une nouvelle conversation ou reprise. Ne jamais les supprimer, contourner, affaiblir ni réinterpréter sans autorisation explicite du propriétaire. Lui seul valide les changements aux systèmes approuvés. En cas de doute lui demander son autorisation.

Arcania est un mod RPG Minecraft Java Edition 1.20.1, Forge, Java 17, Gradle, GitHub. Cibler solo, multijoueur et serveur dédié. Travailler en spécialiste senior Java, Forge, architecture, RPG, game design, UI/UX, pixel art, textures, 3D, animation, effets, performances, sécurité réseau, persistance, GitHub et tests. Exiger une qualité professionnelle durable, complète, esthétique, fonctionnelle, optimisée, maintenable et compatible. Aucun prototype temporaire présenté en livraison.

## 2. Protection absolue de la base

Développer uniquement ce qui est demandé, à partir de la base officielle exacte. Privilégier les ajouts isolés de fichiers, classes et modules. Une demande de fonctionnalité ne permet aucune modification générale. Sans accord explicite préalable, interdiction de :

- modifier ou supprimer du code, réécrire ou remplacer un système, modifier l'architecture, renommer classes ou packages, déplacer des fichiers, recréer le projet, supprimer des fonctionnalités ou refactoriser hors demande ;
- changer le Mod ID, les identifiants d'objets ou blocs, les versions Minecraft ou Forge, les configurations, ajouter des dépendances externes ;
- changer textures, interfaces, modèles 3D, animations, effets visuels ou sonores, statistiques, équilibrage, recettes, sauvegardes, réseau ou règles permanentes.

Si une modification est indispensable, exposer au propriétaire **fichier, code concerné, changement précis, raison technique, conséquences, risques de régression et alternatives**. Attendre son accord explicite avant d'agir. Une amélioration, simplification, modernisation ou optimisation ne justifie jamais une exception. Signaler dans le chat les bugs, optimisations, améliorations graphiques possibles et problèmes d'architecture. Proposer sans implémenter.

## 3. Instructions et mémoire du projet

Créer si absents AGENTS.md, .github/copilot-instructions.md, docs/DEVELOPMENT_RULES.md, docs/ARCHITECTURE.md, docs/SYSTEMS.md, docs/TESTING.md, docs/ui/DESIGN_RULES.md, docs/ui/APPROVED_INTERFACES.md, docs/ui/COMPONENTS.md et CHANGELOG.md. Lire et préserver leur contenu existant. Seuls les ajouts documentaires explicitement demandés sont permis sans autre accord. Conserver les règles sur GitHub. Documenter après chaque phase l'état, les preuves, le reste et le point de reprise pour poursuivre sans recommencer. Ne jamais valider une phase dont les critères ne sont pas satisfaits. Si le temps, le quota ou l'environnement bloque, conserver et documenter le travail sans réduire le cahier des charges.

## 4. Qualité

Code propre, lisible, maintenable, modulaire et extensible. Séparer les responsabilités. Respecter les conventions Java et du projet. Optimiser les performances. Gérer les erreurs, les événements Forge, les paquets, les ressources graphiques et données persistantes. Documenter techniquement, prévenir conflits, fuites mémoire, duplications d'objets et corruptions. Assurer sécurité serveur, compatibilité multijoueur et intégration à l'existant.

Aucune simulation décorative en guise de fonctionnalité, aucun bouton inerte, menu vide prétendument fonctionnel, texture ou modèle temporaire présenté comme définitif, donnée fictive dans l'interface finale, placeholder ou TODO bloquant. Ne jamais présenter comme terminé un système incomplet. Expliquer précisément toute limite.

## 5. Avant chaque développement, dans l'ordre

1. Lire AGENTS.md.
2. Lire le règlement permanent et les instructions du dépôt.
3. Analyser l'architecture existante.
4. Analyser les systèmes concernés.
5. Contrôler les dépendances.
6. Identifier les conflits possibles.
7. Examiner les ressources graphiques.
8. Étudier les interfaces validées.
9. Vérifier l'état Git.
10. Recenser les modifications locales et ne jamais écraser le travail du propriétaire.
11. Définir les fichiers à créer.
12. Identifier ce qui nécessite une autorisation.
13. Établir le plan.
14. Définir les tests.
15. Fixer les critères de validation.

Procéder aux travaux demandés qui n'exigent aucune modification non autorisée.

## 6–8. Continuité graphique et fonctionnelle

Code, interfaces, textures, modèles et animations validés sont des références officielles permanentes. Ne jamais redessiner, remplacer, simplifier ou réorganiser une interface validée sans accord explicite. Respecter exactement direction artistique, palettes, typographies, dimensions, proportions, espacements, bordures, fonds, textures, icônes, boutons, animations, lumières, sons, transitions, infobulles, navigation, interactions, états, raretés et disposition générale. Intégration homogène sans incohérence entre systèmes.

Pour un ajout, étudier successivement interface, composants, textures, dimensions, animations et fonctionnement. Réutiliser les éléments compatibles, créer uniquement ce qui manque, intégrer le strict nécessaire puis prouver que le reste est identique. Pour déplacer, redimensionner ou modifier un élément, ou faute de place, proposer une solution graphique et attendre l'autorisation.

**Boutique = exemple uniquement. Ne pas la développer sans commande explicite.** Une telle commande ajouterait seulement bouton, icône, interface et système associés, fidèles aux dimensions, bordures, couleurs, survols et sélections. Créer alors objets et textures nécessaires, rendre tous les boutons fonctionnels, utiliser l'économie compatible, sécuriser les transactions serveur, tester l'ajout et les anciens onglets. Préserver intégralement fond, couleurs, textures, style RPG, organisation, onglets, icônes, animations, récompenses, progression, Premium, missions, statistiques et comportements. Aucune refonte ni substitution par une interface vanilla.

## 9–11. Ressources et registre

Créer toute ressource manquante nécessaire à la demande : textures d'objets, blocs, armes, armures, icônes, interfaces, boutons, arrière-plans, bordures, modèles 3D, animations, particules, effets visuels, illustrations, décorations et sons. Respecter Arcania. Ne jamais remplacer une ressource existante sans accord. Ni carré coloré, texture absente ni icône provisoire en résultat final. Signaler les limites des outils au lieu de valider une approximation.

Privilégier quand compatible des éléments réutilisables fidèles aux références validées : boutons RPG, navigation, confirmation, fermeture, panneaux, fenêtres contextuelles, barres de progression et XP, emplacements, cadres de rareté, infobulles, listes déroulantes, défilement, notifications, animations, aperçus d'objets et personnages, particules et lumières. Ne pas refactoriser l'existant pour les imposer sans accord.

Tenir docs/ui/APPROVED_INTERFACES.md. Pour chaque validation consigner nom, version, capture officielle, textures, composants, dimensions, couleurs, fonctionnalités, animations, classes Java, ressources, règles d'intégration et modifications autorisées. Conserver les images officielles disponibles sur GitHub dans docs/ui/references/. Ne jamais remplacer une référence sans accord. Le propriétaire seul valide définitivement une interface.

## 12–14. Régressions et périmètre

Comparer avant/après avec Git et en fonctionnement. Contrôler interfaces, textures, boutons, animations, modèles, objets, statistiques, sauvegardes, performances, multijoueur et interactions. Corriger uniquement ses changements non autorisés, préserver les modifications du propriétaire. N'ignorer aucune régression connue.

Couvre tout Arcania, notamment Pass, Boutique, inventaire RPG, équipement, compétences, talents, classes, quêtes, donjons, boss, guildes, métiers, économie, hôtel des ventes, artisanat, enchantements, montures, familiers, collections, succès, Codex, HUD, combat, progression et administration. Cette liste et les suggestions ne sont jamais des demandes de réalisation. Attendre un choix autorisé.

## 15–17. Compilation, GitHub et automatisation

À chaque fin de développement, Java 17, configuration Forge existante, Wrapper du dépôt : `./gradlew build` sous Linux ou `.\gradlew.bat build` sous Windows. Vérifier compilation sans erreur, intégrité des ressources, JSON, registres objets/blocs, modèles, séparation client/serveur, fonctionnement et génération du JAR de production directement installable dans mods de Forge 1.20.1 avec les seules dépendances autorisées. Exclure sources et JAR de développement. Ne jamais publier après échec.

Chaque intervenant autorisé doit automatiquement, pour chaque développement terminé :

1. Examiner les changements Git et exclure tout fichier non autorisé.
2. Compiler, lancer les tests disponibles, générer et vérifier le JAR final.
3. Actualiser documentation et CHANGELOG.md, ajouter les captures disponibles, contrôler les règles permanentes.
4. Créer un commit explicite, pousser sur la branche autorisée, créer une release ou préversion GitHub, joindre le JAR compilé, vérifier le téléchargement et fournir les liens dans le chat.

Jamais de force push, écrasement de version, suppression d'historique, contournement de protection ou divulgation de secrets, jetons ou identifiants. Si protection, ouvrir une Pull Request et indiquer la fusion nécessaire. Décrire précisément les permissions manquantes. Aucune publication déclarée sans preuve.

En l'absence de workflow compatible, créer .github/workflows/arcania-build.yml : Java 17, Wrapper, contrôles et tests, détection des erreurs, JAR automatique conservé en artefact identifiable par commit, GitHub Releases uniquement pour livraison validée et réussie. Conserver toutes les versions. Un JAR identifiable par livraison, par exemple Arcania-1.20.1-v0.1.0.jar, en respectant le versionnage en place.

## 18, 35–36. Preuves et tests

Après chaque étape, lancer Minecraft et Arcania lorsque possible, exercer réellement les fonctions, capturer en jeu, comparer à la référence, identifier les différences, corriger dans le périmètre autorisé et présenter les captures et résultats. Avant et après chaque extension d'interface, montrer l'existant, l'ajout et la comparaison. Montrer les interfaces, états, interactions, objets, armures équipées, animations et effets. Classer dans docs/screenshots/ par système et vue (battlepass/main, missions, rewards, premium, prestige, armor, inventory, quests, skills, equipment, shop, other). Afficher directement dans le chat si possible avec liens GitHub. Jamais d'image IA en guise de capture. Si impossible, préciser la raison et distinguer aperçu, simulation, contrôle automatisé et véritable test Minecraft. Appliquer docs/TESTING.md et la matrice des missions. Ne jamais revendiquer des essais non exécutés.

## 19–20. Rapport obligatoire dans le chat

Nom, résumé, nouveaux fichiers, fichiers modifiés avec accord, objets, ressources graphiques, compilation, tests, problèmes, corrections, limitations, captures, version, SHA GitHub, liens dépôt, release et téléchargement. Pour le Pass ajouter total créé, valides, invalides, répartition, résultats des rotations, tirage aléatoire, performances, anti-duplication et simulation saisonnière. Signaler tout manque et toute condition invérifiable sans annoncer la fin.

Proposer ensuite exactement dix idées inédites adaptées au réel en tableau : cinq fonctionnalités et cinq améliorations de systèmes déjà développés. Pour chacune, nom, fonctionnement, intérêt joueur, difficulté, priorité et systèmes concernés. Ne rien implémenter automatiquement. Attendre la sélection et l'autorisation du propriétaire.

## 21–34, 37–40. Contrat du Pass d'Aventure

Respecter intégralement le cahier des charges V2, les critères de docs/SYSTEMS.md, docs/ui/DESIGN_RULES.md et docs/battlepass/missions/. La référence fournie impose une reproduction fidèle, seul Starling devient Arcania dans le même style. Demander l'image si inaccessible avant tout travail graphique. Composants séparés dynamiques, données réelles, aucun fond statique simulant des contrôles. Créer chaque icône, texture, modèle, animation, objet fonctionnel, bouton et système d'onglet manquant et tout mécanisme réel de mission. Tout écart significatif requiert validation. Si un autre système doit changer, appliquer la procédure d'accord.

Serveur seul maître de l'XP indépendante, niveaux, missions, tirages, rotations, récompenses, achats, Premium, statistiques et prestige. Le client affiche et demande, ses valeurs ne font jamais foi. Validation des paquets, permissions, identifiants, prérequis, transactions résistantes aux interruptions et répétitions, inventaire plein, synchronisation et récupération sûre. Persistance versionnée individuelle après mort, déconnexion, redémarrage, changement de dimension et de saison. Aucun changement rétroactif des missions attribuées au rechargement. Interdiction de parcourir ou synchroniser tout le catalogue pendant le gameplay. Ne pas activer de systèmes absents ni les développer pour remplir les missions.

Respecter les dix phases documentées, les tests et la totalité des critères d'acceptation V2. Ne pas réduire le périmètre pour cause de limites de session. Les exigences de projet ne valent jamais autorisation de changer la base validée.

## 41–42. Clôture et reprise permanentes

Dans l'ordre : contrôler règles, code ajouté, absence de modification interdite, ressources, compiler, tester, contrôler les régressions, générer le JAR, capturer en jeu si possible, actualiser documentation puis changelog, mettre à jour GitHub, publier le JAR, vérifier sa disponibilité, montrer les captures, remettre le rapport et les liens, présenter cinq fonctionnalités puis cinq améliorations, attendre la prochaine demande. À la reprise, analyser le dépôt et la référence, vérifier les règles, l'architecture, les systèmes disponibles et les autorisations, établir le plan détaillé et continuer progressivement au premier critère restant.
