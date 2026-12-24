package jp.ac.meijou.android.groupb_lg_;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPrefs {
    private static final String PREF_NAME = "AppPrefs";
    private static final String KEY_FOCUS_MINUTES = "focus_minutes";
    private static final String KEY_STREAK_DAYS = "streak_days";
    private static final String KEY_COMPLETED_TASKS = "completed_tasks_";

    public static void addFocusMinutes(Context context, int minutes) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int current = prefs.getInt(KEY_FOCUS_MINUTES, 750); // デフォルト12時間30分 (750分)
        prefs.edit().putInt(KEY_FOCUS_MINUTES, current + minutes).apply();
    }

    public static int getFocusMinutes(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_FOCUS_MINUTES, 750);
    }

    public static int getStreakDays(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_STREAK_DAYS, 5);
    }

    public static void setStreakDays(Context context, int days) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_STREAK_DAYS, days).apply();
    }

    public static int getCompletedCountForDate(Context context, String dateStr) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_COMPLETED_TASKS + dateStr, 1);
    }

    public static void setCompletedCountForDate(Context context, String dateStr, int count) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_COMPLETED_TASKS + dateStr, count).apply();
    }
}
