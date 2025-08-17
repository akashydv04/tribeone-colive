# Docker Testing Setup

This document describes the Docker-based testing infrastructure for the OneColive application.

## Overview

The Docker testing setup provides a consistent, isolated environment for running tests that closely mirrors the production environment. It includes:

- **MySQL 8.0** database for integration tests
- **Redis 7** for caching and session management
- **Application container** with all dependencies
- **Automated test execution** with reporting

## Files

### Core Files

- `docker-compose.test.yml` - Docker Compose configuration for test environment
- `Dockerfile.test` - Docker image definition for running tests
- `run-tests-docker.sh` - Shell script for easy test execution
- `.github/workflows/test-docker.yml` - GitHub Actions workflow for CI/CD

### Test Configuration

- `src/test/resources/application-test.properties` - Test-specific application configuration
- `src/test/resources/schema.sql` - Database schema for tests
- `src/test/resources/test-data.sql` - Test data initialization
- `src/test/java/com/tribe/onecolive/config/TestConfig.java` - Test configuration beans
- `src/test/java/com/tribe/onecolive/util/TestUtils.java` - Test utility methods

## Quick Start

### Prerequisites

- Docker and Docker Compose installed
- At least 4GB of available RAM
- Port 3307 and 6380 available (or modify docker-compose.test.yml)

### Running Tests

#### Option 1: Using the Shell Script (Recommended)

```bash
# Make the script executable (first time only)
chmod +x run-tests-docker.sh

# Run all tests
./run-tests-docker.sh

# Run tests without rebuilding images
./run-tests-docker.sh --skip-build

# Only cleanup Docker resources
./run-tests-docker.sh --cleanup-only

# Show help
./run-tests-docker.sh --help
```

#### Option 2: Using Docker Compose Directly

```bash
# Start the test environment
docker-compose -f docker-compose.test.yml up --build --abort-on-container-exit

# Cleanup
docker-compose -f docker-compose.test.yml down -v
```

#### Option 3: Manual Docker Commands

```bash
# Build the test image
docker build -f Dockerfile.test -t onecolive-test .

# Run MySQL for tests
docker run -d --name mysql-test \
  -e MYSQL_ROOT_PASSWORD=rootpassword \
  -e MYSQL_DATABASE=onecolive_test \
  -e MYSQL_USER=onecolive \
  -e MYSQL_PASSWORD=password \
  -p 3307:3306 \
  mysql:8.0

# Run Redis for tests
docker run -d --name redis-test \
  -p 6380:6379 \
  redis:7-alpine

# Wait for services to be ready, then run tests
docker run --rm \
  --link mysql-test \
  --link redis-test \
  -e SPRING_PROFILES_ACTIVE=test \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql-test:3306/onecolive_test \
  -e SPRING_DATASOURCE_USERNAME=onecolive \
  -e SPRING_DATASOURCE_PASSWORD=password \
  -e SPRING_REDIS_HOST=redis-test \
  onecolive-test

# Cleanup
docker rm -f mysql-test redis-test
```

## Test Reports

After running tests, reports are available in the `test-reports/` directory:

- `test-reports/surefire-reports/` - JUnit test results (XML format)
- `test-reports/jacoco/` - Code coverage reports (HTML format)

### Viewing Coverage Reports

```bash
# Open coverage report in browser (macOS)
open test-reports/jacoco/index.html

# Open coverage report in browser (Linux)
xdg-open test-reports/jacoco/index.html
```

## Configuration

### Environment Variables

The following environment variables can be customized:

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `test` | Spring profile to use |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql-test:3306/onecolive_test` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `onecolive` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | `password` | Database password |
| `SPRING_REDIS_HOST` | `redis-test` | Redis host |
| `SPRING_REDIS_PORT` | `6379` | Redis port |
| `MAVEN_OPTS` | `-Xmx1024m -XX:MaxPermSize=256m` | Maven JVM options |

### Port Configuration

Default ports used by the test environment:

- **3307** - MySQL test database
- **6380** - Redis test instance
- **8080** - Application (if running in server mode)

To change ports, modify `docker-compose.test.yml`:

```yaml
services:
  mysql-test:
    ports:
      - "3308:3306"  # Change external port to 3308
  redis-test:
    ports:
      - "6381:6379"  # Change external port to 6381
