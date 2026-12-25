package jp.ac.meijou.android.groupb_lg_;

import android.content.Context;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class StreakUtil {
    public static int count(Set<String> achieved, LocalDate today) {
        // 今日がまだ未達成なら、昨日から数える
        LocalDate date = achieved.contains(today.toString()) ? today : today.minusDays(1);
        int days = 0;
        while (achieved.contains(date.toString())) {
            days++;
            date = date.minusDays(1);
        }
        return days;
    }

    public static int current(Context context) {
        Set<String> achieved = new HashSet<>(
                AppDatabase.getInstance(context).taskDao().getAchievedDates());
        return count(achieved, LocalDate.now());
    }
}
