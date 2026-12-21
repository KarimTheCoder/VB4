# Vocabulary Builder — Functional & Technical App Description

Comprehensive screen-by-screen functional and technical specification for **Vocabulary Builder** (`Fortitude Learn™`), verified on a physical **Pixel 4** running Android 13 alongside the current repository source.

---

## 1. App Metadata

| Field | Value |
|---|---|
| App Name | Vocabulary Builder (`PRO Vocabulary Builder` on `pro` / `huaweiPro`) |
| Brand | Fortitude Learn™ |
| Package / Application ID | `com.fortitude.apps.vocabularybuilder` (`free` / `huawei`)<br>`com.fortitude.apps.vocabularybuilderPro` (`pro` / `huaweiPro`) |
| Namespace | `com.fortitude.shamsulkarim.ieltsfordory` |
| Version | `4.7` (`versionCode 67`) |
| SDK / Toolchain | `minSdk 26`, `targetSdk 36`, `compileSdk 36`, Java 17, ViewBinding + BuildConfig |
| Orientation | Portrait-locked on `MainActivity`, `PretrainActivity`, `NewTrain`, `TrainFinishedActivity`, `NoWordLeft`, `Practice`, `PracticeFinished` |
| Permissions | `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` (`READ_PHONE_STATE` and `AD_ID` explicitly removed) |
| Walkthrough Device | Google Pixel 4 (`flame`), Android 13, serial `9A161FFAZ001UL` |
| Build Tested | Installed `4.7 (67)` `free` debug build (original device data backed up, cleared for first-run walkthrough, then restored) |
| Walkthrough Date | 2026-12-21 |

---

## 2. Overview & Core Loop

Vocabulary Builder helps learners master **1,417 English exam vocabulary words** sourced from **IELTS, TOEFL, SAT, and GRE** word banks, organized into three difficulty tiers: **Beginner**, **Intermediate**, and **Advanced**.

Each tier follows a **Learn → Recall Quiz → Review** loop:

1. **Pre-Training** displays level progress and an optional Spanish translation toggle before launching a session.
2. **Training (`NewTrain`)** presents a configurable batch of unlearned words (default `3`, configurable `3`–`25`) with syllable breakdown, part of speech, definition, 3 example sentences (2 on the definition card + 1 captioning a visual cue photo), optional Spanish translation, online human audio or offline TTS pronunciation, and bookmarking.
3. **Quiz Selection & Recall**: After studying the batch, the learner picks which words to test (all checked by default) and answers 4-choice multiple-choice questions repeated `N` times per word (default `3`). Wrong answers turn the header red and reopen the word's definition/image card until **Next** is tapped.
4. **Completion & Reinforcement**: Newly learned words are persisted to SQLite (and optionally synced to Firebase Realtime Database for signed-in users). Learners can browse **All Words**, review **Learned** words, bookmark **Favorites**, and run quiz-first **Practice** sessions on either Learned (by level) or Favorite words.

---

## 3. Architecture & Navigation Map

```mermaid
flowchart TD
    Launcher["AppLauncher (LAUNCHER)"] -->|"DB complete"| Main["MainActivity (5-Tab Shell)"]
    Launcher -->|"DB missing / short"| Splash["SplashScreen (DB Init / Repair)"]
    Splash -->|"Success"| Main

    Main --> Home["HomeFragment (Home)"]
    Main --> Words["AllWordsFragment (Words)"]
    Main --> Learned["LearnedFragment (Learned)"]
    Main --> Favorite["FavoriteFragment (Favorite)"]
    Main --> Profile["ProfileFragment (Status / Profile)"]

    Home -->|"Beginner / Intermediate / Advanced card"| Pretrain["PretrainActivity"]
    Learned -->|"START LEARNING (empty level)"| Pretrain
    Pretrain -->|"Settings icon"| Settings["SettingActivity"]
    Profile -->|"Toolbar Settings icon"| Settings

    Pretrain -->|"LEARN"| Train["NewTrain (Study + Quiz)"]
    Train -->|"Complete / Leave (all unchecked)"| TrainDone["TrainFinishedActivity"]
    TrainDone -->|"STUDY MORE"| Train
    TrainDone -->|"Home"| Main

    NoWords["NoWordLeft (code-verified)"] -.->|"Home"| Main
    NoWords -.->|"Reset"| Pretrain

    Learned -->|"FAB Sheet (level practice)"| Practice["Practice (Quiz-First Review)"]
    Favorite -->|"Practice FAB"| Practice
    Practice -->|"Complete"| PracticeDone["PracticeFinished"]
    PracticeDone -->|"PRACTICE AGAIN"| Practice
    PracticeDone -->|"Home"| Main
```

> **Note:** `NoWordLeft` is declared in `AndroidManifest.xml` and handles the "section completed" celebration/reset flow, though `PretrainActivity` currently launches `NewTrain` directly without routing to `NoWordLeft`.

---

## 4. Data Model, Word Banks & Storage

### 4.1 Exam Word Banks & Level Split

Word definitions, syllable spellings, parts of speech, 3 example sentences, and exam labels live in XML string arrays under `app/src/main/res/values/`. Companion Spanish arrays live in `IELTS_SP.xml`, `TOEFL_words_sp.xml`, `SAT_words_sp.xml`, and `GRE_words_sp.xml` (unused legacy Bengali/Hindi XML files also exist in `res/values/`).

