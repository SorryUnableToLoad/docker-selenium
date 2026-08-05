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

        stage('Workspace Verification') {
            steps {
                echo 'Verifying workspace...'
                sh '''
                    pwd
                    ls -la
                '''
            }
        }

        stage('Environment Check') {
            steps {
                echo 'Checking Java, Maven and Docker...'
                sh '''
                    echo "========== JAVA =========="
                    java -version

                    echo ""
                    echo "========== MAVEN =========="
                    mvn -v

                    echo ""
                    echo "========== DOCKER =========="
                    docker --version
                    docker compose version
                '''
            }
        }

        stage('Start Selenium Grid') {
            steps {
                echo 'Starting Selenium Grid...'

                sh '''
                    if [ ! -f "${DOCKER_COMPOSE_FILE}" ]; then
                        echo "ERROR: ${DOCKER_COMPOSE_FILE} not found"
                        exit 1
                    fi

                    docker compose -f ${DOCKER_COMPOSE_FILE} down -v --remove-orphans || true

                    docker compose -f ${DOCKER_COMPOSE_FILE} up -d
                '''
            }
        }

        stage('Wait for Grid') {
            steps {
                echo 'Waiting for Selenium Grid to become ready...'

                sh '''
                    for i in $(seq 1 60)
                    do
                        if curl -s ${GRID_URL}/status | grep -q '"ready": *true'; then
                            echo "Selenium Grid is READY"
                            exit 0
                        fi

                        echo "Attempt ${i}/60 - Grid not ready..."
                        sleep 2
                    done

                    echo "Grid failed to start."

                    docker compose -f ${DOCKER_COMPOSE_FILE} logs

                    exit 1
                '''
            }
        }

        stage('Execute Tests') {
            steps {
                echo 'Executing Selenium tests...'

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

                junit allowEmptyResults: true,
                      testResults: 'target/surefire-reports/*.xml'

                archiveArtifacts artifacts: 'target/surefire-reports/**',
                                 fingerprint: true,
                                 allowEmptyArchive: true
            }
        }
    }

    post {

        always {

            echo 'Cleaning Docker containers...'

            sh '''
                docker compose -f ${DOCKER_COMPOSE_FILE} logs > grid-logs.txt 2>&1 || true

                docker compose -f ${DOCKER_COMPOSE_FILE} down -v --remove-orphans || true
            '''

            archiveArtifacts artifacts: 'grid-logs.txt',
                             allowEmptyArchive: true
        }

        success {
            echo 'Build Successful'
        }

        failure {
            echo 'Build Failed'
        }
    }
}