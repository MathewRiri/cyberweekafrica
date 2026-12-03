package com.cyberweekcompanion.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_agenda_sessions")
data class SavedAgendaSession(
    @PrimaryKey val sessionId: String,
    val dayIndex: Int,
    val date: String,
    val start: String?,
    val end: String?,
    val title: String
)

@Dao
interface MyAgendaDao {
    @Query("SELECT * FROM saved_agenda_sessions ORDER BY date, CASE WHEN start IS NULL THEN 1 ELSE 0 END, start")
    fun observeSaved(): Flow<List<SavedAgendaSession>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SavedAgendaSession): Long

    @Query("DELETE FROM saved_agenda_sessions WHERE sessionId = :sessionId")
    suspend fun remove(sessionId: String)
}

@Database(entities = [SavedAgendaSession::class], version = 1, exportSchema = false)
abstract class MyAgendaDatabase : RoomDatabase() {
    abstract fun savedSessions(): MyAgendaDao

    companion object {
        @Volatile private var instance: MyAgendaDatabase? = null
        fun get(context: Context): MyAgendaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MyAgendaDatabase::class.java, "my-agenda.db")
                .build().also { instance = it }
        }
    }
}
