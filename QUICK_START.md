# Quick Start Guide - Spring Boot Stock JSON API

## 5-Minute Setup

### Step 1: Build the Project
```bash
cd /Users/tejas.thorave/php-stock-json
mvn clean install
```

### Step 2: Run the Application
```bash
mvn spring-boot:run
```

Or directly:
```bash
java -jar target/stock-json-api-1.0.0.jar
```

The app starts on **http://localhost:8080**

## Verify Installation

### Check Server Status
```bash
curl -i http://localhost:8080/api/company
```

You should see a 200 OK response with company data.

## Basic API Usage

### 1. Get All Stocks
```bash
curl http://localhost:8080/api/stocks
```

### 2. Create a New Stock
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

### 3. Get a Specific Stock
```bash
curl http://localhost:8080/api/stocks/Feb-2024
```

### 4. Update a Stock
```bash
curl -X PUT http://localhost:8080/api/stocks/Feb-2024 \
  -H "Content-Type: application/json" \
  -d '{"close": 137500}'
```

### 5. Delete a Stock
```bash
curl -X DELETE http://localhost:8080/api/stocks/Feb-2024
```

## Project Structure Overview

```
src/main/
├── java/com/mrf/stock/
│   ├── StockJsonApplication.java           # Entry point
│   ├── controller/                         # REST endpoints
│   ├── service/                            # Business logic
│   ├── model/                              # Data models
│   ├── util/                               # JSON handling
│   ├── exception/                          # Custom exceptions
│   └── config/                             # Error handlers
└── resources/
    ├── application.yml                     # Config
    └── data/mrf_2024.json                 # Stock data
```

## Common Commands

### Build
```bash
mvn clean install                 # Full build
mvn clean package                 # Create JAR
mvn clean compile                 # Compile only
```

### Run
```bash
mvn spring-boot:run              # Development mode
java -jar target/*.jar           # Production mode
```

### Test
```bash
mvn test                         # Run all tests
mvn test -Dtest=StockServiceTest # Run specific test
```

### Debug
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

## File Structure

```
php-stock-json/
├── pom.xml                              # Maven config
├── MIGRATION_GUIDE.md                   # Full documentation
├── QUICK_START.md                       # This file
├── public/                              # Original PHP UI
│   └── index.php
├── src/                                 # Original PHP src
│   └── *.php
├── data/
│   └── mrf_2024.json                   # Original data
└── src/main/                            # Spring Boot
    ├── java/com/mrf/stock/              # Java source
    ├── resources/                       # Configuration
    │   ├── application.yml
    │   └── data/mrf_2024.json
    └── test/java/com/mrf/stock/         # Tests
```

## Configuration

Edit `src/main/resources/application.yml` to customize:

```yaml
server:
  port: 8080                    # Change port here

logging:
  level:
    com.mrf.stock: DEBUG        # Debug level
```

## Troubleshooting

### Issue: Port 8080 in use
```bash
# Change port in application.yml
# Or kill existing process:
lsof -i :8080
kill -9 <PID>
```

### Issue: Build fails with "cannot find symbol"
```bash
# Clean and rebuild with dependency update
mvn clean install -U
```

### Issue: Data file not found
```bash
# Create data directory
mkdir -p ./data
cp src/main/resources/data/mrf_2024.json ./data/
```

### Issue: Application won't start
```bash
# Check logs
tail -f target/spring.log

# Run with debug output
mvn spring-boot:run -X
```

## Integrating with Original PHP UI

To use the original PHP UI with the new Spring Boot API:

1. Install PHP development server
   ```bash
   php -S localhost:3000 -t public
   ```

2. In `public/index.php`, update API base URL (currently hardcoded to `/api/`)
   - Change API calls from `/api/*` to `http://localhost:8080/api/*`

3. Or run both on same port using reverse proxy (nginx/Apache)

## Performance Tuning

### Increase Heap Size
```bash
java -Xmx1G -Xms512M -jar target/stock-json-api-1.0.0.jar
```

### Enable Compression
Already enabled in `application.yml` for responses > 1KB

### Thread Pool Configuration
Edit `src/main/resources/application.yml`:
```yaml
server:
  tomcat:
    threads:
      max: 200
      min-spare: 10
```

## Next Steps

1. **Understand the Code**: Start with `StockJsonApplication.java`
2. **Test Endpoints**: Use the cURL examples above
3. **Add Features**: Extend controllers/services as needed
4. **Monitor**: Check logs in `src/main/java/com/mrf/stock`

## Documentation References

- **Full API Docs**: See `MIGRATION_GUIDE.md`
- **Spring Boot**: https://spring.io/projects/spring-boot
- **REST Best Practices**: Followed in all controllers
- **Thread-Safety**: Uses ReadWriteLock in `JsonUtil.java`

## Support

**Issue Checklist:**
- [ ] Is Java 17+ installed? (`java -version`)
- [ ] Is Maven installed? (`mvn -version`)
- [ ] Did you run `mvn clean install`?
- [ ] Is port 8080 available?
- [ ] Does `./data/mrf_2024.json` exist?

---

**Tip**: Watch the console output when starting - it will clearly indicate if everything is working:
```
[INFO] Started StockJsonApplication in 2.451 seconds
```

Enjoy your Spring Boot API! 🚀
