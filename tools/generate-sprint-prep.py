from html import escape
from pathlib import Path
import re


ROOT = Path(r"C:\Fittrack Pro")
SOURCE = Path(r"C:\Users\ejaya\.codex\attachments\81780618-83c5-4319-91fd-a100b5ba19e2\pasted-text.txt")
OUTPUT = ROOT / "Sprint prep.html"


def normalize(text):
    replacements = {
        "ðŸ”¹": "",
        "â†’": "->",
        "â€“": "-",
        "â€‘": "-",
        "â€œ": '"',
        "â€": '"',
        "Itâ€™s": "It's",
        "\u00a0": " ",
    }
    for old, new in replacements.items():
        text = text.replace(old, new)
    return text.strip()


SECTION_WORDS = {
    "basics", "collections", "memory & jvm", "multithreading",
    "design patterns & solid", "java 8", "sql & database", "core spring",
    "spring aop", "spring boot", "transactions", "spring security & jwt",
    "microservices", "messaging systems", "react.js", "hooks",
    "advanced react", "system design & architecture", "coding questions",
    "topics:", "questions:-", "main topic", "subtopics", "communication skills",
    "basic concepts", "memory & keywords", "exceptions", "oop & methods",
    "core concepts", "annotations", "architecture", "communication",
    "resilience", "sql", "concepts", "project explanation",
    "failure scenarios", "validation & logic", "real issues (from feedback)",
    "scenarios", "react redux", "just redux", "working with forms",
    "rendering lists", "event handling in react", "routing with react router",
    "templating using jsx", "working with state and props",
    "it's all about components", "understanding component lifecycle",
    "immutable.js for immutable data structures", "redux crud operations with json/array",
    "redux crud with spring boot", "introduction to react",
}


def is_section(line):
    low = line.lower().strip()
    if not low:
        return False
    if low.startswith("----"):
        return True
    if low in SECTION_WORDS:
        return True
    if not line.endswith("?") and not line.lower().startswith(("write ", "explain ", "difference ", "what ", "how ", "why ", "can ", "when ", "where ", "asked ", "started ", "find ", "print ", "reverse ", "validate ", "sort ", "extract ", "draw ", "introduction")):
        words = re.findall(r"[A-Za-z0-9@]+", line)
        return 1 <= len(words) <= 7 and line[:1].isupper()
    return False


def code_block(code):
    return f"<pre><code>{escape(code.strip())}</code></pre>"


