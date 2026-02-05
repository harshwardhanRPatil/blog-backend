# Architecture & Design Overview

## Project Architecture

### Three-Tier Architecture

```
┌─────────────────────────────────────────────────────┐
│          PRESENTATION LAYER (Controllers)            │
│  - REST API Endpoints                               │
│  - Request/Response Handling                        │
│  - CORS Configuration                               │
└──────────────────┬──────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────┐
│          BUSINESS LOGIC LAYER (Services)             │
│  - Business Rules                                   │
│  - Data Processing                                  │
│  - Authentication Logic                             │
│  - Authorization Logic                              │
└──────────────────┬──────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────┐
│      DATA ACCESS LAYER (Repositories)                │
│  - Database Queries                                 │
│  - ORM Operations                                   │
│  - Transaction Management                           │
└──────────────────┬──────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────┐
│        DATABASE LAYER (PostgreSQL)                   │
│  - Data Persistence                                 │
│  - Relationships                                    │
│  - Constraints                                      │
└─────────────────────────────────────────────────────┘
```

---

## Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                       REST API Layer                         │
├──────────────┬──────────────┬──────────────┬────────────────┤
│ AuthCtrl     │ ArticleCtrl  │ CategoryCtrl │ AdminCtrl      │
│              │              │              │ AdminMgmtCtrl  │
└──────┬───────┴──────┬───────┴──────┬───────┴────────┬───────┘
       │              │              │                │
       ▼              ▼              ▼                ▼
┌─────────────────────────────────────────────────────────────┐
│                    Service Layer                             │
├──────────────┬──────────────┬──────────────┬────────────────┤
│ UserService  │ ArticleServ. │ CategoryServ.│ JwtService     │
└──────┬───────┴──────┬───────┴──────┬───────┴────────┬───────┘
       │              │              │                │
       ▼              ▼              ▼                ▼
┌─────────────────────────────────────────────────────────────┐
│                  Repository Layer                            │
├──────────────┬──────────────┬──────────────┬────────────────┤
│ UserRepo     │ ArticleRepo  │ CategoryRepo │ Spring Data    │
└──────┬───────┴──────┬───────┴──────┬───────┴────────────────┘
       │              │              │
       ▼              ▼              ▼
┌─────────────────────────────────────────────────────────────┐
│                      PostgreSQL                              │
├──────────────┬──────────────┬──────────────┬────────────────┤
│ users table  │ articles tb  │ categories tb│ Relationships  │
└─────────────────────────────────────────────────────────────┘
```

---

## Request Flow Diagram

### User Registration & Login Flow

```
Client Request
    │
    ▼
┌─────────────────────────────────────┐
│ AuthController                      │
│ - register() or login()             │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ UserService                         │
│ - registerUser() or loginUser()     │
│ - Password validation               │
│ - JWT token generation              │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ JwtService                          │
│ - generateToken()                   │
│ - Token signing with secret         │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ UserRepository                      │
│ - Save/find user in database        │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ Response with Token                 │
│ {"token": "...", "role": "..."}     │
└─────────────────────────────────────┘
```

### Authenticated Request Flow

```
Client Request with Token
    │
    ▼
┌──────────────────────────────────────┐
│ SecurityFilter Chain                 │
│ - CSRF Filter                        │
│ - CORS Filter                        │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│ JwtAuthFilter                        │
│ 1. Extract token from header         │
│ 2. Extract username from token       │
│ 3. Load user details                 │
│ 4. Validate token                    │
│ 5. Set security context              │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│ Controller Method                    │
│ - Access allowed                     │
│ - User context available             │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│ Service Layer Processing             │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│ Response to Client                   │
└──────────────────────────────────────┘
```

---

## Database Entity Relationship Diagram (ERD)

```
┌──────────────────────┐
│      USERS           │
├──────────────────────┤
│ id (PK)              │
│ username (UNIQUE)    │
│ email (UNIQUE)       │
│ password             │
│ role                 │
│ created_date         │
└──────────────────────┘


┌────────────────────┐          ┌──────────────────────────┐
│   CATEGORIES       │          │      ARTICLES            │
├────────────────────┤          ├──────────────────────────┤
│ id (PK)            │◄─────────│ id (PK)                  │
│ name (UNIQUE)      │  1    0..N│ category_id (FK)         │
│ slug (UNIQUE)      │          │ title                    │
│ description        │          │ slug (UNIQUE)            │
└────────────────────┘          │ content                  │
                                │ excerpt                  │
                                │ author                   │
                                │ featured_image_url       │
                                │ published_date           │
                                │ updated_date             │
                                │ is_published             │
                                │ view_count               │
                                │ tags                     │
                                └──────────────────────────┘

