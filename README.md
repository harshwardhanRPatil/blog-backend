# Science Blog Backend - Spring Boot REST API

A complete Spring Boot backend for your science blog with JWT authentication, PostgreSQL database, and REST APIs.

## 🚀 Features

- ✅ JWT Authentication (Admin/User roles)
- ✅ CRUD operations for Articles
- ✅ Category management
- ✅ Archive functionality (articles by year)
- ✅ Search functionality
- ✅ View counter for articles
- ✅ PostgreSQL database
- ✅ CORS enabled for frontend integration

## 📋 Prerequisites

Before running this project, make sure you have:

1. **Java 17** or higher installed
2. **Maven** installed
3. **PostgreSQL** installed and running
4. **Git** (optional, for version control)

## 🛠️ Setup Instructions

### 1. Install PostgreSQL

**On Windows:**
- Download from https://www.postgresql.org/download/windows/
- Install with default settings
- Remember your password!

**On Mac:**
```bash
brew install postgresql@14
brew services start postgresql@14
```

**On Linux:**
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

### 2. Create Database

Open PostgreSQL command line (psql) or pgAdmin and run:

```sql
CREATE DATABASE blog_db;
```

### 3. Configure Application

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.username=YOUR_POSTGRES_USERNAME
spring.datasource.password=YOUR_POSTGRES_PASSWORD
```

Default PostgreSQL username is usually `postgres`.

### 4. Run the Application

**Using Maven:**
```bash
cd blog-backend
mvn clean install
mvn spring-boot:run
```

**Using IDE (IntelliJ/Eclipse):**
- Import project as Maven project
- Run `BlogApplication.java`

The server will start at: `http://localhost:8080`

## 🎯 Create Admin User

After the application starts, you need to create an admin user. You have two options:

### Option 1: Using Database Query

Connect to your database and run:

```sql
INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'admin',
    'admin@example.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- This is "admin123" hashed
    'ADMIN',
    CURRENT_TIMESTAMP
);
```

**Login credentials:**
- Username: `admin`
- Password: `admin123`

### Option 2: Using API (After First Run)

You can create a simple initialization class or use Postman to register and then manually update the role in database.

## 📡 API Endpoints

### Authentication Endpoints (No Auth Required)

#### Register User
```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
}
```

#### Login
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
    "username": "admin",
    "password": "admin123"
}
```

**Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "admin",
    "role": "ADMIN"
}
```

### Public Article Endpoints (No Auth Required)

#### Get All Published Articles
```http
GET http://localhost:8080/api/articles
```

#### Get Single Article by Slug
```http
GET http://localhost:8080/api/articles/quantum-computing-explained
```

#### Get Articles by Category
```http
GET http://localhost:8080/api/articles/category/1
```

#### Get Archive by Year
```http
GET http://localhost:8080/api/articles/archive/2024
```

#### Get All Archive Years
```http
GET http://localhost:8080/api/articles/archive/years
```

#### Search Articles
```http
GET http://localhost:8080/api/articles/search?keyword=quantum
```

### Category Endpoints

#### Get All Categories
```http
GET http://localhost:8080/api/categories
```

#### Get Category by Slug
```http
GET http://localhost:8080/api/categories/slug/nuclear-energy
```

### Admin Endpoints (Requires JWT Token)

For all admin endpoints, include the JWT token in the header:
```
Authorization: Bearer YOUR_JWT_TOKEN_HERE
```

#### Create Article
```http
POST http://localhost:8080/api/admin/articles
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
    "title": "Understanding Quantum Computing",
    "content": "Full article content here...",
    "excerpt": "A brief introduction to quantum computing",
    "author": "John Doe",
    "category": {
        "id": 1
    },
    "featuredImageUrl": "https://example.com/image.jpg",
    "isPublished": true,
    "tags": "quantum, computing, science"
}
```

#### Update Article
```http
PUT http://localhost:8080/api/admin/articles/1
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
    "title": "Updated Title",
    "content": "Updated content...",
    "isPublished": true
}
```

#### Delete Article
```http
DELETE http://localhost:8080/api/admin/articles/1
Authorization: Bearer YOUR_JWT_TOKEN
```

#### Create Category
```http
POST http://localhost:8080/api/categories
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
    "name": "Nuclear Energy",
    "description": "Articles about nuclear energy and technology"
}
```

## 🧪 Testing with Postman

1. **Login as Admin:**
   - POST to `/api/auth/login` with admin credentials
   - Copy the `token` from response

2. **Create Categories:**
   - Use the token to create categories like "Nuclear Energy", "Quantum Computing", etc.

3. **Create Articles:**
   - Use the token to create articles with the category IDs

4. **Test Public Endpoints:**
   - Try getting articles without token
   - Test search and archive functionality

## 📊 Database Tables

The application creates these tables automatically:

1. **users** - Stores user accounts (admin/regular users)
2. **categories** - Article categories
3. **articles** - Blog articles with content

## 🔐 Security Notes

- JWT tokens expire after 24 hours (configurable in `application.properties`)
- Passwords are encrypted using BCrypt
- Admin endpoints require ADMIN role
- CORS is configured for your GitHub Pages domain

## 🐛 Common Issues

### Issue: "Connection refused" to PostgreSQL
**Solution:** Make sure PostgreSQL is running:
```bash
# On Mac/Linux
sudo systemctl status postgresql

# On Windows
# Check Services app for PostgreSQL service
```

### Issue: "Access denied for user"
**Solution:** Check your database credentials in `application.properties`

### Issue: JWT token not working
**Solution:** Make sure you're including the token with "Bearer " prefix:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 📝 Next Steps

1. ✅ Set up PostgreSQL
2. ✅ Run the application
3. ✅ Create admin user
4. ✅ Test with Postman
5. ✅ Create categories for your blog
6. ✅ Create some sample articles
7. 🔄 Connect your frontend (GitHub Pages)

## 🌐 Connecting to Frontend

Update your frontend JavaScript to call these APIs:

```javascript
// Example: Fetch all articles
fetch('http://localhost:8080/api/articles')
    .then(response => response.json())
    .then(articles => {
        console.log(articles);
        // Display articles on your page
    });

// Example: Login
fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json'
    },
    body: JSON.stringify({
        username: 'admin',
        password: 'admin123'
    })
})
.then(response => response.json())
.then(data => {
    localStorage.setItem('token', data.token);
    console.log('Logged in!');
});
```

## 📦 Project Structure

```
blog-backend/
├── src/
│   ├── main/
│   │   ├── java/com/scienceblog/blog/
│   │   │   ├── BlogApplication.java
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── ArticleController.java
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── AuthController.java
│   │   │   │   └── CategoryController.java
│   │   │   ├── model/
│   │   │   │   ├── Article.java
│   │   │   │   ├── User.java
│   │   │   │   └── Category.java
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── security/
│   │   │   └── dto/
│   │   └── resources/
│   │       └── application.properties
└── pom.xml
```

## 💡 Tips

- Use slugs for SEO-friendly URLs (e.g., `/articles/quantum-computing` instead of `/articles/1`)
- The slug is auto-generated from the title if not provided
- View count increases automatically when article is accessed
- Archive feature groups articles by publication year

## 🤝 Need Help?

If you encounter any issues:
1. Check the console logs for error messages
2. Verify PostgreSQL is running
3. Ensure database credentials are correct
4. Check that port 8080 is not already in use

Good luck with your science blog! 🚀
