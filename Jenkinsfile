pipeline {

    agent any

    options {
        timestamps()
        skipDefaultCheckout(true)
        skipStagesAfterUnstable()
    }

    environment {
        APP_NAME          = 'ifs25031-p6-pbo2026-springboot-cashflow'
        MAVEN_OPTS        = '-Xmx2g'
        JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'
        // Cache Maven bersama di volume Jenkins (hindari download ulang / 429)
        MAVEN_LOCAL_REPO  = '/var/jenkins_home/.m2/repository'
    }

    stages {

        stage('Checkout') {
            agent { docker { image 'alpine:3.21'; reuseNode true } }
            steps { checkout scm }
        }

        // Build + test + Jacoco 100% (jacoco:check berjalan di fase verify)
        stage('Build & Test') {
            agent {
                docker {
                    image 'eclipse-temurin:25-jdk'
                    reuseNode true
                    args '-u root -v /var/jenkins_home/.m2:/var/jenkins_home/.m2'
                }
            }
            steps {
                sh '''
                    set -e
                    java -version
                    chmod +x mvnw
                    mkdir -p "$MAVEN_LOCAL_REPO"
                    [ -f .env ] || cp .env.example .env
                    ./mvnw -B clean verify -Pproduction -Dmaven.repo.local="$MAVEN_LOCAL_REPO"
                    ls -lh target/*.jar || true
                '''
            }
            post {
                always {
                    junit(allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml')
                    archiveArtifacts(artifacts: 'target/site/jacoco/**', allowEmptyArchive: true)
                }
            }
        }

        stage('Trivy Scan') {
            agent {
                docker {
                    image 'aquasec/trivy:0.76.1'
                    reuseNode true
                    args '--entrypoint="" -e HOME=/tmp -e XDG_CACHE_HOME=/tmp/.cache -v /var/jenkins_home/.m2:/var/jenkins_home/.m2'
                }
            }
            steps {
                sh '''
                    set -e
                    mkdir -p .trivy-cache /tmp/.m2
                    ln -sfn "$MAVEN_LOCAL_REPO" /tmp/.m2/repository
                    trivy fs \
                        --cache-dir .trivy-cache \
                        --scanners vuln \
                        --severity HIGH,CRITICAL \
                        --offline-scan \
                        --skip-dirs target --skip-dirs .mvn \
                        --skip-dirs node_modules --skip-dirs .trivy-cache \
                        --format table \
                        --exit-code 0 \
                        .
                '''
            }
        }

        stage('Package') {
            agent {
                docker {
                    image 'eclipse-temurin:25-jdk'
                    reuseNode true
                    args '-u root -v /var/jenkins_home/.m2:/var/jenkins_home/.m2'
                }
            }
            steps {
                sh '''
                    set -e
                    ./mvnw -B clean package -Pproduction -DskipTests -Dmaven.repo.local="$MAVEN_LOCAL_REPO"
                    JAR="$(ls -1 target/*.jar | grep -v '\\.original$' | head -n 1)"
                    [ -f "$JAR" ] || { echo "JAR tidak ditemukan"; exit 1; }
                    cp "$JAR" app.jar
                    ls -lh app.jar
                '''
            }
        }

        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'app.jar', fingerprint: true, allowEmptyArchive: false
            }
        }

        stage('Deploy') {
            when { branch 'main' }
            steps {
                echo "Deploy ${APP_NAME}: isi sesuai server/cloud Anda (URL_REDEPLOY, DEPLOY_TOKEN, WEBSITE_ID)."
            }
        }
    }
}