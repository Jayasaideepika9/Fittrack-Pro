const fs = require("fs");
const path = require("path");

const root = path.resolve(__dirname, "..");
const outputHtml = path.join(root, "FitTrack-Pro-Project-Flow-Guide.html");

const serviceOrder = [
  "service-registry",
  "api-gateway",
  "auth-service",
  "user-service",
  "workout-service",
  "diet-service",
  "activity-service",
  "progress-service",
  "notification-service",
  "frontend",
  "project-infrastructure",
];

const includeRules = [
  /(^|[\\/])pom\.xml$/i,
  /(^|[\\/])package\.json$/i,
  /(^|[\\/])vite\.config\.js$/i,
  /(^|[\\/])Dockerfile(\.backend)?$/i,
  /(^|[\\/])docker-compose\.ya?ml$/i,
  /(^|[\\/])\.dockerignore$/i,
  /(^|[\\/])src[\\/]main[\\/]java[\\/].+\.java$/i,
  /(^|[\\/])src[\\/]test[\\/]java[\\/].+\.java$/i,
  /(^|[\\/])src[\\/]main[\\/]resources[\\/]application.*\.properties$/i,
  /(^|[\\/])src[\\/]test[\\/]resources[\\/]application.*\.properties$/i,
  /(^|[\\/])src[\\/]main[\\/]resources[\\/]logback-spring\.xml$/i,
  /(^|[\\/])frontend[\\/]src[\\/].+\.(jsx|js|css)$/i,
];

const ignoredParts = new Set(["target", "node_modules", ".git", "dist"]);

const annotationNotes = {
  SpringBootApplication: "marks the entry point and enables Spring Boot auto-configuration, component scanning, and configuration support.",
  EnableEurekaServer: "turns the service-registry application into a Eureka discovery server.",
  EnableDiscoveryClient: "registers or discovers services through the configured discovery client.",
  EnableFeignClients: "enables OpenFeign client interfaces so services can call other microservices declaratively.",
  FeignClient: "declares an HTTP client interface that Spring implements at runtime for service-to-service calls.",
  RestController: "combines controller behavior with JSON response bodies for REST APIs.",
  Controller: "marks a Spring MVC web controller.",
  RequestMapping: "defines a shared base URL or request mapping for a controller or handler.",
  GetMapping: "maps HTTP GET requests to a method.",
  PostMapping: "maps HTTP POST requests to a method.",
  PutMapping: "maps HTTP PUT requests to a method.",
  DeleteMapping: "maps HTTP DELETE requests to a method.",
  PatchMapping: "maps HTTP PATCH requests to a method.",
  Service: "marks business logic as a Spring-managed service bean.",
  Repository: "marks persistence access and enables Spring's data-access exception handling.",
  Entity: "maps a Java class to a database table through JPA.",
  Table: "customizes the database table name or table metadata for a JPA entity.",
  Id: "marks the primary key field of a JPA entity.",
  GeneratedValue: "lets the database or JPA provider generate primary key values.",
  Column: "customizes a database column mapping.",
  Enumerated: "stores an enum value in a controlled JPA format.",
  Configuration: "declares a Spring configuration class that contributes beans.",
  Bean: "registers a method return value as a Spring bean.",
  ConfigurationProperties: "binds external configuration into a typed object.",
  Value: "injects a value from application configuration.",
  KafkaListener: "subscribes a method to Kafka topic messages so notification events can be processed asynchronously.",
  Autowired: "asks Spring to inject a dependency.",
  RequiredArgsConstructor: "generates a constructor for final fields, commonly used for dependency injection.",
  NoArgsConstructor: "generates a no-argument constructor required by frameworks such as JPA.",
  AllArgsConstructor: "generates a constructor containing every field.",
  Data: "generates getters, setters, equals, hashCode, and toString with Lombok.",
  Getter: "generates getter methods with Lombok.",
  Setter: "generates setter methods with Lombok.",
  Builder: "adds a fluent builder API with Lombok.",
  Valid: "triggers Bean Validation on a nested object or request body.",
  NotBlank: "requires a string value to contain non-whitespace text.",
  NotNull: "requires a value to be present.",
  Email: "requires a string value to look like an email address.",
  Size: "checks a string, collection, or array size range.",
  Min: "sets a minimum numeric value.",
  Max: "sets a maximum numeric value.",
  ExceptionHandler: "handles a specific exception type in a controller advice or controller.",
  ControllerAdvice: "centralizes exception handling or controller cross-cutting behavior.",
  RestControllerAdvice: "centralizes REST exception handling and returns JSON bodies.",
  Aspect: "declares an AspectJ aspect for cross-cutting behavior such as logging.",
  Around: "wraps matched method calls with before and after behavior.",
  Component: "registers a general Spring-managed component bean.",
  Order: "sets execution order for filters, aspects, or configuration components.",
  SpringBootTest: "loads the Spring Boot test context for integration-style tests.",
  Test: "marks a method as a JUnit test.",
  MockBean: "replaces a Spring bean with a Mockito mock in tests.",
  BeforeEach: "runs setup code before each test method.",
  WebFluxTest: "starts a focused WebFlux test slice.",
};

