pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'clothing-store'
        DOCKER_TAG = "v${env.BUILD_NUMBER}"
        REGISTRY = 'your-docker-registry' // e.g., docker.io/username
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build & Test') {
            steps {
                sh './mvnw clean package'
            }
        }
        
        stage('Build Docker Image') {
            steps {
                script {
                    dockerImage = docker.build("${REGISTRY}/${DOCKER_IMAGE}:${DOCKER_TAG}")
                }
            }
        }
        
        stage('Push Docker Image') {
            steps {
                script {
                    // docker.withRegistry('https://registry.hub.docker.com', 'docker-credentials-id') {
                    //     dockerImage.push()
                    //     dockerImage.push('latest')
                    // }
                    echo "Mock push: ${REGISTRY}/${DOCKER_IMAGE}:${DOCKER_TAG}"
                }
            }
        }
        
        stage('Deploy to Kubernetes') {
            steps {
                script {
                    // Update image in deployment
                    // sh "sed -i 's|image: clothing-store:latest|image: ${REGISTRY}/${DOCKER_IMAGE}:${DOCKER_TAG}|g' k8s/deployment.yaml"
                    // sh 'kubectl apply -f k8s/'
                    echo "Mock deployment to k8s"
                }
            }
        }
    }
    
    post {
        always {
            junit 'target/surefire-reports/*.xml'
            cleanWs()
        }
    }
}
