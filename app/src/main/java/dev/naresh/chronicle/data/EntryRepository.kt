package dev.naresh.chronicle.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EntryRepository @Inject constructor(
    private val entryDao: EntryDao
) {
    fun getAllEntries(): Flow<List<Entry>> = entryDao.getAllEntries()
    
    fun searchEntries(query: String): Flow<List<Entry>> = entryDao.searchEntries(query)
    
    suspend fun insertEntry(entry: Entry): Long = entryDao.insertEntry(entry)
    
    suspend fun updateEntry(entry: Entry) = entryDao.updateEntry(entry)
    
    suspend fun deleteEntry(entry: Entry) = entryDao.deleteEntry(entry)
}
