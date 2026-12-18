# Shopping Cart REST API

A beginner-friendly Spring Boot REST API for managing products, a shopping cart, and checkout.

## Features
- Add, view, and update products
- Add products to the cart
- View cart items and total amount
- Update cart quantity and remove cart items
- Checkout and calculate the final amount

## Requirements
- Java 21
- Maven 3.6+
- Postman

## Run the application
From the project folder, run:

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/products` | Add a product |
| GET | `/api/products` | View all products |
| PUT | `/api/products/{id}` | Update a product |
| POST | `/api/cart/items` | Add a product to cart |
| GET | `/api/cart` | View cart and total |
| PUT | `/api/cart/items/{productId}` | Update cart quantity |
| DELETE | `/api/cart/items/{productId}` | Remove an item |
| POST | `/api/cart/checkout` | Complete checkout |

## Example requests

Add product:
```json
{ "name": "Laptop", "price": 50000 }
```

Add to cart:
```json
{ "productId": 1, "quantity": 2 }
```

Update product:
```json
{ "name": "Laptop", "price": 52000 }
```

Update cart quantity:
```json
{ "quantity": 3 }
```

## Important note
This beginner version stores products and cart items in memory. Data resets when the application is restarted. It does not use a database or frontend; all APIs can be tested using Postman.

Import the Postman collection from `postman/ShoppingCart-REST-API.postman_collection.json`.