Each `*DataSource` (`IELTSDataSource`, `TOEFLDataSource`, `SATDataSource`, `GREDataSource`) splits its bank into three slices using integer percentage truncation (`getPercentageNumber(30, WORD_SIZE)` and `getPercentageNumber(40, WORD_SIZE)`):

| Exam Bank | XML Resource | SQLite DB (`Table`) | Total Words | Beginner (30%) | Intermediate (40%) | Advanced (actual slice / remaining) | `getAdvanceWordCount()` (30%) |
|---|---|---|---|---:|---:|---:|---:|
| **IELTS®** | `IELTS_words.xml` | `IELTSWordDatabase.db` (`beginner_table`) | 368 | 110 | 147 | 111 | 110 |
| **TOEFL®** | `TOEFL_words.xml` | `IntermediateWordDatabase.db` (`Intermediate_table`) | 326 | 97 | 130 | 99 | 97 |
| **SAT®** | `SAT_words.xml` | `SATWordDatabase.db` (`advance_table`) | 392 | 117 | 156 | 119 | 117 |
| **GRE®** | `GRE_words.xml` | `GREWordDatabase.db` (`advance_table`) | 331 | 99 | 132 | 100 | 99 |
| **Total** | | | **1,417** | **423** | **565** | **429** | **423** |

> **Known count discrepancy:** `getAdvanceWords()` slices `beginnerNumber + intermediateNumber .. WORD_SIZE` (**429 words**), while `getAdvanceWordCount()` returns `getPercentageNumber(30, WORD_SIZE)` (**423**). Because `VocabularyRepository.getTotalAdvanceCount()` calls `getAdvanceWordCount()`, both **Beginner** and **Advanced** show `0/423` on `PretrainActivity` (`VB4-046`).

### 4.2 Local Databases

- **Word state DBs:** `IELTSWordDatabase`, `TOEFLWordDatabase`, `SATWordDatabase`, `GREWordDatabase` store per-word position, `FAV` (`"true"`/`"false"`), and `LEARNED` (`"true"`/`"false"`). `DatabaseChecker.isDatabaseLoaded()` checks that every **active** exam table has at least as many rows as its XML array using SQLite `COUNT` queries.
- **Session recap DBs:** `JustLearnedDatabaseBeginner.db`, `JustLearnedDatabaseIntermediate.db`, and `JustLearnedDatabaseAdvance.db` (table `JustLearnedDatabase_table`) are cleared and repopulated at the end of every `NewTrain` session so `TrainFinishedActivity` can display newly learned words and flag the most mistaken word.
- **Legacy naming:** `TOEFLWordDatabase` persists to `IntermediateWordDatabase.db` (`Intermediate_table`); `IELTSWordDatabase` uses `beginner_table`; both `SATWordDatabase` and `GREWordDatabase` use `advance_table`.

### 4.3 Repositories & Shared Preferences

- **`VocabularyRepository`**: Merges words across all 4 data sources in parallel using a 4-thread `ExecutorService` (`invokeAndMerge`). Respects active exam flags (`isIELTSActive`, etc.) when returning counts and lists.
- **`WordRepository`**: Used by `NewTrainViewModel` and `MainActivity`. Fetches unlearned/session words, updates `LEARNED` flags, writes `JustLearnedDatabase*`, and aggregates `FavLearnedState` strings (`"1+0+..."`) for Firebase upload.
- **`AppPreferences`** (`com.example.shamsulkarim.vocabulary`):
  - Session: `wordsPerSession` (default `3` on first run via `SplashScreen`; fallback `5` in getter), `repeatationPerSession` (default `3` via `SplashScreen`; fallback `5` in getter), `level`, `practice` (`"favorite"` or `"learned"`), `language` (`0` = English answers).
  - Exam filters: `isIELTSActive`, `isTOEFLActive`, `isSATActive`, `isGREActive` (all default `true`).
  - Display & audio: `DarkMode` (`0` = Day, `1` = Night, `2` = Follow System), `secondlanguage` (`"english"` / `"spanish"`), `soundState` (`true`), `pronunState` (`true`), `imageQuality` (`1` = Medium; `0` = High, `2` = Low).
  - Scroll/spinner state: `prevWordSelection`, `wordFirstVisiblePos`, `wordFirstOffsetTop`, `prevLearnedSelection`, `recyclerview_last_pos`.
  - User/stats: `isSignedIn`, `userName` (`AppPreferences` defaults to `"Doggo"`, whereas `NewTrainViewModel.getUserName()` and `MainActivity.updateFirebase()` default to `"Boo"`), `totalCorrects`, `MostMistakenWord`, `favoriteWordCount`, `favoriteWrongs`, `mistakeFavorite`.
- **`LocalData`** (`RemindMePref`): Stores `reminderStatus` (`false`), `hour` (`20`), `min` (`0`), and `days` (7-bit weekday bitmask, default `0x7F` = all 7 days).

### 4.4 Cloud Services (Firebase)

- **Firebase Storage** (`gs://fir-userauthentication-f751c.appspot.com`):
  - Visual cue photos: `/{high|medium|low}/{word}.png` (lowercased for IELTS/SAT/GRE; original case for TOEFL in `NewTrainRecyclerView`).
  - Human pronunciation audio: `/audio/{word}.mp3` (always lowercased in `FirebaseAudioRepository`).
