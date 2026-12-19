package com.fortitude.shamsulkarim.ieltsfordory.ui.train;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.fortitude.shamsulkarim.ieltsfordory.BuildConfig;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.ActivityStartTrainingBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.viewmodel.SettingActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PretrainActivity extends AppCompatActivity {

    private VocabularyRepository repository;
    private AppPreferences prefs;
    private ActivityStartTrainingBinding binding;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        binding = ActivityStartTrainingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = AppPreferences.get(this);

        initUIElement();
        setActivityTitle();
        checkSpanishState();
    }

    private void setActivityTitle() {
        String level = prefs.getLevel();

        if (level.equalsIgnoreCase("beginner")) {
            binding.startTrainingLevelTextview.setText(getString(R.string.beginner));
        } else if (level.equalsIgnoreCase("intermediate")) {
            binding.startTrainingLevelTextview.setText(getString(R.string.intermediate));
        } else if (level.equalsIgnoreCase("advance")) {
            binding.startTrainingLevelTextview.setText(getString(R.string.advance));
        }
        loadProgress(level);
    }

    private void loadProgress(String level) {
        loader.execute(() -> {
            VocabularyRepository loadedRepository = new VocabularyRepository(getApplicationContext());
            int learnedCount;
            int totalCount;
            if (level.equalsIgnoreCase("intermediate")) {
                learnedCount = loadedRepository.getIntermediateLearnedCount();
                totalCount = loadedRepository.getTotalIntermediateCount();
            } else if (level.equalsIgnoreCase("advance")) {
                learnedCount = loadedRepository.getAdvanceLearnedCount();
                totalCount = loadedRepository.getTotalAdvanceCount();
            } else {
                learnedCount = loadedRepository.getBeginnerLearnedCount();
                totalCount = loadedRepository.getTotalBeginnerCount();
            }
            mainHandler.post(() -> {
                if (binding == null || isFinishing() || isDestroyed()) {
                    return;
                }
                repository = loadedRepository;
                binding.startTrainingProgress.setMax(totalCount);
                binding.startTrainingProgress.setProgress(learnedCount);
                binding.progressCountTextview
                        .setText(getString(R.string.pretrain_progress_text, learnedCount, totalCount));
            });
        });
    }

    private void initUIElement() {
        if (prefs.isPremium()) {
            binding.purchaseCard.setVisibility(View.GONE);
        }

        if (BuildConfig.FLAVOR.equals("pro")) {
            binding.purchaseCard.setVisibility(View.GONE);
        } else {
            binding.purchaseCard.setVisibility(View.VISIBLE);
        }

        binding.purchaseButton.setOnClickListener(
                v -> Toast.makeText(this, "Upgrades are currently unavailable.", Toast.LENGTH_SHORT).show());

        binding.spanishSwitch.setOnCheckedChangeListener((view, isChecked) ->
                prefs.setSecondLanguage(isChecked ? "spanish" : "english"));

        binding.noWordHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, NewTrain.class);
            this.startActivity(intent);
            this.finish();
        });

        binding.startTrainingSettingsButton
                .setOnClickListener(v -> this.startActivity(new Intent(this, SettingActivity.class)));

        binding.startTrainingProgress.setProgressColor(getColor(R.color.colorPrimary));
        binding.startTrainingProgress.setProgressBackgroundColor(getColor(R.color.third_background_color));
    }

    // ------------------------------------------------------

    private void checkSpanishState() {
        String secondLang = prefs.getSecondLanguage();
        assert secondLang != null;
        boolean spanishSwitchState;
        spanishSwitchState = secondLang.equalsIgnoreCase("spanish");
        binding.spanishSwitch.setChecked(spanishSwitchState);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.start_training_menus, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (id == R.id.profile_menu_settings) {
            startActivity(new Intent(this, SettingActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        loader.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
        binding = null;
    }
}
