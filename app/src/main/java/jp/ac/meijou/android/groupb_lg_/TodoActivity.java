package jp.ac.meijou.android.groupb_lg_;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

import jp.ac.meijou.android.groupb_lg_.databinding.ActivityDateBinding;
import jp.ac.meijou.android.groupb_lg_.databinding.ItemTaskBinding;

public class TodoActivity extends AppCompatActivity {
    private ActivityDateBinding binding;
    private String currentDateStr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentDateStr = getIntent().getStringExtra("SELECTED_DATE");
        if (currentDateStr == null || currentDateStr.isEmpty()) {
            currentDateStr = LocalDate.now().toString();
        }

        setupDateHeader();
        setupNavigationButtons();
    }

    // 画面が表示されるたびに読み直す
    @Override
    protected void onResume() {
        super.onResume();
        refreshTaskList();
    }

    private void setupDateHeader() {
        LocalDate date = LocalDate.parse(currentDateStr);
        String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.JAPANESE);
        binding.tvDate.setText(String.format(Locale.JAPANESE, "📅 %d年 %d月 %d日 (%s)",
                date.getYear(), date.getMonthValue(), date.getDayOfMonth(), dayOfWeek));
    }

    private void refreshTaskList() {
        TaskDao dao = AppDatabase.getInstance(this).taskDao();
        List<Task> tasks = dao.getByDate(currentDateStr);
        boolean isToday = currentDateStr.equals(LocalDate.now().toString());

        binding.layoutTaskList.removeAllViews();
        for (Task task : tasks) {
            ItemTaskBinding item = ItemTaskBinding.inflate(
                    getLayoutInflater(), binding.layoutTaskList, false);

            item.tvItemTime.setText(task.startTime + " 〜 " + task.endTime);
            item.tvItemTitle.setText(task.title);
            item.tvItemCategory.setText(task.category);
            item.tvItemCategory.setVisibility(task.category != null ? View.VISIBLE : View.GONE);
            item.tvItemMemo.setText("📝 " + task.memo);
            item.tvItemMemo.setVisibility(
                    task.memo != null && !task.memo.isEmpty() ? View.VISIBLE : View.GONE);
            item.tvItemLock.setText(task.restrict ? "🔒 制限あり" : "🔓 制限なし");

            item.tvItemDone.setVisibility(task.done ? View.VISIBLE : View.GONE);
            if (task.done) {
                item.tvItemDone.setText(doneText(task));
            }

            // 打刻できるのは、今日の未完了の予定だけ
            item.btnItemStamp.setVisibility(!task.done && isToday ? View.VISIBLE : View.GONE);
            item.btnItemStamp.setOnClickListener(v -> {
                task.done = true;
                task.doneAt = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                dao.update(task);
                refreshTaskList();
            });

            // カードをタップすると編集
            item.getRoot().setOnClickListener(v -> settings().showTaskDialog(task));

            binding.layoutTaskList.addView(item.getRoot());
        }

        updateStatusText(dao);
    }

    // 終了時刻を過ぎて打刻した場合は、何分オーバーかを表示する
    private String doneText(Task task) {
        LocalTime done = LocalTime.parse(task.doneAt);
        LocalTime start = LocalTime.parse(task.startTime);
        LocalTime end = LocalTime.parse(task.endTime);

        if (done.isBefore(start)) {
            return "✓ " + task.doneAt + " 早めに完了です";
        }
        if (done.isAfter(end)) {
            long over = ChronoUnit.MINUTES.between(end, done);
            return "⚠️ " + task.doneAt + " 完了（" + over + "分オーバー）ですよ";
        }
        return "✓ " + task.doneAt + " 時間内に完了です ✨";
    }

    private void updateStatusText(TaskDao dao) {
        int total = dao.countByDate(currentDateStr);
        int done = dao.countDoneByDate(currentDateStr);

        String status;
        if (total == 0) {
            status = "予定はありません";
        } else if (done == total) {
            status = "全タスク完了！ 🎉 (" + done + " / " + total + " 完了)";
        } else {
            status = "進行中 (" + done + " / " + total + " 完了)";
        }
        binding.tvStatusText.setText(status);
    }

    private TaskSettings settings() {
        return new TaskSettings(this, LocalDate.parse(currentDateStr), this::refreshTaskList);
    }

    private void setupNavigationButtons() {
        // 設定メニュー
        binding.btnSettingsOrHome.setOnClickListener(v -> settings().showMenu());
        binding.btnAddCustomTask.setOnClickListener(v -> settings().showTaskDialog(null));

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
}