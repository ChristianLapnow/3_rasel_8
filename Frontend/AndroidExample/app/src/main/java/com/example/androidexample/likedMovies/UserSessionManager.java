package com.example.androidexample.userFunctionality;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class UserSessionManager {

    private static final String TAG = "UserSessionManager";
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "USER_ID";

    public static void saveUserId(Context context, long userId) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_USER_ID, String.valueOf(userId))
                .apply();
        Log.d(TAG, "Saved USER_ID=" + userId);
    }

    public static long getUserId(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String idStr = prefs.getString(KEY_USER_ID, "-1");

        try {
            long id = Long.parseLong(idStr);
            Log.d(TAG, "Loaded USER_ID=" + id);
            return id;
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid USER_ID value in prefs: " + idStr, e);
            return -1;
        }
    }
}
