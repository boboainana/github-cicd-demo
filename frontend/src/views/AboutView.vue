<template>
  <div class="about-view">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="about-card">
          <template #header>
            <div class="card-header">
              <h2>📖 About GitHub CICD Pipeline</h2>
            </div>
          </template>
          
          <div class="about-content">
            <div class="project-description">
              <h3>Project Overview</h3>
              <p>
                This is a comprehensive demonstration of a modern CI/CD (Continuous Integration and Continuous Deployment) pipeline 
                for a full-stack web application. The project showcases how to automate the entire software delivery process from 
                code commit to production deployment.
              </p>
              
              <el-row :gutter="20" class="architecture-section">
                <el-col :span="12">
                  <div class="architecture-diagram">
                    <h4>Architecture Diagram</h4>
                    <div class="diagram-container">
                      <div class="diagram-step">
                        <div class="step-icon">
                          <i class="el-icon-star"></i>
                        </div>
                        <div class="step-content">
                          <h5>GitHub Repository</h5>
                          <p>Source code management with version control</p>
                        </div>
                      </div>
                      
                      <div class="diagram-arrow">
                        <i class="el-icon-right"></i>
                      </div>
                      
                      <div class="diagram-step">
                        <div class="step-icon">
                          <i class="el-icon-setting"></i>
                        </div>
                        <div class="step-content">
                          <h5>Jenkins Pipeline</h5>
                          <p>Automated build, test, and deployment pipeline</p>
                        </div>
                      </div>
                      
                      <div class="diagram-arrow">
                        <i class="el-icon-right"></i>
                      </div>
                      
                      <div class="diagram-step">
                        <div class="step-icon">
                          <i class="el-icon-ship"></i>
                        </div>
                        <div class="step-content">
                          <h5>Docker Containers</h5>
                          <p>Containerized application deployment</p>
                        </div>
                      </div>
                      
                      <div class="diagram-arrow">
                        <i class="el-icon-right"></i>
                      </div>
                      
                      <div class="diagram-step">
                        <div class="step-icon">
                          <i class="el-icon-monitor"></i>
                        </div>
                        <div class="step-content">
                          <h5>Production Server</h5>
                          <p>Live application deployment</p>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-col>
                
                <el-col :span="12">
                  <div class="tech-stack">
                    <h4>Technology Stack</h4>
                    <el-timeline>
                      <el-timeline-item
                        v-for="tech in techStack"
                        :key="tech.name"
                        :timestamp="tech.category"
                        :color="tech.color"
                        placement="top"
                      >
                        <template #dot>
                          <i :class="tech.icon" style="font-size: 16px;"></i>
                        </template>
                        <div class="tech-item">
                          <h5>{{ tech.name }}</h5>
                          <p>{{ tech.description }}</p>
                        </div>
                      </el-timeline-item>
                    </el-timeline>
                  </div>
                </el-col>
              </el-row>
              
              <div class="pipeline-details">
                <h3>Pipeline Stages</h3>
                <el-steps :active="pipelineStages.length" direction="vertical">
                  <el-step
                    v-for="stage in pipelineStages"
                    :key="stage.title"
                    :title="stage.title"
                    :description="stage.description"
                  >
                    <template #icon>
                      <i :class="stage.icon"></i>
                    </template>
                  </el-step>
                </el-steps>
              </div>
              
              <div class="features-section">
                <h3>Key Features</h3>
                <el-row :gutter="20">
                  <el-col :span="8" v-for="feature in features" :key="feature.title">
                    <el-card class="feature-card">
                      <template #header>
                        <div class="feature-header">
                          <i :class="feature.icon" :style="{ color: feature.color }"></i>
                          <h4>{{ feature.title }}</h4>
                        </div>
                      </template>
                      <p>{{ feature.description }}</p>
                      <div class="feature-benefits">
                        <el-tag
                          v-for="benefit in feature.benefits"
                          :key="benefit"
                          size="small"
                          class="benefit-tag"
                        >
                          {{ benefit }}
                        </el-tag>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
              
              <div class="deployment-info">
                <h3>Deployment Information</h3>
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="Environment">Production</el-descriptions-item>
                  <el-descriptions-item label="Deployment Method">Docker Compose</el-descriptions-item>
                  <el-descriptions-item label="Build Trigger">GitHub Webhook</el-descriptions-item>
                  <el-descriptions-item label="Auto Deploy">Enabled</el-descriptions-item>
                  <el-descriptions-item label="Rollback Strategy">Blue-Green Deployment</el-descriptions-item>
                  <el-descriptions-item label="Monitoring">Prometheus + Grafana</el-descriptions-item>
                </el-descriptions>
              </div>
              
              <div class="quick-links">
                <h3>Quick Links</h3>
                <div class="links-container">
                  <el-button
                    v-for="link in quickLinks"
                    :key="link.label"
                    :type="link.type"
                    :icon="link.icon"
                    @click="handleLinkClick(link)"
                    class="link-button"
                  >
                    {{ link.label }}
                  </el-button>
                </div>
              </div>
              
              <div class="system-status">
                <h3>System Status</h3>
                <el-alert
                  :title="systemStatus.title"
                  :type="systemStatus.type"
                  :description="systemStatus.description"
                  :closable="false"
                  show-icon
                />
                
                <div class="status-grid">
                  <el-statistic
                    v-for="stat in systemStats"
                    :key="stat.label"
                    :title="stat.label"
                    :value="stat.value"
                    :precision="stat.precision"
                    :suffix="stat.suffix"
                    :value-style="{ color: stat.color }"
                    class="status-item"
                  />
                </div>
              </div>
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
  name: 'AboutView',
  setup() {
    const techStack = ref([
      {
        name: 'Spring Boot 2.7',
        description: 'Java backend framework for building RESTful APIs',
        icon: 'el-icon-cpu',
        category: 'Backend',
        color: '#6DB33F'
      },
      {
        name: 'Vue.js 3',
        description: 'Progressive JavaScript framework for building user interfaces',
        icon: 'el-icon-monitor',
        category: 'Frontend',
        color: '#42B883'
      },
      {
        name: 'Jenkins',
        description: 'Automation server for CI/CD pipelines',
        icon: 'el-icon-setting',
        category: 'DevOps',
        color: '#D24939'
      },
      {
        name: 'Docker',
        description: 'Containerization platform for consistent deployments',
        icon: 'el-icon-ship',
        category: 'Containerization',
        color: '#2496ED'
      },
      {
        name: 'GitHub',
        description: 'Version control and collaboration platform',
        icon: 'el-icon-star',
        category: 'Version Control',
        color: '#181717'
      },
      {
        name: 'Element Plus',
        description: 'Vue 3 based component library',
        icon: 'el-icon-element-plus',
        category: 'UI Framework',
        color: '#409EFF'
      }
    ])

    const pipelineStages = ref([
      {
        title: 'Code Commit',
        description: 'Developer pushes code to GitHub repository',
        icon: 'el-icon-upload'
      },
      {
        title: 'Webhook Trigger',
        description: 'GitHub webhook notifies Jenkins about the new commit',
        icon: 'el-icon-connection'
      },
      {
        title: 'Build & Test',
        description: 'Jenkins builds the application and runs all tests',
        icon: 'el-icon-cpu'
      },
      {
        title: 'Docker Build',
        description: 'Create Docker images for backend and frontend',
        icon: 'el-icon-ship'
      },
      {
        title: 'Deployment',
        description: 'Deploy containers to production server',
        icon: 'el-icon-cloudy'
      },
      {
        title: 'Verification',
        description: 'Run integration tests and health checks',
        icon: 'el-icon-check'
      }
    ])

    const features = ref([
      {
        title: 'Automated Testing',
        description: 'Comprehensive test suite including unit, integration, and end-to-end tests',
        icon: 'el-icon-check',
        color: '#52c41a',
        benefits: ['Code Quality', 'Early Bug Detection', 'Regression Prevention']
      },
      {
        title: 'Containerized Deployment',
        description: 'Consistent environments from development to production using Docker',
        icon: 'el-icon-ship',
        color: '#1890ff',
        benefits: ['Environment Consistency', 'Easy Scaling', 'Isolated Dependencies']
      },
      {
        title: 'GitHub Integration',
        description: 'Seamless integration with GitHub for version control and collaboration',
        icon: 'el-icon-star',
        color: '#722ed1',
        benefits: ['Version Control', 'Collaboration', 'Code Review']
      },
      {
        title: 'CI/CD Pipeline',
        description: 'Automated pipeline for building, testing, and deploying applications',
        icon: 'el-icon-setting',
        color: '#fa8c16',
        benefits: ['Faster Releases', 'Reduced Manual Work', 'Consistent Process']
      },
      {
        title: 'Monitoring & Logging',
        description: 'Comprehensive monitoring and logging for production environments',
        icon: 'el-icon-monitor',
        color: '#13c2c2',
        benefits: ['Real-time Insights', 'Performance Monitoring', 'Issue Debugging']
      },
      {
        title: 'Rollback Capability',
        description: 'Ability to quickly rollback to previous versions if issues arise',
        icon: 'el-icon-refresh-left',
        color: '#f5222d',
        benefits: ['Risk Mitigation', 'Quick Recovery', 'Service Continuity']
      }
    ])

    const quickLinks = ref([
      {
        label: 'API Documentation',
        icon: 'el-icon-document',
        type: 'primary',
        action: 'api-docs'
      },
      {
        label: 'Health Check',
        icon: 'el-icon-s-platform',
        type: 'success',
        action: 'health-check'
      },
      {
        label: 'GitHub Repository',
        icon: 'el-icon-star',
        type: 'warning',
        action: 'github-repo'
      },
      {
        label: 'Jenkins Dashboard',
        icon: 'el-icon-setting',
        type: 'info',
        action: 'jenkins'
      },
      {
        label: 'Docker Hub',
        icon: 'el-icon-ship',
        type: 'danger',
        action: 'docker-hub'
      }
    ])

    const systemStatus = ref({
      title: 'System Operational',
      description: 'All services are running normally. Last deployment was successful.',
      type: 'success'
    })

    const systemStats = ref([
      {
        label: 'Uptime',
        value: 99.9,
        precision: 1,
        suffix: '%',
        color: '#52c41a'
      },
      {
        label: 'Response Time',
        value: 125,
        precision: 0,
        suffix: 'ms',
        color: '#1890ff'
      },
      {
        label: 'Active Users',
        value: 42,
        precision: 0,
        color: '#722ed1'
      },
      {
        label: 'Daily Deployments',
        value: 3,
        precision: 0,
        color: '#fa8c16'
      }
    ])

    const handleLinkClick = (link) => {
      switch (link.action) {
        case 'api-docs':
          window.open('/api/swagger-ui.html', '_blank')
          break
        case 'health-check':
          window.open('/api/health', '_blank')
          break
        case 'github-repo':
          window.open('https://github.com', '_blank')
          break
        case 'jenkins':
          window.open('/jenkins', '_blank')
          break
        case 'docker-hub':
          window.open('https://hub.docker.com', '_blank')
          break
        default:
          ElMessage.info('Link not configured')
      }
    }

    const checkSystemHealth = async () => {
      try {
        const response = await this.$axios.get('/health')
        if (response.data && response.data.status === 'UP') {
          systemStatus.value = {
            title: 'System Operational',
            description: 'All services are running normally. Last deployment was successful.',
            type: 'success'
          }
        }
      } catch (error) {
        systemStatus.value = {
          title: 'System Degraded',
          description: 'Some services may be experiencing issues. Please check the logs.',
          type: 'warning'
        }
      }
    }

    onMounted(() => {
      checkSystemHealth()
    })

    return {
      techStack,
      pipelineStages,
      features,
      quickLinks,
      systemStatus,
      systemStats,
      handleLinkClick
    }
  }
}
</script>

