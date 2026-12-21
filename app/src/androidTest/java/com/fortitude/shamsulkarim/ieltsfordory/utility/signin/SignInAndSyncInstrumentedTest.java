package com.fortitude.shamsulkarim.ieltsfordory.utility.signin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.GREWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IELTSWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.SATWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.TOEFLWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.ui.viewmodel.SettingActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class SignInAndSyncInstrumentedTest {

    private static final int SNAPSHOT_MAX_ID = 4;
    private static final String PREFS_NAME = "com.example.shamsulkarim.vocabulary";

    private Context ctx;
    private SharedPreferences sp;
    private VocabularyRepository repo;

    private Map<Integer, String[]> ieltsSnapshot;
    private Map<Integer, String[]> toeflSnapshot;
    private Map<Integer, String[]> satSnapshot;
    private Map<Integer, String[]> greSnapshot;

    private boolean hadUserName;
    private String prevUserName;
    private boolean hadBeginner;
    private int prevBeginner;
    private boolean hadIntermediate;
    private int prevIntermediate;
    private boolean hadAdvance;
    private int prevAdvance;

    @Before
    public void setUp() {
        ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        repo = new VocabularyRepository(ctx);

        ieltsSnapshot = readRowFlags(IELTSWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID);
        toeflSnapshot = readRowFlags(TOEFLWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID);
        satSnapshot = readRowFlags(SATWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID);
        greSnapshot = readRowFlags(GREWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID);

        hadUserName = sp.contains("userName");
        prevUserName = sp.getString("userName", null);
        hadBeginner = sp.contains("beginner");
        prevBeginner = sp.getInt("beginner", 0);
        hadIntermediate = sp.contains("intermediate");
        prevIntermediate = sp.getInt("intermediate", 0);
        hadAdvance = sp.contains("advance");
        prevAdvance = sp.getInt("advance", 0);
    }

    @After
    public void tearDown() {
        restoreExam(ieltsSnapshot, (id, fav, learned) -> {
            repo.updateIELTSFavoriteState(id, fav);
            repo.updateIELTSLearnState(id, learned);
        });
        restoreExam(toeflSnapshot, (id, fav, learned) -> {
            repo.updateTOEFLFavoriteState(id, fav);
            repo.updateTOEFLLearnState(id, learned);
        });
        restoreExam(satSnapshot, (id, fav, learned) -> {
            repo.updateSATFavoriteState(id, fav);
            repo.updateSATLearnState(id, learned);
        });
        restoreExam(greSnapshot, (id, fav, learned) -> {
            repo.updateGREFavoriteState(id, fav);
            repo.updateGRELearnState(id, learned);
        });

        SharedPreferences.Editor editor = sp.edit();
        if (hadUserName) {
            editor.putString("userName", prevUserName);
        } else {
            editor.remove("userName");
        }
        if (hadBeginner) {
            editor.putInt("beginner", prevBeginner);
        } else {
            editor.remove("beginner");
        }
        if (hadIntermediate) {
            editor.putInt("intermediate", prevIntermediate);
        } else {
            editor.remove("intermediate");
        }
        if (hadAdvance) {
            editor.putInt("advance", prevAdvance);
        } else {
            editor.remove("advance");
        }
        editor.commit();
    }

    @FunctionalInterface
    private interface RowRestorer {
        void restore(String id, String fav, String learned);
    }

    private static Map<Integer, String[]> readRowFlags(Cursor cursor, int maxId) {
        Map<Integer, String[]> rows = new HashMap<>();
        if (cursor == null) {
            return rows;
        }
        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                if (id >= 1 && id <= maxId) {
                    String fav = cursor.getString(2);
                    String learned = cursor.getString(3);
                    rows.put(id, new String[]{fav != null ? fav : "False", learned != null ? learned : "False"});
                }
            }
        } finally {
            cursor.close();
        }
        return rows;
    }

    private static void restoreExam(Map<Integer, String[]> snapshot, RowRestorer restorer) {
        if (snapshot == null) {
            return;
        }
        for (Map.Entry<Integer, String[]> entry : snapshot.entrySet()) {
            String[] flags = entry.getValue();
            restorer.restore(String.valueOf(entry.getKey()), flags[0], flags[1]);
        }
    }

    private String[] getIeltsRow(int id) {
        return readRowFlags(IELTSWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID).get(id);
    }

    private String[] getToeflRow(int id) {
        return readRowFlags(TOEFLWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID).get(id);
    }

    private String[] getSatRow(int id) {
        return readRowFlags(SATWordDatabase.getInstance(ctx).getData(), SNAPSHOT_MAX_ID).get(id);
    }

    @Test
    public void emptyCloudNodeShowsNoDialog() {
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                try {
                    signIn.handleCloudFields(Collections.emptyMap());
                    assertNull(signIn.getSyncDialogForTesting());
                    assertEquals(View.INVISIBLE, activity.findViewById(R.id.progressbar).getVisibility());
                } finally {
                    signIn.cleanup();
                }
            });
        }
    }

    @Test
    public void dirtyCloudNodeDoesNotCrashOrWipeLocalProgress() {
        repo.updateIELTSLearnState("1", "True");
        repo.updateIELTSFavoriteState("1", "True");

        Map<String, Object> dirty = new HashMap<>();
        dirty.put(CloudSyncParser.KEY_IELTS_LEARNED, "1+2+abc");
        dirty.put(CloudSyncParser.KEY_IELTS_FAV, "+");
        dirty.put(CloudSyncParser.KEY_TOEFL_LEARNED, "");
        dirty.put(CloudSyncParser.KEY_TOEFL_FAV, 123L);
        dirty.put(CloudSyncParser.KEY_SAT_LEARNED, Boolean.TRUE);
        dirty.put(CloudSyncParser.KEY_SAT_FAV, Collections.singletonMap("nested", "obj"));
        dirty.put(CloudSyncParser.KEY_GRE_LEARNED, Arrays.asList(1, 0, 1));
        dirty.put(CloudSyncParser.KEY_GRE_FAV, "101");
        dirty.put(CloudSyncParser.KEY_NAME, 999L);
        dirty.put("extraKey1", "1+1+");
        dirty.put("extraKey2", 42L);

        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                try {
                    signIn.handleCloudFields(dirty);
                    assertNull(signIn.getSyncDialogForTesting());
                    assertEquals(View.INVISIBLE, activity.findViewById(R.id.progressbar).getVisibility());
                } finally {
                    signIn.cleanup();
                }
            });
        }

        String[] row1 = getIeltsRow(1);
        assertNotNull(row1);
        assertTrue("IELTS row 1 fav should stay True", "True".equalsIgnoreCase(row1[0]));
        assertTrue("IELTS row 1 learned should stay True", "True".equalsIgnoreCase(row1[1]));
    }

    @Test
    public void partialValidAndDirtyPayloadSyncsOnlyValidFieldsOnce() {
        repo.updateTOEFLLearnState("1", "True");
        repo.updateSATFavoriteState("1", "True");

        Map<String, Object> payload = new HashMap<>();
        payload.put(CloudSyncParser.KEY_IELTS_LEARNED, "1+0+1+");
        payload.put(CloudSyncParser.KEY_IELTS_FAV, "0+1+0+");
        payload.put(CloudSyncParser.KEY_TOEFL_LEARNED, "bad+data");
        payload.put(CloudSyncParser.KEY_SAT_FAV, 123L);
        payload.put(CloudSyncParser.KEY_NAME, "Pixel4Tester");
        payload.put("extra1", "ignored");
        payload.put("extra2", Boolean.FALSE);
        payload.put("extra3", 7L);
        payload.put("extra4", Collections.singletonList("x"));
        payload.put("extra5", Collections.singletonMap("k", "v"));

        AtomicReference<SignInAndSync> ref = new AtomicReference<>();
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                ref.set(signIn);

                signIn.handleCloudFields(payload);
                AlertDialog firstDialog = signIn.getSyncDialogForTesting();
                assertNotNull(firstDialog);
                assertTrue(firstDialog.isShowing());

                // Second trigger while dialog is showing must not replace/stack it.
                signIn.handleCloudFields(payload);
                assertSame(firstDialog, signIn.getSyncDialogForTesting());

                firstDialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                assertEquals(View.INVISIBLE, activity.findViewById(R.id.progressbar).getVisibility());
                if (ref.get() != null) {
                    ref.get().cleanup();
                }
            });
        }

        String[] ielts1 = getIeltsRow(1);
        String[] ielts2 = getIeltsRow(2);
        String[] ielts3 = getIeltsRow(3);
        assertEquals("False", ielts1[0]);
        assertEquals("True", ielts1[1]);
        assertEquals("True", ielts2[0]);
        assertEquals("False", ielts2[1]);
        assertEquals("False", ielts3[0]);
        assertEquals("True", ielts3[1]);

        String[] toefl1 = getToeflRow(1);
        String[] sat1 = getSatRow(1);
        assertTrue("TOEFL row 1 learned should be untouched (True)", "True".equalsIgnoreCase(toefl1[1]));
        assertTrue("SAT row 1 fav should be untouched (True)", "True".equalsIgnoreCase(sat1[0]));
        assertEquals("Pixel4Tester", sp.getString("userName", null));
    }

    @Test
    public void negativeButtonCancelsWithoutWritingSqlite() {
        repo.updateIELTSLearnState("1", "False");
        sp.edit().putString("userName", "BeforeCancel").commit();

        Map<String, Object> payload = new HashMap<>();
        payload.put(CloudSyncParser.KEY_IELTS_LEARNED, "1+");
        payload.put(CloudSyncParser.KEY_NAME, "ShouldNotApply");

        AtomicReference<SignInAndSync> ref = new AtomicReference<>();
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                ref.set(signIn);

                signIn.handleCloudFields(payload);
                AlertDialog dialog = signIn.getSyncDialogForTesting();
                assertNotNull(dialog);
                assertTrue(dialog.isShowing());

                dialog.getButton(DialogInterface.BUTTON_NEGATIVE).performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                assertNull(ref.get().getSyncDialogForTesting());
                assertEquals(View.INVISIBLE, activity.findViewById(R.id.progressbar).getVisibility());
                ref.get().cleanup();
            });
        }

        String[] ielts1 = getIeltsRow(1);
        assertTrue("IELTS row 1 learned should stay False after cancel", "False".equalsIgnoreCase(ielts1[1]));
        assertEquals("BeforeCancel", sp.getString("userName", null));
    }

    @Test
    public void earlyBackAndDestroyPreventsBadTokenException() {
        Map<String, Object> valid = new HashMap<>();
        valid.put(CloudSyncParser.KEY_IELTS_LEARNED, "1+");
        valid.put(CloudSyncParser.KEY_NAME, "LateArrival");

        AtomicReference<SettingActivity> activityRef = new AtomicReference<>();
        AtomicReference<SignInAndSync> signInRef = new AtomicReference<>();
        AtomicReference<AlertDialog> dialogRef = new AtomicReference<>();

        ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class);
        try {
            scenario.onActivity(activity -> {
                activityRef.set(activity);
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                signInRef.set(signIn);

                signIn.handleCloudFields(valid);
                AlertDialog dialog = signIn.getSyncDialogForTesting();
                assertNotNull(dialog);
                assertTrue(dialog.isShowing());
                dialogRef.set(dialog);

                // Simulate early Back: dismiss via cleanup before window teardown, then finish.
                signIn.cleanup();
                activity.finish();
            });

            scenario.moveToState(Lifecycle.State.DESTROYED);

            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                SettingActivity deadActivity = activityRef.get();
                SignInAndSync deadSignIn = signInRef.get();
                assertFalse(dialogRef.get().isShowing());

                // Late callbacks after destroy must be safe no-ops.
                deadSignIn.handleCloudFields(valid);
                deadSignIn.handleLegacyChildChanged("beginnerLearnedCount", "abc");
                deadActivity.progressStatus(false);

                assertNull(deadSignIn.getSyncDialogForTesting());

                // Also verify a fresh SignInAndSync bound to an already-destroyed activity never shows a dialog.
                SignInAndSync boundToDead = new SignInAndSync(deadActivity, deadActivity);
                try {
                    boundToDead.handleCloudFields(valid);
                    boundToDead.handleLegacyChildChanged("beginnerLearnedCount", "abc");
                    assertNull(boundToDead.getSyncDialogForTesting());
                } finally {
                    boundToDead.cleanup();
                }
            });
        } finally {
            scenario.close();
        }
    }

    @Test
    public void legacyOnChildChangedHandlesDirtyAndValidInputs() {
        sp.edit()
                .putInt("beginner", 5)
                .putInt("intermediate", 5)
                .putInt("advance", 5)
                .commit();

        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SignInAndSync signIn = new SignInAndSync(activity, activity);
                try {
                    signIn.handleLegacyChildChanged(null, "10");
                    signIn.handleLegacyChildChanged("beginnerLearnedCount", 99L);
                    signIn.handleLegacyChildChanged("beginnerLearnedCount", "not-a-number");
                    signIn.handleLegacyChildChanged("beginnerLearnedCount", "1+0+");
                    signIn.handleLegacyChildChanged("intermediateFavCount", "bad-bitstring");
                    signIn.handleLegacyChildChanged("advanceFavCount", Collections.singletonMap("a", 1));

                    assertEquals(5, sp.getInt("beginner", -1));
                    assertEquals(5, sp.getInt("intermediate", -1));
                    assertEquals(5, sp.getInt("advance", -1));

                    signIn.handleLegacyChildChanged("intermediateLearnedCount", "999");
                    assertEquals(999, sp.getInt("intermediate", -1));
                } finally {
                    signIn.cleanup();
                }
            });
        }
    }
}
