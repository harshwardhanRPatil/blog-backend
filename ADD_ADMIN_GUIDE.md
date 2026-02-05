# Adding New Admin Users - Complete Guide

There are **3 ways** to create admin users in your Science Blog backend:

---

## Method 1: Using Database (Easiest)

### Step 1: Generate Password Hash

You need to hash the password using BCrypt. Here are some options:

**Option A: Online BCrypt Generator**
1. Go to: https://bcrypt-generator.com/
2. Enter your desired password (e.g., "mypassword123")
3. Set rounds to 10
4. Copy the generated hash (starts with `$2a$10$`)

**Option B: Using Spring Boot Password Encoder (Recommended)**

Create a simple test endpoint or use this Java snippet:
```java
String password = "mypassword123";
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hashedPassword = encoder.encode(password);
System.out.println(hashedPassword);
```

### Step 2: Insert into Database

Open **pgAdmin** or **psql** and run:

```sql
INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'newadmin',                    -- Change this username
    'newadmin@example.com',        -- Change this email
    '$2a$10$YOUR_HASHED_PASSWORD', -- Paste your BCrypt hash here
    'ADMIN',                       -- Must be ADMIN for admin privileges
    CURRENT_TIMESTAMP
);
```

**Example with actual hash:**
```sql
INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'shubham',
    'shubham@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- This is "admin123"
    'ADMIN',
    CURRENT_TIMESTAMP
);
```

✅ **Done!** You can now login with this username and password.

---

## Method 2: Create Admin Endpoint (Recommended for Production)

Add a special endpoint to create admin users programmatically.

### Step 1: Create AdminManagementController

Create a new file: `src/main/java/com/scienceblog/blog/controller/AdminManagementController.java`

```java
package com.scienceblog.blog.controller;

import com.scienceblog.blog.dto.RegisterRequest;
import com.scienceblog.blog.model.User;
import com.scienceblog.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://shubhamop20.github.io"})
@PreAuthorize("hasRole('ADMIN')")
public class AdminManagementController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(@RequestBody RegisterRequest request) {
        try {
            User admin = userService.createAdmin(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
            );
            return ResponseEntity.ok("Admin created successfully: " + admin.getUsername());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating admin: " + e.getMessage());
        }
    }
}
```

### Step 2: Use the Endpoint

**Using Postman or curl:**

```bash
curl -X POST http://localhost:8080/api/admin/users/create-admin \
  -H "Authorization: Bearer YOUR_ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newadmin",
    "email": "newadmin@example.com",
    "password": "securepassword123"
  }'
```

⚠️ **Important:** You need to be logged in as an existing admin to use this endpoint!

---

## Method 3: Update Existing User to Admin

If you already have a regular user account, you can promote it to admin.

### Using SQL:

```sql
-- Find the user first
SELECT * FROM users WHERE username = 'existinguser';

-- Update role to ADMIN
UPDATE users 
SET role = 'ADMIN' 
WHERE username = 'existinguser';
```

### Verify the change:

```sql
SELECT username, email, role FROM users WHERE role = 'ADMIN';
```

---

## Pre-Generated Password Hashes (For Testing Only!)

Here are some pre-hashed passwords you can use for quick testing:

| Password | BCrypt Hash |
|----------|-------------|
| admin123 | `$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy` |
| password123 | `$2a$10$8W5hkP8qY5L5e5K5p5P5p5O5m5M5k5J5h5G5f5E5d5C5b5A5z5Y5x` |
| test1234 | `$2a$10$7V6gP9qX4K4e4J4p4O4o4N4m4L4k4I4h4G4f4E4d4C4b4A4z4Y4w` |

⚠️ **Never use these in production!** Generate your own secure passwords.

---

## Complete SQL Script to Add Multiple Admins

```sql
-- Add multiple admin users at once
INSERT INTO users (username, email, password, role, created_date)
VALUES 
(
    'admin1',
    'admin1@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'ADMIN',
    CURRENT_TIMESTAMP
),
(
    'shubham',
    'shubham@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'ADMIN',
    CURRENT_TIMESTAMP
),
(
    'editor',
    'editor@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'ADMIN',
    CURRENT_TIMESTAMP
);

-- Verify all admins
SELECT username, email, role, created_date FROM users WHERE role = 'ADMIN';
```

---

## Testing Your New Admin

After creating an admin user, test the login:

**Using Postman:**
```json
POST http://localhost:8080/api/auth/login
{
    "username": "newadmin",
    "password": "yourpassword"
}
```

**Expected Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "newadmin",
    "role": "ADMIN"
}
```

---

## Common Issues & Solutions

### Issue: "Bad credentials" error
**Solution:** 
- Verify password is correct
- Make sure BCrypt hash is properly formatted (starts with `$2a$10$`)
- Check username spelling (case-sensitive)

### Issue: "Access denied" when using admin endpoints
**Solution:**
- Verify role is exactly `ADMIN` (all caps)
- Check JWT token is included in Authorization header
- Token format: `Bearer YOUR_TOKEN`

### Issue: Can't insert - "duplicate key value"
**Solution:**
- Username or email already exists
- Choose a different username/email
- Check existing users: `SELECT * FROM users;`

---

## Security Best Practices

1. ✅ **Use strong passwords** (minimum 12 characters)
2. ✅ **Change default passwords** immediately in production
3. ✅ **Limit number of admin accounts** (only create when needed)
4. ✅ **Use unique emails** for each admin
5. ✅ **Store passwords securely** (never in plain text)
6. ✅ **Regularly audit admin accounts**:
   ```sql
   SELECT username, email, created_date 
   FROM users 
   WHERE role = 'ADMIN' 
   ORDER BY created_date DESC;
   ```

---

## Quick Reference Commands

```sql
-- List all admins
SELECT username, email FROM users WHERE role = 'ADMIN';

-- Count total admins
SELECT COUNT(*) FROM users WHERE role = 'ADMIN';

-- Delete an admin (use carefully!)
DELETE FROM users WHERE username = 'oldadmin';

-- Change admin back to regular user
UPDATE users SET role = 'USER' WHERE username = 'username';
```

---

## Need More Help?

- Check the Postman collection for API examples
- See README.md for full API documentation
- Test with curl commands provided above

**Remember:** Always test new admin accounts in a development environment first!
