package com.fortitude.shamsulkarim.ieltsfordory.utility.notification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.service.notification.StatusBarNotification;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;

@RunWith(AndroidJUnit4.class)
public class ReminderTest {

    private static final String PREFS = "RemindMePref";

    private Context context;
    private LocalData localData;
    private NotificationManager notificationManager;
    private boolean originalStatus;
    private int originalHour;
    private int originalMin;
    private int originalDays;
    private int originalReceiverState;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        localData = new LocalData(context);
        notificationManager = context.getSystemService(NotificationManager.class);
        originalStatus = localData.getReminderStatus();
        originalHour = localData.get_hour();
        originalMin = localData.get_min();
        originalDays = localData.getReminderDays();
        originalReceiverState = context.getPackageManager()
                .getComponentEnabledSetting(new ComponentName(context, AlarmReceiver.class));
        grantNotificationPermission();
        notificationManager.cancel(NotificationScheduler.DAILY_REMINDER_REQUEST_CODE);
    }

    @After
    public void tearDown() {
        NotificationScheduler.cancelReminder(context, AlarmReceiver.class);
        localData.setReminderStatus(originalStatus);
        localData.set_hour(originalHour);
        localData.set_min(originalMin);
        localData.setReminderDays(originalDays);
        if (originalStatus) {
            NotificationScheduler.setReminder(context, AlarmReceiver.class, originalHour, originalMin);
        } else {
            context.getPackageManager().setComponentEnabledSetting(
                    new ComponentName(context, AlarmReceiver.class),
                    originalReceiverState,
                    PackageManager.DONT_KILL_APP);
        }
        notificationManager.cancel(NotificationScheduler.DAILY_REMINDER_REQUEST_CODE);
    }

    @Test
    public void reminderDefaultsToOffAtEightPmOnEveryDay() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().remove("reminderStatus").remove("hour").remove("min").remove("days").commit();

        LocalData fresh = new LocalData(context);
        assertFalse(fresh.getReminderStatus());
        assertEquals(20, fresh.get_hour());
        assertEquals(0, fresh.get_min());
        assertEquals(LocalData.ALL_DAYS, fresh.getReminderDays());
        for (int day = Calendar.SUNDAY; day <= Calendar.SATURDAY; day++) {
            assertTrue(fresh.isReminderDay(day));
        }
    }

    @Test
    public void statusTimeAndSelectedDaysAreStored() {
        localData.setReminderStatus(true);
        localData.set_hour(7);
        localData.set_min(30);
        int monday = 1 << (Calendar.MONDAY - 1);
        int friday = 1 << (Calendar.FRIDAY - 1);
        localData.setReminderDays(monday | friday);

        LocalData stored = new LocalData(context);
        assertTrue(stored.getReminderStatus());
        assertEquals(7, stored.get_hour());
        assertEquals(30, stored.get_min());
        assertTrue(stored.isReminderDay(Calendar.MONDAY));
        assertTrue(stored.isReminderDay(Calendar.FRIDAY));
        assertFalse(stored.isReminderDay(Calendar.SUNDAY));
        assertFalse(stored.isReminderDay(Calendar.SATURDAY));
    }

    @Test
    public void alarmOnAnUnselectedDayDoesNotNotify() {
        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        localData.setReminderDays(LocalData.ALL_DAYS & ~(1 << (today - 1)));

        new AlarmReceiver().onReceive(context, new Intent());

        assertNull(activeReminder());
    }

    @Test
    public void alarmOnASelectedDayNotifies() {
        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        localData.setReminderDays(1 << (today - 1));

        new AlarmReceiver().onReceive(context, new Intent());

        StatusBarNotification reminder = activeReminder();
        assertNotNull(reminder);
        assertEquals("Vocabulary Builder", reminder.getNotification().extras.getString(Notification.EXTRA_TITLE));
        assertEquals("Come on! Let's learn some vocabulary",
                reminder.getNotification().extras.getString(Notification.EXTRA_TEXT));
    }

    @Test
    public void bootLeavesTheReminderOff() {
        localData.setReminderStatus(false);
        context.getPackageManager().setComponentEnabledSetting(
                new ComponentName(context, AlarmReceiver.class),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);

        new AlarmReceiver().onReceive(context, new Intent(Intent.ACTION_BOOT_COMPLETED));

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, receiverState());
        assertNull(activeReminder());
    }

    @Test
    public void bootReschedulesWhenTheReminderIsOn() {
        localData.setReminderStatus(true);
        localData.set_hour(18);
        localData.set_min(15);
        context.getPackageManager().setComponentEnabledSetting(
                new ComponentName(context, AlarmReceiver.class),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);

        new AlarmReceiver().onReceive(context, new Intent(Intent.ACTION_BOOT_COMPLETED));

        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, receiverState());
        assertNull(activeReminder());
    }

    private int receiverState() {
        return context.getPackageManager()
                .getComponentEnabledSetting(new ComponentName(context, AlarmReceiver.class));
    }

    private StatusBarNotification activeReminder() {
        for (StatusBarNotification notification : notificationManager.getActiveNotifications()) {
            if (notification.getId() == NotificationScheduler.DAILY_REMINDER_REQUEST_CODE) {
                return notification;
            }
        }
        return null;
    }

    private void grantNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .grantRuntimePermission(context.getPackageName(), Manifest.permission.POST_NOTIFICATIONS);
    }
}
