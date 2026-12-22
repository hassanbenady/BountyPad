# BountyPad

Application Android (Java) pour chasseurs de bugs : organiser ses programmes de bug bounty, leur périmètre (scope) et ses rapports, avec vérification automatique du périmètre, calcul CVSS 3.1 et contrôle de qualité en direct.

Projet de la matière **Développement mobile (LSI3)**, Faculté des Sciences de Sfax.

> L'application est un outil d'organisation : elle ne scanne ni n'attaque aucune cible et n'utilise aucune connexion réseau.

## Fonctionnalités

**Organisation**
- **Tableau de bord** : nombre de programmes et de rapports, taux d'acceptation, gains, répartition par statut
- **Programmes** : cartes, recherche par nom, ajout, modification, suppression, lien vers la page du programme (Intent implicite)
- **Périmètre** : éléments autorisés ou interdits (domaines, jokers `*.exemple.com`, API, applications mobiles) et **testeur d'actif en direct**
- **Rapports** : type, actif, étapes, impact, gravité, statut (brouillon, soumis, trié, doublon, non applicable, résolu, payé), récompense, filtre par statut

**Outils**
- **Vérification du périmètre en direct** pendant la saisie de l'actif (les interdictions sont prioritaires ; un joker couvre les sous-domaines mais pas le domaine racine)
- **Calculateur CVSS 3.1** qui se met à jour à chaque choix, et renvoie score, gravité et vecteur au rapport
- **Score de qualité en direct** (sur 100) avec la liste des points à corriger
- **Modèles de rapport** pré-remplis selon le type de vulnérabilité
- **Partage** d'un rapport en texte (Intent implicite)

**Sécurité**
- **Code PIN** haché (PBKDF2 + sel aléatoire), jamais stocké en clair, comparaison à temps constant
- **Protection anti force brute** : après 5 échecs, délai d'attente qui double (30 s, 60 s, 120 s... 16 min max)
- **Verrouillage automatique** après un temps passé en arrière-plan (réglable)
- **Blocage des captures d'écran** (`FLAG_SECURE`, réglable)
- Données dans le stockage interne privé, `allowBackup` désactivé, **effacement de toutes les données** depuis les paramètres

**Interface**
- Material Design 3, thème clair/sombre (suit le système ou réglage manuel), formulaires avec validation

## Architecture (MVC)

```
com.example.bountypad
├── BountyPadApp   Application : verrouillage automatique, FLAG_SECURE, thème
├── model          Program, ScopeItem, Finding, Stats, Catalog, ReportTemplates,
│                  CvssCalculator, ScopeChecker, QualityChecker, QualityResult
├── vue            Lock, Home, ProgramList/Form/Detail, Scope, FindingList/Form,
│                  Cvss, Settings (+ BaseActivity, Ui)
├── controller     ProgramController, FindingController, DashboardController
├── data           DBHelper (SQLiteOpenHelper : tables program, scope_item, finding)
└── security       PinManager, LockoutPolicy, SettingsManager
```

Comme dans le TP4 : la vue envoie les saisies au contrôleur, le contrôleur interroge le modèle (calculs CVSS, périmètre, qualité) et la base, puis la vue affiche le résultat.

## Lancer le projet

1. Ouvrir Android Studio, puis **File > Open** et choisir le dossier `BountyPad`.
2. Attendre la synchronisation Gradle (si Android Studio propose de mettre à jour le plugin Android Gradle ou Gradle, accepter).
3. Lancer sur un émulateur ou un téléphone (Android 7.0 / API 24 minimum).

Tests unitaires (CVSS, périmètre, qualité, statistiques, modèles, anti force brute) : clic droit sur `app/src/test` puis **Run Tests**.

## Scénario de démonstration

1. Créer le PIN au premier lancement
2. Ajouter un programme, puis son périmètre : `*.example.com` autorisé, `admin.example.com` interdit
3. Dans « Tester un actif », taper `admin.example.com` : le badge passe en rouge
4. Créer un rapport : choisir « IDOR » (le modèle se remplit), saisir un actif hors périmètre et observer l'alerte et le score
5. Corriger l'actif, calculer le CVSS, voir le score de qualité monter à 100
6. Passer le rapport à « Soumis » puis « Payé » avec une récompense, et voir le tableau de bord se mettre à jour
7. Montrer le blocage des captures, le verrouillage automatique et le thème sombre dans les paramètres

## Modèle de menace (résumé)

- **Protégé** : les vulnérabilités non encore signalées et les informations sur les cibles
- **Contre** : une personne qui prend le téléphone, une autre application, un essai de PIN par force brute
- **Mesures** : stockage interne privé, PIN haché (PBKDF2 + sel), délai anti force brute, verrouillage automatique, blocage des captures, aucune donnée envoyée sur le réseau
- **Limites** : téléphone rooté ou compromis ; la base SQLite n'est pas chiffrée ; le texte partagé via l'Intent quitte l'application ; le délai anti force brute repose sur l'horloge du téléphone

## Pistes d'amélioration

Chiffrement de la base (SQLCipher) ou des exports (AES + Keystore), verrouillage biométrique, cibles et carnet de reconnaissance, pièces jointes, graphiques.
