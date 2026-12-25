package jp.ac.meijou.android.groupb_lg_;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Task.class, Preset.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract TaskDao taskDao();
    public abstract PresetDao presetDao();

    private static AppDatabase instance;

    // 版1→2: プリセット用のテーブルを追加
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `presets` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`name` TEXT, `startTime` TEXT, `endTime` TEXT, `title` TEXT, "
                    + "`restrict` INTEGER NOT NULL)");
        }
    };

    // 版2→3: カテゴリとメモの列を追加
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE `tasks` ADD COLUMN `category` TEXT");
            db.execSQL("ALTER TABLE `tasks` ADD COLUMN `memo` TEXT");
            db.execSQL("ALTER TABLE `presets` ADD COLUMN `category` TEXT");
            db.execSQL("ALTER TABLE `presets` ADD COLUMN `memo` TEXT");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class, "todo_plus.db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .allowMainThreadQueries() // 学習用。データが少ないうちは問題なし
                    .build();
        }
        return instance;
    }
}