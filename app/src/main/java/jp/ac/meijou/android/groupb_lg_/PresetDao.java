package jp.ac.meijou.android.groupb_lg_;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PresetDao {
    @Insert
    void insert(Preset preset);

    @Query("SELECT DISTINCT name FROM presets ORDER BY name")
    List<String> getNames();

    @Query("SELECT * FROM presets WHERE name = :name ORDER BY startTime")
    List<Preset> getByName(String name);

    @Query("DELETE FROM presets WHERE name = :name")
    void deleteByName(String name);
}