# FitTrack Pro

FitTrack Pro is a Spring Boot microservices platform for trainers and fitness users. It includes JWT authentication, Eureka-based service discovery, Spring Cloud Gateway routing, isolated MySQL databases per service, AOP-based logging, a notification microservice, and a dashboard analytics service that aggregates workout, diet, BMI, protein, and activity data. A React frontend is also included for an interactive user and trainer dashboard.

Guides included at the project root:

- `CASE_STUDY_CHECKLIST.md`
- `ECLIPSE_RUN_FLOW_GUIDE.md`
- `ECLIPSE_RUN_FLOW_GUIDE.html`
- `GITHUB_UPLOAD_DOWNLOAD_SETUP_GUIDE.html`
- `FitTrack-Pro-Project-Flow-Guide.html`
- `database/fittrack_pro_full_setup.sql`
- `database/fittrack_pro_database_contents_report.html`
- `FITTRACK_PRO_BEGINNER_STARTUP_AND_DEMO_GUIDE.html`
- `FitTrack Pro Backend Questions Guide.pdf`

## Services

- `service-registry` (`8761`) - Eureka server
- `api-gateway` (`8080`) - central routing and JWT validation
- `auth-service` (dynamic port via Eureka) - registration, login, JWT generation
- `user-service` (`8082`) - user profile management
- `workout-service` (`8083`) - workout plans and workout completion
- `diet-service` (`8084`) - diet plans, diet logs, calorie and protein calculation
- `activity-service` (`8085`) - activity entries, manual step goals, and calories burned tracking
- `progress-service` (`8086`) - daily and weekly analytics aggregation, BMI and protein insights
- `notification-service` (`8087`) - plan, profile, and progress notifications
- `frontend` (`5173`) - React dashboard for users and trainers

Recent frontend and auth flow additions:

- age, weight, and fitness goal can be captured during user registration; height remains editable from the profile screen
- users can continue in personal-use mode or register under a trainer by selecting account mode, gym, and then a trainer filtered to that gym
- backend registration validates that the selected trainer belongs to the selected gym before provisioning the user profile
- trainer views show the linked user's selected gym in both the member dropdown and Trainer Center user cards
- profile remains editable later through the dashboard
- forgot-password email flow is available
- password reset OTP values are stored as BCrypt hashes with expiry validation
- support emails can be sent to `jayasaideepika8@gmail.com`
- gateway OpenAPI overview is available at `http://localhost:8080/openapi/fittrack-pro`
- gateway chatbot endpoint and frontend chatbot widget are available after login

## Stack

- Java 21
- Spring Boot 4.0.2
- Spring Cloud 2025.1.1
- Spring Security + OAuth2 Resource Server
- JJWT
- Spring Data JPA / Hibernate
- MySQL
- Maven multi-module build
- React + Vite frontend
- Redux Toolkit + React Redux for shared UI/session state
- Bootstrap CSS foundation
- Gateway OpenAPI docs, chatbot assistance, and correlation ID propagation

## Databases

Create or allow auto-creation for these schemas:

- `auth_db`
- `user_db`
- `workout_db`
- `diet_db`
- `activity_db`
- `progress_db`
- `notification_db`

Default database settings in each `application.properties` file use:

- host/port: `localhost:3306`
- username: `root`
- password: `root`

Update them before running in your environment if needed.

## Run Order

1. Install and start MySQL locally on your laptop.
2. Confirm MySQL is reachable at `localhost:3306` with username `root` and password `root`, or update each service's `application.properties` with your own credentials.
3. Open Eclipse and refresh the Maven projects.
4. Start `service-registry` with `Run As -> Java Application`.
5. Open `http://localhost:8761` and keep it open to watch registrations.
6. Start `api-gateway`.
7. Start `auth-service`.
8. Start `user-service`.
9. Start `workout-service`.
10. Start `diet-service`.
11. Start `activity-service`.
12. Start `progress-service`.
13. Start `notification-service`.
14. Confirm the services are registered in Eureka.
15. Start the React frontend from `frontend`.

If Eclipse shows `Communications link failure` or `Connection refused` during service startup, MySQL is not reachable. Start the local MySQL service, confirm it listens on `localhost:3306`, and check the username/password in the service `application.properties` files.

