package com.foodorder.data.local.dao

import androidx.room.*
import com.foodorder.data.local.entity.OrderEntity
import com.foodorder.data.local.entity.OrderStatus
import kotlinx.coroutines.flow.Flow

/**
 * 订单数据访问对象
 */
@Dao
interface OrderDao {
    
    /**
     * 插入订单
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long
    
    /**
     * 更新订单
     */
    @Update
    suspend fun updateOrder(order: OrderEntity)
    
    /**
     * 删除订单
     */
    @Delete
    suspend fun deleteOrder(order: OrderEntity)
    
    /**
     * 根据ID获取订单
     */
    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderById(orderId: Long): OrderEntity?
    
    /**
     * 获取所有订单（按创建时间倒序）
     */
    @Query("SELECT * FROM orders ORDER BY createTime DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>
    
    /**
     * 根据状态获取订单
     */
    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createTime DESC")
    fun getOrdersByStatus(status: OrderStatus): Flow<List<OrderEntity>>
    
    /**
     * 获取待处理订单
     */
    @Query("SELECT * FROM orders WHERE status = 'PENDING' ORDER BY createTime DESC")
    fun getPendingOrders(): Flow<List<OrderEntity>>
    
    /**
     * 获取已完成的订单
     */
    @Query("SELECT * FROM orders WHERE status IN ('CONFIRMED', 'COMPLETED') ORDER BY updateTime DESC")
    fun getProcessedOrders(): Flow<List<OrderEntity>>
    
    /**
     * 获取今日订单数量
     */
    @Query("SELECT COUNT(*) FROM orders WHERE date(createTime / 1000, 'unixepoch') = date('now')")
    fun getTodayOrderCount(): Flow<Int>
    
    /**
     * 获取今日总份数
     */
    @Query("SELECT COALESCE(SUM(portions), 0) FROM orders WHERE date(createTime / 1000, 'unixepoch') = date('now')")
    fun getTodayTotalPortions(): Flow<Int>
    
    /**
     * 根据验证码查询订单
     */
    @Query("SELECT * FROM orders WHERE verifyCode = :code LIMIT 1")
    suspend fun getOrderByVerifyCode(code: String): OrderEntity?
    
    /**
     * 清空所有订单
     */
    @Query("DELETE FROM orders")
    suspend fun deleteAllOrders()
}
