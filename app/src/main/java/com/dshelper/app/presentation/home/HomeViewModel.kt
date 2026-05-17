package com.dshelper.app.presentation.home

import com.dshelper.app.presentation.base.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() :
    MviViewModel<HomeContract.UiEvent, HomeContract.UiState, HomeContract.UiEffect>(
        HomeContract.UiState()
    ) {

    override fun onEvent(event: HomeContract.UiEvent) {
        when (event) {
            HomeContract.UiEvent.OnRequestHelpClick ->
                sendEffect(HomeContract.UiEffect.NavigateToHelpNotice)
            HomeContract.UiEvent.OnLoginClick ->
                sendEffect(HomeContract.UiEffect.NavigateToLogin)
            HomeContract.UiEvent.OnNotificationClick ->
                sendEffect(HomeContract.UiEffect.ShowNotificationSheet)
            HomeContract.UiEvent.OnFindTrashcanClick ->
                sendEffect(HomeContract.UiEffect.ShowSnackbar("추후 업데이트 예정입니다"))
            HomeContract.UiEvent.OnBenefitsClick ->
                sendEffect(HomeContract.UiEffect.ShowSnackbar("추후 업데이트 예정입니다"))
        }
    }
}
