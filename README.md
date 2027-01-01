# Arène RPG

Jeu de combat au tour par tour en Java (Swing), réalisé dans le cadre du module Design Patterns.

Un héros affronte trois vagues de monstres. À chaque tour, il attaque un monstre ou tout le groupe, se défend ou boit une potion. Après chaque vague vaincue (sauf la dernière), il choisit un bonus d’arme.

## Lancer le jeu

Prérequis : JDK 17 ou plus récent. Depuis la racine du projet :

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out ArenaGame
```

Avec IntelliJ : marquer `src` comme *Sources Root*, puis lancer `ArenaGame`.

## Règles

| Élément | Effet |
|---|---|
| Attaque sur un monstre | 100 % des dégâts de l’arme |
| Attaque de groupe | 60 % par ennemi (100 % s’il est seul dans son groupe) |
| Défendre | dégâts reçus divisés par deux, aucun nouvel effet |
| Potion (3 par partie) | +50 PV et retour à l’état normal |
| Empoisonné | 5 PV perdus par tour pendant 3 tours |
| Étourdi | le héros passe un tour |

## Patrons de conception

| Patron | Fichier | Problème résolu |
|---|---|---|
| Singleton | `JournalCombat.java` | un seul journal accessible partout |
| Factory Method | `CreateurMonstre.java` | créer les monstres sans coupler le code commun à leurs classes |
| Composite | `Ennemis.java` | traiter un monstre et un groupe de la même façon |
| State | `Heros.java` | changer le comportement du héros selon son état |
| Decorator | `Armes.java` | cumuler des bonus sans une classe par combinaison |

## Structure

- `ArenaGame.java` : fenêtre principale et déroulement d’un tour
- `Scene.java` : dessin et animations
- les autres fichiers : logique du jeu et patrons

## Équipe

- Ons Chebel
- Maram Hadj Ali
