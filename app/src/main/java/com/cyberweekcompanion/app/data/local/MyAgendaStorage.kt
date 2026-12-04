package com.cyberweekcompanion.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Entity(tableName = "networking_profile")
data class NetworkingProfileEntity(
    @PrimaryKey val profileKey: String = "local_profile",
    val fullName: String,
    val professionalTitle: String = "",
    val organisation: String = "",
    val interests: String = "",
    val introduction: String = "",
    val email: String = "",
    val website: String = "",
    val publicFields: String = "fullName"
)

@Entity(tableName = "networking_connections")
data class ConnectionEntity(
    @PrimaryKey val connectionId: String,
    val fullName: String,
    val professionalTitle: String = "",
    val organisation: String = "",
    val interests: String = "",
    val introduction: String = "",
    val email: String = "",
    val website: String = "",
    val connectedAt: Long
)

@Dao
interface NetworkingDao {
    @Query("SELECT * FROM networking_profile WHERE profileKey = 'local_profile'")
    fun observeProfile(): Flow<NetworkingProfileEntity?>

    @Query("SELECT * FROM networking_profile WHERE profileKey = 'local_profile'")
    suspend fun getProfile(): NetworkingProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: NetworkingProfileEntity)

    @Query("DELETE FROM networking_profile")
    suspend fun deleteProfile()

    @Query("SELECT * FROM networking_connections ORDER BY connectedAt DESC")
    fun observeConnections(): Flow<List<ConnectionEntity>>

    @Query("SELECT * FROM networking_connections WHERE connectionId = :id LIMIT 1")
    suspend fun getConnection(id: String): ConnectionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addConnection(connection: ConnectionEntity): Long

    @Query("DELETE FROM networking_connections WHERE connectionId = :id")
    suspend fun removeConnection(id: String)

    @Query("DELETE FROM networking_connections")
    suspend fun clearConnections()
}

@Dao
interface MyAgendaDao {
    @Query("SELECT * FROM saved_agenda_sessions ORDER BY date, CASE WHEN start IS NULL THEN 1 ELSE 0 END, start")
    fun observeSaved(): Flow<List<SavedAgendaSession>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SavedAgendaSession): Long

    @Query("DELETE FROM saved_agenda_sessions WHERE sessionId = :sessionId")
    suspend fun remove(sessionId: String)
}

@Database(entities = [SavedAgendaSession::class, NetworkingProfileEntity::class, ConnectionEntity::class], version = 2, exportSchema = false)
abstract class MyAgendaDatabase : RoomDatabase() {
    abstract fun savedSessions(): MyAgendaDao
    abstract fun networking(): NetworkingDao

    companion object {
        @Volatile private var instance: MyAgendaDatabase? = null
        fun get(context: Context): MyAgendaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MyAgendaDatabase::class.java, "my-agenda.db")
                .addMigrations(MIGRATION_1_2)
                .build().also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS networking_profile (profileKey TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, publicFields TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS networking_connections (connectionId TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, connectedAt INTEGER NOT NULL)")
            }
        }
    }
}
