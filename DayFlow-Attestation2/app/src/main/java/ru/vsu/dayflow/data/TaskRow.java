package ru.vsu.dayflow.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks", indices = @Index("parentId"),
        foreignKeys = @ForeignKey(entity = TaskRow.class, parentColumns = "id",
                childColumns = "parentId", onDelete = ForeignKey.CASCADE))
public class TaskRow {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @Nullable public Long parentId;
    @NonNull public String title = "";
    @NonNull public String description = "";
    @NonNull public String time = "";
    public boolean done;
}
