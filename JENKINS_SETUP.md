# Selenium + Docker + Jenkins Integration Guide

This project demonstrates how to execute Selenium tests in a Jenkins pipeline with Docker-based Selenium Grid.

## Architecture Overview

```
Git Repo
    ↓
Jenkins (Webhook trigger)
    ↓
    ├─ Docker Agent / Kubernetes Pod
    ├─ Start Selenium Grid (docker-compose or Kubernetes)
    ├─ Wait for Grid readiness
    ├─ Run Maven tests (against remote Grid)
    ├─ Collect test artifacts
    └─ Publish reports & cleanup
```

## Prerequisites

### Local Development
- Docker Desktop (version 4.10+)
- Java 17+
- Maven 3.8.8+
- Git

### Jenkins Server
- Jenkins 2.400+
- Docker plugin (for Docker agents)
- Docker Compose installed on the Jenkins agent machine
- Credentials plugin for storing sensitive data

### For Kubernetes Setup
- Kubernetes cluster (EKS, GKE, AKS, on-prem)
- kubectl configured to access your cluster
- Jenkins with Kubernetes plugin

## Local Testing

### 1. Start Docker Desktop
```bash
open -a Docker
```

### 2. Start Selenium Grid
```bash
docker compose -f docker-compose-v3.yml up -d
```

### 3. Verify Grid is Ready
```bash
curl -sS http://localhost:4444/status | jq .
```
Expected output:
```json
{
  "ready": true,
  "message": "Selenium Grid is ready."
}
```

### 4. Run Tests Locally
```bash
mvn clean test -Dgrid.url=http://localhost:4444
```

### 5. Stop the Grid
```bash
docker compose -f docker-compose-v3.yml down
```

## Jenkins Setup

### Option A: Simple Jenkins (Docker Agent) Setup

#### 1. Install Jenkins Plugins
In Jenkins, go to **Manage Jenkins → Manage Plugins → Available**:
- Docker plugin
- Docker Pipeline
- TestNG plugin
- JUnit plugin
- Timestamper

#### 2. Add Docker Credentials (Optional)
**Manage Jenkins → Manage Credentials → Add Credentials**:
- Kind: Username with password
- ID: `docker-credentials`
- Username: your Docker Hub username
- Password: your Docker Hub personal access token

#### 3. Create a New Pipeline Job
1. **New Item** → Pipeline
2. **Name**: `docker-selenium-tests`
3. **Definition**: Pipeline script from SCM
4. **SCM**: Git
   - Repository URL: `https://github.com/your-org/docker-selenium.git`
   - Credentials: (set up if private repo)
   - Branch: `*/main` or `*/develop`
5. **Script Path**: `Jenkinsfile` (the default)
6. **Save & Run**

#### 4. Configure Webhook (GitHub)
On your GitHub repo:
1. **Settings → Webhooks → Add webhook**
2. **Payload URL**: `https://your-jenkins.com/github-webhook/`
3. **Content type**: `application/json`
4. **Events**: Push events
5. **Save**

Now every push triggers a Jenkins build.

---

### Option B: Kubernetes-Based Setup (Enterprise)

#### 1. Prerequisites
- Kubernetes cluster running
- Jenkins deployed on the cluster (via Helm/Operator)
- Jenkins Kubernetes plugin installed
- Docker image for Maven agent (e.g., `maven:3.8.8-jdk-17`)

#### 2. Configure Jenkins Kubernetes Cloud
**Manage Jenkins → Configure System → Cloud**:
1. Click **New Cloud → Kubernetes**
2. **Name**: `kubernetes`
3. **Kubernetes URL**: `https://kubernetes.default.svc.cluster.local`
4. **Kubernetes Namespace**: `jenkins` (or your namespace)
5. **Jenkins URL**: `http://jenkins.jenkins.svc.cluster.local:8080`
6. **Save**

#### 3. Create Pipeline Job Using `Jenkinsfile.k8s`
1. **New Item** → Pipeline
2. **Name**: `docker-selenium-k8s`
3. **Definition**: Pipeline script from SCM
4. **SCM**: Git (point to your repo)
5. **Script Path**: `Jenkinsfile.k8s`
6. **Save**

#### 4. Test the Kubernetes Pipeline
Click **Build** → watch logs as the pipeline provisions a test namespace, deploys Grid, and runs tests.

---

## Jenkinsfile Overview

### Standard Jenkinsfile (Docker Agent)

**Stages**:
1. **Checkout**: Clone source code
2. **Environment Check**: Verify Java, Maven, Docker versions
3. **Start Selenium Grid**: Spin up hub + node containers
4. **Build & Test**: Compile and run Maven tests
5. **Publish Reports**: Archive test results
6. **Cleanup**: Stop containers, remove volumes

**Key Features**:
- 60-second retry loop waiting for Grid readiness
- `grid.url` passed to Maven via `-Dgrid.url`
- Automatic log collection on failure
- HTML/JUnit report publishing

