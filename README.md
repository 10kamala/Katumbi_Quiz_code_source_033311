# Katumbi Quiz — application Android

Quiz de sensibilisation sur le projet de société de Moïse Katumbi avec Ensemble pour la République.
L'application fonctionne entièrement hors connexion.

## Contenu

- 836 questions dans `app/src/main/assets/katumbi_quiz_questions.json`.
- 3 niveaux : Facile, Moyen, Difficile. Les niveaux se débloquent avec 70 % ou plus sur une partie d'au moins 5 questions. Un réglage permet de tout débloquer.
- 5 catégories : les 4 piliers et « Vue d'ensemble du projet », avec des sous-thèmes.
- Nombre de questions au choix : 5, 10, 15, 20, 30, 50, 100 ou toutes.
- Minuteur facultatif (10, 20 ou 30 s).
- Deux modes :
  - Entraînement : la correction et l'explication 💡 apparaissent tout de suite.
  - Examen : la correction s'affiche à la fin.
- Partie rapide et Défi du jour (10 questions, les mêmes pour tout le monde ce jour-là).
- Écran de résultats :
  - score, pourcentage et temps ;
  - confettis à partir de 80 % ;
  - correction détaillée ;
  - boutons « Rejouer », « Rejouer mes erreurs » et « Nouvelle partie » ;
  - partage du score sous forme d'image.
- Statistiques : parties jouées, moyenne, meilleur score, réussite par pilier et par niveau, historique.
- Révision : filtres, recherche par mot-clé et favoris.
- Réglages : thème clair, sombre ou système ; taille du texte ; sons ; vibrations ; réinitialisation.

## Modifier les questions

Modifiez le fichier JSON (mêmes champs : `id`, `niveau`, `categorie`, `theme`, `question`, `reponses`, `bonne_reponse` (index qui commence à 0), `explication`).
Ensuite, augmentez `versionCode` et `versionName` dans `app/build.gradle.kts` et recompilez.

Pour vérifier le fichier, lancez les tests :

```
./gradlew :app:testDebugUnitTest
```

Le test qui compte les questions attend 836 questions. Mettez ce nombre à jour dans `QuizEngineTest.kt` si vous en ajoutez.

## Compiler

Il faut le JDK 17 ou une version plus récente, et le SDK Android (plateforme 35). Le plus simple est d'ouvrir le dossier dans Android Studio.

```
./gradlew assembleRelease   # APK : app/build/outputs/apk/release/app-release.apk
./gradlew bundleRelease     # AAB pour le Play Store : app/build/outputs/bundle/release/app-release.aab
```

## Signature

La version publiée est signée avec la clé `katumbiquiz-release.jks`. Ses mots de passe sont dans `keystore.properties` :

```
storeFile=katumbiquiz-release.jks
storePassword=…
keyAlias=katumbiquiz
keyPassword=…
```

**Gardez ces deux fichiers en lieu sûr et ne les publiez jamais.**
- Toutes les mises à jour de l'application devront être signées avec cette même clé.
- Si vous perdez la clé, vous ne pourrez plus publier de mise à jour sous ce nom de paquet (`cd.ensemble.katumbiquiz`).

## Technique

- Kotlin et Jetpack Compose avec Material 3.
- Navigation Compose.
- Room pour l'historique, les questions vues et les favoris.
- DataStore pour les réglages.
- kotlinx-serialization pour lire le fichier JSON.
- R8 réduit la taille de l'APK.
- minSdk 24 (Android 7.0), targetSdk 35.