Notifications are sent through Feign/REST calls to `notification-service`, so no message broker is required for the normal Eclipse demo flow.

For a fresh office laptop with empty MySQL, import the full SQL setup before running services:

```powershell
cd "C:\Fittrack Pro"
mysql -uroot -proot < database\fittrack_pro_full_setup.sql
```

This creates all project databases, tables, and current seed data, including gyms, trainer accounts, food catalog rows, and workout catalog rows.

## Eclipse Import

1. Open Eclipse with Java 21 configured in `Installed JREs`.
2. Use `File -> Import -> Maven -> Existing Maven Projects`.
3. Select the root folder: `C:\Fittrack Pro`.
4. Keep the parent `fittrack-pro` and all service modules selected.
5. Finish the import and wait for Maven dependency resolution.
6. If Eclipse shows stale markers, run `Right click project -> Maven -> Update Project`.

The workspace now includes `.project` and `.settings` metadata for the root and each microservice so they appear cleanly in Package Explorer after import.

If `notification-service` is visible only as a folder under `fittrack-pro` but does not appear in Run Configurations:

1. In Eclipse, use `File -> Import -> Maven -> Existing Maven Projects`.
2. Browse directly to `C:\Fittrack Pro\notification-service`.
3. Select `notification-service/pom.xml` and finish.
4. Right click `notification-service -> Maven -> Update Project`.
5. Open `notification-service/src/main/java/com/fittrackpro/notification/NotificationServiceApplication.java`.
6. Right click inside the file and choose `Run As -> Java Application`.

If Eclipse still creates the wrong run configuration, open `Run -> Run Configurations -> Java Application`, create a new configuration, and set:

- Project: `notification-service`
- Main class: `com.fittrackpro.notification.NotificationServiceApplication`

## Run All Services From One Place

Use Eclipse for the live demo when possible, but Maven commands are the most reliable fallback if one service is not appearing in Eclipse.

Backend services and ports:

| Order | Module | Main class | Port |
| --- | --- | --- | --- |
| 1 | `service-registry` | `com.fittrackpro.registry.ServiceRegistryApplication` | `8761` |
| 2 | `api-gateway` | `com.fittrackpro.gateway.ApiGatewayApplication` | `8080` |
| 3 | `auth-service` | `com.fittrackpro.auth.AuthServiceApplication` | dynamic, check Eureka |
| 4 | `user-service` | `com.fittrackpro.user.UserServiceApplication` | `8082` |
| 5 | `workout-service` | `com.fittrackpro.workout.WorkoutServiceApplication` | `8083` |
| 6 | `diet-service` | `com.fittrackpro.diet.DietServiceApplication` | `8084` |
| 7 | `activity-service` | `com.fittrackpro.activity.ActivityServiceApplication` | `8085` |
| 8 | `progress-service` | `com.fittrackpro.progress.ProgressServiceApplication` | `8086` |
| 9 | `notification-service` | `com.fittrackpro.notification.NotificationServiceApplication` | `8087` |

To run one backend service from terminal:

```powershell
cd "C:\Fittrack Pro"
& "C:\Program Files\Apache\apache-maven-3.9.15\bin\mvn.cmd" -pl notification-service spring-boot:run
```

To run all backend services from one PowerShell window, paste this block:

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
  "activity-service",
  "progress-service",
  "notification-service"
)
foreach ($service in $services) {
  Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'C:\Fittrack Pro'; & '$mvn' -pl $service spring-boot:run"
  Start-Sleep -Seconds 8
}
```

After backend startup:

1. Open `http://localhost:8761`.
2. Confirm all services are registered in Eureka.
3. Open a terminal at `C:\Fittrack Pro\frontend`.
4. Run `npm install` once if needed.
5. Run `npm run dev`.
6. Open `http://localhost:5173`.

## Testing In Eclipse

JUnit 5 and Mockito are configured in the service modules through `spring-boot-starter-test`.

To run tests in Eclipse:

1. Right click the module or a file under `src/test/java`.
2. Click `Maven -> Update Project` once after import.
3. Right click the test class.
4. Click `Run As -> JUnit Test`.

