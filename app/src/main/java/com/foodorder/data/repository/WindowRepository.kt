package com.foodorder.data.repository

import com.foodorder.data.local.dao.WindowDao
import com.foodorder.data.local.entity.WindowEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 窗口仓库
 */
@Singleton
class WindowRepository @Inject constructor(
    private val windowDao: WindowDao
) {
    /**
     * 添加窗口
     */
    suspend fun addWindow(
        name: String,
        description: String = "",
        location: String = "",
        phone: String = ""
    ): Long {
        val window = WindowEntity(
            name = name,
            description = description,
            location = location,
            phone = phone
        )
        return windowDao.insertWindow(window)
    }
    
    /**
     * 更新窗口
     */
    suspend fun updateWindow(window: WindowEntity) {
        windowDao.updateWindow(window)
    }
    
    /**
     * 删除窗口
     */
    suspend fun deleteWindow(window: WindowEntity) {
        windowDao.deleteWindow(window)
    }
    
    /**
     * 获取所有窗口
     */
    fun getAllWindows(): Flow<List<WindowEntity>> = windowDao.getAllWindows()
    
    /**
     * 获取启用的窗口
     */
    fun getEnabledWindows(): Flow<List<WindowEntity>> = windowDao.getEnabledWindows()
    
    /**
     * 根据ID获取窗口
     */
    suspend fun getWindowById(windowId: Long): WindowEntity? = 
        windowDao.getWindowById(windowId)
    
    /**
     * 启用/禁用窗口
     */
    suspend fun toggleWindowEnabled(windowId: Long, enabled: Boolean) {
        val window = windowDao.getWindowById(windowId) ?: return
        windowDao.updateWindow(window.copy(isEnabled = enabled))
    }
}
