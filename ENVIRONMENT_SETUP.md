# Environment Setup Guide

This guide provides comprehensive instructions for setting up the TribeOne Colive API project across different environments: Development, Staging, and Production.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Environment Overview](#environment-overview)
- [Development Environment](#development-environment)
- [Staging Environment](#staging-environment)
- [Production Environment](#production-environment)
- [Environment Variables](#environment-variables)
- [Docker Setup](#docker-setup)
- [Database Setup](#database-setup)
- [Monitoring and Logging](#monitoring-and-logging)
- [Security Considerations](#security-considerations)
- [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Software

- **Java 17+** - OpenJDK or Oracle JDK
- **Maven 3.8+** - Build tool
- **Docker 20.10+** - Container runtime
- **Docker Compose 2.0+** - Multi-container orchestration
- **MySQL 8.0+** - Database (if running locally)
- **Redis 7.0+** - Caching (if running locally)
- **Git** - Version control

### Optional Tools

- **Postman** - API testing
- **MySQL Workbench** - Database management
- **Redis CLI** - Redis management
- **curl** - Command-line HTTP client

## Environment Overview

| Environment | Purpose | Database | Caching | Monitoring | SSL/TLS |
|-------------|---------|----------|---------|------------|----------|
| Development | Local development and testing | Local MySQL | Local Redis | Basic (Prometheus/Grafana) | No |
| Staging | Pre-production testing | Staging MySQL | Redis Cluster | Enhanced monitoring | Yes |
| Production | Live application | MySQL Master/Replica | Redis Cluster | Full monitoring + ELK | Yes |

## Development Environment

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd one-colive
   ```

2. **Configure Firebase credentials**
   Place your Firebase Admin service-account JSON in `secrets/firebaseService.json`.
   This file is ignored by Git. If your file is elsewhere, set
   `FIREBASE_SERVICE_ACCOUNT_FILE` in `.env` to its path. `FIREBASE_DATABASE_URL`
   is only needed when using Firebase Realtime Database.

3. **Start the API and its required services**
   ```bash
   docker compose -f docker-compose.dev.yml up -d --build app-dev
   ```

   The API is available at `http://localhost:8005`; do not launch a second copy
   with Maven while the Docker container is running.

4. **Alternatively, run the application directly with Maven**
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

### Development Database Credentials (Docker)

The development Compose stack uses the following local-only MySQL credentials:

| Setting | Value |
|---|---|
| Database | `Keshavnest_dev` |
| Application user | `dev_user` |
| Application password | `dev_password` |
| MySQL root password | `Keshavnest` |
| Host connection | `localhost:3306` |
| Docker network hostname | `mysql-dev:3306` |

Use the application user for normal database access. From a terminal:

```bash
docker compose -f docker-compose.dev.yml exec mysql-dev mysql -u dev_user -p Keshavnest_dev
```

Enter `dev_password` when prompted. To connect with Adminer, open
`http://localhost:8080`, select MySQL, and use server `mysql-dev`, username
`dev_user`, password `dev_password`, and database `Keshavnest_dev`.

These credentials are for local development only; never use them in staging or
production.

### Manual Setup (Without Docker)

1. **Install and configure MySQL**
   ```sql
   CREATE DATABASE Keshavnest_dev;
   CREATE USER 'dev_user'@'localhost' IDENTIFIED BY 'dev_password';
   GRANT ALL PRIVILEGES ON Keshavnest_dev.* TO 'dev_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Install and start Redis**
   ```bash
   # macOS
   brew install redis
   brew services start redis
   
   # Ubuntu/Debian
   sudo apt-get install redis-server
   sudo systemctl start redis-server
   ```

3. **Set environment variables**
   Provide a Firebase Admin service-account JSON and set its path as shown:
   ```bash
   export DB_HOST=localhost
   export DB_USERNAME=dev_user
   export DB_PASSWORD=dev_password
   export JWT_SECRET_KEY=dHJpYmUtb25lLWRldi1qd3Qta2V5LWZvci1sb2NhbC11c2Utb25seS0zMi1ieXRlcyE=
   export FIREBASE_SERVICE_ACCOUNT_PATH=secrets/firebaseService.json
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

### Development Services

- **Application**: http://localhost:8005
- **Swagger UI**: http://localhost:8005/swagger-ui.html
- **API Docs**: http://localhost:8005/v3/api-docs
- **MailHog UI**: http://localhost:8025
- **Adminer**: http://localhost:8080
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin)

## Staging Environment

### Prerequisites

1. **Create secrets directory**
   ```bash
   mkdir -p secrets/staging
   ```

2. **Create secret files**
   ```bash
   echo "your_mysql_root_password" > secrets/staging/mysql_root_password.txt
   echo "your_mysql_user_password" > secrets/staging/mysql_user_password.txt
   echo "your_mail_password" > secrets/staging/mail_password.txt
   echo "your_jwt_secret_key" > secrets/staging/jwt_secret_key.txt
   echo "your_grafana_admin_password" > secrets/staging/grafana_admin_password.txt
   ```

3. **Set environment variables**
   ```bash
   export MAIL_HOST=smtp.staging.example.com
   export MAIL_PORT=587
   export MAIL_USERNAME=noreply@staging.Keshavnest.com
   export GRAFANA_ADMIN_USER=admin
   ```

### Deployment

1. **Build and deploy**
   ```bash
   docker-compose -f docker-compose.staging.yml up -d
   ```

2. **Verify deployment**
   ```bash
   docker-compose -f docker-compose.staging.yml ps
   curl -f http://localhost:8081/actuator/health
   ```

### Staging Services

- **Application**: https://staging-api.Keshavnest.com
- **Swagger UI**: https://staging-api.Keshavnest.com/swagger-ui.html
- **Monitoring**: https://monitoring-staging.Keshavnest.com

## Production Environment

### Prerequisites

1. **Create secrets directory**
   ```bash
   mkdir -p secrets/prod
   ```

2. **Create secret files with strong passwords**
   ```bash
   # Generate strong passwords
   openssl rand -base64 32 > secrets/prod/mysql_root_password.txt
   openssl rand -base64 32 > secrets/prod/mysql_user_password.txt
   openssl rand -base64 32 > secrets/prod/mysql_replication_password.txt
   openssl rand -base64 64 > secrets/prod/jwt_secret_key.txt
   openssl rand -base64 32 > secrets/prod/mail_password.txt
   openssl rand -base64 32 > secrets/prod/grafana_admin_password.txt
   ```

3. **Set environment variables**
   ```bash
   export MAIL_HOST=smtp.Keshavnest.com
   export MAIL_PORT=587
   export MAIL_USERNAME=noreply@Keshavnest.com
   export GRAFANA_ADMIN_USER=admin
   ```

4. **Configure SSL certificates**
   ```bash
   mkdir -p docker/nginx/ssl
   # Copy your SSL certificates to docker/nginx/ssl/
   ```

### Deployment

1. **Deploy with high availability**
   ```bash
   docker-compose -f docker-compose.prod.yml up -d
   ```

2. **Verify all services**
   ```bash
   docker-compose -f docker-compose.prod.yml ps
   curl -f https://api.Keshavnest.com/actuator/health
   ```

### Production Services

- **Application**: https://api.Keshavnest.com
- **Load Balancer**: Nginx with SSL termination
- **Database**: MySQL Master-Replica setup
- **Caching**: Redis Master-Replica setup
- **Monitoring**: https://monitoring.Keshavnest.com
- **Logs**: https://logs.Keshavnest.com (Kibana)

## Environment Variables

### Common Variables

| Variable | Description | Dev Default | Staging | Production |
|----------|-------------|-------------|---------|------------|
| `SPRING_PROFILES_ACTIVE` | Active profile | `dev` | `staging` | `prod` |
| `DB_HOST` | Database host | `localhost` | `mysql-staging` | `mysql-prod-primary` |
| `DB_PORT` | Database port | `3306` | `3306` | `3306` |
| `DB_NAME` | Database name | `Keshavnest_dev` | `Keshavnest_staging` | `Keshavnest_prod` |
| `REDIS_HOST` | Redis host | `localhost` | `redis-staging` | `redis-prod-master` |
| `JWT_SECRET_KEY` | JWT signing key | Simple key | Strong key | Very strong key |

### Security Variables (Staging/Production)

| Variable | Description | Required |
|----------|-------------|----------|
| `DB_PASSWORD_FILE` | Database password file | Yes |
| `MAIL_PASSWORD_FILE` | Email password file | Yes |
| `JWT_SECRET_KEY_FILE` | JWT secret file | Yes |
| `SSL_KEYSTORE_PASSWORD` | SSL keystore password | Prod only |

## Docker Setup

### Development

```bash
# Start all services
docker-compose -f docker-compose.dev.yml up -d

# View logs
docker-compose -f docker-compose.dev.yml logs -f app-dev

# Stop services
docker-compose -f docker-compose.dev.yml down
```

### Staging

```bash
# Deploy to staging
docker-compose -f docker-compose.staging.yml up -d

# Scale application instances
docker-compose -f docker-compose.staging.yml up -d --scale app-staging=2

# Rolling update
docker-compose -f docker-compose.staging.yml up -d --no-deps app-staging
```

### Production

```bash
# Deploy to production
docker-compose -f docker-compose.prod.yml up -d

# Health check
docker-compose -f docker-compose.prod.yml exec app-prod-1 curl -f http://localhost:8081/actuator/health

# View application logs
docker-compose -f docker-compose.prod.yml logs -f app-prod-1 app-prod-2
```

## Database Setup

### Development

```sql
-- Create development database
CREATE DATABASE Keshavnest_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'dev_user'@'%' IDENTIFIED BY 'dev_password';
GRANT ALL PRIVILEGES ON Keshavnest_dev.* TO 'dev_user'@'%';
FLUSH PRIVILEGES;
```

### Production (Master-Replica)

```sql
-- On Master
CREATE USER 'replicator'@'%' IDENTIFIED BY 'strong_replication_password';
GRANT REPLICATION SLAVE ON *.* TO 'replicator'@'%';
FLUSH PRIVILEGES;

-- Show master status
SHOW MASTER STATUS;

-- On Replica
CHANGE MASTER TO
  MASTER_HOST='mysql-prod-primary',
  MASTER_USER='replicator',
  MASTER_PASSWORD='strong_replication_password',
  MASTER_LOG_FILE='mysql-bin.000001',
  MASTER_LOG_POS=154;

START SLAVE;
SHOW SLAVE STATUS\G
```

## Monitoring and Logging

### Prometheus Metrics

- **Application metrics**: `/actuator/prometheus`
- **JVM metrics**: Memory, GC, threads
- **HTTP metrics**: Request count, duration, errors
- **Database metrics**: Connection pool, query performance

### Grafana Dashboards

1. **Application Overview**
   - Request rate and response time
   - Error rate and status codes
   - JVM memory and GC metrics

2. **Infrastructure**
   - Database performance
   - Redis performance
   - System resources

### Log Aggregation (Production)

- **Logstash**: Collects and processes logs
- **Elasticsearch**: Stores and indexes logs
- **Kibana**: Visualizes and searches logs

## Security Considerations

### Development

- Use simple passwords for convenience
- CORS allows all origins
- All actuator endpoints exposed
- Swagger UI enabled

### Staging

- Use Docker secrets for sensitive data
- Restricted CORS origins
- Limited actuator endpoints
- SSL/TLS enabled

### Production

- Strong passwords and secrets
- Strict CORS policy
- Minimal actuator exposure
- Swagger UI disabled
- SSL/TLS with HSTS
- Security headers enabled
- Rate limiting
- Database encryption at rest

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   ```bash
   # Check database status
   docker-compose logs mysql-dev
   
   # Test connection
   mysql -h localhost -u dev_user -p Keshavnest_dev
   ```

2. **Redis Connection Failed**
   ```bash
   # Check Redis status
   docker-compose logs redis-dev
   
   # Test connection
   redis-cli ping
   ```

3. **Application Won't Start**
   ```bash
   # Check application logs
   docker-compose logs app-dev
   
   # Check health endpoint
   curl http://localhost:8005/actuator/health
   ```

4. **Port Already in Use**
   ```bash
   # Find process using port
   lsof -i :8005
   
   # Kill process
   kill -9 <PID>
   ```

### Performance Issues

1. **Slow Database Queries**
   - Check slow query log
   - Analyze query execution plans
   - Add appropriate indexes

2. **High Memory Usage**
   - Monitor JVM heap usage
   - Adjust JVM parameters
   - Check for memory leaks

3. **High CPU Usage**
   - Profile application
   - Check for infinite loops
   - Optimize algorithms

### Monitoring Commands

```bash
# Check container resource usage
docker stats

# Check application metrics
curl http://localhost:8081/actuator/metrics

# Check database performance
mysql -e "SHOW PROCESSLIST;"

# Check Redis performance
redis-cli info stats
```

## Environment Migration

### From Development to Staging

1. Update configuration files
2. Create staging secrets
3. Deploy with staging compose file
4. Run integration tests
5. Verify all endpoints

### From Staging to Production

1. Create production secrets
2. Configure SSL certificates
3. Set up monitoring alerts
4. Deploy with production compose file
5. Run smoke tests
6. Monitor for 24 hours

## Backup and Recovery

### Database Backup

```bash
# Development
mysqldump -u dev_user -p Keshavnest_dev > backup_dev.sql

# Production
mysqldump -u prod_user -p --single-transaction --routines --triggers Keshavnest_prod > backup_prod.sql
```

### Redis Backup

```bash
# Save Redis snapshot
redis-cli BGSAVE

# Copy dump file
cp /var/lib/redis/dump.rdb backup/redis_backup.rdb
```

### Application Data Backup

```bash
# Backup uploads directory
tar -czf uploads_backup.tar.gz uploads/

# Backup logs
tar -czf logs_backup.tar.gz logs/
```

---

**Note**: Always test configuration changes in development before applying to staging or production environments.

For additional support, please refer to the project documentation or contact the development team.