function walk(dir, files = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (ignoredParts.has(entry.name)) continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full, files);
    else files.push(full);
  }
  return files;
}

function rel(file) {
  return path.relative(root, file).replace(/\\/g, "/");
}

function escapeHtml(value) {
  return value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function slug(value) {
  return value.toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/(^-|-$)/g, "");
}

function read(file) {
  return fs.readFileSync(file, "utf8").replace(/\r\n/g, "\n");
}

function collectFiles() {
  return walk(root)
    .filter((file) => includeRules.some((rule) => rule.test(rel(file))))
    .filter((file) => !rel(file).startsWith("tools/"))
    .sort((a, b) => orderKey(rel(a)).localeCompare(orderKey(rel(b))));
}

function orderKey(relativePath) {
  const parts = relativePath.split("/");
  const serviceIndex = serviceOrder.indexOf(parts[0]);
  const rootOrder = serviceIndex === -1 ? 99 : serviceIndex;
  let type = 50;
  if (relativePath.endsWith("pom.xml") || relativePath.endsWith("package.json")) type = 0;
  else if (relativePath.includes("/src/main/resources/")) type = 1;
  else if (relativePath.includes("/src/main/java/") && relativePath.endsWith("Application.java")) type = 2;
  else if (relativePath.includes("/config/")) type = 3;
  else if (relativePath.includes("/client/")) type = 4;
  else if (relativePath.includes("/controller/")) type = 5;
  else if (relativePath.includes("/service/")) type = 6;
  else if (relativePath.includes("/repository/")) type = 7;
  else if (relativePath.includes("/entity/")) type = 8;
  else if (relativePath.includes("/dto/")) type = 9;
  else if (relativePath.includes("/aop/")) type = 10;
  else if (relativePath.includes("/src/test/")) type = 90;
  return `${String(rootOrder).padStart(2, "0")}-${String(type).padStart(2, "0")}-${relativePath}`;
}

function annotationsOf(code) {
  return [...new Set([...code.matchAll(/@([A-Za-z_][A-Za-z0-9_]*)/g)].map((m) => m[1]))];
}

function packageOf(code) {
  return (code.match(/^\s*package\s+([^;]+);/m) || [])[1] || "";
}

function classOf(code) {
  return (code.match(/\b(class|interface|enum|record)\s+([A-Za-z_][A-Za-z0-9_]*)/) || [])[2] || "";
}

function methodsOf(code) {
  return [...code.matchAll(/(?:public|private|protected)\s+(?:static\s+)?(?:final\s+)?[\w<>, ?\[\].]+\s+([a-zA-Z_][\w]*)\s*\(/g)]
    .map((m) => m[1])
    .filter((name) => !["if", "for", "while", "switch", "catch"].includes(name))
    .slice(0, 16);
}

function endpointsOf(code) {
  return [...code.matchAll(/@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)(?:\s*\(([^)]*)\))?/g)]
    .map((m) => `${m[1]}${m[2] ? `(${m[2].replace(/\s+/g, " ").trim()})` : ""}`)
    .slice(0, 16);
}

