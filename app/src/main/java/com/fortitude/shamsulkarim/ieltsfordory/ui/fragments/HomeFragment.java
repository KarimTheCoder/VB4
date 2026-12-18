package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.HomeFragmentBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.train.PretrainActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created by Shamsul Karim on 13-Dec-16.
 */

public class HomeFragment extends Fragment {

    private HomeFragmentBinding binding;
    private AppPreferences prefs;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = HomeFragmentBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        prefs = AppPreferences.get(requireContext());
        StatusBarBlend.paint(requireActivity().getWindow(),
                requireContext().getColor(R.color.primary_background_color));

        if (!prefs.isHomeVisited()) {
            prefs.setHomeVisited(true);
        }

        binding.advanceCardHome.setPreventCornerOverlap(false);
        binding.intermediateCardHome.setPreventCornerOverlap(false);
        binding.beginnerCardHome.setPreventCornerOverlap(false);

        binding.advanceCardHome.setOnClickListener(view -> {
            prefs.setLevel("advance");
            requireContext().startActivity(new Intent(requireContext(), PretrainActivity.class));
        });

        binding.intermediateCardHome.setOnClickListener(view -> {
            prefs.setLevel("intermediate");
            requireContext().startActivity(new Intent(requireContext(), PretrainActivity.class));
        });

        binding.beginnerCardHome.setOnClickListener(view -> {
            prefs.setLevel("beginner");
            requireContext().startActivity(new Intent(requireContext(), PretrainActivity.class));
        });

        setProgress();

        return v;
    }

    private void setProgress() {
        Context appContext = requireContext().getApplicationContext();
        loader.execute(() -> {
            VocabularyRepository repository = new VocabularyRepository(appContext);
            int beginner = percentageOf(repository.getBeginnerLearnedCount(), repository.getTotalBeginnerCount());
            int intermediate = percentageOf(repository.getIntermediateLearnedCount(), repository.getTotalIntermediateCount());
            int advance = percentageOf(repository.getAdvanceLearnedCount(), repository.getTotalAdvanceCount());
            mainHandler.post(() -> {
                if (binding == null) {
                    return;
                }
                binding.profilePieView.setMaxPercentage(100);
                binding.profilePieView.setPercentage(beginner);
                binding.intermediatePie.setMaxPercentage(100);
                binding.intermediatePie.setPercentage(intermediate);
                binding.advancePie.setMaxPercentage(100);
                binding.advancePie.setPercentage(advance);
            });
        });
    }

    private int percentageOf(int learned, int total) {
        if (total <= 0) {
            return 0;
        }
        return (learned * 100) / total;
    }

    @Override
    public void onDestroyView() {
        loader.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroyView();
        binding = null;
    }
}
