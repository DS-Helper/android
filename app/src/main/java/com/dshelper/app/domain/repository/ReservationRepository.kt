package com.dshelper.app.domain.repository

import com.dshelper.app.data.api.dto.PersonalReservationRequest
import com.dshelper.app.data.api.dto.PersonalReservationStatusResponse
import com.dshelper.app.data.api.dto.ReservationStatusItem

interface ReservationRepository {
    suspend fun getPreReservedTimes(date: String): Result<List<String>>
    suspend fun postPersonalReservation(request: PersonalReservationRequest): Result<Unit>
    suspend fun getReservationsByStatus(
        reservationStatus: String,
        page: Int,
        size: Int
    ): Result<PersonalReservationStatusResponse>
    suspend fun getPersonalReservationById(personalReservationId: String): Result<ReservationStatusItem>
    suspend fun cancelPersonalReservation(personalReservationId: String): Result<Unit>
}