def answer_for(question):
    q = re.sub(r"^\d+[\.)]\s*", "", question.strip())
    low = q.lower()

    if low.startswith("write query for"):
        return (
            "Use these common patterns: "
            + code_block("""
-- inner join
SELECT e.name, d.name FROM employee e INNER JOIN department d ON d.id = e.dept_id;
-- left join
SELECT e.name, d.name FROM employee e LEFT JOIN department d ON d.id = e.dept_id;
-- grouping/frequency
SELECT dept_id, COUNT(*) FROM employee GROUP BY dept_id;
-- filtering
SELECT * FROM employee WHERE salary > 50000 AND dept_id = 10;
-- subquery
SELECT * FROM employee WHERE salary > (SELECT AVG(salary) FROM employee);
""")
        )

    if "access modifier" in low:
        return "Access modifiers control visibility. `public` is accessible everywhere, `protected` is accessible in the same package and subclasses, default/package-private is accessible only inside the same package, and `private` is accessible only inside the same class."
    if "oop" in low or "four pillars" in low:
        return "OOP organizes code around objects. Encapsulation hides data behind methods, inheritance reuses parent behavior, polymorphism lets the same method call behave differently, and abstraction exposes essential behavior while hiding implementation details."
    if "overloading" in low and "overriding" in low:
        return "Overloading means same method name with different parameters in the same class; it is compile-time polymorphism. Overriding means a subclass provides a new implementation of an inherited method with the same signature; it is runtime polymorphism."
    if "checked" in low and "unchecked" in low:
        return "Checked exceptions are verified at compile time and must be caught or declared, such as `IOException`. Unchecked exceptions extend `RuntimeException`, occur at runtime, and usually indicate programming errors, such as `NullPointerException`."
    if "final, finally" in low or "final finally" in low:
        return "`final` prevents reassignment, overriding, or inheritance depending on where it is used. `finally` is a block that runs after try/catch for cleanup. `finalize()` was a GC callback method and is deprecated; do not rely on it."
    if "static keyword" in low or low == "what is the static keyword?":
        return "`static` belongs to the class, not an object. Static fields are shared, static methods can be called without an instance, and static blocks run when the class is loaded."
    if "try" in low and "catch" in low and "finally" in low:
        return "The `finally` block normally runs after `try` or `catch`, even if there is a return. If `finally` also returns, it overrides the previous return, but this is bad practice because it hides errors and makes flow unclear."
    if "immutable" in low and "string" not in low:
        return "An immutable class cannot change after creation. Make the class `final`, fields `private final`, no setters, initialize through constructor, and use defensive copies for mutable fields."
    if "string immutable" in low or "why is string immutable" in low:
        return "`String` is immutable for security, thread-safety, caching, and string-pool reuse. Once created, its value cannot change; operations create new strings."
    if "comparable" in low and "comparator" in low:
        return "`Comparable` defines natural ordering inside the class using `compareTo`. `Comparator` defines external/custom ordering using `compare`, allowing multiple sort strategies."
    if "solid" in low:
        return "SOLID means Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion. These principles reduce tight coupling and make code easier to test and extend."
    if "equals" in low and "hashcode" in low:
        return "`equals()` checks logical equality. `hashCode()` returns a hash bucket value. If two objects are equal, they must have the same hash code, otherwise hash-based collections like `HashMap` break."
    if "string class" in low and ("inherit" in low or "extend" in low):
        return "No. `String` is declared `final`, so it cannot be extended. This protects immutability and security-sensitive behavior."
    if "functional interface" in low:
        return "A functional interface has exactly one abstract method and can be used with lambdas. Examples are `Runnable`, `Callable`, `Predicate`, `Function`, `Consumer`, and `Supplier`."
    if "default" in low and "static methods" in low and "interface" in low:
        return "A default interface method has a body and is inherited by implementing classes. A static interface method belongs to the interface itself and is called as `InterfaceName.method()`."
    if "default and protected" in low:
        return "Default/package-private is visible only within the same package. `protected` is visible in the same package and also in subclasses, including subclasses in different packages."
    if "supplier" in low or "consumer" in low:
        return "`Supplier<T>` takes no input and returns a value using `get()`. `Consumer<T>` takes an input and returns nothing using `accept(T)`."
    if "predicate" in low or "function, consumer" in low:
        return "`Predicate<T>` returns boolean, `Function<T,R>` transforms input to output, `Consumer<T>` performs an action without returning a value, and `Supplier<T>` provides a value."
    if "lambda" in low:
        return "A lambda is a concise implementation of a functional interface, for example `(a, b) -> a + b`. It reduces boilerplate and is heavily used with streams and callbacks."

    if "3rd largest" in low or "third" in low and "largest" in low:
        return code_block("""
List<Integer> nums = List.of(10, 40, 20, 40, 30);
Integer third = nums.stream()
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(2)
    .findFirst()
    .orElseThrow();
""")
    if "frequency" in low:
        return code_block("""
Map<Integer, Long> freq = nums.stream()
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
""")
    if "middle element" in low and "linkedlist" in low:
        return code_block("""
Node slow = head, fast = head;
while (fast != null && fast.next != null) {
    slow = slow.next;
    fast = fast.next.next;
}
return slow; // middle node
""")
    if "merge two maps" in low:
        return code_block("""
Map<String, Integer> result = new HashMap<>(map1);
map2.forEach((k, v) -> result.merge(k, v, Integer::sum));
""")
    if "merge two lists" in low:
        return code_block("""
List<Integer> merged = Stream.concat(list1.stream(), list2.stream())
    .collect(Collectors.toList());
""")
    if "digit sum" in low:
        return code_block("""
int sum = 0;
while (n != 0) {
    sum += Math.abs(n % 10);
    n /= 10;
}
""")
    if "filter" in low and "employee" in low:
        return code_block("""
List<Employee> result = employees.stream()
    .filter(e -> e.getSalary() > 50000)
    .sorted(Comparator.comparing(Employee::getName))
    .toList();
""")
    if "factorial" in low:
        return code_block("""
IntUnaryOperator factorial = n -> IntStream.rangeClosed(1, n).reduce(1, (a, b) -> a * b);
""")
    if "multiplication" in low:
        return code_block("""
BiFunction<Integer, Integer, Integer> multiply = (a, b) -> a * b;
""")
    if "map vs flatmap" in low:
        return "`map` transforms each element one-to-one. `flatMap` transforms each element into a stream and flattens nested streams, useful for lists inside lists."
    if "reduce vs collect" in low:
        return "`reduce` combines stream elements into one result, such as sum or max. `collect` accumulates elements into containers such as `List`, `Set`, or `Map`."
    if "stream api" in low or "streams" in low:
        return "Streams process collections declaratively. Common operations are `filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit`, `reduce`, `collect`, `groupingBy`, and `forEach`. Streams are lazy until a terminal operation runs."
    if "optional" in low:
        return "`Optional<T>` represents a value that may or may not exist. It avoids direct null checks using `isPresent`, `orElse`, `orElseThrow`, `map`, and `flatMap`."
    if "regex" in low and "email" in low:
        return code_block("""
String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
boolean valid = email.matches(regex);
""")
    if "starting with" in low:
        return code_block("""
list.stream()
    .filter(s -> s.startsWith("A"))
    .forEach(System.out::println);
""")
    if "second largest" in low:
        return code_block("""
Integer second = nums.stream()
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(1)
    .findFirst()
    .orElseThrow();
""")
    if "fibonacci" in low:
        return code_block("""
int a = 0, b = 1;
for (int i = 0; i < n; i++) {
    System.out.print(a + " ");
    int next = a + b;
    a = b;
    b = next;
}
""")
    if "prime" in low:
        return code_block("""
boolean prime = n > 1;
for (int i = 2; i * i <= n; i++) {
    if (n % i == 0) {
        prime = false;
        break;
    }
}
""")

    if "stack" in low and "queue" in low:
        return "A stack follows LIFO with `push`, `pop`, and `peek`. A queue follows FIFO with `offer`, `poll`, and `peek`. A linked list stores nodes connected by references and supports dynamic insertion/deletion."
    if "arraylist" in low and "linkedlist" in low:
        return "`ArrayList` uses a dynamic array and is fast for indexed access. `LinkedList` uses nodes and is better for frequent insert/delete near known nodes, but slower for random access."
    if "lifo" in low or "fifo" in low:
        return "LIFO means last in, first out, used by stack. FIFO means first in, first out, used by queue."
    if "push" in low or "pop" in low or "peek" in low:
        return "`push` adds to stack, `pop` removes top, and `peek` reads top without removing. In queues, `offer` adds, `poll` removes front, and `peek` reads front."

    if "crud api" in low or "create a rest api" in low:
        return code_block("""
@RestController
@RequestMapping("/products")
class ProductController {
  private final ProductService service;
  ProductController(ProductService service) { this.service = service; }

  @PostMapping public Product create(@RequestBody @Valid Product p) { return service.save(p); }
  @GetMapping public List<Product> all() { return service.findAll(); }
  @GetMapping("/{id}") public Product one(@PathVariable Long id) { return service.findById(id); }
  @PutMapping("/{id}") public Product update(@PathVariable Long id, @RequestBody Product p) { return service.update(id, p); }
  @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
""")
    if "dependency injection" in low or low == "what is ioc?":
        return "Dependency Injection means Spring provides required objects instead of classes creating them manually. It supports loose coupling and testing. Common types are constructor injection, setter injection, and field injection; constructor injection is preferred."
    if "@controller" in low and "@restcontroller" in low:
        return "`@Controller` returns views unless methods use `@ResponseBody`. `@RestController` combines `@Controller` and `@ResponseBody`, so methods return JSON/XML API responses."
    if "@autowired" in low or "autowiring" in low:
        return "`@Autowired` asks Spring to inject a bean by type. If multiple beans match, Spring uses `@Qualifier`, `@Primary`, or the parameter/field name to resolve ambiguity."
    if "@requestmapping" in low and "@postmapping" in low:
        return "`@RequestMapping` is general and can map any HTTP method. `@PostMapping` is a shortcut for POST requests."
    if "@qualifier" in low or "@primary" in low:
        return "`@Primary` marks the default bean when multiple beans of a type exist. `@Qualifier` selects a specific bean by name at the injection point."
    if "profile" in low and ("spring" in low or "environment" in low):
        return "Spring Profiles load environment-specific beans/properties, such as dev, test, and prod. Activate with `spring.profiles.active=dev`, environment variables, or command-line arguments."
    if "global exception" in low or "@controlleradvice" in low:
        return "`@ControllerAdvice` centralizes exception handling. Use `@ExceptionHandler` methods to return consistent error responses and status codes."
    if "custom exception" in low:
        return "Create a class extending `RuntimeException`, throw it from service logic, and handle it with `@ExceptionHandler` in a `@ControllerAdvice` class."
    if "transaction" in low or "@transactional" in low or "acid" in low:
        return "`@Transactional` starts a transaction around a method and rolls back on runtime exceptions by default. ACID means Atomicity, Consistency, Isolation, and Durability."
    if "bean lifecycle" in low:
        return "Spring creates the bean, injects dependencies, runs aware callbacks, bean post-processors, initialization methods like `@PostConstruct`, uses the bean, then calls destroy callbacks such as `@PreDestroy`."
    if "applicationcontext" in low and "beanfactory" in low:
        return "`BeanFactory` is the basic lazy bean container. `ApplicationContext` extends it with eager loading, events, i18n, AOP integration, and enterprise features."
    if "connect to database" in low or "connect to db" in low:
        return "Add JDBC/JPA dependency, configure `spring.datasource.url`, username, password, driver, and JPA properties, then create entities and repositories."
    if "jpa relationship" in low or "entity mapping" in low:
        return "Use `@Entity` for tables and relationships like `@OneToOne`, `@OneToMany`, `@ManyToOne`, and `@ManyToMany`. Usually the many side owns the foreign key using `@JoinColumn`."
    if "native query" in low or "jpql" in low:
        return "JPQL queries entity names and fields. Native queries use real SQL table/column names. In Spring Data JPA use `@Query`, and set `nativeQuery = true` for native SQL."
    if "pagination" in low:
        return "Use `Pageable` and `Page<T>` in Spring Data JPA: `repository.findAll(PageRequest.of(page, size, Sort.by(\"name\")))`."
    if "caching" in low:
        return "Caching stores frequently used data to reduce latency and database load. `@Cacheable` reads/writes cache, `@CacheEvict` removes entries, and caches can be local or distributed."
    if "jwt" in low:
        return "JWT is a signed token containing claims. After login, server issues a token; client sends it in `Authorization: Bearer <token>`; backend validates signature, expiry, and roles before allowing access."
    if "rbac" in low or "authorization" in low and "authentication" in low:
        return "Authentication verifies identity; authorization checks permissions. RBAC stores roles like ADMIN, TRAINER, USER and protects endpoints using role checks."
    if "validation annotation" in low or "bindingresult" in low or "input validation" in low:
        return "Use Bean Validation annotations like `@NotBlank`, `@Email`, `@Size`, `@Min`, and `@Valid`. `BindingResult` can inspect validation errors before processing."
    if "swagger" in low:
        return "Swagger/OpenAPI documents REST APIs. In Spring Boot, add `springdoc-openapi`, annotate controllers with `@Operation` if needed, and open `/swagger-ui.html` or `/swagger-ui/index.html`."
    if "latency" in low or "performance" in low:
        return "Improve performance with indexes, caching, pagination, connection pooling, async processing, avoiding N+1 queries, efficient DTOs, profiling, and horizontal scaling."

    if "api gateway" in low:
        return "An API Gateway is the single entry point for clients. It routes requests, applies authentication, rate limiting, CORS, logging, load balancing, and hides internal service URLs."
    if "service discovery" in low or "eureka" in low:
        return "Eureka is a service registry. Services register their name and instance URL; clients/gateway discover instances dynamically instead of hardcoding host/port."
    if "config server" in low:
        return "Spring Cloud Config Server centralizes configuration for services. Each service loads environment-specific properties from the config server at startup."
    if "circuit breaker" in low or "resilience4j" in low:
        return "A circuit breaker stops repeated calls to a failing service. Resilience4J provides circuit breakers, retries, rate limiters, bulkheads, and fallbacks."
    if "saga" in low:
        return "Saga manages distributed transactions through local transactions and compensating actions. It avoids one global database transaction across microservices."
    if "distributed tracing" in low or "trace id" in low:
        return "Distributed tracing follows one request across services using a trace ID and span IDs. Tools like Zipkin/Jaeger help find latency and failure points."
    if "rabbitmq" in low:
        return "RabbitMQ uses exchanges, queues, bindings, producers, and consumers. Producer publishes a message to an exchange; routing rules place it in queues; consumers process asynchronously."
    if "kafka" in low:
        return "Kafka is a distributed event streaming platform. Producers publish records to topics, topics are split into partitions, consumers read by offset, and consumer groups scale processing."
    if "feign" in low:
        return "Feign is a declarative HTTP client. Define an interface with mappings, annotate with `@FeignClient`, and Spring generates the REST client implementation."
    if "resttemplate" in low and "feign" in low:
        return "`RestTemplate` is an imperative HTTP client where you manually build calls. Feign is declarative and integrates better with service discovery and load balancing."
    if "synchronous" in low and "asynchronous" in low:
        return "Synchronous communication waits for the response, such as REST/Feign. Asynchronous communication sends messages/events and continues, such as RabbitMQ/Kafka."
    if "microservice" in low and ("architecture" in low or "design flow" in low or "request" in low):
        return "Typical flow: client -> API Gateway -> auth validation -> service discovery/load balancing -> target service -> database/message broker -> response. Cross-cutting concerns include logging, tracing, retries, config, and monitoring."
    if "monolith" in low:
        return "A monolith packages features in one deployable application. Microservices split features into independently deployable services with separate ownership and often separate databases."
    if "load balancer" in low:
        return "A load balancer distributes requests across instances using strategies like round-robin, least connections, or weighted routing to improve availability and throughput."

    if "react" in low and ("what is" in low or "introduction" in low):
        return "React is a JavaScript library for building component-based user interfaces. It uses JSX, state, props, hooks, and a virtual DOM to update UI efficiently."
    if "component" in low:
        return "A component is a reusable UI unit. Functional components are functions using hooks; class components use lifecycle methods; pure components avoid re-rendering when props/state do not change."
    if "props" in low and "state" in low:
        return "Props are read-only data passed from parent to child. State is mutable data owned by a component and updated with setters like `setState` or `useState`."
    if "usestate" in low:
        return code_block("""
const [count, setCount] = useState(0);
setCount(count + 1);
// or safer with previous state
setCount(prev => prev + 1);
""")
    if "useeffect" in low:
        return "`useEffect` runs side effects such as API calls, subscriptions, or DOM updates. Dependency array controls when it runs: no array means every render, empty array means once after mount."
    if "usememo" in low:
        return "`useMemo` memoizes an expensive computed value until dependencies change. It helps avoid recalculating values on every render."
    if "usecallback" in low:
        return "`useCallback` memoizes a function reference until dependencies change, useful when passing callbacks to memoized child components."
    if "useref" in low:
        return "`useRef` stores a mutable value that does not trigger re-render, and can also reference DOM elements."
    if "virtual dom" in low or "dom and virtual dom" in low:
        return "The DOM is the browser's real document tree. The virtual DOM is React's lightweight in-memory representation used to compare changes and update only necessary real DOM parts."
    if "parent" in low and "child" in low:
        return "Parent-to-child data passes through props. Child-to-parent communication happens by passing a callback prop from parent to child and calling it from the child."
    if "redux" in low:
        return "Redux stores global state in one store. Components dispatch actions, reducers create the next immutable state, and components subscribe/select state through React Redux."
    if "es6" in low:
        return "Important ES6 features include `let/const`, arrow functions, classes, template literals, destructuring, spread/rest, modules, promises, default parameters, and `Map`/`Set`."
    if "routing" in low:
        return "React Router maps URLs to components using routes and navigation links. Angular Router maps paths to components through a route configuration."
    if "two" in low and "binding" in low:
        return "Two-way binding keeps UI input and component data synchronized. In Angular, `[(ngModel)]=\"name\"` updates the model when the input changes and updates the input when the model changes."
    if "pipes" in low:
        return "Angular pipes transform displayed values, such as date, currency, uppercase, lowercase, and custom formatting."
    if "directives" in low:
        return "Structural directives change DOM layout, such as `*ngIf` and `*ngFor`. Attribute directives change behavior or style, such as `ngClass`."
    if "create react app" in low or "angular app" in low:
        return "React can be created with Vite: `npm create vite@latest app -- --template react`. Angular can be created with Angular CLI: `ng new app-name`."
    if "ui" in low and "validation" in low:
        return "UI validation uses HTML5 attributes, form state, schema validation, and error messages before submitting. Backend validation is still required for security."
    if "create product api" in low:
        return code_block("""
await fetch("/products", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(product)
});
""")
    if "product list" in low:
        return code_block("""
const [products, setProducts] = useState([]);
useEffect(() => {
  fetch("/products").then(r => r.json()).then(setProducts);
}, []);
return products.map(p => <div key={p.id}>{p.name}</div>);
""")

    if "join" in low and "sql" in low or "left join" in low:
        return "A join combines rows from tables. `INNER JOIN` returns matching rows only; `LEFT JOIN` returns all left-table rows plus matching right-table rows or NULL when no match exists."
    if "index" in low:
        return "An index is a data structure that speeds up reads/searches on columns, usually using a B-tree. It improves SELECT performance but adds storage and slows writes."
    if "constraint" in low:
        return "Constraints enforce data rules: `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `NOT NULL`, `DEFAULT`, `CHECK`, and composite constraints."
    if "normalization" in low:
        return "Normalization organizes data to reduce redundancy and update anomalies. Common forms are 1NF, 2NF, 3NF, BCNF, and higher forms."
    if "delete and truncate" in low or "delete vs truncate" in low:
        return "`DELETE` removes selected rows and can use `WHERE`; it logs row changes. `TRUNCATE` removes all rows faster, resets identity in many DBs, and usually cannot filter."
    if "where and having" in low:
        return "`WHERE` filters rows before grouping. `HAVING` filters groups after `GROUP BY`."
    if "primary key" in low:
        return "A primary key uniquely identifies each row and cannot be null."
    if "foreign key" in low:
        return "A foreign key links a child table column to a parent table primary/unique key and enforces referential integrity."
    if "sql and nosql" in low or "sql vs nosql" in low:
        return "SQL databases are relational, schema-based, and use SQL. NoSQL databases are non-relational, flexible-schema, and include document, key-value, column, and graph stores."

    if "junit" in low or "mockito" in low or "@test" in low or "@before" in low or "@mock" in low:
        return "JUnit runs unit tests with annotations like `@Test`, `@BeforeEach`, `@BeforeAll`, `@AfterEach`, and assertions. Mockito creates mocks using `@Mock`, injects them using `@InjectMocks`, and verifies interactions."
    if "mock objects" in low:
        return "Use Mockito to create fake dependencies: `when(repo.findById(1L)).thenReturn(Optional.of(entity));` then test service logic without hitting a real database."

    if "reverse a string" in low:
        return code_block("""
String reversed = new StringBuilder(input).reverse().toString();
""")
    if "missing number" in low:
        return code_block("""
int expected = n * (n + 1) / 2;
int actual = Arrays.stream(arr).sum();
int missing = expected - actual;
""")
    if "palindrome" in low:
        return code_block("""
String s = input.toLowerCase();
boolean palindrome = s.equals(new StringBuilder(s).reverse().toString());
""")
    if "two numbers" in low and "target" in low:
        return code_block("""
Set<Integer> seen = new HashSet<>();
for (int x : arr) {
    if (seen.contains(target - x)) return true;
    seen.add(x);
}
""")
    if "merge two sorted" in low:
        return "Use two pointers. Compare current elements from both lists/arrays, append the smaller one, then append remaining elements after one side ends."
    if "maximum sum" in low or "contiguous subarray" in low:
        return code_block("""
int best = arr[0], current = arr[0];
for (int i = 1; i < arr.length; i++) {
    current = Math.max(arr[i], current + arr[i]);
    best = Math.max(best, current);
}
""")
    if "anagram" in low:
        return "Normalize both strings, count character frequencies, and compare counts. Sorting both strings and comparing also works but is usually O(n log n)."
    if "remove duplicates" in low or "distinct values" in low:
        return code_block("""
List<Integer> distinct = list.stream().distinct().toList();
// or preserve insertion order:
Set<Integer> set = new LinkedHashSet<>(list);
""")
    if "first non" in low:
        return code_block("""
Map<Character, Long> counts = s.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
char first = counts.entrySet().stream()
    .filter(e -> e.getValue() == 1)
    .findFirst().orElseThrow().getKey();
""")
    if "vowels" in low:
        return "Loop through characters and check whether `aeiouAEIOU` contains the character. Count, print, or build a new string depending on the requirement."
    if "mobile" in low:
        return "Use a regex such as `^[6-9][0-9]{9}$` for Indian 10-digit mobile numbers, then still validate on the backend."
    if "alert" in low:
        return code_block("""alert("Saved successfully");""")

    if "diagram" in low or "uml" in low:
        return "Explain diagrams by purpose: class diagram shows classes/relationships, ER diagram shows database entities, sequence diagram shows call order over time, activity diagram shows workflow, and use-case diagram shows actors and system actions."
    if "library vs framework" in low:
        return "A library is code you call when needed. A framework provides structure and calls your code through inversion of control."
    if "system design" in low or "architecture" in low or "case study" in low:
        return "Answer in structure: problem statement, users, main modules, database design, APIs, request flow, security, failure handling, scaling, monitoring, and trade-offs."
    if "banking" in low:
        return "Use ACID transactions, row locking/optimistic locking, idempotency keys, audit logs, validation for negative balances, and reliable notifications."
    if "booking" in low or "seat locking" in low:
        return "Use temporary seat locks with expiry, unique constraints, transactions, and idempotent payment confirmation to prevent double booking."
    if "payment failure" in low:
        return "Keep payment state machine statuses such as CREATED, PENDING, SUCCESS, FAILED. Verify payment with provider callback/API before activating benefits."

    if "swagger vs postman" in low:
        return "Swagger/OpenAPI is API documentation/specification. Postman is an API testing client and collection runner."
    if "promise" in low or "async" in low or "await" in low:
        return "A Promise represents a future value. `async` functions return promises, and `await` pauses inside the async function until the promise resolves or rejects."
    if "undefined" in low and "null" in low:
        return "`undefined` means a variable exists but has no assigned value. `null` is an intentional empty value assigned by the programmer."
    if "html" in low or "css" in low:
        return "HTML defines page structure using elements. CSS controls presentation using selectors, layout, spacing, color, typography, and responsive rules."
    if "id vs class" in low:
        return "An ID selector `#id` targets one unique element. A class selector `.class` targets reusable groups of elements."
    if "html5" in low:
        return "HTML5 validation uses attributes like `required`, `type=email`, `min`, `max`, `pattern`, and `maxlength`. It improves UX but does not replace backend validation."
    if "nodejs" in low:
        return "Node.js is a JavaScript runtime built on Chrome V8. It runs JS outside the browser and is commonly used for servers, tools, and APIs."
    if "package.json" in low:
        return "`package.json` defines project metadata, scripts, and dependencies. A Node project can run raw JS without it, but package install/scripts/build tooling usually need it."
    if "hoisting" in low:
        return "Hoisting is JavaScript's behavior of moving declarations to scope creation. `var` is hoisted with `undefined`; `let` and `const` are hoisted but inaccessible in the temporal dead zone until declared."
    if "var, let and const" in low:
        return "`var` is function-scoped and can be redeclared. `let` is block-scoped and can be reassigned. `const` is block-scoped and cannot be reassigned."
    if "ascii value of a" in low:
        return "ASCII value of uppercase `A` is 65. Lowercase `a` is 97."
    if "ratan" in low:
        return code_block("""
String input = "ratanTata";
String output = input.replaceAll("([a-z])([A-Z])", "$1 $2");
output = output.substring(0, 1).toUpperCase() + output.substring(1);
""")
    if "array.reduce" in low or "reduce, map, filter" in low:
        return "In JavaScript, `map` transforms items, `filter` keeps matching items, and `reduce` combines items into one value."
    if "sum of square of odd" in low:
        return code_block("""
const sum = arr
  .filter(n => n % 2 !== 0)
  .map(n => n * n)
  .reduce((a, b) => a + b, 0);
""")
    if "mongodb" in low:
        return code_block("""db.users.find({ name: "Deepika" })""")
    if "lazy loading" in low:
        return "Lazy loading loads a module/component/data only when needed, reducing initial load time. Angular supports lazy routes with `loadChildren`."
    if "rxjs" in low:
        return "RxJS is a reactive library using Observables. Angular uses it for HTTP streams, events, subscriptions, and operators like `map`, `filter`, and `switchMap`."

    if "hashmap" in low and "collision" in low:
        return "A collision occurs when different keys produce the same bucket index. Java stores entries in a linked list or red-black tree after many collisions, then compares keys using `equals()`."
    if "hashmap" in low:
        return "`HashMap` stores key-value pairs. It hashes the key, finds a bucket, stores the entry, handles collisions, and retrieves using hash plus `equals()`."
    if "hashset" in low:
        return "`HashSet` internally uses a `HashMap`; set elements are stored as keys. Duplicates are rejected using `hashCode()` and `equals()`."
    if "concurrenthashmap" in low:
        return "`ConcurrentHashMap` is a thread-safe map optimized for concurrent access. It avoids locking the whole map for most operations, unlike older synchronized maps."
    if "iterator" in low and "listiterator" in low:
        return "`Iterator` moves forward and can remove elements. `ListIterator` works only with lists and can move forward/backward, add, set, and get indexes."
    if "iterator" in low:
        return "An Iterator traverses a collection without exposing internal structure. Main methods are `hasNext()`, `next()`, and `remove()`."
    if "fail-fast" in low or "fail-safe" in low:
        return "Fail-fast iterators throw `ConcurrentModificationException` when the collection changes during iteration. Fail-safe iterators work on a copy or weakly consistent view."
    if "collection hierarchy" in low or "java collections" in low:
        return "The main hierarchy starts with `Iterable`, then `Collection`, then `List`, `Set`, and `Queue`. `Map` is part of the collections framework conceptually but does not extend `Collection`."
    if "advantages" in low and "collection" in low:
        return "Collections provide reusable data structures, standard APIs, generics, algorithms, dynamic sizing, type safety, and easier searching/sorting/iteration."
    if "list, set, and map" in low or "list and set" in low:
        return "`List` allows ordered duplicates, `Set` prevents duplicates, and `Map` stores key-value pairs with unique keys."
    if "hashtable" in low:
        return "`Hashtable` is legacy and synchronized. `HashMap` is modern, not synchronized by default, allows one null key, and is generally preferred."
    if "linkedhashset" in low or "treeset" in low:
        return "`HashSet` has no guaranteed order, `LinkedHashSet` preserves insertion order, and `TreeSet` keeps sorted order."

    if "stack and heap" in low:
        return "Stack stores method frames, local variables, and references. Heap stores objects and arrays shared across threads and managed by garbage collection."
    if "jvm" in low and "jre" in low and "jdk" in low:
        return "JDK is for development and includes JRE plus tools. JRE runs Java apps and includes JVM plus libraries. JVM executes bytecode."
    if "jvm architecture" in low:
        return "JVM includes class loader, runtime data areas, execution engine, JIT compiler, garbage collector, and native method interface."
    if "platform independent" in low:
        return "Java compiles to bytecode, which runs on any JVM. That is why Java is called write once, run anywhere."
    if "garbage collection" in low:
        return "Garbage Collection automatically frees heap objects that are no longer reachable. Modern collectors use generations and different algorithms to reduce pause time."
    if "jit" in low:
        return "JIT compiles frequently executed bytecode into native machine code at runtime for better performance."
    if "classloader" in low or "class loaders" in low:
        return "ClassLoaders load `.class` files into JVM memory. Common loaders are bootstrap, platform/extension, and application class loader."
    if "thread" in low:
        return "A thread is the smallest unit of execution inside a process. Java creates threads with `Thread`, `Runnable`, executors, or virtual threads in newer Java."
    if "deadlock" in low:
        return "Deadlock happens when threads wait forever for locks held by each other. Prevent it with lock ordering, timeouts, avoiding nested locks, and reducing shared mutable state."
    if "race condition" in low:
        return "A race condition occurs when multiple threads access shared data and final result depends on timing. Use synchronization, locks, atomics, or immutable data."
    if "volatile" in low:
        return "`volatile` guarantees visibility of the latest value across threads but does not make compound operations atomic."
    if "transient" in low:
        return "`transient` marks a field to be skipped during Java serialization."
    if "reentrant lock" in low:
        return "`ReentrantLock` is an explicit lock from `java.util.concurrent.locks`. The same thread can acquire it multiple times and must unlock the same number of times."
    if "synchronized block and method" in low:
        return "A synchronized method locks the whole method on `this` or class object. A synchronized block locks only a selected block and can use a specific lock object."
    if "singleton" in low:
        return "A Singleton allows one instance. Use an enum singleton or private constructor with a static final instance. In Spring, singleton is the default bean scope."
    if "factory" in low:
        return "Factory pattern centralizes object creation and returns objects through a common interface, hiding creation logic from clients."
    if "builder" in low:
        return "Builder pattern constructs complex objects step-by-step and improves readability when many optional fields exist."
    if "observer" in low:
        return "Observer pattern lets subscribers react when a subject changes. Events/listeners in Spring are a common example."
    if "proxy pattern" in low or "proxy servers" in low:
        return "A proxy controls access to another object or server. It can add caching, security, logging, lazy loading, or remote access."
    if "abstract class and interface" in low or "abstract classes and interfaces" in low:
        return "Use an abstract class when classes share state or common implementation. Use an interface to define a capability/contract that unrelated classes can implement."

    if "hibernate" in low or "jpa" in low:
        return "JPA is the specification for ORM in Java. Hibernate is a popular implementation. Entities map Java classes to tables, and repositories/query APIs persist and fetch data."
    if "update() vs merge" in low:
        return "`update()` reattaches a detached entity and fails if another persistent instance with same id exists. `merge()` copies detached state into a managed instance and returns it."
    if "eager" in low and "lazy" in low:
        return "Eager loading fetches related data immediately. Lazy loading fetches related data only when accessed, reducing initial load but requiring an open persistence context."

    if "responseentity" in low:
        return "`ResponseEntity` represents the full HTTP response: status code, headers, and body. It gives more control than returning only an object."
    if "http status" in low:
        return "Common statuses: 200 OK, 201 Created, 204 No Content, 400 Bad Request, 401 Unauthorized, 403 Forbidden, 404 Not Found, 409 Conflict, 500 Internal Server Error."
    if "cors" in low:
        return "CORS controls which browser origins may call an API. Configure allowed origins, methods, headers, and credentials."
    if "csrf" in low:
        return "CSRF tricks a logged-in browser into sending unwanted requests. Prevent it using CSRF tokens, SameSite cookies, and avoiding cookie-based auth for stateless APIs."
    if "actuator" in low or "monitor" in low:
        return "Spring Boot Actuator exposes health, metrics, info, env, and monitoring endpoints. In production secure these endpoints and export metrics to tools like Prometheus/Grafana."
    if "securityfilterchain" in low or "security flow" in low or "secure a spring boot" in low:
        return "Security flow: request enters filter chain, authentication filter extracts credentials/token, authentication manager validates, security context stores user, authorization checks roles, then controller executes."
    if "configuration class" in low or "@configuration" in low:
        return "`@Configuration` marks a class that declares Spring beans. Methods annotated with `@Bean` create objects managed by the Spring container."
    if "component and @bean" in low:
        return "`@Component` lets Spring scan and create the class automatically. `@Bean` is used inside configuration classes to register objects manually."
    if "bean scopes" in low:
        return "Common Spring scopes are singleton, prototype, request, session, application, and websocket. Singleton is default."
    if "dispatcher servlet" in low:
        return "DispatcherServlet is Spring MVC's front controller. It receives requests, maps them to handlers, invokes controllers, and writes responses."
    if "auto configuration" in low:
        return "Spring Boot auto-configuration creates beans based on classpath dependencies, properties, and existing beans, reducing manual setup."
    if "controller -> service -> repository" in low or "api is called" in low:
        return "Request hits controller, controller validates DTO and calls service, service applies business logic/transactions, repository handles database access, response DTO returns to client."
    if "rest api" in low:
        return "REST APIs expose resources over HTTP using stateless requests, standard methods, status codes, and JSON/XML representations."
    if "put vs patch" in low:
        return "`PUT` replaces the full resource or is treated as full update. `PATCH` applies partial updates to selected fields."
    if "@requestparam" in low and "@pathvariable" in low:
        return "`@PathVariable` reads values from the URL path like `/users/{id}`. `@RequestParam` reads query parameters like `/users?id=1`."
    if "get, post, put" in low or "http methods" in low:
        return "`GET` reads, `POST` creates/submits, `PUT` replaces, `PATCH` partially updates, and `DELETE` removes."

    if "introduce yourself" in low:
        return "Use: name, education/experience, core skills, project summary, role/contribution, strengths, and what you are looking for. Keep it under one minute."
    if "explain your project" in low:
        return "Use problem -> solution -> architecture -> modules -> database -> API flow -> security -> challenges -> your contribution -> result."
    if "clarity" in low or "restructure" in low or "summarize" in low or "non-technical" in low:
        return "Answer with a structure: direct definition, simple example, technical details, and one-line summary. For non-technical people, use business outcome and avoid internal jargon."
    if "full stack or front-end" in low:
        return "A strong answer: I am interested in full-stack development because I like understanding both UI flow and backend logic, while React is one of my strongest frontend areas."

    return "Interview answer: define the concept first, mention the main types/parts if any, explain how it works in real projects, give one small example, and close with why it matters for maintainability, performance, security, or user experience."


