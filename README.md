# Le 98

Application Android de jeu de cartes de soirée, faite en Java avec Android Studio.
Le but : remplacer le paquet de cartes par des téléphones. Une tablette sert de table de jeu et chaque joueur utilise son téléphone pour voir ses cartes.

Projet de soutenance, réalisé par Loan Barre et Tom Perdrijat.

## Le jeu

On joue avec 54 cartes (2 Jokers) et 4 cartes en main. À son tour, chaque joueur pose une carte pour changer le score, sans jamais atteindre 98.

- As, 2 à 10 : on ajoute leur valeur au score (l'As vaut 1)
- Valet : +10 ou -10 au choix
- Dame : le score ne change pas, le sens du jeu s'inverse
- Roi : le score passe à 80 et le joueur distribue 8 gorgées
- Joker : le joueur choisit le score (de 0 à 98)
- Franchir une dizaine : on boit le chiffre de la dizaine
- Tomber pile sur une dizaine : on distribue ce chiffre en gorgées

La manche se termine quand quelqu'un atteint 98 ou plus.

## Comment ça marche

- La tablette (le Master) lance un serveur et affiche un QR code.
- Les téléphones (les joueurs) scannent le QR code et se connectent.
- Tout le monde doit être sur le même Wi-Fi (un partage de connexion marche très bien). Aucun accès à Internet n'est nécessaire.
- Le Master vérifie chaque coup. Chaque joueur ne reçoit que ses propres cartes.

## Ce qui est fait

- Profil du joueur, réglages (français ou anglais, thème clair ou sombre)
- Création de la table, QR code, salle d'attente
- Distribution des cartes, tours de jeu, Valet, Joker et Kamikaze (Joker à 98)
- Distribution des gorgées entre les joueurs, pop-up quand on doit boire
- Fin de partie avec Rejouer ou Quitter

## Ce qui n'est pas fait

- L'épreuve du Purple
- Le calcul d'alcoolémie
- Les fautes de jeu et la pause
- La reprise quand un joueur perd la connexion en pleine manche
- Les statistiques

## Lancer le projet

1. Ouvrir le dossier dans Android Studio et attendre la synchronisation Gradle.
2. Brancher un appareil Android 11 ou plus (ou plusieurs), avec le débogage USB activé.
3. Lancer l'application sur chaque appareil.
4. Sur la tablette : Créer une table, puis choisir Le 98.
5. Sur les téléphones : Rejoindre, puis scanner le QR code.
6. Sur la tablette : Lancer la manche.

Le jeu prévoit 3 à 8 joueurs. Pour les démonstrations, un seul joueur suffit.

## Organisation du code

Une seule activité, des fragments, et le modèle MVVM. Le code est dans `app/src/main/java/com/example/app_loan_barre_tom_perdrijat` :

- `engine` : les règles du jeu (Java pur, sans Android)
- `data/model` : le profil et les jeux
- `data/network` : le serveur, le client et les messages
- `ui` : les écrans et leurs ViewModels

Les messages entre la tablette et les téléphones sont envoyés en JSON.

## Technologies

- Java 17, Android 11 minimum
- Java-WebSocket (réseau), Gson (JSON), ZXing (QR code)
- Navigation Component, ViewBinding, ViewModel et LiveData

## Versions

- 1.0.0 : base du projet, accueil, réglages, profil, choix du jeu
- 2.0.0 : moteur de jeu, réseau, salle d'attente
- 3.0.0 : parties jouables de bout en bout
