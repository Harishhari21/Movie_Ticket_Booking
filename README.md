# 🎬 CINI TICKET — Real-World Movie Ticket Booking Management System

A production-grade, human-understandable Movie Ticket Booking Management System built with **Spring Boot 3.3.3**, **Spring Data JPA / Hibernate**, **Thymeleaf**, **Bootstrap 5.3**, **Oracle SQL**, and **ZXing QR Engine**.

---

## 🌟 Key Features & Highlights

* **No Spring Security Complexity**: Clean, beginner-friendly session management using `HttpSession`, standard **BCrypt password hashing**, and Spring MVC `HandlerInterceptor` route guards.
* **Role-Based Portals**:
  * 👑 **Admin Portal (`/admin/**`)**: System KPIs, vendor approvals/rejection/blocking, master catalog (Cities, Genres, Languages), centralized movie catalog, and financial reports.
  * 🏢 **Vendor Portal (`/vendor/**`)**: Theatre management, custom seat category pricing tiers (Silver, Gold, Platinum, Recliner, Balcony, Bench), screen management with **automatic seat generation (A1..H10)**, show scheduling with **overlap prevention**, and **gate ticket scanner**.
  * 🎟️ **Customer Portal (`/user/**` & Public)**: Dynamic city selector, movie browsing/filtering by language/genre/status, interactive cinema seat matrix with live subtotal calculator, pessimistic concurrency seat locking (8-min TTL), simulated payment gateway sandbox (Cards, UPI, NetBanking), digital tickets with **scannable QR codes**, booking history, and **self-service 30-minute cancellation rule**.
* **Dual Database Support**:
  * 🚀 **Default Dev Mode**: In-Memory H2 with Oracle compatibility mode and preloaded seed data (`data.sql`) — **zero setup required, runs instantly**.
  * 🏢 **Production Oracle Mode**: Connects to Oracle Database 19c/21c/23c using `application-oracle.properties` and `schema-oracle.sql`. Avoids all Oracle reserved keywords (`USERS`, `ROLES`, `SHOWS`, `LANGUAGES`).

---

## 🔑 Preloaded Demo Credentials

All test accounts share the password: `password123`

| Role | Email | Password | Access Level & Description |
|---|---|---|---|
| **ADMIN** | `admin@ciniticket.com` | `password123` | Master administrator console (`/admin/dashboard`) |
| **APPROVED VENDOR** | `pvr.vendor@ciniticket.com` | `password123` | Approved partner (`/vendor/dashboard`, PVR Cinemas) |
| **PENDING VENDOR** | `new.vendor@ciniticket.com` | `password123` | Awaiting admin review (`/vendor/pending`) |
| **CUSTOMER** | `rahul@gmail.com` | `password123` | Customer with existing bookings & history |
| **CUSTOMER** | `sneha@gmail.com` | `password123` | Fresh customer account |

*(Tip: On the `/login` page, you can click the quick one-click demo buttons to instantly autofill these credentials!)*

---

## 🚀 How to Run the Project in STS / Eclipse / IntelliJ / VS Code

### Option 1: Spring Tool Suite (STS) / Eclipse
1. Open STS or Eclipse.
2. Go to **File ➔ Import... ➔ Existing Maven Projects**.
3. Select the folder: `the cini-ticket folder`.
4. Click **Finish** and let Maven download dependencies.
5. Right-click `CiniTicketApplication.java` ➔ **Run As ➔ Spring Boot App** (or *Java Application*).
6. Open your browser and navigate to: **`http://localhost:8080`**

### Option 2: IntelliJ IDEA
1. Open IntelliJ IDEA ➔ **File ➔ Open**.
2. Select the `cini-ticket` folder.
3. Trust and load as Maven Project.
4. Run `CiniTicketApplication.java`.
5. Navigate to: **`http://localhost:8080`**

### Option 3: Command Line (with Maven installed)
```bash
mvn spring-boot:run
```

---

## 🗄️ Database Profiles

### Running in Dev Mode (H2 with Seed Data - Default)
The application starts with `spring.profiles.active=dev` by default.
* H2 Web Console: `http://localhost:8080/h2-console`
* JDBC URL: `jdbc:h2:mem:ciniticketdb`
* Username: `sa` | Password: *(blank)*

### Switching to Live Oracle Database
1. Create user and grant privileges in Oracle:
   ```sql
   CREATE USER CINI_USER IDENTIFIED BY <CHANGE_ME_STRONG_PASSWORD>;
   GRANT CONNECT, RESOURCE, DBA TO CINI_USER;
   ```
2. Run `schema-oracle.sql` located in `src/main/resources/schema-oracle.sql`.
3. Start the application with the `oracle` profile:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=oracle
   ```

---

## 🧪 Testing Guide

The test suite in `src/test/java/com/ciniticket/` contains comprehensive unit and integration tests:

1. **`CiniTicketApplicationTests`**: Verifies full Spring context bootstrap, JPA mappings, and bean wiring.
2. **`ShowOverlapAndSeatGenerationTests`**:
   * Asserts that creating an 8×10 screen generates exactly 80 seats with correct labels (`A1` to `H10`).
   * Asserts that scheduling conflicting show times on the same screen throws `ShowConflictException`.
3. **`BookingConcurrencyAndLockTests`**:
   * Asserts that two users cannot lock the same seats simultaneously (Pessimistic lock test).
   * Asserts simulated payment processing and QR ticket generation.
   * Asserts that booking cancellation is rejected within 30 minutes of showtime.

---

## 📁 Package Architecture

```
com.ciniticket/
├── CiniTicketApplication.java    # Spring Boot Main Entrypoint
├── config/                       # WebMvcConfig (Interceptors & Static Resources)
├── interceptor/                  # AuthInterceptor, RoleInterceptor
├── controller/                   # MVC Controller Layer
│   ├── public_view/              # HomeController, PublicMovieController, AuthController
│   ├── user/                     # UserBookingController, UserDashboardController
│   ├── vendor/                   # VendorDashboard, Theatre, Screen, Show, Scanner Controllers
│   └── admin/                    # AdminDashboard, Vendors, Users, Movies, Reports Controllers
├── service/                      # Business Service Interfaces
│   └── impl/                     # Service Implementations (SeatLock, Overlap, Payment, QR)
├── repository/                   # Spring Data JPA Repositories with Pessimistic Locking
├── entity/                       # Oracle JPA Entities (Users, Theatres, Screens, Shows, etc.)
├── dto/                          # Form DTOs, Session DTOs, Verification Responses
├── exception/                    # Custom Domain Exceptions & @ControllerAdvice
├── enums/                        # Status Enums (BookingStatus, VendorStatus, etc.)
└── util/                         # BCrypt Hashing, ZXing QR Generator, Date Formatter
```