```

## CI/CD Integration

### GitHub Actions

The `.github/workflows/test-docker.yml` workflow automatically:

1. Sets up MySQL and Redis services
2. Builds the test Docker image
3. Runs all tests in the containerized environment
4. Collects and uploads test reports
5. Publishes test results as GitHub checks
6. Generates test summary in the workflow

### Triggering CI Tests

Tests run automatically on:
- Push to `main` or `develop` branches
- Pull requests to `main` or `develop` branches
- Manual workflow dispatch

## Troubleshooting

### Common Issues

#### Port Already in Use

```bash
# Check what's using the port
lsof -i :3307
lsof -i :6380

# Kill the process or change ports in docker-compose.test.yml
```

#### Out of Memory

```bash
# Increase Docker memory limit or reduce Maven heap size
export MAVEN_OPTS="-Xmx512m"
```

#### Database Connection Issues

```bash
# Check if MySQL container is healthy
docker-compose -f docker-compose.test.yml ps

# View MySQL logs
docker-compose -f docker-compose.test.yml logs mysql-test

# Test connection manually
docker exec -it onecolive-mysql-test mysql -u onecolive -ppassword onecolive_test
```

#### Test Failures

```bash
# Run tests with verbose output
docker-compose -f docker-compose.test.yml run --rm app-test mvn test -X

# Check application logs
docker-compose -f docker-compose.test.yml logs app-test
```

### Debugging

#### Interactive Debugging

```bash
# Start services without running tests
docker-compose -f docker-compose.test.yml up -d mysql-test redis-test

# Run container interactively
docker-compose -f docker-compose.test.yml run --rm app-test bash

# Inside container, run specific tests
mvn test -Dtest=SpecificTestClass
```

#### Database Inspection

```bash
# Connect to test database
docker exec -it onecolive-mysql-test mysql -u onecolive -ppassword onecolive_test

# Show tables
SHOW TABLES;

# Check test data
SELECT * FROM users LIMIT 5;
```

## Performance Optimization

### Faster Test Execution

1. **Use cached images**: Don't rebuild unless necessary
   ```bash
   ./run-tests-docker.sh --skip-build
   ```

2. **Parallel test execution**: Configure Maven for parallel tests
   ```xml
   <plugin>
     <groupId>org.apache.maven.plugins</groupId>
     <artifactId>maven-surefire-plugin</artifactId>
     <configuration>
       <parallel>methods</parallel>
       <threadCount>4</threadCount>
     </configuration>
   </plugin>
   ```

3. **Test categories**: Run only specific test categories
   ```bash
   mvn test -Dgroups="integration"
   ```

### Resource Management

- **Memory**: Adjust `MAVEN_OPTS` based on available RAM
- **CPU**: Set Docker CPU limits in docker-compose.test.yml
- **Storage**: Regular cleanup of Docker volumes and images

## Best Practices

1. **Always run tests in Docker** before pushing code
2. **Keep test data minimal** but representative
3. **Use test categories** to separate unit and integration tests
4. **Monitor test execution time** and optimize slow tests
5. **Clean up resources** after test runs
6. **Version control test configurations** alongside application code

## Contributing

When adding new tests:

1. Ensure they work in the Docker environment
2. Update test data if needed (`test-data.sql`)
3. Add any new dependencies to `Dockerfile.test`
4. Update this documentation for significant changes

## Support

For issues with the Docker testing setup:

1. Check the troubleshooting section above
2. Review Docker and container logs
3. Ensure your local Docker setup meets the prerequisites
4. Create an issue with detailed error messages and environment information