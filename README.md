# TodoApp

Une application Android de gestion de tâches : notez une tâche, fixez une échéance,
faites-la avancer de **À faire** à **En cours**, puis **Terminé**.

L'application fonctionne **hors ligne**, sans compte et sans base de données :
les tâches sont enregistrées sur le téléphone.

---

## Aperçu

| Écran | Ce que l'on peut y faire |
|---|---|
| **Liste** | ajouter une tâche en une ligne, voir la progression, cocher, supprimer |
| **Détail** | lire la description, modifier, changer le statut, supprimer |
| **Formulaire** | créer ou modifier une tâche : titre, description, date, heure, statut |

L'application est en **français** et suit le **thème clair ou sombre** du téléphone.

### ▶ Vidéo de démonstration

Une démonstration de l'interface est disponible ici :
**[video/video-presentation.mp4](video/video-presentation.mp4)** (7 min 06, 41 Mo)

> Astuce : si le fichier ne se lit pas dans le navigateur, téléchargez-le avec le bouton
> **Download** de GitHub puis ouvrez-le avec VLC, ou depuis Windows avec le lecteur vidéo.
> GitHub n'affiche pas la lecture intégrée au-delà de 10 Mo.

---

## 1. Prise en main en 10 minutes

### Ce qu'il faut avoir

| Outil | Version utilisée par le projet |
|---|---|
| Android Studio | à jour, avec le **JDK intégré** |
| SDK Android | plateforme **API 37** installée |
| Téléphone ou émulateur | **Android 7.0 (API 24)** minimum |

### Les quatre étapes

1. **Ouvrir le projet** : Android Studio ▸ **File ▸ Open…**
   Choisir **ce dossier** — celui qui contient `settings.gradle.kts`.
   ⚠️ Ne pas choisir le sous-dossier `app` : c'est un module, pas le projet.

2. **Attendre la synchronisation Gradle** (la première fois, quelques minutes :
   les bibliothèques Compose sont téléchargées). La barre de progression en bas
   de la fenêtre doit se terminer.

3. **Vérifier le SDK** : si Android Studio demande le chemin du SDK Android,
   choisir celui du poste (par défaut
   `C:\Users\<vous>\AppData\Local\Android\Sdk`). Le fichier `local.properties`
   contient ce chemin ; il est **propre à chaque machine et ne se versionne pas**.

4. **Lancer** : en haut de la fenêtre, choisir la configuration **app** et un
   appareil, puis ▶︎ **Run**.
   L'application « TodoApp » s'installe et s'ouvre sur la liste.

### Sans Android Studio

```bash
# 1. Compiler l'APK
gradlew.bat :app:assembleDebug

# 2. Le fichier produit
#    app\build\outputs\apk\debug\app-debug.apk

# 3. L'installer sur un appareil branché en USB
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Sous macOS ou Linux, remplacer `gradlew.bat` par `./gradlew`.
Si Gradle ne trouve pas Java, pointer `JAVA_HOME` sur le JDK intégré :

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
```

### Voir les écrans sans téléphone

Le fichier `ui/Preview.kt` contient des aperçus (`@Preview`) : liste pleine,
liste vide, détail, formulaire, badge de statut.
Dans Android Studio : ouvrir `Preview.kt` puis **View ▸ Tool Windows ▸ Compose Preview**,
ou l'onglet **Split** en haut à droite de l'éditeur.

---

## 2. Premier essai : les scénarios à tester

| # | Action | Résultat attendu |
|---|---|---|
| 1 | Écrire un titre dans « Ajouter », toucher **Ajouter** | la tâche apparaît, échéance aujourd'hui 18h00 |
| 2 | Toucher sa **case à cocher** | titre barré, tâche descendue, progression +1 |
| 3 | Toucher le titre de la tâche | écran de détail |
| 4 | Toucher **Marquer comme terminée** | le badge passe à « Terminé », le bouton devient « Rouvrir » |
| 5 | Toucher le crayon, choisir « En cours », **Enregistrer** | le badge passe à « En cours » |
| 6 | Toucher l'icône **poubelle** | dialogue de confirmation, puis la tâche disparaît |
| 7 | Fermer l'application, la rouvrir | les tâches sont toujours là |

> **À la première ouverture**, trois tâches d'exemple sont créées pour que la liste
> ne soit pas vide. Pour repartir de zéro : Paramètres du téléphone ▸ Applications
> ▸ TodoApp ▸ Stockage ▸ **Effacer les données**.

---

## 3. Comprendre le projet

### L'arborescence

```text
TodoApp\
├── settings.gradle.kts        déclare les modules
├── build.gradle.kts            configuration commune
├── gradle\libs.versions.toml   versions des bibliothèques
├── local.properties            chemin du SDK Android (propre à la machine)
└── app\
    ├── build.gradle.kts        configuration du module application
    └── src\main\
        ├── AndroidManifest.xml déclaration de l'application
        ├── res\                couleurs, thèmes, textes, icône, sauvegarde
        └── java\com\example\todoapp\
            ├── MainActivity.kt          point d'entrée
            ├── data\
            │   ├── Task.kt              le modèle et les trois statuts
            │   └── TaskRepository.kt    stockage, tri, sauvegarde
            ├── ui\
            │   ├── TodoApp.kt           navigation entre les trois écrans
            │   ├── TodoViewModel.kt     lien entre l'interface et les données
            │   ├── Preview.kt           aperçus Android Studio
            │   ├── components\Common.kt badge, sélecteur, dialogue
            │   ├── screens\             les trois écrans
            │   └── theme\               couleurs, typographie, thème
            └── util\DateUtils.kt        dates et heures en français
```

### Les trois couches

