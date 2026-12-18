package com.fortitude.shamsulkarim.ieltsfordory.data.utils;


import android.content.Context;
import android.util.Log;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.GREWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.IELTSWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.SATWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.databases.TOEFLWordDatabase;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;

public class DatabaseChecker {

    public static final String TAG = DatabaseChecker.class.getSimpleName();
    private final Context context;

    private final IELTSWordDatabase ieltsWordDatabase;
    private final TOEFLWordDatabase toeflWordDatabase;
    private final SATWordDatabase satWordDatabase;
    private final GREWordDatabase greWordDatabase;

    public DatabaseChecker(Context context) {

        this.context = context;
        ieltsWordDatabase = IELTSWordDatabase.getInstance(context);
        toeflWordDatabase = TOEFLWordDatabase.getInstance(context);
        satWordDatabase = SATWordDatabase.getInstance(context);
        greWordDatabase = GREWordDatabase.getInstance(context);


        isDatabaseLoaded();

    }

    public boolean isDatabaseLoaded() {

        AppPreferences prefs = AppPreferences.get(context);
        boolean ieltsActive = prefs.isIELTSActive();
        boolean toeflActive = prefs.isTOEFLActive();
        boolean satActive = prefs.isSATActive();
        boolean greActive = prefs.isGREActive();

        boolean ieltsLoaded = !ieltsActive || isIELTSDatabaseLoaded();
        boolean toeflLoaded = !toeflActive || isTOEFLDatabaseLoaded();
        boolean satLoaded = !satActive || isSATLDatabaseLoaded();
        boolean greLoaded = !greActive || isGRELDatabaseLoaded();

        Log.i(TAG, "ielts active=" + ieltsActive + " loaded=" + ieltsLoaded
                + " size=" + ieltsWordDatabase.countRows());
        Log.i(TAG, "toefl active=" + toeflActive + " loaded=" + toeflLoaded
                + " size=" + toeflWordDatabase.countRows());
        Log.i(TAG, "sat active=" + satActive + " loaded=" + satLoaded
                + " size=" + satWordDatabase.countRows());
        Log.i(TAG, "gre active=" + greActive + " loaded=" + greLoaded
                + " size=" + greWordDatabase.countRows());

        return ieltsLoaded && toeflLoaded && satLoaded && greLoaded;
    }

    public boolean isIELTSDatabaseLoaded() {

        int wordsInDatabase = ieltsWordDatabase.countRows();
        int wordsInArray = context.getResources().getStringArray(R.array.IELTS_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public int getCurrentIELTSDatabaseSize() {

        return ieltsWordDatabase.countRows();

    }

    public int getCurrentTOEFLDatabaseSize() {

        return toeflWordDatabase.countRows();

    }

    public int getCurrentSAtDatabaseSize() {

        return satWordDatabase.countRows();

    }

    public int getCurrentGREDatabaseSize() {

        return greWordDatabase.countRows();

    }

    public boolean isTOEFLDatabaseLoaded() {

        int wordsInDatabase = toeflWordDatabase.countRows();
        int wordsInArray = context.getResources().getStringArray(R.array.TOEFL_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public boolean isSATLDatabaseLoaded() {

        int wordsInDatabase = satWordDatabase.countRows();
        int wordsInArray = context.getResources().getStringArray(R.array.SAT_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public boolean isGRELDatabaseLoaded() {

        int wordsInDatabase = greWordDatabase.countRows();
        int wordsInArray = context.getResources().getStringArray(R.array.GRE_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }


}
