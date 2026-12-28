# Configuration cible

Les JSON exportés sont des propositions éditoriales, pas encore des paramètres lus par Forge. Voir [défauts et limites](MISSION_CATALOG.md). Conserver la possibilité d'ajouter des missions sans recompiler. Les 2 500 de référence sont un minimum initial, pas un plafond administrateur.

- id unique, name_fr et description_fr à relier aux traductions, category, mode (single, combined, sequence, timed), difficulty, icon et objectives. Chaque objectif porte event, target, count positif et label_fr. Les conditions night et bow exigent la nuit ou l'arc réel.
- xp dans la plage de difficulté, récompenses supplémentaires facultatives, requires (profil d'accès à résoudre), eligibility (toutes cibles accessibles), weight strictement positif, availability_days, timer_minutes, validation, abuse_policy, secret. Les politiques sont à implémenter côté serveur.
- Configurer effectifs, horaires et fréquences, difficultés, XP, poids, catégories, prérequis, protections, historique, secrets, notifications, maximum suivi, limites et coûts des remplacements. Rendre les erreurs explicites avec fichier et champ. Ne substituer le registre validé qu'après contrôle complet. Garder les attributions antérieures inchangées.
- Remplacement désactivé par défaut jusqu'à accord. Si activé uniquement quotidien ou hebdomadaire, confirmation de perte de progression, vérification serveur du coût et quota, tirage admissible différent sans doublon. Interdit après achèvement. Préserver l'économie existante.

Voir [commandes et permissions](../../SYSTEMS.md).
