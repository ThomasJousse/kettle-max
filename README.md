# Kettle Max (Android)

Application Android personnelle **100 % hors-ligne** de renforcement musculaire complet **Full Body à la kettlebell**, fondée sur la **recherche en sciences du sport** (*evidence-based training*).

## Fonctionnalités principales

- **26 exercices fondamentaux + mobilité** validés par la littérature scientifique (*McGill & Marshall 2012*, *Lake & Lauder 2012*, *Zebis et al. 2013*, *Andersen et al. 2016*, *Falatic et al. 2015*, *Farrar et al. 2010*, *St-Onge & Howarth 2019*, *McCurdy et al. 2010*, *Schoenfeld et al. 2016*, *Jay et al. 2011*).
- **Animations biomécaniques 2D 60 fps intégrées** (Jetpack Compose `Canvas`) + consignes techniques, respiration, erreurs à éviter et lien vidéo YouTube optionnel.
- **5 programmes multi-semaines structurés** + **Générateur de séance à la carte** filtrable par **poids (4 à 32 kg)**, **niveau**, **parties du corps combinables**, **durée (10–45 min)** et **format** (*Séries & Reps*, *Circuit/HIIT*, *EMOM*, *Complexe*).
- **Adaptation intelligente du poids** : ajuste répétitions, temps de repos et variantes d'exercices selon la charge choisie + calcul du tonnage soulevé.
- **Lecteur de séance plein écran** : écran maintenu allumé, coaching vocal FR (`TextToSpeech`) + bips 3-2-1 avec *audio ducking* pour conserver ta musique, bascule automatique *Bras Gauche / Bras Droit*, ajustement en direct des reps/poids.
- **Suivi & autorégulation** : historique, calendrier 28 jours, streaks, records personnels (PRs), ressenti RPE fin de séance (*Facile / Parfait / Dur*), sauvegarde locale Export/Import JSON et rappels locaux.
- **Mises à jour 1-clic intégrées (GitHub Releases)** : vérification automatique au lancement + téléchargement & installation directe de l'APK depuis l'application.

## Installer ou mettre à jour

1. Télécharge le dernier APK signé dans l'onglet [**Releases**](https://github.com/ThomasJousse/kettle-max/releases/latest) et installe-le sur Android 8.0+.
2. Pour toutes les versions suivantes, **Kettle Max** détecte automatiquement la nouvelle Release GitHub au démarrage (ou via *Réglages → Vérifier les mises à jour*) et te permet de mettre à jour en **1 clic** sans perdre tes données.

## Publier une nouvelle version

1. Incrémente `versionCode` et `versionName` dans `app/build.gradle.kts`.
2. Commit, tag et push :
   ```bash
   git tag v1.0.1
   git push origin main --tags
   ```
   GitHub Actions compile automatiquement l'APK signé et crée la Release correspondante.
