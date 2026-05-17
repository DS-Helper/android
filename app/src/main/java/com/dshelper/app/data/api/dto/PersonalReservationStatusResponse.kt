package com.dshelper.app.data.api.dto

data class PersonalReservationStatusResponse(
    val content: List<ReservationStatusItem>,
    val number: Int,
    val size: Int,
    val first: Boolean,
    val last: Boolean,
    val hasNext: Boolean
)

data class ReservationStatusItem(
    val personalReservationId: String,
    val reservationHolderId: String,
    val reservationHolder: String,
    val reservationPhoneNumber: String,
    val visitDate: String,
    val startTime: String,
    val endTime: String,
    val address: String,
    val requirement: String,
    val recipientGender: String,
    val recipientNumber: Int,
    val reservationStatus: String,
    val note: String
)
