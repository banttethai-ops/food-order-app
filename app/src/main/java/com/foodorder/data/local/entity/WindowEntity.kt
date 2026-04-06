package com.foodorder.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 商家窗口信息实体
 */
@Entity(tableName = "windows")
data class WindowEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 窗口名称
    val name: String,
    
    // 窗口描述
    val description: String = "",
    
    // 窗口位置（如：一楼东侧）
    val location: String = "",
    
    // 联系电话
    val phone: String = "",
    
    // 是否启用
    val isEnabled: Boolean = true,
    
    // 创建时间
    val createTime: Long = System.currentTimeMillis()
)
