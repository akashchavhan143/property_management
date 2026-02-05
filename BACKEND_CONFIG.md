# Backend Environment Configuration

## Development Environment

```properties
# Server
server.port=8080
server.servlet.context-path=/api/v1

# Database - Local MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/property_management
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# JWT
jwt.secret=devSecretKeyChangeInProduction123456789012345
jwt.expiration=86400000
jwt.refresh.expiration=604800000

# File Upload - Local Storage
file.upload.dir=/uploads
file.max.size=10485760

# AWS S3 - Not required for dev
aws.s3.bucket-name=property-management-bucket
aws.s3.region=us-east-1
aws.s3.access-key=
aws.s3.secret-key=

# Environment Flag
app.env=dev

# Logging
logging.level.root=INFO
logging.level.com.propertymanagement=DEBUG
logging.level.org.springframework.security=DEBUG
```

## Production Environment

```properties
# Server
server.port=8080
server.servlet.context-path=/api/v1
server.compression.enabled=true

# Database - AWS RDS or Cloud MySQL
spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useSSL=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# JWT - MUST CHANGE
jwt.secret=${JWT_SECRET}
jwt.expiration=86400000
jwt.refresh.expiration=604800000

# File Upload - AWS S3
file.upload.dir=/var/uploads
file.max.size=10485760

# AWS S3 Production
aws.s3.bucket-name=${AWS_S3_BUCKET}
aws.s3.region=${AWS_REGION}
aws.s3.access-key=${AWS_ACCESS_KEY}
aws.s3.secret-key=${AWS_SECRET_KEY}

# Environment Flag
app.env=prod

# Logging - Production
logging.level.root=WARN
logging.level.com.propertymanagement=INFO
logging.level.org.springframework.security=WARN
```

## Environment Variables (Production)

Set these in your hosting platform (AWS, Azure, etc):

```bash
# Database
DB_HOST=your-db-host.rds.amazonaws.com
DB_PORT=3306
DB_NAME=property_management
DB_USERNAME=dbadmin
DB_PASSWORD=SecurePassword123!

# JWT Secret (Generate strong random key)
JWT_SECRET=your_very_secure_random_key_minimum_32_characters_long_123456789

# AWS S3
AWS_S3_BUCKET=property-management-prod-bucket
AWS_REGION=us-east-1
AWS_ACCESS_KEY=AKIAIOSFODNN7EXAMPLE
AWS_SECRET_KEY=wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY
```

## MySQL Setup Scripts

```sql
-- Create Database
CREATE DATABASE property_management;

-- Create User (optional)
CREATE USER 'pm_user'@'localhost' IDENTIFIED BY 'SecurePassword123!';
GRANT ALL PRIVILEGES ON property_management.* TO 'pm_user'@'localhost';
FLUSH PRIVILEGES;

-- Verify connection
SELECT 1;
```

## Spring Boot Profiles

Run with specific profile:

```bash
# Development
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=default"

# Production
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"

# Or with JAR
java -jar app.jar --spring.profiles.active=prod
```

## Configuration Priority

Spring Boot loads in this order:
1. application.properties (base)
2. application-{profile}.properties (overrides)
3. Environment variables (highest priority)

Example: `${DB_USERNAME}` will use environment variable if set, otherwise falls back to .properties file value.
