# Watch Store - Complete API Documentation

## Base URL
```
http://localhost:8080
```

---

## 1. AUTHENTICATION & USER MANAGEMENT

### 1.1 User Registration
**Endpoint:** `/register`  
**Method:** `POST`  
**Authentication:** Not Required  
**Content-Type:** `application/x-www-form-urlencoded`

**Request Body:**
```
username=testuser&password=password123&email=test@example.com&firstName=John&lastName=Doe
```

**Response (Success):**
- Status: 302 Redirect to `/login`
- Response Body: HTML Login page
- Success Message: "Registration successful! Please login with your credentials."

**Response (Error):**
- Status: 200
- Response Body: HTML Register page with error
- Error Message: "Registration failed. Please try again."

**Example in cURL:**
```bash
curl -X POST http://localhost:8080/register \
  -d "username=testuser&password=pass123&email=test@example.com&firstName=John&lastName=Doe"
```

---

### 1.2 User Login
**Endpoint:** `/login`  
**Method:** `POST`  
**Authentication:** Not Required  
**Content-Type:** `application/x-www-form-urlencoded`

**Request Body:**
```
username=testuser&password=password123
```

**Response (Success):**
- Status: 302 Redirect to Home (/)
- Sets Session Cookie with JSESSIONID
- Authenticated user context established

**Response (Error):**
- Status: 302 Redirect to `/login?error`
- Shows "Invalid username and password"

**Example in cURL:**
```bash
curl -c cookies.txt -X POST http://localhost:8080/login \
  -d "username=testuser&password=password123"
```

---

### 1.3 User Logout
**Endpoint:** `/logout`  
**Method:** `POST`  
**Authentication:** Required

**Request Body:**
```
(empty)
```

**Response (Success):**
- Status: 302 Redirect to `/`
- Session invalidated
- Session cookie cleared

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/logout
```

---

## 2. WATCH/PRODUCT MANAGEMENT

### 2.1 Get All Watches (Homepage)
**Endpoint:** `/`  
**Method:** `GET`  
**Authentication:** Not Required

**Query Parameters:** None

**Response (Success):**
- Status: 200 OK
- Response Body: HTML homepage with watch list
- Includes: watches array, cartItemCount

**Example in cURL:**
```bash
curl http://localhost:8080/
```

---

### 2.2 Get Watch by ID (Product Details)
**Endpoint:** `/watch/{id}`  
**Method:** `GET`  
**Authentication:** Not Required

**Path Parameters:**
- `id` (Long): Watch ID

**Response (Success):**
- Status: 200 OK
- Response Body: HTML product details page
- Includes: watch object with name, brand, price, description, imageUrl, category

**Response (Not Found):**
- Status: 302 Redirect to `/`

**Example in cURL:**
```bash
curl http://localhost:8080/watch/1
```

**Response Body Example (embedded in HTML):**
```json
{
  "id": 1,
  "name": "Rolex Submariner",
  "brand": "Rolex",
  "category": "Luxury",
  "price": 9000.0,
  "description": "Premium Swiss watch",
  "imageUrl": "https://example.com/image.jpg"
}
```

---

### 2.3 Get Watches by Category
**Endpoint:** `/category/{category}`  
**Method:** `GET`  
**Authentication:** Not Required

**Path Parameters:**
- `category` (String): Category name (Men, Women, Sports, Luxury, etc.)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML category page
- Includes: watches array filtered by category

**Example in cURL:**
```bash
curl http://localhost:8080/category/Luxury
```

---

### 2.4 Get Watches by Brand
**Endpoint:** `/brand/{brand}`  
**Method:** `GET`  
**Authentication:** Not Required

**Path Parameters:**
- `brand` (String): Brand name (Rolex, Omega, Seiko, etc.)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML category page with brand filters
- Includes: watches array filtered by brand

**Example in cURL:**
```bash
curl http://localhost:8080/brand/Rolex
```

---

## 3. CART MANAGEMENT

### 3.1 Add to Cart
**Endpoint:** `/cart/add/{watchId}`  
**Method:** `POST`  
**Authentication:** Not Required (Session-based)

**Path Parameters:**
- `watchId` (Long): ID of watch to add

**Request Body:** Empty

**Response:**
- Status: 302 Redirect to `/`
- Session cart updated
- Cart item count incremented

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/cart/add/1
```

