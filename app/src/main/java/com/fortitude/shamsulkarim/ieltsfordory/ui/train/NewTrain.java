package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.ColorInt;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.NewTrainRecyclerView;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.AudioRepository;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.FirebaseAudioRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.ActivityNewTrainBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.ui.viewmodel.NewTrainViewModel;
import com.fortitude.shamsulkarim.ieltsfordory.utility.PronunciationPlayer;
import com.fortitude.shamsulkarim.ieltsfordory.utility.QuizSoundPlayer;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;
import com.fortitude.shamsulkarim.ieltsfordory.utility.tts.TtsController;
import com.github.ybq.android.spinkit.sprite.Sprite;
import com.github.ybq.android.spinkit.style.ThreeBounce;
import com.github.ybq.android.spinkit.style.Wave;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;

public class NewTrain extends AppCompatActivity
        implements View.OnClickListener, NewTrainRecyclerView.TrainAdapterCallback {

    private ActivityNewTrainBinding binding;
    private NewTrainViewModel viewModel;

    public String[] items;
    public boolean[] checkedItems;
    public File localFile = null;
    public String audioPath = null;

    private TtsController ttsController;
    private NewTrainRecyclerView adapter;
    private AudioRepository audioRepository;
    private final QuizSoundPlayer quizSoundPlayer = new QuizSoundPlayer();
    private final PronunciationPlayer pronunciationPlayer = new PronunciationPlayer();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Toast correctToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding = ActivityNewTrainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(NewTrainViewModel.class);

        StatusBarBlend.paint(getWindow(), getColor(R.color.colorPrimary));
        StatusBarBlend.extendUnderStatusBar(binding.topBackground);

        ttsController = new TtsController(this);
        audioRepository = new FirebaseAudioRepository();

        initialization();
        viewModel.initializingWords();

        viewModel.getUiState().observe(this, state -> {
            binding.trainFabProgress.setProgressCompat(state.progressCount, true);

            if (state.isSpeakerVisible) {
                binding.trainSpeakerIcon.setVisibility(View.VISIBLE);
            } else {
                binding.trainSpeakerIcon.setVisibility(View.INVISIBLE);
            }

            if (state.shouldTriggerNextWord) {
                toNextWord(binding.trainFab);
                viewModel.onNextWordTriggered();
            }
        });

        showWords(viewModel.showCycle);

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(NewTrain.this);
                builder.setTitle("Do you want to leave this session, " + viewModel.getUserName() + "?");
                builder.setMessage("Leaving this session will make you lose your progress.");
                builder.setIcon(R.drawable.ic_leave);
                builder.setPositiveButton("LEAVE", (dialog, which) -> {
                    NewTrain.this.startActivity(new Intent(NewTrain.this, MainActivity.class));
                    NewTrain.this.finish();
                });
                builder.setNegativeButton("STAY", null);
                AlertDialog dialog = builder.show();
                int primaryColor = getColor(R.color.colorPrimary);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(primaryColor);
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(primaryColor);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        cancelCorrectToast();
        quizSoundPlayer.release();
        pronunciationPlayer.release();
        if (ttsController != null) {
            ttsController.shutdown();
        }
    }

    private void showCorrectToast() {
        cancelCorrectToast();
        correctToast = Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT);
        correctToast.show();
    }

    private void cancelCorrectToast() {
        if (correctToast != null) {
            correctToast.cancel();
            correctToast = null;
        }
    }

    public void next(View v) {
        viewModel.onNextClicked();
    }

    public void toNextWord(View view) {
        if (viewModel.showCycle >= viewModel.FIVE_WORD_SIZE) {

            // hide all the views after the learning stage
            // ------------------------------

            if (viewModel.getUiState().getValue() != null
                    && !viewModel.getUiState().getValue().isVocabularySelectionShown) {
                whichVocabularyToTest(view);
                viewModel.setVocabularySelectionShown(true);
            } else {

                binding.answerCard1.setVisibility(View.VISIBLE);
                binding.answerCard2.setVisibility(View.VISIBLE);
                binding.answerCard3.setVisibility(View.VISIBLE);
                binding.answerCard4.setVisibility(View.VISIBLE);
                binding.trainSpeakerIcon.setVisibility(View.INVISIBLE);

                if (!viewModel.fiveWords.isEmpty()) {

                    if (viewModel.getSecondLanguage().equalsIgnoreCase("spanish")) {
                        String combineBothLanguage = viewModel.fiveWords.get(viewModel.quizCycle).getWord() + "\n"
                                + viewModel.fiveWords.get(viewModel.quizCycle).getWordSL();
                        final ForegroundColorSpan lowColor = new ForegroundColorSpan(
                                getColor(R.color.secondary_text_color));
                        SpannableStringBuilder spanWord = new SpannableStringBuilder(combineBothLanguage);
                        spanWord.setSpan(lowColor, viewModel.fiveWords.get(viewModel.quizCycle).getWord().length(),
                                1 + viewModel.fiveWords.get(viewModel.quizCycle).getWordSL().length()
                                        + viewModel.fiveWords.get(viewModel.quizCycle).getWord().length(),
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        spanWord.setSpan(new RelativeSizeSpan(0.4f),
                                viewModel.fiveWords.get(viewModel.quizCycle).getWord().length(),
                                1 + viewModel.fiveWords.get(viewModel.quizCycle).getWordSL().length()
                                        + viewModel.fiveWords.get(viewModel.quizCycle).getWord().length(),
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        binding.trainWord.setText(spanWord);

                    } else {
                        binding.trainWord.setText(viewModel.fiveWords.get(viewModel.quizCycle).getWord());
                    }

                }

                quizWords(viewModel.quizCycle, view);
            }

            // ------------------------------

        }

        showWords(viewModel.showCycle);

    }

    @Override
    public void onClick(View v) {

        if (v == binding.trainSpeakerIcon) {

            String word = binding.trainWord.getText().toString();
            if (viewModel.showCycle < viewModel.FIVE_WORD_SIZE + 1) {

                word = binding.trainWord.getText().toString();

                downloadAudio(word);

                if (viewModel.showCycle == viewModel.FIVE_WORD_SIZE) {
                    viewModel.showCycle++;
                }

            }

            downloadAudio(word);

        }

        if (v == binding.answerCard1 || v == binding.answerCard2 || v == binding.answerCard3
                || v == binding.answerCard4) {

            if (viewModel.quizCycle <= (viewModel.FIVE_WORD_SIZE * viewModel.repeatPerSession) - 1) {
                quizWords(viewModel.quizCycle, v);
            }

        }

    }

    private void setNextButtonColor(int color) {
        binding.trainFab.setBackgroundTintList(ColorStateList.valueOf(color));
        binding.trainFabProgress.setIndicatorColor(color);
    }

    private void showWords(int showCycle) {

        int sessionMax = viewModel.FIVE_WORD_SIZE * (1 + viewModel.repeatPerSession);
        if (sessionMax > 0) {
            binding.progress1.setMax(sessionMax);
        }

        if (showCycle < viewModel.FIVE_WORD_SIZE) {

            try {

                if (viewModel.getSecondLanguage().equalsIgnoreCase("spanish")) {

                    String combineBothLanguage = viewModel.fiveWords.get(showCycle).getWord() + "\n"
                            + viewModel.fiveWords.get(showCycle).getWordSL();
                    final ForegroundColorSpan lowColor = new ForegroundColorSpan(
                            getColor(R.color.secondary_text_color));
                    SpannableStringBuilder spanWord = new SpannableStringBuilder(combineBothLanguage);
                    spanWord.setSpan(lowColor, viewModel.fiveWords.get(showCycle).getWord().length(),
                            1 + viewModel.fiveWords.get(showCycle).getWordSL().length()
                                    + viewModel.fiveWords.get(showCycle).getWord().length(),
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    spanWord.setSpan(new RelativeSizeSpan(0.6f), viewModel.fiveWords.get(showCycle).getWord().length(),
                            1 + viewModel.fiveWords.get(showCycle).getWordSL().length()
                                    + viewModel.fiveWords.get(showCycle).getWord().length(),
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                    binding.trainWord.setText(spanWord);
                } else {

                    binding.trainWord.setText(viewModel.fiveWords.get(showCycle).getWord());
                }

            } catch (NullPointerException i) {
                Log.i("Error", "Quiz Cycle: " + viewModel.quizCycle + " ShowCycle: " + showCycle);

            }

            if (showCycle == 0) {
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        DefExamAnimation();
                    }
                }, 200L);
            } else {

                DefExamAnimation();
            }

            adapter = new NewTrainRecyclerView(this, viewModel.fiveWords.get(showCycle), this);
            binding.trainRecyclerView.setAdapter(adapter);
            viewModel.showCycle++;
            binding.progress1.setProgress(viewModel.quizCycle + viewModel.showCycle);
        }

    }

    private void quizWords(int quizCycle, View v) {

        if (quizCycle == 0) {

            answerCardAnimation();
        }
        if (viewModel.showCycle >= viewModel.FIVE_WORD_SIZE
                || quizCycle <= (viewModel.FIVE_WORD_SIZE * viewModel.repeatPerSession) - 1) {

            // hideViews();
            binding.answerCard1.setVisibility(View.VISIBLE);
            binding.answerCard2.setVisibility(View.VISIBLE);
            binding.answerCard3.setVisibility(View.VISIBLE);
            binding.answerCard4.setVisibility(View.VISIBLE);
            binding.trainRecyclerView.setVisibility(View.INVISIBLE);
            binding.trainNext.animate().scaleX(0f).scaleY(0f).setDuration(350L)
                    .setInterpolator(new AnticipateOvershootInterpolator());

            checkingAnswer(v);
            boolean missedAnswer = isAnswerCard(v) && !viewModel.IsWrongAnswer;
            if (!missedAnswer) {
                cycleQuiz();
            }
        }

    }

    private boolean isAnswerCard(View v) {
        return v == binding.answerCard1 || v == binding.answerCard2
                || v == binding.answerCard3 || v == binding.answerCard4;
    }

    private void initialization() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        binding.trainRecyclerView.setLayoutManager(layoutManager);
        binding.trainRecyclerView.setHasFixedSize(true);

        binding.trainSpeakerIcon.setVisibility(View.INVISIBLE);

        Sprite doubleBounce = new Wave();
        binding.spinKit.setIndeterminateDrawable(doubleBounce);
        binding.spinKit.setVisibility(View.INVISIBLE);

        Sprite threeBounce = new ThreeBounce();
        binding.spinAdLoading.setIndeterminateDrawable(threeBounce);
        binding.spinAdLoading.setVisibility(View.GONE);

        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = this.getTheme();

        @ColorInt
        int colorPrimarySurface = typedValue.data;

        binding.trainFabProgress.setMax(5);

        int radiusPx = Math.round(20 * getResources().getDisplayMetrics().density);
        binding.progress1.setRadius(radiusPx);
        binding.progress1.setPadding(0);
        binding.progress1.setProgressColor(Color.WHITE);
        binding.progress1.setSecondaryProgressColor(Color.WHITE);
        binding.progress1.setProgressBackgroundColor(0x33FFFFFF);

        binding.answerCard1.setAlpha(0f);
        binding.answerCard2.setAlpha(0f);
        binding.answerCard3.setAlpha(0f);
        binding.answerCard4.setAlpha(0f);

        binding.answerCard1.setY(100f);
        binding.answerCard2.setY(100f);
        binding.answerCard3.setY(100f);
        binding.answerCard4.setY(100f);

        binding.answerCard1.setOnClickListener(this);
        binding.answerCard2.setOnClickListener(this);
        binding.answerCard3.setOnClickListener(this);
        binding.answerCard4.setOnClickListener(this);
        binding.trainSpeakerIcon.setOnClickListener(this);

        binding.answerCard1.setVisibility(View.INVISIBLE);
        binding.answerCard2.setVisibility(View.INVISIBLE);
        binding.answerCard3.setVisibility(View.INVISIBLE);
        binding.answerCard4.setVisibility(View.INVISIBLE);

    }

    private void answerCardAnimation() {

        binding.answerCard1.animate().translationY(0f).alpha(1f).setDuration(500L)
                .setInterpolator(new AccelerateDecelerateInterpolator());
        binding.answerCard2.animate().translationY(0f).alpha(1f).setDuration(500L)
                .setInterpolator(new AccelerateDecelerateInterpolator());
        binding.answerCard3.animate().translationY(0f).alpha(1f).setDuration(500L)
                .setInterpolator(new AccelerateDecelerateInterpolator());
        binding.answerCard4.animate().translationY(0f).alpha(1f).setDuration(500L)
                .setInterpolator(new AccelerateDecelerateInterpolator());

    }

    private void cycleQuiz() {

        if (viewModel.quizCycle <= (viewModel.FIVE_WORD_SIZE * viewModel.repeatPerSession) - 1) {

            ArrayList<Word> answers = viewModel.gettingAnswer();
            if (!viewModel.IsWrongAnswer) {
                viewModel.IsWrongAnswer = true;

            }

            bindAnswerText(binding.trainAnswerText1, answers, 0);
            bindAnswerText(binding.trainAnswerText2, answers, 1);
            bindAnswerText(binding.trainAnswerText3, answers, 2);
            bindAnswerText(binding.trainAnswerText4, answers, 3);
            setAnswerCardVisible(binding.answerCard1, answers.size() > 0);
            setAnswerCardVisible(binding.answerCard2, answers.size() > 1);
            setAnswerCardVisible(binding.answerCard3, answers.size() > 2);
            setAnswerCardVisible(binding.answerCard4, answers.size() > 3);

        }

    }

    private void bindAnswerText(TextView answerView, ArrayList<Word> answers, int index) {
        if (index >= answers.size()) {
            answerView.setText("");
            return;
        }
        Word option = answers.get(index);
        String text = viewModel.languageId == 0 ? option.getTranslation() : option.getExtra();
        answerView.setText(text == null ? "" : text);
    }

    private void setAnswerCardVisible(View card, boolean visible) {
        card.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }

    private void checkingAnswer(final View v) {
        if (viewModel.quizCycle < (viewModel.FIVE_WORD_SIZE * viewModel.repeatPerSession)) {
            int index = -1;
            if (v == binding.answerCard1)
                index = 0;
            else if (v == binding.answerCard2)
                index = 1;
            else if (v == binding.answerCard3)
                index = 2;
            else if (v == binding.answerCard4)
                index = 3;

            if (index != -1) {
                handleUserSelection(index, v);
            }
        }

        binding.progress1.setProgress(viewModel.totalCycle + viewModel.showCycle);

        if (viewModel.quizCycle == viewModel.FIVE_WORD_SIZE) {
            viewModel.quizCycle = 0;
        }

        binding.trainWord.setText(viewModel.fiveWords.get(viewModel.quizCycle).getWord());

        if (viewModel.totalCycle == (viewModel.FIVE_WORD_SIZE * viewModel.repeatPerSession)) {

            int pos = viewModel.getMostMistakenWord(viewModel.mistakeCollector);
            Word mistakenWord = null;
            if (pos >= 0 && pos < viewModel.fiveWords.size()) {
                mistakenWord = viewModel.fiveWords.get(pos);
            }
            viewModel.saveMostMistakenWord(pos);

            viewModel.fiveWords.clear();
            viewModel.fiveWords.addAll(viewModel.fiveWordsCopy);
            viewModel.updateLearnedDatabase();
            viewModel.updateJustlearnedDatabase(indexOfWord(viewModel.fiveWords, mistakenWord));

            viewModel.saveProgress();

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    hideViews();
                    binding.spinAdLoading.setVisibility(View.VISIBLE);
                    showInterstitialAd();

                    cancelCorrectToast();
                    NewTrain.this.startActivity(new Intent(getApplicationContext(), TrainFinishedActivity.class));
                    NewTrain.this.finish();
                }
            }, 200L);

        }

    }

    private void handleUserSelection(int index, View cardView) {
        String answer;
        if (viewModel.languageId == 0) {
            answer = viewModel.fiveWords.get(viewModel.quizCycle).getTranslation();
        } else {
            answer = viewModel.fiveWords.get(viewModel.quizCycle).getExtra();
        }

        android.widget.TextView selectedTextView = null;
        switch (index) {
            case 0:
                selectedTextView = binding.trainAnswerText1;
                break;
            case 1:
                selectedTextView = binding.trainAnswerText2;
                break;
            case 2:
                selectedTextView = binding.trainAnswerText3;
                break;
            case 3:
                selectedTextView = binding.trainAnswerText4;
                break;
        }

        if (selectedTextView != null) {
            if (selectedTextView.getText().toString().equalsIgnoreCase(answer)) {
                showCorrectToast();

                applyCorrectColor();
                viewModel.quizCycle++;
                viewModel.totalCycle++;

                quizSoundPlayer.play(this, R.raw.correct, viewModel.soundState);
                viewModel.totalCorrects++;

                answerCardAnimation2();

                if (index == 3) {
                    cycleQuiz();
                }

            } else {
                applyWrongColor();

                quizSoundPlayer.play(this, R.raw.incorrect, viewModel.soundState);

                viewModel.recordMistake(viewModel.quizCycle);

                wrongAnswerAnimation();

                viewModel.mistakes++;
                viewModel.totalMistakeCount++;

                if (viewModel.lastMistake == viewModel.quizCycle) {
                    String[] msgs = {"Wrong answer again", "Wrong answer again", "Wrong answer again",
                            "Wrong answer again?"};
                    Toast.makeText(this, msgs[index], Toast.LENGTH_SHORT).show();
                } else {
                    viewModel.lastMistake = viewModel.quizCycle;
                    if (viewModel.mistakes <= 3) {
                        String[] msgs = {"Wrong answer", "Wrong answer!", "Wrong answer!", "Wrong answer"};
                        Toast.makeText(this, msgs[index], Toast.LENGTH_SHORT).show();
                    }
                    if (viewModel.mistakes >= 4) {
                        String[] msgs = {"Oh no! Wrong answer", "Oh no! Wrong answer", "Oh no! Wrong answer",
                                "Oh no! Wrong answer"};
                        Toast.makeText(this, msgs[index], Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void DefExamAnimation() {
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        float height = dm.heightPixels;

        final ValueAnimator va = ValueAnimator.ofFloat(height, 0);

        va.addUpdateListener(valueAnimator -> {

            float value = (float) valueAnimator.getAnimatedValue();
            binding.trainRecyclerView.setTranslationY(value / 10);
        });

        va.setRepeatMode(ValueAnimator.REVERSE);
        va.setInterpolator(new DecelerateInterpolator());
        va.setDuration(400L);
        va.start();

    }

    private void answerCardAnimation2() {

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        float height = dm.heightPixels;

        final ValueAnimator va = ValueAnimator.ofFloat(height, 0);

        va.addUpdateListener(valueAnimator -> {

            float value = (float) valueAnimator.getAnimatedValue();
            binding.answerCard1.setTranslationY(value / 10);
            binding.answerCard2.setTranslationY(value / 10);
            binding.answerCard3.setTranslationY(value / 10);
            binding.answerCard4.setTranslationY(value / 10);
        });

        va.setRepeatMode(ValueAnimator.REVERSE);
        va.setInterpolator(new DecelerateInterpolator());
        va.setDuration(400L);
        va.start();

    }

    private void wrongAnswerAnimation() {
        viewModel.IsWrongAnswer = false;

        binding.trainNext.animate().scaleX(1f).scaleY(1f).setDuration(350L)
                .setInterpolator(new AnticipateOvershootInterpolator());

        binding.trainRecyclerView.setVisibility(View.VISIBLE);

        binding.answerCard1.setVisibility(View.INVISIBLE);
        binding.answerCard2.setVisibility(View.INVISIBLE);
        binding.answerCard3.setVisibility(View.INVISIBLE);
        binding.answerCard4.setVisibility(View.INVISIBLE);
        binding.trainWord.setVisibility(View.VISIBLE);
        binding.trainSpeakerIcon.setVisibility(View.INVISIBLE);

        binding.trainWord.setText(viewModel.fiveWords.get(viewModel.quizCycle).getWord());

        DefExamAnimation();
        adapter = new NewTrainRecyclerView(this, viewModel.fiveWords.get(viewModel.quizCycle), this);
        binding.trainRecyclerView.setAdapter(adapter);

    }

    private void showInterstitialAd() {

    }

    private void hideViews() {
        binding.topBackground.setVisibility(View.INVISIBLE);
        binding.trainRecyclerView.setVisibility(View.INVISIBLE);
        binding.answerCard1.setVisibility(View.INVISIBLE);
        binding.answerCard2.setVisibility(View.INVISIBLE);
        binding.answerCard3.setVisibility(View.INVISIBLE);
        binding.answerCard4.setVisibility(View.INVISIBLE);
        binding.progress1.setVisibility(View.INVISIBLE);
        binding.wordCard.setVisibility(View.INVISIBLE);

    }

    private int indexOfWord(ArrayList<Word> words, Word target) {
        if (target == null) {
            return -1;
        }
        for (int i = 0; i < words.size(); i++) {
            Word word = words.get(i);
            if (word == target) {
                return i;
            }
            if (word != null && target.getWord() != null && target.getWord().equals(word.getWord())) {
                return i;
            }
        }
        return -1;
    }

    private void whichVocabularyToTest(View v) {

        final View view = v;
        viewModel.fiveWordsCopy.addAll(viewModel.fiveWords);

        final ArrayList<Word> userSelectedWords = new ArrayList<>(viewModel.fiveWords);
        items = new String[viewModel.fiveWords.size()];
        checkedItems = new boolean[viewModel.fiveWords.size()];

        for (int i = 0; i < viewModel.fiveWords.size(); i++) {

            items[i] = viewModel.fiveWords.get(i).getWord();
            checkedItems[i] = false;

        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialogStyle);
        builder.setTitle("Which vocabularies do you want to test?");

        // this will checked the items when user open the dialog
        builder.setMultiChoiceItems(items, checkedItems, (dialog, which, isChecked) -> checkedItems[which] = isChecked);

        builder.setPositiveButton("Done", (dialog, which) -> {

            viewModel.fiveWords.clear();

            for (int i = 0; i < checkedItems.length; i++) {

                if (checkedItems[i]) {
                    viewModel.fiveWords.add(userSelectedWords.get(i));
                }
            }

            if (!viewModel.fiveWords.isEmpty()) {

                viewModel.applySelectedQuizSize();
                binding.progress1.setMax(
                        userSelectedWords.size() + (viewModel.fiveWords.size() * viewModel.repeatPerSession));
                binding.trainWord.setText(viewModel.fiveWords.get(viewModel.quizCycle).getWord());
                quizWords(viewModel.quizCycle, view);
            } else {

                viewModel.fiveWords.addAll(userSelectedWords);
                viewModel.FIVE_WORD_SIZE = viewModel.fiveWords.size();
                viewModel.updateJustlearnedDatabase(-1);
                viewModel.updateLearnedDatabase();

                handler.postDelayed(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    cancelCorrectToast();
                    NewTrain.this
                            .startActivity(new Intent(getApplicationContext(), TrainFinishedActivity.class));
                    NewTrain.this.finish();
                }, 200L);
            }

            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();

    }

    public void downloadAudio(String wordName) {

        binding.spinKit.setVisibility(View.VISIBLE);
        binding.trainSpeakerIcon.setEnabled(false);

        audioRepository.downloadAudio(wordName, new AudioRepository.Callback() {
            @Override
            public void onAudioReady(File audioFile) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.spinKit.setVisibility(View.INVISIBLE);
                audioPath = audioFile.getAbsolutePath();
                pronunciationPlayer.play(
                        audioPath,
                        () -> {
                            if (!isFinishing() && !isDestroyed()) {
                                binding.trainSpeakerIcon.setEnabled(false);
                            }
                        },
                        () -> {
                            if (!isFinishing() && !isDestroyed()) {
                                binding.trainSpeakerIcon.setEnabled(true);
                            }
                        });
            }

            @Override
            public void onError(Exception e) {
                e.printStackTrace();
                binding.spinKit.setVisibility(View.INVISIBLE);
                binding.trainSpeakerIcon.setEnabled(true);
            }
        });

    }

    @Override
    public void onMethodCallback(String word) {
        if (ttsController != null) {
            ttsController.speak(word, true);
        }
    }

    private void applyWrongColor() {
        binding.topBackground.setBackgroundColor(getColor(R.color.red));
        setNextButtonColor(getColor(R.color.red));
        binding.progress1.setProgressColor(Color.WHITE);
        StatusBarBlend.paint(getWindow(), getColor(R.color.red));
        binding.trainCircle1.setBackground(ContextCompat.getDrawable(this, R.drawable.red_bottom_bar_dot));
        binding.trainCircle2.setBackground(ContextCompat.getDrawable(this, R.drawable.red_bottom_bar_dot));
        binding.trainCircle3.setBackground(ContextCompat.getDrawable(this, R.drawable.red_bottom_bar_dot));
        binding.trainCircle4.setBackground(ContextCompat.getDrawable(this, R.drawable.red_bottom_bar_dot));
    }

    private void applyCorrectColor() {
        binding.topBackground.setBackgroundColor(getColor(R.color.green));
        setNextButtonColor(getColor(R.color.green));

        binding.progress1.setProgressColor(Color.WHITE);
        StatusBarBlend.paint(getWindow(), getColor(R.color.green));

        binding.trainCircle1.setBackground(ContextCompat.getDrawable(this, R.drawable.green_bottom_bar_dot));
        binding.trainCircle2.setBackground(ContextCompat.getDrawable(this, R.drawable.green_bottom_bar_dot));
        binding.trainCircle3.setBackground(ContextCompat.getDrawable(this, R.drawable.green_bottom_bar_dot));
        binding.trainCircle4.setBackground(ContextCompat.getDrawable(this, R.drawable.green_bottom_bar_dot));
    }
}