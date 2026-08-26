# ✈️ TravelExplorer — Travel & Tourism Management System

A production-ready, professionally designed Travel & Tourism web application built with Java EE (JSP + Servlets), MySQL, and Apache Tomcat, featuring a dynamic **Dark / Light theme system**, full user booking workflows, online payments, PDF ticket generation, star rating & reviews, and an admin analytics dashboard.

---

# TravelExplorer

## 🌐 Live Demo

[Visit TravelExplorer Live Website](https://travel-explorer-id02.onrender.com)
## 🚀 Key Features

### 👤 User Features
- **User Authentication**: Register & Login with secure SHA-256 password hashing.
- **Destination Explorer**: Browse, search, and filter packages by keyword, price range, and duration.
- **Booking Management**: Book packages with custom traveler count and travel date.
- **Online Payment Gateway Simulation**: Multiple payment methods (Credit/Debit Card, UPI, Net Banking).
- **Instant PDF Ticket**: Generate and download formatted PDF booking confirmations (powered by iText).
- **Booking History**: Real-time status tracking (Confirmed, Paid, Cancelled).
- **Reviews & Ratings**: Post-payment 5-star ratings and customer reviews.
- **Dark / Light Theme**: Real-time theme toggle persisted across sessions.

### 🛡️ Admin Features
- **Admin Dashboard**: Secure administrative control panel (`/admin-dashboard`).
- **Revenue Analytics**: Interactive monthly revenue chart powered by Chart.js.
- **Package Management**: Add new packages with pricing, duration, and custom images, or delete existing ones.
- **Booking Workflow**: View all customer reservations and update statuses (Confirmed, Paid, Completed, Cancelled).
- **User & Review Management**: View registered users and inspect all traveler ratings and reviews.
- **Contact Inquiries**: View customer inquiries submitted through the contact page.

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| **Frontend** | HTML5, CSS3 (Custom Design System with CSS variables), Vanilla JavaScript, Chart.js 4.x, Font Awesome 6.x |
| **Backend** | Java 17+ (Jakarta Servlet 6.0, JSP 3.0, JSTL 3.0) |
| **PDF Engine** | iText PDF 5.5 |
| **Database** | MySQL 8.x / MariaDB (JDBC Connector 8.0) |
| **Container & Server** | Docker (Multi-stage build), Apache Tomcat 10.1 |

---

## 🔑 Default Credentials

| Role | Email | Password | Access |
|---|---|---|---|
| **Admin** | `admin@travelexplorer.com` | `admin123` | Full Admin Dashboard & Site Access |
| **User** | `user@example.com` | `user123` | Booking, Payments, Reviews |

> [!NOTE]
> When deploying or starting up, `AppContextListener` automatically creates all database tables (`CREATE TABLE IF NOT EXISTS`) and seeds the default admin user and packages if the database is empty.

---

## ⚙️ Environment Variables Reference

TravelExplorer dynamically reads its database connection parameters from environment variables with zero code changes:

| Variable | Description | Example / Default |
|---|---|---|
| `DATABASE_URL` or `MYSQL_URL` | Complete cloud database URI | `mysql://root:pass@host.railway.app:3306/railway` |
| `DB_HOST` or `MYSQLHOST` | Database host | `localhost` |
| `DB_PORT` or `MYSQLPORT` | Database port | `3306` |
| `DB_NAME` or `MYSQLDATABASE` | Database name | `tour_db` |
| `DB_USER` or `MYSQLUSER` | Database username | `root` |
| `DB_PASSWORD` or `MYSQLPASSWORD` | Database password | `Tushar` / `root` |
| `DB_SSL` or `MYSQL_SSL` | Enable SSL for cloud DBs | `false` (set `true` for cloud DBs requiring SSL) |
| `PORT` | Web server port (injected by Render/Railway) | `8080` (auto-bound in Docker) |

---

## 💻 Local Setup & Running

### Prerequisites
- JDK 17 or newer
- Apache Maven 3.8+
- MySQL Server (or Docker)

### 1. Database Setup
Start your local MySQL server and create the database:
```sql
CREATE DATABASE tour_db;
```
*(Optional: Run `src/main/resources/database_setup.sql` manually, or let the app automatically initialize the tables on first launch!)*

### 2. Build WAR Package
```bash
mvn clean package
```
The compiled WAR will be located at `target/tourism.war`.

### 3. Run with Docker (Recommended)
```bash
docker build -t travelexplorer .
docker run -p 8080:8080 -e DB_HOST=host.docker.internal -e DB_USER=root -e DB_PASSWORD=your_password travelexplorer
```
Open [http://localhost:8080](http://localhost:8080) in your browser.

---

## 🌐 Step-by-Step Free Cloud Deployment Guide

Here are two completely free/low-cost methods to deploy TravelExplorer online:

---

### Option A: Render (Free Web App) + Aiven / Railway / Clever Cloud (Free MySQL) — [RECOMMENDED]

#### Step 1: Create a Free MySQL Database
1. Go to [Aiven.io](https://aiven.io/) or [Railway.app](https://railway.app/) or [Clever Cloud](https://www.clever-cloud.com/).
2. Sign up and create a new **MySQL** database instance (Free tier).
3. Copy your database connection details (`Host`, `Port`, `Database`, `User`, `Password` or `Connection URI` like `mysql://user:pass@host:port/dbname`).

#### Step 2: Push Your Code to GitHub
1. Initialize a git repository and commit your files:
   ```bash
   git add .
   git commit -m "TravelExplorer production ready"
   git remote add origin https://github.com/<your-username>/TravelExplorer.git
   git push -u origin main
   ```

#### Step 3: Deploy on Render
1. Go to [Render.com](https://render.com/) and sign in with GitHub.
2. Click **New +** → **Web Service**.
3. Connect your `TravelExplorer` repository.
4. Select **Docker** as the Runtime.
5. In the **Environment Variables** section, add your database credentials:
   - `DATABASE_URL` = `mysql://<user>:<password>@<host>:<port>/<dbname>`
   *(or individually set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_SSL=true`)*
6. Click **Create Web Service**.
7. Render will build the Docker container and deploy your live URL (e.g. `https://travel-explorer-id02.onrender.com).

---

### Option B: 1-Click Railway Deployment

1. Go to [Railway.app](https://railway.app/) and create a **New Project**.
2. Click **Provision MySQL** (this creates your cloud database).
3. In the same project, click **New Service** → **GitHub Repo** → select `TravelExplorer`.
4. Railway will automatically detect the `Dockerfile` and link the MySQL service environment variables (`MYSQLHOST`, `MYSQLPORT`, `MYSQLUSER`, `MYSQLPASSWORD`, `MYSQLDATABASE`) directly to your web container!
5. In your service settings, click **Generate Domain** to get your public URL (e.g. `https://travelexplorer.up.railway.app`).

---

## 📂 Project Structure

```
TravelExplorer/
├── Dockerfile                             # Multi-stage Docker build with dynamic PORT support
├── pom.xml                                # Maven configuration & Jakarta dependencies
├── .env.example                           # Template for cloud & local environment variables
├── .gitignore                             # Secret & artifact protection
├── src/main/
│   ├── java/com/mycompany/tourism/
│   │   ├── servlets/
│   │   │   ├── LoginServlet.java          # User & Admin authentication with role redirection
│   │   │   ├── RegisterServlet.java       # User registration with validation & SHA-256
│   │   │   ├── LogoutServlet.java         # Session invalidation
│   │   │   ├── DestinationListServlet.java# Search & price filter query
│   │   │   ├── DestinationDetailsServlet.java # Package routing
│   │   │   ├── BookingServlet.java        # Booking confirmation & calculations
│   │   │   ├── BookingHistoryServlet.java # User booking history & status checks
│   │   │   ├── CancelBookingServlet.java  # Booking cancellation
│   │   │   ├── ProcessPaymentServlet.java # Payment simulation & booking status update
│   │   │   ├── DownloadTicketServlet.java # iText PDF ticket generator
│   │   │   ├── ReviewServlet.java         # 5-star rating & review submission
│   │   │   ├── AddPackageServlet.java     # Admin package creation
│   │   │   ├── AdminDashboardServlet.java # Admin analytics, stats & management
│   │   │   └── ContactServlet.java        # Customer contact message submission
│   │   └── utils/
│   │       ├── DBConnection.java          # Smart database connection manager (URI + Env vars)
│   │       ├── AppContextListener.java    # Automated startup schema initialization & seeding
│   │       └── PasswordUtil.java          # SHA-256 password hashing utility
│   ├── resources/
│   │   └── database_setup.sql             # Complete SQL schema & seed script
│   └── webapp/
│       ├── WEB-INF/web.xml                # Servlet mappings, session timeout & listeners
│       ├── index.html                     # Landing page with hero & featured packages
│       ├── login.html                     # Login page
│       ├── register.html                  # Registration page
│       ├── contact.html                   # Contact page
│       ├── destinations.jsp               # Package browsing, search & filters
│       ├── booking.jsp                    # Reservation form & live pricing calculator
│       ├── bookings.jsp                   # Booking history, ticket download & review modal
│       ├── payment.jsp                    # Payment gateway (Card/UPI/Net Banking)
│       ├── payment-success.jsp            # Payment confirmation
│       ├── admin-dashboard.jsp            # Admin dashboard with Chart.js analytics
│       ├── css/style.css                  # Comprehensive design system (Dark & Light)
│       ├── js/theme.js                    # Theme switcher & mobile navigation
│       └── images/                        # Destination and UI images
```

