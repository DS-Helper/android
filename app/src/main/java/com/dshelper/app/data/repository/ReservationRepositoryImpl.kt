package com.dshelper.app.data.repository

import android.util.Log
import com.dshelper.app.data.api.ReservationApi
import com.dshelper.app.data.api.dto.CancelReservationRequest
import com.dshelper.app.data.api.dto.PersonalReservationRequest
import com.dshelper.app.data.api.dto.PersonalReservationStatusResponse
import com.dshelper.app.data.api.dto.ReservationStatusItem
import com.dshelper.app.domain.repository.ReservationRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReservationRepo"

@Singleton
class ReservationRepositoryImpl @Inject constructor(
    private val reservationApi: ReservationApi
) : ReservationRepository {

    override suspend fun getPreReservedTimes(date: String): Result<List<String>> {
        return runCatching {
            reservationApi.getPreReservedTimes(date)
        }
    }

    override suspend fun postPersonalReservation(
        request: PersonalReservationRequest
    ): Result<Unit> {
        return runCatching {
            reservationApi.postPersonalReservation(request)
            Log.d(TAG, "POST /personal-reservations 성공")
        }
    }

    override suspend fun getReservationsByStatus(
        reservationStatus: String,
        page: Int,
        size: Int
    ): Result<PersonalReservationStatusResponse> {
        return runCatching {
            reservationApi.getPersonalReservationsByStatus(reservationStatus, page, size)
        }
    }

    override suspend fun getPersonalReservationById(
        personalReservationId: String
    ): Result<ReservationStatusItem> {
        return runCatching {
            reservationApi.getPersonalReservationById(personalReservationId)
        }
    }

    override suspend fun cancelPersonalReservation(
        personalReservationId: String
    ): Result<Unit> {
        return runCatching {
            reservationApi.cancelPersonalReservation(CancelReservationRequest(personalReservationId))
        }
    }

}
