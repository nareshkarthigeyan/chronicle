package dev.naresh.chronicle.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Entry::class], version = 1, exportSchema = false)
abstract class ChronicleDatabase : RoomDatabase() {
    abstract fun entryDao(): EntryDao
}
