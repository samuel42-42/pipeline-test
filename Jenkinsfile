pipeline {
    agent any
    options {
        disableConcurrentBuilds()
    }
    triggers {
        pollSCM('H/5 * * * *')
    }
    environment {
        BRANCH = "${env.CHANGE_BRANCH ?: env.BRANCH_NAME ?: env.GIT_BRANCH?.split('/').last()}"
    }
    stages {
        stage ('Init') {
            steps {
                script {
                    currentBuild.displayName = "Build nº${env.BUILD_NUMBER}"
                    currentBuild.description = "Realizando los tests de la rama ${BRANCH} desde ${env.NODE_NAME}"
                }
            }
        }
        stage('Testing stage') {
            steps {
                bat './mvnw test'
            }
            post {
                success {
                    echo 'Éxito en el testing stage'
                }
                always {
                    junit testResults: 'target/surefire-reports/*.xml'
                }
            }
        }
        stage ('Packet generation stage') {
            steps {
                bat './mvnw package -DskipTests'
            }
            post {
                success {
                    echo 'Paquete generado, creando la imagen de docker...'
                }
            }
        }
        stage ('Docker image creation stage') {
            steps {
                bat 'docker build -t pipeline-test:v%BUILD_NUMBER% .'
            }
            post {
                success {
                    echo 'Éxito construyendo la imagen en docker'
                }
            }
        }
        stage ('Kubernetes deployment stage') {
            steps {
                bat 'minikube image load pipeline-test:v%BUILD_NUMBER%'
                bat 'kubectl set image deployment/pipeline-test-deployment pipeline-test=pipeline-test:v%BUILD_NUMBER%'
                bat 'kubectl rollout status deployment/pipeline-test-deployment --timeout=120s'
            }
            post {
                success {
                    echo 'Se ha actualizado el servicio entero, buen trabajo'
                }
                failure {
                    bat 'kubectl rollout undo deployment/pipeline-test-deployment'
                }
            }
        }
    }

    post {
        success {
            echo 'Éxito en la realización del pipeline'
        }

        failure {
            mail to: env.MAIL_SAMUEL, subject: "Pipeline fallido ${env.JOB_NAME} #${env.BUILD_NUMBER}", body: "Ha fallado algún stage del pipeline: ${env.BUILD_URL}"
        }
    }
}