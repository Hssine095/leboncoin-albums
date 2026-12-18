# Albums

[English](#english) · [Français](#français)

## English

My version of the leboncoin Android technical test ([original brief](https://github.com/leboncoin/android-technical-test)).

The app lists the albums, works offline, keeps favorites and shows a detail screen for each album.

| | |
|---|---|
| Min / target / compile SDK | 24 / 35 / 36 |
| Android Studio | 2026.2 |
| Run | `./gradlew :app:installDebug` |
| Tests | `./gradlew test` |

### Architecture

Single Activity, Jetpack Compose, MVVM with a one way data flow.

```
API -> Repository -> Room -> ViewModel -> Compose
```

The repository saves the albums in Room, and the screens only read from Room. The app works the same online, offline and after a restart.

| Module | Role |
|---|---|
| `:app` | Application, navigation |
| `:data` | API, Room database, repository |
| `:feature:albums` | List screen |
| `:feature:details` | Detail screen |

Features depend on `:data` only, never on each other.

### Choices

- **Hilt** for dependency injection: the Android standard, checked at compile time, built in support for ViewModels.
- **Room as the source of truth**: the network only refreshes it, so offline mode needs no extra code.
- **One `:data` module, no domain layer**: at this size a domain layer would only forward calls. The features depend on the `AlbumRepository` interface, so one can be added later without touching them.
- **State in ViewModels** as a `StateFlow`: it survives rotation, and the detail screen gets its id from `SavedStateHandle`.
- **Favorites in their own table**: a refresh never erases them.
- **Fakes and an in-memory database in tests** instead of mocks: the real SQL is tested, and the tests don't break on internal changes.

### Libraries

Hilt, Room, Retrofit with kotlinx.serialization, Coil, Navigation Compose, Robolectric for tests.

### Bugs fixed

- Wrong API URL
- Network logs enabled in release
- `GlobalScope` in the ViewModel
- List lost on rotation
- Errors swallowed, no loading or error state
- Memory leak in `AnalyticsHelper`
- Second launcher icon from `DetailsActivity`
- Modifier applied twice in `AlbumItem`
- Unit test that didn't compile
- No album id passed to the detail screen
- No minification in release

### Tests

Unit tests on the JVM: the repository against an in-memory Room database, and both ViewModels with a fake repository.

### Performance

- One network call, then everything is read from Room.
- Stable keys in the `LazyColumn` for efficient list updates.
- Images cached by Coil.
- State collected only while the screen is visible.
- R8 and resource shrinking in release.

### Release

The release build is signed with the debug key so it can be installed for review. A real release would use the store key.

### Roadmap

See [ROADMAP.md](ROADMAP.md).

---

## Français

Ma version du test technique Android de leboncoin ([énoncé original](https://github.com/leboncoin/android-technical-test)).

L'application affiche la liste des albums, fonctionne hors ligne, garde les favoris et affiche un écran de détail pour chaque album.

| | |
|---|---|
| SDK min / cible / compilation | 24 / 35 / 36 |
| Android Studio | 2026.2 |
| Lancer | `./gradlew :app:installDebug` |
| Tests | `./gradlew test` |

### Architecture

Une seule Activity, Jetpack Compose, MVVM avec un flux de données unidirectionnel.

```
API -> Repository -> Room -> ViewModel -> Compose
```

Le repository enregistre les albums dans Room, et les écrans lisent uniquement depuis Room. L'application se comporte de la même façon en ligne, hors ligne et après un redémarrage.

| Module | Rôle |
|---|---|
| `:app` | Application, navigation |
| `:data` | API, base Room, repository |
| `:feature:albums` | Écran de liste |
| `:feature:details` | Écran de détail |

Les features dépendent uniquement de `:data`, jamais les unes des autres.

### Choix

- **Hilt** pour l'injection de dépendances : le standard Android, vérifié à la compilation, avec un support intégré des ViewModels.
- **Room comme source de vérité** : le réseau ne fait que la mettre à jour, donc le mode hors ligne ne demande aucun code en plus.
- **Un seul module `:data`, pas de couche domain** : à cette taille, une couche domain ne ferait que relayer les appels. Les features dépendent de l'interface `AlbumRepository`, donc on peut en ajouter une plus tard sans les toucher.
- **L'état dans les ViewModels** sous forme de `StateFlow` : il survit à la rotation, et l'écran de détail récupère son id depuis le `SavedStateHandle`.
- **Les favoris dans leur propre table** : un rafraîchissement ne les efface jamais.
- **Des fakes et une base en mémoire dans les tests** plutôt que des mocks : le vrai SQL est testé, et les tests ne cassent pas quand l'implémentation change.

### Librairies

Hilt, Room, Retrofit avec kotlinx.serialization, Coil, Navigation Compose, Robolectric pour les tests.

### Bugs corrigés

- Mauvaise URL de l'API
- Logs réseau actifs en release
- `GlobalScope` dans le ViewModel
- Liste perdue à la rotation
- Erreurs ignorées, pas d'état de chargement ni d'erreur
- Fuite mémoire dans `AnalyticsHelper`
- Deuxième icône de lancement venant de `DetailsActivity`
- Modifier appliqué deux fois dans `AlbumItem`
- Test unitaire qui ne compilait pas
- Aucun id d'album passé à l'écran de détail
- Pas de minification en release

### Tests

Tests unitaires sur la JVM : le repository avec une base Room en mémoire, et les deux ViewModels avec un faux repository.

### Performance

- Un seul appel réseau, ensuite tout est lu depuis Room.
- Des clés stables dans la `LazyColumn` pour des mises à jour de liste efficaces.
- Images mises en cache par Coil.
- État collecté uniquement quand l'écran est visible.
- R8 et réduction des ressources en release.

### Release

Le build release est signé avec la clé debug pour pouvoir être installé pendant la revue. Une vraie release utiliserait la clé du store.

### Roadmap

Voir [ROADMAP.md](ROADMAP.md).