<style scoped>
.about-view {
  padding: 1rem;
}

.about-card {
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

.about-content {
  padding: 1rem 0;
}

.project-description h3 {
  margin-bottom: 1rem;
  color: #333;
}

.project-description p {
  line-height: 1.6;
  color: #666;
  margin-bottom: 2rem;
}

.architecture-section {
  margin-bottom: 2rem;
}

.architecture-diagram,
.tech-stack {
  background: #fafafa;
  padding: 1.5rem;
  border-radius: 8px;
  height: 100%;
}

.architecture-diagram h4,
.tech-stack h4 {
  margin: 0 0 1.5rem 0;
  color: #333;
}

.diagram-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.diagram-step {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.step-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.step-content h5 {
  margin: 0 0 0.25rem 0;
  color: #333;
}

.step-content p {
  margin: 0;
  color: #666;
  font-size: 0.9rem;
}

.diagram-arrow {
  text-align: center;
  color: #999;
  font-size: 1.5rem;
}

.tech-item h5 {
  margin: 0 0 0.25rem 0;
  color: #333;
}

.tech-item p {
  margin: 0;
  color: #666;
  font-size: 0.9rem;
}

.pipeline-details {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  border-radius: 12px;
}

.pipeline-details h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

.features-section {
  margin-bottom: 2rem;
}

.features-section h3 {
  margin-bottom: 1rem;
  color: #333;
}

.feature-card {
  border-radius: 8px;
  height: 100%;
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.feature-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.feature-header i {
  font-size: 1.5rem;
}

.feature-header h4 {
  margin: 0;
  color: #333;
}

.feature-card p {
  color: #666;
  line-height: 1.5;
  font-size: 0.9rem;
}

.feature-benefits {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 1rem;
}

.benefit-tag {
  border-radius: 4px;
}

.deployment-info {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: #fafafa;
  border-radius: 12px;
}

.deployment-info h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

.quick-links {
  margin-bottom: 2rem;
}

.quick-links h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

.links-container {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.link-button {
  flex: 1;
  min-width: 150px;
}

.system-status {
  padding: 1.5rem;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  border-radius: 12px;
}

.system-status h3 {
  margin: 0 0 1rem 0;
  color: #333;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-top: 1.5rem;
}

.status-item {
  background: white;
  padding: 1rem;
  border-radius: 8px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 响应式设计 */
@media (max-width: 992px) {
  .architecture-section .el-col {
    width: 100%;
    margin-bottom: 1rem;
  }
  
  .features-section .el-col {
    width: 50%;
  }
  
  .links-container {
    justify-content: center;
  }
  
  .link-button {
    min-width: 120px;
  }
}

@media (max-width: 768px) {
  .about-view {
    padding: 0.5rem;
  }
  
  .diagram-step {
    flex-direction: column;
    text-align: center;
  }
  
  .step-content {
    text-align: center;
  }
  
  .features-section .el-col {
    width: 100%;
  }
  
  .links-container {
    flex-direction: column;
  }
  
  .link-button {
    width: 100%;
  }
  
  .status-grid {
    grid-template-columns: 1fr;
  }
}
</style>
