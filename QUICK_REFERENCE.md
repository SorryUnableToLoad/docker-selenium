# Quick Reference: Commands & Workflows

## 🚀 Local Development Workflow

### Start Everything
```bash
# 1. Start Docker Desktop
open -a Docker

# 2. Start Selenium Grid
docker compose -f docker-compose-v3.yml up -d

# 3. Verify Grid is ready
curl -sS http://localhost:4444/status | jq .

# 4. Run all tests
mvn clean test -Dgrid.url=http://localhost:4444

# 5. Run specific test class
mvn -Dtest=ChromeTest1 test -Dgrid.url=http://localhost:4444

# 6. Run specific TestNG group
mvn test -Dgroups=smoke -Dgrid.url=http://localhost:4444

# 7. Stop Grid
docker compose -f docker-compose-v3.yml down -v
```

---

## 📊 Debugging & Troubleshooting

### Check Grid Status
```bash
# HTTP health check
curl -sS http://localhost:4444/status

# Grid overview (nodes, sessions)
curl -sS http://localhost:4444/se/grid/overview | jq .

# View Grid UI
open http://localhost:4444/ui
```

### View Logs
```bash
# Hub logs
docker compose -f docker-compose-v3.yml logs -f selenium-hub

# Chrome node logs
docker compose -f docker-compose-v3.yml logs -f chrome

# All logs
docker compose -f docker-compose-v3.yml logs -f

# Tail last 200 lines
docker compose -f docker-compose-v3.yml logs --tail=200 selenium-hub
```

### Check Running Containers
```bash
# List all containers
docker ps

# Compose-specific status
docker compose -f docker-compose-v3.yml ps

# Detailed container info
docker inspect selenium-hub
docker inspect $(docker ps -q -f "name=chrome")
```

### Clean Docker Resources
```bash
# Stop and remove containers (keep volumes)
docker compose -f docker-compose-v3.yml down

# Stop and remove including volumes
docker compose -f docker-compose-v3.yml down -v

# Remove unused images
docker image prune -f

# Full cleanup (containers, images, volumes)
docker compose -f docker-compose-v3.yml down -v --remove-orphans
docker image prune -f
```

---

## 🧪 Maven Test Execution

### Run Different Test Suites
```bash
# All tests (via testng.xml)
mvn test -Dsuite=testng.xml

# Smoke tests only
mvn test -Dgroups=smoke

# Regression tests only
mvn test -Dgroups=regression

# Data-driven tests
mvn test -Dgroups=data

# Parallel tests
mvn test -Dgroups=parallel
```

### Run with Different Options
```bash
# Skip compilation, just run tests
mvn test -DskipMain=true

# Run tests in parallel (3 threads)
mvn test -DthreadCount=3 -DparallelTestClasses=true

# Verbose output
mvn test -X

# Show test timing
mvn test -DshowTiming=true

# Rerun failed tests
mvn test -Dtest=failingTest#testName

# Run single test class
mvn -Dtest=ChromeTest1 test

# Run single test method
mvn -Dtest=ChromeTest1#test test
```

---

## 🐳 Docker Compose Operations

### Start Services
```bash
# Start in foreground (see logs)
docker compose -f docker-compose-v3.yml up

# Start in background (detached)
docker compose -f docker-compose-v3.yml up -d

# Start with force recreate
docker compose -f docker-compose-v3.yml up -d --force-recreate

# Start and rebuild images
docker compose -f docker-compose-v3.yml up -d --build
```

### Stop & Clean Services
```bash
# Stop (keep containers and volumes)
docker compose -f docker-compose-v3.yml stop

# Stop and remove containers
docker compose -f docker-compose-v3.yml down

# Stop and remove everything (including volumes)
docker compose -f docker-compose-v3.yml down -v

# Stop and remove orphans
docker compose -f docker-compose-v3.yml down -v --remove-orphans
```

### View Compose Info
```bash
# List services
docker compose -f docker-compose-v3.yml ps

# View service config
docker compose -f docker-compose-v3.yml config

# View images
docker compose -f docker-compose-v3.yml images

# View network
docker network ls
docker network inspect docker-selenium_default
```

---

## 🔧 Jenkins Operations

