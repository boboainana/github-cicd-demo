<template>
  <div class="home-view">
    <el-row :gutter="20" class="welcome-section">
      <el-col :span="24">
        <el-card class="welcome-card">
          <template #header>
            <div class="card-header">
              <h2>🚀 Welcome to GitHub CICD Demo</h2>
            </div>
          </template>
          
          <div class="welcome-content">
            <p class="welcome-text">
              This is a full-stack Todo application demonstrating a complete CI/CD pipeline with:
            </p>
            
            <el-row :gutter="20" class="features">
              <el-col :xs="24" :sm="12" :md="8" v-for="feature in features" :key="feature.title">
                <div class="feature-card">
                  <div class="feature-icon" :style="{ color: feature.color }">
                    <i :class="feature.icon"></i>
                  </div>
                  <h3 class="feature-title">{{ feature.title }}</h3>
                  <p class="feature-description">{{ feature.description }}</p>
                </div>
              </el-col>
            </el-row>
            
            <div class="quick-stats">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="8" v-for="stat in stats" :key="stat.label">
                  <div class="stat-card">
                    <div class="stat-value">{{ stat.value }}</div>
                    <div class="stat-label">{{ stat.label }}</div>
                  </div>
                </el-col>
              </el-row>
            </div>
            
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="$router.push('/todos')">
                <i class="el-icon-s-order"></i> Go to Todos
              </el-button>
              <el-button type="success" size="large" @click="checkHealth">
                <i class="el-icon-s-platform"></i> Check System Health
              </el-button>
              <el-button type="info" size="large" @click="openAPIDocs">
                <i class="el-icon-document"></i> View API Docs
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="system-info">
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <h3>📊 System Information</h3>
            </div>
          </template>
          <div v-if="systemInfo" class="info-content">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="Application">{{ systemInfo.name }}</el-descriptions-item>
              <el-descriptions-item label="Version">{{ systemInfo.version }}</el-descriptions-item>
              <el-descriptions-item label="Java Version">{{ systemInfo.java }}</el-descriptions-item>
              <el-descriptions-item label="Last Updated">{{ formatDate(systemInfo.timestamp) }}</el-descriptions-item>
            </el-descriptions>
          </div>
          <div v-else class="loading-info">
            <el-skeleton :rows="4" animated />
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <h3>🔧 Pipeline Status</h3>
            </div>
          </template>
          <div class="pipeline-status">
            <el-steps :active="pipelineStatus.activeStep" finish-status="success" align-center>
              <el-step title="Code Push" :description="pipelineStatus.steps[0]" />
              <el-step title="Build & Test" :description="pipelineStatus.steps[1]" />
              <el-step title="Docker Build" :description="pipelineStatus.steps[2]" />
              <el-step title="Deploy" :description="pipelineStatus.steps[3]" />
            </el-steps>
            
            <div class="pipeline-actions">
              <el-button type="primary" @click="simulatePipeline">
                <i class="el-icon-refresh"></i> Simulate Pipeline Run
              </el-button>
              <el-tag :type="pipelineStatus.status === 'success' ? 'success' : 'warning'" class="status-tag">
                {{ pipelineStatus.status.toUpperCase() }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'HomeView',
  setup() {
    const features = ref([
      {
        title: 'GitHub Integration',
        description: 'Automatic builds triggered by code pushes to GitHub',
        icon: 'el-icon-star',
        color: '#1890ff'
      },
      {
        title: 'Jenkins Pipeline',
        description: 'Multi-stage CI/CD pipeline with automated testing',
        icon: 'el-icon-setting',
        color: '#52c41a'
      },
      {
        title: 'Docker Deployment',
        description: 'Containerized deployment with Docker Compose',
        icon: 'el-icon-ship',
        color: '#722ed1'
      },
      {
        title: 'Spring Boot API',
        description: 'RESTful backend with Swagger documentation',
        icon: 'el-icon-cpu',
        color: '#fa8c16'
      },
      {
        title: 'Vue.js Frontend',
        description: 'Modern frontend with Vue 3 and Element Plus',
        icon: 'el-icon-monitor',
        color: '#f5222d'
      },
      {
        title: 'Automated Testing',
        description: 'Unit tests, integration tests, and code coverage',
        icon: 'el-icon-check',
        color: '#13c2c2'
      }
    ])

    const stats = ref([
      { label: 'Pipeline Runs Today', value: '3' },
      { label: 'Test Coverage', value: '85%' },
      { label: 'Uptime', value: '99.9%' }
    ])

    const systemInfo = ref(null)
    const pipelineStatus = ref({
      activeStep: 3,
      steps: ['Completed', 'Completed', 'Completed', 'Completed'],
      status: 'success'
    })

    const fetchSystemInfo = async () => {
      try {
        const response = await this.$axios.get('/info')
        systemInfo.value = response.data
      } catch (error) {
        console.error('Failed to fetch system info:', error)
      }
    }

    const checkHealth = async () => {
      try {
        const response = await this.$axios.get('/health')
        ElMessage.success('System is healthy!')
      } catch (error) {
        ElMessage.error('System health check failed')
      }
    }

    const openAPIDocs = () => {
      window.open('/api/swagger-ui.html', '_blank')
    }

    const formatDate = (dateString) => {
      return new Date(dateString).toLocaleString()
    }

    const simulatePipeline = () => {
      pipelineStatus.value = {
        activeStep: 0,
        steps: ['Running...', 'Pending', 'Pending', 'Pending'],
        status: 'running'
      }

      // 模拟流水线执行
      const interval = setInterval(() => {
        if (pipelineStatus.value.activeStep < 3) {
          pipelineStatus.value.steps[pipelineStatus.value.activeStep] = 'Completed'
          pipelineStatus.value.activeStep++
          pipelineStatus.value.steps[pipelineStatus.value.activeStep] = 'Running...'
        } else {
          pipelineStatus.value.steps[3] = 'Completed'
          pipelineStatus.value.status = 'success'
          clearInterval(interval)
          ElMessage.success('Pipeline simulation completed successfully!')
        }
      }, 1000)
    }

    onMounted(() => {
      fetchSystemInfo()
    })

    return {
      features,
      stats,
      systemInfo,
      pipelineStatus,
      checkHealth,
      openAPIDocs,
      formatDate,
      simulatePipeline
    }
  }
}
</script>

