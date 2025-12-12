package studio.daily.moonjero.feature.shop.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.feature.shop.model.ShopTab
import studio.daily.moonjero.feature.shop.model.ShopUiState
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState(selectedTab = ShopTab.SUBSCRIBE))
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    fun onTabSelected(tab: ShopTab) {
        _uiState.update { currentState ->
            currentState.copy(selectedTab = tab)
        }
    }
}