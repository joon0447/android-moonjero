package studio.daily.moonjero.feature.signup.sns.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.feature.signup.sns.model.SnsSIgnUpState
import javax.inject.Inject

@HiltViewModel
class SnsSignUpViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(SnsSIgnUpState())
    val uiState: StateFlow<SnsSIgnUpState> = _uiState.asStateFlow()

    fun onAllAgreementChanged(isChecked: Boolean) {
        _uiState.update {
            it.copy(
                allAgreed = isChecked,
                termsAgreed = isChecked,
                policyAgreed = isChecked
            )
        }
    }

    fun onTermsAgreementChanged(isChecked: Boolean) {
        _uiState.update { state ->
            val newTermsAgreed = isChecked
            val newAllAgreed = newTermsAgreed && state.policyAgreed
            state.copy(
                termsAgreed = newTermsAgreed,
                allAgreed = newAllAgreed
            )
        }
    }

    fun onPolicyAgreementChanged(isChecked: Boolean) {
        _uiState.update { state ->
            val newPolicyAgreed = isChecked
            val newAllAgreed = state.termsAgreed && newPolicyAgreed
            state.copy(
                policyAgreed = newPolicyAgreed,
                allAgreed = newAllAgreed
            )
        }
    }

    fun isNextButtonEnabled(): Boolean {
        return uiState.value.allAgreed
    }
}