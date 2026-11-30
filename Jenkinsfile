pipeline {
    agent any
    tools { jdk 'jdk-25' }
    environment {
        APP_NAME = 'username-p6-pbo2026-springboot-cashflow'
    }
    stages {
        stage('Build & Test') {
            steps { sh './mvnw -B clean verify' }
        }
        stage('Jacoco 100%') {
            steps {
                // Aturan coverage 100% sudah dicek di fase verify (jacoco:check)
                jacoco execPattern: 'target/jacoco.exec'
            }
        }
        stage('Trivy Scan') {
            steps { sh 'trivy fs --exit-code 0 --severity HIGH,CRITICAL .' }
        }
        stage('Package') {
            steps { sh './mvnw -B clean package -Pproduction -DskipTests' }
        }
        stage('Publish') {
            steps { archiveArtifacts artifacts: 'target/*.jar', fingerprint: true }
        }
        stage('Deploy') {
            when { branch 'main' }
            steps { echo "Deploy ${APP_NAME}: sesuaikan dengan server/cloud Anda" }
        }
    }
}
