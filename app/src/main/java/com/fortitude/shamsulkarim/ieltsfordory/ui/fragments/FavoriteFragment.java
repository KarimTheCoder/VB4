package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.fortitude.shamsulkarim.ieltsfordory.adapters.FavoriteRecyclerViewAdapter;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.FragmentFavoriteWordsBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.practice.Practice;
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
public class FavoriteFragment extends Fragment
        implements FavoriteRecyclerViewAdapter.AdapterCallback {

    private FragmentFavoriteWordsBinding binding;
    private VocabularyRepository repository;
    private FavoriteRecyclerViewAdapter adapter;
    static public final List<Word> words = new ArrayList<>();
    private boolean fabVisible = true;
    private AppPreferences prefs;
    private boolean isFabOptionOn = false;
    private TtsController ttsController;
    private int lastRecyclerViewPosition;
    private RecyclerView.OnScrollListener scrollListener;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoriteWordsBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        StatusBarBlend.paint(requireActivity().getWindow(), requireContext().getColor(R.color.colorPrimary));
        StatusBarBlend.extendUnderStatusBar(binding.favoriteToolbar);

        ttsController = new TtsController(requireContext());

        binding.fabFavorite.setColorNormal(requireContext().getColor(R.color.colorPrimary));
        binding.fabFavorite.setColorPressed(requireContext().getColor(R.color.colorPrimaryDark));

        prefs = AppPreferences.get(requireContext());

        binding.favoriteToolbar.setTitle("FAVORITE");
        binding.favoriteToolbar.setTitleTextColor(requireContext().getColor(R.color.beginnerS));
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(binding.favoriteToolbar);
        }

        binding.havenotlearned.setVisibility(View.INVISIBLE);
        binding.noFavoriteImage.setVisibility(View.INVISIBLE);

        binding.recyclerViewFavoriteWords.setHasFixedSize(true);
        adapter = new FavoriteRecyclerViewAdapter(getContext(), words, this);
        binding.recyclerViewFavoriteWords.setAdapter(adapter);
        final LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        binding.recyclerViewFavoriteWords.setLayoutManager(layoutManager);

        lastRecyclerViewPosition = prefs.getFavoriteScrollPos();
        words.clear();
        addFavoriteWord();
        scrollListener = new RecyclerView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (binding == null) {
                    return;
                }
                lastRecyclerViewPosition = layoutManager.findFirstVisibleItemPosition();
            }

            @Override
            public void onScrolled(@NotNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (binding == null) {
                    return;
                }

                if (dy > 0) {
                    System.out.println("Scrolled Downwards");
                    fabAnimation(false);

                    if (isFabOptionOn) {
                        binding.fabFavorite.animate().rotation(-20f);
                        isFabOptionOn = false;
                    }

                } else if (dy < 0) {
                    System.out.println("Scrolled Upwards");
                    fabAnimation(true);

                } else {
                    System.out.println("No Vertical Scrolled");
                }
            }
        };
        binding.recyclerViewFavoriteWords.addOnScrollListener(scrollListener);

        binding.fabFavorite.setOnClickListener(view -> {
            if (words.size() < 1) {
                Toast.makeText(view.getContext(), "At least one word needed", Toast.LENGTH_LONG).show();
            } else {
                prefs.setPracticeMode("favorite");
                Intent intent = new Intent(getContext(), Practice.class);
                requireContext().startActivity(intent);
            }
        });

        // SEARCH
        binding.mSearch.setDimBackground(false);
        binding.mSearch.setShowSearchKey(true);

        binding.mSearch.setOnQueryChangeListener((oldQuery, newQuery) -> {
            if (binding == null || adapter == null) {
                return;
            }
            adapter.getFilter().filter(newQuery);
        });

        return v;
    }

    // ----------------------------------------------------------------------------------------------------

    public void addFavoriteWord() {
        Context appContext = requireContext().getApplicationContext();
        loader.execute(() -> {
            VocabularyRepository loadedRepository = new VocabularyRepository(appContext);
            List<Word> loaded = loadedRepository.getFavoriteWords();
            mainHandler.post(() -> {
                if (binding == null || adapter == null) {
                    return;
                }
                repository = loadedRepository;
                words.clear();
                words.addAll(loaded);
                adapter.notifyDataSetChanged();
                if (words.size() >= 1) {
                    binding.havenotlearned.setVisibility(View.INVISIBLE);
                    binding.noFavoriteImage.setVisibility(View.INVISIBLE);
                } else {
                    binding.havenotlearned.setVisibility(View.VISIBLE);
                    binding.noFavoriteImage.setVisibility(View.VISIBLE);
                }
                binding.recyclerViewFavoriteWords.scrollToPosition(lastRecyclerViewPosition);
            });
        });
    }

    protected void fabAnimation(boolean isVisible) {
        if (binding == null || fabVisible == isVisible) {
            return;
        }
        fabVisible = isVisible;
        binding.fabFavorite.animate().cancel();
        binding.fabFavorite.animate().translationY(isVisible ? 0f : 500f);
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            if (scrollListener != null) {
                binding.recyclerViewFavoriteWords.removeOnScrollListener(scrollListener);
            }
            binding.mSearch.setOnQueryChangeListener((oldQuery, newQuery) -> {
            });
        }
        scrollListener = null;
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
        if (prefs != null) {
            prefs.setFavoriteScrollPos(lastRecyclerViewPosition);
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
    public void onMethodCallback(String wordName) {
        if (ttsController != null && ttsController.isReady()) {
            ttsController.speak(wordName, true);
        }
        Toast.makeText(getContext(), "Hello there, this is a callback", Toast.LENGTH_LONG).show();
    }
}