**Usage**:
```groovy
pipeline {
    agent any
    // ... stages ...
    environment {
        GRID_URL = 'http://localhost:4444'
    }
}
```

### Advanced Jenkinsfile.k8s (Kubernetes)

**Additional Stages**:
1. **Setup Kubernetes Namespace**: Create namespace and deploy Grid
2. **Verify Grid Readiness**: Poll Grid status via kubectl exec
3. **Quality Gate**: Parse test results and fail if tests fail
4. **Cleanup Namespace**: Delete test namespace

**Key Features**:
- Dynamic Kubernetes Pod agents (Maven containers)
- Selenium Grid deployed as Kubernetes Deployments/Services
- 3-node Chrome pool with resource limits
- Pod affinity for load distribution
- Automatic rollout status checks

**Parameters**:
- `TEST_SUITE`: smoke / regression / full
- `PARALLEL_EXECUTION`: true / false

---

## Maven Properties & System Variables

### Key Properties
```bash
-Dgrid.url=http://localhost:4444           # Grid base URL
-Dsuite=testng.xml                         # TestNG suite to run
-DskipTests=false                          # Ensure tests run
-B                                          # Batch mode (no interactive)
```

### Environment Variables (Jenkins)
```groovy
environment {
    DOCKER_COMPOSE_FILE = 'docker-compose-v3.yml'
    GRID_URL = 'http://localhost:4444'
    MAVEN_OPTS = '-Xmx512m'
}
```

---

## Test Code Changes

### GridUtils.java
New utility class to wait for Grid readiness:
```java
GridUtils.waitForGridReady(gridUrl, 60);  // Wait max 60 seconds
```

### ChromeTest Files
Updated to use Maven property:
```java
String grid = System.getProperty("grid.url", "http://localhost:4444");
GridUtils.waitForGridReady(grid, 60);
URL url = new URL(grid.endsWith("/") ? grid + "wd/hub" : grid + "/wd/hub");
```

---

## Troubleshooting

### Grid Not Starting
```bash
# Check logs
docker compose -f docker-compose-v3.yml logs selenium-hub
docker compose -f docker-compose-v3.yml logs chrome

# Restart
docker compose -f docker-compose-v3.yml down -v
docker compose -f docker-compose-v3.yml up -d
```

### Tests Cannot Connect to Grid
```bash
# Verify Grid health
curl -sS http://localhost:4444/status

# Check if nodes registered
curl -sS http://localhost:4444/se/grid/overview | jq .

# Run single test with verbose output
mvn -Dgrid.url=http://localhost:4444 -Dtest=ChromeTest1 test -X
```

### Jenkins Pipeline Failures
1. Check **Console Output** in Jenkins for exact error
2. Look at **Docker Compose logs** if Grid failed to start
3. Verify **Maven is configured** in Jenkins
4. Check **Docker daemon access** on the Jenkins agent

### Memory/Resource Issues
- Increase Docker Desktop memory: Preferences → Resources → Memory
- Increase Maven heap: `export MAVEN_OPTS="-Xmx1024m"`
- Scale down Selenium nodes in compose file

---

## CI/CD Best Practices

### 1. Use Smoke Tests for PR Validation
```bash
mvn -Dsuite=testng-smoke.xml test
```

### 2. Run Full Regression on Merge to Main
```bash
mvn -Dsuite=testng-regression.xml test
```

### 3. Enable Parallel Execution
In `testng.xml`:
```xml
<suite name="..." parallel="classes" thread-count="3">
```

### 4. Store Sensitive Data
Use Jenkins Credentials, not hardcoded values:
```groovy
withCredentials([string(credentialsId: 'grid-url', variable: 'GRID_URL')]) {
    sh 'mvn test -Dgrid.url=$GRID_URL'
}
```

### 5. Publish Reports
```groovy
junit '**/target/surefire-reports/*.xml'
```

### 6. Add Slack Notifications
```groovy
post {
    failure {
        slackSend(channel: '#qa', message: "Tests failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}")
    }
}
```

---

## Scaling Considerations

### For Large Teams / Multiple Projects
1. **Use Kubernetes**: Auto-scale Grid nodes based on load
2. **Use Managed Services**: BrowserStack, Sauce Labs (no infra management)
3. **Distributed Grid**: Multiple Jenkins agents running tests in parallel
4. **Artifact Storage**: Store reports in S3/Artifactory for long retention

### Performance Tips
- Use `invocationCount` and `threadPoolSize` in TestNG for local parallelism
- Set `thread-count` in testng.xml for suite-level parallelism
- Use `@DataProvider` for data-driven tests
- Minimize wait times; use explicit waits instead of sleep

---

## Additional Resources

- [Selenium Grid Documentation](https://www.selenium.dev/documentation/grid/)
- [TestNG Documentation](https://testng.org/doc/)
- [Jenkins Pipeline Documentation](https://www.jenkins.io/doc/book/pipeline/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)

---

## Support & Questions

For issues or questions, refer to the project's GitHub Issues or contact the QA team.
