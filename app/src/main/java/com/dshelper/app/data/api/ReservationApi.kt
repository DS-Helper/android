package com.dshelper.app.data.api

import com.dshelper.app.data.api.dto.CancelReservationRequest
import com.dshelper.app.data.api.dto.PersonalReservationRequest
import com.dshelper.app.data.api.dto.PersonalReservationStatusResponse
import com.dshelper.app.data.api.dto.ReservationStatusItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ReservationApi {

    /**
     * @param date "YYYY-mm-dd"
     */
    @GET("reservations/pre-reserved")
    suspend fun getPreReservedTimes(
        @Query("date") date: String
    ): List<String>

    @POST("personal-reservations")
    suspend fun postPersonalReservation(
        @Body request: PersonalReservationRequest
    )

    @GET("personal-reservations/status")
    suspend fun getPersonalReservationsByStatus(
        @Query("reservationStatus") reservationStatus: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PersonalReservationStatusResponse

    @GET("personal-reservations/{personalReservationId}")
    suspend fun getPersonalReservationById(
        @Path("personalReservationId") personalReservationId: String
    ): ReservationStatusItem

    @PATCH("personal-reservations")
    suspend fun cancelPersonalReservation(
        @Body request: CancelReservationRequest
    )

}
