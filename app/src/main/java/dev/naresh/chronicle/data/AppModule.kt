package dev.naresh.chronicle.data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.naresh.chronicle.utils.toJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        entryDaoProvider: Provider<EntryDao>
    ): ChronicleDatabase {
        return Room.databaseBuilder(
            context,
            ChronicleDatabase::class.java,
            "chronicle_db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = entryDaoProvider.get()
                        
                        dao.insertEntry(
                            Entry(
                                type = EntryType.TEXT,
                                content = "The best products don't explain themselves. They feel obvious in retrospect.",
                                tag = "idea",
                                isHighlighted = true,
                                createdAt = System.currentTimeMillis() - 100000
                            )
                        )
                        
                        dao.insertEntry(
                            Entry(
                                type = EntryType.AUDIO,
                                tag = "voice",
                                createdAt = System.currentTimeMillis() - 50000
                            )
                        )
                        
                        val checkItems = listOf(
                            CheckItem(label = "Read 10 pages", isDone = true),
                            CheckItem(label = "No phone after 10 PM", isDone = true),
                            CheckItem(label = "Write a journal entry", isDone = false)
                        )
                        dao.insertEntry(
                            Entry(
                                type = EntryType.CHECKLIST,
                                content = "Before sleep",
                                tag = "todo",
                                checkItems = checkItems.toJson(),
                                createdAt = System.currentTimeMillis() - 20000
                            )
                        )
                        
                        dao.insertEntry(
                            Entry(
                                type = EntryType.TEXT,
                                content = "Called mom. She asked if I'm eating properly. Said yes. Was lying a little.",
                                createdAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            })
            .build()
    }

    @Provides
    fun provideEntryDao(database: ChronicleDatabase): EntryDao {
        return database.entryDao()
    }
}
