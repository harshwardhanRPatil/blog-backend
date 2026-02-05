# 📌 QUICK URL REFERENCE CARD

## Copy & Paste Ready URLs

---

## 🔐 AUTHENTICATION

### Register
```
Method: POST
URL: http://localhost:8080/api/auth/register
Body: {
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

### Login
```
Method: POST
URL: http://localhost:8080/api/auth/login
Body: {
  "username": "john_doe",
  "password": "password123"
}
Response: {
  "token": "eyJhbGc...",
  "username": "john_doe",
  "role": "USER"
}
```

---

## 📰 ARTICLES (Public Read)

### Get All Articles
```
Method: GET
URL: http://localhost:8080/api/articles
```

### Get Article by Slug
```
Method: GET
URL: http://localhost:8080/api/articles/quantum-physics-explained
Note: Replace slug with actual article slug
```

### Get Articles by Category
```
Method: GET
URL: http://localhost:8080/api/articles/category/1
Note: Replace 1 with category ID
```

### Get Articles from Year
```
Method: GET
URL: http://localhost:8080/api/articles/archive/2024
Note: Replace 2024 with desired year
```

### Get Available Years
```
Method: GET
URL: http://localhost:8080/api/articles/archive/years
```

### Search Articles
```
Method: GET
URL: http://localhost:8080/api/articles/search?keyword=quantum
Note: Replace quantum with search term
```

---

## 🏷️ CATEGORIES (Public Read)

### Get All Categories
```
Method: GET
URL: http://localhost:8080/api/categories
```

### Get Category by ID
```
Method: GET
URL: http://localhost:8080/api/categories/1
Note: Replace 1 with category ID
```

### Get Category by Slug
```
Method: GET
URL: http://localhost:8080/api/categories/slug/physics
Note: Replace physics with category slug
```

---

## 🏷️ CATEGORIES (Admin Only - POST/PUT/DELETE)

### Create Category
```
Method: POST
URL: http://localhost:8080/api/categories
Header: Authorization: Bearer {token}
Body: {
  "name": "Biology",
  "description": "Articles about biology"
}
```

### Update Category
```
Method: PUT
URL: http://localhost:8080/api/categories/1
Header: Authorization: Bearer {token}
Body: {
  "name": "Advanced Biology",
  "description": "Updated description"
}
Note: Replace 1 with category ID
```

### Delete Category
```
Method: DELETE
URL: http://localhost:8080/api/categories/1
Header: Authorization: Bearer {token}
Note: Replace 1 with category ID
```

---

## 📝 ADMIN ARTICLES

### Get All Articles (Including Drafts)
```
Method: GET
URL: http://localhost:8080/api/admin/articles
Header: Authorization: Bearer {token}
```

### Create Article
```
Method: POST
URL: http://localhost:8080/api/admin/articles
Header: Authorization: Bearer {token}
Body: {
  "title": "New Article",
  "content": "Article content here",
  "excerpt": "Brief summary",
  "categoryId": 1,
  "author": "Author Name",
  "isPublished": true,
  "tags": "tag1, tag2"
}
```

### Update Article
```
Method: PUT
URL: http://localhost:8080/api/admin/articles/1
Header: Authorization: Bearer {token}
Body: {
  "title": "Updated Title",
  "content": "Updated content",
  "isPublished": true
}
Note: Replace 1 with article ID
```

### Delete Article
```
Method: DELETE
URL: http://localhost:8080/api/admin/articles/1
Header: Authorization: Bearer {token}
Note: Replace 1 with article ID
```

---

## 👥 ADMIN USERS

### Create Admin User
```
Method: POST
URL: http://localhost:8080/api/admin/users/create-admin
Header: Authorization: Bearer {token}
Body: {
  "username": "new_admin",
  "email": "admin@example.com",
  "password": "strong_password"
}
```

---

## 🔑 GETTING YOUR TOKEN

1. Login first:
```
POST http://localhost:8080/api/auth/login
Body: {"username":"your_username","password":"your_password"}
```

2. Copy the token from response:
```
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "your_username",
  "role": "USER"
}
```

3. Use in Authorization header for admin endpoints:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 📋 HTTP METHODS QUICK REFERENCE

| Method | Purpose | Example |
|--------|---------|---------|
| GET | Retrieve data | Get articles, categories |
| POST | Create new data | Register, login, create article |
| PUT | Update existing data | Update article, update category |
| DELETE | Remove data | Delete article, delete category |

---

## 🧪 cURL COMMAND EXAMPLES

### Get All Articles
```bash
curl -X GET http://localhost:8080/api/articles
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","password":"password123"}'
```

### Create Article (with token)
```bash
curl -X POST http://localhost:8080/api/admin/articles \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title":"New Article",
    "content":"Content here",
    "isPublished":true
  }'
```

### Search Articles
```bash
curl -X GET "http://localhost:8080/api/articles/search?keyword=quantum"
```

### Delete Article (with token)
```bash
curl -X DELETE http://localhost:8080/api/admin/articles/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🔗 URL PATTERNS AT A GLANCE

```
/api/auth/**              - Authentication endpoints
/api/articles/**          - Public article endpoints
/api/articles/archive/**  - Archive endpoints
/api/categories/**        - Category endpoints (GET public, POST/PUT/DELETE admin)
/api/admin/articles/**    - Admin article endpoints
/api/admin/users/**       - Admin user management
```

---

## ⚙️ TESTING IN POSTMAN

1. Create new request
2. Select HTTP method (GET, POST, PUT, DELETE)
3. Paste URL from above
4. If POST/PUT: Click Body → Raw → JSON → Paste body
5. If Admin: Click Headers → Add "Authorization: Bearer {token}"
6. Click Send

---

## 🌐 BASE URL

**Development**: `http://localhost:8080`
**API Prefix**: `/api`

---

## 📖 For Complete Details

See: API_URL_REFERENCE.md

---

## ✅ QUICK CHECKLIST

- [ ] Read this card for URL formats
- [ ] Copy URL from "Copy & Paste Ready" section
- [ ] Test in browser (for GET requests)
- [ ] Test in Postman (for all requests)
- [ ] Use cURL examples for command line
- [ ] Get token from login endpoint
- [ ] Add Authorization header for admin endpoints
- [ ] Check response status codes

---

**Last Updated**: February 5, 2026
**Format**: Copy & Paste Ready
**Status**: Production Ready