function fieldsOfEntity(code) {
  return [...code.matchAll(/(?:private|protected)\s+([A-Za-z0-9_<>, ?]+)\s+([A-Za-z_][A-Za-z0-9_]*)\s*(?:=|;)/g)]
    .map((m) => `${m[2]}: ${m[1].trim()}`)
    .slice(0, 18);
}

function dependenciesOfPom(code) {
  return [...code.matchAll(/<artifactId>([^<]+)<\/artifactId>/g)]
    .map((m) => m[1])
    .filter((name, index, arr) => arr.indexOf(name) === index)
    .slice(0, 40);
}

function dependenciesOfPackage(code) {
  try {
    const json = JSON.parse(code);
    return Object.keys({ ...(json.dependencies || {}), ...(json.devDependencies || {}) });
  } catch {
    return [];
  }
}

function propertyNotes(code) {
  return code
    .split("\n")
    .map((line) => line.trim())
    .filter((line) => line && !line.startsWith("#") && line.includes("="))
    .map((line) => {
      const key = line.split("=")[0].trim();
      if (key.startsWith("server.")) return `${key}: configures the HTTP server for this service.`;
      if (key.startsWith("spring.application.")) return `${key}: gives the microservice its discovery and logging name.`;
      if (key.startsWith("spring.datasource.")) return `${key}: configures database connectivity.`;
      if (key.startsWith("spring.jpa.")) return `${key}: configures JPA/Hibernate persistence behavior.`;
      if (key.startsWith("eureka.")) return `${key}: controls Eureka service discovery registration or lookup.`;
      if (key.startsWith("spring.cloud.gateway.")) return `${key}: defines API Gateway routing and filters.`;
      if (key.startsWith("springdoc.")) return `${key}: configures Swagger/OpenAPI documentation endpoints.`;
      if (key.startsWith("spring.kafka.")) return `${key}: configures Kafka producers or consumers.`;
      if (key.startsWith("fittrack.notifications.")) return `${key}: configures the FitTrack notification event topic or Kafka toggle.`;
      if (key.startsWith("logging.")) return `${key}: controls service log levels.`;
      if (key.startsWith("jwt.")) return `${key}: configures JWT signing or expiration behavior.`;
      if (key.startsWith("security.jwt.")) return `${key}: configures JWT signing or expiration behavior.`;
      if (key.startsWith("spring.mail.")) return `${key}: configures SMTP email delivery.`;
      if (key.includes("url")) return `${key}: points this service at another internal or external endpoint.`;
      return `${key}: application-specific configuration used by the service.`;
    })
    .slice(0, 28);
}

