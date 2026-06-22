# FitTrack Pro Case Study Checklist

Use this checklist to explain what is complete, what is partially complete, and what is intentionally planned for the codeword `SUNNY` phase.

## Current Scope Status

| Area | Status | Evidence in project | Remaining work |
| --- | --- | --- | --- |
| React frontend | Done | `frontend/src/App.jsx`, `frontend/src/state/AppStateContext.jsx` | Keep improving screen polish and screenshots later. |
| State management | Done | Context API provider in `frontend/src/state/AppStateContext.jsx` | Redux is not needed for this project size. |
| Bootstrap preference | Done | `bootstrap` dependency and import in `frontend/src/main.jsx` | Optional: gradually convert custom classes to Bootstrap utility classes. |
| Responsive UI | Done | Responsive CSS in `frontend/src/styles.css` | Do browser screenshots during final demo prep. |
| Role-based UI rendering | Done | User and trainer sections render differently in `frontend/src/App.jsx` | None for current scope. |
| Gym-filtered trainer registration | Done | User registration shows account mode and gym before trainer selection; `/auth/trainers?gymCode=...` filters trainers; `AuthService.resolveAssignedTrainer` validates the trainer/gym match; trainer views show each linked user's selected gym | None for current scope. |
| Client API error handling and retry | Done | `buildErrorMessage`, retry-aware `fetchWithRetry`, notification fallback, status banners in `frontend/src/App.jsx` | None for current scope. |
| Backend microservices | Done | Registry, gateway, auth, user, workout, diet, activity, progress, notification modules | None for current scope. |
| Layered backend architecture | Done | Controller, service, repository, DTO, entity packages in service modules | None for current scope. |
| REST APIs | Done | Controllers across service modules | Add full OpenAPI docs in `SUNNY` phase or next backend pass. |
| DTO pattern | Done | DTO packages in every business service | None for current scope. |
| Bean validation | Done | `@Valid`, `@NotBlank`, `@Email`, `@NotNull`, `@Min` in controllers and DTOs | Add more numeric range validation where needed. |
| Pagination, sorting, filtering | Done | Filtering by user/trainer/date plus pageable profile endpoints: `GET /users/page`, `GET /users/trainer/{trainerId}/page` | None for current scope. |
| Global exception handling | Done | `GlobalExceptionHandler` classes in business services | Standardize response body shape if needed. |
| MySQL integration | Done | MySQL connector and datasource properties in service modules | SQL scripts and ER diagram are deliverables for `SUNNY`. |
| Normalized schema | Done for implementation | Separate service databases, JPA entities, unique constraints, service-owned tables | Formal ER diagram and scripts are `SUNNY` deliverables. |
| JWT authentication | Done | `auth-service`, `api-gateway`, downstream resource server configs | None for current scope. |
| RBAC | Done | `@PreAuthorize` rules and role claims | Add method-level ownership checks if required by trainer. |
| BCrypt password security | Done | Passwords and reset OTPs use `PasswordEncoder` / BCrypt | None for current scope. |
| OTP service behavior | Done | Forgot/reset password OTP with expiry and hashed storage | Optional: rename UI text from reset code to OTP. |
| Notification service | Done | `notification-service`, in-app notification endpoints, service clients | SMS is intentionally not included because this project uses in-app plus SMTP email. |
| Email service with SMTP | Done | `EmailService`, JavaMailSender, password reset/support email, retry handling in `NotificationService` | None for current scope. |
| Payment service | Not applicable | User explicitly excluded payment | None. |
| AOP logging | Done | `LoggingAspect` in gateway and backend services | Correlation ID is still optional. |
| AI chatbot integration | Done | REST chatbot endpoint `POST /chatbot/message` in API Gateway and floating frontend widget | External OpenAI/Azure provider can be swapped in later if required. |
| Swagger/OpenAPI | Done | Gateway exposes OpenAPI overview at `/openapi/fittrack-pro` and docs landing at `/swagger-ui` | None for current scope. |
| Postman collection | Not started | No collection file found | Planned for `SUNNY` deliverables. |
| Backend unit tests | Done | Service tests across modules | Add controller integration tests for API contracts. |
| Frontend tests | Done | Vitest and React Testing Library in `frontend/src/App.test.jsx` | Add interaction tests after chatbot/OpenAPI work. |
| Structured logging and correlation ID | Done | AOP logs execution time/exceptions and gateway `CorrelationIdFilter` propagates `X-Correlation-ID` | None for current scope. |
| README | Done | Root `README.md` | Update again after `SUNNY` deliverables. |

## `SUNNY` Phase Parking Lot

Do these only when the codeword `SUNNY` is given:

- Docker containerization.
- Environment-specific configuration files.
- Secrets management cleanup.
- GitHub Actions, Jenkins, or Azure DevOps pipeline.
- Cloud deployment notes for Azure, AWS, or GCP.
- Kubernetes basics.
- Git repository setup and final commit workflow.
- Final source-code deliverables package.
- SQL scripts, ER diagram, Swagger export, Postman collection, screenshots, and final demo assets.

## Suggested Next Implementation Order

1. Add SQL scripts and ER diagram during `SUNNY`.
2. Add Docker, CI/CD, and deployment assets during `SUNNY`.
3. Export final Postman, screenshots, and delivery package during `SUNNY`.