---

### 3.2 View Cart
**Endpoint:** `/cart`  
**Method:** `GET`  
**Authentication:** Not Required

**Response (Success):**
- Status: 200 OK
- Response Body: HTML cart page
- Includes:
  - cartItems array: [{ id, watch, quantity, totalPrice }, ...]
  - cartTotal: double
  - cartItemCount: int

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/cart
```

---

### 3.3 Remove from Cart
**Endpoint:** `/cart/remove/{cartItemId}`  
**Method:** `POST`  
**Authentication:** Not Required

**Path Parameters:**
- `cartItemId` (Long): ID of cart item to remove

**Response:**
- Status: 302 Redirect to `/cart`
- Item removed from session cart

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/cart/remove/5
```

---

### 3.4 Update Cart Item Quantity
**Endpoint:** `/cart/update/{cartItemId}`  
**Method:** `POST`  
**Authentication:** Not Required

**Path Parameters:**
- `cartItemId` (Long): ID of cart item

**Query Parameters:**
- `quantity` (int): New quantity value

**Response:**
- Status: 302 Redirect to `/cart`
- Item quantity updated

**Example in cURL:**
```bash
curl -b cookies.txt -X POST "http://localhost:8080/cart/update/5?quantity=3"
```

---

### 3.5 Clear Cart
**Endpoint:** `/cart/clear`  
**Method:** `POST`  
**Authentication:** Not Required

**Response:**
- Status: 302 Redirect to `/cart`
- All items removed from session cart

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/cart/clear
```

---

## 4. ORDER MANAGEMENT

### 4.1 Checkout Single Product
**Endpoint:** `/checkout/{watchId}`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Path Parameters:**
- `watchId` (Long): Watch ID to checkout

**Response (Success):**
- Status: 200 OK
- Response Body: HTML checkout page
- Includes:
  - watch: Watch object
  - orderForm: OrderForm object (pre-filled with user data)
  - colors: ["Black", "Silver", "Navy Blue", "Rose Gold"]
  - sizes: ["38mm", "40mm", "42mm", "44mm"]
  - paymentMethods: ["Cash on Delivery", "UPI", "Credit/Debit Card"]

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login?redirect=/checkout/{watchId}`

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/checkout/1
```

---

### 4.2 Place Order (Single Product)
**Endpoint:** `/checkout/place`  
**Method:** `POST`  
**Authentication:** Required (Login)  
**Content-Type:** `application/x-www-form-urlencoded`

**Request Body:**
```
watchId=1&quantity=1&selectedColor=Black&selectedSize=42mm&fullName=John+Doe&address=123+Main+St&city=New+York&state=NY&pincode=10001&phone=5551234567&paymentMethod=Cash+on+Delivery
```

**Response (Success):**
- Status: 200 OK
- Response Body: HTML order confirmation page
- Includes: order object with id, totalPrice, status, orderItems

**Response (Validation Error):**
- Status: 302 Redirect to `/cart`
- Error Message: "Please fill in all required fields before placing your order."

**Example Response (JSON representation):**
```json
{
  "id": 1,
  "username": "testuser",
  "fullName": "John Doe",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "pincode": "10001",
  "phone": "5551234567",
  "paymentMethod": "Cash on Delivery",
  "totalPrice": 9000.0,
  "status": "Confirmed",
  "createdAt": "2026-04-18T20:45:00",
  "orderItems": [
    {
      "id": 1,
      "watch": {
        "id": 1,
        "name": "Rolex Submariner",
        "brand": "Rolex",
        "price": 9000.0
      },
      "quantity": 1,
      "selectedColor": "Black",
      "selectedSize": "42mm",
      "totalPrice": 9000.0
    }
  ]
}
```

---

### 4.3 View My Orders
**Endpoint:** `/orders`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML orders page
- Includes: orders array (sorted by createdAt desc)

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login`

