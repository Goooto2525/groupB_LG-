package jp.ac.meijou.android.groupb_lg_;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String date;       // 例: "2026-12-24"
    public String startTime;  // 例: "08:00"
    public String endTime;    // 例: "08:30"
    public String title;
    public boolean restrict;  // true=この時間はアプリを制限する
    public boolean done;      // true=完了打刻済み
    public String doneAt;     // 打刻した時刻 例: "07:50"

    public String category;  // 例: "朝ルーティン"
    public String memo;      // 任意のメモ
}