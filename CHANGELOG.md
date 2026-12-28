# Arcania

## Non publié — cahier des charges V2

- Règles permanentes des contributeurs et agents, analyse de la référence et suivi des phases.
- Workflow de contrôle et de livraison conditionnelle. Base Gradle/Forge absente du dépôt initial.
- Outils Java 17 hors jeu, catalogue candidat de 2 500 missions, contrôles statiques, tirage pondéré et simulation de progression.
- Aucun mod compilé, aucune version jouable, aucune interface approuvée ni publication de JAR.

## 0.1.0 — socle technique en préversion

- Initialisation autorisée avec le MDK Forge 47.4.32 pour Minecraft 1.20.1, Java 17 et Gradle Wrapper.
- Chargement des 2 500 définitions de missions en jeu, rotations et progression individuelles, calendrier du monde, profil NBT, événements de jeu et commandes textuelles.
- Tests Java et deux scénarios GameTest Forge. Correction de l'instanciation du générateur aléatoire sous ModLauncher et contrôle du verdict effectif du serveur GameTest.
- Ne constitue pas la livraison complète du Pass. État et limites dans docs/battlepass/FORGE.md et docs/ARCHITECTURE.md.
- Publication des préversions depuis un artefact GitHub Actions contrôlé, avec comparaison du JAR téléchargé.
