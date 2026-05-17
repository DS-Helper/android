package com.dshelper.app.presentation.mypage.helphistory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.data.api.dto.ReservationStatusItem
import com.dshelper.app.domain.usecase.reservation.CancelReservationUseCase
import com.dshelper.app.domain.usecase.reservation.GetReservationsByStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

private const val TAG = "HelpHistory"

@HiltViewModel
class HelpHistoryViewModel @Inject constructor(
    private val getReservationsByStatusUseCase: GetReservationsByStatusUseCase,
    private val cancelReservationUseCase: CancelReservationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HelpHistoryUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<HelpHistorySideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        loadReservations()
    }

    private fun cancelReservation(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedItem = null) }
            Log.d(TAG, "예약 취소 요청 - id=$id")
            cancelReservationUseCase(id)
                .onSuccess {
                    Log.d(TAG, "예약 취소 성공 - id=$id")
                    loadReservations()
                }
                .onFailure { error ->
                    Log.e(TAG, "예약 취소 실패 - ${error.message}", error)
                    _uiState.update { it.copy(isLoading = false) }
                    _sideEffect.emit(HelpHistorySideEffect.ShowSnackbar("예약 취소에 실패했습니다."))
                }
        }
    }

    private fun loadReservations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            Log.d(TAG, "예약 내역 조회 시작")
            getReservationsByStatusUseCase(reservationStatus = "all", page = 0, size = 100)
                .onSuccess { response ->
                    Log.d(TAG, "예약 내역 조회 성공 - 총 ${response.content.size}건, page=${response.number}, last=${response.last}")
                    response.content.forEachIndexed { index, item ->
                        Log.d(TAG, "[$index] id=${item.personalReservationId}, status=${item.reservationStatus}, date=${item.visitDate}, time=${item.startTime}~${item.endTime}, holder=${item.reservationHolder}")
                    }
                    val items = response.content.map { it.toHelpHistoryItem() }
                    _uiState.update { it.copy(allItems = items) }
                }
                .onFailure { error ->
                    Log.e(TAG, "예약 내역 조회 실패 - ${error.message}", error)
                    _sideEffect.emit(HelpHistorySideEffect.ShowSnackbar("데이터를 불러오지 못했습니다."))
                }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onEvent(event: HelpHistoryEvent) {
        when (event) {
            is HelpHistoryEvent.OnTabSelected ->
                _uiState.update { it.copy(selectedTab = event.tab) }

            is HelpHistoryEvent.OnDetailClick ->
                _uiState.update { it.copy(selectedItem = event.item) }

            is HelpHistoryEvent.OnDetailDismiss ->
                _uiState.update { it.copy(selectedItem = null) }

            is HelpHistoryEvent.OnCancelReservation -> cancelReservation(event.id)
        }
    }
}

private fun ReservationStatusItem.toHelpHistoryItem(): HelpHistoryItem {
    return HelpHistoryItem(
        id = personalReservationId,
        date = formatVisitDate(visitDate),
        content = requirement,
        startTime = formatTime(startTime),
        endTime = formatTime(endTime),
        type = mapToHelpHistoryType(reservationStatus),
        address = address,
        name = reservationHolder,
        phone = reservationPhoneNumber,
        gender = recipientGender,
        helpCount = recipientNumber,
        specialNote = note,
        visitDateRaw = visitDate,
        startTimeRaw = startTime,
        endTimeRaw = endTime
    )
}

private fun formatVisitDate(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREAN)
        val date = sdf.parse(dateStr) ?: return dateStr
        val dayOfWeek = SimpleDateFormat("E", Locale.KOREAN).format(date)
        val formatted = SimpleDateFormat("MM.dd", Locale.KOREAN).format(date)
        "$formatted $dayOfWeek"
    } catch (e: Exception) {
        dateStr
    }
}

private fun formatTime(timeStr: String): String {
    return try {
        val parts = timeStr.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1]
        when {
            hour == 0 -> "오전 12:$minute"
            hour < 12 -> "오전 $hour:$minute"
            hour == 12 -> "오후 12:$minute"
            else -> "오후 ${hour - 12}:$minute"
        }
    } catch (e: Exception) {
        timeStr
    }
}

private fun mapToHelpHistoryType(status: String): HelpHistoryType {
    return when (status.uppercase()) {
        "REQUESTED", "SCHEDULED" -> HelpHistoryType.SCHEDULED
        "COMPLETED" -> HelpHistoryType.COMPLETED
        "CANCELLED", "CANCELED", "CANCEL" -> HelpHistoryType.CANCELLED
        else -> when (status) {
            "요청됨", "예정" -> HelpHistoryType.SCHEDULED
            "완료됨", "완료" -> HelpHistoryType.COMPLETED
            "취소됨", "취소" -> HelpHistoryType.CANCELLED
            else -> {
                Log.w(TAG, "알 수 없는 예약 상태값: '$status' → SCHEDULED 처리")
                HelpHistoryType.SCHEDULED
            }
        }
    }
}
