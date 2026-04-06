package com.foodorder.data.local.dao

import androidx.room.*
import com.foodorder.data.local.entity.WindowEntity
import kotlinx.coroutines.flow.Flow

/**
 * 窗口数据访问对象
 */
@Dao
interface WindowDao {
    
    /**
     * 插入窗口
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWindow(window: WindowEntity): Long
    
    /**
     * 更新窗口
     */
    @Update
    suspend fun updateWindow(window: WindowEntity)
    
    /**
     * 删除窗口
     */
    @Delete
    suspend fun deleteWindow(window: WindowEntity)
    
    /**
     * 根据ID获取窗口
     */
    @Query("SELECT * FROM windows WHERE id = :windowId")
    suspend fun getWindowById(windowId: Long): WindowEntity?
    
    /**
     * 获取所有窗口
     */
    @Query("SELECT * FROM windows ORDER BY id ASC")
    fun getAllWindows(): Flow<List<WindowEntity>>
    
    /**
     * 获取启用的窗口
     */
    @Query("SELECT * FROM windows WHERE isEnabled = 1 ORDER BY id ASC")
    fun getEnabledWindows(): Flow<List<WindowEntity>>
    
    /**
     * 清空所有窗口
     */
    @Query("DELETE FROM windows")
    suspend fun deleteAllWindows()
}
