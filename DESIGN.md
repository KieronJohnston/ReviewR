App Overview
ReviewR
Kieron Johnston – 2619532

ReviewR, is an app that allows for users to review anime game and movies all in one place. Inspired by MyAnimeList when it comes to certain aspects.
Core functionalities
•	Separate lists for anime, games and movies. These are chosen from a switcher and are then filtered by status tabs such as watching completed and plan to watch.

•	There’s a +1 to update the progress of that list

•	Anime search via MyAnimeList through the tenrai web API which then fills in the title, episode count and the cover. 

•	Add, edit and delete entries. Each have a title, cover picture, star rating out of 5, comment, finish date and progress. Anime has episodes and games have hours

•	Loading, No results, offline and rate limit messages and a retry option

•	A profile page with stats and a “Big 3” favourites one per category and a black and white theme

•	View state is kept in View models and survives screen rotation

•	Entries and downloaded covers stay available while offline


UI/UX Design & The View Layer
   
![My List screen in portrait](images/my-list-portrait.png)

![Add anime screen in portrait](images/add-entry-portrait.png)

![Profile screen in portrait](images/profile-portrait.png)

![Settings screen in portrait](images/settings-portrait.png)

![My List screen in landscape](images/my-list-landscape.png)
 

Compose UI Structure
Each of the screens uses a Material 3 `Scaffold` with a top app bar
•	My List. It’s a drop down type switcher a `PrimaryScrollableTabRow` for statuses and a lazy column of entry and cards each of these show a cover, star, status and a progress bar 
 
•	Add/Edit. A scrolling form built from `OutlinedTextField` `SegmentedButton` `FilterChip` it also has tappable stars with a `Slider` and  `DatePickerDialog`

•	For navigation a `NavigationBar` Switches between both my list and also profile
 
State Hosting
•	Stateless composables acquire data and callbacks exclusively.  They are `EntryCard` `StarRating` `StarRatingInput` `CoverImage` `AddOneButton` `StatusTabs` `Big3Slot` `AnimeSearchSection` `SearchResultRow`

•	Hoisted state is lifted to every screen composable an example is `MyListScreen`. This collects it from its ViewModel and then passes events back as lambdas

•	(Local state) Only short lived UI details will syau inside a composable such as, if a drop down or a dialog is open. Those use `rememberSaveable` so they survive rotation 
Responsive Design
The layout is the same in either portrait or landscape. Each of the screens roll vertically the status tabs scroll sideways to ensure that no content will be cutoff in landscape. Material 3 colour roles clear typography and components keep it fully consistent with android design guidelines

MVVM Architecture and state management
View Model	          State exposed to the ui
`MyListViewModel`	    `StateFlow<MyListUiState>` - Selected type, Selected status and entries
`DetailsViewModel`	  `StateFlow<DetailsUiState>` -  is loading and entry
`EditEntryViewModel`	`EditUiState` `searchQuery` and `searchState` held as a compose `MutableState`
`ProfileViewModel`	  `StateFlow<ProfileUiState>` - name, photo, stats, favourites and picker
`SettingsViewModel`	  `StateFlow<SettingsUiState>` - Theme mode

State during configuration changes
•	ViewModels are kept working across configurations, so their state works through rotation
•	`EditEntryViewModel` uses `MutableState` instead of StateFlow. Google recommends this for text fields because StateFlow updates can make the cursor jump
Unidirectional Data Flow
Tapping +1 on an anime

1.	`AddOneButton` raises `onAddOne`which `MyListScreen` then forwards to `viewModel.addOne(entry)`
2.	The ViewModel launches a background task that calls `EntryDao.addOne` its SQL increments the episode count but wont ever go past the total
3.	Rooms `Flow` emits the updated list
4.	`combine` builds a new `MyListUiState` then the screen recompose with the new progress
Model
•	Local entries are a room entity `Entry` is accessed through `EntryDao`
•	Remote data comes from `AnimeSearchRepository` it wraps the Retrofit `JikanApi` interface and then converts exceptions to a `SearchResult`. Success, offline, TooManySearches or failed
•	When a search result is chosen its details are then copied into the form and the cover is then downloaded into app storage, when its saved the entry is fully offline
•	Small settings (name, photo and theme) are stored in `UserPrefs` and it uses SharedPreferences
Room entity `entries` 

Column	           Type	        Notes
Id	               Int	          Primary key Auto generated
Title	             String	
Type	             MediaType	    Anime, Game or Movie
Status	           EntryStatus	  IN_PROGRESS, COMPLETED, ON_HOLD, DROPPED or PLANNED
coverUri	         String?	      Path to the copied image
Rating	           Float	        0-5 in steps of 0.5
Comment	           String	
dateFinished	     Long?	        Only set when completed
episodesWatched/   Int/Int?       Anime only
/totalEpisodes		    
hoursPlayed	       Int	          Games only
isFavourite	       Boolean	      One per type

JSON received: `GET
https://api.tenrai.org/v1/anime?q=frieren&limit=15&sfw=true`
Navigation and Resilience
Destinations - `list` `profile` `settings` `details/{id}` `edit?id={id}&type={type}`
Argument passing – routes are strings with arguments added when navigating, for example `details/5`or `edit?type=ANIME` these are declared with `navArgument` and read in ViewModel with `SavedStateHandle`
Errors
•	Network failure – caught in the repository is shown as messages with retry
•	Missing entries – shows “couldn’t be found” message
•	Failed picture copies – returns null and shows a letter tile
•	Gap – database writes errors are not caught yet
