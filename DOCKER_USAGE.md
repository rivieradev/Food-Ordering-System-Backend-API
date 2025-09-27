# Docker Usage Guide for Food Ordering System

## Prerequisites
- Docker Desktop installed and running
- Docker Compose (included with Docker Desktop)

## Quick Start

1. **Start the application and database:**
   ```bash
   docker-compose up -d
   ```
   This will start both the PostgreSQL database and the Spring Boot application.

2. **View logs:**
   ```bash
   # View all logs
   docker-compose logs -f

   # View only app logs
   docker-compose logs -f app

   # View only database logs
   docker-compose logs -f postgres
   ```

3. **Check application health:**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

4. **Access the application:**
   - API Base URL: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Health Check: http://localhost:8080/actuator/health

## Development Commands

### Build and run:
```bash
# Build and start in background
docker-compose up -d --build

# Build and start with logs visible
docker-compose up --build
```

### Stop services:
```bash
# Stop all services
docker-compose down

# Stop and remove volumes (this will delete database data)
docker-compose down -v
```

### Database management:
```bash
# Connect to PostgreSQL database
docker exec -it foodorder-postgres psql -U foodorder_user -d foodorderdb
```

### View container status:
```bash
docker-compose ps
```

## Database Access
- **Host:** localhost (when accessing from host machine)
- **Port:** 5432
- **Database:** foodorderdb
- **Username:** foodorder_user
- **Password:** foodorder_password

## Troubleshooting

### Application won't start:
1. Check if PostgreSQL is healthy: `docker-compose logs postgres`
2. Verify database connection: `docker-compose logs app`

### Port conflicts:
If ports 8080 or 5432 are already in use, modify the ports in `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Change host port to 8081
```

### Reset everything:
```bash
docker-compose down -v
docker-compose up -d --build
```

## File Structure Created
- `Dockerfile` - Application container configuration
- `docker-compose.yml` - Multi-container orchestration
- `.dockerignore` - Files to exclude from Docker build
- `application-docker.properties` - Docker-specific configuration