**Example Response (JSON representation):**
```json
{
  "orders": [
    {
      "id": 1,
      "username": "testuser",
      "fullName": "John Doe",
      "address": "123 Main St",
      "city": "New York",
      "state": "NY",
      "pincode": "10001",
      "phone": "5551234567",
      "totalPrice": 9000.0,
      "status": "Confirmed",
      "createdAt": "2026-04-18T20:45:00",
      "orderItems": [...]
    }
  ]
}
```

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/orders
```

---

### 4.4 Cancel Order
**Endpoint:** `/orders/cancel/{orderId}`  
**Method:** `POST`  
**Authentication:** Required (Login)

**Path Parameters:**
- `orderId` (Long): Order ID to cancel

**Response (Success):**
- Status: 302 Redirect to `/orders`
- Order status changed to "Cancelled"

**Response (Error - Not Owner):**
- Status: 302 Redirect to `/orders`
- No changes made

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/orders/cancel/1
```

---

### 4.5 Checkout from Cart
**Endpoint:** `/checkout/cart`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML checkout page with cart items
- Includes: cartItems, cartTotal, orderForm

**Response (Empty Cart):**
- Status: 302 Redirect to `/cart`

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login?redirect=/checkout/cart`

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/checkout/cart
```

---

### 4.6 Place Order (from Cart)
**Endpoint:** `/checkout/place`  
**Method:** `POST`  
**Authentication:** Required (Login)

**Request Body:**
```
quantity=&selectedColor=&selectedSize=&fullName=John+Doe&address=123+Main+St&city=New+York&state=NY&pincode=10001&phone=5551234567&paymentMethod=Cash+on+Delivery
```

**Response (Success):**
- Status: 200 OK
- Response Body: HTML order confirmation page
- Cart cleared after order placement
- Includes: order object

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/checkout/place \
  -d "fullName=John+Doe&address=123+Main+St&city=New+York&state=NY&pincode=10001&phone=5551234567&paymentMethod=Cash+on+Delivery"
```

---

## 5. WISHLIST MANAGEMENT

### 5.1 Add to Wishlist
**Endpoint:** `/wishlist/add/{watchId}`  
**Method:** `POST`  
**Authentication:** Required (Login)

**Path Parameters:**
- `watchId` (Long): Watch ID to add to wishlist

**Response:**
- Status: 302 Redirect to `/watch/{watchId}`
- Item added to user's wishlist

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/wishlist/add/1
```

---

### 5.2 View Wishlist
**Endpoint:** `/wishlist`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML wishlist page
- Includes: wishlistItems array

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login`

**Example Response (JSON representation):**
```json
{
  "wishlistItems": [
    {
      "id": 1,
      "watch": {
        "id": 1,
        "name": "Rolex Submariner",
        "brand": "Rolex",
        "price": 9000.0,
        "category": "Luxury"
      },
      "username": "testuser",
      "addedAt": "2026-04-18T20:40:00"
    }
  ],
  "cartItemCount": 0
}
```

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/wishlist
```

---

### 5.3 Remove from Wishlist
**Endpoint:** `/wishlist/remove/{wishlistItemId}`  
**Method:** `POST`  
**Authentication:** Required (Login)

**Path Parameters:**
- `wishlistItemId` (Long): Wishlist item ID to remove

