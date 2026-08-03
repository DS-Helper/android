package com.dshelper.app.domain.usecase.reservation

import com.dshelper.app.domain.repository.ReservationRepository
import javax.inject.Inject

class CancelReservationUseCase @Inject constructor(
    private val reservationRepository: ReservationRepository
) {
    suspend operator fun invoke(personalReservationId: String): Result<Unit> {
        return reservationRepository.cancelPersonalReservation(personalReservationId)
    }
}
