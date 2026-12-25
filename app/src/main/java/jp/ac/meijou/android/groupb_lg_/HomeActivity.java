package jp.ac.meijou.android.groupb_lg_;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class HomeActivity extends AppCompatActivity {

    private final String[] morningComments = {
            "今日も一日頑張りましょう！",
            "朝ごはんはちゃんと食べましたか？",
            "いい一日になりますように。",
            "今日のタスク、確認しておきましょう。",
            "焦らず、焦らず、ゆっくりね",
            "深呼吸して、気持ちよく始めましょう。"
    };

    private final String[] afternoonComments = {
            "お昼は食べましたか？",
            "少し休憩を挟んでみては？",
            "午後も引き続き頑張りましょう。",
            "水分補給を忘れずに。",
            "眠くなる時間帯ですが、あと少しです。",
            "終わったら最高のご褒美を！"

    };

    private final String[] eveningComments = {
            "今日一日お疲れさまでした。",
            "夕食は何にしますか？",
            "今日の振り返りをしてみましょう。",
            "そろそろリラックスタイムです。",
            "明日の予定を確認しておくと安心です。"
    };

    private final String[] nightComments = {
            "そろそろ休んだ方がいいかもしれません。",
            "夜更かしは体に良くないですよ。",
            "静かな夜、ゆっくり過ごしてください。",
            "明日に備えて、そろそろ休みましょう。",
            "今日も一日お疲れさまでした。ゆっくり休んでください。"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupGreetingHeader();
        setupTimerButton();
        setupMenu();
    }

    // 画面が表示されるたびに、最新のデータを読み直す
    @Override
    protected void onResume() {
        super.onResume();
        refreshHome();
    }

    private void refreshHome() {
        TextView textStreak = findViewById(R.id.textStreak);
        textStreak.setText(StreakUtil.current(this) + "日目");
        refreshProgress();
        refreshNextTask();
    }

    // ヘッダー(挨拶・時刻・コメント・ストリーク)の設定
    private void setupGreetingHeader() {
        TextView textGreeting = findViewById(R.id.textGreeting);
        TextView textTime = findViewById(R.id.textTime);
        TextView textComment = findViewById(R.id.textComment);

        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.JAPAN);
        String timeString = "現在時刻 " + sdf.format(now);

        String greeting;
        String comment;
        Random random = new Random();

        if (hour >= 5 && hour < 11) {
            greeting = "おはようございます！";
            comment = morningComments[random.nextInt(morningComments.length)];
        } else if (hour >= 11 && hour < 17) {
            greeting = "こんにちは！";
            comment = afternoonComments[random.nextInt(afternoonComments.length)];
        } else if (hour >= 17 && hour < 22) {
            greeting = "こんばんは！";
            comment = eveningComments[random.nextInt(eveningComments.length)];
        } else {
            greeting = "夜遅くまでお疲れさまです";
            comment = nightComments[random.nextInt(nightComments.length)];
        }

        textGreeting.setText(greeting);
        textTime.setText(timeString);
        textComment.setText(comment);

    }

    // 今日の進捗
    private void refreshProgress() {
        ProgressBar progressBar = findViewById(R.id.progressBarRoutine);
        TextView textProgressCount = findViewById(R.id.textProgressCount);

        TaskDao dao = AppDatabase.getInstance(this).taskDao();
        String today = LocalDate.now().toString();
        int total = dao.countByDate(today);
        int done = dao.countDoneByDate(today);
        int percent = total == 0 ? 0 : done * 100 / total;

        progressBar.setProgress(percent);
        textProgressCount.setText(done + " / " + total + " 完了(" + percent + "%)");
    }

    // 次にやること（今日の未完了のうち、開始がいちばん早い予定）
    private void refreshNextTask() {
        TextView textNextTaskName = findViewById(R.id.textNextTaskName);
        TextView textNextTaskTime = findViewById(R.id.textNextTaskTime);
        View buttonComplete = findViewById(R.id.buttonComplete);

        TaskDao dao = AppDatabase.getInstance(this).taskDao();
        List<Task> tasks = dao.getByDate(LocalDate.now().toString());

        Task found = null;
        for (Task task : tasks) {
            if (!task.done) {
                found = task;
                break;
            }
        }

        if (found == null) {
            textNextTaskName.setText(tasks.isEmpty() ? "今日の予定はありません" : "すべて完了しました 🎉");
            textNextTaskTime.setText("");
            buttonComplete.setEnabled(false);
            return;
        }

        Task next = found;
        textNextTaskName.setText(next.title);
        textNextTaskTime.setText(next.startTime + " 〜 " + next.endTime);
        buttonComplete.setEnabled(true);
        buttonComplete.setOnClickListener(v -> {
            next.done = true;
            next.doneAt = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            dao.update(next);
            refreshHome();
        });
    }

    private void setupTimerButton() {
        findViewById(R.id.buttonTimer).setOnClickListener(v -> {
            Intent intent = new Intent(this, TimerActivity.class);
            startActivity(intent);
        });
    }

    // メニュー(ショートカット)のクリック処理
    private void setupMenu() {
        View menuTodoList = findViewById(R.id.menuTodoList);
        View cardTodoList = findViewById(R.id.cardTodoList);
        View menuCalendar = findViewById(R.id.menuCalendar);
        View cardCalendar = findViewById(R.id.cardCalendar);
        View menuAppLock = findViewById(R.id.menuAppLock);
        View cardAppLock = findViewById(R.id.cardAppLock);

        View.OnClickListener openTodoListener = v -> {
            Intent intent = new Intent(this, TodoActivity.class);
            startActivity(intent);
        };
        if (menuTodoList != null) menuTodoList.setOnClickListener(openTodoListener);
        if (cardTodoList != null) cardTodoList.setOnClickListener(openTodoListener);

        View.OnClickListener openCalendarListener = v -> {
            Intent intent = new Intent(this, CalendarActivity_1.class);
            startActivity(intent);
        };
        if (menuCalendar != null) menuCalendar.setOnClickListener(openCalendarListener);
        if (cardCalendar != null) cardCalendar.setOnClickListener(openCalendarListener);

        View.OnClickListener openAppLockListener = v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        };
        if (menuAppLock != null) menuAppLock.setOnClickListener(openAppLockListener);
        if (cardAppLock != null) cardAppLock.setOnClickListener(openAppLockListener);

        View.OnClickListener openStatsListener = v -> {
            Intent intent = new Intent(this, StatsActivity.class);
            startActivity(intent);
        };
        View menuStats = findViewById(R.id.menuStats);
        View cardStats = findViewById(R.id.cardStats);
        if (menuStats != null) menuStats.setOnClickListener(openStatsListener);
        if (cardStats != null) cardStats.setOnClickListener(openStatsListener);
    }
}