### Trigger Jenkins Pipeline
```bash
# Trigger via git webhook (automatic)
git push origin main

# Trigger manually from Jenkins UI
# Navigate to job → Click "Build Now"

# Trigger via curl (if API enabled)
curl -X POST http://jenkins-url:8080/job/docker-selenium-tests/build \
  -u username:token
```

### View Jenkins Logs
```bash
# Jenkins server logs (if self-hosted)
tail -f /var/log/jenkins/jenkins.log

# Docker-based Jenkins
docker logs -f jenkins-container
```

### Debug Failed Build
1. Click **job** → **Build #X** → **Console Output**
2. Look for:
   - "Cannot find class in classpath" → Files missing `.java` extension
   - "Grid not ready" → Selenium Grid didn't start
   - "Connection refused" → Grid URL wrong or Grid crashed
3. Check **Docker Compose logs** if Grid-related
4. Run locally with same command to reproduce

---

## 📈 Performance Tuning

### Increase Parallelism
```bash
# Maven test threads
mvn test -DthreadCount=4 -DparallelTestClasses=true

# TestNG parallel classes
# In testng.xml: parallel="classes" thread-count="4"

# Increase Maven memory
export MAVEN_OPTS="-Xmx1024m"
```

### Reduce Test Time
```bash
# Run only smoke tests (faster subset)
mvn test -Dgroups=smoke

# Skip compilation (if code unchanged)
mvn test -DskipCompile=true

# Use focused test suites
mvn test -Dsuite=testng-smoke.xml
```

---

## 🚨 Common Issues & Fixes

### Issue: "Cannot find class in classpath: org.example.SmokeTest"
**Cause**: Java files missing `.java` extension  
**Fix**: Rename `SmokeTest` → `SmokeTest.java`

### Issue: "Selenium Grid not ready at http://localhost:4444"
**Cause**: Grid not started or timed out  
**Fix**:
```bash
docker compose -f docker-compose-v3.yml ps  # Check status
docker compose -f docker-compose-v3.yml logs selenium-hub  # Check errors
docker compose -f docker-compose-v3.yml restart  # Restart
```

### Issue: "Connection refused: http://localhost:4444"
**Cause**: Grid URL wrong or Grid crashed  
**Fix**:
```bash
curl -sS http://localhost:4444/status  # Verify reachability
docker ps  # Check if hub container running
```

### Issue: "Tests hang / timeout"
**Cause**: Weak wait strategies, long implicit waits  
**Fix**:
- Use explicit `WebDriverWait` instead of `Thread.sleep()`
- Reduce default timeouts: `new WebDriverWait(driver, Duration.ofSeconds(5))`
- Check Grid logs for node issues

### Issue: "Docker: No such file or directory"
**Cause**: Docker not running  
**Fix**:
```bash
open -a Docker  # Start Docker Desktop
docker version  # Verify running
```

---

## 📚 Useful Commands Summary

| Task | Command |
|------|---------|
| Start Grid | `docker compose -f docker-compose-v3.yml up -d` |
| Check Grid | `curl -sS http://localhost:4444/status` |
| Run Tests | `mvn clean test -Dgrid.url=http://localhost:4444` |
| Stop Grid | `docker compose -f docker-compose-v3.yml down -v` |
| View Hub Logs | `docker compose -f docker-compose-v3.yml logs selenium-hub` |
| View Node Logs | `docker compose -f docker-compose-v3.yml logs chrome` |
| Test Single Class | `mvn -Dtest=ChromeTest1 test` |
| Run Smoke Tests | `mvn test -Dgroups=smoke` |
| Parallel Run | `mvn test -DthreadCount=4 -DparallelTestClasses=true` |
| Jenkins Trigger | `git push origin main` (webhook) |

---

## 📖 Documentation Links

- [JENKINS_SETUP.md](JENKINS_SETUP.md) - Comprehensive Jenkins setup guide
- [Jenkinsfile](Jenkinsfile) - Docker-based pipeline
- [Jenkinsfile.k8s](Jenkinsfile.k8s) - Kubernetes-based pipeline
- [docker-compose-v3.yml](docker-compose-v3.yml) - Grid compose config
- [testng.xml](testng.xml) - TestNG suite configuration
