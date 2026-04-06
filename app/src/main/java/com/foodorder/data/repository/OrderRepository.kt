package com.foodorder.data.repository

import com.foodorder.data.local.dao.OrderDao
import com.foodorder.data.local.entity.OrderEntity
import com.foodorder.data.local.entity.OrderStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 订单仓库
 */
@Singleton
class OrderRepository @Inject constructor(
    private val orderDao: OrderDao
) {
    /**
     * 创建订单
     */
    suspend fun createOrder(portions: Int, pickupTime: String, remark: String): Long {
        val order = OrderEntity(
            portions = portions,
            pickupTime = pickupTime,
            remark = remark
        )
        return orderDao.insertOrder(order)
    }
    
    /**
     * 确认订单（生成验证码）
     */
    suspend fun confirmOrder(orderId: Long, verifyCode: String) {
        val order = orderDao.getOrderById(orderId) ?: return
        orderDao.updateOrder(
            order.copy(
                verifyCode = verifyCode,
                status = OrderStatus.CONFIRMED,
                updateTime = System.currentTimeMillis()
            )
        )
    }
    
    /**
     * 完成订单
     */
    suspend fun completeOrder(orderId: Long) {
        val order = orderDao.getOrderById(orderId) ?: return
        orderDao.updateOrder(
            order.copy(
                status = OrderStatus.COMPLETED,
                updateTime = System.currentTimeMillis()
            )
        )
    }
    
    /**
     * 取消订单
     */
    suspend fun cancelOrder(orderId: Long) {
        val order = orderDao.getOrderById(orderId) ?: return
        orderDao.updateOrder(
            order.copy(
                status = OrderStatus.CANCELLED,
                updateTime = System.currentTimeMillis()
            )
        )
    }
    
    /**
     * 删除订单
     */
    suspend fun deleteOrder(order: OrderEntity) {
        orderDao.deleteOrder(order)
    }
    
    /**
     * 获取所有订单
     */
    fun getAllOrders(): Flow<List<OrderEntity>> = orderDao.getAllOrders()
    
    /**
     * 获取待处理订单
     */
    fun getPendingOrders(): Flow<List<OrderEntity>> = orderDao.getPendingOrders()
    
    /**
     * 获取已处理订单
     */
    fun getProcessedOrders(): Flow<List<OrderEntity>> = orderDao.getProcessedOrders()
    
    /**
     * 根据状态获取订单
     */
    fun getOrdersByStatus(status: OrderStatus): Flow<List<OrderEntity>> = 
        orderDao.getOrdersByStatus(status)
    
    /**
     * 获取今日订单数量
     */
    fun getTodayOrderCount(): Flow<Int> = orderDao.getTodayOrderCount()
    
    /**
     * 获取今日总份数
     */
    fun getTodayTotalPortions(): Flow<Int> = orderDao.getTodayTotalPortions()
    
    /**
     * 根据验证码查询订单
     */
    suspend fun getOrderByVerifyCode(code: String): OrderEntity? = 
        orderDao.getOrderByVerifyCode(code)
    
    /**
     * 生成4位数字验证码
     */
    fun generateVerifyCode(): String {
        return (1000..9999).random().toString()
    }
}
