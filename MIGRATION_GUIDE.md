# MRF Stock JSON API - Spring Boot Migration

A complete conversion of the PHP Stock JSON API to Spring Boot, maintaining all functionality while adding robust error handling, thread-safe operations, and REST best practices.

## Project Structure

```
src/main/
├── java/com/mrf/stock/
│   ├── StockJsonApplication.java       # Main Spring Boot entry point
│   ├── config/
│   │   └── GlobalExceptionHandler.java # Centralized error handling
│   ├── controller/
│   │   ├── CompanyController.java      # Company REST endpoints
│   │   ├── StocksController.java       # Stocks collection endpoints
│   │   └── StockController.java        # Individual stock endpoints
│   ├── exception/
│   │   ├── DataAccessException.java    # Data layer exceptions
│   │   └── ResourceNotFoundException.java # 404 exceptions
│   ├── model/
│   │   ├── Stock.java                  # Stock entity
│   │   ├── Company.java                # Company entity
│   │   ├── JsonData.java               # Root JSON structure
│   │   └── ApiResponse.java            # Standardized API response
│   ├── service/
│   │   └── StockService.java           # Business logic layer
│   └── util/
│       └── JsonUtil.java               # Thread-safe JSON operations
└── resources/
    ├── application.yml                 # Configuration
    └── data/
        └── mrf_2024.json              # Stock data
```

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- Optional: Docker (for containerized deployment)

## Setup & Installation

### 1. Clone/Navigate to Project

```bash
cd /Users/tejas.thorave/php-stock-json
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

#### Development Mode (with live reload)
```bash
mvn spring-boot:run
```

#### Production Mode (JAR)
```bash
mvn clean package
java -jar target/stock-json-api-1.0.0.jar
```

The application will start on `http://localhost:8080`

## REST API Endpoints

### Company Endpoints

#### Get Company Information
```http
GET /api/company
Content-Type: application/json
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Company information retrieved successfully",
  "data": {
    "name": "MRF Ltd",
    "symbol": "MRF",
    "industry": "Tyres and Rubber",
    "exchange": "NSE",
    "foundedYear": 1946,
    "headquarters": "Chennai, India",
    "website": "https://www.mrftyres.com",
    "stocks": [...]
  }
}
```

### Stocks Collection Endpoints

#### List All Stocks
```http
GET /api/stocks
Content-Type: application/json
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Stocks retrieved successfully",
  "data": [
    {
      "month": "Feb-2024",
      "open": 133500,
      "high": 138000,
      "low": 132500,
      "close": 137200,
      "volume": 1100
    },
    ...
  ]
}
```

#### Create New Stock
```http
POST /api/stocks
Content-Type: application/json

{
  "month": "Dec-2024",
  "open": 155200,
  "high": 158000,
  "low": 154000,
  "close": 157400,
  "volume": 1780
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Stock created successfully",
  "data": {
    "month": "Dec-2024",
    "open": 155200,
    "high": 158000,
    "low": 154000,
    "close": 157400,
    "volume": 1780
  }
}
```

### Individual Stock Endpoints

#### Get Stock by Month
```http
GET /api/stocks/Feb-2024
Content-Type: application/json
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Stock retrieved successfully",
  "data": {
    "month": "Feb-2024",
    "open": 133500,
    "high": 138000,
    "low": 132500,
    "close": 137200,
    "volume": 1100
  }
}
```

#### Update Stock
```http
PUT /api/stocks/Feb-2024
Content-Type: application/json

{
  "close": 137500,
  "volume": 1200
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Stock updated successfully",
  "data": {
    "month": "Feb-2024",
    "open": 133500,
    "high": 138000,
    "low": 132500,
    "close": 137500,
    "volume": 1200
  }
}
```

#### Delete Stock
```http
DELETE /api/stocks/Feb-2024
```

**Response (204 No Content)** - Empty response body

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "error": "Stock must have a month",
  "message": "Invalid request"
}
```

### 404 Not Found
```json
{
  "success": false,
  "error": "Stock with month 'Invalid-Month' not found",
  "message": "Resource not found"
}
```

### 409 Conflict
```json
{
  "success": false,
  "error": "Stock with month 'Feb-2024' already exists",
  "message": "Invalid request"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "error": "Failed to read data file",
  "message": "Internal server error"
}
```

## Thread-Safety & Concurrency

The JSON data layer uses `ReadWriteLock` for thread-safe operations:

- **Read Operations**: Multiple threads can read simultaneously
- **Write Operations**: Exclusive access - only one writer at a time, no readers during write
- **Atomic Writes**: Uses temp file + rename pattern to prevent corruption

## Key Features

✅ **Layered Architecture**
- Clean separation: Controller → Service → Util
- Single Responsibility Principle

✅ **Thread-Safe JSON Operations**
- ReadWriteLock for concurrent access
- Atomic writes with temp file + rename

✅ **Standardized REST Responses**
- Consistent API response structure
- Proper HTTP status codes

✅ **Comprehensive Error Handling**
- Global exception handler
- Custom exceptions for different scenarios
- Meaningful error messages

✅ **Developer Experience**
- Maven build system
- Spring Boot DevTools for live reload
- Detailed logging configuration
- Comprehensive documentation

✅ **Data Persistence**
- JSON file-based (same as original PHP)
- Automatic data directory initialization
- Pretty-printed JSON output

## cURL Examples

### List all stocks
```bash
curl -X GET http://localhost:8080/api/stocks \
  -H "Content-Type: application/json"
