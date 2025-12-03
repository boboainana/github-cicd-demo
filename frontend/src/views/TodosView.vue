<template>
  <div class="todos-view">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="todos-card">
          <template #header>
            <div class="card-header">
              <h2>📝 Todo Management</h2>
              <div class="header-actions">
                <el-button type="primary" @click="showAddDialog = true">
                  <i class="el-icon-plus"></i> Add Todo
                </el-button>
                <el-button :loading="refreshing" @click="refreshTodos">
                  <i class="el-icon-refresh"></i> Refresh
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="todos-filters">
            <el-radio-group v-model="filterStatus" @change="handleFilterChange">
              <el-radio-button label="all">All ({{ todos.length }})</el-radio-button>
              <el-radio-button label="active">Active ({{ activeCount }})</el-radio-button>
              <el-radio-button label="completed">Completed ({{ completedCount }})</el-radio-button>
            </el-radio-group>
            
            <el-input
              v-model="searchQuery"
              placeholder="Search todos..."
              clearable
              class="search-input"
              @input="handleSearch"
              @clear="clearSearch"
            >
              <template #prefix>
                <i class="el-icon-search"></i>
              </template>
            </el-input>
          </div>
          
          <div v-if="loading" class="loading-container">
            <el-skeleton :rows="5" animated />
          </div>
          
          <div v-else-if="hasError" class="error-container">
            <el-result
              icon="error"
              title="Failed to load todos"
              :sub-title="errorMessage"
            >
              <template #extra>
                <el-button type="primary" @click="refreshTodos">Try Again</el-button>
              </template>
            </el-result>
          </div>
          
          <div v-else-if="filteredTodos.length === 0" class="empty-container">
            <el-empty description="No todos found">
              <template #image>
                <i class="el-icon-notebook-2" style="font-size: 4rem; color: #909399;"></i>
              </template>
              <el-button type="primary" @click="showAddDialog = true">
                Create Your First Todo
              </el-button>
            </el-empty>
          </div>
          
          <div v-else class="todos-list">
            <draggable
              v-model="filteredTodos"
              handle=".drag-handle"
              @end="onDragEnd"
              item-key="id"
            >
              <template #item="{ element: todo }">
                <el-card class="todo-item" :class="{ completed: todo.completed }">
                  <div class="todo-content">
                    <div class="todo-drag">
                      <i class="el-icon-rank drag-handle"></i>
                    </div>
                    
                    <el-checkbox
                      v-model="todo.completed"
                      @change="(val) => updateTodoStatus(todo, val)"
                      class="todo-checkbox"
                    />
                    
                    <div class="todo-details">
                      <div class="todo-header">
                        <h3 class="todo-title" :class="{ completed: todo.completed }">
                          {{ todo.title }}
                        </h3>
                        <div class="todo-actions">
                          <el-button
                            type="text"
                            @click="editTodo(todo)"
                            icon="el-icon-edit"
                            title="Edit"
                          />
                          <el-button
                            type="text"
                            @click="confirmDeleteTodo(todo)"
                            icon="el-icon-delete"
                            title="Delete"
                            style="color: #f56c6c;"
                          />
                        </div>
                      </div>
                      
                      <p v-if="todo.description" class="todo-description">
                        {{ todo.description }}
                      </p>
                      
                      <div class="todo-meta">
                        <el-tag
                          size="small"
                          :type="todo.completed ? 'success' : 'warning'"
                        >
                          {{ todo.completed ? 'Completed' : 'Active' }}
                        </el-tag>
                        <span class="todo-time">
                          <i class="el-icon-time"></i>
                          {{ formatDate(todo.createdAt) }}
                        </span>
                      </div>
                    </div>
                  </div>
                </el-card>
              </template>
            </draggable>
          </div>
          
          <div class="todos-summary">
            <div class="summary-content">
              <span class="summary-text">
                Showing {{ filteredTodos.length }} of {{ todos.length }} todos
              </span>
              <div class="summary-actions">
                <el-button
                  v-if="completedCount > 0"
                  type="danger"
                  plain
                  @click="clearCompleted"
                  :loading="clearing"
                >
                  Clear Completed ({{ completedCount }})
                </el-button>
                <el-button
                  v-if="todos.length > 0"
                  type="warning"
                  plain
                  @click="confirmClearAll"
                  :loading="clearing"
                >
                  Clear All
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <h2>📊 Todo Statistics</h2>
            </div>
          </template>
          
          <div class="stats-content">
            <div class="stat-item">
              <div class="stat-icon" style="background: #1890ff;">
                <i class="el-icon-notebook-2"></i>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ todos.length }}</div>
                <div class="stat-label">Total Todos</div>
              </div>
            </div>
            
            <div class="stat-item">
              <div class="stat-icon" style="background: #52c41a;">
                <i class="el-icon-circle-check"></i>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ completedCount }}</div>
                <div class="stat-label">Completed</div>
              </div>
            </div>
            
            <div class="stat-item">
              <div class="stat-icon" style="background: #fa8c16;">
                <i class="el-icon-timer"></i>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ activeCount }}</div>
                <div class="stat-label">Active</div>
              </div>
            </div>
            
            <div class="stat-item">
              <div class="stat-icon" style="background: #722ed1;">
                <i class="el-icon-pie-chart"></i>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ completionRate }}%</div>
                <div class="stat-label">Completion Rate</div>
              </div>
            </div>
          </div>
          
          <div class="stats-chart">
            <h3>Completion Progress</h3>
            <el-progress
              type="dashboard"
              :percentage="completionRate"
              :color="colors"
              :width="150"
              class="progress-chart"
            />
            <div class="chart-legend">
              <div class="legend-item">
                <span class="legend-dot" style="background: #52c41a;"></span>
                <span>Completed: {{ completedCount }}</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot" style="background: #fa8c16;"></span>
                <span>Active: {{ activeCount }}</span>
              </div>
            </div>
          </div>
          
          <div class="recent-activity">
            <h3>Recent Activity</h3>
            <el-timeline>
              <el-timeline-item
                v-for="activity in recentActivities"
                :key="activity.id"
                :timestamp="formatTime(activity.timestamp)"
                :type="activity.type"
                :color="activity.color"
                placement="top"
              >
                <template #dot>
                  <i :class="activity.icon" style="font-size: 16px;"></i>
                </template>
                <p>{{ activity.description }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Add/Edit Todo Dialog -->
    <el-dialog
      :title="editMode ? 'Edit Todo' : 'Add New Todo'"
      v-model="showAddDialog"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="todoFormRef"
        :model="todoForm"
        :rules="todoRules"
        label-width="80px"
      >
        <el-form-item label="Title" prop="title">
          <el-input
            v-model="todoForm.title"
            placeholder="Enter todo title"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="Description" prop="description">
          <el-input
            v-model="todoForm.description"
            type="textarea"
            :rows="4"
            placeholder="Enter todo description"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="Status" prop="completed">
          <el-switch
            v-model="todoForm.completed"
            active-text="Completed"
            inactive-text="Active"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddDialog = false">Cancel</el-button>
          <el-button
            type="primary"
            @click="handleSubmitTodo"
            :loading="submitting"
          >
            {{ editMode ? 'Update' : 'Create' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { computed, ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import draggable from 'vuedraggable'

export default {
  name: 'TodosView',
  components: {
    draggable
  },
  setup() {
    const store = useStore()
    const todoFormRef = ref(null)
    
    const filterStatus = ref('all')
    const searchQuery = ref('')
    const showAddDialog = ref(false)
    const editMode = ref(false)
    const submitting = ref(false)
    const clearing = ref(false)
    const refreshing = ref(false)
    
    const todoForm = ref({
      id: null,
      title: '',
      description: '',
      completed: false
    })
    
    const todoRules = {
      title: [
        { required: true, message: 'Please enter todo title', trigger: 'blur' },
        { min: 3, max: 100, message: 'Length should be 3 to 100', trigger: 'blur' }
      ],
      description: [
        { max: 500, message: 'Max length is 500 characters', trigger: 'blur' }
      ]
    }
    
    const colors = [
      { color: '#f56c6c', percentage: 20 },
      { color: '#e6a23c', percentage: 40 },
      { color: '#5cb87a', percentage: 60 },
      { color: '#1989fa', percentage: 80 },
      { color: '#6f7ad3', percentage: 100 }
    ]
    
    // 计算属性
    const todos = computed(() => store.getters.allTodos)
    const loading = computed(() => store.getters.isLoading)
    const hasError = computed(() => store.getters.hasError)
    const errorMessage = computed(() => store.getters.errorMessage)
    const activeCount = computed(() => store.getters.activeTodos.length)
    const completedCount = computed(() => store.getters.completedTodos.length)
    const completionRate = computed(() => {
      if (todos.value.length === 0) return 0
      return Math.round((completedCount.value / todos.value.length) * 100)
    })
    
    const filteredTodos = computed(() => {
      let result = todos.value
      
      // 根据状态过滤
      if (filterStatus.value === 'active') {
        result = result.filter(todo => !todo.completed)
      } else if (filterStatus.value === 'completed') {
        result = result.filter(todo => todo.completed)
      }
      
      // 根据搜索词过滤
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase()
        result = result.filter(todo => 
          todo.title.toLowerCase().includes(query) || 
          (todo.description && todo.description.toLowerCase().includes(query))
        )
      }
      
      return result
    })
    
    const recentActivities = computed(() => {
      const activities = []
      
      // 最近完成的 todo
      const recentCompleted = todos.value
        .filter(todo => todo.completed)
        .sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt))
        .slice(0, 3)
      
      recentCompleted.forEach((todo, index) => {
        activities.push({
          id: `completed_${index}`,
          type: 'success',
          color: '#52c41a',
          icon: 'el-icon-circle-check',
          description: `Completed todo: "${todo.title}"`,
          timestamp: todo.updatedAt
        })
      })
      
      // 最近添加的 todo
      const recentAdded = todos.value
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .slice(0, 3)
      
      recentAdded.forEach((todo, index) => {
        if (!activities.some(a => a.id === `added_${index}`)) {
          activities.push({
            id: `added_${index}`,
            type: 'primary',
            color: '#1890ff',
            icon: 'el-icon-plus',
            description: `Added new todo: "${todo.title}"`,
            timestamp: todo.createdAt
          })
        }
      })
      
      return activities.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp)).slice(0, 5)
    })
    
    // 方法
    const fetchTodos = async () => {
      await store.dispatch('fetchTodos')
    }
    
    const refreshTodos = async () => {
      refreshing.value = true
      await fetchTodos()
      refreshing.value = false
      ElMessage.success('Todos refreshed successfully!')
    }
    
    const handleFilterChange = () => {
      // 过滤逻辑已在计算属性中处理
    }
    
    const handleSearch = () => {
      // 搜索逻辑已在计算属性中处理
    }
    
    const clearSearch = () => {
      searchQuery.value = ''
    }
    
    const editTodo = (todo) => {
      editMode.value = true
      todoForm.value = {
        id: todo.id,
        title: todo.title,
        description: todo.description || '',
        completed: todo.completed
      }
      showAddDialog.value = true
    }
    
    const handleSubmitTodo = async () => {
      if (!todoFormRef.value) return
  
      try {
        await todoFormRef.value.validate()
        submitting.value = true
        
        const todoData = {
          title: todoForm.value.title,
          description: todoForm.value.description,
          completed: todoForm.value.completed
        }
        
        if (editMode.value) {
          await store.dispatch('updateTodo', {
            id: todoForm.value.id,
            todo: todoData
          })
          ElMessage.success('Todo updated successfully!')
        } else {
          await store.dispatch('createTodo', todoData)
          ElMessage.success('Todo created successfully!')
        }
        
        showAddDialog.value = false
        resetForm()
        await fetchTodos()
      } catch (error) {
        if (error.name !== 'Error') {
          console.error('Form validation failed:', error)
        }
      } finally {
        submitting.value = false
      }
    }
    
    const updateTodoStatus = async (todo, completed) => {
      try {
        await store.dispatch('updateTodo', {
          id: todo.id,
          todo: { ...todo, completed }
        })
        ElMessage.success(`Todo marked as ${completed ? 'completed' : 'active'}!`)
      } catch (error) {
        console.error('Failed to update todo status:', error)
        // 恢复原状态
        todo.completed = !completed
        ElMessage.error('Failed to update todo status')
      }
    }
    
    const confirmDeleteTodo = (todo) => {
      ElMessageBox.confirm(
        `Are you sure you want to delete "${todo.title}"?`,
        'Confirm Delete',
        {
          confirmButtonText: 'Delete',
          cancelButtonText: 'Cancel',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        }
      ).then(async () => {
        try {
          await store.dispatch('deleteTodo', todo.id)
          ElMessage.success('Todo deleted successfully!')
        } catch (error) {
          ElMessage.error('Failed to delete todo')
        }
      }).catch(() => {
        // 用户取消
      })
    }
    
    const clearCompleted = async () => {
      try {
        clearing.value = true
        const completedTodos = store.getters.completedTodos
        
        // 批量删除已完成的 todo
        for (const todo of completedTodos) {
          await store.dispatch('deleteTodo', todo.id)
        }
        
        ElMessage.success(`Cleared ${completedTodos.length} completed todos!`)
      } catch (error) {
        ElMessage.error('Failed to clear completed todos')
      } finally {
        clearing.value = false
      }
    }
    
    const confirmClearAll = () => {
      ElMessageBox.confirm(
        'Are you sure you want to delete ALL todos? This action cannot be undone.',
        'Clear All Todos',
        {
          confirmButtonText: 'Clear All',
          cancelButtonText: 'Cancel',
          type: 'error',
          confirmButtonClass: 'el-button--danger'
        }
      ).then(async () => {
        try {
          clearing.value = true
          const allTodos = [...store.getters.allTodos]
          
          // 批量删除所有 todo
          for (const todo of allTodos) {
            await store.dispatch('deleteTodo', todo.id)
          }
          
          ElMessage.success(`Cleared all ${allTodos.length} todos!`)
        } catch (error) {
          ElMessage.error('Failed to clear todos')
        } finally {
          clearing.value = false
        }
      }).catch(() => {
        // 用户取消
      })
    }
    
    const onDragEnd = (event) => {
      // 这里可以添加保存排序逻辑
      console.log('Todo reordered:', event)
    }
    
    const formatDate = (dateString) => {
      const date = new Date(dateString)
      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString()
    }
    
    const formatTime = (dateString) => {
      const date = new Date(dateString)
      const now = new Date()
      const diffMs = now - date
      const diffMins = Math.floor(diffMs / 60000)
      
      if (diffMins < 1) return 'Just now'
      if (diffMins < 60) return `${diffMins} minutes ago`
      if (diffMins < 1440) return `${Math.floor(diffMins / 60)} hours ago`
      return formatDate(dateString)
    }
    
    const resetForm = () => {
      editMode.value = false
      todoForm.value = {
        id: null,
        title: '',
        description: '',
        completed: false
      }
      if (todoFormRef.value) {
        todoFormRef.value.resetFields()
      }
    }
    
    // 生命周期
    onMounted(() => {
      fetchTodos()
    })
    
    return {
      // 状态
      filterStatus,
      searchQuery,
      showAddDialog,
      editMode,
      submitting,
      clearing,
      refreshing,
      todoForm,
      todoRules,
      colors,
      todoFormRef,
      
      // 计算属性
      todos,
      loading,
      hasError,
      errorMessage,
      activeCount,
      completedCount,
      completionRate,
      filteredTodos,
      recentActivities,
      
      // 方法
      handleFilterChange,
      handleSearch,
      clearSearch,
      refreshTodos,
      editTodo,
      handleSubmitTodo,
      updateTodoStatus,
      confirmDeleteTodo,
      clearCompleted,
      confirmClearAll,
      onDragEnd,
      formatDate,
      formatTime,
      resetForm
    }
  }
}
</script>

