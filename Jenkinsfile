pipeline {
    agent any

    tools {
        // These names must match the names configured in:
        // Jenkins -> Manage Jenkins -> Tools -> JDK installations / Maven installations
        jdk 'JDK17'
        maven 'Maven3'
    }

    environment {
        // Adjust to the module that produces the runnable jar
        APP_MODULE = 'api-module'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        skipDefaultCheckout(false)
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build (compile all modules)') {
            steps {
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Unit Tests') {
            steps {
                sh 'mvn -B -ntp test'
            }
            post {
                always {
                    junit testResults: '**/target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Package Jar') {
            steps {
                // -DskipTests because tests already ran in the previous stage
                sh 'mvn -B -ntp clean package -DskipTests'
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: "${APP_MODULE}/target/*.jar", fingerprint: true
            }
        }
    }

    post {
        success {
            echo "Build succeeded. Executable jar is in ${APP_MODULE}/target/"
        }
        failure {
            echo 'Build failed. Check the stage logs above.'
        }
        always {
            cleanWs()
        }
    }
}
