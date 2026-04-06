package com.foodorder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 报餐界面状态
 */
data class OrderUiState(
    val portions: Int = 1,
    val pickupTime: String = "11:30",
    val remark: String = "",
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val errorMessage: String? = null
)

/**
 * 报餐ViewModel
 */
@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()
    
    // 可选的取餐时间列表
    val pickupTimeOptions = listOf(
        "10:30", "11:00", "11:30", "12:00", "12:30",
        "17:00", "17:30", "18:00", "18:30"
    )
    
    /**
     * 更新份数
     */
    fun updatePortions(portions: Int) {
        if (portions in 1..99) {
            _uiState.value = _uiState.value.copy(portions = portions)
        }
    }
    
    /**
     * 增加份数
     */
    fun increasePortions() {
        val current = _uiState.value.portions
        if (current < 99) {
            _uiState.value = _uiState.value.copy(portions = current + 1)
        }
    }
    
    /**
     * 减少份数
     */
    fun decreasePortions() {
        val current = _uiState.value.portions
        if (current > 1) {
            _uiState.value = _uiState.value.copy(portions = current - 1)
        }
    }
    
    /**
     * 更新取餐时间
     */
    fun updatePickupTime(time: String) {
        _uiState.value = _uiState.value.copy(pickupTime = time)
    }
    
    /**
     * 更新备注
     */
    fun updateRemark(remark: String) {
        _uiState.value = _uiState.value.copy(remark = remark)
    }
    
    /**
     * 提交报餐
     */
    fun submitOrder() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            
            try {
                val state = _uiState.value
                orderRepository.createOrder(
                    portions = state.portions,
                    pickupTime = state.pickupTime,
                    remark = state.remark
                )
                
                _uiState.value = OrderUiState(
                    portions = 1,
                    pickupTime = "11:30",
                    remark = "",
                    submitSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "提交失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 重置成功状态
     */
    fun resetSubmitSuccess() {
        _uiState.value = _uiState.value.copy(submitSuccess = false)
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