<style scoped>
.todos-view {
  padding: 1rem;
}

.todos-card,
.stats-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #1890ff;
}

.header-actions {
  display: flex;
  gap: 0.5rem;
}

.todos-filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.search-input {
  width: 250px;
}

.loading-container,
.error-container,
.empty-container {
  padding: 3rem 0;
  text-align: center;
}

.todos-list {
  margin-bottom: 1.5rem;
}

.todo-item {
  margin-bottom: 1rem;
  transition: all 0.3s ease;
  border-left: 4px solid #1890ff;
}

.todo-item.completed {
  border-left-color: #52c41a;
  opacity: 0.8;
}

.todo-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.todo-content {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
}

.todo-drag {
  cursor: move;
  color: #999;
  padding: 0.5rem;
}

.todo-drag:hover {
  color: #1890ff;
}

.todo-checkbox {
  margin-top: 0.25rem;
}

.todo-details {
  flex: 1;
}

.todo-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.5rem;
}

.todo-title {
  margin: 0;
  font-size: 1.1rem;
  color: #333;
  flex: 1;
}

.todo-title.completed {
  text-decoration: line-through;
  color: #999;
}

.todo-actions {
  display: flex;
  gap: 0.25rem;
}

.todo-description {
  margin: 0 0 0.75rem 0;
  color: #666;
  font-size: 0.9rem;
  line-height: 1.4;
}

