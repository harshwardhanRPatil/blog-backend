# Quick Reference Guide - Blog Backend API

## 🚀 Getting Started

### Prerequisites
- Java 17
- Maven
- PostgreSQL
- IDE (IntelliJ IDEA recommended)

### Configuration
Update `application.properties` with your database and JWT settings:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/blog_db
spring.datasource.username=your_username
spring.datasource.password=your_password
jwt.secret=your-secret-key-here
jwt.expiration=86400000
```

---

## 📚 API Quick Reference

### Authentication Flow

**1. Register User**
```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}

Response (200):
{
  "message": "User registered successfully: john_doe"
}
```

**2. Login User**
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}

Response (200):
{
  "token": "eyJhbGc...",
  "username": "john_doe",
  "role": "USER"
}
```

**3. Use Token in Requests**
```bash
GET /api/articles
Authorization: Bearer eyJhbGc...
```

---

## 📝 Articles Management

### Public Article Endpoints

**Get All Published Articles**
```bash
GET /api/articles
Response: List of published articles, newest first
```

**Get Article by Slug**
```bash
GET /api/articles/quantum-physics-explained
Response: Article object (view count incremented)
```

**Search Articles**
```bash
GET /api/articles/search?keyword=quantum
Response: List of matching articles from title and content
```

**Get Articles by Category**
```bash
GET /api/articles/category/1
Response: All published articles in category
```

**Get Archive Years**
```bash
GET /api/articles/archive/years
Response: [2024, 2023, 2022, ...]
```

**Get Articles from Year**
```bash
GET /api/articles/archive/2024
Response: All articles published in 2024
```

### Admin Article Endpoints

**Create Article** (Admin only)
```bash
POST /api/admin/articles
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Quantum Physics Explained",
  "content": "Article content here...",
  "excerpt": "Brief summary",
  "categoryId": 1,
  "author": "Dr. Jane Smith",
  "featuredImageUrl": "https://example.com/image.jpg",
  "isPublished": true,
  "tags": "physics, quantum, mechanics"
}

Response (200): Created article with generated slug
```

**Update Article** (Admin only)
```bash
PUT /api/admin/articles/1
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Updated Title",
  "content": "Updated content",
  "isPublished": true
}

Response (200): Updated article
```

**Delete Article** (Admin only)
```bash
DELETE /api/admin/articles/1
Authorization: Bearer {token}

Response (200): { "message": "Article deleted successfully" }
```

**Get All Articles** (Admin only)
```bash
GET /api/admin/articles
Authorization: Bearer {token}

Response (200): List of ALL articles (including unpublished)
```

---

## 📂 Categories Management

### Public Category Endpoints

**Get All Categories**
```bash
GET /api/categories
Response: List of all categories
```

**Get Category by ID**
```bash
GET /api/categories/1
Response: Category object or 404
```

**Get Category by Slug**
```bash
GET /api/categories/slug/physics
Response: Category object or 404
```

### Admin Category Endpoints

**Create Category** (Admin only)
```bash
POST /api/categories
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Physics",
  "description": "Articles about physics and quantum mechanics"
}

Response (200): Created category (slug auto-generated)
```

**Update Category** (Admin only)
```bash
PUT /api/categories/1
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Updated Physics",
  "description": "Updated description"
}

Response (200): Updated category
```

**Delete Category** (Admin only)
```bash
DELETE /api/categories/1
Authorization: Bearer {token}

Response (200): { "message": "Category deleted successfully" }
```

---

## 👤 Admin User Management

**Create Admin User** (Admin only)
```bash
POST /api/admin/users/create-admin
Authorization: Bearer {token}
Content-Type: application/json

{
  "username": "admin_user",
  "email": "admin@example.com",
  "password": "strong_password_123"
}

Response (200): { "message": "Admin created successfully: admin_user" }
```

---

## 🔐 Authentication & Authorization

### User Roles

| Role | Permissions |
|------|-------------|
| USER | Read published articles, search, view by category |
| ADMIN | Full CRUD on articles and categories, create other admins |

### JWT Token Flow

1. User logs in → Server generates JWT token
2. Client stores token (localStorage, sessionStorage)
3. Client sends token in Authorization header
4. Server validates token in JwtAuthFilter
5. Request proceeds if token is valid
6. Token expires after configured duration

### Token Headers Format
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 🗄️ Database Schema

### Articles Table
```sql
CREATE TABLE articles (
  id BIGSERIAL PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  slug VARCHAR(255) UNIQUE NOT NULL,
  content TEXT NOT NULL,
  excerpt TEXT,
  category_id BIGINT,
  author VARCHAR(255),
  featured_image_url TEXT,
  published_date TIMESTAMP,
  updated_date TIMESTAMP,
  is_published BOOLEAN DEFAULT false,
  view_count INTEGER DEFAULT 0,
  tags TEXT
);
```

### Categories Table
```sql
CREATE TABLE categories (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) UNIQUE NOT NULL,
  slug VARCHAR(255) UNIQUE NOT NULL,
  description TEXT
);
```

