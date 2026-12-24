package jp.ac.meijou.android.groupb_lg_;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import jp.ac.meijou.android.groupb_lg_.databinding.ActivityDateBinding;

public class TodoActivity extends AppCompatActivity {
    private ActivityDateBinding binding;
    private int completedCount = 1;
    private final int totalTasks = 7;
    private String currentDateStr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentDateStr = getIntent().getStringExtra("SELECTED_DATE");
        if (currentDateStr == null || currentDateStr.isEmpty()) {
            currentDateStr = LocalDate.now().toString();
        }

        // プリファレンスから完了数をロード
        completedCount = AppPrefs.getCompletedCountForDate(this, currentDateStr);

        setupDateHeader();
        setupNavigationButtons();
        setupTaskCompletionButtons();
        restoreTaskStates();
        updateStatusText();
    }

    private void setupDateHeader() {
        try {
            LocalDate date = LocalDate.parse(currentDateStr);
            String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.JAPANESE);
            String formattedText = String.format(Locale.JAPANESE, "📅 %d年 %d月 %d日 (%s)",
                    date.getYear(), date.getMonthValue(), date.getDayOfMonth(), dayOfWeek);
            binding.tvDate.setText(formattedText);
        } catch (Exception e) {
            // デフォルト表示
        }
    }

    private void setupNavigationButtons() {
        binding.btnSettingsOrHome.setOnClickListener(v -> finish());

        binding.btnGoToMain.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        binding.btnGoToCalendar.setOnClickListener(v -> {
            Intent intent = new Intent(this, CalendarActivity_1.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void setupTaskCompletionButtons() {
        setupSingleTask(binding.btnComplete2, binding.layoutCompletedInfo2, 2);
        setupSingleTask(binding.btnComplete3, null, 3);
        setupSingleTask(binding.btnComplete4, null, 4);
        setupSingleTask(binding.btnComplete5, null, 5);
        setupSingleTask(binding.btnComplete6, null, 6);
        setupSingleTask(binding.btnComplete7, null, 7);
    }

    private void setupSingleTask(Button button, LinearLayout existingInfoLayout, int taskIndex) {
        if (button == null) return;
        button.setOnClickListener(v -> {
            button.setVisibility(View.GONE);
            completedCount++;
            AppPrefs.setCompletedCountForDate(this, currentDateStr, completedCount);

            if (existingInfoLayout != null) {
                existingInfoLayout.setVisibility(View.VISIBLE);
            }

            updateStatusText();
            Toast.makeText(this, "タスク" + taskIndex + " を完了しました！", Toast.LENGTH_SHORT).show();
        });
    }

    private void restoreTaskStates() {
        if (completedCount >= 2 && binding.btnComplete2 != null) {
            binding.btnComplete2.setVisibility(View.GONE);
            if (binding.layoutCompletedInfo2 != null) {
                binding.layoutCompletedInfo2.setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateStatusText() {
        String status = (completedCount >= totalTasks)
                ? "全タスク完了！ 🎉 (" + completedCount + " / " + totalTasks + " 完了)"
                : "進行中 (" + completedCount + " / " + totalTasks + " 完了)";
        binding.tvStatusText.setText(status);
    }
}
