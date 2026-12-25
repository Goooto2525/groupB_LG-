package jp.ac.meijou.android.groupb_lg_;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "presets")
public class Preset {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;       // プリセット名
    public String startTime;
    public String endTime;
    public String title;
    public boolean restrict;
    public String category;  // 例: "朝ルーティン"
    public String memo;      // 任意のメモ
}
