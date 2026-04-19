# Watch Store - Testing & Quick Reference Guide

## Table of Contents
1. [Postman Setup & Testing](#postman-setup)
2. [Database Schema Reference](#database-schema)
3. [API Endpoint Deep Dive](#api-endpoint-deep-dive)
4. [Test Scenarios](#test-scenarios)
5. [Common Errors & Solutions](#common-errors)

---

## Postman Setup & Testing

### Step 1: Import Collection

1. **Open Postman**
   - Download from https://www.postman.com/downloads/
   - Create free account

2. **Import Collection**
   - Click "Import" button (top-left)
   - Choose "Upload Files" tab
   - Select `Postman_Collection.json` from project root
   - Collection "Watch Store API" appears in sidebar

3. **Configure Environment**
   - Click eye icon → Manage Environments
   - Create new: "Watch Store Local"
   - Add variable:
     ```
     Key: base_url
     Initial Value: http://localhost:8080
     Current Value: http://localhost:8080
     ```
   - Select this environment from dropdown (top-right)

### Step 2: Enable Cookie Jar

1. In Postman settings
2. General tab
3. Enable "Automatically follow redirects"
4. Ensure "Cookies" tab visible in request builder

### Step 3: Testing Flow

**Guest User Flow:**
```
1. GET / (Homepage - no auth needed)
2. POST /cart/add/1 (Add to cart - session-based)
3. GET /cart (View cart)
4. GET /watch/1 (Product details)
5. GET /category/Luxury (Browse category)
```

**Authenticated User Flow:**
```
1. POST /register (Create account)
   - Username: testuser
   - Password: Test@123
   - Email: test@example.com

2. POST /login (Authenticate)
   - Username: testuser
   - Password: Test@123
   - [Postman saves session cookie automatically]

3. GET /profile (View profile)

4. POST /cart/add/1 (Add to cart with session)

5. GET /checkout/cart (View checkout)

6. POST /checkout/place (Place order)
   - Fill all required fields
   - fullName: John Doe
   - address: 123 Main St
   - city: New York
   - state: NY
   - pincode: 10001
   - phone: 5551234567
   - paymentMethod: Cash on Delivery

7. GET /orders (View order history)

8. POST /orders/cancel/1 (Cancel order)

9. POST /logout (Logout)
```

### Step 4: Custom Tests in Postman

**Add to Tests tab of request:**

```javascript
// Test 1: Check response status
pm.test("Status code is 200", function() {
    pm.expect(pm.response.code).to.equal(200);
});

// Test 2: Check response headers
pm.test("Response headers contain HTML", function() {
    pm.expect(pm.response.headers.get("Content-Type")).to.include("text/html");
});

// Test 3: Check response contains element
pm.test("Response contains product name", function() {
    pm.expect(pm.response.text()).to.include("Rolex");
});

// Test 4: Validate authentication
pm.test("User is authenticated", function() {
    pm.expect(pm.cookies.list()).to.have.lengthOf.above(0);
});

// Test 5: Check redirect
pm.test("Redirect successful", function() {
    pm.expect([200, 302]).to.include(pm.response.code);
});
```

---

## Database Schema Reference

### Quick Table Lookup

```sql
-- All table creation statements
-- Run in MySQL to initialize database

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    firstName VARCHAR(255),
    lastName VARCHAR(255),
    phone VARCHAR(20),
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(100),
    zipCode VARCHAR(20),
    country VARCHAR(100),
    role VARCHAR(50) DEFAULT 'USER',
    enabled BOOLEAN DEFAULT true,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE watches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brand VARCHAR(100),
    category VARCHAR(100),
    price DOUBLE NOT NULL,
    description TEXT,
    imageUrl VARCHAR(500)
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255),
    fullName VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    paymentMethod VARCHAR(100),
    totalPrice DOUBLE,
    status VARCHAR(50) DEFAULT 'Confirmed',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES users(username)
);

CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    watch_id BIGINT,
    quantity INT NOT NULL,
    selectedColor VARCHAR(100),
    selectedSize VARCHAR(100),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (watch_id) REFERENCES watches(id)
);

CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    watch_id BIGINT,
    quantity INT NOT NULL,
    sessionId VARCHAR(255),
    FOREIGN KEY (watch_id) REFERENCES watches(id)
);

CREATE TABLE wishlist_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    watch_id BIGINT,
    username VARCHAR(255),
    addedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (watch_id) REFERENCES watches(id),
    FOREIGN KEY (username) REFERENCES users(username)
);
```

### Key Relationships

```
users (1) ----- (N) orders
users (1) ----- (N) wishlist_items
watches (1) ----- (N) cart_items
watches (1) ----- (N) wishlist_items
watches (1) ----- (N) order_items
orders (1) ----- (N) order_items
```

### Sample Queries for Testing

```sql
-- View all users
SELECT id, username, email, role, createdAt FROM users;

-- View all products
SELECT id, name, brand, category, price FROM watches;

-- View all orders
SELECT id, username, fullName, totalPrice, status, createdAt FROM orders ORDER BY createdAt DESC;

-- View order details
SELECT oi.*, w.name, w.brand, w.price
FROM order_items oi
JOIN watches w ON oi.watch_id = w.id
WHERE oi.order_id = 1;

-- View user's cart
SELECT ci.*, w.name, w.brand, w.price, (w.price * ci.quantity) as totalPrice
FROM cart_items ci
JOIN watches w ON ci.watch_id = w.id
WHERE ci.sessionId = 'ABC123XYZ';

-- View user's wishlist
SELECT wi.*, w.name, w.brand, w.price
FROM wishlist_items wi
JOIN watches w ON wi.watch_id = w.id
WHERE wi.username = 'testuser';

-- Count orders by user
SELECT username, COUNT(*) as totalOrders
FROM orders
GROUP BY username;

-- Get average order value
SELECT username, AVG(totalPrice) as avgOrderValue
FROM orders
GROUP BY username;
```

---

## API Endpoint Deep Dive

### Authentication Endpoints

#### POST /register

**What happens:**
1. User submits registration form
2. Username & email checked for uniqueness
3. Password encrypted with BCrypt
4. New record inserted into users table
5. Redirect to login page

**Request Headers:**
```
Content-Type: application/x-www-form-urlencoded
```

**Request Body:**
```
username=newuser
password=SecurePass123
email=user@example.com
firstName=John
lastName=Doe
```

**Response (Success):**
- Status: 302 (Redirect)
- Location: /login
- Message: "Registration successful! Please login with your credentials."

**Response (Error - Username exists):**
- Status: 200
- Body: Registration form with error message
- Message: "Username already taken"

**Test in Postman:**
1. Go to Register User request
2. Change username to unique value
3. Click "Send"
4. Should redirect to login page

---

#### POST /login

**What happens:**
1. Spring Security intercepts POST
2. Compares password with BCrypt stored hash
3. Creates SecurityContext on success
4. Session cookie (JSESSIONID) created
5. User redirected to originally requested page or home

**Request Headers:**
```
Content-Type: application/x-www-form-urlencoded
```

**Request Body:**
```
username=testuser
password=password123
```

**Response (Success):**
- Status: 302 (Redirect)
- Set-Cookie: JSESSIONID=ABC123XYZ...; Path=/; HttpOnly
- Location: / (or original requested page)

**Response (Error):**
- Status: 302 (Redirect)
- Location: /login?error
- Message: "Invalid username and password"

**How to verify in Postman:**
1. Go to Cookies tab (bottom-left dropdown)
2. After successful login, JSESSIONID should appear
3. This cookie automatically included in subsequent requests

---

#### POST /logout

**What happens:**
1. Spring Security invalidates session
2. SecurityContext cleared
3. Session cookie deleted
4. User redirected to home page

**Response:**
- Status: 302
- Set-Cookie: JSESSIONID=; Expires=Thu, 01 Jan 1970...
- Location: /

---

### Product Endpoints

#### GET /watch/{id}

**Parameters:**
- `id`: Long (e.g., 1, 2, 3)

**Database Query:**
```sql
SELECT * FROM watches WHERE id = 1;
```

**Response Fields (in HTML):**
- watch.id
- watch.name
- watch.brand
- watch.category
- watch.price (formatted with 2 decimals)
- watch.description
- watch.imageUrl
- cartItemCount (from session)

**Postman Test:**
```javascript
pm.test("Product page loaded", function() {
    // Check if response contains watch details
    var responseText = pm.response.text();
    pm.expect(responseText).to.include("Rolex");
    pm.expect(responseText).to.include("Submariner");
});
```

---

#### GET /category/{category}

**Parameters:**
- `category`: String (Men, Women, Sports, Luxury, etc.)

**Database Query:**
```sql
SELECT * FROM watches WHERE category = 'Luxury';
```

**Available Categories:**
- Men
- Women
- Sports
- Luxury
- Casual

**Response:**
- List of watches matching category
- Grid layout with name, price, image
- Add to Cart button for each

**Postman Workflows:**
```
Test all categories:
→ GET /category/Men
→ GET /category/Women
→ GET /category/Sports
→ GET /category/Luxury
→ GET /category/Casual
```

---

#### GET /brand/{brand}

**Parameters:**
- `brand`: String (Rolex, Omega, Seiko, Cartier, etc.)

**Available Brands:**
- Rolex
- Omega
- Seiko
- Cartier
- Citizen
- Timex

**Database Query:**
```sql
SELECT * FROM watches WHERE brand = 'Rolex';
```

---

### Cart Endpoints

#### POST /cart/add/{watchId}

**What happens:**
1. Spring provides session.getId()
2. Check if watch exists in DB
3. Check if item already in cart:
   - YES: `UPDATE cart_items SET quantity = quantity + 1`
   - NO: `INSERT INTO cart_items (watch_id, quantity, sessionId)`
4. Redirect to home page

**DB Execution:**
```sql
-- Check existing
SELECT * FROM cart_items 
WHERE sessionId = 'ABC123' AND watch_id = 1;

-- If exists, update quantity
UPDATE cart_items SET quantity = 2 WHERE id = 5;

-- If not, insert
INSERT INTO cart_items (watch_id, quantity, sessionId) 
VALUES (1, 1, 'ABC123');
```

**Persistence:**
- Even if browser closed, session data persists in DB
- SessionId cookie expires after 30 mins inactivity

---

#### GET /cart

**What happens:**
1. Get current sessionId
2. Query all cart items for session
3. Calculate totals
4. Render cart page

**Query:**
```sql
SELECT ci.id, ci.quantity, w.id, w.name, w.brand, w.price
FROM cart_items ci
JOIN watches w ON ci.watch_id = w.id
WHERE ci.sessionId = 'ABC123';
```

**Calculations:**
```
For each item:
  itemTotal = quantity × price

Cart totals:
  cartTotal = SUM(all itemTotal)
  itemCount = SUM(all quantities)
```

---

#### POST /cart/update/{cartItemId}?quantity=5

**What happens:**
1. Validate quantity > 0
2. Update cart item quantity
3. Redirect to /cart

**Query:**
```sql
UPDATE cart_items SET quantity = 5 WHERE id = 3;
```

---

#### POST /cart/remove/{cartItemId}

**Query:**
```sql
DELETE FROM cart_items WHERE id = 3;
```

---

### Order Endpoints

#### GET /checkout/cart

**Authentication:** REQUIRED

**What happens:**
1. Check if user authenticated
2. Redirect to /login if not
3. Load session cart items
4. Pre-fill OrderForm with user data
5. Display checkout form

**Pre-filled Fields (from users table):**
```
fullName = firstName + ' ' + lastName
phone = user.phone
address = user.address
city = user.city
state = user.state
pincode = user.zipCode
```

**Database Queries:**
```sql
-- Get user
SELECT * FROM users WHERE username = 'testuser';

-- Get cart
SELECT * FROM cart_items WHERE sessionId = 'ABC123';
```

---

#### POST /checkout/place

**Authentication:** REQUIRED

**Validation (all required):**
- fullName: not empty
- address: not empty
- city: not empty
- state: not empty
- pincode: not empty
- phone: not empty
- paymentMethod: not empty

**What happens:**
1. Create Order record
2. Create OrderItem for each cart item
3. Calculate total price
4. Insert into DB
5. Clear cart
6. Redirect to confirmation

**Database Operations:**
```sql
-- Create order
INSERT INTO orders (username, fullName, address, city, state, 
                   pincode, phone, paymentMethod, totalPrice, status)
VALUES ('testuser', 'John Doe', '123 Main St', ..., 9000.0, 'Confirmed');

-- Get order ID (use LAST_INSERT_ID())
SET @order_id = LAST_INSERT_ID();

-- Create order items
INSERT INTO order_items (order_id, watch_id, quantity, selectedColor, selectedSize)
SELECT @order_id, watch_id, quantity, 'Default', 'Default'
FROM cart_items WHERE sessionId = 'ABC123';

-- Clear cart
DELETE FROM cart_items WHERE sessionId = 'ABC123';
```

---

#### GET /orders

**Authentication:** REQUIRED

**Query:**
```sql
SELECT * FROM orders 
WHERE username = 'testuser'
ORDER BY createdAt DESC;

-- Get order items
SELECT oi.*, w.name, w.brand, w.price
FROM order_items oi
JOIN watches w ON oi.watch_id = w.id
WHERE oi.order_id = 1;
```

**Display:**
- Order list with date, total, status
- Click order to see details
- Cancel button (if status != 'Cancelled')

---

#### POST /orders/cancel/{orderId}

**Authentication:** REQUIRED

**Validation:**
- User owns this order
- Status != 'Cancelled'

**Query:**
```sql
UPDATE orders SET status = 'Cancelled' WHERE id = 1;
```

---

## Test Scenarios

### Scenario 1: New Guest Purchase

**Objective:** Complete purchase without registration

**Steps:**
```
1. GET / 
   - View homepage

2. POST /cart/add/1
   - Add Rolex to cart

3. POST /cart/add/2
   - Add Omega to cart

4. GET /cart
   - Verify 2 items in cart
   - Verify total = price1 + price2

5. POST /cart/update/1?quantity=2
   - Change Rolex quantity to 2

6. GET /cart
   - Verify total updated

7. GET /checkout/cart
   - Expected: Redirect to /login (not authenticated)

8. POST /checkout/place with form data
   - Expected: Redirect to /login
```

**Validation Points:**
- ✓ Cart persists with session
- ✓ Quantity calculations correct
- ✓ Auth check working on checkout

---

### Scenario 2: Complete User Journey

**Objective:** Register, shop, checkout, order

**Steps:**
```
1. POST /register
   - username: buyer1
   - password: Buyer@123
   - email: buyer1@example.com
   - firstName: Jane
   - lastName: Smith

2. POST /login
   - username: buyer1
   - password: Buyer@123
   - Response: 302 to /

3. GET /category/Luxury
   - Browse luxury watches

4. GET /watch/1
   - View product details
   - See Add to Cart button

5. POST /cart/add/1
   - Add watch to cart

6. GET /cart
   - Verify in cart

7. GET /checkout/cart
   - View checkout page
   - See pre-filled name, address

8. POST /checkout/place
   - Form data pre-filled
   - Override if needed
   - Submit order

9. GET /orders
   - See order in history
   - Status: Confirmed

10. POST /orders/cancel/1
    - Cancel order
    - Status: Cancelled
```

**Validation Points:**
- ✓ Registration creates user record
- ✓ Login creates session
- ✓ Cart operations work
- ✓ Checkout form pre-populated
- ✓ Order created in DB
- ✓ Order cancellation works

---

### Scenario 3: Wishlist Functionality

**Objective:** Add items to wishlist

**Steps:**
```
1. POST /login (authenticate)

2. POST /wishlist/add/1
   - Add Rolex to wishlist

3. POST /wishlist/add/2
   - Add Omega to wishlist

4. GET /wishlist
   - Verify 2 items shown

5. POST /cart/add/1
   - Add wishlisted item to cart

6. POST /wishlist/remove/1
   - Remove from wishlist

7. GET /wishlist
   - Verify 1 item remains

8. POST /wishlist/clear
   - Empty wishlist

9. GET /wishlist
   - Verify empty
```

---

### Scenario 4: Session Persistence

**Objective:** Verify session data persists

**Steps:**
```
1. POST /cart/add/1 (GUEST)
   - Add to cart without login

2. GET /cart
   - Verify item in cart

3. POST /register
   - Create account

4. POST /login
   - Login

5. GET /cart
   - Session continues
   - Item still in cart (sessionId linked)

6. POST /logout
   - Logout

7. New browser/session

8. GET /cart
   - Different sessionId
   - Cart empty (new session)
```

---

## Common Errors & Solutions

### Error: "Invalid username and password"

**Possible Causes:**
- Wrong username or password
- Username/password case sensitive
- Account doesn't exist
- Account disabled

**Solution:**
```
1. Double-check credentials
2. Register new account if needed
3. Verify username in MySQL:
   SELECT * FROM users WHERE username = 'testuser';
```

---

### Error: "Please fill in all required fields"

**Possible Causes:**
- One or more form fields empty
- Null values passed

**Solution:**
```
Ensure in POST /checkout/place:
- fullName: not empty
- address: not empty  
- city: not empty
- state: not empty
- pincode: not empty
- phone: not empty
- paymentMethod: not empty
```

**Debug in Postman:**
1. Go to Body tab
2. Check all fields have values
3. No empty key-value pairs

---

### Error: "No message available" (404 Error)

**Possible Causes:**
- Route doesn't exist
- Typo in endpoint
- Wrong HTTP method

**Solution:**
```
Verify endpoint:
- Check URL spelling
- Verify HTTP method (GET/POST)
- Example: POST /checkout/place (not GET)
- Example: /cart/add/1 (not /add/cart/1)
```

---

### Error: "Page cannot be displayed" Connection Refused

**Possible Causes:**
- Spring Boot not running
- Wrong port (not 8080)
- Firewall blocking

**Solution:**
```
1. Start Spring Boot:
   mvn spring-boot:run

2. Wait for message:
   "Started WatchstoreApplication in X seconds"

3. Test connection:
   curl http://localhost:8080

4. In Postman, verify base_url = http://localhost:8080
```

---

### Error: "Redirect loop" or "Too many redirects"

**Possible Causes:**
- Authentication check failing
- Redirect not followed
- Cookie not being set

**Solution:**
1. In Postman Settings
2. Enable "Automatically follow redirects"
3. Ensure cookies enabled
4. Login first before accessing protected endpoints

---

### Error: "CSRF token validation failed"

**Cause:** CSRF protection enabled in security config

**Solution:**
- Current config has CSRF disabled for simplicity
- If enabled, include CSRF token in requests

---

### Cart Items Lost After Refresh

**Cause:** Browser cookies not being sent

**Solution:**
1. Verify browser accepts cookies
2. In Postman, go to Cookies tab
3. Check JSESSIONID exists
4. Database should still have cart_items

---

### Order Not Appearing in /orders

**Cause:** Viewing orders for different user

**Solution:**
```
Verify:
1. Logged in as correct user
2. Order was created (GET /orders)
3. Check DB:
   SELECT * FROM orders WHERE username = 'testuser';
```

---

## Quick Command Reference

### Starting Application

```bash
# Terminal at D:\Watch
mvn spring-boot:run

# Or build first
mvn clean package
java -jar target/watchstore-0.0.1-SNAPSHOT.jar
```

### Testing in Postman

```
1. Import: Postman_Collection.json
2. Set environment: base_url = http://localhost:8080
3. Enable cookies
4. Run requests in order
```

### Database Connection

```
Host: localhost
Port: 3306
Database: watch_store
Username: root
Password: your_configured_password
```

### View Logs

```bash
# Spring Boot console output shows:
- Startup messages
- SQL queries (if enabled)
- Errors and exceptions
- Access logs

Level: INFO (default)
Can enable debug: --debug in cmd or application.properties
```

---

## Performance Testing

### Load Test Endpoints

Test with multiple requests to identify bottlenecks:

```
Sequential Requests (simulate user flow):
- GET / (homepage)  
- GET /watch/{id} (product)
- POST /cart/add/{id} (add to cart)
- GET /cart (view cart)
- POST /checkout/place (place order)

Measure:
- Response time
- DB query time
- Memory usage
```

### Database Optimization

```sql
-- Add indexes for common queries
CREATE INDEX idx_watch_brand ON watches(brand);
CREATE INDEX idx_watch_category ON watches(category);
CREATE INDEX idx_orders_username ON orders(username);
CREATE INDEX idx_cart_sessionId ON cart_items(sessionId);

-- Run regularly
ANALYZE TABLE watches;
ANALYZE TABLE orders;
ANALYZE TABLE cart_items;
```

---

**Document Version:** 1.0  
**Created:** April 18, 2026  
