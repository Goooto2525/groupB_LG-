package jp.ac.meijou.android.groupb_lg_;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CalendarActivity_1 extends AppCompatActivity {

    private TextView monthText;
    private TextView selectedDateText;
    private LocalDate today;
    private LocalDate selectedDate;
    private CalendarView calendarView;
    private Set<String> achievedDates = new HashSet<>(); // 達成した日

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar1);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        today = LocalDate.now();
        selectedDate = today;

        monthText = findViewById(R.id.monthText);
        selectedDateText = findViewById(R.id.selectedDateText);
        calendarView = findViewById(R.id.calendarView);

        updateSelectedDateText(selectedDate);
        updateMonthText(YearMonth.now());

        // 1日分のデザインを割り当てる
        calendarView.setDayBinder(new MonthDayBinder<DayViewContainer>() {
            @NonNull
            @Override
            public DayViewContainer create(@NonNull View view) {
                return new DayViewContainer(view);
            }

            @Override
            public void bind(@NonNull DayViewContainer container, CalendarDay day) {
                container.day = day;
                container.textView.setText(String.valueOf(day.getDate().getDayOfMonth()));

                // 達成した日に星を表示する
                boolean achieved = day.getPosition() == DayPosition.MonthDate
                        && achievedDates.contains(day.getDate().toString());
                container.icon.setVisibility(achieved ? View.VISIBLE : View.INVISIBLE);

                if (day.getDate().equals(selectedDate)) {
                    container.textView.setTextColor(0xFFFFFFFF);
                    container.textView.setBackgroundResource(R.drawable.selected_day_bg);
                } else if (day.getDate().equals(today)) {
                    container.textView.setTextColor(0xFF6366F1);
                    container.textView.setBackgroundResource(R.drawable.today_bg_light);
                } else {
                    container.textView.setBackground(null);
                    if (day.getPosition() == DayPosition.MonthDate) {
                        container.textView.setTextColor(0xFF1F2937);
                    } else {
                        container.textView.setTextColor(0xFF9CA3AF);
                    }
                }
            }
        });

        // 前後24ヶ月を表示
        YearMonth currentMonth = YearMonth.now();
        YearMonth startMonth = currentMonth.minusMonths(24);
        YearMonth endMonth = currentMonth.plusMonths(24);
        DayOfWeek firstDayOfWeek = WeekFields.of(Locale.getDefault()).getFirstDayOfWeek();

        calendarView.setup(startMonth, endMonth, firstDayOfWeek);
        calendarView.scrollToMonth(currentMonth);

        calendarView.setMonthScrollListener(calendarMonth -> {
            updateMonthText(calendarMonth.getYearMonth());
            return null;
        });

        findViewById(R.id.todayButton).setOnClickListener(v -> {
            LocalDate oldSelected = selectedDate;
            selectedDate = today;
            updateSelectedDateText(selectedDate);
            calendarView.notifyDateChanged(oldSelected);
            calendarView.notifyDateChanged(today);
            calendarView.smoothScrollToMonth(YearMonth.now());
        });

        ImageButton prevMonthButton = findViewById(R.id.prevMonthButton);
        prevMonthButton.setOnClickListener(v -> {
            var visibleMonth = calendarView.findFirstVisibleMonth();
            if (visibleMonth != null) {
                calendarView.smoothScrollToMonth(visibleMonth.getYearMonth().minusMonths(1));
            }
        });

        ImageButton nextMonthButton = findViewById(R.id.nextMonthButton);
        nextMonthButton.setOnClickListener(v -> {
            var visibleMonth = calendarView.findFirstVisibleMonth();
            if (visibleMonth != null) {
                calendarView.smoothScrollToMonth(visibleMonth.getYearMonth().plusMonths(1));
            }
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        View openDayScheduleButton = findViewById(R.id.openDayScheduleButton);
        if (openDayScheduleButton != null) {
            openDayScheduleButton.setOnClickListener(v -> {
                Intent intent = new Intent(this, TodoActivity.class);
                if (selectedDate != null) {
                    intent.putExtra("SELECTED_DATE", selectedDate.toString());
                }
                startActivity(intent);
            });
        }

        findViewById(R.id.addTaskButton).setOnClickListener(v -> showAddTaskDialog());
    }

    // 画面が表示されるたびに読み直す
    @Override
    protected void onResume() {
        super.onResume();
        refreshTaskList();
        refreshAchievement();
    }

    // 達成マークと連続日数を更新する
    private void refreshAchievement() {
        achievedDates = new HashSet<>(AppDatabase.getInstance(this).taskDao().getAchievedDates());
        TextView streakText = findViewById(R.id.tvCalendarStreak);
        streakText.setText("🔥 " + StreakUtil.count(achievedDates, LocalDate.now()) + "日");
        calendarView.notifyCalendarChanged();
    }

    private void updateMonthText(YearMonth yearMonth) {
        String text = yearMonth.getYear() + "年\n" + yearMonth.getMonthValue() + "月";
        if (monthText != null) {
            monthText.setText(text);
        }
    }

    private void updateSelectedDateText(LocalDate date) {
        if (selectedDateText != null) {
            String month = String.valueOf(date.getMonthValue());
            String day = String.valueOf(date.getDayOfMonth());
            String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.JAPANESE);
            selectedDateText.setText(month + "月" + day + "日 (" + dayOfWeek + ")");
        }
        refreshTaskList();
    }

    // 選択中の日の予定を一覧に表示する
    private void refreshTaskList() {
        LinearLayout container = findViewById(R.id.taskListContainer);
        TextView countText = findViewById(R.id.todoCountText);
        container.removeAllViews();

        List<Task> tasks = AppDatabase.getInstance(this)
                .taskDao().getByDate(selectedDate.toString());
        countText.setText("登録されている予定 (" + tasks.size() + "件)");

        for (Task task : tasks) {
            TextView row = new TextView(this);
            String lock = task.restrict ? " 🔒" : "";
            row.setText("🕒 " + task.startTime + "〜" + task.endTime + " " + task.title + lock);
            row.setTextColor(0xFF1F2937);
            row.setPadding(16, 16, 16, 16);
            container.addView(row);
        }
    }

    private void showAddTaskDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText editTitle = view.findViewById(R.id.editTitle);
        Button startButton = view.findViewById(R.id.startButton);
        Button endButton = view.findViewById(R.id.endButton);
        CheckBox checkRestrict = view.findViewById(R.id.checkRestrict);

        startButton.setOnClickListener(v -> pickTime(startButton));
        endButton.setOnClickListener(v -> pickTime(endButton));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("予定を追加")
                .setView(view)
                .setPositiveButton("保存", null)
                .setNegativeButton("キャンセル", null)
                .show();

        // 入力ミスのときは閉じないように、show()の後で設定する
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Task task = new Task();
            task.date = selectedDate.toString();
            task.startTime = startButton.getText().toString();
            task.endTime = endButton.getText().toString();
            task.title = editTitle.getText().toString().trim();
            task.restrict = checkRestrict.isChecked();

            if (task.title.isEmpty() || task.endTime.compareTo(task.startTime) <= 0) {
                Toast.makeText(this, "名前と時間を確認してください", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.getInstance(this).taskDao().insert(task);
            refreshTaskList();
            refreshAchievement();
            dialog.dismiss();
        });
    }

    // ボタンに表示中の時刻を初期値にして、時刻を選ぶ
    private void pickTime(Button button) {
        String[] parts = button.getText().toString().split(":");
        new TimePickerDialog(this, (picker, hour, minute) ->
                button.setText(String.format(Locale.US, "%02d:%02d", hour, minute)),
                Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), true).show();
    }

    // 各日のViewを保持するクラス
    public class DayViewContainer extends ViewContainer {
        public TextView textView;
        public ImageView icon;
        public CalendarDay day;

        public DayViewContainer(View view) {
            super(view);
            textView = view.findViewById(R.id.calendarDayText);
            icon = view.findViewById(R.id.calendarDayIcon);

            view.setOnClickListener(v -> {
                if (day.getPosition() == DayPosition.MonthDate) {
                    LocalDate oldSelectedDate = selectedDate;
                    selectedDate = day.getDate();
                    updateSelectedDateText(selectedDate);
                    calendarView.notifyDateChanged(oldSelectedDate);
                    calendarView.notifyDateChanged(selectedDate);
                }
            });
        }
    }
}