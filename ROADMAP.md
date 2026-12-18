# Roadmap

[Français plus bas](#français)

What I'd add next, in this order. Each step builds on what's already in the app.

1. **Search.** A search field on the list that filters albums by title. The albums are already in Room, so it's one query that returns a `Flow`, and the list updates as you type.
2. **Favorites screen.** A screen, or a filter on the list, that shows only the albums you saved. The favorites already have their own table, so it's another query on top of what exists.
3. **Background sync.** Refresh the albums once a day with WorkManager, on Wi-Fi only, so the list is already up to date when the app opens, even offline.
4. **Paging, if the API changes.** Today the API sends all 5,000 albums at once and Room handles that fine. If the API becomes paged or the list grows a lot, I'd load it page by page with Paging 3, reading from Room.
5. **Toolchain upgrade.** Move AGP, Kotlin and targetSdk to 36 in one separate PR, and check the Android 16 behaviour changes at the same time, so a broken build is easy to trace back.

## Français

Ce que j'ajouterais ensuite, dans cet ordre. Chaque étape s'appuie sur ce qui existe déjà dans l'application.

1. **Recherche.** Un champ de recherche sur la liste qui filtre les albums par titre. Les albums sont déjà dans Room, donc c'est une requête qui renvoie un `Flow`, et la liste se met à jour pendant la saisie.
2. **Écran des favoris.** Un écran, ou un filtre sur la liste, qui affiche seulement les albums enregistrés. Les favoris ont déjà leur propre table, donc c'est une requête de plus sur ce qui existe.
3. **Synchronisation en arrière-plan.** Mettre à jour les albums une fois par jour avec WorkManager, en Wi-Fi seulement, pour que la liste soit déjà à jour à l'ouverture, même hors ligne.
4. **Pagination, si l'API change.** Aujourd'hui l'API envoie les 5 000 albums d'un coup et Room s'en sort très bien. Si l'API passe en pagination ou si la liste grossit beaucoup, je la chargerais page par page avec Paging 3, en lisant depuis Room.
5. **Mise à jour de la toolchain.** Passer AGP, Kotlin et le targetSdk à 36 dans une PR séparée, en vérifiant au passage les changements de comportement d'Android 16, pour qu'un build cassé soit facile à retrouver.
