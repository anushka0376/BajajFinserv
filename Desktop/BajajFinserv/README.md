# BFHL API – Bajaj Finserv Health Dev Challenge

A Spring Boot REST API that processes a data array and returns categorized results.

---

## 📁 Project Structure

```
src/
├── main/java/com/bajaj/bfhl/
│   ├── BfhlApiApplication.java          ← Main entry point
│   ├── controller/
│   │   └── BfhlController.java          ← POST /bfhl endpoint
│   ├── dto/
│   │   ├── BfhlRequest.java             ← Request DTO
│   │   ├── BfhlResponse.java            ← Response DTO (builder pattern)
│   │   └── ErrorResponse.java           ← Error DTO
│   ├── service/
│   │   ├── BfhlService.java             ← Service interface
│   │   └── impl/
│   │       └── BfhlServiceImpl.java     ← Business logic
│   └── exception/
│       └── GlobalExceptionHandler.java  ← Global error handler
└── test/java/com/bajaj/bfhl/
    ├── controller/
    │   └── BfhlControllerTest.java      ← MockMvc controller tests (6 tests)
    └── service/
        └── BfhlServiceImplTest.java     ← Service unit tests (20 tests)
```

---

## ⚙️ Configuration

Update `src/main/resources/application.properties` with **your personal details**:

```properties
app.user.full-name=your_full_name   # e.g. john_doe (use underscores)
app.user.dob=ddmmyyyy               # e.g. 17091999
app.user.email=you@example.com
app.user.roll-number=ROLLNO123
```

---

## 🚀 Running Locally

```bash
# Build and run tests
mvn clean test

# Run the application
mvn spring-boot:run

# Or build JAR and run
mvn clean package -DskipTests
java -jar target/bfhl-api-1.0.0.jar
```

The API will be available at `http://localhost:8080/bfhl`

---

## 📡 API Usage

### POST /bfhl

**Request:**
```json
{
  "data": ["a", "1", "334", "4", "R", "$"]
}
```

**Response (200 OK):**
```json
{
  "is_success": true,
  "user_id": "john_doe_17091999",
  "email": "john@xyz.com",
  "roll_number": "ABCD123",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

---

## ☁️ Deploying to Render.com

1. Push this repo to GitHub
2. Go to [render.com](https://render.com) → **New Web Service**
3. Connect your GitHub repo
4. Set:
   - **Build Command:** `mvn clean package -DskipTests`
   - **Start Command:** `java -jar target/bfhl-api-1.0.0.jar`
5. Add environment variables (or edit `application.properties` with your real details before pushing):
   - `APP_USER_FULL_NAME`, `APP_USER_DOB`, `APP_USER_EMAIL`, `APP_USER_ROLL_NUMBER`
6. Your endpoint will be: `https://your-service-name.onrender.com/bfhl`

## ☁️ Deploying to Railway.app

1. Push this repo to GitHub
2. Go to [railway.app](https://railway.app) → **New Project** → Deploy from GitHub repo
3. Railway auto-detects Spring Boot via Maven
4. Add environment variables in Settings → Variables
5. Your endpoint will be: `https://your-project.up.railway.app/bfhl`

---

## ✅ Test Results

```
Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
```

| Test Class | Count |
|---|---|
| BfhlControllerTest (MockMvc) | 6 |
| BfhlServiceImplTest (Unit) | 20 |
