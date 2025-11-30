package mx.com.virtualhand.LibriX.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import mx.com.virtualhand.LibriX.domain.AuthUseCase

class LoginViewModelFactory(
    private val authUseCase: AuthUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoginViewModel(authUseCase) as T
    }
}
