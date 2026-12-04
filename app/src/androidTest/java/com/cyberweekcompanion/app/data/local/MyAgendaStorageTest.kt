package com.cyberweekcompanion.app.data.local

import androidx.room.Room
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
            val profile = NetworkingProfileEntity(fullName = "Test Attendee", publicFields = "fullName,organisation")
            dao.saveProfile(profile)
            assertEquals(profile, dao.getProfile())
            val connection = ConnectionEntity("stable-test-id", "Amina Njeri", organisation = "Example", connectedAt = 100L)
            assertNotEquals(-1L, dao.addConnection(connection))
            assertEquals(-1L, dao.addConnection(connection))
            assertEquals(listOf(connection), dao.observeConnections().first())
            dao.removeConnection(connection.connectionId)
            assertEquals(emptyList<ConnectionEntity>(), dao.observeConnections().first())
            db.close()
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}