**Response:**
- Status: 302 Redirect to `/wishlist`
- Item removed from wishlist

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/wishlist/remove/1
```

---

### 5.4 Clear Wishlist
**Endpoint:** `/wishlist/clear`  
**Method:** `POST`  
**Authentication:** Required (Login)

**Response:**
- Status: 302 Redirect to `/wishlist`
- All items removed from wishlist

**Example in cURL:**
```bash
curl -b cookies.txt -X POST http://localhost:8080/wishlist/clear
```

---

## 6. USER PROFILE

### 6.1 View Profile
**Endpoint:** `/profile`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML profile page
- Includes: User details from session

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login`

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/profile
```

---

### 6.2 View Settings
**Endpoint:** `/settings`  
**Method:** `GET`  
**Authentication:** Required (Login)

**Response (Success):**
- Status: 200 OK
- Response Body: HTML settings page

**Response (Not Authenticated):**
- Status: 302 Redirect to `/login?redirect=/settings`

**Example in cURL:**
```bash
curl -b cookies.txt http://localhost:8080/settings
```

---

## 7. RESPONSE CODES

| Code | Meaning |
|------|---------|
| 200 | OK - Request succeeded |
| 302 | Redirect - Page moved/action complete |
| 400 | Bad Request - Invalid parameters |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Permission denied |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error |

---

## 8. DATA MODELS

### User Model
```
{
  "id": Long,
  "username": String,
  "password": String (hashed),
  "email": String,
  "firstName": String,
  "lastName": String,
  "phone": String,
  "address": String,
  "city": String,
  "state": String,
  "zipCode": String,
  "country": String,
  "role": String (default: "USER"),
  "enabled": boolean (default: true),
  "createdAt": LocalDateTime,
  "updatedAt": LocalDateTime
}
```

### Watch Model
```
{
  "id": Long,
  "name": String,
  "brand": String,
  "category": String,
  "price": double,
  "description": String,
  "imageUrl": String
}
```

### CartItem Model
```
{
  "id": Long,
  "watch": Watch,
  "quantity": int,
  "sessionId": String,
  "totalPrice": double (calculated: watch.price * quantity)
}
```

### Order Model
```
{
  "id": Long,
  "username": String,
  "fullName": String,
  "address": String,
  "city": String,
  "state": String,
  "pincode": String,
  "phone": String,
  "paymentMethod": String,
  "totalPrice": double,
  "status": String (Confirmed, Cancelled),
  "createdAt": LocalDateTime,
  "orderItems": List<OrderItem>
}
```

### OrderItem Model
```
{
  "id": Long,
  "order": Order,
  "watch": Watch,
  "quantity": int,
  "selectedColor": String,
  "selectedSize": String,
  "totalPrice": double (calculated: watch.price * quantity)
}
```

### WishlistItem Model
```
{
  "id": Long,
  "watch": Watch,
  "username": String,
  "addedAt": LocalDateTime
}
```

### OrderForm Model
```
{
  "watchId": Long,
  "quantity": int (default: 1),
  "selectedColor": String (default: "Black"),
  "selectedSize": String (default: "42mm"),
  "fullName": String (required),
  "address": String (required),
  "city": String (required),
  "state": String (required),
  "pincode": String (required),
  "phone": String (required),
  "paymentMethod": String (required)
}
```

---

## 9. TESTING IN POSTMAN

### Import Collection Steps:
1. Open Postman
2. Create new Collection: "Watch Store API"
3. Add requests using examples from each section above
4. Set environment variable: `base_url = http://localhost:8080`
5. For authenticated endpoints, first login to get session cookie
6. Select "Cookies" option to maintain session across requests

### Common Headers:
```
Content-Type: application/x-www-form-urlencoded
Accept: text/html,application/xhtml+xml
```

---

## 10. IMPORTANT NOTES

1. **Session Management**: Cart is session-based, so maintaining session cookies is crucial
2. **Authentication**: Login required for checkout, wishlist, orders, profile, and settings
3. **Redirect-based Flow**: Most endpoints use redirects, so follow redirects in your client
4. **Response Format**: Pages return HTML (Thymeleaf templates), not JSON APIs
5. **Validation**: OrderForm requires all fields to be filled
6. **Authorization**: Users can only view/cancel their own orders

---

**Last Updated:** April 18, 2026  
**Version:** 1.0
