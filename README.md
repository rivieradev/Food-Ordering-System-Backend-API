# Food Ordering System - Backend API

A Java 21 Spring Boot REST API for an online food ordering system. This backend provides complete CRUD operations for managing users, food items, and orders with an in-memory H2 database.

## Features

- 👤 **User Management** - Customer registration and profile management
- 🍕 **Food Menu** - Food items with categories, pricing, and availability
- 📋 **Order Processing** - Complete order lifecycle management
- 💾 **In-Memory Database** - H2 database for development and testing
- 📚 **API Documentation** - Interactive Swagger UI for testing
- ✅ **Input Validation** - Comprehensive request validation
- 🏗️ **Clean Architecture** - Service layer with dependency injection

## Tech Stack

- **Java 21** - Latest LTS version
- **Spring Boot 3.2.0** - Web framework and dependency injection
- **Spring Data JPA** - Database operations
- **H2 Database** - In-memory database
- **Maven** - Build tool
- **Swagger/OpenAPI** - API documentation and testing

## Quick Setup

### Prerequisites
- Java 21 installed
- Maven 3.6+ installed

### Installation
1. Clone the repository
2. Navigate to the project directory
3. Install dependencies:
   ```bash
   mvn clean install
   ```

### Run the Application
```bash
mvn spring-boot:run
```

The application will start on **http://localhost:8080**

## Testing the API

### Swagger UI (Recommended)
Open your browser and go to: **http://localhost:8080/swagger-ui/index.html**

This provides an interactive interface to test all API endpoints with example requests and responses.

### Database Console
Access the H2 database console at: **http://localhost:8080/h2-console**

**Connection Details:**
- **JDBC URL:** `jdbc:h2:mem:foodorderdb`
- **Username:** `sa`
- **Password:** (leave empty)

## API Endpoints

### Users (`/api/users`)
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/email/{email}` - Get user by email
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Food Items (`/api/foods`)
- `GET /api/foods` - Get all food items
- `GET /api/foods/available` - Get available food items
- `GET /api/foods/category/{category}` - Get foods by category
- `GET /api/foods/search?name=` - Search foods by name
- `POST /api/foods` - Create new food item
- `PUT /api/foods/{id}` - Update food item
- `PATCH /api/foods/{id}/availability` - Update availability
- `DELETE /api/foods/{id}` - Delete food item

### Orders (`/api/orders`)
- `GET /api/orders` - Get all orders
- `GET /api/orders/user/{userId}` - Get orders by user
- `GET /api/orders/status/{status}` - Get orders by status
- `POST /api/orders` - Create new order
- `PATCH /api/orders/{id}/status` - Update order status
- `PATCH /api/orders/{id}/cancel` - Cancel order
- `DELETE /api/orders/{id}` - Delete order

## Example Usage

### 1. Create a User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "+1234567890",
    "address": "123 Main St, City, State"
  }'
```

### 2. Create a Food Item
```bash
curl -X POST http://localhost:8080/api/foods \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Margherita Pizza",
    "description": "Classic pizza with tomato, mozzarella, and basil",
    "price": 12.99,
    "category": "PIZZA",
    "available": true
  }'
```

### 3. Place an Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "deliveryAddress": "123 Main St, City, State",
    "orderItems": [
      {
        "foodId": 1,
        "quantity": 2
      }
    ],
    "notes": "Extra cheese please"
  }'
```

## Development Commands

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package the application
mvn clean package

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Project Structure

```
src/main/java/com/foodorder/
├── controller/     # REST API endpoints
├── service/        # Business logic layer
├── repository/     # Data access layer
├── entity/         # JPA entities
├── dto/           # Data transfer objects
└── FoodOrderingApplication.java
```

## Food Categories

Available categories: `APPETIZER`, `MAIN_COURSE`, `DESSERT`, `BEVERAGE`, `SALAD`, `SOUP`, `PIZZA`, `BURGER`, `PASTA`, `SEAFOOD`

## Order Status Flow

`PENDING` → `CONFIRMED` → `PREPARING` → `OUT_FOR_DELIVERY` → `DELIVERED`

Orders can be `CANCELLED` if status is `PENDING` or `CONFIRMED`.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is for educational and development purposes.