function stackFrom(relativePath, code) {
  const stack = new Set();
  if (relativePath.endsWith("pom.xml")) dependenciesOfPom(code).forEach((d) => {
    if (d.includes("spring-boot-starter-web")) stack.add("Spring MVC REST");
    if (d.includes("spring-boot-starter-webflux")) stack.add("Spring WebFlux/WebClient");
    if (d.includes("spring-cloud-starter-netflix-eureka-server")) stack.add("Eureka Server");
    if (d.includes("spring-cloud-starter-netflix-eureka-client")) stack.add("Eureka Client");
    if (d.includes("spring-cloud-starter-gateway")) stack.add("Spring Cloud Gateway");
    if (d.includes("spring-cloud-starter-openfeign")) stack.add("OpenFeign");
    if (d.includes("spring-boot-starter-data-jpa")) stack.add("Spring Data JPA");
    if (d.includes("spring-boot-starter-security")) stack.add("Spring Security");
    if (d.includes("spring-boot-starter-mail")) stack.add("JavaMail SMTP");
    if (d.includes("springdoc-openapi")) stack.add("Swagger/OpenAPI");
    if (d.includes("spring-kafka")) stack.add("Apache Kafka");
    if (d.includes("jjwt")) stack.add("JWT");
    if (d.includes("mysql")) stack.add("MySQL");
    if (d.includes("h2")) stack.add("H2 test database");
    if (d.includes("lombok")) stack.add("Lombok");
    if (d.includes("junit") || d.includes("mockito") || d.includes("spring-boot-starter-test")) stack.add("JUnit/Mockito testing");
  });
  if (relativePath.endsWith("package.json")) dependenciesOfPackage(code).forEach((d) => {
    if (d === "react" || d === "react-dom") stack.add("React");
    if (d === "@reduxjs/toolkit" || d === "react-redux") stack.add("Redux");
    if (d === "vite") stack.add("Vite");
    if (d === "bootstrap") stack.add("Bootstrap");
    if (d === "recharts") stack.add("Recharts");
    if (d.includes("testing-library") || d === "vitest") stack.add("Vitest/Testing Library");
  });
  if (/org\.springframework\.web\.bind\.annotation/.test(code)) stack.add("Spring MVC REST");
  if (/org\.springframework\.web\.reactive\.function\.client\.WebClient/.test(code)) stack.add("Spring WebClient");
  if (/org\.springframework\.data\.jpa/.test(code)) stack.add("Spring Data JPA");
  if (/jakarta\.persistence/.test(code)) stack.add("JPA/Hibernate");
  if (/org\.springframework\.security/.test(code)) stack.add("Spring Security");
  if (/io\.swagger\.v3|springdoc|OpenAPI/.test(code)) stack.add("Swagger/OpenAPI");
  if (/KafkaTemplate|KafkaListener|spring\.kafka|kafka/i.test(code)) stack.add("Apache Kafka");
  if (/LoggerFactory|LOGGER|logback|logging\.level/.test(code)) stack.add("SLF4J/Logback logging");
  if (/io\.jsonwebtoken|Jwt/.test(code)) stack.add("JWT");
  if (/openfeign|@FeignClient/.test(code)) stack.add("OpenFeign");
  if (/react|useState|useEffect|jsx/i.test(relativePath + code)) stack.add("React frontend");
  if (/mail|smtp|Email/i.test(relativePath + code)) stack.add("SMTP/email");
  if (/docker|Dockerfile|compose/i.test(relativePath + code)) stack.add("Docker");
  if (/redux|configureStore|createSlice|useSelector|useDispatch/i.test(relativePath + code)) stack.add("Redux");
  return [...stack];
}

function filePurpose(relativePath, code) {
  const name = path.basename(relativePath);
  if (name === "pom.xml") return "Maven build descriptor for this module. It defines dependencies, plugins, Java version inheritance, and how this service is packaged and tested.";
  if (name === "package.json") return "Frontend package manifest. It declares npm scripts, runtime dependencies, and test/build tooling.";
  if (name === "vite.config.js") return "Vite configuration for the React frontend development server and production build.";
  if (name === "Dockerfile" || name === "Dockerfile.backend") return "Docker build recipe. It packages either a Spring Boot service or the React frontend into a container image.";
  if (name === "docker-compose.yml" || name === "docker-compose.yaml") return "Docker Compose runtime definition. It starts MySQL, Kafka, Eureka, backend services, the gateway, and the frontend together.";
  if (name === ".dockerignore") return "Docker build ignore file. It keeps generated output and dependency folders out of container build contexts.";
  if (name.endsWith(".properties")) return "Spring Boot configuration file. It controls service ports, service names, database settings, discovery, security, routing, SMTP, and test overrides.";
  if (name === "logback-spring.xml") return "Spring Boot Logback configuration. It defines the console log pattern, service name, thread, logger, level, and correlation id fields.";
  if (relativePath.endsWith(".css")) return "Frontend stylesheet that defines the visual layout and responsive styling used by the React app.";
  if (relativePath.endsWith(".jsx") || relativePath.endsWith(".js")) return "Frontend source file used by the Vite/React application.";

  const pkg = packageOf(code);
  const cls = classOf(code);
  if (relativePath.includes("/controller/")) return `${cls} is a REST API layer in ${pkg}. It receives HTTP requests, validates request bodies, delegates to services, and returns DTO responses.`;
  if (relativePath.includes("/service/")) return `${cls} contains business logic in ${pkg}. It coordinates repositories, clients, validation, calculations, and domain workflow decisions.`;
  if (relativePath.includes("/repository/")) return `${cls} is a Spring Data repository in ${pkg}. It abstracts database access and query methods for the service layer.`;
  if (relativePath.includes("/entity/")) return `${cls} is a JPA persistence model in ${pkg}. It maps Java fields to database columns.`;
  if (relativePath.includes("/dto/")) return `${cls} is a DTO in ${pkg}. It shapes request or response payloads so the API does not expose persistence classes directly.`;
  if (relativePath.includes("/config/")) return `${cls} is configuration code in ${pkg}. It declares security, HTTP clients, filters, or other reusable beans.`;
  if (relativePath.includes("/client/")) return `${cls} is an integration client in ${pkg}. It calls another microservice or API from inside this service.`;
  if (relativePath.includes("/aop/")) return `${cls} is an aspect in ${pkg}. It applies cross-cutting behavior such as structured logging around application methods.`;
  if (relativePath.includes("/src/test/")) return `${cls} is a test class. It verifies behavior with JUnit, Spring Boot testing support, and mocks where needed.`;
  if (relativePath.endsWith("Application.java")) return `${cls} is the Spring Boot launcher for this microservice. It starts the application context and enables the service-specific runtime features.`;
  return `${cls || name} is part of the project source for ${pkg || relativePath.split("/")[0]}.`;
}

