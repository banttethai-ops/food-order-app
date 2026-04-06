package com.foodorder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
 * 统计界面状态
 */
data class StatisticsUiState(
    val todayOrderCount: Int = 0,
    val todayTotalPortions: Int = 0,
    val pendingCount: Int = 0,
    val confirmedCount: Int = 0,
    val completedCount: Int = 0
)

/**
 * 统计ViewModel
 */
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()
    
    // 今日订单数量
    val todayOrderCount: StateFlow<Int> = orderRepository
        .getTodayOrderCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    // 今日总份数
    val todayTotalPortions: StateFlow<Int> = orderRepository
        .getTodayTotalPortions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    // 待处理订单
    val pendingOrders = orderRepository
        .getOrdersByStatus(OrderStatus.PENDING)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // 已确认订单
    val confirmedOrders = orderRepository
        .getOrdersByStatus(OrderStatus.CONFIRMED)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // 已完成订单
    val completedOrders = orderRepository
        .getOrdersByStatus(OrderStatus.COMPLETED)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