- **Firebase Auth & Realtime Database**: Google Sign-In exchanges an ID token for Firebase Auth credentials (`SignInAndSync`). User state is stored under `/{uid}` as `FavLearnedState` strings.

---

## 5. Screen-by-Screen Specification

### 5.1 Launch & Splash

- **Classes / Layouts:** `AppLauncher`, `SplashScreen` · `activity_splash_screen.xml`
- **Behavior:**
  - `AppLauncher` is the `MAIN`/`LAUNCHER` entry point. It applies the saved `DarkMode` setting via `AppCompatDelegate.setDefaultNightMode(...)`, paints the full-bleed blue-to-teal `@drawable/gradient` background with transparent system bars, and calls `DatabaseChecker.isDatabaseLoaded()`.
  - If all active exam tables are complete, it routes straight to `MainActivity`.
  - On first launch or if any active table is short of rows, it opens `SplashScreen`, which runs `AppPreferences.migrateLegacy()`, seeds initial defaults (`wordsPerSession = 3`, `repeatationPerSession = 3`, all 4 exams active, `secondlanguage = "english"`, `DarkMode = 0`), displays a `ThreeBounce` SpinKit indicator and `"We are preparing the app..."` padded above the gesture navigation pill (`VB4-048`), waits `1000 ms`, runs `DatabaseInitializer`, re-verifies all active tables, and transitions to `MainActivity` (or displays `"Database loading failed"` on error).

![Splash screen on first launch](images/app-description/01_splash.png)

---

### 5.2 Main Shell & Bottom Navigation

- **Classes / Layouts:** `MainActivity` · `activity_main.xml`, `bottom_navigation_menu`
- **Behavior:**
  - Hosts a single fragment container (`@id/frag`) and a 5-tab `BottomNavigationView`: **Home** (`navigation_home`), **Words** (`navigation_words`), **Learned** (`navigation_learned`), **Favorite** (`navigation_favorite`), and **Profile** (`navigation_profile`).
  - Defaults to `HomeFragment`. Icons are rendered without text labels (`VB4-053`).
  - Pressing Back requires a **double press within 4 seconds** (`"Press back again to close this app"` toast on first press).
  - If authenticated and online, `onCreate()` starts `FirebaseSyncManager.startAutoSync()` and `onStop()` pushes the latest `FavLearnedState` via `FirebaseRepository.updateUserData()`.

---

### 5.3 Home

- **Classes / Layouts:** `HomeFragment` · `home_fragment.xml` (`pro` overrides in `app/src/pro/res/layout*/home_fragment.xml`)
- **Purpose:** Entry hub to select a vocabulary difficulty tier and view overall learned progress.
- **UI & Behavior:**
  - Displays three equal-height rounded gradient cards stacked top-to-bottom: **ADVANCED**, **INTERMEDIATE**, and **BEGINNER**.
  - Each card includes a `PieView` progress percentage computed off the main thread via integer division `(learned * 100) / total` (so `3/423` still displays `0%`).
  - Tapping a card writes `prefs.setLevel(...)` (`"advance"`, `"intermediate"`, or `"beginner"`) and opens `PretrainActivity`.
- **Quirks:** All three cards use the same gradient background, and the `PieView` track/arc rings are nearly invisible against `@drawable/gradient`, leaving small floating percentage text (`VB4-041`).

![Home screen in Light Mode](images/app-description/02_home.png)

---

### 5.4 Pre-Training

- **Classes / Layouts:** `PretrainActivity` · `activity_start_training.xml`
- **Purpose:** Pre-session staging card showing level progress, a quick Spanish translation toggle, a Settings shortcut, and the **LEARN** launch CTA.
- **UI & Behavior:**
  - Top banner (`purchase_card`): Title `"UNLOCK YOUR FULL POTENTIAL!"`, description advertising ad-free use and dark mode, and a green **BUY** button.
  - Bottom card: Level title (`BEGINNER` / `INTERMEDIATE` / `ADVANCED`), Settings gear icon, `"Speak Spanish? Turn on translation"` switch (`spanish_switch`), `PROGRESS X/Y` text with `RoundCornerProgressBar`, and a purple **LEARN** button that launches `NewTrain` and finishes `PretrainActivity`.
  - Learned/total counts are loaded off the main thread.
- **Quirks:**
  - On non-`pro` flavors, `initUIElement()` hides `purchaseCard` when `prefs.isPremium()` is true and then immediately sets it back to `VISIBLE`. Tapping **BUY** only shows `"Upgrades are currently unavailable."`, even though dark mode is already free in Settings (`VB4-046`).
  - Both **Beginner** and **Advanced** show `/423` (see Section 4.1).
  - Large vertical gap sits between the top banner and bottom card, and there is no in-screen Back arrow (`VB4-046`).

![Beginner Pre-Training screen](images/app-description/03_pretrain_beginner.png)

---

### 5.5 Training Session (`NewTrain`)

