<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/logo-dark.svg">
  <img src="docs/images/logo-light.svg" alt="Toecly" width="360">
</picture>

**Prépare la partie Reading du TOEIC, où tu veux, sans connexion.**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![Windows](https://img.shields.io/badge/Windows-0078D6)
[![CI](https://github.com/drak3r-01/Toecly/actions/workflows/ci.yml/badge.svg)](https://github.com/drak3r-01/Toecly/actions/workflows/ci.yml)

</div>

---

## ✨ En bref

Toecly est une application d'entraînement au **TOEIC Reading (Parties 5, 6 et 7)**, pensée pour Android et Windows.
Elle fonctionne **entièrement hors ligne** : aucun compte, aucun appel réseau, aucune donnée qui quitte ton appareil.

<div align="center">

<img src="docs/images/home-light.png" alt="Accueil, thème clair" width="150">
<img src="docs/images/question.png" alt="Question corrigée" width="150">
<img src="docs/images/reading.png" alt="Lecture d'un document" width="150">
<img src="docs/images/words.png" alt="Carte de mots" width="150">
<img src="docs/images/exam.png" alt="Feuille de réponses de l'examen" width="150">
<img src="docs/images/home-dark.png" alt="Accueil, thème sombre" width="150">

<img src="docs/images/computer-home.png" alt="Accueil sur ordinateur" width="460">
<img src="docs/images/computer-reading.png" alt="Lecture sur ordinateur" width="460">

</div>

## 🎯 Fonctionnalités

| | |
|---|---|
| 🏋️ **Entraînement** | Parties 5, 6 et 7 au choix, nombre de questions libre, **correction immédiate** après chaque réponse. |
| ⏱️ **Examen blanc** | Format officiel : **100 questions en 75 minutes**, correction **à la fin**. |
| 🔁 **Révision** | Les questions ratées sont conservées (jusqu'à 500) pour les retravailler. |
| 🎯 **Objectif quotidien** | Nombre de questions par jour au choix et **série de jours** sur l'accueil, avec un rappel facultatif sur Android. |
| ⏸️ **Reprise de session** | Une session interrompue (retour Android, application fermée) se reprend là où tu t'es arrêté. |
| 🧭 **Points faibles** | Les catégories où ton taux de réussite est le plus bas, avec un entraînement ciblé en un clic. |
| 🃏 **Cartes de mots** | Vocabulaire professionnel du TOEIC en cartes à faire défiler (469 mots). |
| 📊 **Score estimé** | Approximation par paliers à partir de ton taux de réussite : score Reading /495, aussi présenté ×2 sur /990. |
| 🔀 **Réponses mélangées** | L'ordre des choix change à chaque tirage : impossible de retenir « la réponse B ». |
| 🌍 **Interface FR / EN** | Langue du système par défaut, réglable à la main. Explications des questions en anglais. |
| 🦎 **Un caméléon** | Il attrape la bonne réponse, change de couleur selon la partie, et tu choisis la sienne. |
| 🎨 **Thèmes clair et sombre** | Thème du système par défaut, taille du texte réglable. |
| 🔔 **Sons optionnels** | Retour sonore facultatif, désactivé par défaut. |
| 🏆 **Succès** | Huit succès à débloquer avec tes séries, tes réponses et tes mots. |
| 🖥️ **Pensé pour l'ordinateur** | Barre latérale, document et question côte à côte, réponses au clavier (A à D, Entrée, F pour marquer). |
| 📴 **100 % hors ligne** | Questions embarquées dans l'application, progression stockée localement. |

## 📚 Banque de questions

Niveau réaliste du TOEIC (de A2 à C1, surtout B1/B2), avec une explication pour chaque question.

| Partie | Contenu | Questions |
|---|---|---|
| **5** | Phrases à compléter | 510 |
| **6** | Textes à compléter | 980 |
| **7** | Compréhension (documents simples et multiples) | 738 |

Les questions sont des fichiers JSON validés automatiquement en CI.
Les règles de rédaction sont dans le README de chaque dossier `assets/questions/partN/`.

## 🏗️ Architecture

Une seule base de code Kotlin pour Android et Windows. Le code métier ne connaît pas l'interface.

```
core/        Code métier, sans interface : questions, tirage, sessions, examen, score, progression, réglages
ui/          Tous les écrans, partagés par les deux applications (Compose Multiplatform)
  designsystem/  Couleurs, polices, formes en feuille, icônes, caméléon animé
  components/    Boutons, cartes, dialogues
  exercise/      Affichage d'une question et de ses documents
  home/ practice/ quiz/ exam/ review/ words/ achievements/ settings/   Un dossier par écran
  strings/       Textes en français et en anglais
androidApp/  Point d'entrée Android : activité, stockage, sons, rappel quotidien
desktopApp/  Point d'entrée Windows : fenêtre, stockage, sons, création du .exe
assets/      Questions et cartes de mots (JSON), sons
website/     Site vitrine
```

Chaque application fournit au code partagé ce qui dépend du système : un `LocalStore` (progression), un `ContentSource`
(questions) et une `Platform` (sons, rappels). La progression est stockée au même endroit et au même format que dans la
version 1 en Flutter : une mise à jour garde tout.

Le code et les noms de fichiers sont en anglais, comme les explications des questions.

## 🚀 Lancer en développement

Prérequis : un JDK 21 ou plus récent, et le SDK Android pour l'application Android (Android Studio installe les deux).

```bash
./gradlew :desktopApp:run                # fenêtre sur l'ordinateur
./gradlew :androidApp:installDebug       # téléphone ou émulateur Android connecté
```

## 📦 Compiler

| Quoi | Commande | Résultat |
|---|---|---|
| APK | `./gradlew :androidApp:assembleRelease` | `androidApp/build/outputs/apk/release/` |
| APK sans rien installer, avec Docker | `docker compose run --rm build-apk` | le même dossier |
| `.exe`, sur Windows | `./gradlew :desktopApp:createReleaseDistributable` | `desktopApp/build/compose/binaries/main-release/app/toecly/` |

Le `.exe` contient son propre Java : rien à installer pour l'utilisateur. Il a besoin des dossiers `app` et `runtime` placés
à côté de lui : distribuer **tout le dossier**.

## 🏷️ Release automatique (GitHub Actions)

Pousser un tag de version déclenche `.github/workflows/build.yml` : tests et validation des lots, puis build APK signé (Ubuntu) et Windows (zip) en parallèle,
puis création d'une release GitHub avec les deux fichiers.

```bash
git tag v0.1.0   # le tag doit commencer par « v »
git push origin v0.1.0
```

## ✍️ Ajouter des questions

Un lot est un fichier `.json` contenant une **liste d'exercices** d'une seule partie.

1. Lire le README du dossier de la partie (`assets/questions/part5/README.md`, `part6`, `part7`) et le format commun : [docs/QUESTION_FORMAT.md](docs/QUESTION_FORMAT.md).
2. Créer le fichier dans le bon dossier. Garder des `id` uniques et définitifs.
3. Vérifier : `./gradlew :core:checkContent` (signale champs manquants, `answerIndex` hors limites, ids en double...).
4. Recompiler : le fichier est embarqué et ses exercices rejoignent le tirage. Rien d'autre à modifier.

Tirage : partie 5 question par question, parties 6 et 7 par exercice entier. Examen blanc : 30 questions de partie 5, 4 exercices de
partie 6, 10 exercices simples et 5 multiples de partie 7 (100 questions, 75 min, correction à la fin).

Pour une nouvelle partie (ex. listening), créer le dossier `assets/questions/partN/` et l'ajouter à `ToeicPart` dans `core`.

### Cartes de mots

Même principe dans `assets/words/` : un fichier `.json` par lot, format décrit dans [assets/words/README.md](assets/words/README.md), vérifié par la même commande.

## 🔐 Signer l'APK (une seule fois)

Android refuse d'installer une mise à jour signée avec une autre clé que l'ancienne version : il faut donc **toujours la même clé**.
Sans clé configurée, le build retombe sur la clé « debug » (utile en local, mais les mises à jour ne s'installeront pas par-dessus).

1. Générer la clé (à garder précieusement, **si elle est perdue, plus aucune mise à jour possible**) :
   ```bash
   keytool -genkeypair -v -keystore toecly-release.jks -alias toecly -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Encoder le fichier : `base64 -w0 toecly-release.jks` (Linux) ou `[Convert]::ToBase64String([IO.File]::ReadAllBytes("toecly-release.jks"))` (PowerShell).
3. Dans GitHub : *Settings → Secrets and variables → Actions → New repository secret*, créer :
   `ANDROID_KEYSTORE_BASE64` (le texte de l'étape 2), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` (`toecly`), `ANDROID_KEY_PASSWORD`.
4. Le workflow de release lit ces secrets et signe l'APK. Ne jamais commiter le `.jks` ni `key.properties` (déjà dans `.gitignore`).

Pour signer en local, créer `key.properties` à la racine (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) ; `storeFile` est relatif à la racine.

## ✅ Tests

```bash
./gradlew :core:checkContent      # seulement les questions et les cartes de mots
./gradlew :core:jvmTest :ui:desktopTest :desktopApp:test :androidApp:testDebugUnitTest
```

Les tests de `ui` utilisent les vrais écrans, à la taille d'un téléphone et d'un ordinateur, et en gardent une image dans
`ui/build/screenshots/`. Celles de ce README en viennent. La CI lance aussi l'application sur deux versions d'Android et sur Windows.

## 📄 Licence et crédits

- Logo et identité visuelle : Gabriel.
- Polices Bagel Fat One, Nunito et Literata sous licence SIL OFL, icônes Material Symbols sous licence Apache 2.0 : textes dans [ui/licenses/](ui/licenses/).
- « TOEIC » est une marque déposée d'ETS, qui n'est pas affiliée à ce projet. Les questions de Toecly sont originales.
