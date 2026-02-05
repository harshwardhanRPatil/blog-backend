# 🌐 API URL REFERENCE GUIDE

## Complete URL Reference for All Endpoints

**Base URL**: `http://localhost:8080` (for local development)
**API Prefix**: `/api`

---

## 📋 TABLE OF CONTENTS

1. [Authentication Endpoints](#authentication-endpoints)
2. [Article Endpoints](#article-endpoints)
3. [Category Endpoints](#category-endpoints)
4. [Admin Article Endpoints](#admin-article-endpoints)
5. [Admin User Management](#admin-user-management)
6. [URL Format Legend](#url-format-legend)

---

## 🔐 Authentication Endpoints

### Public Endpoints - No Authorization Required

#### 1. Register New User
```
Method:  POST
URL:     /api/auth/register
Full:    http://localhost:8080/api/auth/register

Request Body:
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}

Response (200 OK):
"User registered successfully: john_doe"

Error (400):
"Username already exists" or "Email already exists"
```

#### 2. Login User
```
Method:  POST
URL:     /api/auth/login
Full:    http://localhost:8080/api/auth/login

Request Body:
{
  "username": "john_doe",
  "password": "password123"
}

Response (200 OK):
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "role": "USER"
}

Error (400):
"Invalid username or password"
```

---

## 📰 Article Endpoints

### Public Endpoints - No Authorization Required

#### 1. Get All Published Articles
```
Method:  GET
URL:     /api/articles
Full:    http://localhost:8080/api/articles

Query Parameters: None

Response (200 OK):
[
  {
    "id": 1,
    "title": "Quantum Physics Explained",
    "slug": "quantum-physics-explained",
    "content": "...",
    "author": "Dr. Jane Smith",
    "isPublished": true,
    "viewCount": 150,
    ...
  },
  ...
]
```

#### 2. Get Article by Slug
```
Method:  GET
URL:     /api/articles/{slug}
Example: /api/articles/quantum-physics-explained
Full:    http://localhost:8080/api/articles/quantum-physics-explained

Query Parameters: None
Path Parameters:
  slug (String) - URL-friendly article identifier

Response (200 OK):
{
  "id": 1,
  "title": "Quantum Physics Explained",
  "slug": "quantum-physics-explained",
  "content": "...",
  "viewCount": 151,  // Incremented automatically
  ...
}

Error (404 Not Found):
If article slug doesn't exist
```

#### 3. Get Articles by Category
```
Method:  GET
URL:     /api/articles/category/{categoryId}
Example: /api/articles/category/1
Full:    http://localhost:8080/api/articles/category/1

Query Parameters: None
Path Parameters:
  categoryId (Long) - Category ID to filter articles

Response (200 OK):
[
  {
    "id": 1,
    "title": "Article in Category",
    "category": {
      "id": 1,
      "name": "Physics",
      "slug": "physics"
    },
    ...
  },
  ...
]
```

#### 4. Get Articles from Specific Year (Archive)
```
Method:  GET
URL:     /api/articles/archive/{year}
Example: /api/articles/archive/2024
Full:    http://localhost:8080/api/articles/archive/2024

Query Parameters: None
Path Parameters:
  year (Integer) - Year to filter articles (e.g., 2024, 2023)

Response (200 OK):
[
  {
    "id": 1,
    "title": "Article from 2024",
    "publishedDate": "2024-05-15T10:30:00",
    ...
  },
  ...
]
```

#### 5. Get Available Archive Years
```
Method:  GET
URL:     /api/articles/archive/years
Full:    http://localhost:8080/api/articles/archive/years

Query Parameters: None

Response (200 OK):
[2024, 2023, 2022, 2021]
```

#### 6. Search Articles by Keyword
```
Method:  GET
URL:     /api/articles/search?keyword={keyword}
Example: /api/articles/search?keyword=quantum
Full:    http://localhost:8080/api/articles/search?keyword=quantum

Query Parameters:
  keyword (String) - Search term to find in title and content

Response (200 OK):
[
  {
    "id": 1,
    "title": "Quantum Physics Explained",
    "content": "Contains 'quantum' in content",
    ...
  },
  ...
]
```

---

## 🏷️ Category Endpoints

### Public Endpoints - No Authorization Required

#### 1. Get All Categories
```
Method:  GET
URL:     /api/categories
Full:    http://localhost:8080/api/categories

Query Parameters: None

Response (200 OK):
[
  {
    "id": 1,
    "name": "Physics",
    "slug": "physics",
    "description": "Articles about physics..."
  },
  ...
]
```

#### 2. Get Category by ID
```
Method:  GET
URL:     /api/categories/{id}
Example: /api/categories/1
Full:    http://localhost:8080/api/categories/1

Query Parameters: None
Path Parameters:
  id (Long) - Category ID

Response (200 OK):
{
  "id": 1,
  "name": "Physics",
  "slug": "physics",
  "description": "Articles about physics..."
}

Error (404 Not Found):
If category ID doesn't exist
```

#### 3. Get Category by Slug
```
Method:  GET
URL:     /api/categories/slug/{slug}
Example: /api/categories/slug/physics
Full:    http://localhost:8080/api/categories/slug/physics

Query Parameters: None
Path Parameters:
  slug (String) - URL-friendly category slug

Response (200 OK):
{
  "id": 1,
  "name": "Physics",
  "slug": "physics",
  "description": "Articles about physics..."
}

Error (404 Not Found):
If category slug doesn't exist
```

### Admin Endpoints - Requires ADMIN Role

#### 4. Create Category
```
Method:  POST
URL:     /api/categories
Full:    http://localhost:8080/api/categories

Headers:
  Authorization: Bearer {jwt_token}
  Content-Type: application/json

Request Body:
{
  "name": "Biology",
  "description": "Articles about biology and life sciences"
}

Response (200 OK):
{
  "id": 2,
  "name": "Biology",
  "slug": "biology",  // Auto-generated
  "description": "Articles about biology and life sciences"
}

Error (400):
"Error creating category: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

#### 5. Update Category
```
Method:  PUT
URL:     /api/categories/{id}
Example: /api/categories/1
Full:    http://localhost:8080/api/categories/1

Headers:
  Authorization: Bearer {jwt_token}
  Content-Type: application/json

Path Parameters:
  id (Long) - Category ID to update

Request Body:
{
  "name": "Advanced Physics",
  "description": "Updated description"
}

Response (200 OK):
{
  "id": 1,
  "name": "Advanced Physics",
  "slug": "physics",
  "description": "Updated description"
}

Error (400):
"Error updating category: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

#### 6. Delete Category
```
Method:  DELETE
URL:     /api/categories/{id}
Example: /api/categories/1
Full:    http://localhost:8080/api/categories/1

Headers:
  Authorization: Bearer {jwt_token}

Path Parameters:
  id (Long) - Category ID to delete

Response (200 OK):
"Category deleted successfully"

Error (400):
"Error deleting category: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

---

## 📝 Admin Article Endpoints

### Admin-Only Endpoints - Requires ADMIN Role

#### 1. Get All Articles (Including Unpublished)
```
Method:  GET
URL:     /api/admin/articles
Full:    http://localhost:8080/api/admin/articles

Headers:
  Authorization: Bearer {jwt_token}

Response (200 OK):
[
  {
    "id": 1,
    "title": "Draft Article",
    "isPublished": false,  // Can include drafts
    ...
  },
  {
    "id": 2,
    "title": "Published Article",
    "isPublished": true,
    ...
  },
  ...
]

Error (403 Forbidden):
If user doesn't have ADMIN role
```

#### 2. Create Article
```
Method:  POST
URL:     /api/admin/articles
Full:    http://localhost:8080/api/admin/articles

Headers:
  Authorization: Bearer {jwt_token}
  Content-Type: application/json

Request Body:
{
  "title": "Quantum Physics Explained",
  "content": "Detailed article content here...",
  "excerpt": "Brief summary of the article",
  "categoryId": 1,
  "author": "Dr. Jane Smith",
  "featuredImageUrl": "https://example.com/image.jpg",
  "isPublished": true,
  "tags": "physics, quantum, mechanics"
}

Response (200 OK):
{
  "id": 5,
  "title": "Quantum Physics Explained",
  "slug": "quantum-physics-explained",  // Auto-generated
  "content": "Detailed article content here...",
  "publishedDate": "2024-02-05T10:30:00",
  "isPublished": true,
  ...
}

Error (400):
"Error creating article: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

#### 3. Update Article
```
Method:  PUT
URL:     /api/admin/articles/{id}
Example: /api/admin/articles/1
Full:    http://localhost:8080/api/admin/articles/1

Headers:
  Authorization: Bearer {jwt_token}
  Content-Type: application/json

Path Parameters:
  id (Long) - Article ID to update

Request Body:
{
  "title": "Updated Title",
  "content": "Updated content",
  "excerpt": "Updated excerpt",
  "isPublished": true
}

Response (200 OK):
{
  "id": 1,
  "title": "Updated Title",
  "content": "Updated content",
  "updatedDate": "2024-02-05T11:45:00",  // Auto-updated
  ...
}

Error (400):
"Error updating article: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

#### 4. Delete Article
```
Method:  DELETE
URL:     /api/admin/articles/{id}
Example: /api/admin/articles/1
Full:    http://localhost:8080/api/admin/articles/1

Headers:
  Authorization: Bearer {jwt_token}

Path Parameters:
  id (Long) - Article ID to delete

Response (200 OK):
"Article deleted successfully"

Error (400):
"Error deleting article: ..."

Error (403 Forbidden):
If user doesn't have ADMIN role
```

---

## 👥 Admin User Management

### Admin-Only Endpoints - Requires ADMIN Role

#### 1. Create Admin User
```
Method:  POST
URL:     /api/admin/users/create-admin
Full:    http://localhost:8080/api/admin/users/create-admin

Headers:
  Authorization: Bearer {jwt_token}
  Content-Type: application/json

Request Body:
{
  "username": "admin_user",
  "email": "admin@example.com",
  "password": "strong_admin_password_123"
}

Response (200 OK):
"Admin created successfully: admin_user"

Error (400):
"Error creating admin: Username already exists" or "Error creating admin: Email already exists"

Error (403 Forbidden):
If user doesn't have ADMIN role
```

---

## 🔤 URL Format Legend

### URL Structure
```
HTTP_METHOD BASE_URL/api/RESOURCE/{PATH_VARIABLE}?query_param=value

Example:
GET http://localhost:8080/api/articles/quantum-physics-explained
POST http://localhost:8080/api/admin/articles
```

### HTTP Methods
| Method | Purpose | Use Case |
|--------|---------|----------|
| GET | Retrieve data | Fetching articles, categories |
| POST | Create data | Registering users, creating articles |
| PUT | Update data | Modifying existing articles/categories |
| DELETE | Remove data | Deleting articles/categories |

### Path Parameters (in URLs)
```
{id}       - Numeric ID (e.g., 1, 2, 3)
{slug}     - Text slug (e.g., quantum-physics-explained)
{year}     - Year number (e.g., 2024, 2023)
{categoryId} - Numeric category ID (e.g., 1)
```

### Query Parameters (after ?)
```
?keyword=quantum         - Search parameter
?name=value            - General parameter format
```

### Authorization
All endpoints requiring ADMIN role need Authorization header:
```
Headers:
  Authorization: Bearer {your_jwt_token_here}
```

Get your JWT token from login endpoint:
```
POST /api/auth/login
Response: { "token": "eyJhbGc..." }

Then use it in all subsequent admin requests.
```

---

## 🔗 Quick URL Reference Table

| Operation | Method | URL |
|-----------|--------|-----|
| Register | POST | /api/auth/register |
| Login | POST | /api/auth/login |
| Get all articles | GET | /api/articles |
| Get article by slug | GET | /api/articles/{slug} |
| Get articles by category | GET | /api/articles/category/{id} |
| Get articles by year | GET | /api/articles/archive/{year} |
| Get archive years | GET | /api/articles/archive/years |
| Search articles | GET | /api/articles/search?keyword={keyword} |
| Get all categories | GET | /api/categories |
| Get category by ID | GET | /api/categories/{id} |
| Get category by slug | GET | /api/categories/slug/{slug} |
| Create category | POST | /api/categories (Admin) |
| Update category | PUT | /api/categories/{id} (Admin) |
| Delete category | DELETE | /api/categories/{id} (Admin) |
| Get all articles | GET | /api/admin/articles (Admin) |
| Create article | POST | /api/admin/articles (Admin) |
| Update article | PUT | /api/admin/articles/{id} (Admin) |
| Delete article | DELETE | /api/admin/articles/{id} (Admin) |
| Create admin | POST | /api/admin/users/create-admin (Admin) |

---

## 🧪 Testing with cURL

### Example: Get All Articles
```bash
curl -X GET http://localhost:8080/api/articles
```

### Example: Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Example: Create Article (with token)
```bash
curl -X POST http://localhost:8080/api/admin/articles \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "My Article",
    "content": "Article content here",
    "isPublished": true
  }'
```

### Example: Search Articles
```bash
curl -X GET "http://localhost:8080/api/articles/search?keyword=quantum"
```

---

## 📱 Using with Postman

1. **Import Collection**: Use the provided `postman-collection.json`
2. **Set Base URL**: 
   - Variable: `{{baseUrl}}`
   - Value: `http://localhost:8080`
3. **Set JWT Token**: 
   - Get token from login request
   - Set variable: `{{token}}`
4. **In Requests**: Use Authorization header with `Bearer {{token}}`

---

## ✅ Common HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request successful |
| 201 | Created - Resource created (use for POST) |
| 204 | No Content - Successful delete |
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Missing/invalid token |
| 403 | Forbidden - Insufficient permissions (need ADMIN) |
| 404 | Not Found - Resource doesn't exist |
| 500 | Server Error - Backend issue |

---

**API Version**: 1.0.0
**Last Updated**: February 5, 2026
**Base URL**: http://localhost:8080
**API Prefix**: /api

