package studio.daily.moonjero.feature.generate.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.core.network.text.repository.TextExtractionRepository
import studio.daily.moonjero.feature.generate.model.TextExtractionUiState
import studio.daily.moonjero.feature.home.model.FileInfo
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TextExtractionViewModel @Inject constructor(
    private val textExtractionRepository: TextExtractionRepository,
    private val extractionRecordDataStore: ExtractionRecordDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(TextExtractionUiState())
    val uiState: StateFlow<TextExtractionUiState> = _uiState.asStateFlow()

    fun setExtractTextDirectly(text: String) {
        _uiState.update {
            it.copy(
                extractedText = text,
                isLoading = false,
                error = null
            )
        }
    }

    fun extractTextFromFile(context: Context, fileInfo: FileInfo) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val tempFile = createTempFileFromUri(context, fileInfo.uri, fileInfo.name)

                val result = textExtractionRepository.extractTextFromFile(
                    file = tempFile,
                    mimeType = fileInfo.mimeType
                )

                result.onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            extractedText = response.text,
                            isLoading = false,
                            error = null
                        )
                    }

                    val record = ExtractionRecord(
                        id = UUID.randomUUID().toString(),
                        fileName = fileInfo.name,
                        fileSize = fileInfo.size,
                        extractedText = response.text,
                        extractedAt = System.currentTimeMillis(),
                        pageCount = fileInfo.pageCount ?: 0
                    )
                    extractionRecordDataStore.saveExtractionRecord(record)
                    Log.d("TextExtractionViewModel", "Record saved with ID: ${record.id}")
                    Log.d(
                        "TextExtractionViewModel",
                        "Text extracted successfully : ${response.text.take(100)}..."
                    )
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "텍스트 추출 실패"
                        )
                    }
                    Log.e("TextExtractionViewModel", "Text extraction failed", exception)
                }

                tempFile.delete()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "파일 처리 실패"
                    )
                }
                Log.e("TextExtractionViewModel", "File processing failed", e)
            }
        }
    }

    private fun createTempFileFromUri(context: Context, uri: Uri, fileName: String): File {
        val tempFile = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        return tempFile
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearExtractedText() {
        _uiState.update { it.copy(extractedText = null) }
    }
}