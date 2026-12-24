package jp.ac.meijou.android.groupb_lg_;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stats);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 実際のデータを取得して反映
        int streakDays = AppPrefs.getStreakDays(this);
        int totalMinutes = AppPrefs.getFocusMinutes(this);

        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        TextView tvStreakCount = findViewById(R.id.tvStreakCount);
        TextView tvFocusTime = findViewById(R.id.tvFocusTime);

        if (tvStreakCount != null) {
            tvStreakCount.setText(streakDays + " 日目");
        }

        if (tvFocusTime != null) {
            tvFocusTime.setText(String.format(Locale.JAPANESE, "%d時間 %d分", hours, minutes));
        }
    }
}
