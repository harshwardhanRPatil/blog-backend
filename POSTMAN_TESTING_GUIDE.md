# 🧪 Testing Guide with Postman

Complete guide to test your Science Blog API using Postman.

## 📥 Import the Collection

1. Open Postman
2. Click **Import** (top left)
3. Select `Science-Blog-API-Complete.postman_collection.json`
4. Collection will appear in your sidebar

## 🎯 Setup (One-Time)

### 1. Set Base URL Variable

The collection uses a variable `{{baseUrl}}`. It's already set to `http://localhost:8080`, but you can change it:

1. Click on the collection name
2. Go to **Variables** tab
3. Change `baseUrl` if needed (e.g., for production)

### 2. Token Auto-Save

The **Login** request automatically saves the JWT token. You don't need to copy/paste it!

## 🚀 Testing Workflow

### Phase 1: Authentication ✅

#### Step 1: Login as Admin
```
POST /api/auth/login

Body:
{
    "username": "admin",
    "password": "admin123"
}
```

**Expected Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "admin",
    "role": "ADMIN"
}
```

✅ Token is automatically saved to `{{token}}` variable!

#### Step 2: (Optional) Register Regular User
```
POST /api/auth/register

Body:
{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
}
```

---

### Phase 2: Create Categories 📁

Run these requests in order (all require admin token):

#### 1. Create Nuclear Energy Category
```
POST /api/categories
Authorization: Bearer {{token}}
```

#### 2. Create Quantum Computing Category
```
POST /api/categories
Authorization: Bearer {{token}}
```

#### 3. Create Space Science Category
```
POST /api/categories
Authorization: Bearer {{token}}
```

#### 4. Create AI Category
```
POST /api/categories
Authorization: Bearer {{token}}
```

**Verify:** Use "Get All Categories" to see all created categories.

---

### Phase 3: Create Articles 📄

Now create some articles! Use the pre-built requests:

#### 1. Create Nuclear Energy Article
```
POST /api/admin/articles
Authorization: Bearer {{token}}
```
Uses category ID 1 (Nuclear Energy)

#### 2. Create Quantum Computing Article
```
POST /api/admin/articles
Authorization: Bearer {{token}}
```
Uses category ID 2 (Quantum Computing)

#### 3. Create Draft Article
```
POST /api/admin/articles
Authorization: Bearer {{token}}
```
This creates an unpublished article (`isPublished: false`)

**Verify:** Use "Get All Articles (Including Unpublished)" to see all articles.

---

### Phase 4: Public Access Testing 🌐

Test the public endpoints (no token needed):

#### Get All Published Articles
```
GET /api/articles
```
Should return only published articles (not drafts)

#### Get Single Article by Slug
```
GET /api/articles/future-of-nuclear-energy
```
Returns article + increments view count

#### Search Articles
```
GET /api/articles/search?keyword=quantum
```
Searches in title and content

#### Get Archive Years
```
GET /api/articles/archive/years
```
Returns list like `[2024, 2023]`

#### Get Articles by Year
```
GET /api/articles/archive/2024
```
Returns all articles from 2024

---

### Phase 5: Update & Delete Operations 🔧

#### Publish a Draft Article
```
PUT /api/admin/articles/3
Authorization: Bearer {{token}}

Body:
{
    "isPublished": true
}
```

#### Update Article Content
```
PUT /api/admin/articles/1
Authorization: Bearer {{token}}

Body:
{
    "title": "Updated Title",
    "content": "<p>New content...</p>"
}
```

#### Delete Article
```
DELETE /api/admin/articles/1
Authorization: Bearer {{token}}
```
⚠️ This permanently deletes the article!

---

### Phase 6: Admin Management 👥

#### Create New Admin User
```
POST /api/admin/users/create-admin
Authorization: Bearer {{token}}

Body:
{
    "username": "newadmin",
    "email": "newadmin@example.com",
    "password": "securepass123"
}
```

Then test logging in with the new admin:
```
POST /api/auth/login

Body:
{
    "username": "newadmin",
    "password": "securepass123"
}
```

---

## 📊 Collection Structure

The collection is organized into folders:

```
🔐 Authentication
  ├─ Login Admin
  └─ Register New User

