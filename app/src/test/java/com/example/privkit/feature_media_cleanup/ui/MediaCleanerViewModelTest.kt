package com.example.privkit.feature_media_cleanup.ui

import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.MediaKind
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.platform.MediaReader
import com.example.privkit.feature_media_cleanup.ui.uiState.MediaCleanerUiState
import com.example.privkit.feature_media_cleanup.ui.viewmodel.MediaCleanerViewModel
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class MediaCleanerViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeReader: FakeMediaReader
    private lateinit var viewModel: MediaCleanerViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeReader = FakeMediaReader()
        viewModel = MediaCleanerViewModel(fakeReader)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onMediaPicked_nullInput_keepsIdleAndSkipsReader() {
        viewModel.onMediaPicked(null)

        assertEquals(MediaCleanerUiState.Idle, viewModel.uiState.value)
        assertEquals(0, fakeReader.callCount)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun onMediaPicked_validUri_emitsLoadingThenSelected() = runTest(testDispatcher) {
        viewModel.onMediaPicked("content://media/picker/1")

        assertEquals(MediaCleanerUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(MediaCleanerUiState.Selected(sampleMedia), viewModel.uiState.value)
        assertEquals(1, fakeReader.callCount)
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