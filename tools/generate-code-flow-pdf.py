from __future__ import annotations

import re
import textwrap
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    PageBreak,
    PageTemplate,
    Paragraph,
    Preformatted,
    Spacer,
)

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "FitTrack-Pro-Project-Code-Flow-Guide.pdf"

ACTIVE_ORDER = [
    "service-registry",
    "api-gateway",
    "auth-service",
    "user-service",
    "workout-service",
    "diet-service",
    "progress-service",
    "notification-service",
    "frontend",
    "activity-service",
]

EXTENSIONS = {".java", ".jsx", ".js", ".css", ".properties", ".xml", ".json"}
IGNORE_PARTS = {"target", "node_modules", "dist", ".git", ".metadata", "tmp"}
IGNORE_PREFIXES = (".chrome",)

ANNOTATIONS = {
    "SpringBootApplication": "Spring Boot entry point; enables auto-configuration and component scanning.",
    "EnableEurekaServer": "Turns service-registry into the Eureka discovery server.",
    "EnableDiscoveryClient": "Registers this service with Eureka and enables service discovery.",
    "RestController": "Defines a REST controller whose methods return JSON/text responses.",
    "Controller": "Defines a Spring MVC controller.",
    "RequestMapping": "Sets a base URL path or common request mapping.",
    "GetMapping": "Maps an HTTP GET request to a method.",
    "PostMapping": "Maps an HTTP POST request to a method.",
    "PutMapping": "Maps an HTTP PUT request to a method.",
    "DeleteMapping": "Maps an HTTP DELETE request to a method.",
    "PatchMapping": "Maps an HTTP PATCH request to a method.",
    "PathVariable": "Reads a value from the URL path.",
    "RequestParam": "Reads a query-string parameter.",
    "RequestBody": "Reads JSON request body data into a Java object.",
    "RequestHeader": "Reads an HTTP header value.",
    "Service": "Marks business logic as a Spring-managed service bean.",
    "Repository": "Marks persistence/data access code and enables Spring data exception translation.",
    "Entity": "Maps a Java class to a database table through JPA.",
    "Table": "Defines the database table name or table metadata.",
    "Id": "Marks the primary key field.",
    "GeneratedValue": "Lets JPA/database generate primary key values.",
    "Column": "Customizes a database column mapping.",
    "Enumerated": "Stores enum values in a controlled database representation.",
    "Configuration": "Declares a Spring configuration class.",
    "Bean": "Registers a method return value as a Spring bean.",
    "LoadBalanced": "Adds service-discovery load balancing to WebClient/RestTemplate builders.",
    "Value": "Injects a value from application properties or environment.",
    "Valid": "Runs Bean Validation on a request body or nested object.",
    "NotBlank": "Requires a string to contain non-whitespace text.",
    "NotNull": "Requires a value to be present.",
    "Email": "Requires an email-shaped string.",
    "Min": "Requires a numeric value to be at least the given minimum.",
    "Max": "Requires a numeric value to be no more than the given maximum.",
    "Size": "Requires a string/collection size within a range.",
    "PreAuthorize": "Requires a security expression before method execution.",
    "RestControllerAdvice": "Centralizes REST exception handling.",
    "ControllerAdvice": "Centralizes controller exception/advice behavior.",
    "ExceptionHandler": "Handles a specific exception type.",
    "Aspect": "Defines an AOP aspect for cross-cutting behavior.",
    "Around": "Runs logic before/after matched method calls.",
    "Component": "Registers a general Spring-managed bean.",
    "Order": "Controls execution order for filters/aspects/config.",
    "Test": "Marks a JUnit test method.",
    "BeforeEach": "Runs setup before each test method.",
    "SpringBootTest": "Loads a Spring Boot test application context.",
    "MockBean": "Replaces a Spring bean with a Mockito mock in tests.",
    "WebFluxTest": "Loads a focused WebFlux/controller test slice.",
    "PostConstruct": "Runs initialization logic after dependency injection.",
    "Transactional": "Runs method logic inside a database transaction.",
}


