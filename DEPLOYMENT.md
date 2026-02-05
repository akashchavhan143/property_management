# Deployment Guide - Production Checklist

## Pre-Deployment

### Backend Checklist

- [ ] **Code Review & Testing**
  - [ ] All tests passing
  - [ ] No hardcoded secrets in code
  - [ ] No debug logs in production code
  - [ ] JWT secret changed from default
  - [ ] CORS origins updated for production domain

- [ ] **Security**
  - [ ] HTTPS enabled
  - [ ] Database password strong (min 12 chars, special chars)
  - [ ] AWS credentials rotated
  - [ ] SQL injection tests passed
  - [ ] CSRF protection verified
  - [ ] Rate limiting configured (optional)

- [ ] **Database**
  - [ ] MySQL 8+ installed
  - [ ] Database created & user permissions set
  - [ ] Backup strategy documented
  - [ ] Connection pooling configured (hikari)
  - [ ] SSL connection enabled

- [ ] **Files & Storage**
  - [ ] AWS S3 bucket created
  - [ ] Bucket policy configured
  - [ ] CloudFront distribution (optional)
  - [ ] Upload limits configured
  - [ ] Cleanup jobs scheduled

- [ ] **Monitoring**
  - [ ] CloudWatch alarms set up
  - [ ] Error logging configured
  - [ ] Email notifications for errors (optional)

### Frontend Checklist

- [ ] **Build**
  - [ ] `npm run build` successful
  - [ ] No console errors/warnings
  - [ ] Bundle size analyzed
  - [ ] Environment variables configured

- [ ] **Performance**
  - [ ] Images optimized
  - [ ] CSS/JS minified
  - [ ] Code splitting configured
  - [ ] Lazy loading implemented

- [ ] **Security**
  - [ ] API URL uses HTTPS
  - [ ] No hardcoded API keys
  - [ ] CORS headers correct
  - [ ] CSP headers configured

- [ ] **SEO**
  - [ ] Meta tags in index.html
  - [ ] Open Graph tags added
  - [ ] Robots.txt configured
  - [ ] Sitemap.xml created

## Docker Deployment

### Backend Dockerfile

```dockerfile
# Build stage
FROM maven:3.8.4-openjdk-17 as builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=builder /app/target/property-management-backend-1.0.0.jar app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Frontend Dockerfile

```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: property_management
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build: ./backend
    environment:
      DB_HOST: mysql
      DB_PORT: 3306
      DB_NAME: property_management
      DB_USERNAME: root
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      AWS_S3_BUCKET: ${AWS_S3_BUCKET}
      AWS_REGION: ${AWS_REGION}
      AWS_ACCESS_KEY: ${AWS_ACCESS_KEY}
      AWS_SECRET_KEY: ${AWS_SECRET_KEY}
      SPRING_PROFILES_ACTIVE: prod
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

## AWS Deployment

### EC2 Setup

```bash
# SSH into instance
ssh -i key.pem ec2-user@instance-ip

# Install Java 17
sudo yum install java-17-amazon-corretto -y

# Install Maven
sudo yum install maven -y

# Install Git
sudo yum install git -y

# Clone repository
git clone https://github.com/yourusername/property-management.git
cd property-management

# Build backend
cd backend
mvn clean package

# Create systemd service
sudo tee /etc/systemd/system/property-app.service > /dev/null <<EOF
[Unit]
Description=Property Management Backend
After=network.target

[Service]
Type=simple
User=ec2-user
ExecStart=/usr/bin/java -jar /home/ec2-user/property-management/backend/target/property-management-backend-1.0.0.jar
EnvironmentFile=/home/ec2-user/.env
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF

# Start service
sudo systemctl enable property-app
sudo systemctl start property-app
```

### RDS MySQL Setup

```bash
# In AWS Console:
1. Create RDS MySQL 8.0 instance
2. Configure security group to allow EC2 instance
3. Create database: property_management
4. Note endpoint: property-db.xxxxx.amazonaws.com

# Connect from EC2
mysql -h property-db.xxxxx.amazonaws.com -u admin -p
CREATE DATABASE property_management;
```

### S3 Bucket Setup

```bash
# Create bucket
aws s3api create-bucket --bucket property-management-prod \
  --region us-east-1

# Block public access
aws s3api put-public-access-block --bucket property-management-prod \
  --public-access-block-configuration \
  "BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"

# Enable versioning
aws s3api put-bucket-versioning --bucket property-management-prod \
  --versioning-configuration Status=Enabled

# Configure CORS
aws s3api put-bucket-cors --bucket property-management-prod \
  --cors-configuration file://cors.json
```

### CloudFront Distribution

```bash
# Create distribution for S3 bucket
# In AWS Console:
1. CloudFront > Create Distribution
2. Origin: S3 bucket
3. Viewer Protocol Policy: Redirect HTTP to HTTPS
4. Cache Behavior: Compress objects automatically
5. Create
```

## Nginx Configuration (Frontend)

```nginx
# /etc/nginx/sites-available/property-app
server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;

    # Redirect HTTP to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name yourdomain.com www.yourdomain.com;

    # SSL certificates
    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

    # Security headers
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-XSS-Protection "1; mode=block" always;

    # Root directory
    root /var/www/property-app;
    index index.html;

    # SPA routing
    location / {
        try_files $uri /index.html;
    }

    # API proxy
    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Cache static assets
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # Gzip compression
    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
    gzip_min_length 1000;
}
```

## SSL Certificate (Let's Encrypt)

```bash
# Install Certbot
sudo yum install certbot python3-certbot-nginx -y

# Get certificate
sudo certbot certonly --standalone -d yourdomain.com -d www.yourdomain.com

# Auto-renewal
sudo systemctl enable certbot-renew.timer
sudo systemctl start certbot-renew.timer
```

## Post-Deployment

### Verification

```bash
# Check backend health
curl https://yourdomain.com/api/auth/me

# Check database connection
# View logs: tail -f /var/log/property-app.log

# Monitor resource usage
top
df -h
free -h
```

### Monitoring & Alerts

1. **CloudWatch Metrics**
   - CPU Utilization
   - Memory Usage
   - Network I/O
   - Error Rates

2. **Alarms**
   - High CPU (> 80%)
   - Database Connection Issues
   - Disk Space (< 20%)
   - Application Errors

3. **Backups**
   - Daily RDS snapshots
   - S3 versioning enabled
   - Log archival to S3 Glacier

### Rollback Plan

```bash
# Keep previous version available
tar -czf property-app-v1.0.0-backup.tar.gz /home/ec2-user/property-management

# Rollback if needed
tar -xzf property-app-v1.0.0-backup.tar.gz -C /
sudo systemctl restart property-app
```

## Performance Optimization

### Backend
- [ ] Database query optimization
- [ ] Connection pooling (Hikari)
- [ ] Caching strategy
- [ ] Load balancing (ALB)

### Frontend
- [ ] Code splitting
- [ ] Image optimization
- [ ] CDN (CloudFront)
- [ ] Service Workers

## Security Hardening

- [ ] DDoS protection (AWS Shield)
- [ ] WAF rules (AWS WAF)
- [ ] VPC configuration
- [ ] Security group rules
- [ ] IAM policies
- [ ] Encryption at rest & transit
