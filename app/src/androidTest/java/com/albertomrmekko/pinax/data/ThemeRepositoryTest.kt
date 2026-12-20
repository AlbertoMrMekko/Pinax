package com.albertomrmekko.pinax.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ThemeRepositoryTest {
    @Test fun preferenceDefaultsToDarkAndSurvivesReopening() = runBlocking {
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val file = File(directory, "theme-test-${UUID.randomUUID()}.preferences_pb")
        var job = Job()
        try {
            fun repository(job: Job) = ThemeRepository(PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO), produceFile = { file }))
            var repository = repository(job)
            assertTrue(repository.isDark.first())
            repository.setDark(false)
            assertFalse(repository.isDark.first())
            job.cancelAndJoin()
            job = Job()
            repository = repository(job)
            assertFalse(repository.isDark.first())
            repository.setDark(true)
            assertTrue(repository.isDark.first())
        } finally {
            job.cancelAndJoin()
            file.delete()
        }
    }
}
