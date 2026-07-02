# E-Bookstore Backend

Spring Boot backend for the E-Bookstore Platform.

## Technologies Used

- Java 21
- Spring Boot 3.2.5
- Spring Security with JWT
- Spring Data JPA
- H2 Database (Development)
- MySQL (Production)
- Maven

## Prerequisites

- JDK 21 or higher
- Maven 3.6+
- MySQL 8.0+ (for production)

## Setup Instructions

### 1. Clone the repository

```bash
cd e-bookstore-platform/backend
```

### 2. Configure Database

The application uses H2 in-memory database by default for development.

For production with MySQL:
1. Create a MySQL database named `ebookstore`
2. Update `src/main/resources/application.properties`:
   - Uncomment MySQL configuration
   - Comment out H2 configuration
   - Update username and password

### 3. Build the project

```bash
mvn clean install
```

### 4. Run the application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/auth/validate` - Validate JWT token

### Books
- `GET /api/books` - Get all books (paginated)
- `GET /api/books/{id}` - Get book by ID
- `GET /api/books/isbn/{isbn}` - Get book by ISBN
- `GET /api/books/category/{category}` - Get books by category
- `GET /api/books/author/{author}` - Get books by author
- `GET /api/books/featured` - Get featured books
- `GET /api/books/bestsellers` - Get bestseller books
- `GET /api/books/new-arrivals` - Get new arrival books
- `GET /api/books/search?keyword={keyword}` - Search books
- `GET /api/books/categories` - Get all categories
- `GET /api/books/authors` - Get all authors
- `POST /api/books` - Create book (Admin only)
- `PUT /api/books/{id}` - Update book (Admin only)
- `DELETE /api/books/{id}` - Delete book (Admin only)

### Cart (Coming soon)
- Cart management endpoints

### Orders (Coming soon)
- Order management endpoints

## H2 Console

Access H2 console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ebookstore`
- Username: `sa`
- Password: (leave empty)

## Default Admin User

Create an admin user by registering and then manually updating the role in the database:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

## Security

- JWT-based authentication
- Password encryption using BCrypt
- Role-based access control (USER, ADMIN)
- CORS enabled for Angular frontend

## Testing

Run tests:
```bash
mvn test
```

## Building for Production

```bash
mvn clean package -DskipTests
```

The JAR file will be created in the `target` directory.

Run the JAR:
```bash
java -jar target/ebookstore-backend-1.0.0.jar