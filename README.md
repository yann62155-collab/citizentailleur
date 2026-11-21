# Citizen Tailleur (`citizentailleur`)

Mod NeoForge **21.1.215** (Minecraft 1.21.1, Java 21) pour le serveur RP Citizen.
Les joueurs portent des vêtements **par-dessus leur skin** : veste, pull, tee-shirt, pantalon, cagoule, masque

**504 textures** : chaque pièce existe en 14 couleurs (noir, gris, blanc, lin, sable, brun, rouille, rouge, bordeaux, moutarde, olive, vert forêt, bleu nuit, violet) × 6 motifs (uni, rayé, carreaux, brodé à galon doré, usé/rapiécé, bicolore mi-parti).

## Fonctionnement en jeu
1. Un admin délimite une boutique de tailleur avec **WorldEdit** (`//pos1`, `//pos2` ou la hache en bois).
2. Il tape `/tailleur zone creer <nom>` : la zone est enregistrée.
3. Quand un joueur entre dans la zone, un petit encart apparaît **en haut à droite** : « ✂ Tailleur · <nom> — [K] Se changer ».
4. Touche **K** → garde-robe : pour chaque pièce, flèches `<` `>` de couleur (aucun → 14 couleurs) et de motif, aperçu en direct sur le joueur, bouton **Enfiler**.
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
- Rendu : un calque de modèle joueur légèrement gonflé par pièce (sous l'armure, au-dessus du calque extérieur du skin) ; masqué si le joueur est invisible.
- Textures : `assets/citizentailleur/textures/clothing/<piece>_<couleur>_<motif>.png` (format skin 64×64). Pour retoucher une texture, ouvre-la dans n'importe quel éditeur de skin.
- À installer sur le serveur **et** chez les joueurs (Citizen Updater).