def header_footer(canvas, doc):
    canvas.saveState()
    canvas.setFillColor(colors.HexColor("#0f5f58"))
    canvas.setFont("Helvetica-Bold", 8)
    canvas.drawString(14 * mm, 285 * mm, "FitTrack Pro Full Code Flow Guide")
    canvas.setFillColor(colors.HexColor("#5d6975"))
    canvas.setFont("Helvetica", 7)
    canvas.drawRightString(196 * mm, 10 * mm, f"Page {doc.page}")
    canvas.restoreState()


def service_key(path: Path) -> tuple[int, str]:
    rel = path.relative_to(ROOT).as_posix()
    top = rel.split("/")[0]
    try:
        index = ACTIVE_ORDER.index(top)
    except ValueError:
        index = 99
    return index, rel


def collect_files() -> list[Path]:
    result: list[Path] = []
    for file in ROOT.rglob("*"):
        if not file.is_file() or file.suffix.lower() not in EXTENSIONS:
            continue
        parts = set(file.relative_to(ROOT).parts)
        if parts & IGNORE_PARTS:
            continue
        if any(part.startswith(IGNORE_PREFIXES) for part in file.relative_to(ROOT).parts):
            continue
        result.append(file)
    return sorted(result, key=service_key)


def read_text(file: Path) -> str:
    return file.read_text(encoding="utf-8", errors="replace").replace("\r\n", "\n")


def annotations(code: str) -> list[str]:
    return sorted(set(re.findall(r"@([A-Za-z_][A-Za-z0-9_]*)", code)))


def tech_stack(rel: str, code: str) -> list[str]:
    hay = f"{rel}\n{code}".lower()
    stack: list[str] = []
    checks = [
        ("Spring Boot", "springbootapplication" in hay or "spring-boot" in hay),
        ("Spring MVC REST", "restcontroller" in hay or "getmapping" in hay or "postmapping" in hay),
        ("Spring WebFlux/WebClient", "webclient" in hay or "spring-cloud-starter-gateway" in hay),
        ("Spring Cloud Gateway", "gateway" in hay and ("api-gateway" in rel or "spring.cloud.gateway" in hay)),
        ("Eureka Discovery", "eureka" in hay or "enablediscoveryclient" in hay),
        ("Spring Security/JWT", "security" in hay or "jwt" in hay or "preauthorize" in hay),
        ("Spring Data JPA", "jpa" in hay or "repository" in hay or "entity" in hay),
        ("MySQL", "mysql" in hay or "datasource" in hay),
        ("OpenFeign/REST client", "feign" in hay or "resttemplate" in hay),
        ("SMTP email", "mail" in hay or "smtp" in hay or "javamailsender" in hay),
        ("AOP logging", "aspect" in hay or "around(" in hay),
        ("JUnit/Mockito", "junit" in hay or "mockito" in hay or "@test" in hay),
        ("React", "react" in hay or rel.endswith(".jsx")),
        ("Redux Toolkit", "redux" in hay or "configurestore" in hay),
        ("Recharts", "recharts" in hay),
        ("Vite", "vite" in hay),
        ("CSS responsive UI", rel.endswith(".css")),
        ("Maven", rel.endswith("pom.xml")),
        ("Node/npm", rel.endswith("package.json") or rel.endswith("package-lock.json")),
    ]
    for label, ok in checks:
        if ok and label not in stack:
            stack.append(label)
    return stack or ["Project source/configuration"]


