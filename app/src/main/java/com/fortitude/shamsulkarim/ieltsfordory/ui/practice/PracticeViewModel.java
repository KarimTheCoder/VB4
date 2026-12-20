package com.fortitude.shamsulkarim.ieltsfordory.ui.practice;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class PracticeViewModel extends AndroidViewModel {

    private static final int OPTION_COUNT = 4;

    private final MutableLiveData<PracticeUiState> _uiState = new MutableLiveData<>(new PracticeUiState());
    public final LiveData<PracticeUiState> uiState = _uiState;

    private final VocabularyRepository repository;
    private final AppPreferences prefs;
    private final List<Word> fiveWords = new ArrayList<>();
    private final List<Word> beginnerVocabulary = new ArrayList<>();
    private final List<Word> intermediateVocabulary = new ArrayList<>();
    private final List<Word> advanceVocabulary = new ArrayList<>();

    private int FIVE_WORD_SIZE = 0;
    private int repeatPerSession = 5;
    private int totalCycle = 0;
    private int languageId;
    private int favoriteWrongs, totalCorrects;

    private Timer timer;
    private boolean cleared;

    public PracticeViewModel(@NonNull Application application) {
        super(application);
        repository = new VocabularyRepository(application);
        prefs = AppPreferences.get(application);
        loadData();
    }

    private void loadData() {
        prefs.getWordsPerSession();
        repeatPerSession = prefs.getRepeatationPerSession();
        languageId = prefs.getInt(AppPreferences.KEY_LANGUAGE, 0);
        totalCorrects = prefs.getTotalCorrects();

        if (!prefs.contains(AppPreferences.KEY_FAVORITE_WRONGS)) {
            prefs.setFavoriteWrongs(0);
            favoriteWrongs = 0;
        } else {
            favoriteWrongs = prefs.getFavoriteWrongs();
        }

        addingNewWords();
        cacheLevelVocabulary();

        updateState(currentState -> {
            currentState.showCycle = FIVE_WORD_SIZE;
            currentState.quizCycle = 0;
            currentState.mistakes = 0;
            currentState.lastMistake = 13;
            currentState.repeatMiss = false;
            currentState.IsWrongAnswer = true;
            currentState.isTimerRunning = false;
            currentState.alreadyclicked = true;
            currentState.progressCount = 0;
            if (!fiveWords.isEmpty()) {
                currentState.currentWord = fiveWords.get(0);
            }
        });

        if (FIVE_WORD_SIZE > 0) {
            generateOptions();
        }
    }

    private void addingNewWords() {
        fiveWords.clear();
        String practice = prefs.getPracticeMode();

        if (practice.equalsIgnoreCase("favorite")) {
            fiveWords.addAll(repository.getFavoriteWords());
            for (int i = 0; i < fiveWords.size(); i++) {
                fiveWords.get(i).setSeen(false);
            }
        }

        if (practice.equalsIgnoreCase("learned")) {
            getLearnedWords();
            for (int i = 0; i < fiveWords.size(); i++) {
                fiveWords.get(i).setSeen(false);
            }
        }

        prefs.setFavoriteWordCount(fiveWords.size());
        FIVE_WORD_SIZE = fiveWords.size();
    }

    private void cacheLevelVocabulary() {
        beginnerVocabulary.clear();
        intermediateVocabulary.clear();
        advanceVocabulary.clear();
        beginnerVocabulary.addAll(repository.getBeginnerVocabulary());
        intermediateVocabulary.addAll(repository.getIntermediateVocabulary());
        advanceVocabulary.addAll(repository.getAdvanceVocabulary());
    }

    private void getLearnedWords() {
        String level = prefs.getLevel();
        if (level.equalsIgnoreCase("beginner")) {
            fiveWords.addAll(repository.getBeginnerLearnedWords());
        } else if (level.equalsIgnoreCase("intermediate")) {
            fiveWords.addAll(repository.getIntermediateLearnedWords());
        } else if (level.equalsIgnoreCase("advance")) {
            fiveWords.addAll(repository.getAdvanceLearnedWords());
        }
    }

    public void onNextClicked() {
        PracticeUiState current = _uiState.getValue();
        if (current == null)
            return;

        if (!current.IsWrongAnswer) {
            updateState(s -> s.IsWrongAnswer = true);
            return;
        }

        if (!current.isTimerRunning) {
            startTimer();
        }

        if (current.alreadyclicked) {
            updateState(s -> {
                s.alreadyclicked = false;
                if (s.showCycle < FIVE_WORD_SIZE) {
                    s.showCycle++;
                    if (s.showCycle < FIVE_WORD_SIZE) {
                        s.currentWord = fiveWords.get(s.showCycle);
                    }
                }
            });

            if (_uiState.getValue().showCycle >= FIVE_WORD_SIZE) {
                generateOptions();
            }
        }
    }

    private void startTimer() {
        updateState(s -> s.isTimerRunning = true);
        cancelTimer();
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (cleared || timer == null) {
                        return;
                    }

                    PracticeUiState current = _uiState.getValue();
                    if (current == null)
                        return;

                    int newProgress = current.progressCount + 1;
                    if (newProgress == 5) {
                        updateState(s -> {
                            s.progressCount = 0;
                            s.alreadyclicked = true;
                            s.isTimerRunning = false;
                        });
                        cancelTimer();
                    } else {
                        updateState(s -> s.progressCount = newProgress);
                    }
                });
            }
        }, 1000, 1000);
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    protected void onCleared() {
        cleared = true;
        cancelTimer();
        super.onCleared();
    }

    public void onAnswerSelected(int cardIndex) {
        PracticeUiState current = _uiState.getValue();
        if (current == null)
            return;

        if (FIVE_WORD_SIZE == 0 || current.quizCycle > (FIVE_WORD_SIZE * repeatPerSession) - 1)
            return;

        if (current.currentOptions.isEmpty() || cardIndex < 0 || cardIndex >= current.currentOptions.size())
            return;

        Word selectedWord = current.currentOptions.get(cardIndex);
        Word correctWord = fiveWords.get(current.quizCycle % FIVE_WORD_SIZE);

        String answer = displayedAnswer(correctWord);
        String selected = displayedAnswer(selectedWord);

        if (selected.equalsIgnoreCase(answer)) {
            totalCorrects++;
            totalCycle++;
            updateState(s -> {
                s.lastAnswerStatus = 1; // Correct
                s.quizCycle++;
            });
            generateOptions();
        } else {
            updateState(s -> {
                s.lastAnswerStatus = 2; // Wrong
                s.mistakes++;
                s.repeatMiss = s.lastMistake == s.quizCycle;
                if (!s.repeatMiss) {
                    s.lastMistake = s.quizCycle;
                }
                s.IsWrongAnswer = false;
            });
        }

        prefs.setMistakeFavorite(current.mistakes);
        prefs.setFavoriteWrongs(current.mistakes + favoriteWrongs);
        prefs.setTotalCorrects(totalCorrects);
    }

    public void resetAnswerStatus() {
        updateState(s -> s.lastAnswerStatus = 0);
    }

    private void generateOptions() {
        PracticeUiState current = _uiState.getValue();
        if (current == null)
            return;

        if (FIVE_WORD_SIZE == 0) {
            return;
        }

        int wordIndex = current.quizCycle % FIVE_WORD_SIZE;

        if (current.quizCycle <= (FIVE_WORD_SIZE * repeatPerSession) - 1) {
            Word word = fiveWords.get(wordIndex);
            List<Word> finalOptions = new ArrayList<>();
            finalOptions.add(word);

            List<Word> practicedPool = new ArrayList<>(fiveWords);
            Collections.shuffle(practicedPool);
            addDistractors(finalOptions, practicedPool, word);

            if (finalOptions.size() < OPTION_COUNT) {
                List<Word> levelPool = new ArrayList<>(levelPoolFor(word));
                Collections.shuffle(levelPool);
                addDistractors(finalOptions, levelPool, word);
            }

            Collections.shuffle(finalOptions);

            updateState(s -> {
                s.currentOptions = finalOptions;
                s.currentWord = word;
            });
        }
    }

    private void addDistractors(List<Word> options, List<Word> pool, Word correctWord) {
        for (Word candidate : pool) {
            if (options.size() >= OPTION_COUNT) {
                return;
            }
            if (candidate == null || sameWord(candidate, correctWord) || containsWord(options, candidate)) {
                continue;
            }
            if (containsAnswer(options, candidate)) {
                continue;
            }
            options.add(candidate);
        }
    }

    private List<Word> levelPoolFor(Word word) {
        if (prefs.getPracticeMode().equalsIgnoreCase("learned")) {
            String level = prefs.getLevel();
            if (level.equalsIgnoreCase("beginner")) {
                return beginnerVocabulary;
            }
            if (level.equalsIgnoreCase("intermediate")) {
                return intermediateVocabulary;
            }
            if (level.equalsIgnoreCase("advance")) {
                return advanceVocabulary;
            }
        }

        if (containsWord(beginnerVocabulary, word)) {
            return beginnerVocabulary;
        }
        if (containsWord(intermediateVocabulary, word)) {
            return intermediateVocabulary;
        }
        if (containsWord(advanceVocabulary, word)) {
            return advanceVocabulary;
        }

        List<Word> fallback = new ArrayList<>();
        fallback.addAll(beginnerVocabulary);
        fallback.addAll(intermediateVocabulary);
        fallback.addAll(advanceVocabulary);
        return fallback;
    }

    private boolean containsWord(List<Word> words, Word target) {
        for (Word word : words) {
            if (sameWord(word, target)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAnswer(List<Word> words, Word candidate) {
        String candidateAnswer = displayedAnswer(candidate);
        for (Word word : words) {
            if (displayedAnswer(word).equalsIgnoreCase(candidateAnswer)) {
                return true;
            }
        }
        return false;
    }

    private boolean sameWord(Word left, Word right) {
        if (left == right) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        String leftType = left.vocabularyType == null ? "" : left.vocabularyType;
        String rightType = right.vocabularyType == null ? "" : right.vocabularyType;
        return left.position == right.position && leftType.equalsIgnoreCase(rightType);
    }

    private String displayedAnswer(Word word) {
        if (word == null) {
            return "";
        }
        String value = languageId == 0 ? word.getTranslation() : word.getExtra();
        return value == null ? "" : value;
    }

    private void updateState(StateUpdater updater) {
        PracticeUiState current = _uiState.getValue();
        if (current != null) {
            updater.update(current);
            _uiState.setValue(current);
        }
    }

    interface StateUpdater {
        void update(PracticeUiState state);
    }

    public int getFiveWordSize() {
        return FIVE_WORD_SIZE;
    }

    public int getRepeatPerSession() {
        return repeatPerSession;
    }

    public int getTotalCycle() {
        return totalCycle;
    }

    public int getSessionProgressMax() {
        return FIVE_WORD_SIZE + (FIVE_WORD_SIZE * repeatPerSession);
    }
}
