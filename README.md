# Citizen Tailleur (`citizentailleur`)

Mod NeoForge **21.1.215** (Minecraft 1.21.1, Java 21) pour le serveur RP Citizen.
Les joueurs portent des vêtements **par-dessus leur skin**, sur 8 emplacements, avec **55 modèles** :

| Emplacement | Modèles |
|---|---|
| Tête | cagoule, cagoule 3 trous, cagoule ouverte, capuche, chaperon, bonnet, béret, bandana |
| Masque | masque de tissu, bandana de bandit, loup vénitien, demi-masque, crâne, fer, théâtre, peste, renard |
| Veste | veste, costard, costard croisé, smoking, manteau long, pourpoint, veste en cuir |
| Pull / Sweat | pull, col roulé, sweat, sweat à capuche, sweat capuche relevée, cardigan, gilet sans manches |
| Haut | tee-shirt, col V, manches longues, débardeur, chemise, polo, tunique lacée |
| Gants | gants, mitaines, gants longs, gantelets |
| Bas | pantalon, pantalon de costume, jean, short, braies lacées, jupe longue, pantalon à bretelles |
| Chaussures | bottes, chaussures, bottines, cuissardes, mocassins, sandales |

Chaque modèle existe en 14 couleurs × 6 motifs (uni, rayé, carreaux, brodé, usé, bicolore) : **4 620 combinaisons**.
Les textures sont dessinées par le jeu au premier affichage (pas de PNG fixes) : le .jar reste léger.

## Compatibilité Epic Fight (1.21.1)

- Epic Fight est une dépendance **facultative** : CitizenTailleur fonctionne toujours sans Epic Fight.
- Quand Epic Fight est présent, CitizenTailleur ajoute un calque de vêtements au renderer animé du joueur.
- Les vêtements sont dessinés en suivant les matrices d'animation de l'armature Epic Fight (tête, torse, épaules et cuisses), pour éviter le rendu figé du renderer vanilla.
- La compatibilité cible Epic Fight **21.17.3.1 ou supérieur** sur Minecraft 1.21.1 / NeoForge 21.1.215.
- Le mode normal de CitizenTailleur reste disponible sans Epic Fight.

## Fonctionnement en jeu
1. Un admin délimite une boutique de tailleur avec **WorldEdit** (`//pos1`, `//pos2` ou la hache en bois).
2. Il tape `/tailleur zone creer <nom>` : la zone est enregistrée.
3. Quand un joueur entre dans la zone, un petit encart apparaît **en haut à droite** : « ✂ Tailleur · <nom> — [K] Se changer ».
4. Touche **K** → garde-robe : pour chaque emplacement, flèches `<` `>` de style, de couleur (ou aucun) et de motif ; aperçu en direct ; boutons **Enfiler**, **Au hasard**, **Tout retirer**.
5. La tenue est sauvegardée sur le joueur (reste après la mort et les redémarrages) et visible par tous.

Hors zone, la touche K ne fait rien, et le serveur refuse tout changement (sauf staff OP).

## Commandes (OP niveau 2)
| Commande | Rôle |
|---|---|
| `/tailleur zone creer <nom>` | Crée la zone depuis ta sélection WorldEdit |
| `/tailleur zone creer <nom> <x1 y1 z1> <x2 y2 z2>` | Crée la zone sans WorldEdit |
| `/tailleur zone supprimer <nom>` | Supprime une zone |
| `/tailleur zone liste` | Liste les zones |
| `/tailleur retirer <joueur>` | Enlève tous les vêtements d'un joueur |

## Technique
- Pas de nouvel item ni bloc : aucun conflit de registre ; réseau `optional()` → les joueurs console (Geyser/ViaProxy) peuvent toujours se connecter (ils ne voient simplement pas les vêtements).
- WorldEdit est lu par réflexion : pas obligatoire, pas de dépendance de compilation.
- Zones : `world/data/citizentailleur.dat`. Tenues : donnée attachée au joueur.
- Rendu vanilla : calque de modèle joueur légèrement gonflé par pièce (sous l'armure, au-dessus du calque extérieur du skin).
- Rendu Epic Fight : calque animé distinct qui suit les matrices de l'armature Epic Fight.
- Textures : générées par `paint/ClothingStyles.java` (format skin 64×64). Ajouter un modèle = ajouter une ligne + une méthode de dessin.
- À installer sur le serveur **et** chez les joueurs (Citizen Updater).


### Compatibilité Epic Fight

Pour Minecraft 1.21.1 / NeoForge 21.1.215, la compilation utilise l'API Epic Fight `21.17.3.1` (`maven.modrinth:vu3NZ5Ma:8HHhJt6i`). Les vêtements sont rendus sur les articulations animées du joueur.
