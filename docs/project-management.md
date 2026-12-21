# VB4 investigation board

Crash and UI investigation board for Vocabulary Builder 4.7. Each finding from the Pixel 4 passes is a separate ticket. Verification passes live in their own checklist and are not counted as defects.

**Device:** Pixel 4 (`flame`), Android 13  
**Build tested:** `com.fortitude.apps.vocabularybuilder` 4.7 (67), free debug  
**Last updated:** 2026-12-21

## How to use this board

Read **Needs attention** first. Open and Blocked tickets are the remaining work. Skipped tickets stay as current app behavior. Done tickets keep the original finding, the fix, and the Pixel 4 retest.

| Status | Meaning |
|---|---|
| Open | Still needs a fix or a device pass |
| In progress | Actively being worked |
| Blocked | Cannot finish until a named blocker is cleared |
| Skipped | Reported, then left as current behavior |
| Done | Fixed, or a verification pass that held |

| Priority | Meaning |
|---|---|
| P0 | Crash or blocked core flow |
| P1 | High-risk crash, ANR, or main study path |
| P2 | User-visible bug, UX, or data issue |
| P3 | Polish, leftover risk, or accessibility |

**Type** names the kind of finding: Crash, Crash risk, ANR risk, Bug, UI bug, UI polish, UX, Copy / Data, Performance, Lifecycle, Accessibility.

Keep `### VB4-0xx` headings so ticket links stay stable. When a ticket changes status, move it to the matching section, update the dashboard counts, and keep the original finding text. Label original-bug screenshots **Before**. Do not put source line numbers in Files lists.

## Dashboard

