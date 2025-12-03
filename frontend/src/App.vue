<template>
  <div id="app">
    <div class="app-container">
      <header class="app-header">
        <div class="header-content">
          <h1 class="app-title">
            <i class="el-icon-s-promotion"></i>
            GitHub CICD Todo App
          </h1>
          <div class="header-info">
            <span class="version">v{{ version }}</span>
            <span class="build-info" v-if="buildInfo">
              Build #{{ buildInfo.buildNumber }} • {{ buildInfo.buildTime }}
            </span>
          </div>
        </div>
        <nav class="app-nav">
          <router-link to="/" class="nav-link">
            <i class="el-icon-s-home"></i> Home
          </router-link>
          <router-link to="/todos" class="nav-link">
            <i class="el-icon-s-order"></i> Todos
          </router-link>
          <router-link to="/about" class="nav-link">
            <i class="el-icon-info"></i> About
          </router-link>
        </nav>
      </header>

      <main class="app-main">
        <router-view />
      </main>

      <footer class="app-footer">
        <div class="footer-content">
          <p class="footer-text">
            <strong>GitHub CICD Pipeline Demo</strong> • 
            Spring Boot + Vue.js + Jenkins + Docker
          </p>
          <div class="footer-links">
            <a href="/api/health" target="_blank" class="footer-link">Health</a>
            <a href="/api/info" target="_blank" class="footer-link">API Info</a>
            <a href="/api/swagger-ui.html" target="_blank" class="footer-link">API Docs</a>
            <a href="/h2-console" target="_blank" class="footer-link">H2 Console</a>
          </div>
          <p class="footer-copyright">
            © 2024 GitHub CICD Pipeline • 
            <span class="status" :class="statusClass">{{ systemStatus }}</span>
          </p>
        </div>
      </footer>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
  name: 'App',
  setup() {
    const version = ref('1.0.0')
    const buildInfo = ref(null)
    const systemStatus = ref('Checking...')
    const statusClass = ref('status-checking')

    const checkHealth = async () => {
      try {
        const response = await this.$axios.get('/health')
        if (response.data && response.data.status === 'UP') {
          systemStatus.value = 'System Healthy'
          statusClass.value = 'status-healthy'
        }
      } catch (error) {
        systemStatus.value = 'System Unavailable'
        statusClass.value = 'status-unhealthy'
      }
    }

    const fetchBuildInfo = async () => {
      try {
        const response = await this.$axios.get('/info')
        if (response.data) {
          buildInfo.value = {
            buildNumber: process.env.VUE_APP_BUILD_NUMBER || 'DEV',
            buildTime: response.data.timestamp || new Date().toISOString()
          }
          version.value = response.data.version || '1.0.0'
        }
      } catch (error) {
        console.error('Failed to fetch build info:', error)
      }
    }

    onMounted(() => {
      checkHealth()
      fetchBuildInfo()
      // 每30秒检查一次健康状态
      setInterval(checkHealth, 30000)
    })

    return {
      version,
      buildInfo,
      systemStatus,
      statusClass
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 1.5rem 2rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.app-title {
  font-size: 1.8rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.header-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
}

.version {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.25rem 0.75rem;
  border-radius: 1rem;
  font-size: 0.875rem;
}

.build-info {
  font-size: 0.75rem;
  opacity: 0.8;
}

.app-nav {
  display: flex;
  gap: 1.5rem;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.2);
}

.nav-link.router-link-exact-active {
  background: rgba(255, 255, 255, 0.3);
  font-weight: bold;
}

.app-main {
  flex: 1;
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.app-footer {
  background: #2c3e50;
  color: white;
  padding: 1.5rem 2rem;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.footer-text {
  margin-bottom: 1rem;
  opacity: 0.9;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 2rem;
  margin-bottom: 1rem;
}

.footer-link {
  color: #667eea;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-link:hover {
  color: #764ba2;
  text-decoration: underline;
}

.footer-copyright {
  font-size: 0.875rem;
  opacity: 0.7;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0.5rem;
}

.status {
  padding: 0.25rem 0.75rem;
  border-radius: 1rem;
  font-size: 0.75rem;
  font-weight: bold;
}

.status-checking {
  background: #fbbf24;
}

.status-healthy {
  background: #10b981;
}

.status-unhealthy {
  background: #ef4444;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .header-info {
    align-items: flex-start;
  }

  .app-nav {
    flex-wrap: wrap;
  }

  .app-main {
    padding: 1rem;
  }

  .footer-links {
    flex-direction: column;
    gap: 0.5rem;
  }
}
</style>
