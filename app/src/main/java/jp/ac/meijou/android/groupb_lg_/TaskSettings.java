package jp.ac.meijou.android.groupb_lg_;

import android.app.TimePickerDialog;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

// 予定とプリセットの設定画面（カレンダーと日程画面で共通で使う）
public class TaskSettings {
    private final AppCompatActivity activity;
    private final LocalDate date;        // 設定する日
    private final Runnable onChanged;    // 変更した後に画面を更新する処理

    TaskSettings(AppCompatActivity activity, LocalDate date, Runnable onChanged) {
        this.activity = activity;
        this.date = date;
        this.onChanged = onChanged;
    }

    // レンチを押したときのメニュー
    void showMenu() {
        String[] items = {"予定を追加", "予定を編集・削除",
                "この日の予定をプリセットに保存", "プリセットを適用・削除"};
        new AlertDialog.Builder(activity)
                .setTitle(date.getMonthValue() + "月" + date.getDayOfMonth() + "日の設定")
                .setItems(items, (d, which) -> {
                    if (which == 0) showTaskDialog(null);
                    else if (which == 1) showEditList();
                    else if (which == 2) showSavePresetDialog();
                    else showPresetList();
                })
                .setNegativeButton("閉じる", null)
                .show();
    }

    // 編集する予定を選ぶ
    private void showEditList() {
        List<Task> tasks = AppDatabase.getInstance(activity).taskDao().getByDate(date.toString());
        if (tasks.isEmpty()) {
            Toast.makeText(activity, "この日には予定がありません", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[tasks.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = tasks.get(i).startTime + " " + tasks.get(i).title;
        }
        new AlertDialog.Builder(activity)
                .setTitle("予定を選ぶ")
                .setItems(names, (d, which) -> showTaskDialog(tasks.get(which)))
                .show();
    }

    // target が null なら追加、予定が入っていれば編集
    void showTaskDialog(Task target) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText editTitle = view.findViewById(R.id.editTitle);
        Button startButton = view.findViewById(R.id.startButton);
        Button endButton = view.findViewById(R.id.endButton);
        MaterialSwitch switchRestrict = view.findViewById(R.id.switchRestrict);
        ChipGroup categoryGroup = view.findViewById(R.id.chipGroupCategory);
        EditText editMemo = view.findViewById(R.id.editMemo);

        startButton.setOnClickListener(v -> pickTime(startButton));
        endButton.setOnClickListener(v -> pickTime(endButton));

        // 編集のときは、今の内容を入れておく
        if (target != null) {
            editTitle.setText(target.title);
            startButton.setText(target.startTime);
            endButton.setText(target.endTime);
            switchRestrict.setChecked(target.restrict);
            editMemo.setText(target.memo);
            checkCategory(categoryGroup, target.category);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(target == null ? "新しいルーティンToDo" : "予定を編集")
                .setView(view)
                .setPositiveButton(target == null ? "追加する" : "保存", null)
                .setNegativeButton("キャンセル", null);
        if (target != null) {
            builder.setNeutralButton("削除", (d, which) -> confirmDelete(target));
        }
        AlertDialog dialog = builder.show();

        // 入力ミスのときは閉じないように、show()の後で設定する
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = editTitle.getText().toString().trim();
            String start = startButton.getText().toString();
            String end = endButton.getText().toString();
            if (title.isEmpty() || end.compareTo(start) <= 0) {
                Toast.makeText(activity, "名前と時間を確認してください", Toast.LENGTH_SHORT).show();
                return;
            }

            // 編集のときは元の予定を書き換える（打刻の状態は残る）
            Task task = target != null ? target : new Task();
            task.date = date.toString();
            task.startTime = start;
            task.endTime = end;
            task.title = title;
            task.restrict = switchRestrict.isChecked();
            Chip chip = categoryGroup.findViewById(categoryGroup.getCheckedChipId());
            task.category = chip.getText().toString();
            task.memo = editMemo.getText().toString().trim();

            TaskDao dao = AppDatabase.getInstance(activity).taskDao();
            if (target == null) {
                dao.insert(task);
            } else {
                dao.update(task);
            }
            onChanged.run();
            dialog.dismiss();
        });
    }

