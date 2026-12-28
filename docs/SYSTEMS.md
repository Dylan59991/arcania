# Pass d’Aventure — contrat fonctionnel V2

Cible à implémenter. Seuls les [outils de catalogue et de simulation](battlepass/missions/MISSION_SYSTEM.md) fonctionnent hors jeu.

## Saison 1 · L’Éveil des Étoiles

60 jours, 100 paliers, XP du Pass indépendante de Minecraft, coût configurable de 1 000 à 50 000 par palier. Calendrier, courbe, récompenses, prix, raretés, statistiques d'équipement, prestige, notifications et missions modifiables sans recompilation lorsque possible. Chaque palier a une récompense gratuite et une Premium réelle. Après 100, XP excédentaire, niveaux et récompenses de prestige. Au changement, archiver niveaux et récompenses de chaque saison, préserver les droits en attente et l'historique.

- Pass. Navigation horizontale, XP animée, niveau, infobulles, récompenses individuelles et en lot, fin de saison et aperçu 3D. Débloquer Premium affiche le prix et la monnaie virtuelle gagnée en jeu, demande confirmation, contrôle solde et propriété côté serveur, débite une fois et ouvre aussi les paliers atteints.
- Missions. Uniquement les 25 attributions par défaut. Voir [règles](battlepass/missions/MISSION_CONFIGURATION.md).
- Saison. Nom, illustration, dates, temps restant, informations et exclusivités.
- Prestige. Après le palier 100, afficher niveaux, gains et progression.
- Archives. Historique permanent des niveaux et récompenses par saison.
- Statistiques. XP totale et issue des missions, missions terminées au total, par catégorie et difficulté, récompenses récupérées, niveau, prestige, progression saisonnière et saisons terminées.
- Aide. Expliquer le Pass et les tirages. Paramètres distincts pour animations, lumières, sons, particules, notifications générales et progression des missions.

## Récompenses à intégrer

Réutiliser les objets correspondants de la base ou de Minecraft. Pour chaque création prévoir enregistrement Forge, extension compatible de l'onglet créatif, traduction, description, rareté, infobulle, textures en jeu et en inventaire, modèles 2D/3D, effets et sons pertinents, fonction réelle et multijoueur.

| Paliers visibles | Gratuit | Premium |
|---|---|---|
| 21 | 500 pièces d'or utilisables | 5 cristaux violets magiques |
| 22 | 3 potions rouges de soin | coffre Premium de butin rare |
| 23 | coffre classique de butin | bâton magique offensif |
| 24 | 16 cristaux bleus d'artisanat | plastron violet et or équipable |
| 25 | 32 lingots | ailes astrales visibles |
| 26 | 8 émeraudes | 2 sacs de ressources utilisables |
| 27 | livre magique utilisable | cape violette visible |

Palier 100 : ensemble légendaire Astral, couronne détaillée, plastron, jambières, bottes, ailes énergétiques et cape. Armure sombre, or, cristaux violets, particules. Statistiques et capacités équilibrées configurables, rendu porté local et distant, aperçu équipé pivotant. Les autres paliers restent à définir et à tester.

## Contrat de commandes (aucune enregistrée pour l'instant)

Touche configurable et `/pass` ouvrent le Pass, `/pass info` décrit la progression personnelle, `/pass missions [daily|weekly|seasonal|legendary]` filtre les attributions personnelles. Pour **chaque** chemin suivant préfixer par `/pass admin`. Vérifier l'autorisation serveur à l'enregistrement et à l'exécution, borner les nombres, résoudre la cible, journaliser les mutations et paginer les listes.

| Sous-commande | Effet attendu |
|---|---|
| reload | Valider avant changement de configuration |
| addxp / removexp <joueur> <quantité> | Crédit ou retrait positif borné |
| setlevel <joueur> <niveau> | Fixer un palier autorisé |
| premium <joueur> <true\|false> | Fixer le droit sans double remise |
| reset <joueur> | Réinitialiser le Pass de la cible |
| season start <id> / season end / season status | Lancer une saison définie, clore et archiver, consulter |
| prestige <joueur> <niveau> | Fixer le prestige sous conditions |
| debug <joueur> | Diagnostiquer les données du Pass |
| mission reset <joueur> | Réinitialiser les missions |
| mission list / count / validate / reload | Lister, compter, contrôler ou recharger le catalogue |
| mission inspect / history / debug <joueur> | Consulter attribution, historique ou diagnostic |
| mission assign / remove / complete <joueur> <mission_id> | Attribuer une mission éligible, retirer ou valider une attribution |
| mission reroll <joueur> <categorie> | Retirer au sort pour une seule cible |
| mission rotate <categorie> | Changer la fenêtre de la catégorie indiquée |

Les variantes après une barre oblique conservent leur préfixe et les arguments communs. Catégories identiques aux filtres joueur. Une demande client ne doit jamais pouvoir s'auto-attribuer une mission, une progression ou une récompense.

## Mise à jour pour la préversion technique 0.1.0

Les indications « aucune enregistrée » et « hors jeu » décrivent l'état initial. Consulter [la liste des commandes effectivement disponibles et l'état Forge](battlepass/FORGE.md). Les autres commandes et écrans décrits plus haut restent des objectifs.
