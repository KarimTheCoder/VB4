package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arlib.floatingsearchview.FloatingSearchView;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.adapters.WordRecyclerViewAdapter;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.FragmentNewWordBinding;
import com.fortitude.shamsulkarim.ieltsfordory.utility.tts.TtsController;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AllWordsFragment extends Fragment
        implements WordRecyclerViewAdapter.WordAdapterCallback {

    private FragmentNewWordBinding binding;
    private VocabularyRepository repository;
    private WordRecyclerViewAdapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private final ArrayList<Object> words = new ArrayList<>();
    private AppPreferences prefs;
    private TtsController ttsController;
    private RecyclerView.OnScrollListener scrollListener;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int loadGeneration;
    private int currentSelection = -1;
    private boolean restoreScrollAfterLoad;

    public AllWordsFragment() {
        // Required empty public constructor
    }

    public static final class AllWordsLogic {
        private AllWordsLogic() {
        }

        public static int normalizeSelection(int selection) {
            return (selection >= 0 && selection <= 2) ? selection : 0;
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        binding = FragmentNewWordBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        StatusBarBlend.paint(requireActivity().getWindow(), requireContext().getColor(R.color.colorPrimary));
        StatusBarBlend.extendUnderStatusBar(binding.wordToolbar);

        prefs = AppPreferences.get(requireContext());
        ttsController = new TtsController(requireContext());

        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(binding.wordToolbar);
            binding.wordToolbar.setTitle("");
        }

        setupSpinner();
        setupRecycler();

        int selection = 0;
        if (!prefs.contains(AppPreferences.KEY_PREV_SELECTION)) {
            prefs.setPrevWordSelection(0);
            prefs.setWordFirstVisiblePos(0);
            prefs.setWordFirstOffsetTop(0);
        } else {
            selection = AllWordsLogic.normalizeSelection(prefs.getPrevWordSelection());
        }

        restoreScrollAfterLoad = true;
        showWordsForSelection(selection);
        attachScrollPersistence();
        binding.wordSpinner.setSelection(selection);

        // SEARCH
        setupSearch();

        return v;
    }

    private void setupSearch() {
        binding.mSearch.setDimBackground(false);
        binding.mSearch.setShowSearchKey(true);

        binding.mSearch.setOnClearSearchActionListener(() -> {
            if (binding == null) {
                return;
            }
            binding.wordSpinner.setVisibility(View.VISIBLE);
            updateSearchEmptyState("");
            binding.mSearch.clearSearchFocus();
        });

        binding.mSearch.setOnFocusChangeListener(new FloatingSearchView.OnFocusChangeListener() {
            @Override
            public void onFocus() {
                if (binding == null) {
                    return;
                }
                if (binding.mSearch.getQuery().isEmpty()) {
                    binding.wordSpinner.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFocusCleared() {
                if (binding == null) {
                    return;
                }
                if (!binding.mSearch.getQuery().isEmpty()) {
                    // Wait for the library unfocus animation, which hides the back arrow.
                    binding.mSearch.postDelayed(() -> {
                        if (binding == null) {
                            return;
                        }
                        if (!binding.mSearch.getQuery().isEmpty()) {
                            binding.mSearch.setSearchFocused(true);
                        }
                    }, 400);
                }
            }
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
        boolean showEmpty = query != null && !query.isEmpty() && adapter.getItemCount() == 0;
        binding.noSearchResults.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
    }

    private void setupRecycler() {
        layoutManager = new LinearLayoutManager(getContext());
        binding.newRecyclerView.setLayoutManager(layoutManager);
        binding.newRecyclerView.setHasFixedSize(true);
        adapter = new WordRecyclerViewAdapter(getContext(), words, this);
        binding.newRecyclerView.setAdapter(adapter);
    }

    private void showWordsForSelection(int selection) {
        if (binding == null || adapter == null) {
            return;
        }
        final int normalizedSelection = AllWordsLogic.normalizeSelection(selection);
        currentSelection = normalizedSelection;
        final int requestId = ++loadGeneration;
        final boolean restoreScroll = restoreScrollAfterLoad;
        restoreScrollAfterLoad = false;
        Context appContext = requireContext().getApplicationContext();
        VocabularyRepository existingRepository = repository;
        loader.execute(() -> {
            VocabularyRepository loadedRepository = existingRepository != null
                    ? existingRepository
                    : new VocabularyRepository(appContext);
            List<Word> loaded = new ArrayList<>();
            if (normalizedSelection == 0) {
                loaded.addAll(loadedRepository.getBeginnerVocabulary());
            } else if (normalizedSelection == 1) {
                loaded.addAll(loadedRepository.getIntermediateVocabulary());
            } else if (normalizedSelection == 2) {
                loaded.addAll(loadedRepository.getAdvanceVocabulary());
            }
            mainHandler.post(() -> {
                if (binding == null || adapter == null || requestId != loadGeneration) {
                    return;
                }
                repository = loadedRepository;
                words.clear();
                words.addAll(loaded);
                adapter.notifyDataSetChanged();
                if (restoreScroll) {
                    restoreScrollPosition();
                } else if (layoutManager instanceof LinearLayoutManager) {
                    ((LinearLayoutManager) layoutManager).scrollToPositionWithOffset(0, 0);
                }
            });
        });
    }

    private void attachScrollPersistence() {
        scrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NotNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (binding == null) {
                    return;
                }
                LinearLayoutManager lm = (LinearLayoutManager) rv.getLayoutManager();
                if (lm != null) {
                    int pos = lm.findFirstVisibleItemPosition();
                    View first = lm.findViewByPosition(pos);
                    int offset = first == null ? 0 : first.getTop();
                    prefs.setWordFirstVisiblePos(pos);
                    prefs.setWordFirstOffsetTop(offset);
                }
            }
        };
        binding.newRecyclerView.addOnScrollListener(scrollListener);
    }

    private void restoreScrollPosition() {
        int pos = prefs.getWordFirstVisiblePos();
        int offset = prefs.getWordFirstOffsetTop();
        if (layoutManager instanceof LinearLayoutManager) {
            ((LinearLayoutManager) layoutManager).scrollToPositionWithOffset(pos, offset);
        }
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.spinner_options, R.layout.search_level_spinner);
        spinnerAdapter.setDropDownViewResource(R.layout.search_level_spinner_dropdown);
        binding.wordSpinner.setAdapter(spinnerAdapter);

        binding.wordSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (binding == null) {
                    return;
                }
                if (i >= 0 && i <= 2) {
                    prefs.setPrevWordSelection(i);
                    if (i == currentSelection) {
                        return;
                    }
                    showWordsForSelection(i);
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
                binding.newRecyclerView.removeOnScrollListener(scrollListener);
            }
            binding.mSearch.setOnClearSearchActionListener(() -> {
            });
            binding.mSearch.setOnFocusChangeListener(new FloatingSearchView.OnFocusChangeListener() {
                @Override
                public void onFocus() {
                }

                @Override
                public void onFocusCleared() {
                }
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
