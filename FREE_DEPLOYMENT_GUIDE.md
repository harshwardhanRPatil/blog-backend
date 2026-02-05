# 🚀 FREE DEPLOYMENT GUIDE FOR BLOG BACKEND API

## Overview
Deploy your Spring Boot Blog Backend API for FREE using popular cloud platforms. This guide covers multiple free options.

---

## 📋 FREE DEPLOYMENT OPTIONS

### 1. **Heroku** (Most Popular - Free Tier Ending)
**Status**: Free tier ending Nov 2022, now paid only
**Cost**: Paid plans starting $7/month

### 2. **Railway.app** ⭐ RECOMMENDED
**Status**: Free tier available
**Cost**: Free $5/month credit (sufficient for small project)
**Pros**: Easy deployment, PostgreSQL included, GitHub integration

### 3. **Render** ⭐ RECOMMENDED
**Status**: Free tier available
**Cost**: FREE for basic deployments
**Pros**: Easy to use, free tier with limitations, PostgreSQL available

### 4. **PythonAnywhere / AWS Free Tier** (Limited)
**Cost**: Free for 12 months (AWS)
**Complexity**: Higher setup required

### 5. **DigitalOcean App Platform**
**Status**: Free tier available
**Cost**: $5/month minimum
**Pros**: Simple setup, good documentation

---

## 🎯 RECOMMENDED: Deploy on Render (Completely FREE)

### Why Render?
✅ Completely FREE tier available
✅ Easy GitHub integration
✅ Automatic deployments
✅ PostgreSQL database included
✅ No credit card needed (for free tier)
✅ Perfect for small projects

---

## 📝 CHANGES NEEDED FOR DEPLOYMENT

### 1. **application.properties Configuration**

Update your `application.properties` to use environment variables:

**Current (Development):**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/blog_db
spring.datasource.username=postgres
spring.datasource.password=yourpassword
jwt.secret=your-secret-key
jwt.expiration=86400000
```

**For Deployment (Production):**
```properties
# Database Configuration - Uses Environment Variables
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USER}
spring.datasource.password=${DATABASE_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# JWT Configuration - Uses Environment Variables
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}

# Server Configuration
server.port=${PORT:8080}
server.servlet.context-path=/

# Logging
logging.level.root=INFO
logging.level.com.scienceblog=DEBUG
```

### 2. **Create System.properties file** (for Java version specification)

**File**: `system.properties` (in project root)
```properties
java.runtime.version=17
maven.version=3.8.1
```

### 3. **Update pom.xml** (if not already configured)

Ensure you have:
```xml
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
```

### 4. **Create Procfile** (for Heroku/Render)

**File**: `Procfile` (in project root)
```
web: java -Dserver.port=$PORT -jar target/blog-backend-0.0.1-SNAPSHOT.jar
```

### 5. **Update SecurityConfig** (Allow CORS for your domain)

```java
// In SecurityConfig.java, update CORS configuration:
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    
    // In production, use your actual domain
    configuration.setAllowedOrigins(Arrays.asList(
        "http://localhost:3000",           // Local development
        "http://localhost:8080",
        System.getenv("FRONTEND_URL") != null ? System.getenv("FRONTEND_URL") : "http://localhost:3000",
        "https://yourdomain.com",          // Your production domain
        "https://www.yourdomain.com"
    ));
    
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

---

## 🚀 STEP-BY-STEP DEPLOYMENT ON RENDER

### Step 1: Prepare Your Code

1. **Update application.properties** (as shown above)
2. **Create system.properties** file
3. **Create Procfile**
4. **Commit to GitHub**:
```bash
git add .
git commit -m "Prepare for production deployment"
git push origin main
```

### Step 2: Create Render Account

1. Go to https://render.com
2. Sign up with GitHub account
3. Connect your GitHub repository

### Step 3: Create PostgreSQL Database on Render

1. Dashboard → New +
2. Select "PostgreSQL"
3. Fill in details:
   - **Name**: blog-database
   - **Database**: blog_db
   - **User**: postgres
   - **Region**: Choose closest to you
4. Click Create
5. **Copy the connection string** - You'll need it

### Step 4: Deploy Backend Service

