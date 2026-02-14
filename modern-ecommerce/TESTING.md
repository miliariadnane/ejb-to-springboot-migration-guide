# Modern E-commerce API Testing Guide

This guide provides step-by-step instructions and examples for testing the Spring Boot REST APIs.

## Prerequisites

Ensure the application is running:
```bash
cd modern-ecommerce
docker-compose up -
curl http://localhost:8081/actuator/health
```

Expected response: `{"status":"UP"}`

## API Test Examples

### 1. Health Check

```bash
curl http://localhost:8081/actuator/health
```

**Expected Response:**
```json
{"status":"UP"}
```

---

### 2. Create Customer

```bash
curl -X POST http://localhost:8081/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Adnane",
    "lastName": "Miliari",
    "email": "adnane.miliari@example.ma",
    "phone": "+212612345678",
    "address": "Avenue Mohammed V, Résidence Al Amal",
    "city": "Casablanca",
    "country": "Morocco",
    "postalCode": "20250"
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "firstName": "Adnane",
  "lastName": "Miliari",
  "email": "adnane.miliari@example.ma",
  "phone": "+212612345678",
  "address": "Avenue Mohammed V, Résidence Al Amal",
  "city": "Casablanca",
  "country": "Morocco",
  "postalCode": "20250"
}
```

---

### 3. Get All Customers

```bash
curl http://localhost:8081/api/customers
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "firstName": "Adnane",
    "lastName": "Miliari",
    "email": "adnane.miliari@example.ma",
    "phone": "+212612345678",
    "address": "Avenue Mohammed V, Résidence Al Amal",
    "city": "Casablanca",
    "country": "Morocco",
    "postalCode": "20250"
  }
]
```

---

### 4. Create Product

```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Moroccan Argan Oil",
    "description": "100% pure organic Argan oil from Essaouira",
    "sku": "ARGAN-001",
    "price": 299.00,
    "category": "Beauty",
    "stockQuantity": 50,
    "active": true
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Moroccan Argan Oil",
  "description": "100% pure organic Argan oil from Essaouira",
  "sku": "ARGAN-001",
  "price": 299.00,
  "category": "Beauty",
  "stockQuantity": 50,
  "active": true
}
```

---

### 5. Get Available Products

```bash
curl http://localhost:8081/api/products/available
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "name": "Moroccan Argan Oil",
    "sku": "ARGAN-001",
    "price": 299.00,
    "stockQuantity": 50,
    "active": true
  }
]
```

---

### 6. Complete Order Flow (Session-Based)

The order flow uses HTTP sessions to maintain shopping cart state. Use a cookie jar to maintain the session across requests:

```bash
# Set variables
BASE="http://localhost:8081"
COOKIES="-c /tmp/ecom-cookies.txt -b /tmp/ecom-cookies.txt"

# Clean up previous session
rm -f /tmp/ecom-cookies.txt

# Step 1: Initialize order for customer 1
curl -sS $COOKIES -X POST "$BASE/api/orders/init?customerId=1"

# Step 2: Add product to cart
curl -sS $COOKIES -X POST "$BASE/api/orders/cart/items?productId=1&quantity=2"

# Step 3: View cart items
curl -sS $COOKIES "$BASE/api/orders/cart/items"

# Step 4: Get cart total
curl -sS $COOKIES "$BASE/api/orders/cart/total"

# Step 5: Set shipping address (optional)
curl -sS $COOKIES -X POST "$BASE/api/orders/shipping" \
  -H "Content-Type: application/json" \
  -d '{
    "address": "Boulevard Zerktouni, Appartement 12",
    "city": "Rabat",
    "country": "Morocco",
    "postalCode": "10000"
  }'

# Step 6: Submit order
curl -sS $COOKIES -X POST "$BASE/api/orders/submit"
```

---

### 7. Get Order by ID

```bash
curl http://localhost:8081/api/orders/1
```

**Expected Response:**
```json
{
  "id": 1,
  "orderNumber": "ORD-1771088843841-5EBFD917",
  "customer": {
    "id": 1,
    "firstName": "Adnane",
    "lastName": "Miliari",
    "email": "adnane.miliari@example.ma"
  },
  "orderItems": [
    {
      "id": 1,
      "product": {
        "id": 1,
        "name": "Moroccan Argan Oil",
        "sku": "ARGAN-001",
        "price": 299.00,
        "stockQuantity": 48,
        "active": true
      },
      "quantity": 2,
      "unitPrice": 299.00,
      "subtotal": 598.00
    }
  ],
  "totalAmount": 598.00,
  "status": "CONFIRMED",
  "orderDate": "2026-02-14T17:07:23.965592"
}
```

---

## Additional Endpoints

For a complete list of all available endpoints, see the controller classes:
- `src/main/java/com/ecommerce/controller/CustomerController.java`
- `src/main/java/com/ecommerce/controller/ProductController.java`
- `src/main/java/com/ecommerce/controller/OrderController.java`
- `src/main/java/com/ecommerce/controller/PaymentController.java`
