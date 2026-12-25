# BookBridge — Used Book Exchange Portal

A complete, beginner-friendly college mini-project for exchanging and buying used academic textbooks. Built with **Core Java 17**, **Maven**, **MySQL 8 (JDBC)**, an embedded lightweight Java **HttpServer**, and a warm **HTML / CSS / Vanilla JavaScript** frontend.

---

## Features

### Student Features
- **Register & Sign In**: Secure PBKDF2-HMAC-SHA256 salted password hashing and signed `HttpOnly` cookie sessions.
- **Browse & Search Marketplace**: Search by book title, author, or subject; filter by category, semester, and condition; sort by newest, price, or title.
- **Book Details & Exchange Requests**: View full book info, owner department, and send exchange requests with an optional offered textbook and message.
- **List, Edit & Delete Books**: Upload real book cover images (`JPG`, `PNG`, `WEBP`, `GIF`), set price or swap preference, edit details, toggle availability, or delete listings.
- **Requests Management**: View **Received** and **Sent** exchange requests; accept or reject incoming requests; cancel pending outgoing requests.
- **Automatic Availability Updates**: Accepting a request inside a MySQL transaction automatically marks the book `EXCHANGED` and declines competing pending requests.
- **Live Notifications**: Bell popover and dashboard feed for new requests, accepted/declined updates, and admin moderation notices.
- **Profile Management**: Update department, semester, phone, bio, and change password.

### Admin Dashboard
- **Platform Statistics**: View total registered students, total books, available books, and pending exchange requests.
- **Listing Moderation**: Inspect all books and remove inappropriate listings (automatically notifying the owner).
- **User Management**: View registered students, suspend/activate accounts, or remove accounts.
- **Request Oversight**: Inspect all exchange requests across the portal.

---

## Project Structure

```text
college/
├── config/
│   └── application.properties       # Server port, MySQL credentials, session settings
├── database/
│   └── book_exchange_db.sql         # MySQL schema + sample users, books, requests, notifications
├── src/
│   ├── main/java/com/bookexchange/
│   │   ├── Main.java                # Lightweight Java HttpServer entry point
│   │   ├── config/                  # AppConfig & DatabaseManager
│   │   ├── model/                   # User, Book, ExchangeRequest, Notification
│   │   ├── dao/                     # JDBC PreparedStatement DAOs
│   │   ├── util/                    # PasswordUtil, TokenUtil, HttpUtil, JsonUtil, MultipartParser
│   │   └── web/                     # REST API & static file HTTP handlers
│   └── test/java/com/bookexchange/  # JUnit 5 unit & end-to-end integration tests
├── uploads/
│   └── books/                       # Sample book covers & user-uploaded cover images
├── web/                             # Frontend HTML pages, CSS, and Vanilla JS
├── pom.xml                          # Maven configuration (Java 17, MySQL JDBC, Gson, JUnit 5)
├── run.bat                          # One-click Windows build & run script
└── README.md
```

---

## Prerequisites

1. **Java JDK 17 or newer** (`java -version`)
2. **Apache Maven 3.8+** (`mvn -version`)
3. **MySQL Server 8.x** (`mysql --version`)
4. **VS Code** (optional, with *Extension Pack for Java* recommended)

---

## Step-by-Step Setup & Running in VS Code

### Step 1: Start & Configure MySQL 8
1. Make sure your **MySQL 8** server is installed and running on `localhost:3306`.
2. Open `config/application.properties` and update your MySQL username and password if needed:
   ```properties
   db.host=localhost
   db.port=3306
   db.name=book_exchange_db
   db.username=root
   db.password=YOUR_MYSQL_PASSWORD
   ```
3. *(Optional manual import)* By default (`db.autoInit=true`), the Java backend automatically creates `book_exchange_db`, creates all 4 tables, and inserts sample records the **first** time it runs (without overwriting existing data on future restarts).  
   If you prefer to import the SQL manually in MySQL Workbench or terminal:
   ```bash
   mysql -u root -p < database/book_exchange_db.sql
   ```

### Step 2: Run the Application
#### Option A: Double-click or run `run.bat`
In the VS Code integrated terminal:
```bat
run.bat
```

#### Option B: Run directly with Maven
```bash
mvn clean package
java -jar target/used-book-exchange-portal-1.0.0.jar
```

### Step 3: Open in Browser
Once you see:
```text
Used Book Exchange Portal (BookBridge) is running!
Open in browser: http://localhost:8080
```
Open **http://localhost:8080** in your browser.

---

## Sample Accounts (Seeded in `book_exchange_db.sql`)

| Role | Email | Password |
| :--- | :--- | :--- |
| **Student** | `aarav@college.edu` | `Student@123` |
| **Student** | `priya@college.edu` | `Student@123` |
| **Student** | `rohan@college.edu` | `Student@123` |
| **Admin** | `admin@college.edu` | `Admin@123` |

*(You can also click **Fill Student** or **Fill Admin** on the Sign In page, or register a brand-new student account.)*

---

## Running Tests

```bash
mvn test
```
