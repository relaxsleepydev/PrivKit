package com.example.privkit.feature_media_cleanup.ui

import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.MediaKind
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.platform.MediaReader
import com.example.privkit.feature_media_cleanup.ui.viewmodel.MediaCleanerViewModel
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Test

class MediaCleanerViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeReader: FakeMediaReader
    private lateinit var viewModel: MediaCleanerViewModel

    @Test
    fun onMediaPicked_nullInput_updatesUiState() {

    }

    private class FakeMediaReader(
        var nextResult: Result<SelectedMediaInfo> = Result.success(sampleMedia)
    ): MediaReader {
        var callCount = 0
            private set

        override suspend fun readMediaInfo(uriString: String): Result<SelectedMediaInfo> {
            callCount++
            return nextResult
        }
    }

    private companion object {
        val sampleMedia = SelectedMediaInfo(
            uriString = "content://media/picker/1",
            displayName = "photo.jpg",
            mimeType = "image/jpeg",
            sizeBytes = 1024L,
            kind = MediaKind.IMAGE,
            capability = CleaningCapability.SUPPORTED_IMAGE_EXIF,
            capabilityNote = "JPEG ready"
        )
    }
}