```text
        Écrans Compose                    data
   (TodoListScreen, Detail, Form)    (Task, TaskRepository)
                 │                              │
                 └────────► TodoViewModel ◄─────┘
                    actions             état (StateFlow)
```

- **`data`** ne connaît que les tâches : aucun élément d'interface.
- **`ui`** ne connaît que l'affichage et les événements : aucun accès direct au stockage.
- **`TodoViewModel`** est la charnière : il expose l'état et les actions.
- **`util`** isole le formatage des dates.

L'état descend (`StateFlow`), les événements remontent (callbacks) : un seul sens,
une seule source de vérité.

### Le stockage

Les tâches sont converties en JSON et écrites avec `SharedPreferences`
(sous la clé `tasks`, fichier `todo_app_prefs.xml`). Il n'y a donc ni base SQLite,
ni dépendance supplémentaire. Les tâches sont triées : non terminées d'abord,
puis par échéance, puis par titre.

### Le flux d'un changement de statut

```text
Checkbox (TodoListScreen)  →  onToggle  →  TodoApp  →  viewModel.toggleTask(id)
                                                  →  repository.toggleCompleted(id)
                                                  →  copie de la tâche avec le nouveau statut
                                                  →  tri + _tasks.value = liste  →  persist(JSON)
                            ←  StateFlow émis  ←
     recomposition : case cochée, titre barré, progression, ordre
```

Les trois portes d'entrée : la case à cocher (bascule Terminé ↔ À faire), le
bouton du détail, et le menu du formulaire (choix parmi les trois statuts).

### Une seule activité

Les trois écrans sont des fonctions `@Composable`. La navigation tient dans un
enum `Route` (LIST, DETAIL, FORM) et un état sauvegardé ; `BackHandler` gère le
bouton retour. Pas de bibliothèque de navigation.

### Pas de layout XML

Le projet utilise **Jetpack Compose** : les layouts sont du Kotlin (`@Composable`),
pas des fichiers XML. Les seuls XML sont des ressources obligatoires : manifest,
thème de fenêtre, couleurs, textes, règles de sauvegarde et icône.

---

## 4. Modifier le code : les points d'entrée

| Je veux… | Fichier | Où |
|---|---|---|
| changer les couleurs | `ui/theme/Color.kt` | la palette |
| changer les polices | `ui/theme/Type.kt` | `AppTypography` |
| changer l'écran liste | `ui/screens/TodoListScreen.kt` | `TodoListScreen`, `TaskCard` |
| changer l'écran détail | `ui/screens/TaskDetailScreen.kt` | fonction `TaskDetailScreen` |
| changer le formulaire | `ui/screens/TaskFormScreen.kt` | `TaskFormScreen`, `StatusSelector` |
| ajouter un composant réutilisable | `ui/components/Common.kt` | à côté de `StatusBadge` |
| ajouter un écran | `ui/TodoApp.kt` | nouveau cas dans l'enum `Route` |
| changer le format des dates | `util/DateUtils.kt` | `DateUtils` |
| changer le tri ou le stockage | `data/TaskRepository.kt` | `replaceAll`, `persist` |
| changer les statuts | `data/Task.kt` | `enum class TaskStatus` |

Les libellés affichés sont dans les composables (`Text("…")`) ; seul le nom de
l'application est dans `res/values/strings.xml`.

---

## 5. Versions

| Élément | Version |
|---|---|
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.2.10 (intégré à AGP) |
| Compose BOM | 2026.09.00 |
| `compileSdk` / `targetSdk` | 37 |
| `minSdk` | 24 |
| Java | 17 |

Toutes les versions sont centralisées dans `gradle/libs.versions.toml`.

---

## 6. Problèmes courants

| Symptôme | Cause | Solution |
|---|---|---|
| « SDK location not found » | `local.properties` absent ou faux | Android Studio ▸ Settings ▸ Languages & Frameworks ▸ Android SDK, puis synchroniser |
| « Unsupported class file major version » | Gradle utilise un autre Java | pointer `JAVA_HOME` sur le JDK intégré |
| La synchronisation échoue | pas de connexion pour télécharger Compose | se connecter puis **File ▸ Sync Project with Gradle Files** |
| Le panneau Preview reste vide | l'aperçu n'a pas été compilé | **Build ▸ Rebuild Project**, puis **Build & Refresh** dans le panneau |
| Les tâches de démo reviennent | les données ont été réinitialisées | normal : elles ne sont créées qu'une fois, à la première ouverture |
| Plus aucune tâche | données effacées | Paramètres ▸ Applications ▸ TodoApp ▸ Stockage ▸ Effacer les données |

---

## 7. Limites actuelles et pistes

- Pas de notifications ni de rappels : `WorkManager` ou `AlarmManager`.
- Pas de synchronisation entre appareils : une API ou Firebase.
- Stockage par `SharedPreferences` : migrer vers **Room** pour des requêtes et des migrations.
- Navigation par état : passer à **Navigation Compose** si le nombre d'écrans augmente.
- Pas de tests : ajouter des tests unitaires du dépôt et des tests d'interface Compose.
- Les libellés sont dans le code : les déplacer dans les ressources pour l'internationalisation.

---

## 8. Publier sur GitHub

Le dossier `local.properties` contient un chemin propre à la machine : il est déjà
exclu par `.gitignore`. Les dossiers `build/`, `.gradle/`, `.idea/` et `.kotlin/`
le sont aussi : seuls les sources sont publiés.

```bash
git init
git add .
git commit -m "TodoApp : application de gestion de tâches"
git branch -M main
git remote add origin https://github.com/<compte>/TodoApp.git
git push -u origin main
```

Pour que quelqu'un d'autre récupère le projet :

```bash
git clone https://github.com/<compte>/TodoApp.git
```

Puis ouvrir le dossier cloné dans Android Studio et suivre la section 1.