def purpose(rel: str, code: str) -> str:
    name = Path(rel).name
    if rel.startswith("activity-service/"):
        return "Legacy inactive activity-service file kept in the workspace. It is documented here because the file exists, but it is not part of the current active run order."
    if name == "pom.xml":
        return "Maven build file. It declares module dependencies, plugins, Java version behavior, and packaging/test settings."
    if name == "package.json":
        return "Frontend npm manifest. It defines React/Vite scripts and JavaScript dependencies."
    if name == "package-lock.json":
        return "Npm lock file. It pins exact installed frontend dependency versions."
    if name.endswith(".properties"):
        return "Spring configuration file. It sets service name, port, database, Eureka, security, routing, SMTP, and test behavior."
    if name.endswith(".css"):
        return "Frontend stylesheet. It controls layout, responsive behavior, charts, cards, forms, and role dashboard visual polish."
    if rel.endswith(".jsx") or rel.endswith(".js"):
        return "Frontend JavaScript/React source. It renders UI, manages state, calls APIs, or supports build/test behavior."
    if "/controller/" in rel:
        return "REST controller. It receives HTTP requests, validates request data, delegates to services, and returns API responses."
    if "/service/" in rel:
        return "Service layer. It contains business rules, calculations, data orchestration, and calls to repositories or other services."
    if "/repository/" in rel:
        return "Repository layer. It provides database access through Spring Data query methods."
    if "/entity/" in rel:
        return "JPA entity. It maps Java fields to a service-owned database table."
    if "/dto/" in rel:
        return "DTO class. It shapes request/response data and keeps API payloads separate from persistence entities."
    if "/config/" in rel:
        return "Configuration class/file. It declares reusable beans, security rules, filters, CORS, routing, or clients."
    if "/client/" in rel:
        return "Service client. It calls another microservice or external endpoint as part of a backend workflow."
    if "/aop/" in rel:
        return "AOP aspect. It adds cross-cutting behavior such as logging without duplicating code in controllers/services."
    if "/src/test/" in rel:
        return "Test file. It verifies application behavior with JUnit, Mockito, Spring Boot testing, or frontend testing tools."
    if rel.endswith("Application.java"):
        return "Microservice launcher. It starts the Spring Boot application context for this module."
    return "Project code/configuration file used by the FitTrack Pro application."


def flow(rel: str) -> str:
    if rel.startswith("api-gateway/"):
        return "Flow: browser/frontend request enters the gateway, security/CORS/filter logic runs, then the request is routed to the correct backend service."
    if rel.startswith("auth-service/"):
        return "Flow: signup/login/admin/membership requests enter auth-service, then AuthService or MembershipService validates data and updates auth_db."
    if rel.startswith("user-service/"):
        return "Flow: profile requests update or read user profile data, including fitness/BMI inputs used by analytics."
    if rel.startswith("workout-service/"):
        return "Flow: trainer/user workout requests create plans, complete workouts, read catalog rows, and feed analytics."
    if rel.startswith("diet-service/"):
        return "Flow: diet requests create plans, log foods, calculate nutrition totals, read catalog rows, and feed analytics."
    if rel.startswith("progress-service/"):
        return "Flow: analytics requests combine user, workout, and diet data into daily/weekly dashboard responses."
    if rel.startswith("notification-service/"):
        return "Flow: app events and support/reset actions create notifications or send email through notification-service."
    if rel.startswith("service-registry/"):
        return "Flow: this service starts first so the other services can register and discover each other by service name."
    if rel.startswith("frontend/"):
        return "Flow: React renders login/signup first, then role-specific dashboards after authentication, and calls APIs through the configured base URL."
    if rel.startswith("activity-service/"):
        return "Flow: this is legacy/inactive code from the older step/activity feature. The current run order and gateway no longer use it."
    return "Flow: project-level configuration supports builds, checks, or shared tooling."


def wrap_code(code: str, width: int = 118) -> str:
    lines = []
    for number, line in enumerate(code.splitlines(), start=1):
        numbered = f"{number:04d} | {line}"
        if len(numbered) <= width:
            lines.append(numbered)
            continue
        wrapped = textwrap.wrap(
            numbered,
            width=width,
            replace_whitespace=False,
            drop_whitespace=False,
            subsequent_indent="     | ",
        )
        lines.extend(wrapped or [numbered])
    return "\n".join(lines)