<style scoped>
.home-view {
  padding: 1rem;
}

.welcome-section {
  margin-bottom: 2rem;
}

.welcome-card {
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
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

.card-header h3 {
  margin: 0;
  color: #333;
}

.welcome-content {
  padding: 1rem 0;
}

.welcome-text {
  font-size: 1.1rem;
  color: #666;
  margin-bottom: 2rem;
  line-height: 1.6;
}

.features {
  margin-bottom: 2rem;
}

.feature-card {
  text-align: center;
  padding: 1.5rem;
  border-radius: 8px;
  background: #fafafa;
  transition: all 0.3s ease;
  height: 100%;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  background: white;
}

.feature-icon {
  font-size: 2.5rem;
  margin-bottom: 1rem;
}

.feature-title {
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
  color: #333;
}

.feature-description {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.4;
}

.quick-stats {
  margin-bottom: 2rem;
}

.stat-card {
  text-align: center;
  padding: 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.stat-value {
  font-size: 2rem;
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 0.9rem;
  opacity: 0.9;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.system-info {
  margin-top: 2rem;
}

.info-card {
  border-radius: 12px;
  height: 100%;
}

.info-content {
  padding: 1rem 0;
}

.loading-info {
  padding: 1rem 0;
}

.pipeline-status {
  padding: 1rem 0;
}

.pipeline-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #f0f0f0;
}

.status-tag {
  font-size: 1rem;
  padding: 0.5rem 1rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home-view {
    padding: 0.5rem;
  }
  
  .welcome-text {
    font-size: 1rem;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
  
  .system-info .el-col {
    width: 100%;
    margin-bottom: 1rem;
  }
}
</style>
