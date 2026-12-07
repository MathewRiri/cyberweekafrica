package com.cyberweekcompanion.app.feature.gallery

import org.junit.Assert.assertEquals
import org.junit.Test

class GalleryCollectionsTest {
    @Test
    fun collectionsMatchSuppliedGooglePhotosLinksAndDayOrder() {
        assertEquals(
            listOf(
                1 to "https://photos.app.goo.gl/AsvvWTWztTh4eS2s6",
                2 to "https://photos.app.goo.gl/4vZdPRLSYxPS815D6",
                3 to "https://photos.app.goo.gl/G3cfES6qs9MNtLXU8",
                4 to "https://photos.app.goo.gl/3QxgnuwWpukdXrUc6"
            ),
            cyberWeekPhotoCollections.map { it.day to it.url }
        )
    }
}