Current unit tests cover the main service-layer logic in:

- `auth-service`
- `user-service`
- `workout-service`
- `diet-service`
- `activity-service`
- `progress-service`
- `notification-service`

Test configuration is stored under `src/test/resources`.

## Static Analysis In Eclipse

The workspace now includes:

- `sonar-project.properties` for Sonar/SonarLint-friendly source and test layout
- `.settings/org.sonarlint.eclipse.core.prefs` to enable SonarLint in the workspace
- `checkstyle.xml` as the shared Checkstyle ruleset
- `.checkstyle` so the Eclipse Checkstyle plugin can point at the same configuration

The root Maven build also includes:

- `maven-surefire-plugin` for JUnit 5 test execution
- `maven-checkstyle-plugin` for style validation during the Maven lifecycle

## AOP Logging

Each runnable backend service now includes a `LoggingAspect` that captures controller, service, and repository execution details. This provides centralized cross-cutting logging without changing business endpoint code. In this project, AOP is enabled with `spring-aop` and `aspectjweaver` in the individual service modules.

## SonarQube

The workspace now includes:

- `sonar-project.properties` covering backend services and the React frontend
- `sonar-maven-plugin` configured in the root `pom.xml`

Typical analysis command from the root project:

```bash
mvn clean verify sonar:sonar
```

## Notifications

Business events now publish notifications through `notification-service`. Current triggers include:

- welcome/profile creation
- profile updates
- workout assignment
- workout completion
- diet plan assignment
- diet logging

Available notification endpoints through the gateway:

- `POST /notifications`
- `GET /notifications/user/{userId}`
- `PUT /notifications/{id}/read`

## Nutrition And BMI

- Diet logs now store `proteinPerUnit` and calculate `totalProtein`
- Daily diet summaries expose total calories and total protein
- Weekly analytics now include protein totals per day
- User profiles now expose computed BMI and BMI category based on height and weight
- Daily analytics combine calories, protein, BMI, calories burned, and workout completion

## Frontend

The new React frontend lives in `frontend`.

To run it:

```bash
cd frontend
npm install
npm run dev
```

Default local UI URL:

- `http://localhost:5173`

The dashboard supports:

- login and registration
- profile editing
- BMI visibility
- daily protein and calorie tracking
- activity logging and manual step goals
- weekly visualization
- trainer plan assignment
- notifications inbox

## Main API Routes Through Gateway

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/gyms`
- `GET /auth/trainers?gymCode={gymCode}`
- `GET /users/{id}`
- `PUT /users/{id}`
- `GET /users`
- `POST /workouts/create`
- `GET /workouts/trainer/{trainerId}`
- `GET /workouts/user/{userId}`
- `POST /workouts/complete`
- `POST /diet/plans`
- `GET /diet/trainer/{trainerId}/plans`
- `GET /diet/user/{userId}/plans`
- `POST /diet/log`
- `GET /diet/user/{userId}/daily`
- `GET /diet/user/{userId}/totalCalories`
- `GET /notifications/user/{userId}`
- `PUT /notifications/{id}/read`
- `POST /activity/entries`
- `GET /activity/user/{userId}`
- `GET /analytics/user/{userId}/daily`
- `GET /analytics/user/{userId}/weekly`

## JWT Flow

1. Register or log in through `auth-service`.
2. Use the returned bearer token on all protected requests.
3. `api-gateway` validates the token before forwarding.
4. Downstream services also validate the same JWT secret for direct service access and analytics aggregation calls.

## Notes

- Registration in `auth-service` provisions a basic profile in `user-service`.
- Trainer-linked registration sends both `gymCode` and `trainerCode`; `AuthService` rejects mismatches, provisions the selected gym/trainer onto the user profile, and trainer views display that gym beside linked users.
- Trainers can create workout plans and diet plans.
- Diet logs automatically calculate `totalCalories = quantity * caloriesPerUnit` and `totalProtein = quantity * proteinPerUnit`.
- User profile responses calculate BMI and BMI category from stored height and weight.
- Notifications are sent through the dedicated `notification-service`.
- Analytics combines diet, protein, BMI, activity, and workout completion into daily and weekly dashboard responses.
