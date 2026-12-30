# Cini Ticket — Movie Ticket Booking System

A Spring Boot 3.3.3 (Java 17) movie ticket booking application with Spring Data JPA,
Thymeleaf, role-based portals (Admin / Vendor / Customer), seat selection with locking,
simulated payments, and QR-code tickets (ZXing).

**Live demo:** _not deployed yet — link will be added here after Render deployment._
> Note for visitors once live: free hosting sleeps after ~15 minutes idle,
> so the first load can take about a minute.

## Run locally (zero setup, H2 demo)

Requires JDK 17 and Maven.

```bash
mvn spring-boot:run
# open http://localhost:8080
```

The default profile uses an in-memory H2 database and seeds demo data on startup
(cities, movies, theatres, shows, demo accounts). Data resets on restart.
To log in with a seeded demo account, set `DEMO_ACCOUNT_PASSWORD` before first
startup (e.g. `DEMO_ACCOUNT_PASSWORD=your-choice mvn spring-boot:run`); if it is
not set, demo accounts are seeded with a random password and cannot be logged into.

## Deploy on Render + Neon PostgreSQL (free)

Vercel cannot run this project — it is a Spring Boot server, not a frontend site.
Use Render (app) + Neon (PostgreSQL database):

1. **Neon:** create a free project at neon.tech and copy its connection details.
2. **GitHub:** push this folder to a GitHub repository (no secrets in the repo —
   see `.env.example` for variable names only).
3. **Render:** New → Web Service → connect the repo → Runtime: **Docker**,
   Instance type: **Free**. Render builds the included `Dockerfile`.
   (Or use the included `render.yaml` Blueprint.)
4. **Environment variables on Render:**
   | Variable | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<neon-host>/<database>?sslmode=require` |
   | `SPRING_DATASOURCE_USERNAME` | your Neon username |
   | `SPRING_DATASOURCE_PASSWORD` | your Neon password |
   | `DEMO_ACCOUNT_PASSWORD` | password you choose for seeded demo accounts |
5. Deploy. Render provides `$PORT`; the app already reads `server.port=${PORT:8080}`.
   Hibernate creates/updates tables (`ddl-auto=update`) and the seeder fills demo
   data on first boot against an empty database.

### Free-tier warnings

- Render free web services **sleep after ~15 minutes** without traffic; first
  request after sleep takes roughly a minute.
- The filesystem is **ephemeral**: posters uploaded through the admin panel
  (`uploads/posters`) are lost on restart/redeploy. Use poster image URLs, or
  move uploads to object storage (e.g. Cloudinary) for anything permanent.
- Do not use Render's free PostgreSQL for a lasting demo (it expires);
  Neon free PostgreSQL is the database used by the `prod` profile.

## Configuration profiles

| Profile | Database | How |
|---|---|---|
| *(default)* | In-memory H2 + seed data | `mvn spring-boot:run` |
| `prod` | Neon PostgreSQL via env vars | `SPRING_PROFILES_ACTIVE=prod` |
| `oracle` | Local Oracle (legacy) | `SPRING_PROFILES_ACTIVE=oracle` + `ORACLE_DATASOURCE_PASSWORD` env var |

No database password is stored in this repository. The Oracle driver is kept
only so the optional local `oracle` profile still works; the default and
production profiles do not use it.

## Tests

```bash
mvn test
```