function explanation(relativePath, code) {
  const anns = annotationsOf(code);
  const stack = stackFrom(relativePath, code);
  const endpoints = endpointsOf(code);
  const methods = methodsOf(code);
  const fields = fieldsOfEntity(code);
  const propNotes = relativePath.endsWith(".properties") ? propertyNotes(code) : [];
  const deps = relativePath.endsWith("pom.xml") ? dependenciesOfPom(code) : relativePath.endsWith("package.json") ? dependenciesOfPackage(code) : [];
  const items = [];

  items.push(`<p><strong>Purpose:</strong> ${escapeHtml(filePurpose(relativePath, code))}</p>`);
  if (stack.length) items.push(`<p><strong>Technology stack used here:</strong> ${escapeHtml(stack.join(", "))}. These technologies are used because this file participates in ${escapeHtml(stack.includes("React frontend") ? "the client UI, rendering, state, testing, or charts." : "Spring Boot microservice startup, HTTP APIs, persistence, security, service discovery, testing, or inter-service communication.")}</p>`);
  if (deps.length) items.push(`<p><strong>Important dependencies/config entries:</strong> ${escapeHtml(deps.slice(0, 24).join(", "))}.</p>`);
  if (endpoints.length) items.push(`<p><strong>Request flow:</strong> ${escapeHtml(endpoints.join(" | "))}. Incoming calls hit these mappings, then controller methods delegate to service classes and return JSON DTOs.</p>`);
  if (methods.length && !relativePath.endsWith(".properties")) items.push(`<p><strong>Main methods:</strong> ${escapeHtml(methods.join(", "))}. These methods are the executable steps where validation, persistence, transformation, or external calls happen.</p>`);
  if (fields.length) items.push(`<p><strong>Important fields:</strong> ${escapeHtml(fields.join("; "))}. These fields represent stored entity state or transferred API data.</p>`);
  if (propNotes.length) items.push(`<p><strong>Configuration meaning:</strong></p><ul>${propNotes.map((note) => `<li>${escapeHtml(note)}</li>`).join("")}</ul>`);
  if (anns.length) {
    items.push(`<p><strong>Annotations used and why:</strong></p><ul>${anns.map((ann) => `<li><code>@${ann}</code>: ${escapeHtml(annotationNotes[ann] || "framework or library metadata used to declare behavior, validation, mapping, injection, testing, or code generation.")}</li>`).join("")}</ul>`);
  }
  if (relativePath.includes("/client/") || /FeignClient|WebClient|RestTemplate/.test(code)) {
    items.push("<p><strong>Microservice communication:</strong> this file participates in internal API calls. Feign clients describe HTTP endpoints as Java methods, while WebClient-based code builds and sends requests programmatically. This keeps services independent while still allowing auth, user, workout, diet, progress, and notification flows to cooperate.</p>");
  }
  if (/spring\.mail|smtp|JavaMailSender|MimeMessage|SimpleMailMessage/i.test(code)) {
    items.push("<p><strong>SMTP/email flow:</strong> mail configuration and email service code connect the notification layer to an SMTP server so password reset, support, and notification emails can be delivered outside the application.</p>");
  }
  if (/KafkaTemplate|KafkaListener|spring\.kafka|fittrack\.notifications\.topic/i.test(code)) {
    items.push("<p><strong>Kafka flow:</strong> workout, diet, and user services can publish notification events to the configured Kafka topic. The notification service consumes those messages and persists them as normal notifications, while REST dispatch remains available as the local fallback.</p>");
  }
  if (/springdoc|OpenAPI|swagger-ui|v3\/api-docs/i.test(code)) {
    items.push("<p><strong>Swagger/OpenAPI flow:</strong> springdoc scans controllers and DTOs at runtime, exposes the generated JSON at <code>/v3/api-docs</code>, and serves interactive Swagger UI at <code>/swagger-ui.html</code>.</p>");
  }
  if (/logback|LoggerFactory|LOGGER|logging\.level/i.test(code)) {
    items.push("<p><strong>Logging flow:</strong> SLF4J calls are routed through Logback. The project log pattern includes timestamp, level, correlation id, service name, thread, logger, and message so multi-service debugging is easier.</p>");
  }
  if (/redux|configureStore|createSlice|useSelector|useDispatch/i.test(code)) {
    items.push("<p><strong>Redux flow:</strong> Redux Toolkit owns shared UI session, navigation section, and status banner state. The existing context hook wraps Redux so the rest of the app can keep calling <code>useAppState()</code>.</p>");
  }
  return items.join("\n");
}

