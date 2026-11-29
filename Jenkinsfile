pipeline {
    agent {
        label 'java17'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        skipStagesAfterUnstable()

        timeout(time: 20, unit: 'MINUTES')

        buildDiscarder(
            logRotator(
                numToKeepStr: '10',
                artifactNumToKeepStr: '10'
            )
        )
    }

    environment {
        JAVA_HOME = '/opt/java/build-jdk17'
        PATH = "/opt/java/build-jdk17/bin:/opt/maven/bin:${env.PATH}"
        MAVEN_OPTS = '-Xmx384m'
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm

                sh '''
                    set -eu
                    git rev-parse HEAD
                '''
            }
        }

        stage('Check Tools') {
            steps {
                sh '''
                    set -eu

                    echo "Agent: $NODE_NAME"

                    java -version
                    mvn -version
                    git --version
                '''
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B -ntp test'
            }

            post {
                always {
                    junit(
                        testResults: 'target/surefire-reports/TEST-*.xml',
                        allowEmptyResults: false
                    )
                }
            }
        }

        stage('Package and Verify') {
            steps {
                sh 'mvn -B -ntp -DskipTests verify'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts(
                    artifacts: 'target/mini-helpdesk-*.jar',
                    fingerprint: true,
                    allowEmptyArchive: false
                )
            }
        }
    }

    post {
        success {
            echo 'Build passed. Tests passed and the application JAR was archived.'
        }

        failure {
            echo 'Build failed. Inspect the failing stage and its console output.'
        }

        unstable {
            echo 'Build is unstable. Inspect the test reports before proceeding.'
        }

        aborted {
            echo 'Build was cancelled or exceeded its timeout.'
        }
    }
}