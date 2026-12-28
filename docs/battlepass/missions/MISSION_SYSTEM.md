# Missions du Pass — V2

## État actuel

Depuis la racine, avec un JDK 17, `java tools/battlepass/Catalog.java /tmp/arcania-export` produit le [catalogue](MISSION_CATALOG.md) hors jeu. Le fichier themes.tsv définit 50 parcours de six actions avec libellés, seuils et condition d'accès. Le sélecteur de combinaisons produit par thème 24 quotidiennes, 14 hebdomadaires, 10 saisonnières et 2 légendaires. Les combats Wither et dragon sont réservés aux fenêtres longues. Les identifiants dépendent du thème, de la première action et d'un masque de six bits. Ne pas réordonner les actions après publication. Geler les identifiants lors de l'intégration.

Rotation.index sépare les catégories. Un tirage classe les candidats admissibles par −ln(1−U)/poids, double le poids des inédits, évite les thèmes actifs, puis relâche la diversité avant la récence. Sans candidat admissible, laisser la place vide. La fenêtre part d'une origine serveur et se termine au plus tard au changement de saison. Aucun stockage ou appel Forge dans cet outil.

## Intégration requise

Installer les données sous data/<modid réel>/battlepass/missions/ avec chargement par datapack et validation atomique. Séparer définitions partagées immuables, attributions figées, objectifs indexés par événement, progression et historique par UUID. Tirage serveur à l'ouverture d'une fenêtre seulement. Calculer l'éligibilité réelle par joueur (niveau, progression, équipement, systèmes, biome, dimension, durée restante, avancée de saison et difficulté). Réduire les objectifs similaires. Persister avant synchronisation. Au redémarrage ou retour hors ligne, calculer directement la période active sans crédit des périodes manquées. Conserver les gains acquis et non remis.

Ne traiter sur action que les objectifs actifs correspondants. Jamais de balayage des 2 500 par tick ou action, ni transfert de la bibliothèque. Caches d'éligibilité invalidés au rechargement, historique borné, accès au monde sur thread serveur, préparation coûteuse hors de ce thread sur données immuables. Tester la charge avant toute affirmation de capacité.

Couvrir combat, monstres et boss, minage, cultures, élevage, pêche, exploration, artisanat, construction, enchantement, alchimie, cuisine, collecte, survie, Nether, End, structures, commerce, apprivoisement, déplacements, équipement, défis combinés et progression. Ne jamais inventer un gestionnaire actif. Réserver donjons, raids, boss personnalisés, guildes, métiers, quêtes, compétences, magie, montures, familiers, économie, collections, équipements légendaires, événements et prestige aux systèmes réellement disponibles.

Interface : uniquement les missions attribuées, quatre sous-onglets, nom, description, difficulté, icônes de catégorie et d'objectif, objectifs, barre en temps réel, XP, suppléments, durée, compteurs, état, récupération, filtres actives/terminées/récupérables. Suivre et retirer du suivi, notifier progression, achèvement et disponibilité. Utiliser uniquement une extension autorisée du HUD.
