package com.cyberweekcompanion.app.data.local

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class MyAgendaStorageTest {
    @Test
    fun savesOncePersistsAcrossDatabaseReopenAndRemoves() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "agenda-test-${UUID.randomUUID()}.db"
        try {
            val firstDb = Room.databaseBuilder(context, MyAgendaDatabase::class.java, databaseName)
                .allowMainThreadQueries().build()
            val session = SavedAgendaSession("test-session", 1, "2026-10-27", "10:00", "10:30", "Test session")
            assertNotEquals(-1L, firstDb.savedSessions().insert(session))
            assertEquals(-1L, firstDb.savedSessions().insert(session))
            firstDb.close()

            val reopenedDb = Room.databaseBuilder(context, MyAgendaDatabase::class.java, databaseName)
                .allowMainThreadQueries().build()
            assertEquals(listOf(session), reopenedDb.savedSessions().observeSaved().first())
            reopenedDb.savedSessions().remove(session.sessionId)
            assertEquals(emptyList<SavedAgendaSession>(), reopenedDb.savedSessions().observeSaved().first())
            reopenedDb.close()
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun networkingProfileAndConnectionsPersistAndRejectDuplicates() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "networking-test-${UUID.randomUUID()}.db"
        try {
            val db = Room.databaseBuilder(context, MyAgendaDatabase::class.java, databaseName).allowMainThreadQueries().build()
            val dao = db.networking()
            val agendaRow = SavedAgendaSession("networking-preserve-agenda", 1, "2026-10-27", "10:00", "10:30", "Agenda stays")
            db.savedSessions().insert(agendaRow)
            val profile = NetworkingProfileEntity(fullName = "Test Attendee", publicFields = "fullName,organisation")
            dao.saveProfile(profile)
            assertEquals(profile, dao.getProfile())
            val connection = ConnectionEntity("stable-test-id", "Amina Njeri", organisation = "Example", connectedAt = 100L)
            assertNotEquals(-1L, dao.addConnection(connection))
            assertEquals(-1L, dao.addConnection(connection))
            assertEquals(listOf(connection), dao.observeConnections().first())
            dao.removeConnection(connection.connectionId)
            assertEquals(emptyList<ConnectionEntity>(), dao.observeConnections().first())
            assertEquals(profile, dao.getProfile())
            assertEquals(listOf(agendaRow), db.savedSessions().observeSaved().first())
            db.close()
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun exhibitionStampNoteAndCollectionPersistWithoutDuplicates() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "exhibition-test-${UUID.randomUUID()}.db"
        try {
            val db = Room.databaseBuilder(context, MyAgendaDatabase::class.java, databaseName).allowMainThreadQueries().build()
            val dao = db.exhibition()
            val stamp = ExhibitionStampEntity("expo-stamp-v1-test", "Booth stamp note", 100L)
            assertNotEquals(-1L, dao.addStamp(stamp))
            assertEquals(-1L, dao.addStamp(stamp))
            assertNotEquals(-1L, dao.markCollected(CollectedStampEntity(stamp.stampId, 200L)))
            assertEquals(-1L, dao.markCollected(CollectedStampEntity(stamp.stampId, 300L)))
            assertEquals(200L, dao.observeStampCollection().first().single().collectedAt)
            db.close()

            val reopened = Room.databaseBuilder(context, MyAgendaDatabase::class.java, databaseName).allowMainThreadQueries().build()
            assertEquals("Booth stamp note", reopened.exhibition().observeStampCollection().first().single().label)
            reopened.exhibition().removeStampFromHistory(stamp.stampId)
            assertEquals(null, reopened.exhibition().observeStampCollection().first().single().collectedAt)
            reopened.close()
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun exhibitionMigrationAddsTablesAndPreservesAgendaAndNetworkingRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "exhibition-migration-${UUID.randomUUID()}.db"
        val callback = object : SupportSQLiteOpenHelper.Callback(2) {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE saved_agenda_sessions (sessionId TEXT NOT NULL PRIMARY KEY, dayIndex INTEGER NOT NULL, date TEXT NOT NULL, start TEXT, end TEXT, title TEXT NOT NULL)")
                db.execSQL("CREATE TABLE networking_profile (profileKey TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, publicFields TEXT NOT NULL)")
                db.execSQL("CREATE TABLE networking_connections (connectionId TEXT NOT NULL PRIMARY KEY, fullName TEXT NOT NULL, professionalTitle TEXT NOT NULL, organisation TEXT NOT NULL, interests TEXT NOT NULL, introduction TEXT NOT NULL, email TEXT NOT NULL, website TEXT NOT NULL, connectedAt INTEGER NOT NULL)")
                db.execSQL("INSERT INTO saved_agenda_sessions VALUES ('saved-1', 1, '2026-10-27', '09:00', '09:30', 'Existing session')")
                db.execSQL("INSERT INTO networking_profile VALUES ('local_profile', 'Existing profile', '', '', '', '', '', 'https://saved.example/profile', 'fullName,website')")
                db.execSQL("INSERT INTO networking_connections VALUES ('connection-1', 'Existing connection', '', '', '', '', '', '', 123)")
            }
            override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context).name(databaseName).callback(callback).build()
        )
        try {
            val db = helper.writableDatabase
            MyAgendaDatabase.MIGRATION_2_3.migrate(db)
            assertEquals("Existing session", db.query("SELECT title FROM saved_agenda_sessions WHERE sessionId = 'saved-1'").use { it.moveToFirst(); it.getString(0) })
            assertEquals("Existing profile", db.query("SELECT fullName FROM networking_profile WHERE profileKey = 'local_profile'").use { it.moveToFirst(); it.getString(0) })
            assertEquals("Existing connection", db.query("SELECT fullName FROM networking_connections WHERE connectionId = 'connection-1'").use { it.moveToFirst(); it.getString(0) })
            assertEquals(1, db.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'exhibition_stamp_notes'").use { it.moveToFirst(); it.getInt(0) })
            MyAgendaDatabase.MIGRATION_3_4.migrate(db)
            assertEquals("", db.query("SELECT socialLinks FROM networking_profile WHERE profileKey = 'local_profile'").use { it.moveToFirst(); it.getString(0) })
            assertEquals("fullName,website", db.query("SELECT publicFields FROM networking_profile WHERE profileKey = 'local_profile'").use { it.moveToFirst(); it.getString(0) })
            assertEquals("https://saved.example/profile", db.query("SELECT website FROM networking_profile WHERE profileKey = 'local_profile'").use { it.moveToFirst(); it.getString(0) })
            assertEquals("", db.query("SELECT socialLinks FROM networking_connections WHERE connectionId = 'connection-1'").use { it.moveToFirst(); it.getString(0) })
            MyAgendaDatabase.MIGRATION_4_5.migrate(db)
            assertEquals(1, db.query("SELECT shareAllFieldsInQr IS NULL FROM networking_profile WHERE profileKey = 'local_profile'").use { it.moveToFirst(); it.getInt(0) })
            helper.close()
        } finally {
            helper.close()
            context.deleteDatabase(databaseName)
        }
    }
}
