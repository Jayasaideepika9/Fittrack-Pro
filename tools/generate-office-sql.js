const fs = require("fs");
const path = require("path");

const source = "C:/Users/ejaya/Downloads/FitTrack_Master_Seed.sql";
const target = path.join(__dirname, "..", "database", "fittrack_pro_office_laptop_setup.sql");
const text = fs.readFileSync(source, "utf8");

function rowsFor(table) {
  const regex = new RegExp(`INSERT INTO ${table} VALUES \\((.*?)\\);`, "g");
  return [...text.matchAll(regex)].map((match) => splitSqlValues(match[1]));
}

function splitSqlValues(row) {
  const values = [];
  let current = "";
  let quoted = false;
  for (let index = 0; index < row.length; index += 1) {
    const char = row[index];
    if (char === "'" && row[index - 1] !== "\\") {
      quoted = !quoted;
    }
    if (char === "," && !quoted) {
      values.push(current.trim());
      current = "";
    } else {
      current += char;
    }
  }
  values.push(current.trim());
  return values;
}

function q(value) {
  if (value === undefined || value === null || value === "NULL") {
    return "NULL";
  }
  if (String(value).startsWith("'") && String(value).endsWith("'")) {
    return value;
  }
  return `'${String(value).replace(/'/g, "''")}'`;
}

const foodRows = rowsFor("food_master").map((v) => {
  const [id, foodName, category, servingSize, calories, protein, carbs, fat, fiber] = v;
  const servingUnit = /ml/i.test(servingSize) ? "'ml'" : /large|piece|slice|medium/i.test(servingSize) ? servingSize : "'g'";
  return `(${id},${foodName},${calories},${protein},${q("Enter quantity based on serving size")},${servingUnit},${servingSize},${q("")},${category},${carbs},${fat},${fiber})`;
});

const exerciseRows = rowsFor("exercise_master").map((v) => {
  const [id, name, muscle, equipment, difficulty, sets, reps, duration, calories, description] = v;
  return `(${id},${name},${muscle},${muscle},${calories},${difficulty},${equipment},${sets},${reps},${duration},${description})`;
});

