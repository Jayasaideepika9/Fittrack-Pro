# FitTrack Pro

FitTrack Pro is a Spring Boot microservices project with a React + Vite frontend for fitness users, gym members, trainers, and admins. The app now starts with login/signup first, then opens the dashboard only after registration/login authentication succeeds.

## What Is Included

- JWT login and registration through `auth-service`
- Personal user signup or gym member signup with gym, trainer, and membership plan selection
- Trainer signup with gym, experience, specialization, and rating metadata
- Trainer approval workflow where admin approves new trainers before dashboard access
- Admin management for gyms, trainers/users, and membership plans
- Razorpay-style membership order and verification flow with a local demo fallback
- Workout catalog and diet catalog seeded from the master SQL data
- Dashboard analytics from workout, diet, BMI, calories, protein, and membership data
- React frontend with protected dashboard navigation after authentication

## Services

- `service-registry` (`8761`) - Eureka server
- `api-gateway` (`8080`) - routing, JWT validation, OpenAPI overview
- `auth-service` (dynamic port via Eureka) - login, signup, gyms, trainers, membership, payments
- `user-service` (`8082`) - profile management and BMI fields
- `workout-service` (`8083`) - workout plans, completion, workout catalog
- `diet-service` (`8084`) - diet plans, diet logs, nutrition catalog
- `progress-service` (`8086`) - daily and weekly analytics
- `notification-service` (`8087`) - app notifications and email support
- `frontend` (`5173`) - React UI

The old `activity-service` folder has been removed from this local working application; workout, diet, progress, and BMI data now come from the active services listed above.

## Database Setup

Use this SQL file for a fresh laptop setup:

```powershell
cd "C:\Fittrack Pro"
mysql -uroot -proot < database\fittrack_pro_office_laptop_setup.sql
```

The setup file creates:

- `auth_db`
- `user_db`
- `workout_db`
- `diet_db`
- `progress_db`
- `notification_db`

It also seeds:

- admin login
- sample gyms and trainer metadata
- default membership plans
- 100 workout catalog rows from the attached master SQL
- 100 food catalog rows from the attached master SQL

Default database credentials in service `application.properties` files are:

- host: `localhost:3306`
- username: `root`
- password: `root`

Update those properties first if your office laptop uses different MySQL credentials.

## Default Demo Login

After importing the SQL and starting services:

- Admin email: `admin@fittrackpro.com`
- Password: `admin123`

The SQL file also includes one demo trainer so the gym member signup flow has an available trainer option immediately.

## Run Order

1. Start MySQL.
2. Import `database\fittrack_pro_office_laptop_setup.sql`.
3. Open the project in Eclipse as an existing Maven project.
4. Start `service-registry`.
5. Start `api-gateway`.
6. Start `auth-service`.
7. Start `user-service`.
8. Start `workout-service`.
9. Start `diet-service`.
10. Start `progress-service`.
11. Start `notification-service`.
12. Confirm services are visible at `http://localhost:8761`.
13. Start the frontend.

Frontend command:

```powershell
cd "C:\Fittrack Pro\frontend"
npm install
npm run dev
```

Open:

- `http://localhost:5173`

The first screen should be login/signup. A previously saved browser session is ignored on fresh load so the dashboard does not open directly before authentication.

## Run Backend From Terminal

To run one backend service:

```powershell
cd "C:\Fittrack Pro"
& "C:\Program Files\Apache\apache-maven-3.9.15\bin\mvn.cmd" -pl auth-service spring-boot:run
```

To start all backend services from one PowerShell window:

```powershell
cd "C:\Fittrack Pro"
$mvn = "C:\Program Files\Apache\apache-maven-3.9.15\bin\mvn.cmd"
$services = @(
  "service-registry",
  "api-gateway",
  "auth-service",
  "user-service",
  "workout-service",
  "diet-service",
  "progress-service",
  "notification-service"
)
foreach ($service in $services) {
  Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'C:\Fittrack Pro'; & '$mvn' -pl $service spring-boot:run"
  Start-Sleep -Seconds 8
}
```

## Membership And Payment Notes

Membership plans are stored in `auth_db.membership_plans`. Admins can create, update, enable, disable, and delete plans from the UI.

The frontend tries to use `window.Razorpay` when the Razorpay checkout script is available. For local/demo usage, it falls back to a demo payment signature so membership activation can still be tested without a real payment account.

Optional Razorpay-related settings:

- Frontend: `VITE_RAZORPAY_KEY_ID`
- Backend: `razorpay.key-secret`

## Workout And Diet Catalogs

The office setup SQL updates the schema for richer catalog data:

- `workout_db.workout_catalog_items`
  - category
  - muscle target
  - calories burned
  - difficulty
  - equipment
  - default sets/reps
  - duration
  - description

- `diet_db.food_catalog_items`
  - category
  - calories
  - protein
  - carbs
  - fat
  - fiber
  - serving unit and quantity hint
  - aliases

The Workout and Diet UI pages now display and apply this extra catalog information when users or trainers choose items.

## Main API Routes Through Gateway

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/gyms`
- `GET /auth/trainers?gymCode={gymCode}`
- `GET /auth/membership-plans`
- `GET /auth/membership/status/{userId}`
- `POST /auth/payments/razorpay/order`
- `POST /auth/payments/razorpay/verify`
- `GET /auth/admin/accounts`
- `GET /auth/admin/gyms`
- `GET /auth/admin/membership-plans`
- `GET /users/{id}`
- `PUT /users/{id}`
- `GET /workouts/catalog`
- `POST /workouts/create`
- `GET /workouts/user/{userId}`
- `POST /workouts/complete`
- `GET /diet/catalog`
- `POST /diet/plans`
- `GET /diet/user/{userId}/plans`
- `POST /diet/log`
- `GET /diet/user/{userId}/daily`
- `GET /analytics/user/{userId}/daily`
- `GET /analytics/user/{userId}/weekly`
- `GET /notifications/user/{userId}`
- `PUT /notifications/{id}/read`
- `GET /openapi/fittrack-pro`

## Verify

Backend:

```powershell
cd "C:\Fittrack Pro"
& "C:\Program Files\Apache\apache-maven-3.9.15\bin\mvn.cmd" verify
```

Frontend:

```powershell
cd "C:\Fittrack Pro\frontend"
npm test
npm run build
```

The current frontend test/build pass, and the backend reactor reached `BUILD SUCCESS` after the gateway WebClient configuration was added.