Relationships:
- Articles.category_id → Categories.id (Many to One)
- Users → Articles (implicit: author field)
```

---

## Security Architecture

```
┌─────────────────────────────────────────────────────┐
│                Spring Security Chain                 │
├─────────────────────────────────────────────────────┤
│ 1. CSRF Filter (Disabled for API)                   │
│ 2. CORS Filter (Custom Configuration)               │
│ 3. Security Context Filter                          │
│ 4. JwtAuthFilter (Custom)                           │
│ 5. Authorization Filter (@PreAuthorize)             │
└─────────────────────────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────────────────────────┐
│             Authorization Rules                      │
├─────────────────────────────────────────────────────┤
│ Public Endpoints:                                   │
│   ✓ POST /api/auth/**      (No auth required)      │
│   ✓ GET /api/articles/**   (No auth required)      │
│   ✓ GET /api/categories/** (No auth required)      │
│                                                     │
│ Admin Endpoints:                                    │
│   ✗ /api/admin/**          (@PreAuthorize ADMIN)   │
│                                                     │
│ Authenticated Endpoints:                            │
│   ~ Other endpoints        (Requires valid token)   │
└─────────────────────────────────────────────────────┘
```

### Authentication Method: JWT (JSON Web Tokens)

```
Token Structure:
┌─────────────┬─────────────┬─────────────┐
│   HEADER    │   PAYLOAD   │  SIGNATURE  │
├─────────────┼─────────────┼─────────────┤
│ Algorithm   │ Username    │ HMAC-SHA256 │
│ Type: JWT   │ Expiration  │ (Signed)    │
│             │ Issued At   │             │
└─────────────┴─────────────┴─────────────┘

Format: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
        eyJzdWIiOiJ1c2VybmFtZSIsImV4cCI6MTcwNDI3NzYwMH0.
        Signature_hash_here

Expiration: Configurable (Default: 24 hours)
Secret: BCrypt-like secure secret key
```

---

## Data Flow for Key Operations

### Creating an Article

```
Admin Client
     │
     ▼
POST /api/admin/articles
Authorization: Bearer {token}
{title, content, categoryId, ...}
     │
     ▼
AdminController.createArticle()
     │
     ├─→ Verify ADMIN role (@PreAuthorize)
     │
     ▼
ArticleService.createArticle()
     │
     ├─→ If slug is empty:
     │   └─→ generateSlug(title)
     │
     ├─→ Set @PrePersist annotations:
     │   └─→ publishedDate = now() (if null)
     │
     ▼
ArticleRepository.save()
     │
     ▼
PostgreSQL Database
     │
     ▼
Response: Article object with generated ID & slug
```

### Searching Articles

```
Public Client
     │
     ▼
GET /api/articles/search?keyword=quantum
     │
     ▼
ArticleController.searchArticles(keyword)
     │
     ▼
ArticleService.searchArticles(keyword)
     │
     ▼
ArticleRepository.searchArticles()
     │
     ├─→ JPQL Query:
     │   SELECT a FROM Article a
     │   WHERE a.isPublished = true
     │   AND (LOWER(a.title) LIKE LOWER(CONCAT('%', keyword, '%'))
     │        OR LOWER(a.content) LIKE LOWER(CONCAT('%', keyword, '%')))
     │   ORDER BY a.publishedDate DESC
     │
     ▼
Database Search
     │
     ▼
Response: List of matching articles
```

### Viewing an Article (View Count)

```
Public Client
     │
     ▼
GET /api/articles/{slug}
     │
     ▼
ArticleController.getArticleBySlug(slug)
     │
     ▼
ArticleService.getArticleBySlug(slug)
     │
     ├─→ ArticleRepository.findBySlug(slug)
     │
     ├─→ If found:
     │   ├─→ viewCount++
     │   └─→ ArticleRepository.save()
     │
     ▼
Response: Article with incremented view count
```

---

## API Endpoint Categorization

### Public Tier (No Authentication)
```
Authentication:
  POST   /api/auth/register
  POST   /api/auth/login

Articles (Read-Only):
  GET    /api/articles
  GET    /api/articles/{slug}
  GET    /api/articles/search?keyword=...
  GET    /api/articles/category/{id}
  GET    /api/articles/archive/years
  GET    /api/articles/archive/{year}

Categories (Read-Only):
  GET    /api/categories
  GET    /api/categories/{id}
  GET    /api/categories/slug/{slug}
```

### Admin Tier (Requires ADMIN Role)
```
Articles (Full CRUD):
  GET    /api/admin/articles
  POST   /api/admin/articles
  PUT    /api/admin/articles/{id}
  DELETE /api/admin/articles/{id}

Categories (Full CRUD):
  POST   /api/categories
  PUT    /api/categories/{id}
  DELETE /api/categories/{id}

User Management:
  POST   /api/admin/users/create-admin
```

---

## Technology Stack

### Backend Framework
- **Spring Boot 3.2.0** - Full-stack framework
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Object-Relational Mapping
- **Spring Web** - REST API support

### Database
- **PostgreSQL** - Relational database
- **Hibernate** - ORM framework

### Security
- **JWT (JSON Web Tokens)** - Stateless authentication
- **BCrypt** - Password hashing
- **HS256** - Token signing algorithm

### Build & Dependencies
- **Maven** - Build tool
- **Java 17** - Language/runtime
- **Lombok** - Boilerplate reduction
- **JJWT** - JWT library

### Testing & Documentation
- **Postman** - API testing
- **JavaDoc** - Code documentation

---

## Design Patterns Used

### 1. **Service Layer Pattern**
- Controllers delegate business logic to Services
- Services contain business rules and validations
- Repositories handle data access

### 2. **Repository Pattern**
- Abstract database operations
- Repositories provide CRUD and query methods
- Easily testable and mockable

### 3. **DTO (Data Transfer Object) Pattern**
- LoginRequest, LoginResponse, RegisterRequest
- Separate API contracts from internal models
- API versioning without model changes

### 4. **Dependency Injection**
- @Autowired dependencies in all components
- Spring manages object lifecycle
- Loose coupling between components

### 5. **JWT Strategy Pattern**
- Stateless authentication
- No server-side session storage
- Suitable for microservices and distributed systems

### 6. **Builder Pattern** (via Lombok)
- @Data generates builders
- Fluent object creation
- Clean API design

### 7. **Lifecycle Hook Pattern**
- @PrePersist for automatic timestamp creation
- @PreUpdate for automatic timestamp updates
- Centralized business logic for database operations

---

## Scalability Considerations

### Current Architecture Strengths
- Stateless design (easy horizontal scaling)
- JWT tokens (no session replication needed)
- Database-agnostic queries
- Separated concerns (Service/Controller/Repository)

### Potential Improvements for Scale
1. **Caching Layer** (Redis)
   - Cache popular articles
   - Cache category lists
   - Reduce database load

2. **Database Optimization**
   - Add indexes on frequently queried columns
   - Implement pagination for large result sets
   - Archive old articles to separate tables

3. **API Optimization**
   - Implement pagination
   - Add rate limiting
   - Request size limiting
   - Response compression

4. **Load Balancing**
   - Multiple instances behind load balancer
   - Session-independent design supports this
   - Sticky sessions not required (stateless)

5. **Microservices Migration**
   - Split into separate services:
     - Auth Service
     - Article Service
     - Category Service
   - Use API Gateway
   - Independent scaling per service

---

## Error Handling Strategy

### Current Implementation
```java
try {
    // Business logic
    return ResponseEntity.ok(result);
} catch (Exception e) {
    return ResponseEntity.badRequest()
        .body("Error message: " + e.getMessage());
}
```

### Recommended Enhancement
```java
// Global exception handler
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
    }
    
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<?> handleUnauthorized(UnauthorizedException e) {
        return ResponseEntity.status(401).body(new ErrorResponse(e.getMessage()));
    }
}
```

---

## Security Best Practices Implemented

✅ **Implemented:**
- Stateless authentication (JWT)
- Password hashing (BCrypt)
- CORS configuration
- Role-based access control (@PreAuthorize)
- Unique constraints on sensitive fields
- No direct password exposure

🔄 **Recommended Additions:**
- Input validation (@Valid annotations)
- Rate limiting
- Request logging
- Encryption for sensitive data
- API versioning
- Request size limiting
- HTTPS enforcement

---

## Performance Considerations

### Query Optimization
- Use EAGER loading for relationships (Article → Category)
- Custom @Query methods for specific needs
- Avoid N+1 query problems

### Caching Opportunities
- Categories (rarely change)
- Popular articles
- Archive years

### Database Indexes
Recommended on:
- articles.slug
- articles.is_published
- articles.published_date
- articles.category_id
- categories.slug
- users.username
- users.email

---

## Testing Strategy

### Unit Tests (Service Layer)
```java
@Test
public void testArticleCreation() {
    Article article = new Article();
    article.setTitle("Test Article");
    
    Article saved = articleService.createArticle(article);
    
    assertNotNull(saved.getSlug());
    assertTrue(saved.getSlug().contains("test"));
}
```

### Integration Tests (API Layer)
```java
@Test
public void testArticleEndpoint() {
    testClient.get("/api/articles")
        .expectStatus(200)
        .expectBody(List.class);
}
```

### Security Tests
```java
@Test
public void testAdminEndpointRequiresAuth() {
    testClient.post("/api/admin/articles")
        .expectStatus(403);
}
```

---

**Architecture Version**: 1.0.0
**Last Updated**: February 2026
**Status**: Production Ready (with recommended enhancements)

