package com.fittrackpro.gateway.docs;

import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OpenApiController {

    @GetMapping(value = "/openapi/fittrack-pro", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> openApi() {
        return Map.of(
                "openapi", "3.0.3",
                "info", Map.of(
                        "title", "FitTrack Pro API",
                        "version", "1.0.0",
                        "description", "Gateway-level OpenAPI overview for FitTrack Pro microservices"
                ),
                "servers", List.of(Map.of("url", "http://localhost:8080")),
                "security", List.of(Map.of("bearerAuth", List.of())),
                "components", Map.of(
                        "securitySchemes", Map.of(
                                "bearerAuth", Map.of(
                                        "type", "http",
                                        "scheme", "bearer",
                                        "bearerFormat", "JWT"
                                )
                        )
                ),
                "paths", Map.ofEntries(
                        path("/auth/register", operation("post", "Register user or trainer")),
                        path("/auth/login", operation("post", "Login and receive JWT")),
                        path("/auth/forgot-password", operation("post", "Send password reset OTP")),
                        path("/auth/reset-password", operation("post", "Reset password with OTP")),
                        path("/auth/admin/accounts", operation("get", "List accounts as admin")),
                        path("/auth/admin/gyms", operation("get", "List gyms as admin")),
                        path("/auth/membership-plans", operation("get", "List active membership plans")),
                        path("/auth/admin/membership-plans", operation("get", "Manage membership plans as admin")),
                        path("/auth/payments/razorpay/order", operation("post", "Create Razorpay membership order")),
                        path("/auth/payments/razorpay/verify", operation("post", "Verify Razorpay payment and activate membership")),
                        path("/users", operation("get", "List user profiles")),
                        path("/users/page", operation("get", "List user profiles with pagination")),
                        path("/users/{id}",
                                operation("get", "Get user profile"),
                                operation("put", "Update user profile")),
                        path("/users/trainer/{trainerId}", operation("get", "List trainer assigned users")),
                        path("/users/trainer/{trainerId}/page", operation("get", "List trainer assigned users with pagination")),
                        path("/workouts/create", operation("post", "Create workout plan")),
                        path("/workouts/complete", operation("post", "Record workout completion")),
                        path("/diet/plans", operation("post", "Create diet plan")),
                        path("/diet/log", operation("post", "Log diet entry")),
                        path("/analytics/user/{userId}/daily", operation("get", "Get daily analytics")),
                        path("/analytics/user/{userId}/weekly", operation("get", "Get weekly analytics")),
                        path("/notifications", operation("post", "Create in-app notification")),
                        path("/notifications/user/{userId}", operation("get", "List user notifications")),
                        path("/notifications/{id}/read", operation("put", "Mark notification read")),
                        path("/chatbot/message", operation("post", "Ask FitTrack Pro chatbot"))
                )
        );
    }

    @GetMapping(value = "/swagger-ui", produces = MediaType.TEXT_HTML_VALUE)
    public String swaggerUi() {
        return """
                <!doctype html>
                <html>
                  <head><title>FitTrack Pro API Docs</title></head>
                  <body>
                    <h1>FitTrack Pro API Docs</h1>
                    <p>OpenAPI JSON is available at <a href="/openapi/fittrack-pro">/openapi/fittrack-pro</a>.</p>
                    <p>Use this endpoint with Swagger Editor, Postman, or any OpenAPI-compatible tool.</p>
                  </body>
                </html>
                """;
    }

    @SafeVarargs
    private Map.Entry<String, Object> path(String path, Map.Entry<String, Object>... operations) {
        return Map.entry(path, Map.ofEntries(operations));
    }

    private Map.Entry<String, Object> operation(String method, String summary) {
        return Map.entry(method, Map.of(
                        "summary", summary,
                        "responses", Map.of(
                                "200", Map.of("description", "Successful response"),
                                "400", Map.of("description", "Validation or request error"),
                                "401", Map.of("description", "Missing or invalid JWT")
                        )
        ));
    }
}
