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
import androidx.room.ColumnInfo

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
    @ColumnInfo(defaultValue = "''") val socialLinks: String = "",
    val publicFields: String = "fullName",
    @ColumnInfo(defaultValue = "NULL") val shareAllFieldsInQr: Boolean? = null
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
    @ColumnInfo(defaultValue = "''") val socialLinks: String = "",
    val connectedAt: Long
)

@Entity(tableName = "exhibitors")
data class ExhibitorEntity(
    @PrimaryKey val exhibitorId: String,
    val organisationName: String,
    val description: String? = null,
    val category: String? = null,
    val boothNumber: String? = null,
    val location: String? = null,
    val website: String? = null
)

@Entity(tableName = "exhibition_stamp_notes")
data class ExhibitionStampEntity(
    @PrimaryKey val stampId: String,
    val label: String,
    val createdAt: Long
)

@Entity(tableName = "collected_exhibition_stamps")
data class CollectedStampEntity(
    @PrimaryKey val stampId: String,
    val collectedAt: Long
)

data class ExhibitionStampRow(
    val stampId: String,
    val label: String,
    val createdAt: Long,
    @ColumnInfo(name = "collectedAt") val collectedAt: Long?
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
interface ExhibitionDao {
    @Query("SELECT * FROM exhibitors ORDER BY organisationName COLLATE NOCASE")
    fun observeExhibitors(): Flow<List<ExhibitorEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExhibitors(exhibitors: List<ExhibitorEntity>)

    @Query("SELECT * FROM exhibitors WHERE exhibitorId = :id LIMIT 1")
    suspend fun getExhibitor(id: String): ExhibitorEntity?

    @Query("SELECT s.stampId, s.label, s.createdAt, c.collectedAt AS collectedAt FROM exhibition_stamp_notes s LEFT JOIN collected_exhibition_stamps c ON c.stampId = s.stampId ORDER BY s.createdAt DESC")
    fun observeStampCollection(): Flow<List<ExhibitionStampRow>>

    @Query("SELECT s.stampId, s.label, s.createdAt, c.collectedAt AS collectedAt FROM exhibition_stamp_notes s LEFT JOIN collected_exhibition_stamps c ON c.stampId = s.stampId WHERE s.stampId = :id LIMIT 1")
    fun observeStamp(id: String): Flow<ExhibitionStampRow?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addStamp(stamp: ExhibitionStampEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markCollected(stamp: CollectedStampEntity): Long

    @Query("DELETE FROM collected_exhibition_stamps WHERE stampId = :id")
    suspend fun markUncollected(id: String)

    @Query("DELETE FROM collected_exhibition_stamps WHERE stampId = :id")
    suspend fun removeStampFromHistory(id: String)

    @Query("DELETE FROM exhibition_stamp_notes WHERE stampId = :id")
    suspend fun removeStamp(id: String)
}

@Dao
interface MyAgendaDao {
    @Query("SELECT * FROM saved_agenda_sessions ORDER BY date, CASE WHEN start IS NULL THEN 1 ELSE 0 END, start")
    fun observeSaved(): Flow<List<SavedAgendaSession>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SavedAgendaSession): Long

    @Query("SELECT * FROM saved_agenda_sessions ORDER BY date, CASE WHEN start IS NULL THEN 1 ELSE 0 END, start")
    suspend fun getAll(): List<SavedAgendaSession>

    @Query("DELETE FROM saved_agenda_sessions WHERE sessionId = :sessionId")
    suspend fun remove(sessionId: String)
}

@Database(entities = [SavedAgendaSession::class, NetworkingProfileEntity::class, ConnectionEntity::class, ExhibitorEntity::class, ExhibitionStampEntity::class, CollectedStampEntity::class], version = 5, exportSchema = false)
abstract class MyAgendaDatabase : RoomDatabase() {
    abstract fun savedSessions(): MyAgendaDao
    abstract fun networking(): NetworkingDao
    abstract fun exhibition(): ExhibitionDao

    companion object {
        @Volatile private var instance: MyAgendaDatabase? = null
        fun get(context: Context): MyAgendaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MyAgendaDatabase::class.java, "my-agenda.db")
                .addMigrations(MIGRATION_1_2)
                .addMigrations(MIGRATION_2_3)
                .addMigrations(MIGRATION_3_4)
                .addMigrations(MIGRATION_4_5)
                .build().also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS networking_profile (profileKey TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, publicFields TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS networking_connections (connectionId TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, connectedAt INTEGER NOT NULL)")
            }
        }

        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS exhibitors (exhibitorId TEXT NOT NULL PRIMARY KEY, organisationName TEXT NOT NULL, description TEXT, category TEXT, boothNumber TEXT, location TEXT, website TEXT)")
                db.execSQL("CREATE TABLE IF NOT EXISTS exhibition_stamp_notes (stampId TEXT NOT NULL PRIMARY KEY, label TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS collected_exhibition_stamps (stampId TEXT NOT NULL PRIMARY KEY, collectedAt INTEGER NOT NULL)")
            }
        }

        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE networking_profile ADD COLUMN socialLinks TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE networking_connections ADD COLUMN socialLinks TEXT NOT NULL DEFAULT ''")
            }
        }

        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // NULL preserves the previously explicit per-field QR consent until the user changes it.
                db.execSQL("ALTER TABLE networking_profile ADD COLUMN shareAllFieldsInQr INTEGER DEFAULT NULL")
            }
        }
    }
}
