# Legacy E-commerce API Testing Guide

This guide provides step-by-step instructions and examples for testing the EJB/Servlet-based REST APIs.

## Prerequisites

Ensure the application is running:
```bash
cd legacy-ecommerce
docker-compose up -d
# Wait for WildFly to deploy the application (2-3 minutes)
# Check WildFly is ready
curl http://localhost:9990
```

Application will be available at: `http://localhost:8080`

## API Test Examples

### 1. Get All Customers

```bash
curl http://localhost:8080/api/customers
```

**Expected Response:**
```json
[]
```
(Empty array if no customers exist yet)

---

### 2. Create Customer

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Adnane",
    "lastName": "Miliari",
    "email": "adnane.miliari@example.ma",
    "phone": "+212661234567",
    "address": "Rue Allal Ben Abdellah, Immeuble Riad",
    "city": "Rabat",
    "country": "Morocco",
    "postalCode": "10000"
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "firstName": "Adnane",
  "lastName": "Miliari",
  "email": "adnane.miliari@example.ma",
  "phone": "+212661234567",
  "address": "Rue Allal Ben Abdellah, Immeuble Riad",
  "city": "Rabat",
  "country": "Morocco",
  "postalCode": "10000"
}
```

---

### 3. Get Customer by ID

```bash
curl http://localhost:8080/api/customers/1
```

**Expected Response:**
```json
{
  "id": 1,
  "firstName": "Adnane",
  "lastName": "Miliari",
  "email": "adnane.miliari@example.ma",
  "phone": "+212661234567",
  "address": "Rue Allal Ben Abdellah, Immeuble Riad",
  "city": "Rabat",
  "country": "Morocco",
  "postalCode": "10000"
}
```

---

### 4. Create Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Handcrafted Berber Carpet",
    "description": "Traditional handwoven Berber carpet from Atlas Mountains",
    "sku": "CARPET-001",
    "price": 1499.00,
    "category": "Home Decor",
    "stockQuantity": 20
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Handcrafted Berber Carpet",
  "description": "Traditional handwoven Berber carpet from Atlas Mountains",
  "sku": "CARPET-001",
  "price": 1499.00,
  "category": "Home Decor",
  "stockQuantity": 20,
  "active": true
}
```

---

### 5. Get All Products

```bash
curl http://localhost:8080/api/products
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "name": "Handcrafted Berber Carpet",
    "sku": "CARPET-001",
    "price": 1499.00,
    "stockQuantity": 20,
    "active": true
  }
]
```

---

### 6. Complete Order Flow

The order flow uses stateful EJB with HTTP sessions. Use a cookie jar to maintain the session:

```bash
# Set variables
BASE="http://localhost:8080"
COOKIES="-c /tmp/legacy-cookies.txt -b /tmp/legacy-cookies.txt"

# Clean up previous session
rm -f /tmp/legacy-cookies.txt

# Step 1: Initialize order for customer 1
curl -sS $COOKIES -X POST "$BASE/api/orders/init?customerId=1"

# Step 2: Add product to cart (product 1, quantity 2)
curl -sS $COOKIES -X POST "$BASE/api/orders/items?productId=1&quantity=2"

# Step 3: View cart items
curl -sS $COOKIES "$BASE/api/orders/items"

# Step 4: Get cart total
curl -sS $COOKIES "$BASE/api/orders/total"

# Step 5: Submit order
curl -sS $COOKIES -X POST "$BASE/api/orders/submit"
```

---

## Notes

- **Session Scope:** Order operations (init, add to cart, submit) must use the same HTTP session
- **Port:** Legacy app runs on `8080` & modern app runs on `8081`
- **Startup Time:** WildFly takes 2-3 minutes to fully start and deploy
- **Management Console:** Access WildFly admin at `http://localhost:9990` (admin/admin123)
