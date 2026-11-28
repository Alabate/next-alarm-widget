# Prochain réveil — widget Android

Un widget d'écran d'accueil minimaliste qui affiche **votre prochain réveil**
(heure + « Aujourd'hui » / « Demain » / jour). Un appui ouvre **l'écran des
alarmes de l'application Horloge** par défaut.

- Aucune permission sensible, aucune connexion réseau, aucune dépendance.
- Mise à jour instantanée quand un réveil est ajouté, modifié ou supprimé
  (`ACTION_NEXT_ALARM_CLOCK_CHANGED`), plus un rafraîchissement à minuit.
- Couleurs Material You (Android 12+), thème clair/sombre, redimensionnable.
- Android 8.0+ (API 26).

> Le widget affiche le prochain réveil connu du système
> (`AlarmManager.getNextAlarmClock()`), c'est-à-dire celui de l'Horloge — ou
> d'une autre appli de réveil si elle en programme un plus tôt.

## Installation

1. Télécharger `next-alarm-widget.apk` depuis la page
   [Releases](../../releases) (ou l'artefact du dernier build dans l'onglet *Actions*).
2. L'ouvrir sur le téléphone et autoriser l'installation depuis cette source.
3. Appui long sur l'écran d'accueil → **Widgets** → **Prochain réveil**
   (ou ouvrir l'appli et toucher « Ajouter le widget »).

## Compiler

```sh
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

Chaque push sur `main` publie (ou met à jour) la release `v<versionName>` avec l'APK ; incrémentez `versionCode`/`versionName` dans `app/build.gradle` pour une nouvelle version.

L'APK est signé avec `signing/shared.keystore`, une clé **volontairement
publique** (mot de passe `android`) pour que chaque build puisse s'installer par
dessus le précédent. Pour une diffusion sur le Play Store, utilisez votre propre clé.
