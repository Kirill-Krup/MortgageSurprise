pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '5'))
        timeout(time: 20, unit: 'MINUTES')
        timestamps()
        disableConcurrentBuilds()
    }

    parameters {
        choice(
            name: 'TARGET',
            choices: ['smoke', 'banksimulator', 'frontend', 'all'],
            description: 'What to run: smoke (quick Jenkins UI test), banksimulator, frontend, or all'
        )
        booleanParam(
            name: 'REQUIRE_APPROVAL',
            defaultValue: false,
            description: 'Pause before the Deploy Preview stage for manual approval (input step)'
        )
    }

    environment {
        APP_ENV = 'jenkins-sandbox'
        GRADLE_USER_HOME = "${WORKSPACE}/.gradle"
    }

    stages {
        stage('Checkout & Info') {
            steps {
                echo "Building branch: ${env.BRANCH_NAME ?: 'local'} | Build #${env.BUILD_NUMBER}"
                echo "Selected TARGET = ${params.TARGET}"
                sh 'git status -s || true'
            }
        }

        stage('Smoke Check') {
            when {
                expression { params.TARGET == 'smoke' }
            }
            steps {
                echo 'Running quick smoke check inside Jenkins controller...'
                sh '''
                    uname -a
                    java -version
                    ls -la
                '''
            }
        }

        stage('Build & Test') {
            when {
                expression { params.TARGET != 'smoke' }
            }
            parallel {
                stage('BankSimulator (JDK 25 + Gradle)') {
                    when {
                        expression { params.TARGET == 'banksimulator' || params.TARGET == 'all' }
                    }
                    agent {
                        docker {
                            image 'eclipse-temurin:25-jdk'
                            reuseNode true
                        }
                    }
                    steps {
                        dir('banksimulator') {
                            sh 'chmod +x ./gradlew'
                            sh './gradlew test --no-daemon'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'banksimulator/build/test-results/test/*.xml'
                        }
                    }
                }

                stage('Frontend (Node 22)') {
                    when {
                        expression { params.TARGET == 'frontend' || params.TARGET == 'all' }
                    }
                    agent {
                        docker {
                            image 'node:22-alpine'
                            reuseNode true
                        }
                    }
                    steps {
                        dir('frontend') {
                            sh 'npm ci'
                            sh 'npm run lint'
                            sh 'npm run build'
                        }
                    }
                }
            }
        }

        stage('Package BankSimulator JAR') {
            when {
                expression { params.TARGET == 'banksimulator' || params.TARGET == 'all' }
            }
            agent {
                docker {
                    image 'eclipse-temurin:25-jdk'
                    reuseNode true
                }
            }
            steps {
                dir('banksimulator') {
                    sh './gradlew bootJar -x test --no-daemon'
                }
                archiveArtifacts artifacts: 'banksimulator/build/libs/*.jar', fingerprint: true
            }
        }

        stage('Manual Approval') {
            when {
                expression { params.REQUIRE_APPROVAL == true }
            }
            steps {
                input message: 'Approve simulated deploy?', ok: 'Deploy!'
            }
        }

        stage('Deploy Preview (Simulated)') {
            steps {
                echo "Simulated deploy finished for TARGET=${params.TARGET} in ${env.APP_ENV}"
            }
        }
    }

    post {
        success {
            echo "Pipeline succeeded! Build #${env.BUILD_NUMBER}"
        }
        failure {
            echo "Pipeline failed! Check Console Output and Test Results."
        }
        always {
            echo 'Build finished.'
        }
    }
}
