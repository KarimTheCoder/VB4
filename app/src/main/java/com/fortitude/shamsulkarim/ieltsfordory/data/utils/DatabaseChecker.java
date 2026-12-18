package com.fortitude.shamsulkarim.ieltsfordory.data.utils;


import android.content.Context;
import android.util.Log;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.prefs.AppPreferences;
import com.fortitude.shamsulkarim.ieltsfordory.data.source.GREDataSource;
import com.fortitude.shamsulkarim.ieltsfordory.data.source.IELTSDataSource;
import com.fortitude.shamsulkarim.ieltsfordory.data.source.SATDataSource;
import com.fortitude.shamsulkarim.ieltsfordory.data.source.TOEFLDataSource;

public class DatabaseChecker {

    public static final String TAG = DatabaseChecker.class.getSimpleName();
    private final Context context;

    private IELTSDataSource ieltsDataSource;
    private TOEFLDataSource toeflDataSource;
    private SATDataSource satDataSource;
    private GREDataSource greDataSource;

    public DatabaseChecker(Context context) {

        this.context = context;
        ieltsDataSource = new IELTSDataSource(context);
        toeflDataSource = new TOEFLDataSource(context);
        satDataSource = new SATDataSource(context);
        greDataSource = new GREDataSource(context);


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
                + " size=" + ieltsDataSource.getIELTSDatabaseSize());
        Log.i(TAG, "toefl active=" + toeflActive + " loaded=" + toeflLoaded
                + " size=" + toeflDataSource.getTOEFLDatabaseSize());
        Log.i(TAG, "sat active=" + satActive + " loaded=" + satLoaded
                + " size=" + satDataSource.getSATDatabaseSize());
        Log.i(TAG, "gre active=" + greActive + " loaded=" + greLoaded
                + " size=" + greDataSource.getGREDatabaseSize());

        return ieltsLoaded && toeflLoaded && satLoaded && greLoaded;
    }

    public boolean isIELTSDatabaseLoaded() {

        int wordsInDatabase = ieltsDataSource.getIELTSDatabaseSize();
        int wordsInArray = context.getResources().getStringArray(R.array.IELTS_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public int getCurrentIELTSDatabaseSize() {

        return ieltsDataSource.getIELTSDatabaseSize();

    }

    public int getCurrentTOEFLDatabaseSize() {

        return toeflDataSource.getTOEFLDatabaseSize();

    }

    public int getCurrentSAtDatabaseSize() {

        return satDataSource.getSATDatabaseSize();

    }

    public int getCurrentGREDatabaseSize() {

        return greDataSource.getGREDatabaseSize();

    }

    public boolean isTOEFLDatabaseLoaded() {

        int wordsInDatabase = toeflDataSource.getTOEFLDatabaseSize();
        int wordsInArray = context.getResources().getStringArray(R.array.TOEFL_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public boolean isSATLDatabaseLoaded() {

        int wordsInDatabase = satDataSource.getSATDatabaseSize();
        int wordsInArray = context.getResources().getStringArray(R.array.SAT_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }

    public boolean isGRELDatabaseLoaded() {

        int wordsInDatabase = greDataSource.getGREDatabaseSize();
        int wordsInArray = context.getResources().getStringArray(R.array.GRE_words).length;


        if (wordsInDatabase < wordsInArray) {

            return false;
        } else {
            return true;
        }
    }


}