1. Dashboard → New +
2. Select "Web Service"
3. Connect to your GitHub repository
4. Fill in details:
   - **Name**: blog-backend
   - **Environment**: Java
   - **Build Command**: `./mvnw clean package`
   - **Start Command**: `java -jar target/blog-backend-0.0.1-SNAPSHOT.jar`
   - **Region**: Same as database
5. Click "Advanced" and add Environment Variables:

   ```
   DATABASE_URL = your_postgres_connection_url
   DATABASE_USER = postgres
   DATABASE_PASSWORD = your_password
   JWT_SECRET = your-super-secret-jwt-key-at-least-32-characters
   JWT_EXPIRATION = 86400000
   PORT = 8080
   ```

6. Click "Create Web Service"
7. **Wait for deployment** (5-10 minutes)

### Step 5: Test Your Deployment

```bash
# After deployment completes, you'll get a URL like:
# https://blog-backend-xxxxx.onrender.com

# Test the API:
curl https://blog-backend-xxxxx.onrender.com/api/articles
```

---

## 🚀 ALTERNATIVE: Deploy on Railway.app

### Step 1: Create Account

1. Go to https://railway.app
2. Sign up with GitHub

### Step 2: Create Project

1. Click "Create Project"
2. Select "Deploy from GitHub repo"
3. Connect your repository

### Step 3: Add PostgreSQL Database

1. In project, click "Add"
2. Select "PostgreSQL"
3. Railway will automatically set environment variables

### Step 4: Configure Backend Service

1. Click "New" → "GitHub Repo"
2. Select your blog-backend repo
3. Add Environment Variables:
   ```
   JWT_SECRET = your-secret-key
   JWT_EXPIRATION = 86400000
   ```
4. Railway will auto-detect Java and deploy

### Step 5: Get Your URL

Railway will provide a public URL automatically.

---

## 📝 REQUIRED FILE CHANGES CHECKLIST

### Files to Create:

✅ **system.properties**
```properties
java.runtime.version=17
maven.version=3.8.1
```

✅ **Procfile**
```
web: java -Dserver.port=$PORT -jar target/blog-backend-0.0.1-SNAPSHOT.jar
```

### Files to Modify:

✅ **application.properties** - Add environment variable support
✅ **pom.xml** - Ensure Java 17 is configured
✅ **SecurityConfig.java** - Update CORS to use environment variables

---

## 🔧 ENVIRONMENT VARIABLES NEEDED

When deploying, set these environment variables:

| Variable | Value | Example |
|----------|-------|---------|
| `DATABASE_URL` | PostgreSQL connection string | `jdbc:postgresql://hostname:5432/blog_db` |
| `DATABASE_USER` | Database username | `postgres` |
| `DATABASE_PASSWORD` | Database password | `yourpassword` |
| `JWT_SECRET` | Secret key for JWT | `your-super-secret-key-minimum-32-chars` |
| `JWT_EXPIRATION` | Token expiration (ms) | `86400000` (24 hours) |
| `PORT` | Server port | `8080` |
| `FRONTEND_URL` | Your frontend URL | `https://yourdomain.com` |

---

## 🔑 GENERATE SECURE JWT_SECRET

```bash
# Generate a secure random key (32+ characters)
openssl rand -base64 32

# Or in Java:
java -jar -c "System.out.println(java.util.Base64.getEncoder().encodeToString(new byte[32]))"
```

---

## 📊 COST COMPARISON

| Platform | Free Tier | Cost | Database |
|----------|-----------|------|----------|
| **Render** | Yes | FREE | Included |
| **Railway** | Yes | FREE ($5/month credit) | PostgreSQL free |
| **Heroku** | No (Ended) | $7+/month | Paid |
| **AWS** | 12 months free | Free tier then paid | RDS included |
| **DigitalOcean** | Limited | $5/month | Separate cost |

---

## 🔍 DATABASE CONNECTION STRING FORMAT

### PostgreSQL Connection String:
```
jdbc:postgresql://hostname:port/database_name
```

### Example:
```
jdbc:postgresql://localhost:5432/blog_db
```

### For Render/Railway:
```
postgres://username:password@hostname:5432/database_name
```

---

