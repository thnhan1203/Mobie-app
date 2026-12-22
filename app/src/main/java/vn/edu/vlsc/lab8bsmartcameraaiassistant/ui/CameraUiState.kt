package vn.edu.vlsc.lab8bsmartcameraaiassistant.ui

import android.graphics.Bitmap
import vn.edu.vlsc.lab8bsmartcameraaiassistant.data.repository.ErrorType

sealed interface CameraUiState {
    data object Idle : CameraUiState
    data class Loading(val bitmap: Bitmap? = null) : CameraUiState
    data class Success(val bitmap: Bitmap, val responseText: String) : CameraUiState
    data class Error(
        val bitmap: Bitmap? = null,
        val type: ErrorType,
        val code: Int? = null,
        val detail: String? = null
    ) : CameraUiState
}
