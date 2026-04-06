package com.foodorder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.data.local.entity.WindowEntity
import com.foodorder.data.repository.WindowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 窗口编辑状态
 */
data class WindowEditState(
    val id: Long = 0,
    val name: String = "",
    val description: String = "",
    val location: String = "",
    val phone: String = "",
    val isEditing: Boolean = false
)

/**
 * 窗口界面状态
 */
data class WindowUiState(
    val editState: WindowEditState = WindowEditState(),
    val showDialog: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null
)

/**
 * 窗口ViewModel
 */
@HiltViewModel
class WindowViewModel @Inject constructor(
    private val windowRepository: WindowRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WindowUiState())
    val uiState: StateFlow<WindowUiState> = _uiState.asStateFlow()
    
    // 所有窗口
    val windows: StateFlow<List<WindowEntity>> = windowRepository
        .getAllWindows()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    /**
     * 显示添加窗口对话框
     */
    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(
            editState = WindowEditState(),
            showDialog = true
        )
    }
    
    /**
     * 显示编辑窗口对话框
     */
    fun showEditDialog(window: WindowEntity) {
        _uiState.value = _uiState.value.copy(
            editState = WindowEditState(
                id = window.id,
                name = window.name,
                description = window.description,
                location = window.location,
                phone = window.phone,
                isEditing = true
            ),
            showDialog = true
        )
    }
    
    /**
     * 隐藏对话框
     */
    fun hideDialog() {
        _uiState.value = _uiState.value.copy(showDialog = false)
    }
    
    /**
     * 更新编辑状态
     */
    fun updateEditState(
        name: String? = null,
        description: String? = null,
        location: String? = null,
        phone: String? = null
    ) {
        val current = _uiState.value.editState
        _uiState.value = _uiState.value.copy(
            editState = current.copy(
                name = name ?: current.name,
                description = description ?: current.description,
                location = location ?: current.location,
                phone = phone ?: current.phone
            )
        )
    }
    
    /**
     * 保存窗口
     */
    fun saveWindow() {
        viewModelScope.launch {
            val editState = _uiState.value.editState
            
            if (editState.name.isBlank()) {
                _uiState.value = _uiState.value.copy(message = "请输入窗口名称")
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isSaving = true)
            
            try {
                if (editState.isEditing) {
                    // 更新
                    windowRepository.updateWindow(
                        WindowEntity(
                            id = editState.id,
                            name = editState.name,
                            description = editState.description,
                            location = editState.location,
                            phone = editState.phone
                        )
                    )
                    _uiState.value = _uiState.value.copy(
                        showDialog = false,
                        isSaving = false,
                        message = "窗口已更新"
                    )
                } else {
                    // 新增
                    windowRepository.addWindow(
                        name = editState.name,
                        description = editState.description,
                        location = editState.location,
                        phone = editState.phone
                    )
                    _uiState.value = _uiState.value.copy(
                        showDialog = false,
                        isSaving = false,
                        message = "窗口已添加"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    message = "保存失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 删除窗口
     */
    fun deleteWindow(window: WindowEntity) {
        viewModelScope.launch {
            windowRepository.deleteWindow(window)
            _uiState.value = _uiState.value.copy(message = "窗口已删除")
        }
    }
    
    /**
     * 切换窗口启用状态
     */
    fun toggleWindowEnabled(window: WindowEntity) {
        viewModelScope.launch {
            windowRepository.toggleWindowEnabled(window.id, !window.isEnabled)
        }
    }
    
    /**
     * 清除消息
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
