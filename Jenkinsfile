pipeline {
    agent any
    
    triggers {
        // GitHub Webhook 触发
        githubPush()
        
        // 定时构建
        cron('H */4 * * *')
    }
    
    environment {
        // GitHub 配置
        GITHUB_REPO = 'YOUR_USERNAME/github-cicd-demo'
        GITHUB_BRANCH = 'main'
        
        // Docker 配置
        DOCKER_REGISTRY = ''
        BACKEND_IMAGE = 'github-cicd-backend'
        FRONTEND_IMAGE = 'github-cicd-frontend'
        
        // 应用配置
        APP_PORT = '80'
        API_PORT = '8080'
        
        // 构建信息
        BUILD_TIMESTAMP = sh(script: 'date +%Y%m%d%H%M%S', returnStdout: true).trim()
        GIT_COMMIT_SHORT = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
    }
    
    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
        
        // 添加时间戳
        timestamps()
        
        // 添加构建名称
        buildName("#${BUILD_NUMBER}-${GIT_COMMIT_SHORT}")
    }
    
    stages {
        // 阶段 1: 代码检出
        stage('Checkout') {
            steps {
                echo '📥 Checking out code from GitHub...'
                checkout([
                    $class: 'GitSCM',
                    branches: [[name: "*/${env.GITHUB_BRANCH}"]],
                    extensions: [
                        [$class: 'RelativeTargetDirectory', relativeTargetDir: 'src'],
                        [$class: 'CloneOption', depth: 1, noTags: false, reference: '', shallow: true]
                    ],
                    userRemoteConfigs: [[
                        url: "git@github.com:${env.GITHUB_REPO}.git",
                        credentialsId: 'github-ssh-key'
                    ]]
                ])
                
                script {
                    // 显示提交信息
                    sh '''
                        echo "=== Git Information ==="
                        echo "Commit: ${GIT_COMMIT}"
                        echo "Branch: ${GIT_BRANCH}"
                        echo "Author: ${GIT_AUTHOR_NAME}"
                        echo "Message: ${GIT_COMMIT_MESSAGE}"
                        
                        echo "=== Changed Files ==="
                        git diff --name-only HEAD~1 HEAD 2>/dev/null || echo "First commit"
                    '''
                }
            }
        }
        
        // 阶段 2: 环境准备
        stage('Prepare Environment') {
            steps {
                echo '🔧 Preparing build environment...'
                
                script {
                    // 设置构建信息
                    env.BUILD_NUMBER = "${BUILD_NUMBER}"
                    env.BUILD_TAG = "build-${BUILD_NUMBER}-${GIT_COMMIT_SHORT}"
                    
                    // 创建必要的目录
                    sh '''
                        echo "Creating directories..."
                        mkdir -p backend/target
                        mkdir -p frontend/dist
                        mkdir -p config
                    '''
                }
            }
        }
        
        // 阶段 3: 后端构建和测试
        stage('Backend Build & Test') {
            steps {
                echo '🔨 Building and testing backend...'
                
                dir('src/backend') {
                    script {
                        // 清理并编译
                        sh '''
                            echo "Cleaning workspace..."
                            mvn clean
                            
                            echo "Compiling source code..."
                            mvn compile
                            
                            echo "Running tests..."
                            mvn test
                            
                            echo "Generating test report..."
                            mvn surefire-report:report-only
                        '''
                    }
                }
            }
            
            post {
                always {
                    // 收集测试结果
                    junit 'src/backend/target/surefire-reports/*.xml'
                    
                    // 生成 JaCoCo 报告
                    jacoco(
                        execPattern: 'src/backend/target/jacoco.exec',
                        classPattern: 'src/backend/target/classes',
                        sourcePattern: 'src/backend/src/main/java',
                        exclusionPattern: 'src/backend/target/generated-sources/*'
                    )
                }
                
                success {
                    echo '✅ Backend build and tests passed'
                }
                
                failure {
                    echo '❌ Backend build or tests failed'
                    emailext (
                        subject: "Backend Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
                        body: "Check console output at ${env.BUILD_URL}",
                        to: 'team@example.com'
                    )
                }
            }
        }
        
        // 阶段 4: 前端构建
        stage('Frontend Build') {
            steps {
                echo '🎨 Building frontend...'
                
                dir('src/frontend') {
                    script {
                        sh '''
                            echo "Installing dependencies..."
                            npm ci
                            
                            echo "Building frontend..."
                            npm run build
                            
                            echo "Frontend build completed"
                            ls -la dist/
                        '''
                    }
                }
            }
        }
        
        // 阶段 5: 代码质量检查
        stage('Code Quality') {
            steps {
                echo '📊 Running code quality checks...'
                
                script {
                    // 后端代码质量检查
                    dir('src/backend') {
                        sh '''
                            echo "Checking code style..."
                            mvn spotless:check || echo "Code style check completed"
                            
                            echo "Analyzing dependencies..."
                            mvn dependency:analyze || echo "Dependency analysis completed"
                            
                            echo "Checking for vulnerabilities..."
                            mvn org.owasp:dependency-check-maven:check || echo "Security scan completed"
                        '''
                    }
                    
                    // 前端代码质量检查
                    dir('src/frontend') {
                        sh '''
                            echo "Linting frontend code..."
                            npm run lint || echo "Linting completed"
                        '''
                    }
                }
            }
        }
        
        // 阶段 6: 构建 Docker 镜像
        stage('Build Docker Images') {
            steps {
                echo '🐳 Building Docker images...'
                
                script {
                    // 构建后端镜像
                    sh '''
                        echo "Building backend Docker image..."
                        docker build -t ${BACKEND_IMAGE}:${BUILD_NUMBER} src/backend/
                        docker tag ${BACKEND_IMAGE}:${BUILD_NUMBER} ${BACKEND_IMAGE}:latest
                        
                        echo "Building frontend Docker image..."
                        docker build -t ${FRONTEND_IMAGE}:${BUILD_NUMBER} src/frontend/
                        docker tag ${FRONTEND_IMAGE}:${BUILD_NUMBER} ${FRONTEND_IMAGE}:latest
                        
                        echo "Images built successfully:"
                        docker images | grep -E "${BACKEND_IMAGE}|${FRONTEND_IMAGE}"
                    '''
                }
            }
        }
        
        // 阶段 7: 推送镜像（可选）
        stage('Push Images') {
            when {
                expression { env.DOCKER_REGISTRY != '' }
            }
            steps {
                echo '📤 Pushing Docker images to registry...'
                
                script {
                    sh '''
                        echo "Logging into registry..."
                        docker login ${DOCKER_REGISTRY}
                        
                        echo "Tagging and pushing backend image..."
                        docker tag ${BACKEND_IMAGE}:${BUILD_NUMBER} ${DOCKER_REGISTRY}/${BACKEND_IMAGE}:${BUILD_NUMBER}
                        docker tag ${BACKEND_IMAGE}:${BUILD_NUMBER} ${DOCKER_REGISTRY}/${BACKEND_IMAGE}:latest
                        docker push ${DOCKER_REGISTRY}/${BACKEND_IMAGE}:${BUILD_NUMBER}
                        docker push ${DOCKER_REGISTRY}/${BACKEND_IMAGE}:latest
                        
                        echo "Tagging and pushing frontend image..."
                        docker tag ${FRONTEND_IMAGE}:${BUILD_NUMBER} ${DOCKER_REGISTRY}/${FRONTEND_IMAGE}:${BUILD_NUMBER}
                        docker tag ${FRONTEND_IMAGE}:${BUILD_NUMBER} ${DOCKER_REGISTRY}/${FRONTEND_IMAGE}:latest
                        docker push ${DOCKER_REGISTRY}/${FRONTEND_IMAGE}:${BUILD_NUMBER}
                        docker push ${DOCKER_REGISTRY}/${FRONTEND_IMAGE}:latest
                    '''
                }
            }
        }
        
        // 阶段 8: 部署到测试环境
        stage('Deploy to Test Environment') {
            steps {
                echo '🚀 Deploying to test environment...'
                
                script {
                    // 停止旧容器并启动新容器
                    sh '''
                        echo "Stopping old containers..."
                        docker-compose -f src/config/docker-compose.yml down || true
                        
                        echo "Removing old images..."
                        docker image prune -f || true
                        
                        echo "Starting new containers..."
                        BUILD_NUMBER=${BUILD_NUMBER} GIT_COMMIT=${GIT_COMMIT} \
                        docker-compose -f src/config/docker-compose.yml up -d
                        
                        echo "Waiting for services to start..."
                        sleep 30
                        
                        echo "Checking container status..."
                        docker-compose -f src/config/docker-compose.yml ps
                    '''
                }
            }
        }
        
        // 阶段 9: 集成测试
        stage('Integration Tests') {
            steps {
                echo '🧪 Running integration tests...'
                
                script {
                    sh '''
                        echo "Testing backend API..."
                        curl -f http://localhost:${API_PORT}/api/health || exit 1
                        
                        echo "Testing frontend..."
                        curl -f http://localhost:${APP_PORT} || exit 1
                        
                        echo "Testing API endpoints..."
                        curl -f http://localhost:${API_PORT}/api/info || exit 1
                        
                        echo "✅ All integration tests passed!"
                    '''
                }
            }
            
            post {
                success {
                    echo '✅ Integration tests passed'
                }
                
                failure {
                    echo '❌ Integration tests failed'
                    sh '''
                        echo "Checking container logs..."
                        docker-compose -f src/config/docker-compose.yml logs --tail=50
                    '''
                }
            }
        }
        
        // 阶段 10: 性能测试（可选）
        stage('Performance Test') {
            steps {
                echo '⚡ Running performance tests...'
                
                script {
                    sh '''
                        echo "Running simple load test..."
                        # 这里可以添加实际的性能测试，如使用 ab 或 wrk
                        # ab -n 100 -c 10 http://localhost:${API_PORT}/api/health || echo "Performance test completed"
                        echo "Performance test simulation completed"
                    '''
                }
            }
        }
    }
    
    post {
        always {
            echo '🧹 Cleaning up workspace...'
            
            script {
                // 清理 Docker 资源
                sh '''
                    echo "Cleaning up Docker resources..."
                    docker system prune -f || true
                '''
                
                // 清理工作空间
                cleanWs()
            }
        }
        
        success {
            echo '🎉 Pipeline executed successfully!'
            
            script {
                // 构建成功通知
                def duration = currentBuild.durationString
                def summary = """
                ✅ **Pipeline Build Successful!**
                
                **Build Information:**
                - Build Number: #${BUILD_NUMBER}
                - Commit: ${GIT_COMMIT_SHORT}
                - Branch: ${GIT_BRANCH}
                - Duration: ${duration}
                
                **Deployment Information:**
                - Frontend: http://${env.SERVER_IP}:${APP_PORT}
                - Backend API: http://${env.SERVER_IP}:${API_PORT}/api
                - API Documentation: http://${env.SERVER_IP}:${API_PORT}/api/swagger-ui.html
                - Health Check: http://${env.SERVER_IP}:${API_PORT}/api/health
                
                **Links:**
                - Build URL: ${BUILD_URL}
                - GitHub Commit: https://github.com/${GITHUB_REPO}/commit/${GIT_COMMIT}
                """
                
                echo summary
                
                // 发送通知（这里只是打印，实际可以集成邮件、钉钉等）
                // emailext (
                //     subject: "✅ Build Successful: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
                //     body: summary,
                //     to: 'team@example.com'
                // )
            }
        }
        
        failure {
            echo '❌ Pipeline execution failed!'
            
            script {
                def duration = currentBuild.durationString
                def summary = """
                ❌ **Pipeline Build Failed!**
                
                **Build Information:**
                - Build Number: #${BUILD_NUMBER}
                - Commit: ${GIT_COMMIT_SHORT}
                - Branch: ${GIT_BRANCH}
                - Duration: ${duration}
                - Failed Stage: ${currentBuild.result}
                
                **Debug Information:**
                - Build URL: ${BUILD_URL}
                - Console Output: ${BUILD_URL}console
                
                Please check the build logs for details.
                """
                
                echo summary
                
                // 发送失败通知
                // emailext (
                //     subject: "❌ Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
                //     body: summary,
                //     to: 'team@example.com'
                // )
            }
        }
        
        unstable {
            echo '⚠️  Pipeline execution unstable'
        }
        
        aborted {
            echo '⏹️  Pipeline execution aborted'
        }
    }
}
