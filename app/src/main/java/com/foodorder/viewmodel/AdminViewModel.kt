package com.foodorder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.data.local.entity.OrderEntity
import com.foodorder.data.local.entity.OrderStatus
import com.foodorder.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 管理员界面状态
 */
data class AdminUiState(
    val selectedTab: AdminTab = AdminTab.PENDING,
    val isProcessing: Boolean = false,
    val message: String? = null
)

enum class AdminTab {
    PENDING,    // 待处理
    PROCESSED   // 已处理
}

/**
 * 管理员ViewModel
 */
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()
    
    // 待处理订单
    val pendingOrders: StateFlow<List<OrderEntity>> = orderRepository
        .getPendingOrders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // 已处理订单
    val processedOrders: StateFlow<List<OrderEntity>> = orderRepository
        .getProcessedOrders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    /**
     * 切换标签页
     */
    fun selectTab(tab: AdminTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
    
    /**
     * 确认订单（生成验证码）
     */
    fun confirmOrder(order: OrderEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            
            try {
                val verifyCode = orderRepository.generateVerifyCode()
                orderRepository.confirmOrder(order.id, verifyCode)
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "订单已确认，验证码: $verifyCode"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "操作失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 完成订单
     */
    fun completeOrder(order: OrderEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            
            try {
                orderRepository.completeOrder(order.id)
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "订单已完成"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "操作失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 取消订单
     */
    fun cancelOrder(order: OrderEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            
            try {
                orderRepository.cancelOrder(order.id)
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "订单已取消"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    message = "操作失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 删除订单
     */
    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            orderRepository.deleteOrder(order)
        }
    }
    
    /**
     * 清除消息
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
