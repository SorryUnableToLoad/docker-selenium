pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 30, unit: 'MINUTES')
        timestamps()
    }

    environment {
        DOCKER_COMPOSE_FILE = 'docker-compose-v3.yml'
        GRID_URL = 'http://localhost:4444'
        MAVEN_OPTS = '-Xmx512m'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
                sh '''
                    echo "Workspace contents:"
                    pwd
                    ls -la
                '''
            }
        }

        stage('Environment Check') {
            steps {
                sh '''
                    echo "Java Version:"
                    java -version
                    echo ""
                    echo "Maven Version:"
                    mvn -v
                    echo ""
                    echo "Docker Version:"
                    docker version
                '''
            }
        }

        stage('Start Selenium Grid') {
            steps {
                echo 'Starting Selenium Grid...'
                sh '''
                    # Ensure compose file exists
                    if [ ! -f "${DOCKER_COMPOSE_FILE}" ]; then
                        echo "ERROR: ${DOCKER_COMPOSE_FILE} not found in workspace"
                        ls -la
                        exit 1
                    fi

                    # Stop any existing containers
                    docker compose -f ${DOCKER_COMPOSE_FILE} down -v --remove-orphans || true

                    # Start the grid in detached mode
                    docker compose -f ${DOCKER_COMPOSE_FILE} up -d

                    # Wait for hub and nodes to be ready
                    echo "Waiting for Selenium Grid to start..."
                    for i in $(seq 1 60); do
                        if curl -s ${GRID_URL}/status | grep -E '"ready"\s*:\s*true'; then
                            echo "Grid is ready!"
                            exit 0
                        fi
                        echo "Attempt $i: Grid not ready yet, retrying in 2 seconds..."
                        sleep 2
                    done

                    echo "ERROR: Selenium Grid failed to start within 120 seconds"
                    docker compose -f ${DOCKER_COMPOSE_FILE} logs
                    exit 1
                '''
            }
        }

        stage('Build & Test') {
            steps {
                echo 'Running tests against Selenium Grid...'
                sh '''
                    mvn clean test \
                        -Dgrid.url=${GRID_URL} \
                        -Dsuite=testng.xml \
                        -B
                '''
            }
        }

        stage('Publish Reports') {
            steps {
                echo 'Publishing test reports...'
                junit '**/target/surefire-reports/*.xml'
                
                // Archive test artifacts
                archiveArtifacts artifacts: 'target/surefire-reports/**', 
                                 fingerprint: true,
                                 allowEmptyArchive: true
            }
        }
    }

    post {
        always {
            echo 'Cleaning up Docker resources...'
            sh '''
                echo "Collecting grid logs for debugging..."
                docker compose -f ${DOCKER_COMPOSE_FILE} logs > grid-logs.txt 2>&1 || true
                
                echo "Stopping and removing containers..."
                docker compose -f ${DOCKER_COMPOSE_FILE} down -v --remove-orphans || true
                
                echo "Removing unused images..."
                docker image prune -f || true
            '''
            
            // Archive grid logs
            archiveArtifacts artifacts: 'grid-logs.txt', 
                             allowEmptyArchive: true
        }

        failure {
            echo 'Tests failed! Sending notifications...'
            // Add Slack/Email notification here
            // slackSend(message: "Tests failed in ${env.JOB_NAME} #${env.BUILD_NUMBER}")
        }

        success {
            echo 'All tests passed successfully!'
            // Add Slack/Email notification here
            // slackSend(message: "Tests passed in ${env.JOB_NAME} #${env.BUILD_NUMBER}")
        }
    }
}
