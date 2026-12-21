package com.fortitude.shamsulkarim.ieltsfordory.utility.signin;


import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AlertDialog;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.utility.connectivity.ConnectivityHelper;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignInAndSync {


    private final VocabularyRepository repository;
    private static final String TAG = "GoogleActivity";
    private final int RC_SIGN_IN = 9001;
    private final FirebaseAuth mAuth;
    private final GoogleSignInClient mGoogleSignInClient;
    private final DatabaseReference ref;
    private final boolean connected;
    private final SharedPreferences sp;
    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final SignInAndSyncCallback callback;

    private DatabaseReference liveSyncRef;
    private ChildEventListener liveSyncListener;
    private DatabaseReference pendingFetchRef;
    private ValueEventListener pendingFetchListener;
    private AlertDialog syncDialog;
    private CloudSyncParser.CloudSyncData pendingCloudData;
    private boolean destroyed;

    public SignInAndSync(Context context, SignInAndSyncCallback callback) {

        this.callback = callback;

        this.context = context;


        connected = ConnectivityHelper.isConnectedToNetwork(context);
        sp = context.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);

        repository = new VocabularyRepository(context);


        //.requestIdToken(getString(R.string.default_web_client_id))
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.google_client_id))
                .requestEmail()
                .build();
        // [END config_signin]
        mGoogleSignInClient = GoogleSignIn.getClient(context, gso);
        mAuth = FirebaseAuth.getInstance();
        // firebase database
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        ref = firebaseDatabase.getReference();


        //todo here are some sign in code

        if (mAuth.getCurrentUser() != null && connected) {

            liveSyncRef = ref.child(mAuth.getCurrentUser().getUid());
            liveSyncListener = new ChildEventListener() {


                @Override
                public void onChildAdded(@NotNull DataSnapshot dataSnapshot, String s) {
                }

                @Override
                public void onChildChanged(@NotNull DataSnapshot dataSnapshot, String s) {
                    handleLegacyChildChanged(dataSnapshot.getKey(), dataSnapshot.getValue());
                }

                @Override
                public void onChildRemoved(@NotNull DataSnapshot dataSnapshot) {


                }

                @Override
                public void onChildMoved(@NotNull DataSnapshot dataSnapshot, String s) {


                }

                @Override
                public void onCancelled(@NotNull DatabaseError databaseError) {


                }
            };
            liveSyncRef.addChildEventListener(liveSyncListener);
        }


    }

    @VisibleForTesting
    void handleLegacyChildChanged(String key, Object rawValue) {
        if (!isActivityAlive() || key == null) {
            return;
        }

        // if key equals to favorite
        if (key.equalsIgnoreCase("advanceFavCount") || key.equalsIgnoreCase("intermediateFavCount") || key.equalsIgnoreCase("beginnerFavCount")) {
            List<Integer> newDataList = CloudSyncParser.parseBitString(rawValue);
            if (newDataList != null) {
                syncDatabasesIfFavDataChanged(newDataList, key);
            }
        }

        //if key equals to learned
        if (key.equalsIgnoreCase("advanceLearnedCount") || key.equalsIgnoreCase("intermediateLearnedCount") || key.equalsIgnoreCase("beginnerLearnedCount")) {
            syncSPIfLearnedDataChanged(rawValue, key);
        }
    }

    @VisibleForTesting
    void handleCloudFields(Map<String, Object> rawFields) {
        if (!isActivityAlive()) {
            return;
        }

        pendingCloudData = CloudSyncParser.fromMap(rawFields);
        callback.progressStatus(true);

        if (pendingCloudData.hasAnyWordState()) {
            askToSync();
        }
    }

    @VisibleForTesting
    AlertDialog getSyncDialogForTesting() {
        return syncDialog;
    }

    private boolean isActivityAlive() {
        if (destroyed) {
            return false;
        }
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            return !activity.isFinishing() && !activity.isDestroyed();
        }
        return true;
    }

    public void cleanup() {
        destroyed = true;
        if (liveSyncRef != null && liveSyncListener != null) {
            liveSyncRef.removeEventListener(liveSyncListener);
        }
        liveSyncRef = null;
        liveSyncListener = null;

        if (pendingFetchRef != null && pendingFetchListener != null) {
            pendingFetchRef.removeEventListener(pendingFetchListener);
        }
        pendingFetchRef = null;
        pendingFetchListener = null;

        mainHandler.removeCallbacksAndMessages(null);

        if (syncDialog != null) {
            if (syncDialog.isShowing()) {
                try {
                    syncDialog.dismiss();
                } catch (IllegalArgumentException ignored) {
                }
            }
            syncDialog = null;
        }
    }


    public Intent getSignInIntent() {
        return mGoogleSignInClient.getSignInIntent();
    }

    public FirebaseAuth getmAuth() {
        return mAuth;
    }

    public GoogleSignInClient getSignInClient() {

        return mGoogleSignInClient;
    }

    public int getRC_SIGN_IN() {
        return RC_SIGN_IN;
    }


    public FirebaseUser firebaseAuthenticationWithGoogle(GoogleSignInAccount acct) {
        Log.d(TAG, "firebaseAuthWithGoogle:" + acct.getId());
        // [START_EXCLUDE silent]
        callback.progressStatus(false);
        // [END_EXCLUDE]

        final FirebaseUser[] user = new FirebaseUser[1];

        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener((Activity) context, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!isActivityAlive()) {
                            return;
                        }
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            Log.d(TAG, "signInWithCredential:success");
                            user[0] = mAuth.getCurrentUser();
                            //updateUI(user);
                            callback.updateUI();
                            Toast.makeText(context, "Successfully signed in", Toast.LENGTH_SHORT).show();
                            callback.progressStatus(false);
                            getFirebase();

                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "Failed to sign in", task.getException());
                            Toast.makeText(context, "Failed to sign in",
                                    Toast.LENGTH_SHORT).show();
                            callback.updateUI();
                            callback.progressStatus(true);
                        }


                    }
                });

        return user[0];

    }


    public void getFirebase() {
        if (!isActivityAlive()) {
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            callback.progressStatus(true);
            return;
        }

        if (pendingFetchRef != null && pendingFetchListener != null) {
            pendingFetchRef.removeEventListener(pendingFetchListener);
            pendingFetchRef = null;
            pendingFetchListener = null;
        }

        DatabaseReference userRef = ref.child(currentUser.getUid());
        ValueEventListener fetchListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pendingFetchRef = null;
                pendingFetchListener = null;

                if (!isActivityAlive()) {
                    return;
                }

                Map<String, Object> rawFields = new HashMap<>();
                for (DataSnapshot child : dataSnapshot.getChildren()) {
                    String childKey = child.getKey();
                    if (childKey != null) {
                        rawFields.put(childKey, child.getValue());
                    }
                }

                handleCloudFields(rawFields);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                pendingFetchRef = null;
                pendingFetchListener = null;

                Log.w(TAG, "Failed to read cloud progress: " + databaseError.getMessage());
                if (isActivityAlive()) {
                    callback.progressStatus(true);
                }
            }
        };

        pendingFetchRef = userRef;
        pendingFetchListener = fetchListener;
        userRef.addListenerForSingleValueEvent(fetchListener);
    }

    public void authenticateUser(Intent data) {
        if (data == null) {
            callback.updateUI();
            return;
        }

        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account.getIdToken() == null) {
                Log.w(TAG, "Google sign in returned no ID token");
                Toast.makeText(context, "Google did not return a sign-in token", Toast.LENGTH_LONG).show();
                callback.updateUI();
                return;
            }
            firebaseAuthenticationWithGoogle(account);
        } catch (ApiException e) {
            Log.w(TAG, "Google sign in failed. status=" + e.getStatusCode(), e);
            if (e.getStatusCode() != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) {
                Toast.makeText(context, signInErrorMessage(e.getStatusCode()), Toast.LENGTH_LONG).show();
            }
            callback.updateUI();
        }
    }

    private String signInErrorMessage(int statusCode) {
        if (statusCode == CommonStatusCodes.DEVELOPER_ERROR) {
            return "Sign-in was rejected for this app build. Add this signing certificate's SHA-1 in Firebase, then reinstall.";
        }
        if (statusCode == CommonStatusCodes.NETWORK_ERROR) {
            return "Sign-in failed because the network is unavailable.";
        }
        return "Google sign-in failed (" + statusCode + ")";
    }


    private void askToSync() {
        if (!isActivityAlive() || pendingCloudData == null || !pendingCloudData.hasAnyWordState()) {
            return;
        }
        if (syncDialog != null && syncDialog.isShowing()) {
            return;
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context);
        builder.setTitle("Saved progress on the cloud found!");
        builder.setMessage("Do you want to sync the progress?");
        builder.setIcon(R.drawable.data_found);

        // 1. Positive Button (Yes/OK)
        builder.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (isActivityAlive()) {
                    callback.progressStatus(false);
                    syncSQL();
                }
            }
        });

        // 2. Negative Button (No)
        builder.setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (isActivityAlive()) {
                    callback.progressStatus(true);
                }
            }
        });

        // 3. Show and Colorize
        try {
            AlertDialog dialog = builder.show();
            syncDialog = dialog;
            dialog.setOnDismissListener(d -> {
                if (syncDialog == dialog) {
                    syncDialog = null;
                }
            });

            // Optional: Set button text colors to Primary Color (to match setButtonsColorRes)
            int primaryColor = context.getColor(R.color.colorPrimary);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(primaryColor);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(primaryColor);
        } catch (WindowManager.BadTokenException e) {
            Log.w(TAG, "Skipped sync dialog because window is gone", e);
            syncDialog = null;
            if (isActivityAlive()) {
                callback.progressStatus(true);
            }
        }
    }


    private void syncSQL() {
        final CloudSyncParser.CloudSyncData data = pendingCloudData;
        if (data == null) {
            if (isActivityAlive()) {
                callback.progressStatus(true);
            }
            return;
        }

        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!isActivityAlive()) {
                    return;
                }

                if (data.userName != null) {
                    sp.edit().putString("userName", data.userName).apply();
                }

                if (data.ieltsFav != null && !data.ieltsFav.isEmpty()) {
                    for (int i = 0; i < data.ieltsFav.size(); i++) {
                        repository.updateIELTSFavoriteState("" + (i + 1), data.ieltsFav.get(i) == 1 ? "True" : "False");
                    }
                }

                if (data.toeflFav != null && !data.toeflFav.isEmpty()) {
                    for (int j = 0; j < data.toeflFav.size(); j++) {
                        repository.updateTOEFLFavoriteState("" + (j + 1), data.toeflFav.get(j) == 1 ? "True" : "False");
                    }
                }

                if (data.satFav != null && !data.satFav.isEmpty()) {
                    for (int k = 0; k < data.satFav.size(); k++) {
                        repository.updateSATFavoriteState("" + (1 + k), data.satFav.get(k) == 1 ? "True" : "False");
                    }
                }

                if (data.greFav != null && !data.greFav.isEmpty()) {
                    for (int k = 0; k < data.greFav.size(); k++) {
                        repository.updateGREFavoriteState("" + (1 + k), data.greFav.get(k) == 1 ? "True" : "False");
                    }
                }

                // Syncing Learned

                if (data.ieltsLearned != null && !data.ieltsLearned.isEmpty()) {
                    for (int k = 0; k < data.ieltsLearned.size(); k++) {
                        repository.updateIELTSLearnState("" + (1 + k), data.ieltsLearned.get(k) == 1 ? "True" : "False");
                    }
                }

                if (data.toeflLearned != null && !data.toeflLearned.isEmpty()) {
                    for (int k = 0; k < data.toeflLearned.size(); k++) {
                        repository.updateTOEFLLearnState("" + (1 + k), data.toeflLearned.get(k) == 1 ? "True" : "False");
                    }
                }

                if (data.satLearned != null && !data.satLearned.isEmpty()) {
                    for (int k = 0; k < data.satLearned.size(); k++) {
                        repository.updateSATLearnState("" + (1 + k), data.satLearned.get(k) == 1 ? "True" : "False");
                    }
                }

                if (data.greLearned != null && !data.greLearned.isEmpty()) {
                    for (int k = 0; k < data.greLearned.size(); k++) {
                        repository.updateGRELearnState("" + (1 + k), data.greLearned.get(k) == 1 ? "True" : "False");
                    }
                }

                if (isActivityAlive()) {
                    callback.progressStatus(true);
                }
            }
        });
    }

    private void syncDatabasesIfFavDataChanged(List<Integer> newDataList, String key) {


        // todo investigate why GRE not used in this method


        // ADVANC FAVORITE COUNT

        if (key.equalsIgnoreCase("advanceFavCount")) {

            int advanceSize = sp.getInt("advance", context.getResources().getStringArray(R.array.SAT_words).length);
            // cleaning database

            for (int i = 0; i < advanceSize; i++) {
                repository.updateSATFavoriteState("" + (i + 1), "False");
            }

            // adding new data

            if (newDataList.size() > 0) {

                for (int k = 0; k < newDataList.size(); k++) {

                    int adva = newDataList.get(k) + 1;
                    repository.updateSATFavoriteState("" + adva, "True");


                }

            }

            //Toast.makeText(getApplicationContext(),"advance favorite synced", Toast.LENGTH_SHORT).show();
        }

        // INTERMEDIATE FAVORITE COUNT

        if (key.equalsIgnoreCase("intermediateFavCount")) {

            int intermediateSize = sp.getInt("intermediate", context.getResources().getStringArray(R.array.TOEFL_words).length);
            // cleaning database

            for (int i = 0; i < intermediateSize; i++) {
                repository.updateTOEFLFavoriteState("" + (i + 1), "False");
            }

            // adding new data

            if (newDataList.size() > 0) {

                for (int k = 0; k < newDataList.size(); k++) {

                    int adva = newDataList.get(k) + 1;
                    repository.updateTOEFLFavoriteState("" + adva, "True");


                }

            }
        }


        // BEGINNER FAVORITE COUNT

        if (key.equalsIgnoreCase("beginnerFavCount")) {

            int beginnerSize = sp.getInt("beginner", context.getResources().getStringArray(R.array.TOEFL_words).length);
            // cleaning database

            for (int i = 0; i < beginnerSize; i++) {
                repository.updateIELTSLearnState("" + (i + 1), "False");
            }

            // adding new data

            if (newDataList.size() > 0) {

                for (int k = 0; k < newDataList.size(); k++) {

                    int adva = newDataList.get(k) + 1;
                    repository.updateIELTSLearnState("" + adva, "True");


                }

            }

        }


    }

    private void syncSPIfLearnedDataChanged(Object rawData, String key) {
        Integer firebaseSaved = CloudSyncParser.parseIntSafe(rawData);
        if (firebaseSaved == null) {
            return;
        }

        if (key.equalsIgnoreCase("advanceLearndCount")) {

            int localAdvanceLearned = sp.getInt("advance", 0);

            if (firebaseSaved > localAdvanceLearned) {

                sp.edit().putInt("advance", firebaseSaved).apply();
                // Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

        if (key.equalsIgnoreCase("intermediateLearnedCount")) {

            int localAdvanceLearned = sp.getInt("intermediate", 0);

            if (firebaseSaved > localAdvanceLearned) {

                sp.edit().putInt("intermediate", firebaseSaved).apply();
                //Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

        if (key.equalsIgnoreCase("beginnerLearnedCount")) {

            int localAdvanceLearned = sp.getInt("beginner", 0);

            if (firebaseSaved > localAdvanceLearned) {

                sp.edit().putInt("beginner", firebaseSaved).apply();
                // Toast.makeText(getApplicationContext(),"Synced "+ key, Toast.LENGTH_SHORT).show();

            }

        }

    }

}
