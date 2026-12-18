package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fortitude.shamsulkarim.ieltsfordory.BuildConfig;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.TrainFinishedWordRecyclerView;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.JustLearnedDatabaseAdvance;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.JustLearnedDatabaseBeginner;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.JustLearnedDatabaseIntermediate;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.ActivityTrainFinishedBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.MainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utility.QuizSoundPlayer;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;

import java.util.ArrayList;
import java.util.List;

public class TrainFinishedActivity extends AppCompatActivity {

    private String level;
    private List<Word> learnedWords;
    private Word mostMistakenWord;

    private VocabularyRepository repository;
    private JustLearnedDatabaseBeginner justLearnedDatabaseBeginner;
    private JustLearnedDatabaseIntermediate justLearnedDatabaseIntermediate;
    private JustLearnedDatabaseAdvance justLearnedDatabaseAdvance;
    private AppPreferences prefs;
    private ActivityTrainFinishedBinding binding;
    private final QuizSoundPlayer quizSoundPlayer = new QuizSoundPlayer();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding = ActivityTrainFinishedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        StatusBarBlend.paint(getWindow(), getColor(R.color.primary_background_color));

        repository = new VocabularyRepository(this);
        prefs = AppPreferences.get(this);

        initialization();
        setRecyclerView();
    }

    private void initialization() {
        level = prefs.getLevel();
        boolean soundState = prefs.getSoundState();

        justLearnedDatabaseBeginner = new JustLearnedDatabaseBeginner(this);
        justLearnedDatabaseIntermediate = new JustLearnedDatabaseIntermediate(this);
        justLearnedDatabaseAdvance = new JustLearnedDatabaseAdvance(this);

        learnedWords = new ArrayList<>();

        binding.trainFinishedFavorite.setOnClickListener(v -> setFavorite());
        binding.trainFinishedUnlearn.setOnClickListener(v -> setUnlearn());

        binding.mostMistakenCard.setVisibility(View.INVISIBLE);
        binding.mostMistakenImage.setVisibility(View.INVISIBLE);
        binding.mostMistakenText.setVisibility(View.INVISIBLE);

        quizSoundPlayer.play(this, R.raw.train_finished, soundState);

        binding.rateCard.setOnClickListener(v -> {
            if (BuildConfig.FLAVOR.equalsIgnoreCase("free")) {
                Uri appUrl = Uri
                        .parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilder");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                this.startActivity(rateApp);
            } else if (BuildConfig.FLAVOR.equalsIgnoreCase("huawei")) {
                Uri appUrl = Uri.parse(
                        "https://appgallery.cloud.huawei.com/ag/n/app/C102022895?locale=en_GB&source=appshare&subsource=C102022895");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                this.startActivity(rateApp);
            } else {
                Uri appUrl = Uri
                        .parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilderPro");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                this.startActivity(rateApp);
            }
        });

        binding.tfHome.setOnClickListener(v -> {
            this.startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        binding.tfTrainAgain.setOnClickListener(v -> {
            this.startActivity(new Intent(this, NewTrain.class));
            finish();
        });
    }

    private void setRecyclerView() {
        gettingLearnedWords();

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        binding.trainFinishedRecyclerView.setLayoutManager(layoutManager);
        binding.trainFinishedRecyclerView.setHasFixedSize(true);

        RecyclerView.Adapter adapter = new TrainFinishedWordRecyclerView(this, learnedWords);
        binding.trainFinishedRecyclerView.setAdapter(adapter);
    }

    private void gettingLearnedWords() {
        if (level.equalsIgnoreCase("beginner")) {
            loadLearnedWords(justLearnedDatabaseBeginner.getData(), "");
        }

        if (level.equalsIgnoreCase("intermediate")) {
            loadLearnedWords(justLearnedDatabaseIntermediate.getData(), "True");
        }

        if (level.equalsIgnoreCase("advance")) {
            loadLearnedWords(justLearnedDatabaseAdvance.getData(), "");
        }
    }

    private void loadLearnedWords(Cursor cursor, String learnedState) {
        int newLearnedWordCountInt = 0;
        try {
            while (cursor.moveToNext()) {
                Integer position = parsePosition(cursor.getString(1));
                if (position == null) {
                    continue;
                }

                newLearnedWordCountInt++;
                Word word = new Word(emptyIfNull(cursor.getString(2)), "", "", "", "", "", "", "",
                        emptyIfNull(cursor.getString(10)), position, learnedState,
                        emptyIfNull(cursor.getString(12)));

                if (!"true".equalsIgnoreCase(emptyIfNull(cursor.getString(13)))) {
                    learnedWords.add(word);
                } else {
                    binding.mostMistakenCard.setVisibility(View.VISIBLE);
                    binding.mostMistakenImage.setVisibility(View.VISIBLE);
                    binding.mostMistakenText.setVisibility(View.VISIBLE);

                    mostMistakenWord = word;
                    binding.trainFinishedWord.setText(mostMistakenWord.getWord());

                    if ("true".equalsIgnoreCase(mostMistakenWord.isFavorite)) {
                        binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon_active);
                    }
                }
            }
        } finally {
            cursor.close();
        }
        binding.trainFinishedNewLearnedWordCountText
                .setText(getString(R.string.new_words_learned, newLearnedWordCountInt));
    }

    private Integer parsePosition(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    private boolean isTrue(String value) {
        return "true".equalsIgnoreCase(value);
    }

    private void setFavorite() {
        if (mostMistakenWord == null) {
            return;
        }
        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("IELTS")) {
            if (isTrue(mostMistakenWord.isFavorite)) {
                mostMistakenWord.setIsFavorite("false");
                repository.updateIELTSFavoriteState(mostMistakenWord.position + "", "false");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon);
            } else {
                mostMistakenWord.setIsFavorite("true");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon_active);
                repository.updateIELTSFavoriteState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("TOEFL")) {
            if (isTrue(mostMistakenWord.isFavorite)) {
                mostMistakenWord.setIsFavorite("false");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon);
                repository.updateTOEFLFavoriteState(mostMistakenWord.position + "", "false");
            } else {
                mostMistakenWord.setIsFavorite("true");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon_active);
                repository.updateTOEFLFavoriteState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("SAT")) {
            if (isTrue(mostMistakenWord.isFavorite)) {
                mostMistakenWord.setIsFavorite("false");
                repository.updateSATFavoriteState(mostMistakenWord.position + "", "false");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon);
            } else {
                mostMistakenWord.setIsFavorite("true");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon_active);
                repository.updateSATFavoriteState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("GRE")) {
            if (isTrue(mostMistakenWord.isFavorite)) {
                mostMistakenWord.setIsFavorite("false");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon);
                repository.updateGREFavoriteState(mostMistakenWord.position + "", "false");
            } else {
                mostMistakenWord.setIsFavorite("true");
                binding.trainFinishedFavorite.setIconResource(R.drawable.ic_favorite_icon_active);
                repository.updateGREFavoriteState(mostMistakenWord.position + "", "true");
            }
        }
    }

    private void setUnlearn() {
        if (mostMistakenWord == null) {
            return;
        }
        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("IELTS")) {
            if (isTrue(mostMistakenWord.isLearned)) {
                mostMistakenWord.setIsLearned("false");
                repository.updateIELTSLearnState(mostMistakenWord.position + "", "false");
                binding.trainFinishedUnlearn.setText("Learn");
            } else {
                mostMistakenWord.setIsLearned("true");
                binding.trainFinishedUnlearn.setText("Unlearn");
                repository.updateIELTSLearnState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("TOEFL")) {
            if (isTrue(mostMistakenWord.isLearned)) {
                mostMistakenWord.setIsLearned("false");
                binding.trainFinishedUnlearn.setText("Learn");
                repository.updateTOEFLLearnState(mostMistakenWord.position + "", "false");
            } else {
                mostMistakenWord.setIsLearned("true");
                binding.trainFinishedUnlearn.setText("Unlearn");
                repository.updateTOEFLLearnState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("SAT")) {
            if (isTrue(mostMistakenWord.isLearned)) {
                mostMistakenWord.setIsLearned("false");
                repository.updateSATLearnState(mostMistakenWord.position + "", "false");
                binding.trainFinishedUnlearn.setText("Learn");
            } else {
                mostMistakenWord.setIsLearned("true");
                binding.trainFinishedUnlearn.setText("Unlearn");
                repository.updateSATLearnState(mostMistakenWord.position + "", "true");
            }
        }

        if (mostMistakenWord.vocabularyType.equalsIgnoreCase("GRE")) {
            if (isTrue(mostMistakenWord.isLearned)) {
                mostMistakenWord.setIsLearned("false");
                binding.trainFinishedUnlearn.setText("Learn");
                repository.updateGRELearnState(mostMistakenWord.position + "", "false");
            } else {
                mostMistakenWord.setIsLearned("true");
                binding.trainFinishedUnlearn.setText("Unlearn");
                repository.updateGRELearnState(mostMistakenWord.position + "", "true");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        quizSoundPlayer.release();
    }
}
