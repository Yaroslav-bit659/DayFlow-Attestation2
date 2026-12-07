package ru.vsu.dayflow.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {TaskRow.class, TagRow.class, TaskTag.class}, version = 1, exportSchema = false)
public abstract class PlannerDatabase extends RoomDatabase {
    public abstract PlannerDao planner();
}