Defect counts exclude the verification passes in [Verification](#verification).

| Status | Count |
|---|---|
| Open | 0 |
| In progress | 0 |
| Blocked | 1 |
| Skipped | 11 |
| Done | 36 |
| Verification held | 17 |

### Needs attention

- [VB4-019](#vb4-019) Last-answer leave race during the 200 ms finish delay

### Skipped

- [VB4-040](#vb4-040) `NewTrain` Next button silently starts a 5 s timer and requires a second tap
- [VB4-041](#vb4-041) Home `PieView` progress rings are invisible and integer division keeps 3/423 words at 0%
- [VB4-043](#vb4-043) Study image quality overlay lacks scrim pill and is unreadable on dark/busy photos
- [VB4-046](#vb4-046) Pretrain overwrites `isPremium()` visibility, shows dead `BUY` CTA advertising free dark mode, and has large empty void
- [VB4-047](#vb4-047) Spanish translation toggle does not apply to Words, Learned, or Favorite lists
- [VB4-049](#vb4-049) Profile layout inconsistencies (`Status` title, full-bleed green banner, unchecked day chip transition, oversized social tiles)
- [VB4-053](#vb4-053) Accessibility gaps: touch targets under 48 dp, missing/awkward `contentDescription`s, and icon-only bottom nav
- [VB4-054](#vb4-054) Duplicate `downloadAudio(word)` call on `NewTrain` speaker click
- [VB4-060](#vb4-060) Train and Practice session progress bars are faint on the header
- [VB4-064](#vb4-064) Espresso UI tests (`FavoriteTest`, `UserFlowTest`, `pro.UserFlowTest`) fail on stale `childAtPosition` view matchers
- [VB4-065](#vb4-065) `SettingViewModelInstrumentedTest` fails all 3 tests calling `LiveData.setValue` on a background thread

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
- [VB4-010](#vb4-010) Sign-in sync can crash on dirty Firebase data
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
- [VB4-055](#vb4-055) Practice first miss toast says `Wrong answer again`
- [VB4-056](#vb4-056) Train quiz header drops Spanish while study cards and Practice quiz still show it
- [VB4-057](#vb4-057) Learned search with no match leaves a blank list
- [VB4-058](#vb4-058) Words search keeps the back arrow after the query is cleared
- [VB4-059](#vb4-059) Train vocab dialog starts with every word unchecked
- [VB4-061](#vb4-061) Settings Theme spinner leaves the dropdown open after a selection
- [VB4-062](#vb4-062) TrainFinishedActivity `UNLEARN` silently fails on the first tap for Beginner and Advanced
- [VB4-063](#vb4-063) `MainActivity` recreates to `HomeFragment` while bottom nav highlights `Profile` after Theme change

---

## Open

None.

---

## Blocked

### VB4-019

**Last-answer leave race during the 200 ms finish delay**

| Field | Value |
|---|---|
| Status | Blocked |
| Priority | P1 |
| Type | Crash risk |
| Device result | 2026-12-21: still not hit; last-answer Back landed after Train finished was already open |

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

## Skipped

### VB4-040

**`NewTrain` Next button silently starts a 5 s timer and requires a second tap**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P1 |
| Type | UX |
| Device result | Skipped; 2026-12-21 pass still saw the 5 s Next ring as current Train behavior |

**What happens**  
The first tap on the `→` button (`train_fab`) starts a 5-second `CountDownTimer`, fills the progress ring, resets the ring back to `0`, and **does not advance** until the user taps a second time—with no text hint or visual cue explaining why. The timer is also not cancelled in `onCleared()` (unlike `PracticeViewModel`).

**Reproduce**  
Start a `NewTrain` session and tap the `→` button once on any word card.

**Skip**  
This ticket is not treated as an issue. The 5-second Next ring stays as current Train behavior.

**Screenshots**  
![Before: NewTrain word card with ring-gated Next arrow button](images/ui-test-2026-12-19/04b_train_word1_loaded.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java`

---

### VB4-041

**Home `PieView` progress rings are invisible and integer division keeps 3/423 words at 0%**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI bug |
| Device result | Skipped; 2026-12-21 pass still saw faint 0% rings. Beginner 9/423 showed 2% |

**What happens**  
On `Home`, the `PieView` circular track/progress rings are invisible against `@drawable/gradient`, leaving only tiny floating `"0%"` text. After learning 3/423 Beginner words, `(3 * 100) / 423 = 0` keeps Home at `0%` even though `Pretrain` shows `PROGRESS 3/423`. All three cards also use identical gradients with no level differentiation or word-count subtitles.

**Reproduce**  
Open Home before and after completing a 3-word Beginner session.

**Skip**  
This ticket is not treated as an issue. The Home PieView styling and percent rounding were reverted.

**Screenshots**  
![Before: Home Light Mode: invisible PieView rings and identical gradients](images/ui-test-2026-12-19/02_home_light.png)  
![Before: Home after learning 3/423 Beginner words still showing 0%](images/ui-test-2026-12-19/07_home_after_3words.png)  
![2026-12-21: Home 0% rings still faint; Beginner 9/423 at 2%](images/ui-test-2026-12-21/30d_home_end.png)

**Files**  
- `app/src/main/res/layout/home_fragment.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/HomeFragment.java`

---

### VB4-043

**Study image quality overlay lacks scrim pill and is unreadable on dark/busy photos**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI bug |
| Device result | Skipped; 2026-12-21 pass still saw the Medium overlay on Train and Practice photos |

**What happens**  
The `Low` / `Medium` / `High` resolution label and sliders icon sit directly on top of study photos without a semi-transparent pill/scrim backdrop. On busy areas (`Defense` antennas) or dark areas (`Impact` brown hair), the text and icon become difficult or nearly impossible to read.

**Reproduce**  
Open `NewTrain` on `Defense` or `Impact` (especially with quality toggled to `Low`).

**Skip**  
This ticket is not treated as an issue. The study image quality overlay stays as current Train behavior.

**Screenshots**  
![Before: NewTrain Defense: Medium label bleeds into antennas](images/ui-test-2026-12-19/04b_train_word1_loaded.png)  
![Before: NewTrain Impact: dark Low text nearly invisible over brown hair](images/ui-test-2026-12-19/04e_train_word2.png)  
![Before: Dark NewTrain Harsh: Low overlay over branches](images/ui-test-2026-12-19/21_dark_train_word_es.png)  
![2026-12-21: Characteristic card with Medium overlay on a light photo](images/ui-test-2026-12-21/29_train_card1.png)  
![2026-12-21: Particular card still waiting for the image, Medium overlay visible](images/ui-test-2026-12-21/16_after_tap_0a.png)

**Files**  
- `app/src/main/res/layout/image_from_server.xml`

---

### VB4-046

**Pretrain overwrites `isPremium()` visibility, shows dead `BUY` CTA advertising free dark mode, and has large empty void**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | Bug / UX |
| Device result | Skipped; 2026-12-21 pass still saw the BUY card, empty gap, and PROGRESS 9/423 |

**What happens**  
- `PretrainActivity.initUIElement()` hides `purchaseCard` when `prefs.isPremium()` is true, then immediately overwrites it to `VISIBLE` for non-`pro` flavors.
- The `BUY` card advertises paid dark mode (even while dark mode is already free and active in Settings) and tapping `BUY` only shows `"Currently upgrade is unavailable."`
- Layout has ~45% empty vertical space, an oversized green `BUY` button (`351×257 px`), uneven indentation (`PROGRESS 0/423` vs `BEGINNER` and `LEARN`), and no back/close arrow.
- Note: both **Beginner** and **Advance** show `0/423` (Intermediate shows `0/565`) — verify if `423` is intended for both.

**Reproduce**  
Home → tap Beginner → tap `BUY`. Repeat in Dark Mode.

**Skip**  
This ticket is not treated as an issue. The Pretrain BUY card and layout stay as current behavior.

**Screenshots**  
![Before: Pretrain Beginner: large void, oversized BUY button, uneven indentation](images/ui-test-2026-12-19/03_pretrain_beginner.png)  
![Before: Pretrain BUY toast: Currently upgrade is unavailable](images/ui-test-2026-12-19/03b_pretrain_buy_toast.png)  
![Before: Dark Pretrain: advertises paid dark mode while dark mode is active](images/ui-test-2026-12-19/20_dark_pretrain_es.png)  
![2026-12-21: Pretrain Beginner BUY banner and empty gap](images/ui-test-2026-12-21/28c_pretrain_now.png)  
![2026-12-21: Night Pretrain BUY banner](images/ui-test-2026-12-21/22_pretrain_night.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/PretrainActivity.java`  
- `app/src/main/res/layout/activity_start_training.xml`

---

### VB4-047

**Spanish translation toggle does not apply to Words, Learned, or Favorite lists**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UX |
| Device result | Skipped; 2026-12-21 pass still saw English-only Words, Learned, and Favorite cards with Spanish on |

**What happens**  
Turning on `SPANISH` in Settings or Pretrain shows Spanish translations cleanly in `NewTrain`, but `All Words`, `Learned`, and `Favorite` list cards stay English-only. Either render Spanish in list cards or state in Settings that translation only applies during training/quiz sessions.

**Reproduce**  
Enable `SPANISH`, then open `All Words`, `Learned`, `Favorite`, and `NewTrain`.

**Skip**  
This ticket is not treated as an issue. Words, Learned, and Favorite list cards stay English-only when Spanish is on.

**Screenshots**  
![Before: All Words with Spanish ON: English only](images/ui-test-2026-12-19/16_dark_all_words_es.png)  
![Before: NewTrain with Spanish ON: translations render cleanly](images/ui-test-2026-12-19/21_dark_train_word_es.png)  
![2026-12-21: Words Beginner list, English only](images/ui-test-2026-12-21/03_words.png)  
![2026-12-21: Learned Beginner list, English only](images/ui-test-2026-12-21/04c_learned_beginner.png)  
![2026-12-21: Favorite card, English only](images/ui-test-2026-12-21/05b_favorite_populated.png)  
![2026-12-21: Train study card with Spanish on](images/ui-test-2026-12-21/11_study_Abroad.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

---

### VB4-049

**Profile layout inconsistencies (`Status` title, full-bleed green banner, unchecked day chip transition, oversized social tiles)**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | UI polish |
| Device result | Skipped; 2026-12-21 pass still saw Status title, full-bleed green banner, and oversized social tiles |

**What happens**  
- Bottom nav labels the tab `Profile`, but the toolbar title reads `Status` (and no stats are shown).
- `Report a Bug` / `Get Support` is a full-bleed green rectangle directly below the rounded, margined `Support Us` card.
- `SHARE` is text-only next to an icon-only Settings gear.
- FB / Instagram cards are oversized (`281×281 px` / ~120 dp each) with flat black logos and large empty space beside them.
- Unchecking the `Mo` reminder day chip showed dark text over a purple fill 400 ms after tap (check state-list transition/tint timing on `reminder_day_fill.xml` and `reminder_day_text.xml`).

**Reproduce**  
Open Profile tab; enable reminder switch and tap `Mo` to uncheck.

**Skip**  
This ticket is not treated as an issue. The Profile layout stays as current behavior.

**Screenshots**  
![Before: Profile tab layout issues](images/ui-test-2026-12-19/12_profile_top.png)  
![Before: Profile unchecked Mo chip captured with dark text on purple](images/ui-test-2026-12-19/12d_profile_alarm_on.png)  
![2026-12-21: Profile Status screen](images/ui-test-2026-12-21/18_profile.png)

**Files**  
- `app/src/main/res/layout/fragment_profile_fragment.xml`  
- `app/src/main/res/layout/reminder_days.xml`  
- `app/src/main/res/color/reminder_day_fill.xml`  
- `app/src/main/res/color/reminder_day_text.xml`

---

### VB4-053

**Accessibility gaps: touch targets under 48 dp, missing/awkward `contentDescription`s, and icon-only bottom nav**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P3 |
| Type | Accessibility |
| Device result | Still present on the 2026-12-21 Pixel 4 pass (`48dp ≈ 112px` at `374 dpi`) |

**What happens**  
- **Touch targets under 48 dp**: `Pretrain` settings gear (`58×58 px`) and `spanish_switch` (`95×57 px`); `NewTrain` `image_quality` (`56×56 px`), speaker & favorite (`94×94 px`); word list speaker & favorite (`94×94 px`), `word_spinner` height (`56 px`); `Profile` day chips (`75×75 px`), `alarm_switch` (`95×57 px`); `Settings` `sound_switch` & `pronun_switch` (`95×57 px`).
- **Missing `contentDescription`**: `Home` cards & `PieView`s, `NewTrain` speaker/favorite, `TrainFinished`/`PracticeFinished` favorite & home buttons, word list speaker/favorite & both FABs, `alarm_switch`, `spanish_switch`.
- **Awkward/verbose `contentDescription`**: `"This is a button to go to settings"` → `"Settings"`; `"This image displays a representation of two person chatting"` → `"Support chat icon"`; `"It is an image of a heart. You could click here to give us a review."` → `"Rate this app"`; `"This is a Instagram icon"` → `"Instagram"`.
- **Icon-only bottom nav**: Enable `labelVisibilityMode="labeled"` so users don't have to guess `≡`, `✓`, and bookmark-star.

**Reproduce**  
On Pixel 4, dump the UI hierarchy and inspect Home, Pretrain, Train, word lists, Profile, Settings, and the bottom nav for touch-target size, missing or verbose `contentDescription`s, and unlabeled tabs.

**2026-12-21 pass**  
Home bottom nav still shows unlabeled icons. Words and Learned list speaker/favorite buttons stay small. `uiautomator` dumps still showed missing or long `contentDescription`s, including `This is a button to go to settings`.

**Skip**  
This ticket is not treated as an issue. Current touch targets, content descriptions, and icon-only bottom nav stay as current behavior.

**Screenshots**  
![2026-12-21: Home bottom nav with unlabeled icons](images/ui-test-2026-12-21/30d_home_end.png)  
![2026-12-21: Learned list speaker and favorite icons](images/ui-test-2026-12-21/04c_learned_beginner.png)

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
`NewTrain.onClick()` calls `downloadAudio(word)` inside the `if (viewModel.showCycle < viewModel.FIVE_WORD_SIZE + 1)` branch and then unconditionally calls `downloadAudio(word)` a second time, firing two downloads for one tap.

**Reproduce**  
Tap `trainSpeakerIcon` during a `NewTrain` session.

**Skip**  
The duplicate `downloadAudio()` sits on `trainSpeakerIcon`, which never appears. Card speakers stay the live pronunciation path.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`

---

### VB4-060

**Train and Practice session progress bars are faint on the header**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P3 |
| Type | UI polish |
| Device result | Skipped; faint `0x33FFFFFF` track left as current Train and Practice behavior |

**What happens**  
Train and Practice use a white `RoundCornerProgressBar` on the purple or red header. The track is `0x33FFFFFF`, so at the start of a session the bar reads as a pale pill and is hard to see. Home `PieView` rings stay on [VB4-041](#vb4-041).

**Reproduce**  
Open a Train study card, a Train quiz card, and a Practice quiz card, then inspect the bar above the word card.

**Skip**  
This ticket is not treated as an issue. The Train and Practice session progress bars stay as current behavior.

**Screenshots**  
![Before: Train study card with faint progress bar](images/ui-test-2026-12-21/11_study_Abroad.png)  
![Before: Train quiz with faint progress bar](images/ui-test-2026-12-21/12_train_quiz.png)  
![Before: Practice quiz with faint progress bar](images/ui-test-2026-12-21/07e_practice_q2.png)

**Files**  
- `app/src/main/res/layout/activity_new_train.xml`  
- `app/src/main/res/layout-normal/activity_new_train.xml`  
- `app/src/main/res/layout-large/activity_new_train.xml`  
- `app/src/main/res/layout-xlarge/activity_new_train.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

---

### VB4-064

**Espresso UI tests (`FavoriteTest`, `UserFlowTest`, `pro.UserFlowTest`) fail on stale `childAtPosition` view matchers**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | Bug |
| Device result | Skipped; 2026-12-21 Pixel 4 `connectedFreeDebugAndroidTest`: 3/27 failed with `NoMatchingViewException` |

**What happens**  
All 3 Espresso UI tests fail with `NoMatchingViewException` due to stale recorded `childAtPosition(...)` matchers that no longer match the current layout hierarchy:
- `FavoriteTest.favoriteTest` expects `word_spinner` directly at child position 0 inside child position 3 of a `ConstraintLayout`, but it is now wrapped in a `CardView`.
- `UserFlowTest.userFlowTest` expects `train_fab` at child position 2 inside a `RelativeLayout`, but it is now inside `FrameLayout` `train_next` alongside `train_fab_progress`.
- `pro.UserFlowTest.userFlowTest` fails on the same stale `train_fab` matcher (and resides in the shared `androidTest` source set, so it also executes under `freeDebug`).

**Reproduce**  
Connect Pixel 4 and run `.\gradlew.bat connectedFreeDebugAndroidTest`.

**Skip**  
Skipped as a test-code issue (stale Espresso Recorder matchers, post-`VB4-059` dialog expectations, and `RecyclerViewMatcher` async/null handling), not an app defect. The corresponding app flows passed live on the Pixel 4.

**Files**  
- `app/src/androidTest/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/FavoriteTest.java`  
- `app/src/androidTest/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/UserFlowTest.java`  
- `app/src/androidTest/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/pro/UserFlowTest.java`

---

### VB4-065

**`SettingViewModelInstrumentedTest` fails all 3 tests calling `LiveData.setValue` on a background thread**

| Field | Value |
|---|---|
| Status | Skipped |
| Priority | P2 |
| Type | Bug |
| Device result | Skipped; 2026-12-21 Pixel 4 `connectedFreeDebugAndroidTest`: 3/27 failed with `IllegalStateException` in `setup()` |

**What happens**  
All 3 test methods in `SettingViewModelInstrumentedTest` (`signedInStateCarriesNameAndEmail`, `enforceAtLeastOneActive`, `soundToggleUpdatesSnapshot`) fail in `@Before setup()` with `java.lang.IllegalStateException: Cannot invoke setValue on a background thread` from `SettingViewModel.<init>` because the test constructs the ViewModel on the instrumentation thread without main-thread dispatch or `InstantTaskExecutorRule`.

**Reproduce**  
Connect Pixel 4 and run `.\gradlew.bat connectedFreeDebugAndroidTest`.

**Skip**  
Skipped as a test-code issue (the test instantiates `SettingViewModel` on the instrumentation background thread), not an app defect. In the app, `SettingActivity` constructs `SettingViewModel` on the main thread.

**Files**  
- `app/src/androidTest/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/SettingViewModelInstrumentedTest.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/SettingViewModel.java`

---

## Done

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

**Reproduce**  
Start Learned or Favorite practice on a level that has 1–3 learned words.

**Fix**  
Practice now always builds four unique choices, filling missing distractors from the rest of that level. Learned practice quizzes immediately, like Favorite, and shows the definition only after a mistake. Learned and Favorite practice can start with 1 or more words.

**Retest**  
On Pixel 4 with 6 Beginner and 3 Advance learned words: Learned → Beginner spinner → Advance opened a 4-choice quiz with no crash. A wrong answer showed the definition; Next returned to the quiz. Beginner practice with 6 words also opened quiz-first. Favorite practice with 1 word opened a 4-choice quiz, filling distractors from the rest of the level.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeViewModel.java`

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

**Reproduce**  
Start a Beginner train session when 1–3 unlearned words remain, then tap DONE on the vocab dialog.

**Fix**  
Train now always builds four unique choices. It prefers remaining unlearned words, then fills missing distractors from the rest of the level, including already learned words.

**Retest**  
On Pixel 4: a 3-word Beginner session with many unlearned words still opened a 4-choice quiz. With 3 leftover Beginner words, DONE opened a 4-choice quiz and the session finished with those 3 words learned. With 1 leftover word, the quiz still showed 4 choices and finished with that word learned.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/repository/WordRepository.java`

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

**Reproduce**  
On Learned, leave the spinner on Beginner and tap Intermediate or Advance practice.

**Fix**  
Each Learned practice button now checks that target level’s learned count. Practice starts when the target level has at least 1 learned word.

**Retest**  
With the spinner on Beginner and 0 Intermediate learned words, tapping Intermediate showed a toast and stayed on Learned.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/LearnedFragment.java`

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

**Reproduce**  
Run Train or Practice with sound on, including a second session in the same process.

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

**Reproduce**  
Leave Train or Practice mid-session with Back → OK, including during the first-word delay.

**Fix**  
`NewTrain` and `Practice` now keep one main-thread `Handler`. Delayed callbacks return if the activity is finishing or destroyed, and `onDestroy()` cancels pending callbacks.

**Retest**  
On Pixel 4 with the fixed build: Train mid-session Back → OK returned Home. Leaving Train during the first-word delay returned Home. A full Train session reached Train finished. Practice mid-session Back → OK returned Home. A full Practice session reached Practice finished. Logcat had no crash. The 200 ms last-answer Back race is still VB4-019.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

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

**Reproduce**  
Launch the app after an exam table is short of its expected row count.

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

**Reproduce**  
Turn Spanish on, then open Train or Practice and reach a definition card.

**Fix**  
`Word.getWordSL()` now returns `""` when `wordSL` is null, so Spanish Train, Practice, and definition-card binds can call `.length()` safely.

**Retest**  
On Pixel 4 with Spanish on: Beginner train cards showed Abroad / En el extranjero, Cuisine / Gastronomía, and Ingredient / Ingrediente. The 3-word session reached Train finished with “3 new words learned!” Learned Beginner practice showed Defense / Defensa, a wrong answer opened the definition card with Protección contra daños, and Back → OK returned Home. Logcat had no crash. Learned IDs were restored to 1–6 and 258–260.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/data/models/Word.java`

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

**Reproduce**  
Favorite several Words items, open Favorite, and unfavorite the last visible card until the list is empty.

**Fix**  
Favorite clicks now save the adapter position once, ignore `NO_POSITION`, and use that saved index for the favorite update, list remove, and notify.

**Retest**  
On Pixel 4 with the fixed build: Words favorited Defense, Impact, Pollution, Harsh, and Consume. Favorite then unfavorited the last visible card each time until the list was empty. Logcat had no crash. Favorites were restored to 0, and learned IDs stayed 1–6 and 258–260.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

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

**Reproduce**  
Fling Words or Learned, then tap speaker or favorite. Also search, then tap favorite.

**Fix**  
Words, Learned, and Train finished clicks now save the adapter position once, ignore `NO_POSITION` and out-of-range indexes, and use that saved word for the rest of the click. Favorite already had this guard from VB4-008.

**Retest**  
On Pixel 4 with the fixed build: Words and Learned fling-and-tap on speaker/favorite held, including search then favorite. A Beginner train session reached Train finished; Unlearn and Favorite on Abroad, Cuisine, and Ingredient held. Logcat had no `IndexOutOfBoundsException`. Learned IDs were restored to 1–6 and 258–260, and favorites to 0.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/TrainFinishedWordRecyclerView.java`

---

### VB4-010

**Sign-in sync can crash on dirty Firebase data**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Crash risk |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Sync assumes a fixed `strData[9]`, calls `Integer.parseInt` on cloud strings, and can show a dialog after Settings is finishing (`BadTokenException`). A non-String child can throw `DatabaseException` on the main thread.

**Reproduce**  
Settings → Google sign-in on an account whose Firebase node has a missing, non-numeric, or non-String learned field. Or sign in, then Back before the sync dialog.

**Fix**  
Firebase write format stays unchanged for existing production users. `getFirebase()` now uses a single-shot `ValueEventListener` read keyed by `FavLearnedState` field names (`ielts*`, `toefl*`, `sat*`, `gre*`, `name`) via untyped `DataSnapshot.getValue()` and the pure JVM helper `CloudSyncParser`, ignoring missing or extra keys and non-String values. Bitstrings are strictly validated (`'0'`/`'1'` separated by `'+'`, optional trailing `'+'`) so malformed or missing fields are skipped and local progress for those exams is left untouched. The premature duplicate `askToSync()` call was removed so the prompt appears once only when at least one valid word-state field exists. Dialog creation catches `WindowManager.BadTokenException` and checks activity lifecycle; `SignInAndSync.cleanup()` detaches both Firebase listeners, cancels pending `Handler` callbacks, and dismisses any open dialog from `SettingActivity.onDestroy()`, with `SettingActivity.progressStatus()` guarded against finishing/destroyed states. The constructor's legacy `onChildChanged` listener was hardened against null keys, non-String values, malformed bitstrings, and `NumberFormatException`.

**Retest**  
On Pixel 4 (`9A161FFAZ001UL`, `flame`, Android 13) after backing up local SQLite databases and `com.example.shamsulkarim.vocabulary.xml`, reinstalling the matching `freeDebug` and `freeDebugAndroidTest` APKs, and restoring the backup: `SignInAndSyncInstrumentedTest` passed **6/6 tests in 4.997 s** covering empty cloud node, dirty cloud node (`>9` keys, non-String values, malformed bitstrings), partial valid + dirty payload (single dialog, no duplicate stacking, syncing only valid IELTS fields while leaving TOEFL/SAT untouched and setting `userName`), negative-button cancel, early-Back / post-destroy `BadTokenException` & `WindowLeaked` prevention, and legacy `onChildChanged` dirty/valid inputs. All **25 JVM unit tests** (including 9 in `CloudSyncParserTest`) also passed. Live Pixel 4 UI pass opened Settings → `SIGN IN` (without selecting a personal Google account, keeping production Firebase untouched) → Google `AccountPickerActivity` → Back cancel returned cleanly to Settings with `SIGN IN` re-enabled and progress hidden; rapid double-Back, toolbar Back, and `SAVE` returned cleanly to `MainActivity`. Crash buffer stayed empty, `dumpsys activity lastanr` reported no ANR since boot, logcat showed zero `FATAL`/`BadTokenException`/`WindowLeaked`/`DatabaseException`/`NumberFormatException`/`NullPointerException` errors (only expected `status=12501` sign-in cancel warnings), and `isSignedIn` stayed `false` with preferences unchanged.

**Screenshots**  
![Retest: Settings before Google sign-in](images/ui-test-2026-12-21/010_retest_settings.png)  
![Retest: Google account picker opened from Settings](images/ui-test-2026-12-21/010_retest_signin_picker.png)  
![Retest: Settings after cancelling sign-in with Back](images/ui-test-2026-12-21/010_retest_signin_cancel.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/utility/signin/SignInAndSync.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/utility/signin/CloudSyncParser.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/SettingActivity.java`  
- `app/src/test/java/com/fortitude/shamsulkarim/ieltsfordory/utility/signin/CloudSyncParserTest.java`  
- `app/src/androidTest/java/com/fortitude/shamsulkarim/ieltsfordory/utility/signin/SignInAndSyncInstrumentedTest.java`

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

**Reproduce**  
Fling Words, Learned, or Favorite, then switch tabs. On Profile, open the reminder time picker, leave it, and confirm a time.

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

**Reproduce**  
Tap the speaker on a Train card, a quiz card after a wrong answer, and on Words, Learned, and Favorite.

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

**Reproduce**  
Cold start the app, then open Home, Words, Learned, Favorite, and Pretrain.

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

**Reproduce**  
Finish a Train session, including a finish whose JustLearned row has a missing or non-numeric position.

**Fix**  
Train Finished skips JustLearned rows whose position is missing or not an integer, treats missing favorite/mistaken fields as empty, and ignores Favorite/Unlearn when there is no mistaken word. The finished word list uses the same null-safe favorite and Unlearn checks.

**Retest**  
On Pixel 4 with the 00:02 build: a Beginner finish with no quiz showed 3 learned words and no crash when the hidden mistaken-card area was tapped. A quiz finish showed the mistaken-word card for Poverty; Favorite, Unfavorite, Unlearn, and Learn on that card all held. After JustLearned was given `WORDDATABASEPOS=bad-pos` and a null `FAV`, recreating Train Finished skipped the bad row, showed `2 new words learned!`, listed Reduce and Tricky, and stayed up when Tricky was favorited. Train Finished logcat had no crash, and `dumpsys activity lastanr` stayed empty. Tricky was unfavorited afterward.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/TrainFinishedActivity.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/TrainFinishedWordRecyclerView.java`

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

**Reproduce**  
Tap pronunciation speakers on a Beginner train card, Words, Learned, and Favorite.

**Fix**  
Words, Learned, Favorite, and train-card pronunciation downloads now go through `FirebaseAudioRepository`. If the temp file cannot be created, the repository reports the error and the speaker is re-enabled. Train header playback was already on that path.

**Retest**  
On Pixel 4 with the 00:30 build: the Beginner train-card speaker, Words speaker, Learned Beginner speaker, and Favorite speaker all played pronunciation and re-enabled. Favorite was restored to empty. Logcat had no crash, and `dumpsys activity lastanr` stayed empty. Device storage was not filled.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/NewTrainRecyclerView.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`  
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

**Reproduce**  
Start Beginner learned Practice, miss an answer, then leave with Back → OK. Also finish a full Practice session.

**Fix**  
`PracticeViewModel` now cancels the Timer in `onCleared()`. Posted ticks return if the ViewModel is cleared or the Timer is already gone. Practice’s 200 ms finish handler stays on the VB4-005 path. The last-answer Back race stays VB4-019.

**Retest**  
On Pixel 4 with the 00:44 build: Beginner learned Practice opened on the quiz. After a miss, Next returned to the quiz, Back → OK returned Home, and a full Practice session reached Practice finished. Logcat had no crash, and `dumpsys activity lastanr` stayed empty. The 5-second show-word Next progress did not appear on this learned Practice path.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeViewModel.java`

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

**Reproduce**  
Favorite a Words item, open Favorite, unfavorite it, then reopen Favorite.

**Fix**  
Favorite re-favorite now uses `word.vocabularyType`, matching unfavorite and the Words adapter. After the async Favorite load, the adapter also rebuilds `isFav` to match the loaded list, and unfavorite skips `isFav.remove` when that flag list is short. Without that sync, removing the last favorite threw `IndexOutOfBoundsException`.

**Retest**  
On Pixel 4 with the 01:16 build: a Words item was favorited, Favorite showed that card, and unfavorite removed it with no crash. Reopening Favorite stayed empty, favorites in SQLite were 0, and logcat had no crash.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/FavoriteRecyclerViewAdapter.java`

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

**Reproduce**  
Start a Beginner train, uncheck one word in the vocab dialog, answer one question wrong, and finish. Repeat with a full 3-word selection.

**Fix**  
Done now applies the checked subset first: `FIVE_WORD_SIZE` is set and `mistakeCollector` is rebuilt to the selected size before `quizWords()`. A wrong answer writes the collector only when `quizCycle` is inside that array. Finish saves the most-mistaken word from the tested subset, then restores the original session list for the learned and just-learned updates.

**Retest**  
On Pixel 4 with the 01:31 build: a Beginner train with one vocab-dialog word unchecked answered one question wrong and finished with no crash. A full 3-word selection also finished after one miss. Logcat had no crash. `dumpsys activity lastanr` still showed the earlier 1:09:44 AM leftover from the VB4-017 crash dialog.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/NewTrainViewModel.java`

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

**Reproduce**  
Start a Beginner `NewTrain` quiz and pick a wrong answer.

**Fix**  
After `checkingAnswer()`, `cycleQuiz()` now runs only when the tap was not a miss. A miss is an answer-card tap that leaves `IsWrongAnswer` false. The first quiz frame, a correct answer, and Next after a miss still call `cycleQuiz()`.

**Retest**  
On Pixel 4 with the 20:17 build: a Beginner train quiz miss on Defense left the definition, both examples, and the photo fully visible, with no answer cards stacked on top. Next restored the four quiz cards, a correct Defense answer advanced to Impact, and leaving the session returned Home. Logcat had no crash, and `dumpsys activity lastanr` reported no ANR since boot.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`

---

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

**Reproduce**  
Switch the app to Night and inspect Home, Profile, Pretrain, and Settings. Switch back to Day and confirm those screens stay readable.

**Fix**  
Night `primary_text_color_white` is `#ffffff`, `third_background_color` matches the dark card gray `#121212`, and `spinnerColor` uses `@color/secondary_text_color`. Pretrain `BUY` still used night `colorOnPrimary` black, so `values-night/themes.xml` now sets `colorOnPrimary` to white. Card surface hierarchy was left unchanged.

**Retest**  
On Pixel 4 with the 21:38 build: Night Home titles, Profile Support/Report/Get Support text, Pretrain `BUY`/`LEARN`, and Settings spinner values were readable, and the reminder switch plus `SET TIME` band were visible. Switching back to Day kept those screens normal. Logcat had no crash.

**Files**  
- `app/src/main/res/values-night/colors.xml`  
- `app/src/main/res/values-night/themes.xml`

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

**Reproduce**  
Clear logcat, open `All Words` or `Learned`, and filter logcat for `Trying to start connection to TTS engine`.

**Fix**  
`WordViewHolder` no longer creates a `TextToSpeech` engine. Offline speaker taps still go through the fragment `TtsController` on All Words and Learned.

**Retest**  
On Pixel 4 with the 21:56 build: opening Words, then Learned, logged one `Trying to start connection to TTS engine` bind per screen, and scrolling did not add more. Online speaker taps on Words and Learned played pronunciation. Offline speaker taps spoke through the fragment TTS path. Favorite toggle still changed the icon on both lists. Logcat had no crash.

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/WordRecyclerViewAdapter.java`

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

**Reproduce**  
Open Words or Favorite tabs and inspect the top-left corner of the rounded search bar.

**Fix**  
Words and Favorite clear the toolbar title after `setSupportActionBar`, so `WORDS`, `FAVORITE`, and the activity label no longer sit under the search bar. The unused id-less Favorite `RecyclerView` is removed from all five size layouts. Learned is unchanged.

**Retest**  
On Pixel 4 with the 01:01 build: Day and Night Words and Favorite showed no `W` / `F` / app-name peek at the left of the search bar. Words search found `De·fense`, the Beginner spinner stayed visible, and Favorite listed a newly favorited `De·fense` card, then returned to the empty state after unfavorite. Learned search bars were unchanged. Logcat had no crash.

**Screenshots**  
![Before: All Words: pink 'W' peeking behind left edge of FloatingSearchView](images/ui-test-2026-12-19/08_all_words_beg.png)  
![Before: Favorite: pink 'F' peeking behind left edge of FloatingSearchView](images/ui-test-2026-12-19/10_favorite_populated.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/FavoriteFragment.java`  
- `app/src/main/res/layout/fragment_favorite_words.xml`  
- `app/src/main/res/layout-small/fragment_favorite_words.xml`  
- `app/src/main/res/layout-normal/fragment_favorite_words.xml`  
- `app/src/main/res/layout-large/fragment_favorite_words.xml`  
- `app/src/main/res/layout-xlarge/fragment_favorite_words.xml`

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

**Reproduce**  
Open Learned with learned words present and tap the bottom-right treadmill FAB. Compare FAB placement with Favorite.

**Fix**  
Learned sheet labels are white and the row icons use the white `ic_train` drawable. Learned and Favorite FABs both use a 16 dp end margin and a 32 dp bottom margin so they share the same right inset and sit about 16 dp above the bottom nav after the fragment’s 15 dp overlap.

**Retest**  
On Pixel 4 with the 01:13 build: Day and Night Learned sheets showed white Advance / Intermediate / Beginner labels and icons on purple. Beginner started Practice. Intermediate and Advance showed `No learned words in this level` because those levels have no learned words. Learned and Favorite FABs both measured `[890,1890][1043,2053]` with a 40 px gap above the nav. Logcat had no crash.

**Screenshots**  
![Before: Learned MaterialSheetFab menu: black icons and text on purple](images/ui-test-2026-12-19/09b_learned_fab_sheet.png)  
![Before: Favorite FAB sitting 2 px above bottom nav](images/ui-test-2026-12-19/10_favorite_populated.png)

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

**Reproduce**  
Words → Search → type `ab` (IME pushes nav bar up), then type `absolutelylongquerytext` (blank screen), then dismiss keyboard/unfocus.

**Fix**  
Words search now shows a centered `No words found` label when a non-empty query has zero matches. While a query remains, search stays focused so the back arrow, clear button, and full query text stay visible. `MainActivity` uses `adjustNothing`, so the keyboard overlays the lower list and the bottom nav stays at the screen bottom.

**Retest**  
On Pixel 4 with the 01:30 build: Day and Night search `ab` showed matching words, the keyboard overlayed the lower list, and the bottom nav stayed at `y2=2224` on the 2280 px screen. Search `absolutelylongquerytext` showed `No words found`. After unfocus and keyboard dismiss, the back arrow, clear button, and full query stayed visible. Clearing the query restored the Beginner list and spinner. Logcat had no crash.

**2026-12-21 pass**  
Words search `ab` and `absolutelylongquerytext` still held, including `No words found`. Clearing the query restored the Beginner list, but the back arrow stayed until search was closed. That leftover is [VB4-058](#vb4-058). Learned search with no match is [VB4-057](#vb4-057).

**Screenshots**  
![Before: Words search 'ab': bottom nav pushed above keyboard](images/ui-test-2026-12-19/08e_all_words_search_ab.png)  
![Before: Words search zero results: blank white void](images/ui-test-2026-12-19/08f_all_words_search_long.png)  
![Before: Words collapsed long query: no clear/back button, cropped text](images/ui-test-2026-12-19/08g_all_words_scrolled.png)

**Files**  
- `app/src/main/res/layout/fragment_new_word.xml`  
- `app/src/main/res/layout-normal/fragment_new_word.xml`  
- `app/src/main/res/layout-large/fragment_new_word.xml`  
- `app/src/main/res/layout-xlarge/fragment_new_word.xml`  
- `app/src/main/res/values/strings.xml`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`  
- `app/src/main/AndroidManifest.xml` (`MainActivity` `windowSoftInputMode`)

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

**Reproduce**  
Launch cold on a gesture-nav Android 13 device (first run for Splash).

**Fix**  
`SplashScreen` adds the navigation-bar bottom inset to the status text’s existing bottom margin, including when the navigation bar is hidden. The spinner stays constrained above that text, so both sit above the gesture pill. Spinner size/contrast and the Light Mode gesture-bar color were left unchanged.

**Retest**  
On Pixel 4 with the 01:54 build: Splash showed `"We are preparing the app..."` fully above the gesture pill, with the ThreeBounce spinner above the text. Splash then opened Home. Logcat had no crash.

**Leftover**  
Spinner size/contrast and the Light Mode gesture-bar color were left unchanged.

**Screenshots**  
![Before: SplashScreen: status text collides with gesture pill bar](images/ui-test-2026-12-19/01_splash.png)  
![Before: Home Light Mode: black gesture bar beneath white bottom nav](images/ui-test-2026-12-19/02_home_light.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/initial/SplashScreen.java`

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

**Reproduce**  
Finish a Beginner `NewTrain` session (with one miss) and a 1-word Favorite `Practice` session.

**Fix**  
`NewTrain` and `Practice` keep the `Correct!` toast and cancel it before the finished activity starts, and again in `onDestroy()`. Mid-session correct answers still show `Correct!`. Plural copy, Train Finished typography, and the Support Us heart were left unchanged.

**Retest**  
On Pixel 4 with the 02:00 build: a Beginner `NewTrain` session whose last answer was correct opened `TrainFinishedActivity` with `STUDY MORE` fully visible and no leftover `Correct!` toast. A 1-word Favorite `Practice` session whose last answer was correct opened `PracticeFinished` with `PRACTICE AGAIN` fully visible and no leftover `Correct!` toast. Mid-session correct answers still showed `Correct!`. Logcat had no crash.

**Leftover**  
Train Finished typography and the Support Us heart were left unchanged. Plural copy was later closed in [VB4-052](#vb4-052).

**Screenshots**  
![Before: TrainFinished: stale Correct! toast and inconsistent word size](images/ui-test-2026-12-19/06_train_finished_top.png)  
![Before: PracticeFinished: 1 words were reviewed and stale Correct! toast](images/ui-test-2026-12-19/11d_practice_finished.png)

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

**Reproduce**  
Profile → Settings gear → inspect top and scrolled bottom.

**Fix**  
Settings checkboxes use `colorPrimary`. Words Per Session and Repetition spinners share the same width and end gravity. Privacy Policy uses `secondary_text_style`. `SAVE` sits on a full-width footer with a top divider. The toolbar shows a back arrow, and the version footer shows `4.7`.

**Retest**  
On Pixel 4 with the 02:12 build, Day and Night: checkboxes were purple-blue, spinner values shared the same right edge, Privacy Policy was readable, `SAVE` stayed on the footer without covering cards, the back arrow returned to Profile, and version `4.7` was visible. Logcat had no crash.

**Screenshots**  
![Before: Settings top: cyan checkboxes and spinner alignment](images/ui-test-2026-12-19/13_settings_top.png)  
![Before: Settings bottom: faint Privacy Policy and floating SAVE](images/ui-test-2026-12-19/13b_settings_bottom.png)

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

**Reproduce**  
Open Home, Settings, Profile, Intermediate Learned, a Train leave dialog, and a 1-word Favorite Practice finish, then inspect the listed copy.

**Fix**  
User-facing copy was corrected: Home `ADVANCED`, Settings typos and spacing, `Sign in to save your progress`, share chooser `Share via`, leave dialog `STAY` / `LEAVE` with a period, sentence-case wrong-answer toasts, finished-screen `tap here`, Practice plural `1 word was reviewed`, Pretrain upgrade toast, Profile support/follow copy, and the Learned empty state. `Doggo` / `Boo`, vocabulary data, and the internal delimiter were left unchanged.

**Retest**  
On Pixel 4 with the 02:22 build: Home showed `ADVANCED`. Settings showed the corrected session, language, pronunciation, and sign-in lines, with `Doggo` still present. Profile showed the updated Support Us, Get Support, and Follow Us copy. Intermediate Learned showed `You haven't learned any words in this level yet.` Train leave dialog showed `STAY` / `LEAVE` and the period, with `Boo` still in the title. A 1-word Favorite Practice finish showed `1 word was reviewed` and `tap here`. Logcat had no crash.

**Leftover**  
`Doggo` / `Boo`, vocabulary data, and the internal delimiter were left unchanged.

**2026-12-21 pass**  
Settings still shows `Doggo`. Practice leave still asks `Do you want to leave this session, Doggo?`. Train leave still asks `Do you want to leave this session, Boo?`. Advance still shows `Un·err·ing·ly` with `stuck the chairman in the face.` Defense still shows a tanks photo with the overcoat caption. POS labels stay mixed (`Adj.`, `Adjective`, `Adverb`, `Verb`).

**Screenshots**  
![Before: Leave dialog showing default username Boo and CANCEL/OK](images/ui-test-2026-12-19/06c_train_leave_dialog.png)  
![Before: All Words Advance: Un·err·ing·ly typo 'stuck'](images/ui-test-2026-12-19/08d_all_words_adv.png)  
![Before: Learned empty state copy](images/ui-test-2026-12-19/09c_learned_empty_int.png)  
![2026-12-21: Settings username Doggo](images/ui-test-2026-12-21/28_settings_final.png)  
![2026-12-21: Practice leave dialog with Doggo](images/ui-test-2026-12-21/08d_practice_leave_dialog.png)  
![2026-12-21: Train leave dialog with Boo](images/ui-test-2026-12-21/29f_train_leave_dialog.png)  
![2026-12-21: Advance list with Unerringly stuck typo](images/ui-test-2026-12-21/03d_words_advance.png)  
![2026-12-21: Defense miss card with tanks photo and overcoat caption](images/ui-test-2026-12-21/07c_practice_wrong_image.png)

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

### VB4-055

**Practice first miss toast says `Wrong answer again`**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Copy / Data |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
On the first wrong Practice answer, the toast reads `Wrong answer again`. `PracticeViewModel` sets `lastMistake` to the current `quizCycle` on that first miss, then `Practice.showWrongAnswerFeedback()` treats `lastMistake == quizCycle` as a repeat miss. Train still shows `Wrong answer` on the first miss and `Wrong answer again` only after a second miss on the same question.

**Reproduce**  
Favorite or Learned Practice → tap a wrong definition on the first question.

**Fix**  
Practice now records whether the miss is a repeat before writing `lastMistake`. The toast uses that `repeatMiss` flag: first miss shows `Wrong answer` or `Oh no! Wrong answer`, and a second miss on the same question shows `Wrong answer again`.

**Retest**  
On Pixel 4 with the 01:47 build: Learned Beginner Practice first miss on Defense showed `Wrong answer` and opened the definition card. A second miss on Defense showed `Wrong answer again`. After a correct Defense answer, the first miss on Impact showed `Wrong answer`. Back → LEAVE returned Home. Logcat had no crash.

**Screenshots**  
![Before: First Practice miss toast](images/ui-test-2026-12-21/07b_practice_wrong.png)  
![Retest: First Defense miss shows Wrong answer](images/ui-test-2026-12-21/055_q1_first_miss.png)  
![Retest: Second Defense miss shows Wrong answer again](images/ui-test-2026-12-21/055_q1_second_miss.png)  
![Retest: First Impact miss shows Wrong answer](images/ui-test-2026-12-21/055_q2_first_miss.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeViewModel.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/PracticeUiState.java`

---

### VB4-056

**Train quiz header drops Spanish while study cards and Practice quiz still show it**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
With Spanish on, Train study cards show the Spanish word under the English word. After DONE on the vocab dialog, `NewTrain` sets `trainWord` to the English word only. Later quiz frames in `cycleQuiz()` and the miss path in `wrongAnswerAnimation()` also set the English word only. Practice quiz cards still show the Spanish line.

**Product rule**  
Quiz question headers stay English-only in Train and Practice. Study cards still show Spanish. After a miss, the definition card still shows Spanish.

**Reproduce**  
Pretrain Spanish on → Train → finish study cards → DONE on the vocab dialog → inspect the quiz header. Miss a question and inspect the header again. Compare with Learned Practice.

**Fix**  
Practice quiz headers now show the English word only. Train quiz headers stay English-only, and the unused Spanish quiz-header bind in `toNextWord()` was removed. Study cards and miss definition cards are unchanged.

**Retest**  
On Pixel 4 with the 01:58 build and Spanish on: Train study card showed `Characteristic` / `Característica`. Train quiz headers showed `Characteristic` and later `Particular` with no Spanish line. A Characteristic miss kept the English header and still showed Spanish on the definition card. Learned Beginner Practice quiz headers showed `Defense` and later `Impact` with no Spanish line. A Defense miss kept the English header and still showed Spanish on the definition card. Back → LEAVE returned Home. Logcat had no crash.

**Screenshots**  
![Before: Train study header with Spanish](images/ui-test-2026-12-21/11_study_Abroad.png)  
![Before: Train quiz header without Spanish](images/ui-test-2026-12-21/12_train_quiz.png)  
![Before: Train miss header without Spanish](images/ui-test-2026-12-21/12_wrong_Abroad.png)  
![Before: Practice quiz header still shows Spanish](images/ui-test-2026-12-21/08c_learned_practice.png)  
![Retest: Train study header still shows Spanish](images/ui-test-2026-12-21/056_train_study.png)  
![Retest: Train quiz header is English-only](images/ui-test-2026-12-21/056_train_quiz.png)  
![Retest: Train miss card keeps Spanish on the definition](images/ui-test-2026-12-21/056_train_miss.png)  
![Retest: Later Train quiz header stays English-only](images/ui-test-2026-12-21/056_train_quiz_next.png)  
![Retest: Practice quiz header is English-only](images/ui-test-2026-12-21/056_practice_quiz.png)  
![Retest: Practice miss card keeps Spanish on the definition](images/ui-test-2026-12-21/056_practice_miss.png)  
![Retest: Later Practice quiz header stays English-only](images/ui-test-2026-12-21/056_practice_quiz_next.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/practice/Practice.java`

---

### VB4-057

**Learned search with no match leaves a blank list**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UX |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Learned search for a word that is not in the learned list leaves a blank white list with the keyboard up. Words search with no match shows `No words found`. `LearnedFragment` filters the adapter and has no empty-state label.

**Reproduce**  
Learned → Beginner → search `Characteristic` when that word is not learned.

**Fix**  
Learned search now shows a centered `No words found` label when a non-empty query has zero matches. The rabbit / `START LEARNING` state is unchanged when a level has no learned words.

**Retest**  
On Pixel 4 with the 02:23 build: Learned Beginner search `Characteristic` showed `No words found`. Search `Defense` showed the Defense card. Clearing the query restored the Beginner list. Intermediate still showed the rabbit, `You haven't learned any words in this level yet.`, and `START LEARNING`, including while searching `Characteristic`. Logcat had no crash.

**Screenshots**  
![Before: Learned search with no match and a blank list](images/ui-test-2026-12-21/30c_learned_characteristic.png)  
![Before: Words search empty state](images/ui-test-2026-12-21/03f_words_search_empty.png)  
![Retest: Learned search Characteristic shows No words found](images/ui-test-2026-12-21/057_search_empty.png)  
![Retest: Learned search Defense shows the matching card](images/ui-test-2026-12-21/057_search_defense.png)  
![Retest: Clearing Learned search restores the Beginner list](images/ui-test-2026-12-21/057_search_cleared.png)  
![Retest: Intermediate still shows the rabbit empty state](images/ui-test-2026-12-21/057_intermediate_empty.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/LearnedFragment.java`  
- `app/src/main/res/layout/fragment_learned_words.xml`  
- `app/src/main/res/layout-small/fragment_learned_words.xml`  
- `app/src/main/res/layout-normal/fragment_learned_words.xml`  
- `app/src/main/res/layout-large/fragment_learned_words.xml`  
- `app/src/main/res/layout-xlarge/fragment_learned_words.xml`

---

### VB4-058

**Words search keeps the back arrow after the query is cleared**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | UX |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
After a Words query is cleared, the Beginner list returns, but the search bar still shows the back arrow and stays in search mode until search is closed. Closing search restores the normal `Search...` bar and spinner.

**Reproduce**  
Words → Search → type `ab` → clear the query → inspect the search bar. Then close search.

**Fix**  
Clearing a Words query now closes search. The back arrow hides, and the normal `Search...` bar and spinner return. A remaining query still keeps search open.

**Retest**  
On Pixel 4 with the 02:31 build: Words search `ab` showed matching cards. Clearing `ab` hid the back arrow and restored `Search...` and the Beginner spinner. Search `absolutelylongquerytext` showed `No words found`. After keyboard dismiss, the back arrow, clear button, and full query stayed visible. Clearing that query again restored the closed search bar and Beginner list. Logcat had no crash.

**Screenshots**  
![Before: Words search after clear, back arrow still visible](images/ui-test-2026-12-21/03g_words_after_search.png)  
![Before: Words search closed, normal bar restored](images/ui-test-2026-12-21/03h_words_search_closed.png)  
![Retest: Words search ab shows matching cards](images/ui-test-2026-12-21/058_search_ab.png)  
![Retest: Clearing ab restores the closed Search bar](images/ui-test-2026-12-21/058_after_clear.png)  
![Retest: Remaining query stays open after keyboard dismiss](images/ui-test-2026-12-21/058_query_kept_open.png)  
![Retest: Clearing the long query restores the closed Search bar](images/ui-test-2026-12-21/058_clear_long_query.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/fragments/AllWordsFragment.java`

---

### VB4-059

**Train vocab dialog starts with every word unchecked**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UX |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
After the last study card, Train asks `Which vocabularies do you want to test?` with every item unchecked. `NewTrain.whichVocabularyToTest()` fills `checkedItems` with `false`. DONE with no checks skips the quiz and still marks the session words learned.

**Product rule**  
The Train vocab dialog opens with every studied word checked. The user unchecks words to skip. DONE with no checks still skips the quiz and still marks the session words learned.

**Reproduce**  
Start a Beginner Train session, finish the study cards, and inspect the vocab dialog before tapping DONE.

**Fix**  
`NewTrain.whichVocabularyToTest()` now sets every `checkedItems` entry to `true`. DONE still quizzes the checked subset. Empty DONE still restores the session words, marks them learned, and opens Train Finished.

**Retest**  
On Pixel 4 with the 02:47 build: after Characteristic, Particular, and Reputation, the vocab dialog opened with all three words checked. Unchecking Particular and tapping DONE started a quiz of Characteristic, then Reputation, then Characteristic again. Particular did not appear. Leaving that quiz kept Beginner at 9/423. A second session opened the dialog fully checked again. Unchecking all three words and tapping DONE skipped the quiz and opened Session Completed with 3 new words learned. Beginner progress moved to 12/423, and Characteristic, Particular, and Reputation appeared on Learned. Logcat had no crash.

**Screenshots**  
![Before: Vocab dialog with unchecked words](images/ui-test-2026-12-21/29d_after_particular.png)  
![Retest: Vocab dialog opens with every word checked](images/ui-test-2026-12-21/059_dialog_all_checked.png)  
![Retest: Particular unchecked before subset DONE](images/ui-test-2026-12-21/059_particular_unchecked.png)  
![Retest: Subset quiz starts on Characteristic](images/ui-test-2026-12-21/059_subset_q1_characteristic.png)  
![Retest: Subset quiz next word is Reputation](images/ui-test-2026-12-21/059_subset_q2_reputation.png)  
![Retest: Subset quiz returns to Characteristic](images/ui-test-2026-12-21/059_subset_q3_characteristic.png)  
![Retest: All three words unchecked](images/ui-test-2026-12-21/059_all_unchecked.png)  
![Retest: Empty DONE opens Session Completed](images/ui-test-2026-12-21/059_empty_done_finished.png)  
![Retest: Beginner progress is 12/423](images/ui-test-2026-12-21/059_progress_12.png)  
![Retest: Characteristic is on Learned](images/ui-test-2026-12-21/059_learned_characteristic.png)  
![Retest: Particular is on Learned](images/ui-test-2026-12-21/059_learned_particular.png)  
![Retest: Reputation is on Learned](images/ui-test-2026-12-21/059_learned_reputation.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/NewTrain.java`

---

### VB4-061

**Settings Theme spinner leaves the dropdown open after a selection**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P3 |
| Type | UI polish |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
Choosing `Day` or `Night` updates the Theme spinner value and can leave the dropdown open over Words Per Session until SAVE. Theme still applies after SAVE.

**Product rule**  
Day, Night, and Follow System still apply immediately. After a choice, the Theme dropdown closes. SAVE still leaves Settings.

**Reproduce**  
Settings → Theme → Day or Night → inspect the spinner before SAVE.

**Fix**  
`SettingActivity` ignores a Theme selection that already matches the saved value. A new choice is saved first, then `AppCompatDelegate.setDefaultNightMode()` runs on the next UI turn so the spinner popup can close before Settings recreates.

**Retest**  
On Pixel 4 with the 03:05 build: Theme opened with Day, Night, and Follow System. Choosing Night closed the dropdown, set Theme to Night, and turned Settings dark. Choosing Day closed the dropdown and turned Settings light. Choosing Follow System closed the dropdown and left Settings light, matching the phone. Words Per Session still opened and closed, and the value stayed 3. After restoring Day, SAVE returned Home in light mode. Reopening Settings still showed Day. Logcat had no crash.

**Screenshots**  
![Before: Theme dropdown open on first tap](images/ui-test-2026-12-21/21_settings_night.png)  
![Before: Theme dropdown still open after Day was selected](images/ui-test-2026-12-21/26c_theme_day_selected.png)  
![Retest: Theme dropdown open](images/ui-test-2026-12-21/061_theme_dropdown.png)  
![Retest: Night selected and dropdown closed](images/ui-test-2026-12-21/061_after_night.png)  
![Retest: Day selected and dropdown closed](images/ui-test-2026-12-21/061_after_day.png)  
![Retest: Follow System selected and dropdown closed](images/ui-test-2026-12-21/061_after_follow_system.png)  
![Retest: Words Per Session dropdown open](images/ui-test-2026-12-21/061_wps_dropdown.png)  
![Retest: Words Per Session dropdown closed](images/ui-test-2026-12-21/061_wps_closed.png)  
![Retest: Home after SAVE](images/ui-test-2026-12-21/061_after_save_home.png)  
![Retest: Settings still on Day after SAVE](images/ui-test-2026-12-21/061_theme_persisted_day.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/viewmodel/SettingActivity.java`

---

### VB4-062

**TrainFinishedActivity `UNLEARN` silently fails on the first tap for Beginner and Advanced**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | Bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`TrainFinishedActivity.gettingLearnedWords()` passes `learnedState = ""` for `beginner` and `advance`, while only `intermediate` passes `"True"`. Because `isTrue("")` evaluates to `false`, the first tap on `UNLEARN` (both in the learned-word list adapter and the most-mistaken card) hits the `else` branch, writes `"true"` back to SQLite, and keeps the button label as `UNLEARN` instead of unlearning the word.

**Reproduce**  
Complete a Beginner or Advanced Train session → on `TrainFinishedActivity`, tap `UNLEARN` once on a learned word (e.g., `Impact`) → check `PretrainActivity` or `Learned`.

**Fix**  
`TrainFinishedActivity` now reads each word's stored `LEARNED` column from the `JustLearnedDatabase*` cursor via `resolveInitialLearnedState(...)` instead of hardcoding `""` / `"True"` per level. Both `TrainFinishedActivity` and `TrainFinishedWordRecyclerView` now share `toggleLearnedState(...)` and `unlearnButtonLabel(...)`, and `onBindViewHolder(...)` binds the `Learn` / `Unlearn` button label so recycled rows stay accurate. Added JUnit tests in `TrainFinishedActivityTest`.

**Retest**  
On Pixel 4 with the rebuilt `freeDebug` build (all 13 JVM unit tests passing, zero crashes in logcat):
- **Beginner:** Completed a 3-word session (`Defense`, `Impact`, `Pollution`) with 1 mistake so `Defense` appeared on the Most mistaken word card. First tap on `Impact`'s `UNLEARN` flipped immediately to `LEARN`. First tap on `Defense`'s `UNLEARN` flipped immediately to `LEARN`, and a second tap flipped it back to `UNLEARN`. Beginner `PretrainActivity` showed `PROGRESS 2/423` and `Learned` listed `De·fense` and `Pol·lu·tion` (`Impact` removed).
- **Advanced:** Completed a 3-word session (`Unerringly`, `Exhibit`, `Dilute`). First tap on `Unerringly`'s `UNLEARN` flipped immediately to `LEARN`, and Advanced `PretrainActivity` showed `PROGRESS 2/423`.
- **Intermediate:** Completed a 3-word session (`Hinder`, `Knot`, `Graceful`). First tap on `Hinder`'s `UNLEARN` flipped immediately to `LEARN`, and Intermediate `PretrainActivity` showed `PROGRESS 2/565`.

**Screenshots**  
![Before: TrainFinishedActivity after tapping UNLEARN once on Impact](images/ui-test-2026-12-21/062_train_finished_unlearn.png)  
![Retest: Beginner first tap unlearns Impact and Defense](images/ui-test-2026-12-21/062_retest_beginner_unlearned.png)  
![Retest: Beginner re-learns Defense on second tap](images/ui-test-2026-12-21/062_retest_beginner_relearned.png)  
![Retest: Beginner Pretrain shows 2/423](images/ui-test-2026-12-21/062_retest_beginner_progress.png)  
![Retest: Learned Beginner lists Defense and Pollution](images/ui-test-2026-12-21/062_retest_beginner_learned.png)  
![Retest: Advanced first tap unlearns Unerringly](images/ui-test-2026-12-21/062_retest_advance_unlearned.png)  
![Retest: Advanced Pretrain shows 2/423](images/ui-test-2026-12-21/062_retest_advance_progress.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/TrainFinishedActivity.java`  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/adapters/TrainFinishedWordRecyclerView.java`  
- `app/src/test/java/com/fortitude/shamsulkarim/ieltsfordory/ui/train/TrainFinishedActivityTest.java`

---

### VB4-063

**`MainActivity` recreates to `HomeFragment` while bottom nav highlights `Profile` after Theme change**

| Field | Value |
|---|---|
| Status | Done |
| Priority | P2 |
| Type | UI bug |
| Device result | Fixed and retested on Pixel 4 |

**What happens**  
`MainActivity.onCreate()` unconditionally calls `bottomNavigationView.setSelectedItemId(R.id.navigation_home)` even when `savedInstanceState != null` after a configuration/theme change. The listener loads `HomeFragment`, and Android then restores `BottomNavigationView`'s saved selected item (`navigation_profile`), leaving Home displayed while the `Profile` tab is highlighted and unresponsive until another tab is tapped first.

**Reproduce**  
Profile → Settings → Theme → `Night` → wait for recreation → tap the toolbar Back arrow (`Navigate up`) → inspect the screen and tap `Profile`.

**Fix**  
`MainActivity.setupBottomNavigation(Bundle savedInstanceState)` now checks `shouldSelectDefaultTab(savedInstanceState != null, hasRestoredFragment)` and only selects `R.id.navigation_home` on a fresh launch (or if no fragment exists in `@id/frag`), allowing `FragmentManager` and `BottomNavigationView` to restore the active tab together after theme/configuration recreation. Added JUnit coverage in `MainActivityTest`.

**Retest**  
On Pixel 4 with the rebuilt `freeDebug` build (all 16 JVM unit tests passing, zero crashes in logcat):
- Cold launch still opened `HomeFragment` with `Home` selected.
- Profile → Settings → Theme `Night` → Back (`Navigate up`) recreated `MainActivity` on `ProfileFragment` (`Status`) with `Profile` selected in Night mode.
- Switching `Home` → `Profile` after recreation loaded each fragment cleanly.
- Profile → Settings → Theme `Day` → Back (`Navigate up`) stayed on `ProfileFragment` with `Profile` selected in Light mode.
- Profile → Settings → `SAVE` still returned to `HomeFragment` with `Home` selected.

**Screenshots**  
![Before: HomeFragment shown with Profile tab selected after Theme change](images/ui-test-2026-12-21/063_home_with_profile_selected.png)  
![Retest: ProfileFragment preserved with Profile selected in Night mode](images/ui-test-2026-12-21/063_retest_profile_night.png)  
![Retest: Switching to Home in Night mode loads HomeFragment](images/ui-test-2026-12-21/063_retest_home_night.png)  
![Retest: ProfileFragment preserved with Profile selected in Day mode](images/ui-test-2026-12-21/063_retest_profile_day.png)  
![Retest: Settings SAVE returns to HomeFragment](images/ui-test-2026-12-21/063_retest_save_home.png)

**Files**  
- `app/src/main/java/com/fortitude/shamsulkarim/ieltsfordory/ui/MainActivity.java`  
- `app/src/test/java/com/fortitude/shamsulkarim/ieltsfordory/ui/MainActivityTest.java`

---

## Verification

Pixel 4 flow checks. These are not defect tickets. Related defect links point at the crash or UI ticket that the flow originally risked.

### VB4-020

**Home launch with pronunciation arrays** — Held

Cold start opened Home. Installed APK word and pronunciation arrays match. Source XML counts that looked short were a parser miss.

### VB4-021

**Words, Learned, Favorite, Profile, Settings screens** — Held

Bottom tabs, Words spinner levels, empty Favorite, Profile, and Settings all opened without a crash.

### VB4-022

**Spanish train with 3 words per session** — Held

Spanish was on and words per session was 3. Train showed cards, opened the vocab dialog, ran the quiz, and reached the finished screen while enough unlearned words remained. Related: [VB4-007](#vb4-007).

### VB4-023

**Finish train with sound on** — Held

Train finished opened with sound enabled. `MediaPlayer.create()` succeeded on this phone. Related: [VB4-004](#vb4-004).

### VB4-024

**Unfavorite the last favorite** — Held

Removing favorites down through the last item did not crash. Related: [VB4-008](#vb4-008), which is Done.

### VB4-025

**Favorite practice with fewer than 5 words** — Held

Empty Favorite practice showed a toast and stayed on the list. Related: [VB4-001](#vb4-001).

### VB4-026

**Favorite practice with enough words** — Held

Favorite practice started and quiz cards were answered without a crash.

### VB4-027

**Beginner learned practice with enough words** — Held

Beginner learned practice opened and Next worked when the learned list had enough words.

### VB4-028

**Practice with 0 learned words** — Held

Intermediate practice with 0 learned words jumped to the finished screen with “0 words were reviewed.” PRACTICE AGAIN did the same. [VB4-003](#vb4-003) now checks the target level count, and Practice finishes immediately if it is opened with 0 words.

### VB4-029

**Train with 0 words left** — Held

LEARN opened an empty session, DONE skipped the quiz, and the finished screen showed “0 new words learned.” STUDY MORE repeated that path without a crash.

### VB4-030

**Leave train or practice mid-session** — Held

Back → OK during train and practice returned to Main without a crash. Related: [VB4-005](#vb4-005).

### VB4-031

**Fling a list, then switch tabs** — Held

Flinging Words, then switching to Home, did not crash. Related: [VB4-011](#vb4-011), which is Done.

### VB4-032

**Search, then tap favorite** — Held

Searching Words for Impact, then tapping favorite, did not crash. Related: [VB4-009](#vb4-009).

### VB4-033

**Rotate during train** — Held

Train stayed up after a rotation request. The first rotate check was a USB drop, not an app crash.

### VB4-034

**Back during launch** — Held

Launch, then Back, then relaunch opened Home without a crash.

### VB4-035

**Reminder broadcast** — Held

A direct `AlarmReceiver` broadcast completed without a crash. Shell cannot send `BOOT_COMPLETED`. The reminder time picker did not open while the reminder switch was off.

### VB4-036

**Google sign-in, then cancel** — Held

Settings → SIGN IN opened the account picker. Back returned to Settings, then SAVE returned Home, without a crash. Dirty Firebase data is still [VB4-010](#vb4-010).

### 2026-12-21 Pixel 4 pass

These checks re-ran the main UI on the installed 4.7 (67) free debug build. They are not defect tickets. Crash buffer stayed empty and `dumpsys activity lastanr` reported no ANR since boot.

**Cold start, Home, bottom nav** — Held

Logo splash opened, then Home. Bottom tabs opened Words, Learned, Favorite, and Profile. Related: [VB4-020](#vb4-020), [VB4-021](#vb4-021).

![2026-12-21: Logo splash on cold start](images/ui-test-2026-12-21/01b_splash.png)  
![2026-12-21: Home after launch](images/ui-test-2026-12-21/02_home.png)

**Words, Learned, Favorite lists** — Held

Words Beginner, Intermediate, and Advance opened. Learned Beginner listed learned cards. Learned Advance showed `You haven't learned any words in this level yet.` Favorite opened empty, then listed a favorited card.

![2026-12-21: Learned Advance empty state](images/ui-test-2026-12-21/04d_learned_advance.png)

**Train session through finish** — Held

A 3-word Beginner Train session studied the cards, opened the vocab dialog, ran the quiz, and finished with `3 new words learned!`. Related: [VB4-022](#vb4-022).

![2026-12-21: Train finished after three new words](images/ui-test-2026-12-21/12z_train_finished.png)

**Practice finish and empty paths** — Held

Favorite practice with 2 words finished with `2 words were reviewed`. Empty Favorite practice showed `At least one word needed`. Intermediate practice with 0 learned words showed `No learned words in this level`. Related: [VB4-025](#vb4-025), [VB4-026](#vb4-026), [VB4-003](#vb4-003).

![2026-12-21: Favorite practice finished, 2 words reviewed](images/ui-test-2026-12-21/07h_practice_finished.png)  
![2026-12-21: Empty Favorite practice toast](images/ui-test-2026-12-21/25d_empty_fav_practice.png)  
![2026-12-21: Intermediate practice with no learned words](images/ui-test-2026-12-21/09b_intermediate_practice_zero.png)

**Night theme, reminder, sign-in cancel** — Held

Night Home, Words, Profile, Pretrain, and Settings stayed readable. Reminder permission, switch, day chips, and the time picker held. Sign-in cancel returned to Settings. Related: [VB4-038](#vb4-038), [VB4-036](#vb4-036). Dirty Firebase data is still [VB4-010](#vb4-010).

![2026-12-21: Night Home after theme save](images/ui-test-2026-12-21/21c_home_night.png)  
![2026-12-21: Night reminder on](images/ui-test-2026-12-21/22c_reminder_on.png)  
![2026-12-21: Settings after sign-in cancel](images/ui-test-2026-12-21/20b_signin_cancel.png)

**Not covered**

Dirty Firebase sign-in sync, the 200 ms leave race after the last correct answer, first-run `We are preparing the app...` splash, completing Google sign-in, restore purchase, BUY, and Train with 0 unlearned words left. Related: [VB4-010](#vb4-010), [VB4-019](#vb4-019).