function serviceSummary(service, files) {
  const combined = files.map((f) => read(f)).join("\n");
  const stack = stackFrom(service, combined);
  const packages = [...new Set(files.map((f) => packageOf(read(f))).filter(Boolean))].sort();
  const endpoints = endpointsOf(combined);
  return `
    <section class="service-summary">
      <h3>${escapeHtml(service)}</h3>
      <p><strong>Role in flow:</strong> ${escapeHtml(roleOfService(service))}</p>
      ${stack.length ? `<p><strong>Stack signals:</strong> ${escapeHtml(stack.join(", "))}.</p>` : ""}
      ${packages.length ? `<p><strong>Packages covered:</strong> ${escapeHtml(packages.join(", "))}.</p>` : ""}
      ${endpoints.length ? `<p><strong>Key mappings:</strong> ${escapeHtml(endpoints.join(" | "))}.</p>` : ""}
    </section>`;
}

function roleOfService(service) {
  const roles = {
    "service-registry": "starts first and provides Eureka service discovery so other backend services can find one another by logical service name.",
    "api-gateway": "sits at the edge of the backend, routes frontend requests to microservices, applies security behavior, and includes chatbot/OpenAPI support.",
    "auth-service": "owns login, registration, JWT creation, roles, gyms, password reset, admin accounts, and provisioning user profiles after registration.",
    "user-service": "owns user profile data and notifies the notification service when profile-related events need to be recorded or sent.",
    "workout-service": "owns workout plans, completions, catalog suggestions, daily summaries, and workout notification dispatch.",
    "diet-service": "owns diet plans, food logs, completions, nutrition catalog lookups, calorie summaries, and diet notification dispatch.",
    "activity-service": "owns activity entries and daily/weekly activity summaries.",
    "progress-service": "aggregates user, activity, workout, and diet signals into analytics snapshots and progress views.",
    "notification-service": "stores notification messages and sends emails through SMTP for support, password reset, and notification workflows.",
    frontend: "renders the FitTrack Pro user interface with React and Redux, calls backend APIs through the gateway/services, and verifies UI behavior with Vitest.",
    "project-infrastructure": "contains container and orchestration files used to run MySQL, Kafka, Eureka, backend services, the gateway, and the frontend together.",
  };
  return roles[service] || "project module.";
}