📄 Public - Articles
  ├─ Get All Published Articles
  ├─ Get Article by Slug
  ├─ Get Articles by Category
  ├─ Search Articles
  ├─ Get All Archive Years
  └─ Get Archive by Year

📁 Public - Categories
  ├─ Get All Categories
  ├─ Get Category by ID
  └─ Get Category by Slug

👑 Admin - Article Management
  ├─ Get All Articles (Including Unpublished)
  ├─ Create Article - Nuclear Energy
  ├─ Create Article - Quantum Computing
  ├─ Create Article - Draft
  ├─ Update Article
  ├─ Publish Draft Article
  └─ Delete Article

👑 Admin - Category Management
  ├─ Create Category - Nuclear Energy
  ├─ Create Category - Quantum Computing
  ├─ Create Category - Space Science
  ├─ Create Category - AI
  ├─ Update Category
  └─ Delete Category

👥 Admin - User Management
  └─ Create New Admin User

🧪 Testing & Examples
  ├─ Health Check
  └─ Test Create Complete Article
```

---

## 🎨 Tips for Using Postman

### 1. Environment Variables
Create different environments for dev/prod:
- Local: `http://localhost:8080`
- Production: `https://your-domain.com`

### 2. Pre-request Scripts
The login request has a script that auto-saves the token:
```javascript
var jsonData = pm.response.json();
pm.collectionVariables.set("token", jsonData.token);
```

### 3. Tests Tab
Add assertions to verify responses:
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has articles", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.be.an('array');
});
```

### 4. Using Variables in URLs
The collection uses `{{baseUrl}}` and `{{token}}` variables automatically.

### 5. Save Responses
Click "Save Response" to keep example responses with your requests.

---

## 🐛 Troubleshooting

### Issue: "401 Unauthorized"
**Solution:** 
1. Run the **Login** request first
2. Check that token was saved (check Variables tab)
3. Verify token format: `Bearer {{token}}`

### Issue: "403 Forbidden"
**Solution:**
- You're not logged in as admin
- User role must be "ADMIN" (check in database)

### Issue: "404 Not Found"
**Solution:**
- Check the article/category ID in the URL
- Verify the resource exists

### Issue: "400 Bad Request"
**Solution:**
- Check JSON body format
- Verify required fields are present
- Check for typos in field names

### Issue: "Cannot connect" / "Network Error"
**Solution:**
- Ensure Spring Boot app is running
- Check port 8080 is not blocked
- Verify `baseUrl` is correct

---

## 📝 Sample Testing Checklist

Use this checklist when testing:

**Authentication:**
- [ ] Login with admin credentials works
- [ ] Token is received and saved
- [ ] Register new user works

**Categories:**
- [ ] Create new category works
- [ ] Get all categories returns list
- [ ] Get category by ID works
- [ ] Update category works

**Articles (Public):**
- [ ] Get all published articles (no drafts)
- [ ] Get single article by slug
- [ ] View count increments
- [ ] Search returns correct results
- [ ] Archive years list is correct
- [ ] Archive by year filters correctly

**Articles (Admin):**
- [ ] Create published article works
- [ ] Create draft article works
- [ ] Get all articles includes drafts
- [ ] Update article works
- [ ] Publish draft works
- [ ] Delete article works

**Security:**
- [ ] Public endpoints work without token
- [ ] Admin endpoints require token
- [ ] Invalid token returns 401
- [ ] Non-admin token returns 403

**Admin Management:**
- [ ] Create new admin user works
- [ ] New admin can login
- [ ] New admin has full privileges

---

## 🚀 Quick Start Testing

**Want to test everything quickly? Follow this:**

1. **Login** → Run "Login Admin"
2. **Create Categories** → Run all 4 category creation requests
3. **Create Articles** → Run the 3 article creation requests
4. **Test Public Access** → Run all requests in "Public - Articles" folder
5. **Done!** Your API is working perfectly 🎉

---

## 💡 Advanced: Using Newman (CLI)

Run the collection from command line:

```bash
# Install Newman
npm install -g newman

# Run collection
newman run Science-Blog-API-Complete.postman_collection.json

# Run with environment
newman run Science-Blog-API-Complete.postman_collection.json \
  --environment production.postman_environment.json
```

---

## 📞 Need Help?

- Check response error messages
- Look at console logs in Spring Boot
- Verify database has correct data
- Review `README.md` for API documentation

Happy Testing! 🎉
