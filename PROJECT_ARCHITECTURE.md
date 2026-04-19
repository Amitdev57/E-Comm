# Watch Store E-commerce Platform
## Complete Project Architecture & Technical Documentation

**Version:** 1.0  
**Last Updated:** April 18, 2026  
**Platform:** Spring Boot 2.7.0 | MySQL | Thymeleaf | Bootstrap 5

---

## Table of Contents
1. [Executive Summary](#executive-summary)
2. [System Architecture](#system-architecture)
3. [Project Structure](#project-structure)
4. [Technology Stack](#technology-stack)
5. [Database Design](#database-design)
6. [Module Details](#module-details)
7. [Application Flow](#application-flow)
8. [Security Implementation](#security-implementation)
9. [Session Management](#session-management)
10. [API Endpoints Summary](#api-endpoints-summary)
11. [Deployment Guide](#deployment-guide)

---

## Executive Summary

Watch Store is a full-stack e-commerce application designed for online luxury watch retail. The platform enables users to:
- Browse and search for watches by category and brand
- Create user accounts with authentication
- Add items to cart (session-based for guests)
- Place orders with delivery details
- Maintain wishlist of favorite items
- View order history and cancel orders
- Manage user profile and settings

### Key Features
✓ User Registration & Authentication  
✓ Product Catalog with Categories & Brands  
✓ Session-based Shopping Cart  
✓ Secure Checkout Process  
✓ Order Management  
✓ Wishlist Functionality  
✓ Responsive UI with Bootstrap 5  
✓ Database Persistence with MySQL  

---

## System Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                       │
│                  (HTML Templates + Bootstrap 5)                 │
│         [Home] [Product] [Cart] [Checkout] [Orders]             │
└────────────────────────┬────────────────────────────────────────┘
                         │ HTTP Requests/Responses
┌────────────────────────▼────────────────────────────────────────┐
│                    CONTROLLER LAYER                             │
│      [LoginController]  [WatchController]  [OrderController]    │
│            - Route Handling                                      │
│            - Model Population                                    │
│            - Redirect Management                                │
└────────────────────────┬────────────────────────────────────────┘
                         │ Business Logic
┌────────────────────────▼────────────────────────────────────────┐
│                     SERVICE LAYER                               │
│  [UserService]  [WatchService]  [CartService]  [OrderService]  │
│  [WishlistService]                                              │
│            - Business Rules                                      │
│            - Data Validation                                     │
│            - Transaction Management                             │
└────────────────────────┬────────────────────────────────────────┘
                         │ Data Access
┌────────────────────────▼────────────────────────────────────────┐
│                   REPOSITORY LAYER                              │
│    [JpaRepository Interfaces]                                   │
│    - CRUD Operations                                             │
│    - Custom Queries                                              │
└────────────────────────┬────────────────────────────────────────┘
                         │ ORM Mapping
┌────────────────────────▼────────────────────────────────────────┐
│                  PERSISTENCE LAYER                              │
│  [Entity Models: User, Watch, Order, CartItem, etc.]           │
│            - JPA Annotations                                    │
│            - Relationship Definitions                            │
└────────────────────────┬────────────────────────────────────────┘
                         │ Database Operations
┌────────────────────────▼────────────────────────────────────────┐
│                     DATABASE LAYER                              │
│                    [MySQL Server]                               │
│  [users] [watches] [orders] [order_items] [cart_items]         │
│  [wishlist_items]                                               │
└─────────────────────────────────────────────────────────────────┘
```

### Design Patterns Used

1. **MVC Pattern**
   - Models: Entity classes (User, Watch, etc.)
   - Views: Thymeleaf templates (HTML)
   - Controllers: Spring Controllers routing requests

2. **Repository Pattern**
   - JpaRepository interfaces for data access
   - Separation of concerns between business and data layers

3. **Service Layer Pattern**
   - Business logic centralized in Service classes
   - Reusable across multiple controllers

4. **Dependency Injection**
   - Spring's @Autowired annotation for loose coupling
   - Easy testing and configuration

---

## Project Structure

```
watch-store/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/watchstore/
│   │   │       ├── WatchstoreApplication.java          [Main Entry Point]
│   │   │       ├── DataLoader.java                      [Demo Data Initialization]
│   │   │       ├── config/
│   │   │       │   ├── AppConfig.java                   [Application Configuration]
│   │   │       │   └── SecurityConfig.java              [Security & Auth Config]
│   │   │       ├── controller/
│   │   │       │   ├── LoginController.java             [Auth Endpoints]
│   │   │       │   ├── WatchController.java             [Product & Cart Endpoints]
│   │   │       │   └── OrderController.java             [Order & Checkout Endpoints]
│   │   │       ├── model/
│   │   │       │   ├── User.java                        [User Entity]
│   │   │       │   ├── Watch.java                       [Product Entity]
│   │   │       │   ├── Order.java                       [Order Entity]
│   │   │       │   ├── OrderItem.java                   [Order Item Entity]
│   │   │       │   ├── CartItem.java                    [Cart Item Entity]
│   │   │       │   ├── WishlistItem.java                [Wishlist Entity]
│   │   │       │   └── OrderForm.java                   [Form Data Transfer Object]
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.java              [User Data Access]
│   │   │       │   ├── WatchRepository.java             [Product Data Access]
│   │   │       │   ├── OrderRepository.java             [Order Data Access]
│   │   │       │   ├── OrderItemRepository.java         [Order Item Access]
│   │   │       │   ├── CartItemRepository.java          [Cart Data Access]
│   │   │       │   └── WishlistItemRepository.java      [Wishlist Data Access]
│   │   │       └── service/
│   │   │           ├── UserService.java                 [User Business Logic]
│   │   │           ├── WatchService.java                [Product Business Logic]
│   │   │           ├── OrderService.java                [Order Business Logic]
│   │   │           ├── CartService.java                 [Cart Business Logic]
│   │   │           └── WishlistService.java             [Wishlist Business Logic]
│   │   └── resources/
│   │       ├── application.properties                   [Spring Config]
│   │       ├── templates/
│   │       │   ├── home.html                            [Homepage]
│   │       │   ├── product.html                         [Product Details]
│   │       │   ├── category.html                        [Category/Brand Listing]
│   │       │   ├── login.html                           [Login Page]
│   │       │   ├── register.html                        [Registration]
│   │       │   ├── cart.html                            [Shopping Cart]
│   │       │   ├── checkout.html                        [Checkout Form]
│   │       │   ├── order-confirmation.html              [Order Success]
│   │       │   ├── orders.html                          [Order History]
│   │       │   ├── wishlist.html                        [Wishlist]
│   │       │   ├── profile.html                         [User Profile]
│   │       │   ├── settings.html                        [User Settings]
│   │       │   ├── error.html                           [Error Page]
│   │       │   └── fragments/
│   │       │       └── navbar.html                      [Navigation Component]
│   │       └── static/
│   │           ├── css/                                 [Stylesheets]
│   │           ├── js/                                  [JavaScript Files]
│   │           └── images/                              [Static Images]
│   └── test/
│       └── java/
├── pom.xml                                              [Maven Dependencies]
├── database-setup.sql                                   [Database Init Script]
└── README.md                                            [Project Documentation]
```

---

## Technology Stack

### Backend Framework
- **Spring Boot 2.7.0**: Rapid application development framework
- **Spring Security**: Authentication & Authorization
- **Spring Data JPA**: Object-Relational Mapping
- **Spring MVC**: Model-View-Controller pattern implementation

### Frontend
- **Thymeleaf**: Server-side template engine
- **Bootstrap 5.1.3**: Responsive UI framework
- **HTML5 & CSS3**: Semantic markup
- **JavaScript**: Client-side interactivity
- **FontAwesome**: Icon library

### Database
- **MySQL 8.0**: Relational database management system
- **JPA (Hibernate)**: ORM framework

### Build & Deployment
- **Maven**: Project build and dependency management
- **Java 11**: Runtime environment
- **Spring Boot Maven Plugin**: Packaging and execution

### Development
- **Spring Boot DevTools**: Hot reload during development
- **IDE**: IntelliJ IDEA / VS Code

---

## Database Design

### ER (Entity-Relationship) Diagram

```
┌──────────────────┐
│     USERS        │
├──────────────────┤
│ id (PK)          │
│ username         │
│ password         │
│ email            │
│ firstName        │
│ lastName         │
│ phone            │
│ address          │
│ city             │
│ state            │
│ zipCode          │
│ country          │
│ role             │
│ enabled          │
│ createdAt        │
│ updatedAt        │
└────────┬─────────┘
         │
    ┌────┴────┬──────────────┬──────────────┐
    │          │              │              │
    │1:N       │1:N           │1:N           │
    ▼          ▼              ▼              ▼
┌────────┐ ┌────────┐ ┌──────────────┐ ┌─────────────┐
│ ORDERS │ │WISHLIST│ │ CART_ITEMS   │ │SESSION_CARTS│
│ ITEMS  │ │ ITEMS  │ │              │ └─────────────┘
└────────┘ └────────┘ └──────────────┘
    │          │              │
    │1:N       │1:N           │1:N
    │          │              │
    └──────┬───┴──────┬───────┴──┐
           │          │          │
           ▼1:N       ▼1:N       ▼N:1
        ┌─────────────────┐
        │    WATCHES      │
        ├─────────────────┤
        │ id (PK)         │
        │ name            │
        │ brand           │
        │ category        │
        │ price           │
        │ description     │
        │ imageUrl        │
        └─────────────────┘
```

### Database Tables

#### 1. USERS Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | User unique identifier |
| username | VARCHAR(255) | UNIQUE, NOT NULL | Login username |
| password | VARCHAR(255) | NOT NULL | Encrypted password |
| email | VARCHAR(255) | UNIQUE, NOT NULL | User email |
| firstName | VARCHAR(255) | | First name |
| lastName | VARCHAR(255) | | Last name |
| phone | VARCHAR(20) | | Phone number |
| address | VARCHAR(500) | | Delivery address |
| city | VARCHAR(100) | | City name |
| state | VARCHAR(100) | | State/Province |
| zipCode | VARCHAR(20) | | Postal code |
| country | VARCHAR(100) | | Country |
| role | VARCHAR(50) | DEFAULT 'USER' | User role for authorization |
| enabled | BOOLEAN | DEFAULT true | Account active status |
| createdAt | TIMESTAMP | | Account creation time |
| updatedAt | TIMESTAMP | | Last update time |

#### 2. WATCHES Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Watch unique identifier |
| name | VARCHAR(255) | NOT NULL | Product name |
| brand | VARCHAR(100) | | Brand name (Rolex, Omega, etc.) |
| category | VARCHAR(100) | | Category (Luxury, Sports, etc.) |
| price | DOUBLE | NOT NULL | Product price |
| description | TEXT | | Product description |
| imageUrl | VARCHAR(500) | | URL to product image |

#### 3. ORDERS Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Order unique identifier |
| username | VARCHAR(255) | FK (users.username) | Associated user |
| fullName | VARCHAR(255) | NOT NULL | Delivery recipient name |
| address | VARCHAR(500) | NOT NULL | Delivery address |
| city | VARCHAR(100) | NOT NULL | Delivery city |
| state | VARCHAR(100) | NOT NULL | Delivery state |
| pincode | VARCHAR(20) | NOT NULL | Delivery postal code |
| phone | VARCHAR(20) | NOT NULL | Contact phone number |
| paymentMethod | VARCHAR(100) | | Payment method used |
| totalPrice | DOUBLE | | Order total amount |
| status | VARCHAR(50) | DEFAULT 'Confirmed' | Order status |
| createdAt | TIMESTAMP | | Order creation time |

#### 4. ORDER_ITEMS Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Item unique identifier |
| order_id | BIGINT | FK (orders.id) | Associated order |
| watch_id | BIGINT | FK (watches.id) | Ordered watch |
| quantity | INT | NOT NULL | Item quantity |
| selectedColor | VARCHAR(100) | | Selected color variant |
| selectedSize | VARCHAR(100) | | Selected size variant |

#### 5. CART_ITEMS Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Cart item identifier |
| watch_id | BIGINT | FK (watches.id) | Watch in cart |
| quantity | INT | NOT NULL | Item quantity |
| sessionId | VARCHAR(255) | | Session identifier |

#### 6. WISHLIST_ITEMS Table
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Wishlist item identifier |
| watch_id | BIGINT | FK (watches.id) | Wishlisted watch |
| username | VARCHAR(255) | FK (users.username) | Associated user |
| addedAt | TIMESTAMP | | Time added to wishlist |

---

## Module Details

### 1. AUTHENTICATION MODULE (LoginController, UserService)

**Purpose**: Manage user registration, login, and session handling

**Key Components**:
- **LoginController**: Handles /login, /register endpoints
- **UserService**: User persistence and credential validation
- **SecurityConfig**: Spring Security configuration
- **User Entity**: Implements UserDetails interface for Spring Security

**Flow**:
```
User Registration:
1. User fills registration form (username, password, email, name)
2. POST /register → LoginController.registerUser()
3. UserService.saveUser() encrypts password and saves to DB
4. Redirect to /login with success message

User Login:
1. User enters credentials on login form
2. POST /login → Spring Security intercepts
3. AuthenticationManager validates via UserService
4. Success → Spring creates SecurityContext + Session
5. Redirect to requested page or home
```

**Security Features**:
- Password encryption with PasswordEncoder
- CSRF protection disabled (for simplicity)
- Session-based authentication
- Authority-based access control (ROLE_USER)

**Database Impact**:
- Creates new record in USERS table
- Updates updatedAt timestamp on login

---

### 2. PRODUCT CATALOG MODULE (WatchController, WatchService)

**Purpose**: Display and manage watch products

**Key Components**:
- **WatchController**: Handles /, /watch/{id}, /category/{category}, /brand/{brand}
- **WatchService**: Product retrieval and filtering
- **WatchRepository**: Database queries for watches
- **Watch Entity**: Product model with attributes

**Features**:
```
Homepage (/):
- Displays all watches
- Shows featured collection
- Includes cart count

Product Details (/watch/{id}):
- Single watch full details
- Add to cart button
- Place direct order button
- Add to wishlist button

Category Filtering (/category/{category}):
- Filter by category (Men, Women, Sports, Luxury)
- Display matching watches
- Grid layout with add to cart options

Brand Filtering (/brand/{brand}):
- Filter by brand (Rolex, Omega, Seiko, etc.)
- Similar UI to category page
```

**Database Queries**:
```java
// Get all watches
SELECT * FROM watches;

// Find by category
SELECT * FROM watches WHERE category = ?;

// Find by brand
SELECT * FROM watches WHERE brand = ?;

// Get by ID
SELECT * FROM watches WHERE id = ?;
```

**Access Control**: No authentication required (guest access allowed)

---

### 3. SHOPPING CART MODULE (CartService, CartItemRepository)

**Purpose**: Manage session-based shopping cart

**Key Components**:
- **CartService**: Cart operations (add, remove, update, calculate totals)
- **CartItemRepository**: Database persistence for cart items
- **CartItem Entity**: Cart item model linking watch and quantity

**Session Management**:
```
Cart Storage:
- Client: Session ID (automatic via Spring)
- Server: CartItem records associated with sessionId
- Persistence: Database (survives application restart)

Add to Cart Flow:
1. User clicks "Add to Cart" button
2. POST /cart/add/{watchId}
3. CartService.addToCart(sessionId, watchId)
4. Check if watch already in cart:
   - If YES: Update quantity
   - If NO: Create new CartItem
5. Database INSERT/UPDATE
6. Redirect to home page

Remove from Cart:
1. User clicks remove button on cart page
2. POST /cart/remove/{cartItemId}
3. CartService.removeFromCart(sessionId, cartItemId)
4. Database DELETE
5. Redirect to /cart

View Cart (/cart):
1. GET request retrieves cart
2. CartService.getCartItems(sessionId)
3. QueryDB: SELECT * FROM cart_items WHERE sessionId = ?
4. Calculate totals and display
```

**Calculations**:
```
Cart Item Total = watch.price * quantity
Cart Total = SUM(all item totals)
Item Count = SUM(all quantities)
```

**Access Control**: No authentication (guest users can use cart)

---

### 4. ORDER MANAGEMENT MODULE (OrderController, OrderService)

**Purpose**: Handle checkout and order processing

**Key Components**:
- **OrderController**: Handles /checkout/*, /orders endpoints
- **OrderService**: Order persistence and retrieval
- **OrderRepository**: Database queries for orders
- **Order & OrderItem Entities**: Order data models
- **OrderForm**: Data transfer object for form submissions

**Order Flow**:

```sequence
Checkout Flow (Single Product):
1. User clicks "Place Order" on product page
2. GET /checkout/{watchId}
3. OrderController retrieves watch details
4. Loads user profile data from DB
5. Populate OrderForm with user info
6. Display checkout page with form

Order Submission:
1. User fills/updates form (address, payment method, etc.)
2. POST /checkout/place with OrderForm
3. Validate all required fields
4. Create Order object
5. Create OrderItem for each product
6. Calculate total price
7. Database INSERT Order and OrderItems
8. Redirect to /order-confirmation

View Orders:
1. Authenticated user visits /orders
2. OrderService.getOrdersByUsername(username)
3. Display order history (sorted by date DESC)

Cancel Order:
1. User clicks cancel on order
2. POST /orders/cancel/{orderId}
3. Update order status to "Cancelled"
4. Database UPDATE
```

**Order Status Workflow**:
```
Confirmed → (User can cancel) → Cancelled
```

**Database Operations**:
```java
// Place order
INSERT INTO orders (username, fullName, address, ...) VALUES (...)
INSERT INTO order_items (order_id, watch_id, quantity, ...) VALUES (...)

// Get user orders
SELECT * FROM orders WHERE username = ? ORDER BY createdAt DESC

// Cancel order
UPDATE orders SET status = 'Cancelled' WHERE id = ?
```

**Validation Rules**:
- fullName: Required, not empty
- address: Required, not empty
- city: Required, not empty
- state: Required, not empty
- pincode: Required, not empty
- phone: Required, not empty
- paymentMethod: Required

---

### 5. WISHLIST MODULE (WishlistService, WishlistItemRepository)

**Purpose**: Allow users to save favorite products

**Key Components**:
- **WishlistService**: Wishlist operations
- **WishlistItemRepository**: Database access
- **WishlistItem Entity**: Wishlist item model

**Features**:

```
Add to Wishlist:
1. User clicks "Add to Wishlist" button
2. POST /wishlist/add/{watchId}
3. Requires authentication
4. WishlistService.addToWishlist(username, watchId)
5. Check if already in wishlist: Skip if yes
6. CREATE new WishlistItem
7. Database INSERT
8. Redirect to product page

View Wishlist:
1. GET /wishlist
2. Requires authentication
3. WishlistService.getWishlistItems(username)
4. Display all wishlisted watches
5. Option to add to cart or remove

Remove from Wishlist:
1. User clicks remove from wishlist page
2. POST /wishlist/remove/{wishlistItemId}
3. Database DELETE
4. Redirect to /wishlist

Clear Wishlist:
1. User clicks "Clear All"
2. POST /wishlist/clear
3. WishlistService.clearWishlist(username)
4. DELETE all items for user
```

**Database Queries**:
```java
// Get user's wishlist
SELECT * FROM wishlist_items 
WHERE username = ? 
JOIN watches ON wishlist_items.watch_id = watches.id

// Add to wishlist
INSERT INTO wishlist_items (watch_id, username, addedAt) VALUES (...)

// Remove from wishlist
DELETE FROM wishlist_items WHERE id = ? AND username = ?
```

**Access Control**: Authentication required

---

## Application Flow

### Frontend-to-Backend User Journey

#### 1. New User Registration & Purchase Journey

```
┌─ START ─────────────────────────────────┐
│ User visits application (/)              │
└──────────────────┬──────────────────────┘
                   ▼
         [Homepage Displayed]
         - Browse all watches
         - View brands/categories
         - Cart button (empty)
                   │
                   ├─ Add to Cart (Session-based)
                   │     ▼
                   │ (Cart updates without login)
                   │
                   └─ Click Register
                         ▼
         ┌────────────────────────────┐
         │ GET /register              │
         │ Display registration form  │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ User fills form:           │
         │ - Username                 │
         │ - Password                 │
         │ - Email                    │
         │ - First/Last Name          │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ POST /register             │
         │ UserService.saveUser()     │
         │ Password encrypted         │
         │ Saved to DB (users table)  │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ GET /login                 │
         │ Display login form         │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ User enters credentials    │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ POST /login                │
         │ Spring Security validates  │
         │ Session created            │
         │ Redirect to /               │
         └────────────────┬───────────┘
                          ▼
         ┌────────────────────────────┐
         │ [Authenticated Homepage]   │
         │ - User welcome message     │
         │ - My Orders link available │
         │ - Wishlist link available  │
         └────────────────┬───────────┘
                          │
                          ├─ View Product Details
                          │     ▼
                          │ GET /watch/{id}
                          │ Display full product info
                          │ Add to Cart / Place Order / Add to Wishlist
                          │
                          ├─ Browse Category
                          │     ▼
                          │ GET /category/{name}
                          │ Filter and display category products
                          │
                          ├─ Add to Wishlist
                          │     ▼
                          │ POST /wishlist/add/{watchId}
                          │ Saved to wishlisted_items table
                          │ GET /wishlist (view all saved items)
                          │
                          └─ Place Order
                                ▼
                   ┌───────────────────────────┐
                   │ Click "Place Order"       │
                   │ GET /checkout/{watchId}   │
                   │ Pre-fill user info        │
                   └──────────────┬────────────┘
                                  ▼
                   ┌───────────────────────────┐
                   │ [Checkout Page]           │
                   │ - Product summary         │
                   │ - Address form            │
                   │ - Payment method select   │
                   └──────────────┬────────────┘
                                  ▼
                   ┌───────────────────────────┐
                   │ User confirms details     │
                   │ POST /checkout/place      │
                   │ Validate form data        │
                   │ Create Order record       │
                   │ Create OrderItems         │
                   │ Calculate total           │
                   │ Save to DB                │
                   └──────────────┬────────────┘
                                  ▼
                   ┌───────────────────────────┐
                   │ [Order Confirmation]      │
                   │ - Order ID                │
                   │ - Total price             │
                   │ - Delivery address        │
                   │ - "View Orders" link      │
                   └──────────────┬────────────┘
                                  ▼
                   ┌───────────────────────────┐
                   │ GET /orders               │
                   │ Display order history     │
                   │ Each order shows:         │
                   │ - Order date              │
                   │ - Items ordered           │
                   │ - Total price             │
                   │ - Status (Confirmed)      │
                   │ - Cancel button           │
                   └──────────────┬────────────┘
                                  ▼
                   ┌───────────────────────────┐
                   │ User can cancel order:    │
                   │ POST /orders/cancel/{id}  │
                   │ Update order status       │
                   │ Redirect to /orders       │
                   └───────────────────────────┘
```

#### 2. Guest Cart to Authenticated Checkout

```
┌─ Guest User ──────────────────────────────┐
│ Browses products without login            │
│ Adds items to session cart                │
│ Cart persists in session                  │
└──────────────────┬──────────────────────┘
                   ▼
        Clicks "Checkout" button
                   ▼
        ┌────────────────────────┐
        │ GET /checkout/cart     │
        │ NOT AUTHENTICATED      │
        │ Redirect to /login     │
        │ ?redirect=/checkout/   │
        │ cart parameter         │
        └────────────┬───────────┘
                     ▼
        ┌────────────────────────┐
        │ User logs in           │
        │ Redirect to saved URL  │
        │ (/checkout/cart)       │
        └────────────┬───────────┘
                     ▼
        ┌────────────────────────┐
        │ GET /checkout/cart     │
        │ Load session cart      │
        │ Display cart items     │
        │ Pre-fill user details  │
        │ Show form fields       │
        └────────────┬───────────┘
                     ▼
        Place order from cart
```

---

## Security Implementation

### Authentication & Authorization

**Spring Security Configuration:**
```java
// Security Config Flow
├── Public Endpoints (permitAll)
│   ├── / (home)
│   ├── /login, /register
│   ├── /watch/* (product details)
│   ├── /category/* (category filters)
│   ├── /brand/* (brand filters)
│   ├── /cart/* (add/view cart)
│   └── /css/**, /js/**, /images/** (static resources)
│
├── Authenticated Endpoints (require login)
│   ├── /profile
│   ├── /settings
│   ├── /orders (view orders)
│   ├── /orders/cancel/* (cancel order)
│   ├── /checkout/* (checkout process)
│   ├── /wishlist/* (wishlist operations)
│   └── /logout
│
└── Admin Endpoints (future: ROLE_ADMIN)
    └── /admin/* (not yet implemented)
```

**Password Security:**
- BCryptPasswordEncoder encrypts passwords
- Cannot be decrypted (one-way hashing)
- Salt automatically added during encoding

**Session Management:**
- HttpSession stores session ID in cookie
- SessionId used to track cart items
- Session timeout: configurable (default 30 min)

### Authorization Checks in Code

```java
// Controllers check authentication before sensitive operations
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
if (auth == null || !auth.isAuthenticated() || 
    auth.getPrincipal().equals("anonymousUser")) {
    return "redirect:/login";
}

// User can only access their own data
Order order = orderService.getOrderById(orderId);
String username = auth.getName();
if (!order.getUsername().equals(username)) {
    return "redirect:/orders";  // Unauthorized
}
```

---

## Session Management

### How Sessions Work

**Session Lifecycle:**
```
1. User Request
   └─ Spring creates HttpSession
   
2. Session Cookie Created
   └─ JSESSIONID=ABC123XYZ...
   └─ Sent to browser in Set-Cookie header
   
3. Browser stores cookie
   └─ Sent back in every subsequent request
   
4. Server maintains session data
   ├─ Authentication info
   ├─ User principal
   └─ Cart items (sessionId stored in DB)
   
5. Session Timeout
   └─ Configurable in application.properties
   └─ Default: 30 minutes of inactivity
   
6. Session Termination
   ├─ User logout (explicit)
   └─ Timeout (implicit)
```

**Cart & Session Relationship:**
```
Session → SessionID (e.g., "ABC123XYZ")
  ├─ Stored in browser cookie (JSESSIONID)
  └─ Used in DB to link CartItems to user
  
When user adds to cart:
1. Spring provides session.getId()
2. CartService.addToCart(sessionId, watchId)
3. Database saves CartItem with sessionId
4. Query: SELECT * FROM cart_items WHERE sessionId = ?

Session persistence:
- Even if app restarts, session data exists in DB
- On re-login, same sessionId retrieved if still valid
```

---

## API Endpoints Summary

### Complete Endpoint Reference

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| / | GET | No | Homepage with all watches |
| /login | GET | No | Login form page |
| /login | POST | No | Process login (Spring Security) |
| /logout | POST | Yes | Logout user |
| /register | GET | No | Registration form page |
| /register | POST | No | Process registration |
| /watch/{id} | GET | No | Product details page |
| /category/{name} | GET | No | Category filtered products |
| /brand/{name} | GET | No | Brand filtered products |
| /cart | GET | No | View shopping cart |
| /cart/add/{watchId} | POST | No | Add item to cart |
| /cart/remove/{id} | POST | No | Remove item from cart |
| /cart/update/{id} | POST | No | Update item quantity |
| /cart/clear | POST | No | Empty cart |
| /checkout/{watchId} | GET | Yes | Single product checkout |
| /checkout/cart | GET | Yes | Cart checkout |
| /checkout/place | POST | Yes | Place order (both flows) |
| /orders | GET | Yes | View order history |
| /orders/cancel/{id} | POST | Yes | Cancel specific order |
| /profile | GET | Yes | User profile page |
| /settings | GET | Yes | User settings page |
| /wishlist | GET | Yes | View wishlist |
| /wishlist/add/{watchId} | POST | Yes | Add to wishlist |
| /wishlist/remove/{id} | POST | Yes | Remove from wishlist |
| /wishlist/clear | POST | Yes | Clear wishlist |

---

## Deployment Guide

### Prerequisites
- Java 11 or higher
- MySQL Server 8.0+
- Maven 3.6+

### Local Development Setup

**1. Clone Project**
```bash
git clone <repository-url>
cd watch-store
```

**2. Create MySQL Database**
```sql
CREATE DATABASE watch_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**3. Configure Database Connection**
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/watch_store
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

**4. Build Project**
```bash
mvn clean install
```

**5. Run Application**
```bash
mvn spring-boot:run
```

**6. Access Application**
```
http://localhost:8080
```

### Database Initialization

**Automatic Setup:**
- Spring JPA creates tables on startup (ddl-auto=update)
- DataLoader class populates sample data

**Manual Setup:**
```bash
mysql -u root -p watch_store < database-setup.sql
```

### Production Deployment

**Build JAR:**
```bash
mvn clean package
```

**Deploy:**
```bash
java -jar target/watchstore-0.0.1-SNAPSHOT.jar
```

**Configure for Production:**
```properties
# application.properties
server.port=8080
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.url=jdbc:mysql://prod-db-host:3306/watch_store
```

---

## Performance Considerations

### Optimization Strategies

1. **Database**
   - Use proper indexes on frequently queried columns
   - Index: username, brand, category
   - Lazy load relationships to avoid N+1 queries

2. **Caching**
   - Cache watches list after load
   - Invalidate cache on updates
   - Consider Redis for session storage at scale

3. **Frontend**
   - Minify CSS and JavaScript
   - Use CDN for static resources
   - Lazy load images on product pages

4. **API Response**
   - Paginate product listings
   - Load featured items only on homepage
   - Use AJAX for cart updates

---

## Common Issues & Solutions

### User Cannot Login
**Issue**: Invalid username and password error
**Solution**: 
- Verify registration completed successfully
- Check username/password case sensitivity
- Confirm user account is enabled in DB

### Cart Items Lost After Logout
**Issue**: Session-based cart not persistent
**Solution**: 
- Cart is stored in DB with sessionId
- Should survive logout/login if sessionId unchanged
- Clear browser cookies if issues persist

### Checkout Shows "Please fill all fields"
**Issue**: Validation error on order placement
**Solution**:
- Ensure all required fields have values
- Check browser console for empty field values
- Verify phone number format

---

## Future Enhancements

1. **Payment Integration**
   - Stripe/PayPal API integration
   - Real payment processing

2. **Admin Dashboard**
   - Product management
   - Order analytics
   - User management

3. **Advanced Features**
   - Product reviews and ratings
   - Discount codes and coupons
   - Email notifications
   - SMS order tracking

4. **Performance**
   - Elasticsearch for product search
   - Redis for caching
   - Microservices architecture

5. **Mobile**
   - Native iOS/Android apps
   - Progressive Web App (PWA)

---

## Conclusion

The Watch Store project demonstrates a complete e-commerce platform using Spring Boot, showcasing:
- Layered architecture (Controller → Service → Repository → Database)
- Spring Security for authentication
- Session-based cart management
- RelationalDatabase design
- MVC pattern with Thymeleaf templates
- Responsive UI with Bootstrap

The modular design allows for easy scaling, testing, and feature additions.

---

**Document Version:** 1.0  
**Last Updated:** April 18, 2026  
**Maintained By:** Development Team  
