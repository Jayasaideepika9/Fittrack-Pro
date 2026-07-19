const fs = require("fs");
const path = require("path");

const root = path.resolve(__dirname, "..");
const generatedDate = new Date().toISOString().slice(0, 10);

const flowPath = path.join(root, "FitTrack-Pro-Project-Flow-Guide.html");
const githubPath = path.join(root, "GITHUB_UPLOAD_DOWNLOAD_SETUP_GUIDE.html");
const reportPath = path.join(root, "database", "fittrack_pro_database_contents_report.html");
const checklistPath = path.join(root, "CASE_STUDY_CHECKLIST.md");

function esc(value) {
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function html(title, subtitle, body) {
  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${esc(title)}</title>
  <style>
    body { margin: 0; background: #f4f7fb; color: #17212b; font-family: Arial, Helvetica, sans-serif; line-height: 1.58; }
    .page { max-width: 1050px; margin: 0 auto; padding: 42px 34px 64px; background: #fff; min-height: 100vh; box-shadow: 0 18px 50px rgba(23,33,43,.08); }
    h1 { margin: 0 0 8px; color: #0f5f58; font-size: 34px; }
    .subtitle { margin: 0 0 28px; color: #586674; }
    h2 { margin: 32px 0 12px; padding-bottom: 7px; border-bottom: 2px solid #dbe6ef; color: #1d405f; font-size: 22px; }
    h3 { margin: 22px 0 8px; color: #23516f; font-size: 18px; }
    ul, ol { padding-left: 24px; } li { margin: 6px 0; }
    code { background: #eef4f8; color: #12384f; padding: 2px 6px; border-radius: 4px; font-family: Consolas, Monaco, monospace; font-size: .95em; }
    pre { background: #101820; color: #f7fafc; padding: 16px; border-radius: 8px; overflow-x: auto; font-family: Consolas, Monaco, monospace; font-size: 14px; }
    table { width: 100%; border-collapse: collapse; margin: 16px 0; font-size: 14px; }
    th, td { border: 1px solid #d8e3ef; padding: 10px; text-align: left; vertical-align: top; }
    th { background: #eaf3fb; color: #15395d; }
    .note { border-left: 5px solid #0f766e; background: #eefaf7; padding: 12px 16px; margin: 16px 0; border-radius: 6px; }
    .warn { border-left: 5px solid #b45309; background: #fff7ed; padding: 12px 16px; margin: 16px 0; border-radius: 6px; }
    @media print { body { background: #fff; } .page { box-shadow: none; max-width: none; padding: 18mm 14mm; } h2, h3, table, pre, .note, .warn { page-break-inside: avoid; } }
  </style>
</head>
<body>
  <main class="page">
    <h1>${esc(title)}</h1>
    <p class="subtitle">${esc(subtitle)} Generated ${generatedDate}.</p>
    ${body}
  </main>
</body>
</html>`;
}

const services = [
  ["1", "service-registry", "com.fittrackpro.registry.ServiceRegistryApplication", "8761", "Start first. Eureka dashboard."],
  ["2", "api-gateway", "com.fittrackpro.gateway.ApiGatewayApplication", "8080", "Routes frontend/API traffic and validates JWT."],
  ["3", "auth-service", "com.fittrackpro.auth.AuthServiceApplication", "dynamic in Eureka", "Login, signup, gyms, trainers, memberships, payments."],
  ["4", "user-service", "com.fittrackpro.user.UserServiceApplication", "8082", "Profiles and BMI inputs."],
  ["5", "workout-service", "com.fittrackpro.workout.WorkoutServiceApplication", "8083", "Workout plans, completion, workout catalog."],
  ["6", "diet-service", "com.fittrackpro.diet.DietServiceApplication", "8084", "Diet plans, logs, food catalog."],
  ["7", "progress-service", "com.fittrackpro.progress.ProgressServiceApplication", "8086", "Daily and weekly progress analytics/charts data."],
  ["8", "notification-service", "com.fittrackpro.notification.NotificationServiceApplication", "8087", "Notifications and email support."],
];

function serviceTable() {
  return `<table><thead><tr><th>Order</th><th>Project</th><th>Main class</th><th>Port</th><th>Why run here</th></tr></thead><tbody>${services
    .map((row) => `<tr>${row.map((cell, index) => `<td>${index === 1 || index === 2 ? `<code>${esc(cell)}</code>` : esc(cell)}</td>`).join("")}</tr>`)
    .join("")}</tbody></table>`;
}

const flowGuide = html("FitTrack Pro Project Start And Website Flow Guide", "How to start every service, open Eureka, run frontend, open Swagger, and use the three website roles.", `
<section>
  <h2>1. Before Running</h2>
  <ol>
    <li>Start MySQL locally.</li>
    <li>Import the current SQL setup file if this is a fresh laptop.</li>
  </ol>
  <pre>cd "C:\\Fittrack Pro"
mysql -uroot -proot &lt; database\\fittrack_pro_office_laptop_setup.sql</pre>
  <div class="note">The frontend is login-first. When you open the UI, login/signup appears first. Dashboard appears only after authentication.</div>
</section>

<section>
  <h2>2. Run Backend Services In Eclipse</h2>
  <p>In Eclipse, open each main class and choose <code>Run As -&gt; Java Application</code> in this exact order.</p>
  ${serviceTable()}
  <div class="note">The old activity-service module was removed from this local working application. Use workout-service, diet-service, progress-service, and user-service for the current dashboard flow.</div>
</section>

<section>
  <h2>3. Open Backend URLs After Services Start</h2>
  <ul>
    <li>Eureka dashboard: <code>http://localhost:8761</code></li>
    <li>Gateway base URL: <code>http://localhost:8080</code></li>
    <li>Gateway OpenAPI overview: <code>http://localhost:8080/openapi/fittrack-pro</code></li>
    <li>Swagger UI: <code>http://localhost:8080/swagger-ui.html</code></li>
  </ul>
  <p>In Eureka, confirm <code>API-GATEWAY</code>, <code>AUTH-SERVICE</code>, <code>USER-SERVICE</code>, <code>WORKOUT-SERVICE</code>, <code>DIET-SERVICE</code>, <code>PROGRESS-SERVICE</code>, and <code>NOTIFICATION-SERVICE</code> are visible.</p>
</section>

<section>
  <h2>4. Run Frontend From Command Prompt Or PowerShell</h2>
  <pre>cd "C:\\Fittrack Pro\\frontend"
npm install
npm run dev</pre>
  <p>Open frontend URL:</p>
  <ul>
    <li><code>http://localhost:5173</code></li>
    <li>or <code>http://127.0.0.1:5173</code></li>
  </ul>
</section>

<section>
  <h2>5. Website Flow For User</h2>
  <ol>
    <li>User opens frontend and sees login/signup.</li>
    <li>User registers as personal user or gym member.</li>
    <li>Gym member selects gym, trainer, and membership plan.</li>
    <li>Payment/membership activation runs through the local Rs.1 UPI QR demo flow for this PC/laptop.</li>
    <li>User reaches dashboard and uses profile, BMI, membership, workouts, diet, notifications, chatbot, and progress dashboard.</li>
    <li>Progress charts use workout, diet, calories, protein, BMI, and completion analytics.</li>
  </ol>
</section>

<section>
  <h2>6. Local UPI Demo Payment Flow</h2>
  <ol>
    <li>User chooses <code>Join under a trainer</code>, selects gym, trainer, and membership plan.</li>
    <li>Every membership plan is charged as a Rs.1 demo payment.</li>
    <li>The frontend calls <code>/auth/payments/razorpay/order</code>; this route now returns a local UPI demo order, payee, QR asset, and Rs.1 UPI URI.</li>
    <li>The user scans the local admin UPI QR or opens the Rs.1 UPI URI and pays <code>e.jayasaideepika@oksbi</code>.</li>
    <li>The user enters the UPI transaction/reference id in the app.</li>
    <li>The frontend calls <code>/auth/payments/razorpay/verify</code>; backend stores payment success and activates membership locally.</li>
    <li>After success, the user reaches the home dashboard. Without confirmation, the dashboard is not opened.</li>
  </ol>
  <div class="note">This is a local demo flow for your PC/laptop. Real bank settlement verification would need a payment provider webhook/API.</div>
</section>

<section>
  <h2>7. Website Flow For Trainer</h2>
  <ol>
    <li>Trainer logs in or signs up as trainer.</li>
    <li>Trainer account contains gym, specialization, experience years, and rating.</li>
    <li>Trainer dashboard shows linked members.</li>
    <li>Trainer assigns workouts and diet using database-backed catalogs.</li>
    <li>Trainer switches selected member and views that member's progress/dashboard context.</li>
  </ol>
</section>

<section>
  <h2>8. Website Flow For Admin</h2>
  <ol>
    <li>Admin logs in.</li>
    <li>Admin manages users and trainers.</li>
    <li>Admin manages gyms.</li>
    <li>Admin creates, updates, enables, disables, or deletes membership plans.</li>
  </ol>
  <p>Seeded admin login after SQL import:</p>
  <pre>Email: admin@fittrackpro.com
Password: admin123</pre>
</section>
`);

const githubGuide = html("FitTrack Pro GitHub Upload, Update, Download, And Office Laptop SQL Setup Guide", "How to push/update the project on GitHub and recreate it on an office laptop.", `
<section>
  <h2>1. Upload New Project To GitHub First Time</h2>
  <pre>cd "C:\\Fittrack Pro"
git init
git add .
git commit -m "FitTrack Pro complete project"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/fittrack-pro.git
git push -u origin main</pre>
  <div class="warn">Do not upload <code>target</code>, <code>frontend/node_modules</code>, <code>frontend/dist</code>, <code>.metadata</code>, or temporary Chrome/profile folders.</div>
</section>

<section>
  <h2>2. Update Existing GitHub Project After Changes</h2>
  <pre>cd "C:\\Fittrack Pro"
git status
git add .
git commit -m "Update FitTrack Pro guides and latest features"
git push</pre>
  <p>If Git says no remote exists, add it once:</p>
  <pre>git remote add origin https://github.com/YOUR_USERNAME/fittrack-pro.git
git push -u origin main</pre>
</section>

<section>
  <h2>3. Download Project On Office Laptop</h2>
  <h3>Using Git Clone</h3>
  <pre>cd C:\\
git clone https://github.com/YOUR_USERNAME/fittrack-pro.git "Fittrack Pro"</pre>
  <h3>Using Download ZIP</h3>
  <ol>
    <li>Open the GitHub repository.</li>
    <li>Click <code>Code</code>.</li>
    <li>Click <code>Download ZIP</code>.</li>
    <li>Extract to <code>C:\\Fittrack Pro</code>.</li>
  </ol>
</section>

<section>
  <h2>4. Install Required Software On Office Laptop</h2>
  <table><thead><tr><th>Software</th><th>Check command</th><th>Why needed</th></tr></thead><tbody>
    <tr><td>Java 21</td><td><code>java -version</code></td><td>Runs Spring Boot services.</td></tr>
    <tr><td>Eclipse Enterprise Java</td><td>Maven import screen</td><td>Run services as Java applications.</td></tr>
    <tr><td>MySQL Server</td><td><code>mysql --version</code></td><td>Stores project schemas/data.</td></tr>
    <tr><td>Node.js/npm</td><td><code>node -v</code>, <code>npm -v</code></td><td>Runs React frontend.</td></tr>
    <tr><td>Git</td><td><code>git --version</code></td><td>Clones/pulls project.</td></tr>
  </tbody></table>
</section>

<section>
  <h2>5. Create Databases And Data On Office Laptop</h2>
  <p>Use this current SQL file:</p>
  <pre>cd "C:\\Fittrack Pro"
mysql -uroot -proot &lt; database\\fittrack_pro_office_laptop_setup.sql</pre>
  <p>If your MySQL password is different:</p>
  <pre>mysql -uroot -pYOUR_PASSWORD &lt; database\\fittrack_pro_office_laptop_setup.sql</pre>
  <p>This creates <code>auth_db</code>, <code>user_db</code>, <code>workout_db</code>, <code>diet_db</code>, <code>progress_db</code>, and <code>notification_db</code>, including membership plans, gyms, admin/trainer seed data, 100 workout rows, and 100 food rows.</p>
</section>

<section>
  <h2>6. Verify Database Import</h2>
  <pre>mysql -uroot -proot -e "SHOW DATABASES LIKE '%_db'; SELECT COUNT(*) AS foods FROM diet_db.food_catalog_items; SELECT COUNT(*) AS workouts FROM workout_db.workout_catalog_items; SELECT COUNT(*) AS plans FROM auth_db.membership_plans;"</pre>
</section>

<section>
  <h2>7. Import And Run In Eclipse</h2>
  <ol>
    <li>Open Eclipse.</li>
    <li>Choose <code>File -&gt; Import -&gt; Maven -&gt; Existing Maven Projects</code>.</li>
    <li>Select <code>C:\\Fittrack Pro</code>.</li>
    <li>Select parent project and all service modules.</li>
    <li>Run services in the order shown in <code>FitTrack-Pro-Project-Flow-Guide.html</code>.</li>
  </ol>
</section>
`);

const report = html("FitTrack Pro Database Contents Report", "Current office laptop SQL file summary.", `
<section>
  <h2>Current SQL File</h2>
  <p>Use <code>database/fittrack_pro_office_laptop_setup.sql</code> for fresh setup after downloading from GitHub.</p>
</section>
<section>
  <h2>Schemas And Data</h2>
  <table><thead><tr><th>Schema</th><th>Main data</th></tr></thead><tbody>
    <tr><td><code>auth_db</code></td><td>users, gyms, membership plans, memberships, payment records</td></tr>
    <tr><td><code>user_db</code></td><td>user profiles</td></tr>
    <tr><td><code>workout_db</code></td><td>workout plans and 100 workout catalog items</td></tr>
    <tr><td><code>diet_db</code></td><td>diet plans/logs and 100 food catalog items</td></tr>
    <tr><td><code>progress_db</code></td><td>progress records</td></tr>
    <tr><td><code>notification_db</code></td><td>notifications</td></tr>
  </tbody></table>
</section>
`);

const checklist = `# FitTrack Pro Case Study Checklist

Updated ${generatedDate}.

## Completed

- Login/signup screen opens first.
- Dashboard opens only after authentication.
- User, Trainer, and Admin role flows are documented.
- Progress dashboard charts are documented for user and trainer/member context.
- Workout and diet UI/database catalogs use the master seed data.
- Membership/payment flow is documented.
- Office laptop SQL file is documented: \`database/fittrack_pro_office_laptop_setup.sql\`.
- Startup guide is documented in \`FitTrack-Pro-Project-Flow-Guide.html\`.
- GitHub upload/update/download and office SQL setup guide is documented in \`GITHUB_UPLOAD_DOWNLOAD_SETUP_GUIDE.html\`.
- Full source-code flow PDF is documented in \`FitTrack-Pro-Project-Code-Flow-Guide.pdf\`.
`;

fs.writeFileSync(flowPath, flowGuide, "utf8");
fs.writeFileSync(githubPath, githubGuide, "utf8");
fs.writeFileSync(reportPath, report, "utf8");
fs.writeFileSync(checklistPath, checklist, "utf8");

console.log(`Wrote ${flowPath}`);
console.log(`Wrote ${githubPath}`);
console.log(`Wrote ${reportPath}`);
console.log(`Wrote ${checklistPath}`);