def title_for(raw):
    line = normalize(raw)
    line = re.sub(r"^\d+[\.)]\s*", "", line)
    return line


raw_lines = SOURCE.read_text(encoding="utf-8", errors="replace").splitlines()
items = []
for raw in raw_lines:
    line = normalize(raw)
    if not line:
        continue
    if is_section(line):
        items.append(("section", title_for(line), ""))
    else:
        items.append(("question", title_for(line), answer_for(line)))

question_count = sum(1 for kind, _, _ in items if kind == "question")

sections_html = []
q_no = 0
for kind, text, answer in items:
    if kind == "section":
        sections_html.append(f'<h2>{escape(text)}</h2>')
    else:
        q_no += 1
        sections_html.append(
            f'<article class="qa"><h3><span>{q_no}</span>{escape(text)}</h3><div class="answer">{answer}</div></article>'
        )

html = f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Sprint prep</title>
  <style>
    :root {{
      --ink: #172638;
      --muted: #5d6b7a;
      --line: #dce3ea;
      --soft: #f5f7f9;
      --accent: #0f4f68;
    }}
    * {{ box-sizing: border-box; }}
    body {{
      margin: 0;
      font-family: Arial, Helvetica, sans-serif;
      color: var(--ink);
      background: #ffffff;
      line-height: 1.5;
    }}
    .page {{
      max-width: 980px;
      margin: 0 auto;
      padding: 40px 34px 70px;
    }}
    header {{
      border-bottom: 3px solid var(--accent);
      padding-bottom: 18px;
      margin-bottom: 24px;
    }}
    h1 {{
      margin: 0 0 8px;
      font-size: 34px;
      letter-spacing: 0;
    }}
    .meta {{
      color: var(--muted);
      font-size: 14px;
    }}
    h2 {{
      margin: 30px 0 12px;
      padding: 10px 14px;
      background: var(--ink);
      color: #fff;
      font-size: 18px;
      page-break-after: avoid;
    }}
    .qa {{
      border: 1px solid var(--line);
      border-radius: 8px;
      padding: 14px 16px;
      margin: 12px 0;
      page-break-inside: avoid;
      background: #fff;
    }}
    h3 {{
      display: flex;
      gap: 10px;
      align-items: flex-start;
      margin: 0 0 8px;
      font-size: 16px;
      line-height: 1.35;
    }}
    h3 span {{
      min-width: 30px;
      color: var(--accent);
      font-weight: 700;
    }}
    .answer {{
      color: #23364a;
      font-size: 14px;
    }}
    pre {{
      white-space: pre-wrap;
      background: var(--soft);
      border: 1px solid var(--line);
      border-radius: 6px;
      padding: 10px 12px;
      overflow-wrap: anywhere;
    }}
    code {{
      font-family: Consolas, "Courier New", monospace;
      font-size: 13px;
    }}
    @media print {{
      body {{ background: #fff; }}
      .page {{ max-width: none; padding: 16mm; }}
      h2 {{ break-after: avoid; }}
      .qa {{ break-inside: avoid; }}
    }}
  </style>
</head>
<body>
  <main class="page">
    <header>
      <h1>Sprint prep</h1>
      <div class="meta">Printable interview preparation guide. Questions preserved in source order. Total answered questions: {question_count}.</div>
    </header>
    {''.join(sections_html)}
  </main>
</body>
</html>
"""

OUTPUT.write_text(html, encoding="utf-8")
print(f"Wrote {OUTPUT}")
print(f"Answered questions: {question_count}")
