package com.foodorder.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 报餐订单实体
 */
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 份数
    val portions: Int,
    
    // 取餐时间 (格式: "HH:mm", 如 "11:30")
    val pickupTime: String,
    
    // 备注
    val remark: String = "",
    
    // 4位验证码
    val verifyCode: String = "",
    
    // 订单状态: PENDING(待处理), CONFIRMED(已确认), COMPLETED(已完成), CANCELLED(已取消)
    val status: OrderStatus = OrderStatus.PENDING,
    
    // 创建时间戳
    val createTime: Long = System.currentTimeMillis(),
    
    // 更新时间戳
    val updateTime: Long = System.currentTimeMillis()
)

/**
 * 订单状态枚举
 */
enum class OrderStatus {
    PENDING,      // 待处理
    CONFIRMED,    // 已确认（已生成验证码）
    COMPLETED,    // 已完成（已取餐）
    CANCELLED     // 已取消
}