    // 保存されているカテゴリを選択状態にする（未設定は「その他」）
    private void checkCategory(ChipGroup group, String category) {
        group.check(R.id.chipOther);
        for (int i = 0; i < group.getChildCount(); i++) {
            Chip chip = (Chip) group.getChildAt(i);
            if (chip.getText().toString().equals(category)) {
                group.check(chip.getId());
            }
        }
    }

    private void confirmDelete(Task task) {
        new AlertDialog.Builder(activity)
                .setMessage("「" + task.title + "」を削除しますか？")
                .setPositiveButton("削除", (d, which) -> {
                    AppDatabase.getInstance(activity).taskDao().delete(task);
                    onChanged.run();
                })
                .setNegativeButton("キャンセル", null)
                .show();
    }

    // 選択中の日の予定を、名前を付けてプリセットに保存する
    void showSavePresetDialog() {
        List<Task> tasks = AppDatabase.getInstance(activity)
                .taskDao().getByDate(date.toString());
        if (tasks.isEmpty()) {
            Toast.makeText(activity, "この日には予定がありません", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText editName = new EditText(activity);
        editName.setHint("例: 平日、休日");
        new AlertDialog.Builder(activity)
                .setTitle("プリセット名（同じ名前は上書き）")
                .setView(editName)
                .setPositiveButton("保存", (d, which) -> {
                    String name = editName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(activity, "名前が空のため保存していません", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PresetDao dao = AppDatabase.getInstance(activity).presetDao();
                    dao.deleteByName(name);
                    for (Task task : tasks) {
                        Preset preset = new Preset();
                        preset.name = name;
                        preset.startTime = task.startTime;
                        preset.endTime = task.endTime;
                        preset.title = task.title;
                        preset.restrict = task.restrict;
                        preset.category = task.category;
                        preset.memo = task.memo;
                        dao.insert(preset);
                    }
                    Toast.makeText(activity, "「" + name + "」を保存しました", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("キャンセル", null)
                .show();
    }

    // 保存したプリセットの一覧を表示する
    void showPresetList() {
        List<String> names = AppDatabase.getInstance(activity).presetDao().getNames();
        if (names.isEmpty()) {
            Toast.makeText(activity, "プリセットがまだありません", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle("プリセットを選ぶ")
                .setItems(names.toArray(new String[0]), (d, which) -> confirmPreset(names.get(which)))
                .show();
    }

    private void confirmPreset(String name) {
        new AlertDialog.Builder(activity)
                .setMessage("「" + name + "」を" + date.getMonthValue() + "月"
                        + date.getDayOfMonth() + "日に適用しますか？")
                .setPositiveButton("適用", (d, which) -> applyPreset(name))
                .setNeutralButton("プリセットを削除", (d, which) ->
                        AppDatabase.getInstance(activity).presetDao().deleteByName(name))
                .setNegativeButton("キャンセル", null)
                .show();
    }

    private void applyPreset(String name) {
        AppDatabase db = AppDatabase.getInstance(activity);
        List<Task> existing = db.taskDao().getByDate(date.toString());
        int added = 0;

        for (Preset preset : db.presetDao().getByName(name)) {
            // 同じ予定がすでにあれば追加しない（2回押しても増えない）
            boolean exists = false;
            for (Task task : existing) {
                if (task.title.equals(preset.title)
                        && task.startTime.equals(preset.startTime)
                        && task.endTime.equals(preset.endTime)) {
                    exists = true;
                }
            }
            if (exists) continue;

            Task task = new Task();
            task.date = date.toString();
            task.startTime = preset.startTime;
            task.endTime = preset.endTime;
            task.title = preset.title;
            task.restrict = preset.restrict;
            task.category = preset.category;
            task.memo = preset.memo;
            db.taskDao().insert(task);
            added++;
        }

        onChanged.run();
        Toast.makeText(activity, added + "件を追加しました", Toast.LENGTH_SHORT).show();
    }

    // ボタンに表示中の時刻を初期値にして、時刻を選ぶ
    private void pickTime(Button button) {
        String[] parts = button.getText().toString().split(":");
        new TimePickerDialog(activity, (picker, hour, minute) ->
                button.setText(String.format(Locale.US, "%02d:%02d", hour, minute)),
                Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), true).show();
    }
}