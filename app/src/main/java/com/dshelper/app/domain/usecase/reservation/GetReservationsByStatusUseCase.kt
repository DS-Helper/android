package com.dshelper.app.domain.usecase.reservation

import com.dshelper.app.data.api.dto.PersonalReservationStatusResponse
import com.dshelper.app.domain.repository.ReservationRepository
import javax.inject.Inject

class GetReservationsByStatusUseCase @Inject constructor(
    private val reservationRepository: ReservationRepository
) {
    suspend operator fun invoke(
        reservationStatus: String,
        page: Int = 0,
        size: Int = 10
    ): Result<PersonalReservationStatusResponse> {
        return reservationRepository.getReservationsByStatus(reservationStatus, page, size)
    }
}
