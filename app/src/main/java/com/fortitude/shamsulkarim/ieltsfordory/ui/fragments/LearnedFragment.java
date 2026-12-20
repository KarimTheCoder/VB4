package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arlib.floatingsearchview.FloatingSearchView;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.WordRecyclerViewAdapter;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.FragmentLearnedWordsBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.practice.Practice;
import com.fortitude.shamsulkarim.ieltsfordory.ui.train.PretrainActivity;
import com.gordonwong.materialsheetfab.MaterialSheetFab;
import com.fortitude.shamsulkarim.ieltsfordory.utility.tts.TtsController;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A simple {@link Fragment} subclass.
 */
public class LearnedFragment extends Fragment
        implements WordRecyclerViewAdapter.WordAdapterCallback {

    private FragmentLearnedWordsBinding binding;
    private VocabularyRepository repository;
    private WordRecyclerViewAdapter adapter;
    private final ArrayList<Object> words = new ArrayList<>();
    private boolean isShowingFabOption = false;
    private AppPreferences prefs;
    private int selection;
    private String level;
    private TtsController ttsController;
    private RecyclerView.OnScrollListener scrollListener;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int loadGeneration;
    private int currentSelection = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnedWordsBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        StatusBarBlend.paint(requireActivity().getWindow(), requireContext().getColor(R.color.colorPrimary));
        StatusBarBlend.extendUnderStatusBar(binding.learnedToolbar);

        initialization();

        scrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NotNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (binding == null) {
                    return;
                }

                if (dy > 0) {
                    System.out.println("Scrolled Downwards");
                    fabAnimation(false);

                    if (isShowingFabOption) {
                        isShowingFabOption = false;
                    }

                } else if (dy < 0) {
                    System.out.println("Scrolled Upwards");
                    fabAnimation(true);

                } else {
                    System.out.println("No Vertical Scrolled");
                }
            }
        };
        binding.recyclerViewLearnedWords.addOnScrollListener(scrollListener);

        // Spinner
        selection = prefs.getPrevLearnedSelection();

        if (selection == 0) {
            level = "beginner";
        }
        if (selection == 1) {
            level = "intermediate";
        }

        if (selection == 2) {
            level = "advance";
        }
        loadLearnedWords(selection);
        binding.wordSpinner.setSelection(selection);

        // SEARCH
        settingUpSearch();

        return v;
    }

    // INITIALIZATION

    private void initialization() {
        setUpFab();

        prefs = AppPreferences.get(requireContext());

        ttsController = new TtsController(requireContext());
        binding.havenotlearned.setVisibility(View.INVISIBLE);
        binding.noLearnedImage.setVisibility(View.INVISIBLE);
        setSpinner();

        binding.nlStartLearning.setOnClickListener(view -> {
            if (level.equalsIgnoreCase("beginner")) {
                prefs.setLevel("beginner");
                requireContext().startActivity(new Intent(view.getContext(), PretrainActivity.class));
            }

            if (level.equalsIgnoreCase("intermediate")) {
                prefs.setLevel("intermediate");
                requireContext().startActivity(new Intent(view.getContext(), PretrainActivity.class));
            }

            if (level.equalsIgnoreCase("advance")) {
                prefs.setLevel("advance");
                requireContext().startActivity(new Intent(view.getContext(), PretrainActivity.class));
            }
        });
        binding.nlStartLearning.setBackgroundResource(R.drawable.start_learning_button_bg);

        binding.learnedToolbar.setTitle("LEARNED");
        binding.learnedToolbar.setTitleTextColor(requireContext().getColor(R.color.colorPrimary));
        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(binding.learnedToolbar);
        }

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext());
        binding.recyclerViewLearnedWords.setLayoutManager(layoutManager);
        binding.recyclerViewLearnedWords.setHasFixedSize(true);
        adapter = new WordRecyclerViewAdapter(getContext(), words, this);
        binding.recyclerViewLearnedWords.setAdapter(adapter);
        binding.fab.setVisibility(View.INVISIBLE);
    }

    private void settingUpSearch() {
        binding.mSearch.setDimBackground(false);
        binding.mSearch.setShowSearchKey(true);
        binding.mSearch.setOnClearSearchActionListener(() -> {
            if (binding == null) {
                return;
            }
            binding.wordSpinner.setVisibility(View.VISIBLE);
        });
        binding.mSearch.setOnFocusChangeListener((v, hasFocus) -> {
            if (binding == null) {
                return;
            }
            binding.wordSpinner.setVisibility(View.VISIBLE);
        });
        binding.mSearch.setOnLeftMenuClickListener(new FloatingSearchView.OnLeftMenuClickListener() {
            @Override
            public void onMenuOpened() {
                if (binding == null) {
                    return;
                }
                binding.wordSpinner.setVisibility(View.VISIBLE);
            }

            @Override
            public void onMenuClosed() {

            }
        });
        binding.mSearch.setOnClearSearchActionListener(() -> {
            if (binding == null) {
                return;
            }
            binding.wordSpinner.setVisibility(View.VISIBLE);
            updateSearchEmptyState("");
        });

        binding.mSearch.setOnQueryChangeListener((oldQuery, newQuery) -> {
            if (binding == null || adapter == null) {
                return;
            }
            adapter.getFilter().filter(newQuery, count -> {
                if (binding == null || adapter == null) {
                    return;
                }
                updateSearchEmptyState(newQuery);
            });
            binding.wordSpinner.setVisibility(View.INVISIBLE);
        });
    }

    private void updateSearchEmptyState(String query) {
        if (binding == null || adapter == null) {
            return;
        }
        boolean showEmpty = query != null && !query.isEmpty() && adapter.getItemCount() == 0
                && words.size() > 0;
        binding.noSearchResults.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
    }

    /// setup fab

    private void setUpFab() {
        binding.fab.setColorNormal(requireContext().getColor(R.color.colorPrimary));
        binding.fab.setColorPressed(requireContext().getColor(R.color.colorPrimaryDark));
        int sheetColor = requireContext().getColor(R.color.colorPrimary);
        int fabColor = requireContext().getColor(R.color.beginnerS);
        MaterialSheetFab materialSheetFab = new MaterialSheetFab<>(binding.fab, binding.fabSheet, binding.overlay,
                sheetColor, fabColor);

        binding.advanceFab.setOnClickListener(view -> startLearnedPractice("advance"));

        binding.intermediateFab.setOnClickListener(view -> startLearnedPractice("intermediate"));

        binding.beginnerFab.setOnClickListener(view -> {
            startLearnedPractice("beginner");
            isShowingFabOption = false;
        });
    }

    private void startLearnedPractice(String practiceLevel) {
        prefs.setPracticeMode("learned");
        prefs.setLevel(practiceLevel);
        Context appContext = requireContext().getApplicationContext();
        VocabularyRepository existingRepository = repository;
        loader.execute(() -> {
            VocabularyRepository loadedRepository = existingRepository != null
                    ? existingRepository
                    : new VocabularyRepository(appContext);
            int learnedCount;
            if (practiceLevel.equalsIgnoreCase("intermediate")) {
                learnedCount = loadedRepository.getIntermediateLearnedCount();
            } else if (practiceLevel.equalsIgnoreCase("advance")) {
                learnedCount = loadedRepository.getAdvanceLearnedCount();
            } else {
                learnedCount = loadedRepository.getBeginnerLearnedCount();
            }
            mainHandler.post(() -> {
                if (binding == null || !isAdded()) {
                    return;
                }
                repository = loadedRepository;
                if (learnedCount >= 1) {
                    requireContext().startActivity(new Intent(getContext(), Practice.class));
                } else {
                    Toast.makeText(getContext(), "No learned words in this level", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    /// // Spinner--------------------------

    protected void fabAnimation(boolean isVisible) {
        if (binding == null) {
            return;
        }
        if (isVisible) {
            binding.fab.animate().translationY(0f);
        } else {
            binding.fab.animate().translationY(60f + 500);
        }
    }

    // ---------------------------------------

    private void loadLearnedWords(int selection) {
        if (binding == null) {
            return;
        }
        currentSelection = selection;
        final int requestId = ++loadGeneration;
        Context appContext = requireContext().getApplicationContext();
        VocabularyRepository existingRepository = repository;
        loader.execute(() -> {
            VocabularyRepository loadedRepository = existingRepository != null
                    ? existingRepository
                    : new VocabularyRepository(appContext);
            List<Word> loaded;
            if (selection == 1) {
                loaded = loadedRepository.getIntermediateLearnedWords();
            } else if (selection == 2) {
                loaded = loadedRepository.getAdvanceLearnedWords();
            } else {
                loaded = loadedRepository.getBeginnerLearnedWords();
            }
            mainHandler.post(() -> {
                if (binding == null || adapter == null || requestId != loadGeneration) {
                    return;
                }
                repository = loadedRepository;
                words.clear();
                words.addAll(loaded);
                adapter.notifyDataSetChanged();
                binding.noSearchResults.setVisibility(View.GONE);
                if (words.size() <= 0) {
                    binding.havenotlearned.setVisibility(View.VISIBLE);
                    binding.noLearnedImage.setVisibility(View.VISIBLE);
                    binding.nlStartLearning.setVisibility(View.VISIBLE);
                    binding.fab.setVisibility(View.INVISIBLE);
                } else {
                    binding.havenotlearned.setVisibility(View.INVISIBLE);
                    binding.noLearnedImage.setVisibility(View.INVISIBLE);
                    binding.nlStartLearning.setVisibility(View.INVISIBLE);
                    binding.fab.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private void setSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.spinner_options, R.layout.search_level_spinner);
        adapter.setDropDownViewResource(R.layout.search_level_spinner_dropdown);
        binding.wordSpinner.setAdapter(adapter);

        binding.wordSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (binding == null) {
                    return;
                }
                if (i == currentSelection) {
                    return;
                }
                if (i == 0) {
                    prefs.setPrevLearnedSelection(0);
                    level = "beginner";
                    loadLearnedWords(0);
                }
                if (i == 1) {
                    prefs.setPrevLearnedSelection(1);
                    level = "intermediate";
                    loadLearnedWords(1);
                }

                if (i == 2) {
                    prefs.setPrevLearnedSelection(2);
                    level = "advance";
                    loadLearnedWords(2);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            if (scrollListener != null) {
                binding.recyclerViewLearnedWords.removeOnScrollListener(scrollListener);
            }
            binding.mSearch.setOnClearSearchActionListener(() -> {
            });
            binding.mSearch.setOnFocusChangeListener((v, hasFocus) -> {
            });
            binding.mSearch.setOnLeftMenuClickListener(new FloatingSearchView.OnLeftMenuClickListener() {
                @Override
                public void onMenuOpened() {
                }

                @Override
                public void onMenuClosed() {
                }
            });
            binding.mSearch.setOnQueryChangeListener((oldQuery, newQuery) -> {
            });
            binding.wordSpinner.setOnItemSelectedListener(null);
        }
        scrollListener = null;
        loadGeneration++;
        loader.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (adapter != null) {
            adapter.onDestroy();
        }
        if (ttsController != null) {
            ttsController.shutdown();
            ttsController = null;
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (ttsController != null) {
            ttsController.stop();
        }
    }

    @Override
    public void onMethodCallback(String word) {
        if (ttsController != null && ttsController.isReady()) {
            ttsController.speak(word, true);
        }
    }
}
