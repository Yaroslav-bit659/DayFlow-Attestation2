package ru.vsu.dayflow.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "task_tags", primaryKeys = {"taskId", "tagId"},
        indices = @Index("tagId"), foreignKeys = {
        @ForeignKey(entity = TaskRow.class, parentColumns = "id", childColumns = "taskId", onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = TagRow.class, parentColumns = "id", childColumns = "tagId", onDelete = ForeignKey.CASCADE)
})
public class TaskTag {
    public long taskId;
    public long tagId;
}