## 🚨 COMMON ISSUES & SOLUTIONS

### 1. **Deployment Fails - Java Version**
**Problem**: "Java version not found"
**Solution**: 
- Add `system.properties` file
- Ensure pom.xml has Java 17 configuration
- Render automatically detects from pom.xml

### 2. **Database Connection Failed**
**Problem**: "Could not connect to database"
**Solution**:
- Verify DATABASE_URL is correct
- Check DATABASE_USER and DATABASE_PASSWORD
- Ensure environment variables are set in platform

### 3. **CORS Errors**
**Problem**: "CORS policy blocked request"
**Solution**:
- Update SecurityConfig with your domain
- Add environment variable for FRONTEND_URL
- Test with `curl -H "Origin: your-domain"` to verify

### 4. **Free Tier Timeout**
**Problem**: "Application unresponsive"
**Solution**:
- Free tier may have sleep/wake delays
- Upgrade to paid tier if needed
- Use health check endpoint for monitoring

---

## 📱 MOBILE/DESKTOP APP CORS

If using from mobile/desktop:

```java
// Allow all origins (not recommended for production)
configuration.setAllowedOrigins(Arrays.asList("*"));

// Or allow specific protocol
configuration.setAllowCredentials(false); // Required for "*"
```

---

## 🔐 SECURITY CHECKLIST BEFORE DEPLOY

- [ ] JWT_SECRET is strong (32+ characters)
- [ ] DATABASE_PASSWORD is secure
- [ ] CORS origins restricted to your domain
- [ ] SSL/HTTPS enabled (automatic on Render/Railway)
- [ ] Database backup configured
- [ ] Logging level appropriate (INFO, not DEBUG)
- [ ] No hardcoded secrets in code
- [ ] Environment variables used for all config
- [ ] Database user has limited permissions
- [ ] Monitoring/alerts configured

---

## 🧪 TEST AFTER DEPLOYMENT

```bash
# Get your deployment URL from platform
URL="https://your-deployed-url.onrender.com"

# Test health check
curl $URL/api/articles

# Test register
curl -X POST $URL/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","password":"pass123"}'

# Test login
curl -X POST $URL/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"pass123"}'
```

---

## 📞 PLATFORM SPECIFIC NOTES

### Render
- Free tier: 750 hours/month (enough for always-on)
- Auto-deploys from GitHub
- Includes SSL certificate
- Database backups: Paid feature
- No sleep/wake cycle on paid tier

### Railway
- $5/month free credit
- PostgreSQL included in free tier
- Generous free tier for testing
- GitHub integration automatic
- Metrics and logs included

### Heroku (Legacy - Not Free)
- Free tier discontinued Nov 2022
- Now requires paid plan ($7+/month)
- For reference/migration purposes

---

## 🎯 NEXT STEPS

1. **Choose a platform** → Render or Railway (both FREE)
2. **Create necessary files** → system.properties, Procfile
3. **Update application.properties** → Use environment variables
4. **Push to GitHub** → Commit all changes
5. **Create account on platform** → Render or Railway
6. **Deploy** → Connect GitHub repo
7. **Set environment variables** → In platform dashboard
8. **Test API** → Use provided URL
9. **Configure domain** → (Optional) Add custom domain
10. **Monitor** → Check logs for issues

---

## 💡 RECOMMENDED DEPLOYMENT PATH

**For Complete Beginners:**
```
Render (Easiest + FREE)
  ↓
Simple GitHub integration
  ↓
Auto-deploys on push
  ↓
Free database included
  ↓
Your API live in 5 minutes
```

**For More Control:**
```
Railway (More features + FREE)
  ↓
Better dashboard
  ↓
More flexibility
  ↓
Better for scaling later
```

---

## 📚 USEFUL LINKS

- [Render Deployment Docs](https://render.com/docs)
- [Railway Deployment Docs](https://docs.railway.app)
- [Spring Boot Production Deployment](https://spring.io/guides/gs/spring-boot/)
- [PostgreSQL Connection Strings](https://www.postgresql.org/docs/current/libpq-connect-string.html)

---

**Last Updated**: February 5, 2026
**Status**: Production Ready
**Recommended Platform**: Render (Completely FREE)

