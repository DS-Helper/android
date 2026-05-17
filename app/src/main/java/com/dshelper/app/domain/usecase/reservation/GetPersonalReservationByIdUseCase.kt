package com.dshelper.app.domain.usecase.reservation

import com.dshelper.app.data.api.dto.ReservationStatusItem
import com.dshelper.app.domain.repository.ReservationRepository
import javax.inject.Inject

class GetPersonalReservationByIdUseCase @Inject constructor(
    private val reservationRepository: ReservationRepository
) {
    suspend operator fun invoke(personalReservationId: String): Result<ReservationStatusItem> {
        return reservationRepository.getPersonalReservationById(personalReservationId)
    }
}
