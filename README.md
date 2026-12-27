<div align="center">

<a href="https://drak3r-01.github.io/Toecly/"><img src="docs/images/banner.webp" alt="Toecly : attrape le TOEIC. Plus de 2 200 questions Reading, sans compte et sans connexion, sur Android et Windows." width="100%"></a>

<br><br>

[![Site](https://img.shields.io/badge/Voir_le_site-C9F24B?style=for-the-badge&labelColor=08332D&color=C9F24B)](https://drak3r-01.github.io/Toecly/)
[![Android](https://img.shields.io/badge/Android-APK-F0337A?style=for-the-badge&logo=android&logoColor=white&labelColor=08332D)](https://github.com/drak3r-01/Toecly/releases/latest)
[![Windows](https://img.shields.io/badge/Windows-ZIP-1FC98B?style=for-the-badge&labelColor=08332D)](https://github.com/drak3r-01/Toecly/releases/latest)

[![CI](https://github.com/drak3r-01/Toecly/actions/workflows/ci.yml/badge.svg)](https://github.com/drak3r-01/Toecly/actions/workflows/ci.yml)
[![Site web](https://github.com/drak3r-01/Toecly/actions/workflows/website.yml/badge.svg)](https://github.com/drak3r-01/Toecly/actions/workflows/website.yml)

[Essayer en ligne](https://drak3r-01.github.io/Toecly/#try) · [Télécharger](#télécharger) · [Fonctionnalités](#fonctionnalités) · [Développer](#développer)

</div>

<br>

<img src="docs/images/demo.webp" alt="Une question corrigée : le caméléon attrape la bonne réponse avec sa langue" width="250" align="right">

## Un caméléon qui attrape la bonne réponse

Toecly t'entraîne à la partie **Reading du TOEIC** (Parties 5, 6 et 7) sur ton téléphone et sur ton PC.
Tu touches une réponse, il tire la langue, et l'explication arrive aussitôt.

- **2 228 questions** originales, du A2 au C1, toutes expliquées
- **Examen blanc** au vrai format : 100 questions, 75 minutes
- **469 cartes de mots** du vocabulaire professionnel
- **Hors ligne** : aucun compte, aucune publicité, aucune donnée qui quitte ton appareil
- **Gratuit**, en français et en anglais

| Partie | Contenu | Questions |
|:---:|---|---:|
| **5** | Phrases à compléter | 510 |
| **6** | Textes à compléter | 980 |
| **7** | Compréhension de documents, simples et multiples | 738 |

<br clear="right">

## Fonctionnalités

<table>
<tr>
<td width="33%"><img src="docs/images/question.webp" alt="La bonne réponse ? Attrapée. Une question de Partie 5 corrigée"></td>
<td width="33%"><img src="docs/images/reading.webp" alt="Chaque réponse est expliquée. Un e-mail de Partie 7 et sa question corrigée"></td>
<td width="33%"><img src="docs/images/exam.webp" alt="Le vrai format, sans le stress. La feuille de réponses de l'examen blanc"></td>
</tr>
<tr>
<td><img src="docs/images/words.webp" alt="469 mots à apprivoiser. Les cartes de vocabulaire"></td>
<td><img src="docs/images/session-end.webp" alt="Fête chaque séance. La fin d'une session réussie"></td>
<td><img src="docs/images/colors.webp" alt="Choisis sa couleur. L'accueil avec les six caméléons"></td>
</tr>
</table>

| | |
|---|---|
| **S'entraîner** | Parties et nombre de questions au choix, correction immédiate. Une session interrompue reprend là où tu t'es arrêté. |
| **Passer un examen blanc** | 100 questions en 75 minutes, correction à la fin. |
| **Réviser** | Les questions ratées sont gardées (jusqu'à 500) et les catégories les plus faibles s'entraînent en un clic. |
| **Se situer** | Score Reading estimé sur 495, présenté aussi sur 990. C'est une approximation à partir de ton taux de réussite. |
| **Tenir le rythme** | Objectif du jour, série de jours, huit succès, rappel facultatif sur Android. |
| **Ne pas tricher** | L'ordre des réponses change à chaque tirage : impossible de retenir « la B ». |
| **Régler** | Thème clair ou sombre, six couleurs de caméléon, taille du texte, sons, animations. |

### Sur ordinateur

Le document à gauche, la question à droite, et tout au clavier : `A` à `D` pour répondre, `Entrée` pour continuer, `F` pour marquer.

<img src="docs/images/computer-reading.webp" alt="Un texte de Partie 7 et sa question côte à côte dans une fenêtre Windows" width="49%"> <img src="docs/images/dark-theme.webp" alt="Le thème sombre sur Windows et sur Android" width="49%">

## Télécharger

Les fichiers sont dans la [dernière version](https://github.com/drak3r-01/Toecly/releases/latest).

| | Fichier | Installation |
|---|---|---|
| **Android** 8 ou plus récent | `toecly-<version>.apk` | Ouvre le fichier et autorise ton navigateur à installer des applications si Android le demande. |
| **Windows** 10 ou 11 | `toecly-<version>-windows.zip` | Décompresse tout le dossier, puis lance `toecly.exe`. Rien d'autre à installer. |

Une mise à jour garde ta progression.

---

## Développer

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Svelte](https://img.shields.io/badge/Site_en_SvelteKit-FF3E00?logo=svelte&logoColor=white)

Prérequis : un JDK 21, et le SDK Android pour l'application Android.

```bash
./gradlew :desktopApp:run                # fenêtre sur l'ordinateur
./gradlew :androidApp:installDebug       # téléphone ou émulateur Android connecté
```

Pour le site : [website/README.md](website/README.md).

### Architecture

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
website/     Site vitrine (SvelteKit), publié sur GitHub Pages
```

Chaque application fournit au code partagé ce qui dépend du système : un `LocalStore` (progression), un `ContentSource`
(questions) et une `Platform` (sons, rappels). La progression est stockée au même endroit et au même format que dans la
version 1 en Flutter : une mise à jour garde tout.

Le code et les noms de fichiers sont en anglais, comme les explications des questions.

### Tests

```bash
./gradlew :core:checkContent      # seulement les questions et les cartes de mots
./gradlew :core:jvmTest :ui:desktopTest :desktopApp:test :androidApp:testDebugUnitTest
```

Les tests de `ui` utilisent les vrais écrans, à la taille d'un téléphone et d'un ordinateur, et en gardent une image dans
`ui/build/screenshots/`. La CI lance aussi l'application sur deux versions d'Android et sur Windows.

### Ajouter des questions

Un lot est un fichier `.json` contenant une **liste d'exercices** d'une seule partie.

1. Lire le README du dossier de la partie (`assets/questions/part5/README.md`, `part6`, `part7`) et le format commun : [docs/QUESTION_FORMAT.md](docs/QUESTION_FORMAT.md).
2. Créer le fichier dans le bon dossier. Garder des `id` uniques et définitifs.
3. Vérifier : `./gradlew :core:checkContent` (signale champs manquants, `answerIndex` hors limites, ids en double...).
4. Recompiler : le fichier est embarqué et ses exercices rejoignent le tirage. Rien d'autre à modifier.

Tirage : partie 5 question par question, parties 6 et 7 par exercice entier. Examen blanc : 30 questions de partie 5, 4 exercices de
partie 6, 10 exercices simples et 5 multiples de partie 7 (100 questions, 75 min, correction à la fin).

Pour une nouvelle partie (ex. listening), créer le dossier `assets/questions/partN/` et l'ajouter à `ToeicPart` dans `core`.

**Cartes de mots**

Même principe dans `assets/words/` : un fichier `.json` par lot, format décrit dans [assets/words/README.md](assets/words/README.md), vérifié par la même commande.

### Compiler et publier

<details>
<summary><b>Compiler l'APK et le .exe</b></summary>

| Quoi | Commande | Résultat |
|---|---|---|
| APK | `./gradlew :androidApp:assembleRelease` | `androidApp/build/outputs/apk/release/` |
| APK sans rien installer, avec Docker | `docker compose run --rm build-apk` | le même dossier |
| `.exe`, sur Windows | `./gradlew :desktopApp:createReleaseDistributable` | `desktopApp/build/compose/binaries/main-release/app/toecly/` |

Le `.exe` contient son propre Java : rien à installer pour l'utilisateur. Il a besoin des dossiers `app` et `runtime` placés
à côté de lui : distribuer **tout le dossier**.

</details>

<details>
<summary><b>Publier une version</b></summary>

Pousser un tag de version déclenche `.github/workflows/build.yml` : tests et validation des lots, puis build APK signé (Ubuntu) et Windows (zip) en parallèle,
puis création d'une release GitHub avec les deux fichiers.

```bash
git tag v0.1.0   # le tag doit commencer par « v »
git push origin v0.1.0
```

</details>

<details>
<summary><b>Signer l'APK (une seule fois)</b></summary>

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

</details>

## Licence et crédits

- Logo et identité visuelle : Gabriel.
- Polices Bagel Fat One, Nunito et Literata sous licence SIL OFL, icônes Material Symbols sous licence Apache 2.0 : textes dans [ui/licenses/](ui/licenses/).
- « TOEIC » est une marque déposée d'ETS, qui n'est pas affiliée à ce projet. Les questions de Toecly sont originales.
