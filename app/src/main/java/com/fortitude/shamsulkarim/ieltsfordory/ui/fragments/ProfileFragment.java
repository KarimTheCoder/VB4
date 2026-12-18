package com.fortitude.shamsulkarim.ieltsfordory.ui.fragments;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fortitude.shamsulkarim.ieltsfordory.BuildConfig;
import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.utility.StatusBarBlend;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.databinding.FragmentProfileFragmentBinding;
import com.fortitude.shamsulkarim.ieltsfordory.ui.viewmodel.SettingActivity;
import com.fortitude.shamsulkarim.ieltsfordory.utility.notification.AlarmReceiver;
import com.fortitude.shamsulkarim.ieltsfordory.utility.notification.LocalData;
import com.fortitude.shamsulkarim.ieltsfordory.utility.notification.NotificationScheduler;
import com.google.android.material.button.MaterialButton;

import org.jetbrains.annotations.NotNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import de.cketti.mailto.EmailIntentBuilder;

/**
 * A simple {@link Fragment} subclass.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileFragmentBinding binding;
    private final String TAG = "RemindMe";
    private LocalData localData;
    private AppPreferences prefs;
    private TimePickerDialog timePickerDialog;
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (binding == null) {
                    return;
                }
                if (granted && binding.alarmSwitch.isChecked()) {
                    enableReminder();
                } else if (!granted) {
                    binding.alarmSwitch.setChecked(false);
                    Toast.makeText(getContext(), "Notifications are required for the study reminder",
                            Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {

        StatusBarBlend.paint(requireActivity().getWindow(),
                requireContext().getColor(R.color.toolbar_background_color));
        // Inflate the layout for this fragment
        binding = FragmentProfileFragmentBinding.inflate(inflater, container, false);
        View v = binding.getRoot();

        setHasOptionsMenu(true);
        AppCompatActivity activity = (AppCompatActivity) getActivity();

        // ----------------------------

        initialization();

        // -------------------------------

        try {
            if (activity != null) {
                activity.setSupportActionBar(binding.profileToolbar);
            }
        } catch (NullPointerException i) {
            i.printStackTrace();
        }

        return v;
    }

    private void initialization() {

        prefs = AppPreferences.get(requireContext());
        localData = new LocalData(requireContext());

        int hour = localData.get_hour();
        int min = localData.get_min();
        binding.alarmTime.setText(getFormatedTime(hour, min));
        boolean reminderOn = localData.getReminderStatus();
        binding.alarmSwitch.setChecked(reminderOn);
        updateSetTimeEnabled(reminderOn);
        setupReminderDays();

        binding.fbCard.setOnClickListener(v -> {
            Uri appUrl = Uri.parse("https://www.facebook.com/FortitudeLearn/");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            startActivity(rateApp);
        });

        binding.instagramCard.setOnClickListener(v -> {
            Uri appUrl = Uri.parse("https://www.instagram.com/fortitudelearn/");
            Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
            startActivity(rateApp);
        });

        if (!prefs.contains(AppPreferences.KEY_WORDS_PER_SESSION)) {
            prefs.setWordsPerSession(5);
        } else {
            prefs.getWordsPerSession();
        }

        if (!prefs.contains(AppPreferences.KEY_REPEATATION_PER_SESSION)) {
            prefs.setRepeatationPerSession(5);
        } else {
            prefs.getRepeatationPerSession();
        }

        binding.profileRateCard.setOnClickListener(v -> {
            if (BuildConfig.FLAVOR.equalsIgnoreCase("free")) {
                Uri appUrl = Uri
                        .parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilder");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                startActivity(rateApp);

            } else if (BuildConfig.FLAVOR.equalsIgnoreCase("huawei")) {
                Uri appUrl = Uri.parse(
                        "https://appgallery.cloud.huawei.com/ag/n/app/C102022895?locale=en_GB&source=appshare&subsource=C102022895");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                startActivity(rateApp);
            } else {
                Uri appUrl = Uri
                        .parse("https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilderPro");
                Intent rateApp = new Intent(Intent.ACTION_VIEW, appUrl);
                startActivity(rateApp);
            }
        });

        binding.bugReportCard.setOnClickListener(v -> {
            try {
                EmailIntentBuilder.from(requireActivity().getBaseContext())
                        .to("fortitudedevs@gmail.com")
                        .subject("VB4 - FL: " + BuildConfig.FLAVOR + " VN: " + BuildConfig.VERSION_NAME + " VC: "
                                + BuildConfig.VERSION_CODE)
                        .body("")
                        .start();
            } catch (NullPointerException ignored) {

            }
        });

        // A reminder starts only when the user turns the switch on.

        binding.alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (needsNotificationPermission()) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                } else {
                    enableReminder();
                }
            } else {
                localData.setReminderStatus(false);
                NotificationScheduler.cancelReminder(requireContext(), AlarmReceiver.class);
                updateSetTimeEnabled(false);
            }
        });

        binding.setAlarm.setOnClickListener(view -> {
            if (localData.getReminderStatus())
                showTimePickerDialog(localData.get_hour(), localData.get_min());
        });
    }

    @Override
    public void onCreateOptionsMenu(@NotNull Menu menu, @NotNull MenuInflater inflater) {
        try {
            requireActivity().getMenuInflater().inflate(R.menu.profile_toolbar_menus, menu);
        } catch (NullPointerException i) {
            i.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.profile_menu_settings) {
            try {
                requireActivity().startActivity(new Intent(getActivity().getBaseContext(), SettingActivity.class));
            } catch (NullPointerException i) {
                i.printStackTrace();
            }
        } else if (item.getItemId() == R.id.menu_item_share) {
            if (BuildConfig.FLAVOR.equalsIgnoreCase("free")) {
                Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                sharingIntent.setType("text/plain");
                String shareBodyText = "https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilder";
                sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Learn vocabulary using this app");
                sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBodyText);
                startActivity(Intent.createChooser(sharingIntent, "Shearing Option"));
            } else if (BuildConfig.FLAVOR.equalsIgnoreCase("huawei")) {
                Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                sharingIntent.setType("text/plain");
                String shareBodyText = "https://appgallery.cloud.huawei.com/ag/n/app/C102022895?locale=en_GB&source=appshare&subsource=C102022895";
                sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Learn vocabulary using this app");
                sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBodyText);
                startActivity(Intent.createChooser(sharingIntent, "Shearing Option"));
            } else {
                Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                sharingIntent.setType("text/plain");
                String shareBodyText = "https://play.google.com/store/apps/details?id=com.fortitude.apps.vocabularybuilderPro";
                sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Learn vocabulary using this app");
                sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBodyText);
                startActivity(Intent.createChooser(sharingIntent, "Shearing Option"));
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDestroyView() {
        if (timePickerDialog != null && timePickerDialog.isShowing()) {
            timePickerDialog.dismiss();
        }
        timePickerDialog = null;
        super.onDestroyView();
        binding = null;
    }

    private boolean suppressDayChange;

    private void setupReminderDays() {
        if (binding == null) {
            return;
        }
        int[] days = {
                Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
                Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
        };
        MaterialButton[] buttons = reminderDayButtons();
        for (int i = 0; i < buttons.length; i++) {
            if (localData.isReminderDay(days[i])) {
                buttons[i].setChecked(true);
            }
            final int day = days[i];
            buttons[i].addOnCheckedChangeListener((button, isChecked) -> {
                if (suppressDayChange) {
                    return;
                }
                int bit = 1 << (day - 1);
                int updated = isChecked
                        ? localData.getReminderDays() | bit
                        : localData.getReminderDays() & ~bit;
                if (updated == 0) {
                    suppressDayChange = true;
                    button.setChecked(true);
                    suppressDayChange = false;
                    Toast.makeText(getContext(), R.string.pick_reminder_day, Toast.LENGTH_SHORT).show();
                    return;
                }
                localData.setReminderDays(updated);
            });
        }
    }

    private void enableReminder() {
        localData.setReminderStatus(true);
        NotificationScheduler.setReminder(requireContext(), AlarmReceiver.class, localData.get_hour(),
                localData.get_min());
        updateSetTimeEnabled(true);
    }

    private MaterialButton[] reminderDayButtons() {
        return new MaterialButton[] {
                binding.reminderDays.dayMon, binding.reminderDays.dayTue, binding.reminderDays.dayWed,
                binding.reminderDays.dayThu, binding.reminderDays.dayFri, binding.reminderDays.daySat,
                binding.reminderDays.daySun
        };
    }

    private void updateSetTimeEnabled(boolean enabled) {
        if (binding == null) {
            return;
        }
        binding.setAlarm.setEnabled(enabled);
        binding.setAlarm.setAlpha(enabled ? 1f : 0.4f);
        for (MaterialButton day : reminderDayButtons()) {
            day.setEnabled(enabled);
            day.setAlpha(enabled ? 1f : 0.4f);
        }
    }

    private boolean needsNotificationPermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED;
    }

    /// SET NOTIFICATION

    private void showTimePickerDialog(int h, int m) {
        timePickerDialog = new TimePickerDialog(getContext(), R.style.CompactTimePickerTheme,
                (timePicker, hour, min) -> {
                    Log.d(TAG, "onTimeSet: hour " + hour);
                    Log.d(TAG, "onTimeSet: min " + min);
                    localData.set_hour(hour);
                    localData.set_min(min);
                    if (binding != null) {
                        binding.alarmTime.setText(getFormatedTime(hour, min));
                    }
                    NotificationScheduler.setReminder(getContext(), AlarmReceiver.class, localData.get_hour(),
                            localData.get_min());
                }, h, m, false);

        timePickerDialog.show();
    }

    public String getFormatedTime(int h, int m) {
        final String OLD_FORMAT = "HH:mm";
        final String NEW_FORMAT = "hh:mm a";

        String oldDateString = h + ":" + m;
        String newDateString = "";

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT, getCurrentLocale());
            Date d = sdf.parse(oldDateString);
            sdf.applyPattern(NEW_FORMAT);
            newDateString = sdf.format(Objects.requireNonNull(d));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return newDateString;
    }

    public Locale getCurrentLocale() {
        return getResources().getConfiguration().getLocales().get(0);
    }
}
