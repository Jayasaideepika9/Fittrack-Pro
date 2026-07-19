-- FitTrack Pro office laptop database setup
-- Generated from project schema plus FitTrack_Master_Seed.sql.
-- Import with: mysql -uroot -proot < database\fittrack_pro_office_laptop_setup.sql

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
(1,'Chest Exercise 1','Chest','Chest',30,'Beginner','Bodyweight',3,'10-12',5,'Standard chest exercise.'),
(2,'Back Exercise 2','Back','Back',32,'Intermediate','Dumbbell',3,'12-15',6,'Standard back exercise.'),
(3,'Legs Exercise 3','Legs','Legs',34,'Advanced','Barbell',3,'8-10',7,'Standard legs exercise.'),
(4,'Shoulders Exercise 4','Shoulders','Shoulders',36,'Beginner','Machine',3,'10-12',8,'Standard shoulders exercise.'),
(5,'Arms Exercise 5','Arms','Arms',38,'Intermediate','Cable',3,'12-15',9,'Standard arms exercise.'),
(6,'Core Exercise 6','Core','Core',40,'Advanced','Bodyweight',3,'8-10',10,'Standard core exercise.'),
(7,'Cardio Exercise 7','Cardio','Cardio',42,'Beginner','Dumbbell',3,'10-12',11,'Standard cardio exercise.'),
(8,'Chest Exercise 8','Chest','Chest',44,'Intermediate','Barbell',3,'12-15',12,'Standard chest exercise.'),
(9,'Back Exercise 9','Back','Back',46,'Advanced','Machine',3,'8-10',13,'Standard back exercise.'),
(10,'Legs Exercise 10','Legs','Legs',48,'Beginner','Cable',3,'10-12',14,'Standard legs exercise.'),
(11,'Shoulders Exercise 11','Shoulders','Shoulders',50,'Intermediate','Bodyweight',3,'12-15',15,'Standard shoulders exercise.'),
(12,'Arms Exercise 12','Arms','Arms',52,'Advanced','Dumbbell',3,'8-10',16,'Standard arms exercise.'),
(13,'Core Exercise 13','Core','Core',54,'Beginner','Barbell',3,'10-12',17,'Standard core exercise.'),
(14,'Cardio Exercise 14','Cardio','Cardio',56,'Intermediate','Machine',3,'12-15',18,'Standard cardio exercise.'),
(15,'Chest Exercise 15','Chest','Chest',58,'Advanced','Cable',3,'8-10',19,'Standard chest exercise.'),
(16,'Back Exercise 16','Back','Back',60,'Beginner','Bodyweight',3,'10-12',20,'Standard back exercise.'),
(17,'Legs Exercise 17','Legs','Legs',62,'Intermediate','Dumbbell',3,'12-15',21,'Standard legs exercise.'),
(18,'Shoulders Exercise 18','Shoulders','Shoulders',64,'Advanced','Barbell',3,'8-10',22,'Standard shoulders exercise.'),
(19,'Arms Exercise 19','Arms','Arms',66,'Beginner','Machine',3,'10-12',23,'Standard arms exercise.'),
(20,'Core Exercise 20','Core','Core',68,'Intermediate','Cable',3,'12-15',24,'Standard core exercise.'),
(21,'Cardio Exercise 21','Cardio','Cardio',70,'Advanced','Bodyweight',3,'8-10',25,'Standard cardio exercise.'),
(22,'Chest Exercise 22','Chest','Chest',72,'Beginner','Dumbbell',3,'10-12',26,'Standard chest exercise.'),
(23,'Back Exercise 23','Back','Back',74,'Intermediate','Barbell',3,'12-15',27,'Standard back exercise.'),
(24,'Legs Exercise 24','Legs','Legs',76,'Advanced','Machine',3,'8-10',28,'Standard legs exercise.'),
(25,'Shoulders Exercise 25','Shoulders','Shoulders',78,'Beginner','Cable',3,'10-12',29,'Standard shoulders exercise.'),
(26,'Arms Exercise 26','Arms','Arms',80,'Intermediate','Bodyweight',3,'12-15',30,'Standard arms exercise.'),
(27,'Core Exercise 27','Core','Core',82,'Advanced','Dumbbell',3,'8-10',5,'Standard core exercise.'),
(28,'Cardio Exercise 28','Cardio','Cardio',84,'Beginner','Barbell',3,'10-12',6,'Standard cardio exercise.'),
(29,'Chest Exercise 29','Chest','Chest',86,'Intermediate','Machine',3,'12-15',7,'Standard chest exercise.'),
(30,'Back Exercise 30','Back','Back',88,'Advanced','Cable',3,'8-10',8,'Standard back exercise.'),
(31,'Legs Exercise 31','Legs','Legs',90,'Beginner','Bodyweight',3,'10-12',9,'Standard legs exercise.'),
(32,'Shoulders Exercise 32','Shoulders','Shoulders',92,'Intermediate','Dumbbell',3,'12-15',10,'Standard shoulders exercise.'),
(33,'Arms Exercise 33','Arms','Arms',94,'Advanced','Barbell',3,'8-10',11,'Standard arms exercise.'),
(34,'Core Exercise 34','Core','Core',96,'Beginner','Machine',3,'10-12',12,'Standard core exercise.'),
(35,'Cardio Exercise 35','Cardio','Cardio',98,'Intermediate','Cable',3,'12-15',13,'Standard cardio exercise.'),
(36,'Chest Exercise 36','Chest','Chest',100,'Advanced','Bodyweight',3,'8-10',14,'Standard chest exercise.'),
(37,'Back Exercise 37','Back','Back',102,'Beginner','Dumbbell',3,'10-12',15,'Standard back exercise.'),
(38,'Legs Exercise 38','Legs','Legs',104,'Intermediate','Barbell',3,'12-15',16,'Standard legs exercise.'),
(39,'Shoulders Exercise 39','Shoulders','Shoulders',106,'Advanced','Machine',3,'8-10',17,'Standard shoulders exercise.'),
(40,'Arms Exercise 40','Arms','Arms',108,'Beginner','Cable',3,'10-12',18,'Standard arms exercise.'),
(41,'Core Exercise 41','Core','Core',110,'Intermediate','Bodyweight',3,'12-15',19,'Standard core exercise.'),
(42,'Cardio Exercise 42','Cardio','Cardio',112,'Advanced','Dumbbell',3,'8-10',20,'Standard cardio exercise.'),
(43,'Chest Exercise 43','Chest','Chest',114,'Beginner','Barbell',3,'10-12',21,'Standard chest exercise.'),
(44,'Back Exercise 44','Back','Back',116,'Intermediate','Machine',3,'12-15',22,'Standard back exercise.'),
(45,'Legs Exercise 45','Legs','Legs',118,'Advanced','Cable',3,'8-10',23,'Standard legs exercise.'),
(46,'Shoulders Exercise 46','Shoulders','Shoulders',120,'Beginner','Bodyweight',3,'10-12',24,'Standard shoulders exercise.'),
(47,'Arms Exercise 47','Arms','Arms',122,'Intermediate','Dumbbell',3,'12-15',25,'Standard arms exercise.'),
(48,'Core Exercise 48','Core','Core',124,'Advanced','Barbell',3,'8-10',26,'Standard core exercise.'),
(49,'Cardio Exercise 49','Cardio','Cardio',126,'Beginner','Machine',3,'10-12',27,'Standard cardio exercise.'),
(50,'Chest Exercise 50','Chest','Chest',128,'Intermediate','Cable',3,'12-15',28,'Standard chest exercise.'),
(51,'Back Exercise 51','Back','Back',130,'Advanced','Bodyweight',3,'8-10',29,'Standard back exercise.'),
(52,'Legs Exercise 52','Legs','Legs',132,'Beginner','Dumbbell',3,'10-12',30,'Standard legs exercise.'),
(53,'Shoulders Exercise 53','Shoulders','Shoulders',134,'Intermediate','Barbell',3,'12-15',5,'Standard shoulders exercise.'),
(54,'Arms Exercise 54','Arms','Arms',136,'Advanced','Machine',3,'8-10',6,'Standard arms exercise.'),
(55,'Core Exercise 55','Core','Core',138,'Beginner','Cable',3,'10-12',7,'Standard core exercise.'),
(56,'Cardio Exercise 56','Cardio','Cardio',140,'Intermediate','Bodyweight',3,'12-15',8,'Standard cardio exercise.'),
(57,'Chest Exercise 57','Chest','Chest',142,'Advanced','Dumbbell',3,'8-10',9,'Standard chest exercise.'),
(58,'Back Exercise 58','Back','Back',144,'Beginner','Barbell',3,'10-12',10,'Standard back exercise.'),
(59,'Legs Exercise 59','Legs','Legs',146,'Intermediate','Machine',3,'12-15',11,'Standard legs exercise.'),
(60,'Shoulders Exercise 60','Shoulders','Shoulders',148,'Advanced','Cable',3,'8-10',12,'Standard shoulders exercise.'),
(61,'Arms Exercise 61','Arms','Arms',150,'Beginner','Bodyweight',3,'10-12',13,'Standard arms exercise.'),
(62,'Core Exercise 62','Core','Core',152,'Intermediate','Dumbbell',3,'12-15',14,'Standard core exercise.'),
(63,'Cardio Exercise 63','Cardio','Cardio',154,'Advanced','Barbell',3,'8-10',15,'Standard cardio exercise.'),
(64,'Chest Exercise 64','Chest','Chest',156,'Beginner','Machine',3,'10-12',16,'Standard chest exercise.'),
(65,'Back Exercise 65','Back','Back',158,'Intermediate','Cable',3,'12-15',17,'Standard back exercise.'),
(66,'Legs Exercise 66','Legs','Legs',160,'Advanced','Bodyweight',3,'8-10',18,'Standard legs exercise.'),
(67,'Shoulders Exercise 67','Shoulders','Shoulders',162,'Beginner','Dumbbell',3,'10-12',19,'Standard shoulders exercise.'),
(68,'Arms Exercise 68','Arms','Arms',164,'Intermediate','Barbell',3,'12-15',20,'Standard arms exercise.'),
(69,'Core Exercise 69','Core','Core',166,'Advanced','Machine',3,'8-10',21,'Standard core exercise.'),
(70,'Cardio Exercise 70','Cardio','Cardio',168,'Beginner','Cable',3,'10-12',22,'Standard cardio exercise.'),
(71,'Chest Exercise 71','Chest','Chest',170,'Intermediate','Bodyweight',3,'12-15',23,'Standard chest exercise.'),
(72,'Back Exercise 72','Back','Back',172,'Advanced','Dumbbell',3,'8-10',24,'Standard back exercise.'),
(73,'Legs Exercise 73','Legs','Legs',174,'Beginner','Barbell',3,'10-12',25,'Standard legs exercise.'),
(74,'Shoulders Exercise 74','Shoulders','Shoulders',176,'Intermediate','Machine',3,'12-15',26,'Standard shoulders exercise.'),
(75,'Arms Exercise 75','Arms','Arms',178,'Advanced','Cable',3,'8-10',27,'Standard arms exercise.'),
(76,'Core Exercise 76','Core','Core',180,'Beginner','Bodyweight',3,'10-12',28,'Standard core exercise.'),
(77,'Cardio Exercise 77','Cardio','Cardio',182,'Intermediate','Dumbbell',3,'12-15',29,'Standard cardio exercise.'),
(78,'Chest Exercise 78','Chest','Chest',184,'Advanced','Barbell',3,'8-10',30,'Standard chest exercise.'),
(79,'Back Exercise 79','Back','Back',186,'Beginner','Machine',3,'10-12',5,'Standard back exercise.'),
(80,'Legs Exercise 80','Legs','Legs',188,'Intermediate','Cable',3,'12-15',6,'Standard legs exercise.'),
(81,'Shoulders Exercise 81','Shoulders','Shoulders',190,'Advanced','Bodyweight',3,'8-10',7,'Standard shoulders exercise.'),
(82,'Arms Exercise 82','Arms','Arms',192,'Beginner','Dumbbell',3,'10-12',8,'Standard arms exercise.'),
(83,'Core Exercise 83','Core','Core',194,'Intermediate','Barbell',3,'12-15',9,'Standard core exercise.'),
(84,'Cardio Exercise 84','Cardio','Cardio',196,'Advanced','Machine',3,'8-10',10,'Standard cardio exercise.'),
(85,'Chest Exercise 85','Chest','Chest',198,'Beginner','Cable',3,'10-12',11,'Standard chest exercise.'),
(86,'Back Exercise 86','Back','Back',200,'Intermediate','Bodyweight',3,'12-15',12,'Standard back exercise.'),
(87,'Legs Exercise 87','Legs','Legs',202,'Advanced','Dumbbell',3,'8-10',13,'Standard legs exercise.'),
(88,'Shoulders Exercise 88','Shoulders','Shoulders',204,'Beginner','Barbell',3,'10-12',14,'Standard shoulders exercise.'),
(89,'Arms Exercise 89','Arms','Arms',206,'Intermediate','Machine',3,'12-15',15,'Standard arms exercise.'),
(90,'Core Exercise 90','Core','Core',208,'Advanced','Cable',3,'8-10',16,'Standard core exercise.'),
(91,'Cardio Exercise 91','Cardio','Cardio',210,'Beginner','Bodyweight',3,'10-12',17,'Standard cardio exercise.'),
(92,'Chest Exercise 92','Chest','Chest',212,'Intermediate','Dumbbell',3,'12-15',18,'Standard chest exercise.'),
(93,'Back Exercise 93','Back','Back',214,'Advanced','Barbell',3,'8-10',19,'Standard back exercise.'),
(94,'Legs Exercise 94','Legs','Legs',216,'Beginner','Machine',3,'10-12',20,'Standard legs exercise.'),
(95,'Shoulders Exercise 95','Shoulders','Shoulders',218,'Intermediate','Cable',3,'12-15',21,'Standard shoulders exercise.'),
(96,'Arms Exercise 96','Arms','Arms',220,'Advanced','Bodyweight',3,'8-10',22,'Standard arms exercise.'),
(97,'Core Exercise 97','Core','Core',222,'Beginner','Dumbbell',3,'10-12',23,'Standard core exercise.'),
(98,'Cardio Exercise 98','Cardio','Cardio',224,'Intermediate','Barbell',3,'12-15',24,'Standard cardio exercise.'),
(99,'Chest Exercise 99','Chest','Chest',226,'Advanced','Machine',3,'8-10',25,'Standard chest exercise.'),
(100,'Back Exercise 100','Back','Back',228,'Beginner','Cable',3,'10-12',26,'Standard back exercise.');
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
(1,'Egg',72,6.3,'Enter quantity based on serving size','1 large (50 g)','1 large (50 g)','','Protein',0.4,4.8,0),
(2,'Chicken Breast',165,31,'Enter quantity based on serving size','g','100 g','','Protein',0,3.6,0),
(3,'Paneer',265,18,'Enter quantity based on serving size','g','100 g','','Protein',3.4,20,0),
(4,'Tofu',76,8,'Enter quantity based on serving size','g','100 g','','Protein',1.9,4.8,0.3),
(5,'Greek Yogurt',59,10,'Enter quantity based on serving size','g','100 g','','Dairy',3.6,0.4,0),
(6,'Milk',150,8,'Enter quantity based on serving size','ml','250 ml','','Dairy',12,8,0),
(7,'Oats',389,17,'Enter quantity based on serving size','g','100 g','','Carb',66,7,10.6),
(8,'Brown Rice',111,2.6,'Enter quantity based on serving size','g','100 g cooked','','Carb',23,0.9,1.8),
(9,'White Rice',130,2.4,'Enter quantity based on serving size','g','100 g cooked','','Carb',28,0.3,0.4),
(10,'Sweet Potato',86,1.6,'Enter quantity based on serving size','g','100 g','','Carb',20,0.1,3),
(11,'Fat Food 1',150,31,'Enter quantity based on serving size','g','100 g','','Fat',50,20,1.0),
(12,'Fruit Food 2',157,34,'Enter quantity based on serving size','g','100 g','','Fruit',55,22,2.3),
(13,'Vegetable Food 3',164,2,'Enter quantity based on serving size','g','100 g','','Vegetable',0,24,3.6),
(14,'Dairy Food 4',171,5,'Enter quantity based on serving size','g','100 g','','Dairy',5,1,4.9),
(15,'Nuts Food 5',178,8,'Enter quantity based on serving size','g','100 g','','Nuts',10,3,6.2),
(16,'Beverage Food 6',185,11,'Enter quantity based on serving size','g','100 g','','Beverage',15,5,7.5),
(17,'Protein Food 7',192,14,'Enter quantity based on serving size','g','100 g','','Protein',20,7,8.8),
(18,'Carb Food 8',199,17,'Enter quantity based on serving size','g','100 g','','Carb',25,9,10.1),
(19,'Fat Food 9',206,20,'Enter quantity based on serving size','g','100 g','','Fat',30,11,11.4),
(20,'Fruit Food 10',213,23,'Enter quantity based on serving size','g','100 g','','Fruit',35,13,0.7),
(21,'Vegetable Food 11',220,26,'Enter quantity based on serving size','g','100 g','','Vegetable',40,15,2.0),
(22,'Dairy Food 12',227,29,'Enter quantity based on serving size','g','100 g','','Dairy',45,17,3.3),
(23,'Nuts Food 13',234,32,'Enter quantity based on serving size','g','100 g','','Nuts',50,19,4.6),
(24,'Beverage Food 14',241,35,'Enter quantity based on serving size','g','100 g','','Beverage',55,21,5.9),
(25,'Protein Food 15',248,3,'Enter quantity based on serving size','g','100 g','','Protein',0,23,7.2),
(26,'Carb Food 16',255,6,'Enter quantity based on serving size','g','100 g','','Carb',5,0,8.5),
(27,'Fat Food 17',262,9,'Enter quantity based on serving size','g','100 g','','Fat',10,2,9.8),
(28,'Fruit Food 18',269,12,'Enter quantity based on serving size','g','100 g','','Fruit',15,4,11.1),
(29,'Vegetable Food 19',276,15,'Enter quantity based on serving size','g','100 g','','Vegetable',20,6,0.4),
(30,'Dairy Food 20',283,18,'Enter quantity based on serving size','g','100 g','','Dairy',25,8,1.7),
(31,'Nuts Food 21',290,21,'Enter quantity based on serving size','g','100 g','','Nuts',30,10,3.0),
(32,'Beverage Food 22',297,24,'Enter quantity based on serving size','g','100 g','','Beverage',35,12,4.3),
(33,'Protein Food 23',304,27,'Enter quantity based on serving size','g','100 g','','Protein',40,14,5.6),
(34,'Carb Food 24',311,30,'Enter quantity based on serving size','g','100 g','','Carb',45,16,6.9),
(35,'Fat Food 25',318,33,'Enter quantity based on serving size','g','100 g','','Fat',50,18,8.2),
(36,'Fruit Food 26',325,1,'Enter quantity based on serving size','g','100 g','','Fruit',55,20,9.5),
(37,'Vegetable Food 27',332,4,'Enter quantity based on serving size','g','100 g','','Vegetable',0,22,10.8),
(38,'Dairy Food 28',339,7,'Enter quantity based on serving size','g','100 g','','Dairy',5,24,0.1),
(39,'Nuts Food 29',346,10,'Enter quantity based on serving size','g','100 g','','Nuts',10,1,1.4),
(40,'Beverage Food 30',353,13,'Enter quantity based on serving size','g','100 g','','Beverage',15,3,2.7),
(41,'Protein Food 31',360,16,'Enter quantity based on serving size','g','100 g','','Protein',20,5,4.0),
(42,'Carb Food 32',367,19,'Enter quantity based on serving size','g','100 g','','Carb',25,7,5.3),
(43,'Fat Food 33',374,22,'Enter quantity based on serving size','g','100 g','','Fat',30,9,6.6),
(44,'Fruit Food 34',381,25,'Enter quantity based on serving size','g','100 g','','Fruit',35,11,7.9),
(45,'Vegetable Food 35',388,28,'Enter quantity based on serving size','g','100 g','','Vegetable',40,13,9.2),
(46,'Dairy Food 36',395,31,'Enter quantity based on serving size','g','100 g','','Dairy',45,15,10.5),
(47,'Nuts Food 37',402,34,'Enter quantity based on serving size','g','100 g','','Nuts',50,17,11.8),
(48,'Beverage Food 38',409,2,'Enter quantity based on serving size','g','100 g','','Beverage',55,19,1.1),
(49,'Protein Food 39',416,5,'Enter quantity based on serving size','g','100 g','','Protein',0,21,2.4),
(50,'Carb Food 40',423,8,'Enter quantity based on serving size','g','100 g','','Carb',5,23,3.7),
(51,'Fat Food 41',430,11,'Enter quantity based on serving size','g','100 g','','Fat',10,0,5.0),
(52,'Fruit Food 42',437,14,'Enter quantity based on serving size','g','100 g','','Fruit',15,2,6.3),
(53,'Vegetable Food 43',444,17,'Enter quantity based on serving size','g','100 g','','Vegetable',20,4,7.6),
(54,'Dairy Food 44',451,20,'Enter quantity based on serving size','g','100 g','','Dairy',25,6,8.9),
(55,'Nuts Food 45',458,23,'Enter quantity based on serving size','g','100 g','','Nuts',30,8,10.2),
(56,'Beverage Food 46',465,26,'Enter quantity based on serving size','g','100 g','','Beverage',35,10,11.5),
(57,'Protein Food 47',472,29,'Enter quantity based on serving size','g','100 g','','Protein',40,12,0.8),
(58,'Carb Food 48',479,32,'Enter quantity based on serving size','g','100 g','','Carb',45,14,2.1),
(59,'Fat Food 49',486,35,'Enter quantity based on serving size','g','100 g','','Fat',50,16,3.4),
(60,'Fruit Food 50',493,3,'Enter quantity based on serving size','g','100 g','','Fruit',55,18,4.7),
(61,'Vegetable Food 51',80,6,'Enter quantity based on serving size','g','100 g','','Vegetable',0,20,6.0),
(62,'Dairy Food 52',87,9,'Enter quantity based on serving size','g','100 g','','Dairy',5,22,7.3),
(63,'Nuts Food 53',94,12,'Enter quantity based on serving size','g','100 g','','Nuts',10,24,8.6),
(64,'Beverage Food 54',101,15,'Enter quantity based on serving size','g','100 g','','Beverage',15,1,9.9),
(65,'Protein Food 55',108,18,'Enter quantity based on serving size','g','100 g','','Protein',20,3,11.2),
(66,'Carb Food 56',115,21,'Enter quantity based on serving size','g','100 g','','Carb',25,5,0.5),
(67,'Fat Food 57',122,24,'Enter quantity based on serving size','g','100 g','','Fat',30,7,1.8),
(68,'Fruit Food 58',129,27,'Enter quantity based on serving size','g','100 g','','Fruit',35,9,3.1),
(69,'Vegetable Food 59',136,30,'Enter quantity based on serving size','g','100 g','','Vegetable',40,11,4.4),
(70,'Dairy Food 60',143,33,'Enter quantity based on serving size','g','100 g','','Dairy',45,13,5.7),
(71,'Nuts Food 61',150,1,'Enter quantity based on serving size','g','100 g','','Nuts',50,15,7.0),
(72,'Beverage Food 62',157,4,'Enter quantity based on serving size','g','100 g','','Beverage',55,17,8.3),
(73,'Protein Food 63',164,7,'Enter quantity based on serving size','g','100 g','','Protein',0,19,9.6),
(74,'Carb Food 64',171,10,'Enter quantity based on serving size','g','100 g','','Carb',5,21,10.9),
(75,'Fat Food 65',178,13,'Enter quantity based on serving size','g','100 g','','Fat',10,23,0.2),
(76,'Fruit Food 66',185,16,'Enter quantity based on serving size','g','100 g','','Fruit',15,0,1.5),
(77,'Vegetable Food 67',192,19,'Enter quantity based on serving size','g','100 g','','Vegetable',20,2,2.8),
(78,'Dairy Food 68',199,22,'Enter quantity based on serving size','g','100 g','','Dairy',25,4,4.1),
(79,'Nuts Food 69',206,25,'Enter quantity based on serving size','g','100 g','','Nuts',30,6,5.4),
(80,'Beverage Food 70',213,28,'Enter quantity based on serving size','g','100 g','','Beverage',35,8,6.7),
(81,'Protein Food 71',220,31,'Enter quantity based on serving size','g','100 g','','Protein',40,10,8.0),
(82,'Carb Food 72',227,34,'Enter quantity based on serving size','g','100 g','','Carb',45,12,9.3),
(83,'Fat Food 73',234,2,'Enter quantity based on serving size','g','100 g','','Fat',50,14,10.6),
(84,'Fruit Food 74',241,5,'Enter quantity based on serving size','g','100 g','','Fruit',55,16,11.9),
(85,'Vegetable Food 75',248,8,'Enter quantity based on serving size','g','100 g','','Vegetable',0,18,1.2),
(86,'Dairy Food 76',255,11,'Enter quantity based on serving size','g','100 g','','Dairy',5,20,2.5),
(87,'Nuts Food 77',262,14,'Enter quantity based on serving size','g','100 g','','Nuts',10,22,3.8),
(88,'Beverage Food 78',269,17,'Enter quantity based on serving size','g','100 g','','Beverage',15,24,5.1),
(89,'Protein Food 79',276,20,'Enter quantity based on serving size','g','100 g','','Protein',20,1,6.4),
(90,'Carb Food 80',283,23,'Enter quantity based on serving size','g','100 g','','Carb',25,3,7.7),
(91,'Fat Food 81',290,26,'Enter quantity based on serving size','g','100 g','','Fat',30,5,9.0),
(92,'Fruit Food 82',297,29,'Enter quantity based on serving size','g','100 g','','Fruit',35,7,10.3),
(93,'Vegetable Food 83',304,32,'Enter quantity based on serving size','g','100 g','','Vegetable',40,9,11.6),
(94,'Dairy Food 84',311,35,'Enter quantity based on serving size','g','100 g','','Dairy',45,11,0.9),
(95,'Nuts Food 85',318,3,'Enter quantity based on serving size','g','100 g','','Nuts',50,13,2.2),
(96,'Beverage Food 86',325,6,'Enter quantity based on serving size','g','100 g','','Beverage',55,15,3.5),
(97,'Protein Food 87',332,9,'Enter quantity based on serving size','g','100 g','','Protein',0,17,4.8),
(98,'Carb Food 88',339,12,'Enter quantity based on serving size','g','100 g','','Carb',5,19,6.1),
(99,'Fat Food 89',346,15,'Enter quantity based on serving size','g','100 g','','Fat',10,21,7.4),
(100,'Fruit Food 90',353,18,'Enter quantity based on serving size','g','100 g','','Fruit',15,23,8.7);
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
