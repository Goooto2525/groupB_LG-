package jp.ac.meijou.android.groupb_lg_;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY startTime")
    List<Task> getByDate(String date);

    @Query("SELECT COUNT(*) FROM tasks WHERE date = :date")
    int countByDate(String date);

    @Query("SELECT COUNT(*) FROM tasks WHERE date = :date AND done = 1")
    int countDoneByDate(String date);
}