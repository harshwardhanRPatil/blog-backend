# 🚀 Quick Start Guide

Get your Science Blog backend running in 5 minutes!

## Step 1: Install PostgreSQL

### Windows
1. Download from: https://www.postgresql.org/download/windows/
2. Run installer, use default settings
3. Set password (remember it!) → Example: `postgres`

### Mac
```bash
brew install postgresql@14
brew services start postgresql@14
```

### Linux
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

## Step 2: Create Database

Open **pgAdmin** or **psql** terminal:

```sql
CREATE DATABASE blog_db;
```

## Step 3: Configure Application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD_HERE
```

## Step 4: Run the Application

```bash
# Navigate to project directory
cd blog-backend

# Build and run
mvn clean install
mvn spring-boot:run
```

Server will start at: **http://localhost:8080**

## Step 5: Create Admin User

### Method 1: Using Database (Recommended)

Open pgAdmin or psql and run:

```sql
INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'admin',
    'admin@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'ADMIN',
    CURRENT_TIMESTAMP
);
```

**Login credentials:**
- Username: `admin`
- Password: `admin123`

### Method 2: Run the Complete Setup Script

Run the entire `init-data.sql` file which creates:
- Admin user
- Sample categories
- Sample articles

```bash
psql -U postgres -d blog_db -f init-data.sql
```

## Step 6: Test the API

### Using Browser

Visit: http://localhost:8080/api/articles

You should see an empty array `[]` (no articles yet)

### Using Postman

1. Import `postman-collection.json` into Postman
2. Run the **Login** request
3. Token will be saved automatically
4. Try other requests!

### Using curl

```bash
# Test public endpoint
curl http://localhost:8080/api/articles

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

## Step 7: Create Your First Article

1. Login to get JWT token
2. Use the token to create a category
3. Use the token to create an article

**Example: Create Category**
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nuclear Energy",
    "description": "Articles about nuclear energy"
  }'
```

**Example: Create Article**
```bash
curl -X POST http://localhost:8080/api/admin/articles \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Understanding Nuclear Fusion",
    "content": "<p>Nuclear fusion is...</p>",
    "excerpt": "An intro to fusion",
    "author": "Your Name",
    "category": {"id": 1},
    "isPublished": true,
    "tags": "nuclear, fusion, energy"
  }'
```

## 🎉 You're Done!

Your backend is now running and ready to connect to your frontend!

## Next Steps

1. ✅ Run `init-data.sql` for sample data
2. ✅ Import Postman collection for easy testing
3. ✅ Connect your frontend to the API
4. ✅ Start creating your science articles!

## 🔥 Common Commands

```bash
# Start application
mvn spring-boot:run

# Build JAR file
mvn clean package

# Run tests
mvn test

# Clean build
mvn clean install
```

## 📞 Need Help?

Check `README.md` for detailed documentation and troubleshooting!

---

**Default Admin Credentials:**
- Username: `admin`
- Password: `admin123`
- ⚠️ Change this in production!