function codeBlock(code) {
  const numbered = code.split("\n").map((line, index) => `${String(index + 1).padStart(4, " ")} | ${line}`).join("\n");
  return `<pre><code>${escapeHtml(numbered)}</code></pre>`;
}

function buildHtml() {
  const allFiles = collectFiles();
  const grouped = new Map();
  for (const service of serviceOrder) grouped.set(service, []);
  for (const file of allFiles) {
    const first = rel(file).split("/")[0];
    const group = grouped.has(first) ? first : "project-infrastructure";
    grouped.get(group).push(file);
  }

  const generated = new Date().toISOString().slice(0, 10);
  const toc = serviceOrder
    .filter((service) => grouped.get(service)?.length)
    .map((service) => `<li><a href="#${slug(service)}">${escapeHtml(service)}</a> (${grouped.get(service).length} files)</li>`)
    .join("");

  const sections = serviceOrder
    .filter((service) => grouped.get(service)?.length)
    .map((service) => {
      const files = grouped.get(service);
      const fileSections = files.map((file, index) => {
        const relativePath = rel(file);
        const code = read(file);
        return `
          <article class="file-section" id="${slug(relativePath)}">
            <h3>${index + 1}. ${escapeHtml(relativePath)}</h3>
            <div class="explain">${explanation(relativePath, code)}</div>
            <h4>Complete Code</h4>
            ${codeBlock(code)}
          </article>`;
      }).join("\n");
      return `
        <section class="service" id="${slug(service)}">
          <h2>${escapeHtml(service)}</h2>
          ${serviceSummary(service, files)}
          ${fileSections}
        </section>`;
    })
    .join("\n");

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>FitTrack Pro Project Flow Guide</title>
  <style>
    :root {
      color-scheme: light;
      --ink: #16202a;
      --muted: #5d6975;
      --line: #d7dde4;
      --panel: #f6f8fa;
      --accent: #0f766e;
      --accent-2: #9a3412;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      color: var(--ink);
      background: #ffffff;
      font-family: Arial, Helvetica, sans-serif;
      line-height: 1.48;
    }
    .page {
      max-width: 1180px;
      margin: 0 auto;
      padding: 36px 28px 80px;
    }
    h1, h2, h3, h4 { line-height: 1.22; margin: 0 0 12px; }
    h1 { font-size: 34px; }
    h2 {
      margin-top: 42px;
      padding: 16px 18px;
      color: #ffffff;
      background: var(--accent);
      break-after: avoid;
    }
    h3 { margin-top: 24px; font-size: 20px; }
    h4 { margin-top: 18px; font-size: 16px; color: var(--accent-2); }
    p { margin: 8px 0; }
    a { color: var(--accent); text-decoration: none; }
    a:hover { text-decoration: underline; }
    .subtitle { color: var(--muted); font-size: 15px; margin-top: 8px; }
    .cover {
      border-bottom: 3px solid var(--accent);
      padding-bottom: 24px;
      margin-bottom: 28px;
    }
    .overview, .service-summary, .explain {
      background: var(--panel);
      border: 1px solid var(--line);
      padding: 14px 16px;
      margin: 14px 0;
    }
    .toc {
      columns: 2;
      padding-left: 22px;
    }
    .file-section {
      border-top: 1px solid var(--line);
      padding-top: 18px;
      margin-top: 24px;
      break-inside: avoid;
    }
    .file-section h3 {
      overflow-wrap: anywhere;
      color: #243447;
    }
    ul { margin: 8px 0 8px 22px; padding: 0; }
    li { margin: 4px 0; }
    code {
      font-family: Consolas, "Courier New", monospace;
      font-size: 12px;
    }
    pre {
      white-space: pre-wrap;
      overflow-wrap: anywhere;
      background: #101820;
      color: #f7fafc;
      border: 1px solid #243447;
      padding: 14px;
      margin: 10px 0 26px;
      font-size: 11px;
      line-height: 1.42;
      break-inside: auto;
    }
    .badge {
      display: inline-block;
      border: 1px solid var(--line);
      padding: 3px 8px;
      margin: 3px 4px 3px 0;
      background: #ffffff;
      font-size: 12px;
    }
    @page {
      size: A4;
      margin: 14mm;
    }
    @media print {
      body { font-size: 11px; }
      .page { max-width: none; padding: 0; }
      h1 { font-size: 26px; }
      h2 { font-size: 18px; page-break-before: always; }
      h3 { font-size: 14px; }
      h4 { font-size: 12px; }
      pre { font-size: 8px; line-height: 1.25; }
      .toc { columns: 2; }
      a { color: inherit; }
    }
  </style>
</head>
<body>
  <main class="page">
    <section class="cover">
      <h1>FitTrack Pro Project Flow Guide</h1>
      <p class="subtitle">Printable HTML guide generated on ${generated}. It follows the backend microservice flow first, then the React frontend, and includes source code, tests, application properties, dependencies, annotations, and explanations.</p>
    </section>

    <section class="overview">
      <h2 style="margin-top:0; page-break-before:auto;">Project Flow</h2>
      <p><strong>Runtime order:</strong> start <code>service-registry</code>, then backend services, then <code>api-gateway</code>, then <code>frontend</code>. Eureka lets services locate each other, the gateway exposes routes to the UI, and each domain service owns its own controllers, service logic, repositories, entities, DTOs, tests, and configuration.</p>
      <p><strong>Database flow:</strong> MySQL stores one schema per service. <code>auth_db</code> owns admin login, users, trainers, roles, and gyms. <code>user_db</code> owns user profiles and trainer-user assignment. <code>workout_db</code> owns workout plans, completions, and the seeded <code>workout_catalog_items</code> dropdown table. <code>diet_db</code> owns diet plans, diet completions, diet logs, and the seeded <code>food_catalog_items</code> dropdown table. <code>activity_db</code> owns step/activity entries. <code>progress_db</code> owns analytics snapshots. <code>notification_db</code> owns notifications and support queries.</p>
      <p><strong>Three-window demo flow:</strong> open one browser window for the admin console, one for trainer login, and one for user login. Admin manages gyms, users, trainers, and support queries. In user registration, the trainer-linked form shows account mode and gym on the same row, then the trainer dropdown below; the trainer dropdown calls <code>/auth/trainers?gymCode=CODE</code> and only shows trainers from the selected gym. The backend also validates the trainer/gym match before provisioning the user profile, and the trainer console now shows that selected gym on the linked member dropdown and Trainer Center user card. Trainer workout and diet assignment screens load database-backed dropdown catalogs, with frontend defaults kept available if a catalog response is empty. User views analytics, marks workout/diet assignments complete, logs foods from the food catalog, and sees dashboard totals update.</p>
      <p><strong>Docker commands:</strong> from <code>C:\Fittrack Pro</code>, run <code>docker compose up -d mysql</code> before an Eclipse/manual backend run so Java services can use Docker MySQL on <code>localhost:3307</code>. Run <code>docker compose up --build</code> to start everything, <code>docker compose down</code> to stop containers while keeping database data, and <code>docker compose down -v</code> to stop and delete MySQL data volumes for a clean reset.</p>
      <p><strong>What is included:</strong> Maven module POM files, Java files under <code>src/main/java</code> and <code>src/test/java</code>, Spring <code>application*.properties</code> files, frontend source files under <code>frontend/src</code>, and frontend package/build config.</p>
      <p><strong>What is intentionally excluded:</strong> generated build outputs such as <code>target</code>, installed packages such as <code>node_modules</code>, compiled classes, JARs, logs, and coverage HTML.</p>
      <h3>Table of Contents</h3>
      <ol class="toc">${toc}</ol>
    </section>

    ${sections}
  </main>
</body>
</html>`;
}

fs.writeFileSync(outputHtml, buildHtml(), "utf8");
console.log(`Wrote ${outputHtml}`);
