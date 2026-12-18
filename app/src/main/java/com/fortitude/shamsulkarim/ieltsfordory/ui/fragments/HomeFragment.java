package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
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

/**
 * Created by Shamsul Karim on 13-Dec-16.
 */

public class HomeFragment extends Fragment {

    private HomeFragmentBinding binding;
    private VocabularyRepository repository;
    private AppPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = HomeFragmentBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        prefs = AppPreferences.get(requireContext());
        StatusBarBlend.paint(requireActivity().getWindow(),
                requireContext().getColor(R.color.primary_background_color));

        repository = new VocabularyRepository(requireContext());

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
        setBeginnerProgress();
        setIntermediateProgress();
        setAdvanceProgress();
    }

    private void setAdvanceProgress() {
        int totalAdvCount = repository.getTotalAdvanceCount();
        int learned = repository.getAdvanceLearnedCount();
        int percentage = percentageOf(learned, totalAdvCount);

        binding.advancePie.setMaxPercentage(100);
        binding.advancePie.setPercentage(percentage);
    }

    private void setIntermediateProgress() {
        int totalInterCount = repository.getTotalIntermediateCount();
        int learned = repository.getIntermediateLearnedCount();
        int percentage = percentageOf(learned, totalInterCount);

        binding.intermediatePie.setMaxPercentage(100);
        binding.intermediatePie.setPercentage(percentage);
    }

    private void setBeginnerProgress() {
        int totalBeginnerCount = repository.getTotalBeginnerCount();
        int learned = repository.getBeginnerLearnedCount();
        int percentage = percentageOf(learned, totalBeginnerCount);

        binding.profilePieView.setMaxPercentage(100);
        binding.profilePieView.setPercentage(percentage);
    }

    private int percentageOf(int learned, int total) {
        if (total <= 0) {
            return 0;
        }
        return (learned * 100) / total;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