.todo-meta {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.todo-time {
  font-size: 0.8rem;
  color: #999;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.todos-summary {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #f0f0f0;
}

.summary-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.summary-text {
  color: #666;
  font-size: 0.9rem;
}

.summary-actions {
  display: flex;
  gap: 0.5rem;
}

/* 统计卡片样式 */
.stats-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #fafafa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #f0f0f0;
  transform: translateX(5px);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 0.9rem;
  color: #666;
}

.stats-chart {
  text-align: center;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  border-radius: 12px;
}

.stats-chart h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

.progress-chart {
  margin: 0 auto;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 2rem;
  margin-top: 1rem;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: #666;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.recent-activity {
  padding-top: 1.5rem;
  border-top: 1px solid #f0f0f0;
}

.recent-activity h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

/* 对话框样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .todos-view .el-col {
    width: 100%;
    margin-bottom: 1rem;
  }
  
  .todos-filters {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .summary-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .summary-actions {
    justify-content: center;
  }
  
  .chart-legend {
    flex-direction: column;
    gap: 0.5rem;
  }
}

@media (max-width: 768px) {
  .todos-view {
    padding: 0.5rem;
  }
  
  .todo-content {
    flex-direction: column;
  }
  
  .todo-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .todo-actions {
    margin-top: 0.5rem;
  }
  
  .todo-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}
</style>
