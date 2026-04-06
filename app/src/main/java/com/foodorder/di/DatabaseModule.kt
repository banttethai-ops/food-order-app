package com.foodorder.di

import android.content.Context
import androidx.room.Room
import com.foodorder.data.local.dao.OrderDao
import com.foodorder.data.local.dao.WindowDao
import com.foodorder.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据库模块
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "food_order_db"
        ).build()
    }
    
    @Provides
    fun provideOrderDao(database: AppDatabase): OrderDao {
        return database.orderDao()
    }
    
    @Provides
    fun provideWindowDao(database: AppDatabase): WindowDao {
        return database.windowDao()
    }
}
