# VB4 project management

Crash and UI investigation board for Vocabulary Builder 4.7. Each finding from the Pixel 4 passes is a separate ticket.

**Device:** Pixel 4 (`flame`), Android 13  
**Build tested:** `com.fortitude.apps.vocabularybuilder` 4.7 (67), free debug  
**Last updated:** 2026-12-21

## Board

| Status | Count |
|---|---|
| Open | 2 |
| In progress | 0 |
| Done | 44 |
| Blocked | 1 |
| Skipped | 7 |

### Open

- [VB4-010](#vb4-010) Sign-in sync can crash on dirty Firebase data
- [VB4-053](#vb4-053) Accessibility gaps: touch targets under 48 dp, missing/awkward `contentDescription`s, and icon-only bottom nav

### Blocked

- [VB4-019](#vb4-019) Last-answer leave race during the 200 ms finish delay

### Skipped

- [VB4-040](#vb4-040) `NewTrain` Next button silently starts a 5 s timer and requires a second tap
- [VB4-041](#vb4-041) Home `PieView` progress rings are invisible and integer division keeps 3/423 words at 0%
- [VB4-043](#vb4-043) Study image quality overlay lacks scrim pill and is unreadable on dark/busy photos
- [VB4-046](#vb4-046) Pretrain overwrites `isPremium()` visibility, shows dead `BUY` CTA advertising free dark mode, and has large empty void
- [VB4-047](#vb4-047) Spanish translation toggle does not apply to Words, Learned, or Favorite lists
- [VB4-049](#vb4-049) Profile layout inconsistencies (`Status` title, full-bleed green banner, unchecked day chip transition, oversized social tiles)
- [VB4-054](#vb4-054) Duplicate `downloadAudio(word)` call on `NewTrain` speaker click

### Done

- [VB4-001](#vb4-001) Practice crashes when a learned level has 1–3 words
- [VB4-002](#vb4-002) Train quiz crashes when 1–3 unlearned words remain
- [VB4-003](#vb4-003) Learned practice buttons ignore the target level’s word count
- [VB4-004](#vb4-004) `MediaPlayer.create()` can return null, then `.start()`
- [VB4-005](#vb4-005) Delayed handlers can run after Train/Practice is destroyed
- [VB4-006](#vb4-006) Short SQLite load can index past learned/favorite state
- [VB4-007](#vb4-007) Spanish path can NPE on null `wordSL`
- [VB4-008](#vb4-008) Unfavorite uses adapter position after `remove`
- [VB4-009](#vb4-009) Word adapters click with `NO_POSITION`
- [VB4-011](#vb4-011) Fragment `binding = null` while scroll/search/picker still runs
- [VB4-012](#vb4-012) `MediaPlayer.prepare()` on the main thread
- [VB4-013](#vb4-013) Full vocabulary load on the main thread
- [VB4-014](#vb4-014) Train finished `parseInt` and null favorite fields
- [VB4-015](#vb4-015) Audio temp file can stay null
- [VB4-016](#vb4-016) Practice timer keeps running after the activity is gone
- [VB4-017](#vb4-017) Re-favorite uses `word.level`, which is often null
- [VB4-018](#vb4-018) Train `mistakeCollector` can go out of range after a subset pick
- [VB4-037](#vb4-037) Wrong answer in `NewTrain` leaves quiz answer cards stacked over the definition and image
- [VB4-038](#vb4-038) Dark mode `values-night/colors.xml` breaks contrast on colored cards, reminder switch, and spinners
- [VB4-039](#vb4-039) `WordRecyclerViewAdapter` binds a new `TextToSpeech` engine per ViewHolder
- [VB4-042](#vb4-042) Toolbar titles peek behind `FloatingSearchView` in Words and Favorite (plus unused `RecyclerView`)
- [VB4-044](#vb4-044) Learned `MaterialSheetFab` menu has low-contrast black text/icons on purple and misaligned FABs
- [VB4-045](#vb4-045) Words search lacks empty state, drops clear/back icons when collapsed with long query, and IME pushes bottom nav up
- [VB4-048](#vb4-048) Splash status text overlaps gesture nav bar and Light Mode gesture bar stays black
- [VB4-050](#vb4-050) Train/Practice Finished stale `Correct!` toast overlap, typography mismatch, and `1 words were reviewed` pluralization bug
- [VB4-051](#vb4-051) Settings visual polish (cyan checkboxes, spinner alignment, faint Privacy Policy, floating `SAVE`, missing back arrow/version)
- [VB4-052](#vb4-052) UI copy typos, leaked placeholder usernames (`Doggo`/`Boo`), and vocabulary data defects
- [VB4-020](#vb4-020) Home launch with pronunciation arrays
- [VB4-021](#vb4-021) Words, Learned, Favorite, Profile, Settings screens
- [VB4-022](#vb4-022) Spanish train with 3 words per session
- [VB4-023](#vb4-023) Finish train with sound on
- [VB4-024](#vb4-024) Unfavorite the last favorite
- [VB4-025](#vb4-025) Favorite practice with fewer than 5 words
- [VB4-026](#vb4-026) Favorite practice with enough words
- [VB4-027](#vb4-027) Beginner learned practice with enough words
- [VB4-028](#vb4-028) Practice with 0 learned words
- [VB4-029](#vb4-029) Train with 0 words left
- [VB4-030](#vb4-030) Leave train or practice mid-session
- [VB4-031](#vb4-031) Fling a list, then switch tabs
- [VB4-032](#vb4-032) Search, then tap favorite
- [VB4-033](#vb4-033) Rotate during train
- [VB4-034](#vb4-034) Back during launch
- [VB4-035](#vb4-035) Reminder broadcast
- [VB4-036](#vb4-036) Google sign-in, then cancel

---

## Open tickets

### VB4-010

**Sign-in sync can crash on dirty Firebase data**

| Field | Value |
|---|---|
| Status | Open |
| Priority | P2 |
| Type | Crash risk |
| Device result | Sign-in cancel held; dirty cloud node not tested |

**What happens**  
Sync assumes a fixed `strData[9]`, calls `Integer.parseInt` on cloud strings, and can show a dialog after Settings is finishing (`BadTokenException`). A non-String child can throw `DatabaseException` on the main thread.

**Reproduce**  
Settings → Google sign-in on an account whose Firebase node has a missing, non-numeric, or non-String learned field. Or sign in, then Back before the sync dialog.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/utility/signin/SignInAndSync.java`

---

### VB4-039

**`WordRecyclerViewAdapter` binds a new `TextToSpeech` engine per ViewHolder**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Performance |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`WordViewHolder` declares and instantiates its own `final TextToSpeech tts`, triggering 6+ back-to-back `Trying to start connection to TTS engine` binds within 230 ms when opening `All Words` (37 total binds across one short test pass).

**Fix**  
`WordViewHolder` no longer creates a `TextToSpeech` engine. Offline speaker taps still go through the fragment `TtsController` on All Words and Learned.

**Retest**  
On Pixel 4 with the 21:56 build: opening Words, then Learned, logged one `Trying to start connection to TTS engine` bind per screen, and scrolling did not add more. Online speaker taps on Words and Learned played pronunciation. Offline speaker taps spoke through the fragment TTS path. Favorite toggle still changed the icon on both lists. Logcat had no crash.

**Reproduce**  
Clear logcat, open `All Words` or `Learned`, and filter logcat for `Trying to start connection to TTS engine`.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`

---

### VB4-040

**`NewTrain` Next button silently starts a 5 s timer and requires a second tap**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P1 |
| Type | UX |
| Device result | Skipped; treated as intended Train Next behavior |

**What happens**  
The first tap on the `→` button (`train_fab`) starts a 5-second `CountDownTimer`, fills the progress ring, resets the ring back to `0`, and **does not advance** until the user taps a second time—with no text hint or visual cue explaining why. The timer is also not cancelled in `onCleared()` (unlike `PracticeViewModel`).

**Skip**  
This ticket is not treated as an issue. The 5-second Next ring stays as current Train behavior.

**Reproduce**  
Start a `NewTrain` session and tap the `→` button once on any word card.

**Screenshots**  
![NewTrain word card with ring-gated Next arrow button](images/ui-test-2026-12-19/04b_train_word1_loaded.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java` (lines 280–347)

---

### VB4-041

**Home `PieView` progress rings are invisible and integer division keeps 3/423 words at 0%**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI bug |
| Device result | Skipped; Home PieView changes reverted |

**What happens**  
On `Home`, the `PieView` circular track/progress rings are invisible against `@drawable/gradient`, leaving only tiny floating `"0%"` text. After learning 3/423 Beginner words, `(3 * 100) / 423 = 0` keeps Home at `0%` even though `Pretrain` shows `PROGRESS 3/423`. All three cards also use identical gradients with no level differentiation or word-count subtitles.

**Skip**  
This ticket is not treated as an issue. The Home PieView styling and percent rounding were reverted.

**Reproduce**  
Open Home before and after completing a 3-word Beginner session.

**Screenshots**  
![Home Light Mode: invisible PieView rings and identical gradients](images/ui-test-2026-12-19/02_home_light.png)  
![Home after learning 3/423 Beginner words still showing 0%](images/ui-test-2026-12-19/07_home_after_3words.png)

**Files**  
- `app/src/main/res/layout/home_fragment.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/HomeFragment.java`

---

### VB4-042

**Toolbar titles peek behind `FloatingSearchView` in Words and Favorite (plus unused `RecyclerView`)**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UI bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`AllWordsFragment` and `FavoriteFragment` draw `Toolbar` titles (`WORDS`, `FAVORITE`) directly behind the rounded `FloatingSearchView`, leaving pink/red `"W"` and `"F"` letters peeking beside the left edge of the search bar. `fragment_favorite_words.xml` also contains an unused duplicate `<RecyclerView>` with no `id` behind the toolbar.

**Fix**  
Words and Favorite clear the toolbar title after `setSupportActionBar`, so `WORDS`, `FAVORITE`, and the activity label no longer sit under the search bar. The unused id-less Favorite `RecyclerView` is removed from all five size layouts. Learned is unchanged.

**Retest**  
On Pixel 4 with the 01:01 build: Day and Night Words and Favorite showed no `W` / `F` / app-name peek at the left of the search bar. Words search found `De·fense`, the Beginner spinner stayed visible, and Favorite listed a newly favorited `De·fense` card, then returned to the empty state after unfavorite. Learned search bars were unchanged. Logcat had no crash.

**Reproduce**  
Open Words or Favorite tabs and inspect the top-left corner of the rounded search bar.

**Screenshots**  
![All Words: pink 'W' peeking behind left edge of FloatingSearchView](images/ui-test-2026-12-19/08_all_words_beg.png)  
![Favorite: pink 'F' peeking behind left edge of FloatingSearchView](images/ui-test-2026-12-19/10_favorite_populated.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/FavoriteFragment.java`  
- `app/src/main/res/layout/fragment_favorite_words.xml`  
- `app/src/main/res/layout-small/fragment_favorite_words.xml`  
- `app/src/main/res/layout-normal/fragment_favorite_words.xml`  
- `app/src/main/res/layout-large/fragment_favorite_words.xml`  
- `app/src/main/res/layout-xlarge/fragment_favorite_words.xml`

---

### VB4-043

**Study image quality overlay lacks scrim pill and is unreadable on dark/busy photos**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI bug |
| Device result | Skipped; quality overlay left unchanged |

**What happens**  
The `Low` / `Medium` / `High` resolution label and sliders icon sit directly on top of study photos without a semi-transparent pill/scrim backdrop. On busy areas (`Defense` antennas) or dark areas (`Impact` brown hair), the text and icon become difficult or nearly impossible to read.

**Skip**  
This ticket is not treated as an issue. The study image quality overlay stays as current Train behavior.

**Reproduce**  
Open `NewTrain` on `Defense` or `Impact` (especially with quality toggled to `Low`).

**Screenshots**  
![NewTrain Defense: Medium label bleeds into antennas](images/ui-test-2026-12-19/04b_train_word1_loaded.png)  
![NewTrain Impact: dark Low text nearly invisible over brown hair](images/ui-test-2026-12-19/04e_train_word2.png)  
![Dark NewTrain Harsh: Low overlay over branches](images/ui-test-2026-12-19/21_dark_train_word_es.png)

**Files**  
- `app/src/main/res/layout/image_from_server.xml`

---

### VB4-044

**Learned `MaterialSheetFab` menu has low-contrast black text/icons on purple and misaligned FABs**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UI polish |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
The expanded `MaterialSheetFab` menu on `Learned` uses black dumbbell icons and `text_black_87` labels on a medium-dark purple-blue (`colorPrimary`) background, causing poor contrast. Additionally, the `Learned` FAB (`x=[908,1061]`) and `Favorite` FAB (`x=[890,1043]`) are offset horizontally by 18 px, and both sit only 2 px above `BottomNavigationView`.

**Fix**  
Learned sheet labels are white and the row icons use the white `ic_train` drawable. Learned and Favorite FABs both use a 16 dp end margin and a 32 dp bottom margin so they share the same right inset and sit about 16 dp above the bottom nav after the fragment’s 15 dp overlap.

**Retest**  
On Pixel 4 with the 01:13 build: Day and Night Learned sheets showed white Advance / Intermediate / Beginner labels and icons on purple. Beginner started Practice. Intermediate and Advance showed `No learned words in this level` because those levels have no learned words. Learned and Favorite FABs both measured `[890,1890][1043,2053]` with a 40 px gap above the nav. Logcat had no crash.

**Reproduce**  
Open Learned with learned words present and tap the bottom-right treadmill FAB. Compare FAB placement with Favorite.

**Screenshots**  
![Learned MaterialSheetFab menu: black icons and text on purple](images/ui-test-2026-12-19/09b_learned_fab_sheet.png)  
![Favorite FAB sitting 2 px above bottom nav](images/ui-test-2026-12-19/10_favorite_populated.png)

**Files**  
- `app/src/main/res/values/styles.xml`  
- `app/src/main/res/layout/fragment_learned_words.xml`  
- `app/src/main/res/layout-small/fragment_learned_words.xml`  
- `app/src/main/res/layout-normal/fragment_learned_words.xml`  
- `app/src/main/res/layout-large/fragment_learned_words.xml`  
- `app/src/main/res/layout-xlarge/fragment_learned_words.xml`  
- `app/src/main/res/layout/fragment_favorite_words.xml`  
- `app/src/main/res/layout-small/fragment_favorite_words.xml`  
- `app/src/main/res/layout-normal/fragment_favorite_words.xml`  
- `app/src/main/res/layout-large/fragment_favorite_words.xml`  
- `app/src/main/res/layout-xlarge/fragment_favorite_words.xml`

---

### VB4-045

**Words search lacks empty state, drops clear/back icons when collapsed with long query, and IME pushes bottom nav up**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UX |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
- Searching for a query with zero matches shows a blank white void instead of a `"No words found"` state.
- Collapsing/unfocusing `FloatingSearchView` while a long query is entered hides the back/clear icons and leaves truncated query text (`"olutelylongquerytext"`) with no visible clear button.
- The soft keyboard pushes `BottomNavigationView` up above the keyboard, shrinking the visible word list during search.

**Fix**  
Words search now shows a centered `No words found` label when a non-empty query has zero matches. While a query remains, search stays focused so the back arrow, clear button, and full query text stay visible. `MainActivity` uses `adjustNothing`, so the keyboard overlays the lower list and the bottom nav stays at the screen bottom.

**Retest**  
On Pixel 4 with the 01:30 build: Day and Night search `ab` showed matching words, the keyboard overlayed the lower list, and the bottom nav stayed at `y2=2224` on the 2280 px screen. Search `absolutelylongquerytext` showed `No words found`. After unfocus and keyboard dismiss, the back arrow, clear button, and full query stayed visible. Clearing the query restored the Beginner list and spinner. Logcat had no crash.

**Reproduce**  
Words → Search → type `ab` (IME pushes nav bar up), then type `absolutelylongquerytext` (blank screen), then dismiss keyboard/unfocus.

**Screenshots**  
![Words search 'ab': bottom nav pushed above keyboard](images/ui-test-2026-12-19/08e_all_words_search_ab.png)  
![Words search zero results: blank white void](images/ui-test-2026-12-19/08f_all_words_search_long.png)  
![Words collapsed long query: no clear/back button, cropped text](images/ui-test-2026-12-19/08g_all_words_scrolled.png)

**Files**  
- `app/src/main/res/layout/fragment_new_word.xml`  
- `app/src/main/res/layout-normal/fragment_new_word.xml`  
- `app/src/main/res/layout-large/fragment_new_word.xml`  
- `app/src/main/res/layout-xlarge/fragment_new_word.xml`  
- `app/src/main/res/values/strings.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/AndroidManifest.xml` (`MainActivity` `windowSoftInputMode`)

---

### VB4-046

**Pretrain overwrites `isPremium()` visibility, shows dead `BUY` CTA advertising free dark mode, and has large empty void**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | Bug / UX |
| Device result | Skipped; Pretrain BUY card and layout left unchanged |

**What happens**  
- `PretrainActivity.initUIElement()` hides `purchaseCard` when `prefs.isPremium()` is true, then immediately overwrites it to `VISIBLE` for non-`pro` flavors.
- The `BUY` card advertises paid dark mode (even while dark mode is already free and active in Settings) and tapping `BUY` only shows `"Currently upgrade is unavailable."`
- Layout has ~45% empty vertical space, an oversized green `BUY` button (`351×257 px`), uneven indentation (`PROGRESS 0/423` vs `BEGINNER` and `LEARN`), and no back/close arrow.
- Note: both **Beginner** and **Advance** show `0/423` (Intermediate shows `0/565`) — verify if `423` is intended for both.

**Skip**  
This ticket is not treated as an issue. The Pretrain BUY card and layout stay as current behavior.

**Reproduce**  
Home → tap Beginner → tap `BUY`. Repeat in Dark Mode.

**Screenshots**  
![Pretrain Beginner: large void, oversized BUY button, uneven indentation](images/ui-test-2026-12-19/03_pretrain_beginner.png)  
![Pretrain BUY toast: Currently upgrade is unavailable](images/ui-test-2026-12-19/03b_pretrain_buy_toast.png)  
![Dark Pretrain: advertises paid dark mode while dark mode is active](images/ui-test-2026-12-19/20_dark_pretrain_es.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/PretrainActivity.java` (lines 91–99)  
- `app/src/main/res/layout/activity_start_training.xml`

---

### VB4-047

**Spanish translation toggle does not apply to Words, Learned, or Favorite lists**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UX |
| Device result | Skipped; list cards stay English-only with Spanish on |

**What happens**  
Turning on `SPANISH` in Settings or Pretrain shows Spanish translations cleanly in `NewTrain`, but `All Words`, `Learned`, and `Favorite` list cards stay English-only. Either render Spanish in list cards or state in Settings that translation only applies during training/quiz sessions.

**Skip**  
This ticket is not treated as an issue. Words, Learned, and Favorite list cards stay English-only when Spanish is on.

**Reproduce**  
Enable `SPANISH`, then open `All Words`, `Learned`, `Favorite`, and `NewTrain`.

**Screenshots**  
![All Words with Spanish ON: English only](images/ui-test-2026-12-19/16_dark_all_words_es.png)  
![NewTrain with Spanish ON: translations render cleanly](images/ui-test-2026-12-19/21_dark_train_word_es.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-048

**Splash status text overlaps gesture nav bar and Light Mode gesture bar stays black**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | UI polish |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
On `SplashScreen`, `"We are preparing the app..."` sits right on top of the gesture navigation pill bar because no bottom system-bar inset is applied. The `24dp` spinner is also small and low-contrast against the gradient. In Light Mode, the gesture bar background remains solid black under the white bottom navigation bar on `MainActivity` and light activities.

**Fix**  
`SplashScreen` adds the navigation-bar bottom inset to the status text’s existing bottom margin, including when the navigation bar is hidden. The spinner stays constrained above that text, so both sit above the gesture pill. Spinner size/contrast and the Light Mode gesture-bar color were left unchanged.

**Retest**  
On Pixel 4 with the 01:54 build: Splash showed `"We are preparing the app..."` fully above the gesture pill, with the ThreeBounce spinner above the text. Splash then opened Home. Logcat had no crash.

**Reproduce**  
Launch cold on a gesture-nav Android 13 device (first run for Splash).

**Screenshots**  
![SplashScreen: status text collides with gesture pill bar](images/ui-test-2026-12-19/01_splash.png)  
![Home Light Mode: black gesture bar beneath white bottom nav](images/ui-test-2026-12-19/02_home_light.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/SplashScreen.java`

---

### VB4-049

**Profile layout inconsistencies (`Status` title, full-bleed green banner, unchecked day chip transition, oversized social tiles)**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI polish |
| Device result | Skipped; Profile layout left unchanged |

**What happens**  
- Bottom nav labels the tab `Profile`, but the toolbar title reads `Status` (and no stats are shown).
- `Report a Bug` / `Get Support` is a full-bleed green rectangle directly below the rounded, margined `Support Us` card.
- `SHARE` is text-only next to an icon-only Settings gear.
- FB / Instagram cards are oversized (`281×281 px` / ~120 dp each) with flat black logos and large empty space beside them.
- Unchecking the `Mo` reminder day chip showed dark text over a purple fill 400 ms after tap (check state-list transition/tint timing on `reminder_day_fill.xml` and `reminder_day_text.xml`).

**Skip**  
This ticket is not treated as an issue. The Profile layout stays as current behavior.

**Reproduce**  
Open Profile tab; enable reminder switch and tap `Mo` to uncheck.

**Screenshots**  
![Profile tab layout issues](images/ui-test-2026-12-19/12_profile_top.png)  
![Profile unchecked Mo chip captured with dark text on purple](images/ui-test-2026-12-19/12d_profile_alarm_on.png)

**Files**  
- `app/src/main/res/layout/fragment_profile_fragment.xml`  
- `app/src/main/res/layout/reminder_days.xml`  
- `app/src/main/res/color/reminder_day_fill.xml`  
- `app/src/main/res/color/reminder_day_text.xml`

---

### VB4-050

**Train/Practice Finished stale `Correct!` toast overlap, typography mismatch, and `1 words were reviewed` pluralization bug**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UI polish |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
- The final quiz answer's `"Correct!"` toast remains visible on `TrainFinishedActivity` and `PracticeFinished`, overlapping `STUDY MORE` / `PRACTICE AGAIN`.
- `PracticeFinished` displays `"1 words were reviewed"` instead of using `<plurals>`.
- On `TrainFinishedActivity`, the Most Mistaken word (`Defense`, `46px` height) is smaller than Learned words (`Impact`/`Pollution`, `52px`) with a heavier shadow, and the Home circle button is flat/faint compared to `PracticeFinished`'s shadowed button.
- The dark heart icon on the gradient `Support Us` card feels visually heavy compared to white/soft coral.

**Fix**  
`NewTrain` and `Practice` keep the `Correct!` toast and cancel it before the finished activity starts, and again in `onDestroy()`. Mid-session correct answers still show `Correct!`. Plural copy, Train Finished typography, and the Support Us heart were left unchanged.

**Retest**  
On Pixel 4 with the 02:00 build: a Beginner `NewTrain` session whose last answer was correct opened `TrainFinishedActivity` with `STUDY MORE` fully visible and no leftover `Correct!` toast. A 1-word Favorite `Practice` session whose last answer was correct opened `PracticeFinished` with `PRACTICE AGAIN` fully visible and no leftover `Correct!` toast. Mid-session correct answers still showed `Correct!`. Logcat had no crash.

**Reproduce**  
Finish a Beginner `NewTrain` session (with one miss) and a 1-word Favorite `Practice` session.

**Screenshots**  
![TrainFinished: stale Correct! toast and inconsistent word size](images/ui-test-2026-12-19/06_train_finished_top.png)  
![PracticeFinished: 1 words were reviewed and stale Correct! toast](images/ui-test-2026-12-19/11d_practice_finished.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

---

### VB4-051

**Settings visual polish (cyan checkboxes, spinner alignment, faint Privacy Policy, floating `SAVE`, missing back arrow/version)**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | UI polish |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
- Vocabulary checkboxes use cyan/aqua while the rest of the app uses purple-blue (`colorPrimary`).
- `Words Per Session` (`x=852`) and `Repetition` (`x=863`) spinner values are misaligned by 11 px.
- `Privacy Policy` uses small, faint gray text that looks disabled.
- `SAVE` floats over scrolled cards with no backdrop/divider (even though settings already auto-save on change).
- No back arrow in the toolbar and no app version footer.

**Fix**  
Settings checkboxes use `colorPrimary`. Words Per Session and Repetition spinners share the same width and end gravity. Privacy Policy uses `secondary_text_style`. `SAVE` sits on a full-width footer with a top divider. The toolbar shows a back arrow, and the version footer shows `4.7`.

**Retest**  
On Pixel 4 with the 02:12 build, Day and Night: checkboxes were purple-blue, spinner values shared the same right edge, Privacy Policy was readable, `SAVE` stayed on the footer without covering cards, the back arrow returned to Profile, and version `4.7` was visible. Logcat had no crash.

**Reproduce**  
Profile → Settings gear → inspect top and scrolled bottom.

**Screenshots**  
![Settings top: cyan checkboxes and spinner alignment](images/ui-test-2026-12-19/13_settings_top.png)  
![Settings bottom: faint Privacy Policy and floating SAVE](images/ui-test-2026-12-19/13b_settings_bottom.png)

**Files**  
- `app/src/main/res/layout/activity_new_setting.xml`  
- `app/src/main/res/layout-large/activity_new_setting.xml`  
- `app/src/main/res/layout-xlarge/activity_new_setting.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/SettingActivity.java`

---

### VB4-052

**UI copy typos, leaked placeholder usernames (`Doggo`/`Boo`), and vocabulary data defects**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Copy / Data |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
| Location | Current | Suggested |
|---|---|---|
| `strings.xml:16` | `ADVANCE` | `ADVANCED` |
| `strings.xml:35` | `%1$d words were reviewed` | `<plurals>` (`1 word was reviewed`) |
| `ProfileFragment.java:218,225,232` | `"Shearing Option"` | `"Share via"` (visible pre-Android 13) |
| Settings (`Words Per Session`) | `"learn per seesion"` | `"learn per session"` |
| Settings (`Language`) | `"do no see"` / `"Lack of fund"` | `"do not see"` / `"Lack of funds"` |
| Settings (`Pronunciation`) | `"pronunciation(internet required)"` / `"engine(no internet required)"` | Add space before `(` |
| Settings (`Sign in`) | `"Doggo"` / `"Sign-in to save your progress"` | `"Guest"` / `"Sign in to save your progress"` |
| `NewTrainViewModel.java:273` | Default `"Boo"` in Leave dialog | Omit name when signed out |
| Leave dialog buttons | `CANCEL` / `OK` | `STAY` / `LEAVE` (+ ending period) |
| `NewTrain.java:541–542` / `Practice` | `"wrong answer again"` / `"Oh no! wrong answer"` | Consistent sentence case |
| `TrainFinished` / `PracticeFinished` | `"Session \nCompleted!"` / `"please click here"` | Trim trailing space; `"tap here"` |
| `PretrainActivity` | `"Currently upgrade is unavailable."` | `"Upgrades are currently unavailable."` |
| Profile (`Get Support` / `Follow Us`) | `"people that are always here"` / `"Follow Us \non Social Media"` | `"Our team is always here..."` / trim space |
| Learned empty state | `"Look at me! I have not learned any words"` | `"You haven't learned any words in this level yet."` |
| Vocab data (`Un·err·ing·ly`) | `"stuck the chairman in the face."` | `"struck"` |
| Vocab data (`Defense`) | Tanks photo vs `"A thick overcoat..."` caption | Align photo or caption |
| Vocab data (multiple) | Mixed POS (`Adjective`/`Adj.`/`Adj`), missing periods (`Pollution`, `Grace·ful`), `\u00A0` | Normalize POS, punctuation, whitespace |
| Internal (`NewTrainViewModel.java:264`) | `"shit" + "+" + ...` prefix | Use a clean delimiter or JSON |

**Fix**  
User-facing copy was corrected: Home `ADVANCED`, Settings typos and spacing, `Sign in to save your progress`, share chooser `Share via`, leave dialog `STAY` / `LEAVE` with a period, sentence-case wrong-answer toasts, finished-screen `tap here`, Practice plural `1 word was reviewed`, Pretrain upgrade toast, Profile support/follow copy, and the Learned empty state. `Doggo` / `Boo`, vocabulary data, and the internal delimiter were left unchanged.

**Retest**  
On Pixel 4 with the 02:22 build: Home showed `ADVANCED`. Settings showed the corrected session, language, pronunciation, and sign-in lines, with `Doggo` still present. Profile showed the updated Support Us, Get Support, and Follow Us copy. Intermediate Learned showed `You haven't learned any words in this level yet.` Train leave dialog showed `STAY` / `LEAVE` and the period, with `Boo` still in the title. A 1-word Favorite Practice finish showed `1 word was reviewed` and `tap here`. Logcat had no crash.

**Screenshots**  
![Leave dialog showing default username Boo and CANCEL/OK](images/ui-test-2026-12-19/06c_train_leave_dialog.png)  
![All Words Advance: Un·err·ing·ly typo 'stuck'](images/ui-test-2026-12-19/08d_all_words_adv.png)  
![Learned empty state copy](images/ui-test-2026-12-19/09c_learned_empty_int.png)

**Files**  
- `app/src/main/res/values/strings.xml`  
- `app/src/main/res/values/Settings_Activity_String_Values.xml`  
- `app/src/main/res/values/Profile_Fragment_String_Values.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/ProfileFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeFinished.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/PretrainActivity.java`

---

### VB4-053

**Accessibility gaps: touch targets under 48 dp, missing/awkward `contentDescription`s, and icon-only bottom nav**

| Field | Value |
|---|---|
| Status | Open |
| Priority | P3 |
| Type | Accessibility |
| Device result | Audited via `uiautomator dump` on Pixel 4 (`48dp ≈ 112px` at `374 dpi`) |

**What happens**  
- **Touch targets under 48 dp**: `Pretrain` settings gear (`58×58 px`) and `spanish_switch` (`95×57 px`); `NewTrain` `image_quality` (`56×56 px`), speaker & favorite (`94×94 px`); word list speaker & favorite (`94×94 px`), `word_spinner` height (`56 px`); `Profile` day chips (`75×75 px`), `alarm_switch` (`95×57 px`); `Settings` `sound_switch` & `pronun_switch` (`95×57 px`).
- **Missing `contentDescription`**: `Home` cards & `PieView`s, `NewTrain` speaker/favorite, `TrainFinished`/`PracticeFinished` favorite & home buttons, word list speaker/favorite & both FABs, `alarm_switch`, `spanish_switch`.
- **Awkward/verbose `contentDescription`**: `"This is a button to go to settings"` → `"Settings"`; `"This image displays a representation of two person chatting"` → `"Support chat icon"`; `"It is an image of a heart. You could click here to give us a review."` → `"Rate this app"`; `"This is a Instagram icon"` → `"Instagram"`.
- **Icon-only bottom nav**: Enable `labelVisibilityMode="labeled"` so users don't have to guess `≡`, `✓`, and bookmark-star.

**Files**  
- `app/src/main/res/layout/activity_main.xml`  
- `app/src/main/res/layout/activity_start_training.xml`  
- `app/src/main/res/layout/reminder_days.xml`  
- `app/src/main/res/layout/fragment_profile_fragment.xml`  
- `app/src/main/res/layout/image_from_server.xml`

---

### VB4-054

**Duplicate `downloadAudio(word)` call on `NewTrain` speaker click**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P3 |
| Type | Bug |
| Device result | Skipped; unused Train header speaker left unchanged |

**What happens**  
`NewTrain.onClick()` calls `downloadAudio(word)` inside the `if (viewModel.showCycle < viewModel.FIVE_WORD_SIZE + 1)` branch (line 209) and then unconditionally calls `downloadAudio(word)` a second time at line 217, firing two downloads for one tap.

**Skip**  
The duplicate `downloadAudio()` sits on `trainSpeakerIcon`, which never appears. Card speakers stay the live pronunciation path.

**Reproduce**  
Tap `trainSpeakerIcon` during a `NewTrain` session.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java` (lines 202–219)

---

## Blocked tickets

### VB4-019

**Last-answer leave race during the 200 ms finish delay**

| Field | Value |
|---|---|
| Status | Blocked |
| Priority | P1 |
| Type | Crash risk |
| Device result | Incomplete |

**What happens**  
Same handler path as VB4-005. The Pixel 4 run started a train session, but the quiz stalled on a wrong Impact answer, so the finish delay never ran.

**Reproduce**  
Finish the last correct answer, then Back → OK within about 200 ms.

**Blocker**  
A clean last-answer pass now reaches Train finished, but Back after the last correct answer landed after the finished screen was already open. The 200 ms leave window was not hit.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

---

## Done tickets

### VB4-038

**Dark mode `values-night/colors.xml` breaks contrast on colored cards, reminder switch, and spinners**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | UI bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Three color overrides in `values-night/colors.xml` break Dark Mode legibility:
- `primary_text_color_white` is set to `#000000`, flipping text that sits on fixed bright surfaces to black (`Home` card titles while `0%` stays white, `Profile` `Support Us` / `Report a Bug` / `Get Support`, and `Pretrain` `BUY` button).
- `third_background_color` is set to `#000000`, making the `Profile` `alarm_switch` track invisible (black on black) and blending the `SET TIME` band into the background with dim purple text.
- `spinnerColor` is set to `@color/colorPrimary`, making Settings spinner values (`Night`, `3`, `3`) low-contrast purple on dark gray cards.
- Card surfaces (`#121212`) on `#000000` also have very faint separation; a `1dp` border or slightly lighter surface (`#1A1A1E`) would improve hierarchy.

**Fix**  
Night `primary_text_color_white` is `#ffffff`, `third_background_color` matches the dark card gray `#121212`, and `spinnerColor` uses `@color/secondary_text_color`. Pretrain `BUY` still used night `colorOnPrimary` black, so `values-night/themes.xml` now sets `colorOnPrimary` to white. Card surface hierarchy was left unchanged.

**Retest**  
On Pixel 4 with the 21:38 build: Night Home titles, Profile Support/Report/Get Support text, Pretrain `BUY`/`LEARN`, and Settings spinner values were readable, and the reminder switch plus `SET TIME` band were visible. Switching back to Day kept those screens normal. Logcat had no crash.

**Files**  
- `app/src/main/res/values-night/colors.xml`  
- `app/src/main/res/values-night/themes.xml`

---

### VB4-037

**Wrong answer in `NewTrain` leaves quiz answer cards stacked over the definition and image**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P0 |
| Type | UI bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Picking a wrong answer in `NewTrain` reveals `trainRecyclerView` underneath, but all four quiz `answerCard` views stay visible on top of it, obscuring the definition, example sentences, and photo even after animations settle. `Practice` handles the same state cleanly.

`NewTrain.quizWords()` calls `checkingAnswer(v)` (which invokes `wrongAnswerAnimation()` to hide `answerCard1..4`), then immediately calls `cycleQuiz()` on the next line, which calls `setAnswerCardVisible(..., true)` and shows the cards again.

**Fix**  
After `checkingAnswer()`, `cycleQuiz()` now runs only when the tap was not a miss. A miss is an answer-card tap that leaves `IsWrongAnswer` false. The first quiz frame, a correct answer, and Next after a miss still call `cycleQuiz()`.

**Retest**  
On Pixel 4 with the 20:17 build: a Beginner train quiz miss on Defense left the definition, both examples, and the photo fully visible, with no answer cards stacked on top. Next restored the four quiz cards, a correct Defense answer advanced to Impact, and leaving the session returned Home. Logcat had no crash, and `dumpsys activity lastanr` reported no ANR since boot.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`

---

### VB4-018

**Train `mistakeCollector` can go out of range after a subset pick**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
After the vocab dialog, `FIVE_WORD_SIZE` is updated after the first `quizWords()`. A wrong answer writes `mistakeCollector[quizCycle]`. If `quizCycle` ever exceeds the original collector length, that is an `ArrayIndexOutOfBoundsException`.

**Fix**  
Done now applies the checked subset first: `FIVE_WORD_SIZE` is set and `mistakeCollector` is rebuilt to the selected size before `quizWords()`. A wrong answer writes the collector only when `quizCycle` is inside that array. Finish saves the most-mistaken word from the tested subset, then restores the original session list for the learned and just-learned updates.

**Retest**  
On Pixel 4 with the 01:31 build: a Beginner train with one vocab-dialog word unchecked answered one question wrong and finished with no crash. A full 3-word selection also finished after one miss. Logcat had no crash. `dumpsys activity lastanr` still showed the earlier 1:09:44 AM leftover from the VB4-017 crash dialog.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java`

---

### VB4-017

**Re-favorite uses `word.level`, which is often null**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
The re-favorite branch calls `word.level.equalsIgnoreCase(...)`. Data-source words store the exam type in `vocabularyType`; `level` is often null.

**Fix**  
Favorite re-favorite now uses `word.vocabularyType`, matching unfavorite and the Words adapter. After the async Favorite load, the adapter also rebuilds `isFav` to match the loaded list, and unfavorite skips `isFav.remove` when that flag list is short. Without that sync, removing the last favorite threw `IndexOutOfBoundsException`.

**Retest**  
On Pixel 4 with the 01:16 build: a Words item was favorited, Favorite showed that card, and unfavorite removed it with no crash. Reopening Favorite stayed empty, favorites in SQLite were 0, and logcat had no crash.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-016

**Practice timer keeps running after the activity is gone**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | Lifecycle |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`PracticeViewModel` starts a `Timer` that is never cancelled in `onCleared()`. Combined with Practice’s 200 ms finish handler, leaving right after the last answer is the risky window.

**Fix**  
`PracticeViewModel` now cancels the Timer in `onCleared()`. Posted ticks return if the ViewModel is cleared or the Timer is already gone. Practice’s 200 ms finish handler stays on the VB4-005 path. The last-answer Back race stays VB4-019.

**Retest**  
On Pixel 4 with the 00:44 build: Beginner learned Practice opened on the quiz. After a miss, Next returned to the quiz, Back → OK returned Home, and a full Practice session reached Practice finished. Logcat had no crash, and `dumpsys activity lastanr` stayed empty. The 5-second show-word Next progress did not appear on this learned Practice path.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeViewModel.java`

---

### VB4-015

**Audio temp file can stay null**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`File.createTempFile` failure is swallowed, `localFile` stays null, and Firebase `getFile(localFile)` NPEs.

**Fix**  
Words, Learned, Favorite, and train-card pronunciation downloads now go through `FirebaseAudioRepository`. If the temp file cannot be created, the repository reports the error and the speaker is re-enabled. Train header playback was already on that path.

**Retest**  
On Pixel 4 with the 00:30 build: the Beginner train-card speaker, Words speaker, Learned Beginner speaker, and Favorite speaker all played pronunciation and re-enabled. Favorite was restored to empty. Logcat had no crash, and `dumpsys activity lastanr` stayed empty. Device storage was not filled.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/NewTrainRecyclerView.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-014

**Train finished `parseInt` and null favorite fields**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`TrainFinishedActivity` builds words with `Integer.parseInt` on `WORDDATABASEPOS`. A non-numeric value crashes. `mostMistakenWord.isFavorite` can NPE if it is null. Favorite/Unlearn on the mistaken card NPEs if `mostMistakenWord` is null.

**Fix**  
Train Finished skips JustLearned rows whose position is missing or not an integer, treats missing favorite/mistaken fields as empty, and ignores Favorite/Unlearn when there is no mistaken word. The finished word list uses the same null-safe favorite and Unlearn checks.

**Retest**  
On Pixel 4 with the 00:02 build: a Beginner finish with no quiz showed 3 learned words and no crash when the hidden mistaken-card area was tapped. A quiz finish showed the mistaken-word card for Poverty; Favorite, Unfavorite, Unlearn, and Learn on that card all held. After JustLearned was given `WORDDATABASEPOS=bad-pos` and a null `FAV`, recreating Train Finished skipped the bad row, showed `2 new words learned!`, listed Reduce and Tricky, and stayed up when Tricky was favorited. Train Finished logcat had no crash, and `dumpsys activity lastanr` stayed empty. Tricky was unfavorited afterward.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/TrainFinishedActivity.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/TrainFinishedWordRecyclerView.java`

---

### VB4-013

**Full vocabulary load on the main thread**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | ANR risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Home, Words, Learned, Favorite, Pretrain, and launch DB checks query or merge full word lists on the main thread.

**Fix**  
Learned counts and launch table-size checks now use SQLite `COUNT` queries. Home, Words, Learned, Favorite, and Pretrain create the repository and load lists off the main thread, then apply results only if the screen is still alive and the request is still current. Train and Practice list loads are unchanged.

**Retest**  
On Pixel 4 with the 23:48 build: cold start reached Home with pies 5% / 0% / 2%, matching IELTS learned rows 6/110 beginner, 0 intermediate, and 3 advance. Pretrain Beginner showed `PROGRESS 6/110`. Words Beginner, Intermediate, and Advance settled on Defense, Hinder, and Unerringly after spinner switches. Learned Beginner and Advance showed the learned cards; Learned Intermediate showed the empty state. Favorite showed the empty-state message. Logcat had no ANR, and `dumpsys activity lastanr` stayed empty.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/databases/IELTSWordDatabase.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/databases/TOEFLWordDatabase.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/databases/SATWordDatabase.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/databases/GREWordDatabase.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/repository/VocabularyRepository.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/utils/DatabaseChecker.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/HomeFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/LearnedFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/FavoriteFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/PretrainActivity.java`

---

### VB4-012

**`MediaPlayer.prepare()` on the main thread**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | ANR risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Firebase download callbacks run on the main thread and call synchronous `prepare()`. A slow or corrupt mp3 can freeze the UI long enough for the watchdog to kill the process.

**Fix**  
`PronunciationPlayer` prepares each downloaded clip with `prepareAsync()`, releases the previous player, and restores the speaker on completion or error. Train, Words, Learned, and Favorite now play through that helper.

**Retest**  
On Pixel 4 with the fixed build: the train card speaker, the quiz card speaker after a wrong answer, and the Words, Learned, and Favorite speakers all played pronunciation and re-enabled. The train header speaker stayed invisible, which is the current train UI. Logcat had no ANR or `MediaPlayer` crash, and `dumpsys activity lastanr` stayed empty. Favorite was restored to empty.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/utility/PronunciationPlayer.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/NewTrainRecyclerView.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-011

**Fragment `binding = null` while scroll/search/picker still runs**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`onDestroyView()` nulls binding. Scroll listeners and the reminder time-picker callback still use it.

**Fix**  
Favorite, Learned, and Words now remove scroll listeners and clear search/spinner callbacks in `onDestroyView()`. Leftover callbacks return if binding is null. Profile dismisses the reminder time picker in `onDestroyView()`, and the confirm callback updates the time label only while binding is still present.

**Retest**  
On Pixel 4 with the fixed build: fling then switch tabs on Words, Learned, and Favorite held, including search then switch. Profile opened the reminder time picker, Back left it, and OK confirmed a time, including after backgrounding the app. Logcat had no `NullPointerException`. The reminder switch was restored to off.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/FavoriteFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/LearnedFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/ProfileFragment.java`

---

### VB4-009

**Word adapters click with `NO_POSITION`**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Clicks during recycle, filter, or remove use `getBindingAdapterPosition()` with no `NO_POSITION` check.

**Fix**  
Words, Learned, and Train finished clicks now save the adapter position once, ignore `NO_POSITION` and out-of-range indexes, and use that saved word for the rest of the click. Favorite already had this guard from VB4-008.

**Retest**  
On Pixel 4 with the fixed build: Words and Learned fling-and-tap on speaker/favorite held, including search then favorite. A Beginner train session reached Train finished; Unlearn and Favorite on Abroad, Cuisine, and Ingredient held. Logcat had no `IndexOutOfBoundsException`. Learned IDs were restored to 1–6 and 258–260, and favorites to 0.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/TrainFinishedWordRecyclerView.java`

---

### VB4-008

**Unfavorite uses adapter position after `remove`**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
After `words.remove(getBindingAdapterPosition())`, the holder position can be `NO_POSITION` (`-1`) or past the new end. The code then removes and notifies with that position again.

**Fix**  
Favorite clicks now save the adapter position once, ignore `NO_POSITION`, and use that saved index for the favorite update, list remove, and notify.

**Retest**  
On Pixel 4 with the fixed build: Words favorited Defense, Impact, Pollution, Harsh, and Consume. Favorite then unfavorited the last visible card each time until the list was empty. Logcat had no crash. Favorites were restored to 0, and learned IDs stayed 1–6 and 258–260.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-007

**Spanish path can NPE on null `wordSL`**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`Word.getWordSL()` returns the raw field. Some constructors never call `setWordSL()`. Practice and the train quiz header do not catch NPE. `NewTrainRecyclerView` always calls `getWordSL().length()`.

**Fix**  
`Word.getWordSL()` now returns `""` when `wordSL` is null, so Spanish Train, Practice, and definition-card binds can call `.length()` safely.

**Retest**  
On Pixel 4 with Spanish on: Beginner train cards showed Abroad / En el extranjero, Cuisine / Gastronomía, and Ingredient / Ingrediente. The 3-word session reached Train finished with “3 new words learned!” Learned Beginner practice showed Defense / Defensa, a wrong answer opened the definition card with Protección contra daños, and Back → OK returned Home. Logcat had no crash. Learned IDs were restored to 1–6 and 258–260.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/models/Word.java`

---

### VB4-006

**Short SQLite load can index past learned/favorite state**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Data sources index `learnedStates.get(i)` and `favoriteStates.get(i)` by array index. `DatabaseChecker` treated the DB as loaded from the summed row count of all four exam tables. Splash `onFailed()` is empty. If Main opens with a short DB, Home can throw `IndexOutOfBoundsException`.

**Fix**  
Launch now requires every active exam table to be full. A short table opens Splash, which pads missing rows and re-checks before Main. Splash shows **Database loading failed** if repair fails. IELTS, TOEFL, SAT, and GRE reads default a missing learned/favorite row to `"false"`.

**Retest**  
On Pixel 4 with the fixed build: a normal cold start opened Home with IELTS at 368 rows. After deleting the last 5 IELTS rows, launch saw size 363, opened Splash, repaired the table to 368, and opened Home. Learned IDs 1–6 and 258–260 stayed learned, with 0 favorites. Logcat had no crash. The original IELTS DB was restored afterward.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/source/IELTSDataSource.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/source/TOEFLDataSource.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/source/SATDataSource.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/source/GREDataSource.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/SplashScreen.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/utils/DatabaseChecker.java`

---

### VB4-005

**Delayed handlers can run after Train/Practice is destroyed**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Train and Practice post 200 ms callbacks that touch `binding` and start the finished activity. Those handlers are not removed in `onDestroy()`.

**Fix**  
`NewTrain` and `Practice` now keep one main-thread `Handler`. Delayed callbacks return if the activity is finishing or destroyed, and `onDestroy()` cancels pending callbacks.

**Retest**  
On Pixel 4 with the fixed build: Train mid-session Back → OK returned Home. Leaving Train during the first-word delay returned Home. A full Train session reached Train finished. Practice mid-session Back → OK returned Home. A full Practice session reached Practice finished. Logcat had no crash. The 200 ms last-answer Back race is still VB4-019.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

---

### VB4-004

**`MediaPlayer.create()` can return null, then `.start()`**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Sound defaults to on. `MediaPlayer.create()` returns null if the raw resource cannot be prepared. The next `.start()` is an NPE. Players are also created without `release()`.

**Fix**  
Quiz and finished-screen sounds now go through `QuizSoundPlayer`. Playback is skipped when sound is off or `create()` returns null. `start()` errors are caught, and each player is released on completion, error, or activity destroy.

**Retest**  
On Pixel 4 with the fixed 4.7 build and sound on: Beginner learned practice played wrong, correct, and finished sounds and reached Practice finished. Train played wrong, correct, and finished sounds and reached Train finished. A second practice session in the same process also finished. Logcat had no `NullPointerException`, no fatal crash, and no `MediaPlayer finalized without being released` warnings from these paths.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/utility/QuizSoundPlayer.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/TrainFinishedActivity.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeFinished.java`

---

### VB4-002

**Train quiz crashes when 1–3 unlearned words remain**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P0 |
| Type | Crash |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`NewTrainViewModel.gettingAnswer()` always pulls 4 distractors from the remaining unlearned list. With 3 unlearned words left, DONE on the vocab dialog throws `IndexOutOfBoundsException: Index 3 out of bounds for length 3`.

A 3-word session is fine when at least 4 unlearned words still exist. The crash is the leftover count.

**Fix**  
Train now always builds four unique choices. It prefers remaining unlearned words, then fills missing distractors from the rest of the level, including already learned words.

**Retest**  
On Pixel 4: a 3-word Beginner session with many unlearned words still opened a 4-choice quiz. With 3 leftover Beginner words, DONE opened a 4-choice quiz and the session finished with those 3 words learned. With 1 leftover word, the quiz still showed 4 choices and finished with that word learned.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/repository/WordRepository.java`

---

### VB4-001

**Practice crashes when a learned level has 1–3 words**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P0 |
| Type | Crash |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`Practice.updateUi()` always reads answer options `0..3`. `PracticeViewModel.generateOptions()` only builds as many options as there are learned words. With 3 learned words the quiz throws `IndexOutOfBoundsException: Index 3 out of bounds for length 3`.

**Fix**  
Practice now always builds four unique choices, filling missing distractors from the rest of that level. Learned practice quizzes immediately, like Favorite, and shows the definition only after a mistake. Learned and Favorite practice can start with 1 or more words.

**Retest**  
On Pixel 4 with 6 Beginner and 3 Advance learned words: Learned → Beginner spinner → Advance opened a 4-choice quiz with no crash. A wrong answer showed the definition; Next returned to the quiz. Beginner practice with 6 words also opened quiz-first. Favorite practice with 1 word opened a 4-choice quiz, filling distractors from the rest of the level.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeViewModel.java`

---

### VB4-003

**Learned practice buttons ignore the target level’s word count**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P0 |
| Type | Bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Advance and Intermediate practice buttons check `words.size()` for the spinner’s current list, then start Practice for a different level. That is how VB4-001 and VB4-028 were reached from the UI. Beginner reloads its own list before the size check.

**Fix**  
Each Learned practice button now checks that target level’s learned count. Practice starts when the target level has at least 1 learned word.

**Retest**  
With the spinner on Beginner and 0 Intermediate learned words, tapping Intermediate showed a toast and stayed on Learned.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/LearnedFragment.java`

---

### VB4-020

**Home launch with pronunciation arrays**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P0 |
| Type | Verification |
| Device result | Held |

Cold start opened Home. Installed APK word and pronunciation arrays match. Source XML counts that looked short were a parser miss.

---

### VB4-021

**Words, Learned, Favorite, Profile, Settings screens**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Bottom tabs, Words spinner levels, empty Favorite, Profile, and Settings all opened without a crash.

---

### VB4-022

**Spanish train with 3 words per session**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Spanish was on and words per session was 3. Train showed cards, opened the vocab dialog, ran the quiz, and reached the finished screen while enough unlearned words remained.

---

### VB4-023

**Finish train with sound on**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Train finished opened with sound enabled. `MediaPlayer.create()` succeeded on this phone.

---

### VB4-024

**Unfavorite the last favorite**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Removing favorites down through the last item did not crash. The adapter position bug in VB4-008 is still open.

---

### VB4-025

**Favorite practice with fewer than 5 words**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Empty Favorite practice showed a toast and stayed on the list.

---

### VB4-026

**Favorite practice with enough words**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Favorite practice started and quiz cards were answered without a crash.

---

### VB4-027

**Beginner learned practice with enough words**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Beginner learned practice opened and Next worked when the learned list had enough words.

---

### VB4-028

**Practice with 0 learned words**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

Intermediate practice with 0 learned words jumped to the finished screen with “0 words were reviewed.” PRACTICE AGAIN did the same. VB4-003 now checks the target level count, and Practice finishes immediately if it is opened with 0 words.

---

### VB4-029

**Train with 0 words left**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P1 |
| Type | Verification |
| Device result | Held |

LEARN opened an empty session, DONE skipped the quiz, and the finished screen showed “0 new words learned.” STUDY MORE repeated that path without a crash.

---

### VB4-030

**Leave train or practice mid-session**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Back → OK during train and practice returned to Main without a crash.

---

### VB4-031

**Fling a list, then switch tabs**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Flinging Words, then switching to Home, did not crash. Binding-null risk remains VB4-011.

---

### VB4-032

**Search, then tap favorite**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Searching Words for Impact, then tapping favorite, did not crash.

---

### VB4-033

**Rotate during train**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Train stayed up after a rotation request. The first rotate check was a USB drop, not an app crash.

---

### VB4-034

**Back during launch**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Launch, then Back, then relaunch opened Home without a crash.

---

### VB4-035

**Reminder broadcast**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

A direct `AlarmReceiver` broadcast completed without a crash. Shell cannot send `BOOT_COMPLETED`. The reminder time picker did not open while the reminder switch was off.

---

### VB4-036

**Google sign-in, then cancel**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Verification |
| Device result | Held |

Settings → SIGN IN opened the account picker. Back returned to Settings, then SAVE returned Home, without a crash. Dirty Firebase data is still VB4-010.