const sql = `-- FitTrack Pro office laptop database setup
-- Generated from project schema plus FitTrack_Master_Seed.sql.
-- Import with: mysql -uroot -proot < database\\fittrack_pro_office_laptop_setup.sql

SET FOREIGN_KEY_CHECKS=0;

DROP DATABASE IF EXISTS auth_db;
CREATE DATABASE auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE auth_db;

CREATE TABLE gyms (
  gym_code varchar(255) NOT NULL PRIMARY KEY,
  gym_name varchar(255) NOT NULL,
  address varchar(255),
  contact varchar(255),
  description varchar(255),
  facilities varchar(255),
  active bit(1) DEFAULT b'1'
);
INSERT INTO gyms (gym_code,gym_name,address,contact,description,facilities,active) VALUES
('IP101','Iron Pulse Fitness','Main Road, Hyderabad','9000000101','Strength and conditioning gym','Weights, Cardio, Functional Training',b'1'),
('TS102','Titan Strength Club','Fitness Street, Hyderabad','9000000102','Premium strength club','Powerlifting, Cardio, Locker Rooms',b'1'),
('FZ103','FlexZone Gym','City Center, Hyderabad','9000000103','Flexible training space','Cross Training, Yoga, Cardio',b'1'),
('EM104','Elite Muscle Factory','Banjara Hills, Hyderabad','9000000104','Bodybuilding and personal training gym','Bodybuilding, Cardio, Personal Training',b'1'),
('BM105','Beast Mode Fitness','Kondapur, Hyderabad','9000000105','HIIT and strength training gym','HIIT, Strength, Functional Training',b'1'),
('PC106','PowerCore Gym','Madhapur, Hyderabad','9000000106','Trainer-led fitness center','Strength, Diet Coaching, Cardio',b'1'),
('UF107','UrbanFit Studio','Gachibowli, Hyderabad','9000000107','Group fitness studio','Yoga, Cardio, Group Classes',b'1'),
('AS108','Alpha Strength Arena','Hitech City, Hyderabad','9000000108','Strength training arena','Strength, Olympic Lifting, Cardio',b'1'),
('ZH109','Zenith Fitness Hub','Kukatpally, Hyderabad','9000000109','Full-service fitness hub','Cardio, Machines, Personal Training',b'1'),
('SI110','Spartan Iron Club','Secunderabad, Hyderabad','9000000110','Powerlifting and conditioning club','Powerlifting, Strength, Conditioning',b'1');

CREATE TABLE users (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  email varchar(255) NOT NULL UNIQUE,
  name varchar(255),
  password varchar(255) NOT NULL,
  role varchar(20) NOT NULL,
  password_reset_code_hash varchar(255),
  password_reset_expires_at datetime(6),
  trainer_code varchar(255) UNIQUE,
  gym_code varchar(255),
  gym_name varchar(255),
  experience_years int,
  specialization varchar(255),
  rating double,
  trainer_approved bit(1) DEFAULT b'1',
  assigned_trainer_id bigint,
  assigned_trainer_name varchar(255),
  assigned_trainer_code varchar(255)
);
INSERT INTO users (id,email,name,password,role,trainer_code,gym_code,gym_name,experience_years,specialization,rating) VALUES
(1,'admin@fittrackpro.com','FitTrack Admin','$2a$10$tFSutf0YHQJ8C4TSNBdYMeRc9SEifLokiuq1.h7cKYy3dGlftmZPu','ADMIN',NULL,NULL,NULL,NULL,NULL,NULL),
(2,'trainer@fittrackpro.com','Trainer One','$2a$10$rx1E3omu6tBs2zFJANT2GOTsLXWczp55lzhscwURTCIhtO6jzv5AC','TRAINER','FTP-TR-0002','PC106','PowerCore Gym',7,'Strength Training',4.7);

CREATE TABLE membership_plans (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name varchar(255) NOT NULL UNIQUE,
  amount int NOT NULL,
  duration_months int NOT NULL,
  active bit(1) DEFAULT b'1'
);
INSERT INTO membership_plans (id,name,amount,duration_months,active) VALUES
(1,'Basic',1,1,b'1'),
(2,'Standard',1,3,b'1'),
(3,'Premium',1,6,b'1'),
(4,'Elite',1,12,b'1');

CREATE TABLE user_memberships (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id bigint,
  gym_code varchar(255),
  gym_name varchar(255),
  trainer_id bigint,
  trainer_name varchar(255),
  membership_plan_id bigint,
  membership_plan_name varchar(255),
  start_date date,
  expiry_date date,
  status varchar(255)
);

CREATE TABLE payments (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id bigint,
  order_id varchar(255),
  payment_id varchar(255),
  signature varchar(255),
  amount int,
  membership_plan_id bigint,
  payment_date datetime(6),
  expiry_date date,
  status varchar(255)
);

DROP DATABASE IF EXISTS user_db;
CREATE DATABASE user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE user_db;
CREATE TABLE user_profiles (
  id bigint NOT NULL PRIMARY KEY,
  age int,
  email varchar(255),
  fitness_goal varchar(255),
  height double,
  name varchar(255),
  weight double,
  assigned_trainer_code varchar(255),
  assigned_trainer_id bigint,
  assigned_trainer_name varchar(255),
  personal_use bit(1),
  gym_name varchar(255),
  gym_code varchar(255)
);

DROP DATABASE IF EXISTS workout_db;
CREATE DATABASE workout_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE workout_db;
CREATE TABLE workout_catalog_items (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  workout_name varchar(255) NOT NULL UNIQUE,
  category varchar(255),
  main_muscle_target varchar(255),
  estimated_calories_burned int,
  difficulty varchar(255),
  equipment_needed varchar(255),
  default_sets int,
  default_reps varchar(255),
  duration_minutes int,
  description varchar(255)
);
INSERT INTO workout_catalog_items (id,workout_name,category,main_muscle_target,estimated_calories_burned,difficulty,equipment_needed,default_sets,default_reps,duration_minutes,description) VALUES
${exerciseRows.join(",\n")};
CREATE TABLE workout_plans (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  description varchar(255),
  difficulty varchar(255),
  duration int,
  trainer_id bigint,
  user_id bigint,
  workout_name varchar(255),
  assigned_date date,
  category varchar(255),
  equipment_needed varchar(255),
  estimated_calories_burned int,
  main_muscle_target varchar(255)
);
CREATE TABLE workout_completions (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  completed bit(1),
  date date,
  user_id bigint,
  workout_id bigint
);

DROP DATABASE IF EXISTS diet_db;
CREATE DATABASE diet_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE diet_db;
CREATE TABLE food_catalog_items (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  food_name varchar(255) NOT NULL UNIQUE,
  calories_per_unit double,
  protein_per_unit double,
  quantity_hint varchar(255),
  serving_unit varchar(255),
  quantity_reference varchar(255),
  aliases varchar(255),
  category varchar(255),
  carbs_per_unit double,
  fat_per_unit double,
  fiber_per_unit double
);
INSERT INTO food_catalog_items (id,food_name,calories_per_unit,protein_per_unit,quantity_hint,serving_unit,quantity_reference,aliases,category,carbs_per_unit,fat_per_unit,fiber_per_unit) VALUES
${foodRows.join(",\n")};
CREATE TABLE diet_logs (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  calories_per_unit double,
  date date,
  food_name varchar(255),
  quantity double,
  total_calories double,
  user_id bigint,
  protein_per_unit double,
  total_protein double
);
CREATE TABLE diet_plans (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  description varchar(255),
  plan_name varchar(255),
  target_calories double,
  trainer_id bigint,
  user_id bigint,
  assigned_date date
);
CREATE TABLE diet_plan_completions (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  completed bit(1),
  date date,
  diet_plan_id bigint,
  user_id bigint
);

DROP DATABASE IF EXISTS progress_db;
CREATE DATABASE progress_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE progress_db;
CREATE TABLE analytics_snapshots (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  generated_at datetime(6),
  requested_date date,
  user_id bigint,
  view_type varchar(255)
);

DROP DATABASE IF EXISTS notification_db;
CREATE DATABASE notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE notification_db;
CREATE TABLE notifications (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  created_at datetime(6),
  message varchar(255),
  is_read bit(1),
  title varchar(255),
  type varchar(255),
  user_id bigint
);
CREATE TABLE support_queries (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  created_at datetime(6),
  email varchar(255),
  message varchar(2000),
  name varchar(255),
  resolved_at datetime(6),
  status varchar(255),
  subject varchar(255)
);

SET FOREIGN_KEY_CHECKS=1;
`;

fs.writeFileSync(target, sql, "utf8");
console.log(`Generated ${target} with ${foodRows.length} foods and ${exerciseRows.length} exercises.`);