```

### Get company info
```bash
curl -X GET http://localhost:8080/api/company \
  -H "Content-Type: application/json"
```

### Create new stock
```bash
curl -X POST http://localhost:8080/api/stocks \
  -H "Content-Type: application/json" \
  -d '{
    "month": "Dec-2024",
    "open": 155200,
    "high": 158000,
    "low": 154000,
    "close": 157400,
    "volume": 1780
  }'
```

### Get specific stock
```bash
curl -X GET http://localhost:8080/api/stocks/Feb-2024 \
  -H "Content-Type: application/json"
```

### Update stock
```bash
curl -X PUT http://localhost:8080/api/stocks/Feb-2024 \
  -H "Content-Type: application/json" \
  -d '{
    "close": 137500,
    "volume": 1200
  }'
```

### Delete stock
```bash
curl -X DELETE http://localhost:8080/api/stocks/Feb-2024 \
  -H "Content-Type: application/json"
```

## Configuration Files

### pom.xml
Maven configuration with Spring Boot dependencies:
- spring-boot-starter-web
- jackson-databind
- spring-boot-devtools
- JUnit 5 for testing

### application.yml
Spring Boot configuration:
- Server port: 8080
- Logging levels
- Jackson serialization settings
- Error response formatting

## Migration Notes

### From PHP to Spring Boot

| PHP Component | Spring Boot Equivalent |
|---------------|----------------------|
| `index.php` | `StockJsonApplication.java` |
| `DataStore.php` | `JsonUtil.java` |
| `CompanyController.php` | `CompanyController.java` |
| `StocksController.php` | `StocksController.java` |
| `StockController.php` | `StockController.java` |
| Manual routing | Spring MVC + Exception handlers |
| CORS headers | @CrossOrigin annotations |
| Manual error responses | GlobalExceptionHandler |
| Manual JSON parsing | Jackson ObjectMapper |

### Improvements Over PHP Version

1. **Thread-Safety**: ReadWriteLock prevents race conditions
2. **Atomic Operations**: Prevents data corruption on concurrent writes
3. **Better Error Handling**: Type-safe exceptions with proper HTTP codes
4. **Standardized Responses**: All endpoints use ApiResponse wrapper
5. **Easier Testing**: Dependency injection makes unit testing simple
6. **Type Safety**: Compile-time type checking vs runtime PHP
7. **Performance**: Compiled bytecode vs interpreted PHP
8. **Maintainability**: Clear separation of concerns

## Troubleshooting

### Data directory not found
The application creates the data directory on startup. If it fails:
```bash
mkdir -p ./data
cp src/main/resources/data/mrf_2024.json ./data/
```

### Port 8080 already in use
Change in `application.yml`:
```yaml
server:
  port: 8081
```

### JSON file locked during operations
The ReadWriteLock prevents this, but if you see issues:
1. Ensure only one application instance is running
2. Check file permissions on `data/mrf_2024.json`

## Testing the API

### Using Postman

1. Import collection from the endpoint documentation
2. Set base URL to `http://localhost:8080`
3. Test all CRUD operations

### Using curl (see examples above)

### Using the web UI

The original PHP UI can be used with Spring Boot API:
```bash
cd public
python -m http.server 3000
# Navigate to http://localhost:3000 and update API_URL in code
```

## Next Steps

### Optional Enhancements

1. **Validation**
   - Add @Valid annotations
   - Create custom validators

2. **Testing**
   - Add unit tests with JUnit 5
   - Add integration tests
   - Mock JsonUtil for service tests

3. **Monitoring**
   - Add Spring Boot Actuator
   - Implement request logging
   - Add metrics collection

4. **Caching**
   - Add Redis caching layer
   - Implement cache invalidation strategy

5. **Documentation**
   - Generate OpenAPI/Swagger docs with Springdoc
   - Add SpringFox for interactive API documentation

## License

This is a direct port of the existing PHP stock application to Spring Boot.

## Support

For issues or questions:
1. Check the troubleshooting section above
2. Review the API documentation in this README
3. Check Spring Boot logs: `tail -f target/spring-app.log`