def make_styles():
    base = getSampleStyleSheet()
    return {
        "title": ParagraphStyle("GuideTitle", parent=base["Title"], fontSize=24, leading=29, textColor=colors.HexColor("#0f5f58"), spaceAfter=8),
        "h1": ParagraphStyle("GuideH1", parent=base["Heading1"], fontSize=15, leading=18, textColor=colors.HexColor("#1d405f"), spaceBefore=9, spaceAfter=5),
        "h2": ParagraphStyle("GuideH2", parent=base["Heading2"], fontSize=11, leading=14, textColor=colors.HexColor("#0f5f58"), spaceBefore=7, spaceAfter=4),
        "body": ParagraphStyle("GuideBody", parent=base["BodyText"], fontSize=8.6, leading=11.5, alignment=TA_LEFT, spaceAfter=4),
        "small": ParagraphStyle("GuideSmall", parent=base["BodyText"], fontSize=7.8, leading=10, textColor=colors.HexColor("#334155"), spaceAfter=3),
        "code": ParagraphStyle("GuideCode", parent=base["Code"], fontName="Courier", fontSize=5.6, leading=7.1, textColor=colors.HexColor("#111827")),
    }


def build_pdf():
    styles = make_styles()
    doc = BaseDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        leftMargin=12 * mm,
        rightMargin=12 * mm,
        topMargin=17 * mm,
        bottomMargin=14 * mm,
    )
    frame = Frame(doc.leftMargin, doc.bottomMargin, doc.width, doc.height, id="normal")
    doc.addPageTemplates([PageTemplate(id="main", frames=[frame], onPage=header_footer)])

    source_files = collect_files()
    story = [
        Paragraph("FitTrack Pro Full Code Flow Guide", styles["title"]),
        Paragraph("This guide contains each code/config file, why it is used, the request/runtime flow it belongs to, the tech stack signals in that file, annotation explanations, and the whole source code with line numbers.", styles["body"]),
        Paragraph(f"Files included: {len(source_files)}. Active services are shown first; physically present legacy activity-service files are included and clearly marked inactive.", styles["body"]),
        Spacer(1, 6),
        Paragraph("Active startup order: service-registry, api-gateway, auth-service, user-service, workout-service, diet-service, progress-service, notification-service, frontend.", styles["body"]),
        PageBreak(),
    ]

    current_top = None
    for index, file in enumerate(source_files, start=1):
        rel = file.relative_to(ROOT).as_posix()
        top = rel.split("/")[0]
        code = read_text(file)
        if top != current_top:
            current_top = top
            story.append(Paragraph(f"Module: {top}", styles["h1"]))
            if top == "activity-service":
                story.append(Paragraph("Note: this module is documented because it exists in the workspace, but it is not in the active parent Maven module list or current run flow.", styles["body"]))
        story.append(Paragraph(f"{index}. {rel}", styles["h2"]))
        story.append(Paragraph(f"<b>Why used:</b> {purpose(rel, code)}", styles["body"]))
        story.append(Paragraph(f"<b>Flow:</b> {flow(rel)}", styles["body"]))
        story.append(Paragraph(f"<b>Tech stack:</b> {', '.join(tech_stack(rel, code))}.", styles["body"]))

        anns = annotations(code)
        if anns:
            ann_text = "<br/>".join(f"@{ann}: {ANNOTATIONS.get(ann, 'Framework metadata that declares mapping, validation, injection, persistence, testing, or runtime behavior.')}" for ann in anns)
            story.append(Paragraph(f"<b>Annotations:</b><br/>{ann_text}", styles["small"]))
        else:
            story.append(Paragraph("<b>Annotations:</b> None in this file.", styles["small"]))

        story.append(Paragraph("<b>Whole code:</b>", styles["small"]))
        story.append(Preformatted(wrap_code(code), styles["code"], maxLineLength=125))
        story.append(Spacer(1, 8))

    doc.build(story)
    print(f"Wrote {OUTPUT}")
    print(f"Included {len(source_files)} files")


if __name__ == "__main__":
    build_pdf()