- **Classes / Layouts:** `NewTrain`, `NewTrainViewModel`, `TrainUiState`, `NewTrainRecyclerView` · `activity_new_train.xml`, `train_english_only.xml`, `image_from_server.xml`
- **Purpose:** Guides learners through studying a batch of unlearned words, choosing which to test, and passing a repeated 4-choice quiz.
- **Phases & UI:**
  1. **Study Card Phase:**
     - Purple header with white `RoundCornerProgressBar` (`progress_1`, faint `0x33FFFFFF` track; `VB4-060`), word card showing the current word (with Spanish translation underneath when Spanish mode is ON), and a circular **Next (`→`)** FAB wrapped in a radial countdown ring (`train_fab_progress`).
     - **Next-button cooldown:** `TrainUiState.alreadyClicked` initializes to `true`, so the **first tap** on `→` immediately advances and starts a 5-second `CountDownTimer` filling and resetting the ring. During the cooldown, taps are ignored until the timer completes and sets `alreadyClicked = true` again (`VB4-040`).
     - **Definition card** (`train_english_only.xml`): Syllable breakdown, part of speech, **speaker button** (plays Firebase MP3 via `PronunciationPlayer` with `prepareAsync()`, or offline `TtsController` when offline/disabled), **favorite bookmark button** (writes directly to the word's SQLite DB), definition, and Example 1 + Example 2.
     - **Visual cue card** (`image_from_server.xml`): Photo downloaded from Firebase Storage, Example 3 caption underneath, an **image quality** overlay (`High` / `Medium` / `Low`) with a sliders icon that cycles `imageQuality` in preferences, and a **Report a mistake** link that opens an email intent to `fortitudedevs@gmail.com` pre-filled with word metadata, flavor, version name, and version code.
     - When offline, the photo area shows the sad-rabbit illustration and `"No internet connection. Cannot load the image"`.
  2. **Vocabulary Selection Dialog:**
     - After the last study word, an `AlertDialog` titled `"Which vocabularies do you want to test?"` lists the session words with all checkboxes pre-checked.
     - Tapping **DONE** quizzes only the checked words. If **all** words are unchecked, the session marks all words from the original batch as learned and jumps directly to `TrainFinishedActivity`.
  3. **Quiz Phase:**
     - Header remains purple initially, turns **green** on a correct answer (with `"Correct!"` toast and `R.raw.correct`), and turns **red** on a wrong answer (with `R.raw.incorrect` and `"Wrong answer"` / `"Wrong answer again"` / `"Oh no! Wrong answer"` toast).
     - Displays 4 unique multiple-choice answer cards (`answer_card1`–`answer_card4`). Distractors are drawn from remaining unlearned words in the level first, then filled from the full level vocabulary if fewer than 4 unlearned words remain.
     - On a **wrong answer**, the answer cards hide, the word's full definition + visual cue card slides in, and the **Next** FAB scales back into view so the learner can review before returning to the quiz.
     - Session ends when `totalCycle == FIVE_WORD_SIZE * repeatPerSession`, saving learned status, `JustLearnedDatabase*`, `MostMistakenWord`, and counters, then transitioning after a `200 ms` delay (`VB4-019`).
  4. **Leave Confirmation Dialog:**
     - Back press opens `"Do you want to leave this session, {userName}?"` with **STAY** and **LEAVE** (`LEAVE` returns to `MainActivity` without saving progress).
- **Quirks:**
  - Leave dialog defaults to `"Boo"` when signed out because `NewTrainViewModel.getUserName()` uses fallback `"Boo"` (unlike `AppPreferences.getUserName()` which defaults to `"Doggo"`).
  - Image quality overlay (`Medium` / `Low` / `High`) has no scrim pill and can blend into busy or dark photos (`VB4-043`; see Spanish study capture in Section 6.2).
  - Unused header speaker button (`trainSpeakerIcon`) stays invisible and still contains a duplicate `downloadAudio(word)` call (`VB4-054`).
  - `NewTrain` quiz header currently resets to English-only via `binding.trainWord.setText(word.getWord())` (see Section 6.2).

| Study Card | Vocab Selection Dialog |
| :---: | :---: |
| ![Training study card for Defense](images/app-description/04_train_study_card.png) | ![Which vocabularies do you want to test dialog](images/app-description/05_train_vocab_dialog.png) |

| Quiz Question | Wrong-Answer Review | Leave Session Dialog |
| :---: | :---: | :---: |
| ![Training 4-choice quiz](images/app-description/06_train_quiz.png) | ![Training wrong answer review](images/app-description/07_train_quiz_wrong_review.png) | ![Training leave confirmation dialog](images/app-description/08_train_leave_dialog.png) |

---

### 5.6 Training Finished & All Words Learned

- **Classes / Layouts:** `TrainFinishedActivity`, `TrainFinishedWordRecyclerView` · `activity_train_finished.xml`
- **Behavior:**
  - Plays `R.raw.train_finished` (when sound is ON).
  - Displays `"Session Completed!"`, `"{N} new words learned!"`, and a gradient **Support Us** card linking to the app's Play Store (or AppGallery on `huawei`) listing.
  - Lists **Learned words** (excluding the most mistaken word) via `TrainFinishedWordRecyclerView`, each with a **Favorite** bookmark toggle and **UNLEARN** action.
  - If at least one mistake occurred, reveals the **Most mistaken word** card at the bottom with its own Favorite toggle and **UNLEARN** button.
  - Bottom bar provides a **Home** icon button (`MainActivity`) and **STUDY MORE** (`NewTrain`).
- **Code-Verified Screen — `NoWordLeft` (`activity_no_word_left.xml`):**
  - Displays level-colored Comfortaa typography (`Congratulations!`, `You've learned all the words of this section`, `So proud of you!`), level-specific rabbit artwork (`beginner_no_words`, `intermediate_no_words`, `advance_no_words`), **Home**, and **Reset** (`prefs.setLevelProgress(level, 0)` → `PretrainActivity`). Currently not invoked directly by `PretrainActivity`.

![Training Finished screen showing Learned words and Most mistaken word](images/app-description/09_train_finished.png)

---

### 5.7 All Words

- **Classes / Layouts:** `AllWordsFragment`, `WordRecyclerViewAdapter`, `CustomFilter` · `fragment_new_word.xml`
- **Purpose:** Full searchable directory of vocabulary words for the selected difficulty tier.
- **UI & Behavior:**
  - Top purple bar embeds a `FloatingSearchView` (`mSearch`) with a level spinner (`Beginner` / `Intermediate` / `Advance`) positioned inside the right side of the search bar.
  - Loads the selected level off the main thread and restores scroll position (`prevWordSelection`, `wordFirstVisiblePos`, `wordFirstOffsetTop`).
  - Word cards show **syllable word**, **part of speech**, **speaker button** (Firebase MP3 or offline TTS), **favorite bookmark**, **definition**, and **1 example sentence** (`card_example1`).
  - Typing in the search bar hides the level spinner and filters cards live via `CustomFilter`. Non-matching queries display `"No words found"`.
  - Clearing search restores the level spinner and hides the empty state.
- **Quirks:** Spanish translation toggle does **not** apply to list cards (`VB4-047`, see Section 6.2). Speaker and favorite icons are under 48 dp and lack `contentDescription` (`VB4-053`).

| Beginner Word List | Search Results (`"ab"`) | Empty Search (`"abzzzzz"`) |
| :---: | :---: | :---: |
| ![All Words Beginner list](images/app-description/10_words_beginner.png) | ![All Words search results for ab](images/app-description/11_words_search_results.png) | ![All Words no words found state](images/app-description/12_words_search_empty.png) |

---

### 5.8 Learned

- **Classes / Layouts:** `LearnedFragment`, `WordRecyclerViewAdapter` · `fragment_learned_words.xml`
- **Purpose:** Shows all learned words for the selected difficulty tier and launches level-specific Practice reviews.
- **UI & Behavior:**
  - Same `FloatingSearchView` + level spinner header and 1-example word cards as **All Words**.
  - **Populated state:** Shows a floating **Practice FAB** that hides on scroll down and returns on scroll up. Tapping it opens a `MaterialSheetFab` menu with **Advance**, **Intermediate**, and **Beginner** shortcuts. Each option checks the target level's actual learned count (`>= 1`) before launching `Practice` in `"learned"` mode (otherwise shows `"No learned words in this level"`).
  - **Empty state:** Displays the hatching-rabbit illustration, `"You haven't learned any words in this level yet."`, and a purple **START LEARNING** button that opens `PretrainActivity` for that level.
  - Non-matching search queries on a populated level display `"No words found"`.
- **Quirks:** List cards stay English-only when Spanish mode is ON (`VB4-047`).

| Learned Words (Beginner) | Practice FAB Sheet | Empty Level (Intermediate) |
| :---: | :---: | :---: |
| ![Learned Beginner list](images/app-description/13_learned_populated.png) | ![Learned MaterialSheetFab menu](images/app-description/14_learned_fab_sheet.png) | ![Learned empty state](images/app-description/15_learned_empty.png) |

---

### 5.9 Favorite

- **Classes / Layouts:** `FavoriteFragment`, `FavoriteRecyclerViewAdapter`, `CustomFilterFavorite` · `fragment_favorite_words.xml`
- **Purpose:** Dedicated list of bookmarked words across all levels and active exam banks, with quick search and Practice launch.
- **UI & Behavior:**
  - Search bar (`mSearch`) without a level spinner (shows favorites across all levels).
  - **Populated state:** Unlike **All Words** and **Learned**, Favorite cards render **all 3 example sentences** alongside the syllable word, part of speech, speaker icon, and filled bookmark icon. Tapping the bookmark immediately removes the card from the list (with `NO_POSITION` guard).
  - **Empty state:** Displays the rabbit-with-egg illustration and `"You don't have any favorite words"`.
  - **Practice FAB** stays visible on scroll up and hides on scroll down. Requires at least 1 favorite word (`"At least one word needed"` toast when empty) and launches `Practice` in `"favorite"` mode.
- **Quirks:** Cards stay English-only when Spanish mode is ON (`VB4-047`). Offline TTS callback (`onMethodCallback`) contains a leftover debug toast `"Hello there, this is a callback"`.

| Empty State | Populated State (3 Example Sentences) |
| :---: | :---: |
| ![Favorite empty state](images/app-description/16_favorite_empty.png) | ![Favorite populated cards](images/app-description/17_favorite_populated.png) |

---

### 5.10 Practice Session & Practice Finished

- **Classes / Layouts:** `Practice`, `PracticeViewModel`, `PracticeUiState`, `PracticeFinished`, `PracticeFinishedViewModel` · reuses `activity_new_train.xml`, `activity_practice_finished.xml`
- **Purpose:** Quiz-first spaced repetition review for **Favorite** or **Learned** words (by level).
- **Behavior:**
  - Starts immediately in the **Quiz phase** (`showCycle = FIVE_WORD_SIZE`) with the **Next** FAB hidden.
  - Builds 4 unique multiple-choice answers per question, pulling distractors from the practiced set first and filling from the level vocabulary (or all levels for Favorite) when fewer than 4 words are practiced.
  - **Wrong answer:** Header turns red, plays `R.raw.incorrect`, shows `"Wrong answer"` / `"Wrong answer again"` / `"Oh no! Wrong answer"` toast, hides answer cards, displays the definition + visual cue card, and shows the **Next** FAB to return to the quiz.
  - **Correct answer:** Header turns green, plays `R.raw.correct`, shows `"Correct!"` toast, and advances.
  - **Leave dialog:** Uses `AppPreferences.getUserName()` (defaults to `"Doggo"` when signed out) with **STAY** / **LEAVE**.
  - **Practice Finished:** Displays `"Session Completed!"`, properly pluralized `"{N} word was reviewed"` / `"{N} words were reviewed"`, the **Support Us** card, **Home**, and **PRACTICE AGAIN**.
- **Quirks:** Reuses `NewTrain`'s faint `0x33FFFFFF` progress bar (`VB4-060`) and `image_from_server.xml` quality overlay (`VB4-043`). Offline TTS callback retains the debug toast `"Hello there, this is a callback"`.

| Quiz-First Screen | Wrong-Answer Review | Leave Dialog (`Doggo`) | Practice Finished |
| :---: | :---: | :---: | :---: |
| ![Practice quiz screen](images/app-description/18_practice_quiz.png) | ![Practice wrong answer review](images/app-description/19_practice_wrong_review.png) | ![Practice leave dialog](images/app-description/20_practice_leave_dialog.png) | ![Practice finished screen](images/app-description/21_practice_finished.png) |

---

### 5.11 Profile / Status

- **Classes / Layouts:** `ProfileFragment`, `NotificationScheduler`, `AlarmReceiver`, `LocalData` · `fragment_profile_fragment.xml`, `reminder_days.xml`
- **Purpose:** Support, sharing, study reminder scheduling, social links, and Settings entry point.
- **UI & Behavior:**
  - Toolbar titled **`Status`** (bottom nav tab label is `Profile`) with a text-only **SHARE** button (shares store URL via `ACTION_SEND`) and a **Settings gear** icon.
  - **Support Us card:** Gradient rounded card opening the Play Store / AppGallery rating page.
  - **Report a Bug / Get Support banner:** Full-bleed green rectangle opening an email intent to `fortitudedevs@gmail.com` with subject `VB4 - FL: <flavor> VN: <versionName> VC: <versionCode>`.
  - **Set a Reminder to Study:**
    - Switch (`alarm_switch`) requests `POST_NOTIFICATIONS` on Android 13+ before enabling.
    - Displays formatted time (default `08:00 PM`).
    - 7 weekday toggle chips (`Mo`–`Su`) backed by a bitmask in `RemindMePref`. Attempting to uncheck the last active day reverts the chip and shows `"Pick at least one day"`.
    - When OFF, `SET TIME` and day chips are dimmed (`alpha = 0.4f`) and disabled. When ON, tapping **SET TIME** opens `TimePickerDialog` (`CompactTimePickerTheme`) and reschedules via `AlarmManager.setInexactRepeating(...)`.
  - **Follow Us on Social Media:** Large Facebook and Instagram icon tiles linking to Fortitude Learn's pages.
- **Quirks:** Entire layout fits on a single Pixel 4 screen. Title mismatch (`Status` vs. `Profile`), full-bleed green banner contrast, text-only `SHARE`, oversized social tiles (`VB4-049`), and small day chips/switches (`VB4-053`).

| Reminder OFF (Default) | Reminder ON (Permission Granted) | Time Picker Dialog |
| :---: | :---: | :---: |
| ![Profile Status screen with reminder off](images/app-description/22_profile_status.png) | ![Profile Status screen with reminder on](images/app-description/23_profile_reminder_on.png) | ![Reminder TimePickerDialog](images/app-description/24_profile_time_picker.png) |

---

### 5.12 Settings

- **Classes / Layouts:** `SettingActivity`, `SettingViewModel`, `SettingsSnapshot`, `SettingsUiState`, `SignInAndSync` · `activity_new_setting.xml`
- **Purpose:** Configures active exam banks, translation language, Google account sign-in/sync, theme, session length, repetition count, and audio preferences.
- **UI & Controls (Top → Bottom):**
  1. **Choose Preferred Vocabulary:** Checkboxes for **IELTS®**, **TOEFL®**, **SAT®**, and **GRE®** (at least one must stay checked; `SettingViewModel` restores the checkbox and shows an error toast if the user tries to uncheck the last one).
  2. **Tap to Choose a Translation Language:** Pill button toggling **SPANISH** (`secondlanguage = "spanish"` / `"english"`). Note explaining funding limits for adding more languages.
  3. **Account / Sign-In Card:** Shows `"Doggo"` and `"Sign in to save your progress"` when signed out, with a **SIGN IN** button (hidden on `huawei` flavor). Signing in uses Google Sign-In + Firebase Auth (`SignInAndSync`), downloads cloud progress, and prompts `"Saved progress on the cloud found!"` to overwrite local SQLite state.
  4. **Restore purchase:** Card wired to show `"Restore is unavailable"` toast.
  5. **Theme:** Dropdown spinner with **Day**, **Night**, and **Follow System** (applies immediately via `AppCompatDelegate.setDefaultNightMode`).
  6. **Words Per Session:** Dropdown (`25`, `20`, `15`, `10`, `5`, `4`, `3`).
  7. **Repetition:** Dropdown (`25`, `20`, `15`, `10`, `5`, `4`, `3`).
  8. **Sound:** Switch toggling quiz/completion SFX (`R.raw.correct`, `R.raw.incorrect`, `R.raw.train_finished`).
  9. **Pronunciation:** Switch toggling real human audio (online MP3) vs. offline TTS engine.
  10. **Privacy Policy:** Opens `https://banglish1.wixsite.com/vbprivacypolicy` in a browser.
  11. **Version label:** Displays `BuildConfig.VERSION_NAME` (`4.7`).
  12. **Pinned bottom `SAVE` button:** Closes Settings and starts `MainActivity`. Toolbar back arrow finishes Settings directly.
- **Hidden / Collapsed Control:** `activity_new_setting.xml` contains an **Image Quality** card (`cardView6` / `image_quality_spinner`) wired in `SettingActivity.java`, but its inner `ConstraintLayout` has `android:layout_height="0dp"`, so the card is invisible at runtime. Image quality can currently only be toggled from the sliders icon on the study photo card.

| Settings Top (Light) | Settings Bottom (Light) |
| :---: | :---: |
| ![Settings top in Light Mode](images/app-description/26_settings_top.png) | ![Settings bottom in Light Mode](images/app-description/27_settings_bottom.png) |

---

## 6. Cross-Cutting Features

### 6.1 Appearance & Dark Mode

- Controlled via `DarkMode` preference (`0` = Day, `1` = Night, `2` = Follow System) and applied on launch (`AppLauncher`, `SplashScreen`) and immediately on selection (`SettingActivity`).
- `StatusBarBlend` paints the status bar and extends edge-to-edge headers on `MainActivity` fragments, `NewTrain`, `Practice`, `SettingActivity`, and finished screens.
- Dark theme palette lives in `res/values-night/colors.xml` (with `pro` overrides in `app/src/pro/res/values-night/colors.xml`).

| Settings (Night Mode) | Home (Night Mode) |
| :---: | :---: |
| ![Settings in Night Mode](images/app-description/28_dark_settings.png) | ![Home in Night Mode](images/app-description/29_dark_home.png) |

---

### 6.2 Spanish Translation Mode

- Can be toggled from either **Pretrain** (`spanish_switch`) or **Settings** (**SPANISH** button). Both write `secondlanguage` (`"spanish"` / `"english"`).
- **Where Spanish renders:**
  - `NewTrain` **study cards** and **wrong-answer review cards** show the Spanish word beneath the English header (`Harsh / Duro`), plus Spanish definition and Spanish translations beneath all 3 example sentences.
  - `Practice` **study/review cards** share `NewTrainRecyclerView`, so definitions and examples also render Spanish.
- **Where Spanish does NOT render:**
  - `NewTrain` **quiz header** calls `binding.trainWord.setText(viewModel.fiveWords.get(viewModel.quizCycle).getWord())` (English-only).
  - **All Words**, **Learned**, and **Favorite** list cards remain English-only (`VB4-047`).
  - Multiple-choice quiz answers remain English definitions unless `languageId != 0` (no live UI toggle currently changes `KEY_LANGUAGE` from `0`).

| Spanish Study Card (`Medium` overlay visible on dark trees) | Spanish Train Quiz Header (English-only) | Words List with Spanish ON (English-only) |
| :---: | :---: | :---: |
| ![Spanish Train study card](images/app-description/30_spanish_train_study.png) | ![Spanish Train quiz header](images/app-description/31_spanish_train_quiz.png) | ![Words list staying English-only with Spanish ON](images/app-description/32_spanish_words_english_only.png) |

---

### 6.3 Audio & Pronunciation

- **Human Audio (default ON when online):** `FirebaseAudioRepository` downloads `/audio/{word}.mp3` to a temp file; `PronunciationPlayer` uses `MediaPlayer.prepareAsync()` on a single reusable instance, releasing the previous player and re-enabling the speaker button on completion/error.
- **Offline TTS:** When offline or when **Pronunciation** is toggled OFF in Settings, `TtsController` (`Locale.US`, `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`) speaks the word on device.
- **Quiz & Completion SFX:** `QuizSoundPlayer` plays `R.raw.correct`, `R.raw.incorrect`, and `R.raw.train_finished` when `soundState` is `true`, safely skipping if `MediaPlayer.create()` returns null and releasing after playback.

---

### 6.4 Study Reminders

- Scheduled by `NotificationScheduler.setReminder()` using `AlarmManager.setInexactRepeating()` (`INTERVAL_DAY`) on notification channel `"NotificationScheduler"` (`IMPORTANCE_HIGH`). Does **not** declare `USE_EXACT_ALARM`.
- `AlarmReceiver` is disabled in the manifest by default and enabled via `PackageManager.setComponentEnabledSetting()` only while reminders are active.
- On `BOOT_COMPLETED`, `AlarmReceiver` reschedules the alarm if `reminderStatus` is `true`. On alarm trigger, it checks `localData.isReminderDay(Calendar.DAY_OF_WEEK)` against the saved 7-bit weekday mask before posting `"Vocabulary Builder" / "Come on! Let's learn some vocabulary"`.

---

### 6.5 Cloud Sync & Authentication (Code-Verified)

- **Sign-In:** `SettingActivity` launches Google Sign-In via `ActivityResultContracts.StartActivityForResult`; `SignInAndSync` passes the Google ID token to Firebase Auth. On success, `getFirebase()` listens under `/{uid}` and prompts `"Saved progress on the cloud found!"` to run `syncSQL()`.
- **Auto-Sync:** `MainActivity.onCreate()` starts `FirebaseSyncManager` when authenticated and online; `onStop()` writes the latest `FavLearnedState` back to `/{uid}`.
- **Known risk:** `SignInAndSync` expects a fixed 9-child snapshot (`strData[9]`), parses cloud counts with `Integer.parseInt`, and can attempt to show dialogs if `SettingActivity` is finishing (`VB4-010`).

---

## 7. Product Flavors Comparison

Defined in `app/build.gradle` under `flavorDimensions "version"`:

| Flavor | App Name | Application ID | `versionNameSuffix` | `PretrainActivity` `purchaseCard` | Settings Sign-In Card | Store / Share / Rate URL |
|---|---|---|---|---|---|---|
| **`free`** | Vocabulary Builder | `com.fortitude.apps.vocabularybuilder` | *(none)* | Always forced `VISIBLE` (even if `isPremium()`) | Visible | Google Play (`vocabularybuilder`) |
| **`pro`** | PRO Vocabulary Builder | `com.fortitude.apps.vocabularybuilderPro` | `" pro"` | `GONE` | Visible | Google Play (`vocabularybuilderPro`) |
| **`huawei`** | Vocabulary Builder | `com.fortitude.apps.vocabularybuilder` | `" H+"` | Always forced `VISIBLE` | Hidden (`userStatus` `GONE`) | Huawei AppGallery (`C102022895`) |
| **`huaweiPro`** | PRO Vocabulary Builder | `com.fortitude.apps.vocabularybuilderPro` | `" H+ PRO"` | Always forced `VISIBLE` (check != `"pro"`) | Visible | Google Play (`vocabularybuilderPro` fallback branch) |

Notable flavor resource differences:
- `app/src/pro/` includes its own `google-services.json`, launcher icons, `home_fragment.xml` variants, `values-night/colors.xml`, and `AndroidManifest.xml` (note: `pro/AndroidManifest.xml` still references legacy `.ui.SettingActivity` instead of `.ui.viewmodel.SettingActivity`).
- `app/src/huaweiPro/res/values/strings.xml` restricts `words_per_session_array` to `5`, `4`, `3` (vs. `25` down to `3` in `main` and `pro`).

---

## 8. Known Quirks, Disabled Controls & Tracked Tickets

All open, blocked, and skipped defects are tracked in [project-management.md](project-management.md).

| Ticket / Ref | Status | Summary |
|---|---|---|
| [VB4-010](project-management.md#vb4-010) | Open (P2) | Sign-in sync assumes fixed `strData[9]` cloud shape and can crash on dirty Firebase data or finishing Settings dialog |
| [VB4-019](project-management.md#vb4-019) | Blocked (P1) | Last-answer leave race during the 200 ms finish delay in `NewTrain` / `Practice` |
| [VB4-040](project-management.md#vb4-040) | Skipped (P1) | `NewTrain` Next FAB starts a 5 s cooldown ring after each advance with no label explaining the wait |
| [VB4-041](project-management.md#vb4-041) | Skipped (P2) | Home `PieView` rings are faint/invisible and integer division shows `0%` for `3/423` |
| [VB4-043](project-management.md#vb4-043) | Skipped (P2) | Study image quality overlay lacks a scrim pill and is hard to read on dark/busy photos |
| [VB4-046](project-management.md#vb4-046) | Skipped (P2) | Pretrain overwrites `isPremium()`, shows disabled `BUY` button advertising already-free dark mode, shows `/423` for both Beginner & Advanced, and has a large empty gap |
| [VB4-047](project-management.md#vb4-047) | Skipped (P2) | Spanish translation toggle applies to study/review cards only; Words, Learned, and Favorite lists remain English-only |
| [VB4-049](project-management.md#vb4-049) | Skipped (P2) | Profile toolbar reads `Status`, full-bleed green banner below rounded card, text-only `SHARE`, oversized social tiles |
| [VB4-053](project-management.md#vb4-053) | Open (P3) | Accessibility gaps: touch targets under 48 dp, missing/verbose `contentDescription`s, unlabeled bottom nav icons |
| [VB4-054](project-management.md#vb4-054) | Skipped (P3) | Duplicate `downloadAudio(word)` call on unused `trainSpeakerIcon` |
| [VB4-060](project-management.md#vb4-060) | Skipped (P3) | Train and Practice header progress bars use faint `0x33FFFFFF` track |
| *(untracked)* | Observed | `Restore purchase` card in Settings displays `"Restore is unavailable"` toast |
| *(untracked)* | Observed | `Image Quality` card in `activity_new_setting.xml` (`cardView6`) has inner height `0dp`, so it is hidden in Settings |
| *(untracked)* | Observed | Leave dialog greets `"Boo"` in `NewTrain` vs. `"Doggo"` in `Practice` when signed out |
| *(untracked)* | Observed | `onMethodCallback` in `FavoriteFragment` and `Practice` shows debug toast `"Hello there, this is a callback"` on offline TTS |
| *(untracked)* | Observed | `NewTrain` quiz header drops Spanish translation (`binding.trainWord.setText(word.getWord())`) while study/review cards keep it |
