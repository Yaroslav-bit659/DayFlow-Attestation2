package ru.vsu.dayflow.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

@Dao
public abstract class PlannerDao {
    @Query("SELECT * FROM tasks WHERE parentId IS NULL ORDER BY CASE WHEN time = '' THEN 0 ELSE 1 END, time, id DESC")
    public abstract LiveData<List<TaskRow>> roots();

    @Query("SELECT * FROM tasks WHERE id = :id")
    public abstract LiveData<TaskRow> task(long id);

    @Query("SELECT * FROM tasks WHERE parentId = :id ORDER BY id")
    public abstract LiveData<List<TaskRow>> children(long id);

    @Query("SELECT tags.* FROM tags JOIN task_tags ON tagId = tags.id WHERE taskId = :id ORDER BY name")
    public abstract LiveData<List<TagRow>> tags(long id);

    @Query("SELECT tasks.* FROM tasks JOIN task_tags ON taskId = tasks.id WHERE tagId = :id ORDER BY tasks.id DESC")
    public abstract LiveData<List<TaskRow>> taggedTasks(long id);

    @Insert
    public abstract long insert(TaskRow task);

    @Query("UPDATE tasks SET done = :done WHERE id = :id")
    public abstract void setDone(long id, boolean done);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public abstract long insertTag(TagRow tag);

    @Query("SELECT id FROM tags WHERE name = :name")
    public abstract long tagId(String name);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public abstract long insertLink(TaskTag link);

    @Transaction
    public boolean attachTag(long taskId, String name) {
        TagRow tag = new TagRow();
        tag.name = name;
        insertTag(tag);
        TaskTag link = new TaskTag();
        link.taskId = taskId;
        link.tagId = tagId(name);
        return insertLink(link) != -1L;
    }
}
