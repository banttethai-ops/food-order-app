package com.foodorder.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.foodorder.data.local.dao.OrderDao
import com.foodorder.data.local.dao.WindowDao
import com.foodorder.data.local.entity.OrderEntity
import com.foodorder.data.local.entity.WindowEntity

/**
 * 应用数据库
 */
@Database(
    entities = [
        OrderEntity::class,
        WindowEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun orderDao(): OrderDao
    abstract fun windowDao(): WindowDao
}