### Users Table
```sql
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(255) UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) DEFAULT 'USER',
  created_date TIMESTAMP
);
```

---

## 🛠️ Common Operations

### Create Initial Admin User

Use the SQL files provided:
```bash
# Initialize database
psql -U username -d blog_db -f init-data.sql

# Add admin user
psql -U username -d blog_db -f add-admin-users.sql
```

### Generate JWT Secret

For production, generate a secure secret:
```bash
# Using OpenSSL
openssl rand -base64 32

# Using Java
java -cp . -c "System.out.println(java.util.Base64.getEncoder().encodeToString(new byte[32]))"
```

### Test with Postman

Use the provided Postman collection:
- Import `blog-backend/postman-collection.json` in Postman
- Set `{{baseUrl}}` variable: `http://localhost:8080`
- Set `{{token}}` variable with JWT from login response
- All admin endpoints require token in Authorization header

---

## 🐛 Common Issues & Solutions

### Issue: "Unauthorized" on Admin Endpoints
**Solution**: 
- Verify token is included in Authorization header
- Verify user has ADMIN role (check in database)
- Verify token hasn't expired

### Issue: "Username already exists"
**Solution**:
- Use unique username for registration
- Check if user already registered in database

### Issue: "Category not found"
**Solution**:
- Verify category ID exists
- Check category is created before creating articles

### Issue: CORS Error in Frontend
**Solution**:
- Verify frontend origin is in SecurityConfig allowed origins
- Check OPTIONS request is allowed
- Verify Credentials are included in frontend requests

### Issue: View Count Not Incrementing
**Solution**:
- View count only increments for published articles
- Verify `isPublished` is true
- Check article exists with correct slug

---

## 📊 Class Hierarchy

```
BlogApplication (Main)
├── Controllers
│   ├── ArticleController (Public)
│   ├── AuthController (Public)
│   ├── AdminController (Admin)
│   └── AdminManagementController (Admin)
├── Services
│   ├── ArticleService
│   ├── CategoryService
│   ├── UserService
│   └── JwtService
├── Models
│   ├── Article
│   ├── Category
│   └── User
├── Repositories
│   ├── ArticleRepository
│   ├── CategoryRepository
│   └── UserRepository
├── Security
│   ├── JwtAuthFilter
│   ├── UserDetailsServiceImpl
│   └── SecurityConfig
└── DTOs
    ├── LoginRequest
    ├── LoginResponse
    └── RegisterRequest
```

---

## 🔍 Important Methods Reference

### ArticleService
```java
// Public methods
getAllPublishedArticles()          // Get all published articles
getArticleBySlug(slug)            // Get by slug + increment view
getArticlesByCategory(id)         // Filter by category
getArchiveByYear(year)            // Get by year
getArchiveYears()                 // Get available years
searchArticles(keyword)           // Search functionality

// Admin methods
getAllArticles()                  // Get all (including unpublished)
createArticle(article)            // Create with auto-slug
updateArticle(id, article)        // Update with timestamp
deleteArticle(id)                 // Delete article
```

### CategoryService
```java
getAllCategories()                // Get all categories
getCategoryById(id)               // Get by ID
getCategoryBySlug(slug)           // Get by slug
createCategory(category)          // Create category
updateCategory(id, category)      // Update category
deleteCategory(id)                // Delete category
```

### UserService
```java
registerUser(request)             // User registration
loginUser(request)                // Login + token generation
createAdmin(username, email, pw)  // Create admin user
```

---

## 📚 Response Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request successful |
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Missing/invalid token |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource doesn't exist |
| 500 | Server Error - Backend issue |

---

## 🚢 Deployment Checklist

- [ ] Update database connection string
- [ ] Generate new JWT secret key
- [ ] Set appropriate JWT expiration time
- [ ] Update CORS allowed origins for production domain
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate` (don't auto-create)
- [ ] Enable HTTPS on all endpoints
- [ ] Set up database backups
- [ ] Configure logging
- [ ] Set up monitoring and alerts
- [ ] Run security tests
- [ ] Verify admin user creation process

---

## 📖 Documentation Files

- `CODE_DOCUMENTATION_SUMMARY.md` - Complete detailed documentation
- `QUICK_START.md` - Quick setup guide
- `POSTMAN_TESTING_GUIDE.md` - Postman testing instructions
- `README.md` - Project overview
- `ADD_ADMIN_GUIDE.md` - Admin user creation guide

---

## 💡 Tips & Tricks

1. **Slug Generation**: Slugs are auto-generated from title/name if not provided
2. **View Counting**: View count only increments for published articles via public endpoint
3. **Timestamps**: Published and updated dates are automatically managed
4. **Search**: Full-text search works on both title and content
5. **Categories**: Articles can be filtered by category
6. **Tags**: Use comma-separated values for article tags
7. **Featured Images**: Can store any image URL in featuredImageUrl field
8. **Drafts**: Set isPublished=false to create draft articles (admin only visible)

---

**Last Updated**: February 2026
**Version**: 1.0.0
**Status**: Fully Documented

