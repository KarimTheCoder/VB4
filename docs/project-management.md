# VB4 project management

Crash investigation board for Vocabulary Builder 4.7. Each finding from the Pixel 4 pass is a separate ticket.

**Device:** Pixel 4 (`flame`), Android 13  
**Build tested:** `com.fortitude.apps.vocabularybuilder` 4.7 (67), free debug  
**Last updated:** 2026-12-19

## Board

| Status | Count |
|---|---|
| Open | 1 |
| In progress | 0 |
| Done | 34 |
| Blocked | 1 |

### Open

- [VB4-010](#vb4-010) Sign-in sync can crash on dirty Firebase data

### Blocked

- [VB4-019](#vb4-019) Last-answer leave race during the 200 ms finish delay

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
