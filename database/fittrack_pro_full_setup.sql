-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: auth_db
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `auth_db`
--

/*!40000 DROP DATABASE IF EXISTS `auth_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `auth_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `auth_db`;

--
-- Table structure for table `gyms`
--

DROP TABLE IF EXISTS `gyms`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gyms` (
  `gym_code` varchar(255) NOT NULL,
  `gym_name` varchar(255) NOT NULL,
  PRIMARY KEY (`gym_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gyms`
--

LOCK TABLES `gyms` WRITE;
/*!40000 ALTER TABLE `gyms` DISABLE KEYS */;
INSERT INTO `gyms` VALUES ('AS108','Alpha Strength Arena'),('BM105','Beast Mode Fitness'),('EM104','Elite Muscle Factory'),('FZ103','FlexZone Gym'),('IP101','Iron Pulse Fitness'),('PC106','PowerCore Gym'),('SI110','Spartan Iron Club'),('TS102','Titan Strength Club'),('UF107','UrbanFit Studio'),('ZH109','Zenith Fitness Hub');
/*!40000 ALTER TABLE `gyms` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL,
  `password_reset_code` varchar(255) DEFAULT NULL,
  `password_reset_expires_at` datetime(6) DEFAULT NULL,
  `trainer_code` varchar(255) DEFAULT NULL,
  `password_reset_code_hash` varchar(255) DEFAULT NULL,
  `gym_code` varchar(255) DEFAULT NULL,
  `gym_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKd1w79umktsctq7ix5bd3fhung` (`trainer_code`)
) ENGINE=InnoDB AUTO_INCREMENT=58 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'trainer@fittrackpro.com','Trainer One','$2a$10$rx1E3omu6tBs2zFJANT2GOTsLXWczp55lzhscwURTCIhtO6jzv5AC','TRAINER',NULL,NULL,'FTP-TR-0001',NULL,'PC106','PowerCore Gym'),(2,'user@fittrackpro.com','User One','$2a$10$cdKivziw3WmWFuu7W6UXoeAo9TblKSBCwcLLxOG7AFUZFrQado9OS','USER',NULL,NULL,NULL,NULL,NULL,NULL),(3,'user2@fittrackpro.com','User Two','$2a$10$2Ac5RFrsrR8u0Kubk6lYSefdn1pXLcpYK0Dk6daXaiEG7r7a8Mc8i','USER',NULL,NULL,NULL,NULL,NULL,NULL),(4,'smilydeepu8@gmail.com','Deepika','$2a$10$njXdFmi9Yj8Wspbta6ekReWXuMNAI1hdsS6WtNJ5WKfdyam9MtF2K','USER','40CED6','2026-05-06 06:36:45.552007',NULL,NULL,NULL,NULL),(5,'ownsbillions@gmail.com','Shiva','$2a$10$zQTVFy74t9xOqr5VeJejG.EY7RmHpJMT4OU6w15Gposq19oHXWPtS','TRAINER',NULL,NULL,'FTP-TR-0005',NULL,'PC106','PowerCore Gym'),(6,'govindenuugantii@gmail.com','Deepika','$2a$10$DxJ0N4umnkyDkNsTlPFZn.illmr6q.sogRTPiMaxNge7mqocxOSIi','USER',NULL,NULL,NULL,NULL,NULL,NULL),(7,'admin@fittrack.com','FitTrack Admin','$2a$10$tFSutf0YHQJ8C4TSNBdYMeRc9SEifLokiuq1.h7cKYy3dGlftmZPu','ADMIN',NULL,NULL,NULL,NULL,NULL,NULL),(8,'ip101.trainer1@fittrackpro.com','Aarav Mehta','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'IP101-TR01',NULL,'IP101','Iron Pulse Fitness'),(9,'ip101.trainer2@fittrackpro.com','Priya Sharma','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'IP101-TR02',NULL,'IP101','Iron Pulse Fitness'),(10,'ip101.trainer3@fittrackpro.com','Rohan Kapoor','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'IP101-TR03',NULL,'IP101','Iron Pulse Fitness'),(11,'ip101.trainer4@fittrackpro.com','Neha Iyer','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'IP101-TR04',NULL,'IP101','Iron Pulse Fitness'),(12,'ip101.trainer5@fittrackpro.com','Vikram Rao','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'IP101-TR05',NULL,'IP101','Iron Pulse Fitness'),(13,'ts102.trainer1@fittrackpro.com','Kavya Nair','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'TS102-TR01',NULL,'TS102','Titan Strength Club'),(14,'ts102.trainer2@fittrackpro.com','Arjun Reddy','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'TS102-TR02',NULL,'TS102','Titan Strength Club'),(15,'ts102.trainer3@fittrackpro.com','Meera Joshi','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'TS102-TR03',NULL,'TS102','Titan Strength Club'),(16,'ts102.trainer4@fittrackpro.com','Siddharth Jain','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'TS102-TR04',NULL,'TS102','Titan Strength Club'),(17,'ts102.trainer5@fittrackpro.com','Ananya Menon','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'TS102-TR05',NULL,'TS102','Titan Strength Club'),(18,'fz103.trainer1@fittrackpro.com','Rahul Verma','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'FZ103-TR01',NULL,'FZ103','FlexZone Gym'),(19,'fz103.trainer2@fittrackpro.com','Sneha Kulkarni','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'FZ103-TR02',NULL,'FZ103','FlexZone Gym'),(20,'fz103.trainer3@fittrackpro.com','Karan Malhotra','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'FZ103-TR03',NULL,'FZ103','FlexZone Gym'),(21,'fz103.trainer4@fittrackpro.com','Divya Shah','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'FZ103-TR04',NULL,'FZ103','FlexZone Gym'),(22,'fz103.trainer5@fittrackpro.com','Manish Gupta','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'FZ103-TR05',NULL,'FZ103','FlexZone Gym'),(23,'em104.trainer1@fittrackpro.com','Isha Patel','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'EM104-TR01',NULL,'EM104','Elite Muscle Factory'),(24,'em104.trainer2@fittrackpro.com','Aditya Singh','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'EM104-TR02',NULL,'EM104','Elite Muscle Factory'),(25,'em104.trainer3@fittrackpro.com','Pooja Krishnan','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'EM104-TR03',NULL,'EM104','Elite Muscle Factory'),(26,'em104.trainer4@fittrackpro.com','Nikhil Bansal','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'EM104-TR04',NULL,'EM104','Elite Muscle Factory'),(27,'em104.trainer5@fittrackpro.com','Ritika Soni','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'EM104-TR05',NULL,'EM104','Elite Muscle Factory'),(28,'bm105.trainer1@fittrackpro.com','Samar Khan','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'BM105-TR01',NULL,'BM105','Beast Mode Fitness'),(29,'bm105.trainer2@fittrackpro.com','Tanvi Desai','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'BM105-TR02',NULL,'BM105','Beast Mode Fitness'),(30,'bm105.trainer3@fittrackpro.com','Gaurav Mishra','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'BM105-TR03',NULL,'BM105','Beast Mode Fitness'),(31,'bm105.trainer4@fittrackpro.com','Maya Thomas','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'BM105-TR04',NULL,'BM105','Beast Mode Fitness'),(32,'bm105.trainer5@fittrackpro.com','Dev Chatterjee','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'BM105-TR05',NULL,'BM105','Beast Mode Fitness'),(33,'pc106.trainer1@fittrackpro.com','Sonia Fernandes','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'PC106-TR01',NULL,'PC106','PowerCore Gym'),(34,'pc106.trainer2@fittrackpro.com','Harsh Vardhan','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'PC106-TR02',NULL,'PC106','PowerCore Gym'),(35,'pc106.trainer3@fittrackpro.com','Naina Saxena','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'PC106-TR03',NULL,'PC106','PowerCore Gym'),(36,'pc106.trainer4@fittrackpro.com','Kabir Ahuja','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'PC106-TR04',NULL,'PC106','PowerCore Gym'),(37,'pc106.trainer5@fittrackpro.com','Shreya Pillai','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'PC106-TR05',NULL,'PC106','PowerCore Gym'),(38,'uf107.trainer1@fittrackpro.com','Yash Agarwal','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'UF107-TR01',NULL,'UF107','UrbanFit Studio'),(39,'uf107.trainer2@fittrackpro.com','Mitali Bose','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'UF107-TR02',NULL,'UF107','UrbanFit Studio'),(40,'uf107.trainer3@fittrackpro.com','Pranav Sethi','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'UF107-TR03',NULL,'UF107','UrbanFit Studio'),(41,'uf107.trainer4@fittrackpro.com','Aditi Rao','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'UF107-TR04',NULL,'UF107','UrbanFit Studio'),(42,'uf107.trainer5@fittrackpro.com','Rakesh Shetty','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'UF107-TR05',NULL,'UF107','UrbanFit Studio'),(43,'as108.trainer1@fittrackpro.com','Leena Kapoor','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'AS108-TR01',NULL,'AS108','Alpha Strength Arena'),(44,'as108.trainer2@fittrackpro.com','Om Prakash','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'AS108-TR02',NULL,'AS108','Alpha Strength Arena'),(45,'as108.trainer3@fittrackpro.com','Tara Gill','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'AS108-TR03',NULL,'AS108','Alpha Strength Arena'),(46,'as108.trainer4@fittrackpro.com','Varun Sinha','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'AS108-TR04',NULL,'AS108','Alpha Strength Arena'),(47,'as108.trainer5@fittrackpro.com','Rhea Dutta','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'AS108-TR05',NULL,'AS108','Alpha Strength Arena'),(48,'zh109.trainer1@fittrackpro.com','Naman Khanna','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'ZH109-TR01',NULL,'ZH109','Zenith Fitness Hub'),(49,'zh109.trainer2@fittrackpro.com','Esha Mehra','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'ZH109-TR02',NULL,'ZH109','Zenith Fitness Hub'),(50,'zh109.trainer3@fittrackpro.com','Abhay Narang','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'ZH109-TR03',NULL,'ZH109','Zenith Fitness Hub'),(51,'zh109.trainer4@fittrackpro.com','Janvi Batra','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'ZH109-TR04',NULL,'ZH109','Zenith Fitness Hub'),(52,'zh109.trainer5@fittrackpro.com','Parth Oberoi','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'ZH109-TR05',NULL,'ZH109','Zenith Fitness Hub'),(53,'si110.trainer1@fittrackpro.com','Ayesha Qureshi','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'SI110-TR01',NULL,'SI110','Spartan Iron Club'),(54,'si110.trainer2@fittrackpro.com','Reyansh Bedi','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'SI110-TR02',NULL,'SI110','Spartan Iron Club'),(55,'si110.trainer3@fittrackpro.com','Simran Kaur','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'SI110-TR03',NULL,'SI110','Spartan Iron Club'),(56,'si110.trainer4@fittrackpro.com','Dhruv Tandon','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'SI110-TR04',NULL,'SI110','Spartan Iron Club'),(57,'si110.trainer5@fittrackpro.com','Nisha Bhatia','$2a$10$5qtQiBCLP6RyxCetGAprLuDsTITZSHN7Ds2jXBE0NB7Fqi6L/FLh6','TRAINER',NULL,NULL,'SI110-TR05',NULL,'SI110','Spartan Iron Club');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'auth_db'
--

--
-- Dumping routines for database 'auth_db'
--

--
-- Current Database: `user_db`
--

/*!40000 DROP DATABASE IF EXISTS `user_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `user_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `user_db`;

--
-- Table structure for table `user_profiles`
--

DROP TABLE IF EXISTS `user_profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_profiles` (
  `id` bigint NOT NULL,
  `age` int DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `fitness_goal` varchar(255) DEFAULT NULL,
  `height` double DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `weight` double DEFAULT NULL,
  `assigned_trainer_code` varchar(255) DEFAULT NULL,
  `assigned_trainer_id` bigint DEFAULT NULL,
  `assigned_trainer_name` varchar(255) DEFAULT NULL,
  `personal_use` bit(1) DEFAULT NULL,
  `gym_code` varchar(255) DEFAULT NULL,
  `gym_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_profiles`
--

LOCK TABLES `user_profiles` WRITE;
/*!40000 ALTER TABLE `user_profiles` DISABLE KEYS */;
INSERT INTO `user_profiles` VALUES (1,25,'user@fittrackpro.com','weight loss',170.5,'User One',68,NULL,NULL,NULL,NULL,NULL,NULL),(2,NULL,'user@fittrackpro.com',NULL,NULL,'User One',NULL,NULL,NULL,NULL,NULL,NULL,NULL),(3,NULL,'user2@fittrackpro.com',NULL,NULL,'User Two',NULL,NULL,NULL,NULL,NULL,NULL,NULL),(4,21,'smilydeepu8@gmail.com','Fat loss',171,'Deepika',65,NULL,NULL,NULL,NULL,NULL,NULL),(5,25,'ownsbillions@gmail.com','',177,'Shiva',77,'',NULL,'',_binary '',NULL,NULL),(6,21,'govindenuugantii@gmail.com','Fat loss',171,'Deepika',65,'FTP-TR-0005',5,'Shiva',_binary '\0',NULL,NULL);
/*!40000 ALTER TABLE `user_profiles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'user_db'
--

--
-- Dumping routines for database 'user_db'
--

--
-- Current Database: `workout_db`
--

/*!40000 DROP DATABASE IF EXISTS `workout_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `workout_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `workout_db`;

--
-- Table structure for table `workout_catalog_items`
--

DROP TABLE IF EXISTS `workout_catalog_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workout_catalog_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(255) DEFAULT NULL,
  `difficulty` varchar(255) DEFAULT NULL,
  `equipment_needed` varchar(255) DEFAULT NULL,
  `estimated_calories_burned` int DEFAULT NULL,
  `main_muscle_target` varchar(255) DEFAULT NULL,
  `workout_name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKcrm056xknoe94p12wgceg9icp` (`workout_name`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workout_catalog_items`
--

LOCK TABLES `workout_catalog_items` WRITE;
/*!40000 ALTER TABLE `workout_catalog_items` DISABLE KEYS */;
INSERT INTO `workout_catalog_items` VALUES (1,'Strength','Beginner','No',40,'3 x 15','Push-Ups'),(2,'Strength','Beginner','No',50,'4 x 12','Squats'),(3,'Strength','Beginner','No',45,'3 x 12','Lunges'),(4,'Core','Beginner','No',35,'3 x 20','Crunches'),(5,'Core','Beginner','No',40,'3 x 20','Bicycle Crunches'),(6,'Core','Beginner','No',35,'3 x 20','Russian Twists'),(7,'Strength','Advanced','Yes',90,'4 x 10','Deadlift'),(8,'Strength','Intermediate','Yes',75,'4 x 10','Bench Press'),(9,'Strength','Intermediate','Yes',60,'3 x 12','Shoulder Press'),(10,'Strength','Beginner','Yes',35,'3 x 15','Bicep Curls'),(11,'Strength','Beginner','No',40,'3 x 15','Tricep Dips'),(12,'Strength','Advanced','Pull-Up Bar',60,'3 x 10','Pull-Ups'),(13,'Strength','Intermediate','Gym Machine',65,'4 x 12','Lat Pulldown'),(14,'Strength','Intermediate','Gym Machine',80,'4 x 12','Leg Press'),(15,'Core','Beginner','No',30,'3 x 15','Leg Raises'),(16,'Strength','Beginner','No',35,'3 x 15','Glute Bridge'),(17,'Strength','Intermediate','Bench/Weights',75,'4 x 12','Hip Thrust'),(18,'Strength','Beginner','No',30,'4 x 20','Calf Raises'),(19,'Strength','Beginner','No',50,'4 x 12','Sumo Squats'),(20,'Strength','Beginner','Wall',30,'3 x 45 sec','Wall Sit'),(21,'Core','Beginner','No',25,'3 x 30 sec','Side Plank'),(22,'Core','Beginner','No',35,'3 x 20','Flutter Kicks'),(23,'Plyometric','Intermediate','No',60,'3 x 15','Jump Squats'),(24,'Strength','Advanced','Bench',70,'3 x 12','Bulgarian Split Squats'),(25,'Strength','Beginner','Dumbbells',35,'3 x 15','Hammer Curls'),(26,'Strength','Intermediate','Cable Machine',40,'3 x 15','Face Pulls'),(27,'Strength','Intermediate','Machine',70,'4 x 12','Seated Row'),(28,'Strength','Intermediate','Dumbbells',60,'3 x 12','Dumbbell Flyes'),(29,'Cardio','Beginner','Bicycle',280,'Legs','Cycling'),(30,'Cardio','Intermediate','No',350,'Full Body','Running'),(31,'Cardio','Beginner','No',120,'Full Body','Walking'),(32,'Cardio','Intermediate','Rope',350,'Full Body','Skipping Rope'),(33,'Cardio','Intermediate','Pool',300,'Full Body','Swimming'),(34,'Cardio','Intermediate','Rowing Machine',250,'Back, Arms','Rowing'),(35,'Cardio','Beginner','Stairs',220,'Legs','Stair Climbing'),(36,'Flexibility','Beginner','Mat',120,'Full Body','Yoga'),(37,'Flexibility','Beginner','Mat',140,'Core','Pilates'),(38,'Recovery','Beginner','No',60,'Full Body','Stretching'),(39,'Cardio','Beginner','No',120,'Full Body','Jumping Jacks'),(40,'HIIT','Advanced','No',180,'Full Body','Burpees'),(41,'HIIT','Intermediate','No',140,'Core, Legs','Mountain Climbers'),(42,'HIIT','Advanced','Battle Rope',220,'Arms, Core','Battle Ropes'),(43,'HIIT','Intermediate','Kettlebell',180,'Full Body','Kettlebell Swings'),(44,'Plyometric','Intermediate','Box',150,'Legs','Box Jumps'),(45,'Cardio','Beginner','No',130,'Legs, Core','High Knees'),(46,'Cardio','Beginner','Treadmill',180,'Legs','Incline Walking'),(47,'HIIT','Advanced','Treadmill',300,'Full Body','Treadmill Sprint'),(48,'Cardio','Beginner','Machine',220,'Full Body','Elliptical Trainer'),(49,'Dance Cardio','Beginner','No',250,'Full Body','Zumba');
/*!40000 ALTER TABLE `workout_catalog_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workout_completions`
--

DROP TABLE IF EXISTS `workout_completions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workout_completions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `completed` bit(1) DEFAULT NULL,
  `date` date DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `workout_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workout_completions`
--

LOCK TABLES `workout_completions` WRITE;
/*!40000 ALTER TABLE `workout_completions` DISABLE KEYS */;
INSERT INTO `workout_completions` VALUES (1,_binary '','2026-05-03',6,2),(2,_binary '','2026-05-03',6,2),(3,_binary '','2026-05-03',6,2),(4,_binary '','2026-05-06',6,2),(5,_binary '','2026-05-10',6,5),(6,_binary '','2026-05-10',6,5),(7,_binary '','2026-05-12',6,6);
/*!40000 ALTER TABLE `workout_completions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workout_plans`
--

DROP TABLE IF EXISTS `workout_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workout_plans` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `difficulty` varchar(255) DEFAULT NULL,
  `duration` int DEFAULT NULL,
  `trainer_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `workout_name` varchar(255) DEFAULT NULL,
  `assigned_date` date DEFAULT NULL,
  `category` varchar(255) DEFAULT NULL,
  `equipment_needed` varchar(255) DEFAULT NULL,
  `estimated_calories_burned` int DEFAULT NULL,
  `main_muscle_target` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workout_plans`
--

LOCK TABLES `workout_plans` WRITE;
/*!40000 ALTER TABLE `workout_plans` DISABLE KEYS */;
INSERT INTO `workout_plans` VALUES (1,'30 minutes treadmill and stretching','MEDIUM',30,1,2,'Morning Cardio',NULL,NULL,NULL,NULL,NULL),(2,'plant hold','MEDIUM',1,5,6,'plank',NULL,NULL,NULL,NULL,NULL),(3,'10x - 3 sets','MEDIUM',15,5,6,'pushups',NULL,NULL,NULL,NULL,NULL),(4,'for 2 mins','MEDIUM',2,5,6,'plank',NULL,NULL,NULL,NULL,NULL),(5,'Cardio - Full Body; equipment: No','INTERMEDIATE',30,5,6,'Running','2026-05-10','Cardio','No',350,'Full Body'),(6,'Strength - 3 x 15; equipment: No','BEGINNER',30,5,6,'Push-Ups','2026-05-12','Strength','No',40,'3 x 15');
/*!40000 ALTER TABLE `workout_plans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'workout_db'
--

--
-- Dumping routines for database 'workout_db'
--

--
-- Current Database: `diet_db`
--

/*!40000 DROP DATABASE IF EXISTS `diet_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `diet_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `diet_db`;

--
-- Table structure for table `diet_logs`
--

DROP TABLE IF EXISTS `diet_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diet_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `calories_per_unit` double DEFAULT NULL,
  `date` date DEFAULT NULL,
  `food_name` varchar(255) DEFAULT NULL,
  `quantity` double DEFAULT NULL,
  `total_calories` double DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `protein_per_unit` double DEFAULT NULL,
  `total_protein` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `diet_logs`
--

LOCK TABLES `diet_logs` WRITE;
/*!40000 ALTER TABLE `diet_logs` DISABLE KEYS */;
INSERT INTO `diet_logs` VALUES (1,1.3,'2026-05-03','Rice ',150,195,6,0.027,4.05),(2,1.3,'2026-05-10','rice',100,130,6,0.027,2.7),(3,1.55,'2026-05-10','eggs',2,3.1,6,0.13,0.26),(4,77.5,'2026-05-10','Egg Whole',2,155,6,6.5,13),(5,1.45,'2026-05-10','Paneer (Low Fat)',100,145,6,0.18,18);
/*!40000 ALTER TABLE `diet_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `diet_plan_completions`
--

DROP TABLE IF EXISTS `diet_plan_completions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diet_plan_completions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `completed` bit(1) DEFAULT NULL,
  `date` date DEFAULT NULL,
  `diet_plan_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `diet_plan_completions`
--

LOCK TABLES `diet_plan_completions` WRITE;
/*!40000 ALTER TABLE `diet_plan_completions` DISABLE KEYS */;
INSERT INTO `diet_plan_completions` VALUES (1,_binary '','2026-05-03',1,6),(2,_binary '','2026-05-06',2,6),(3,_binary '','2026-05-06',1,6),(4,_binary '','2026-05-12',3,6);
/*!40000 ALTER TABLE `diet_plan_completions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `diet_plans`
--

DROP TABLE IF EXISTS `diet_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diet_plans` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `plan_name` varchar(255) DEFAULT NULL,
  `target_calories` int DEFAULT NULL,
  `trainer_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `assigned_date` date DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `diet_plans`
--

LOCK TABLES `diet_plans` WRITE;
/*!40000 ALTER TABLE `diet_plans` DISABLE KEYS */;
INSERT INTO `diet_plans` VALUES (1,'boiled eggs-2 ','eggs ',0,5,6,NULL),(2,'with eggs - 2','oats',0,5,6,NULL),(3,'~1 medium fillet; Enter quantity in grams','Chicken Breast',165,5,6,'2026-05-12');
/*!40000 ALTER TABLE `diet_plans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `food_catalog_items`
--

DROP TABLE IF EXISTS `food_catalog_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food_catalog_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `aliases` varchar(255) DEFAULT NULL,
  `calories_per_unit` double DEFAULT NULL,
  `food_name` varchar(255) NOT NULL,
  `protein_per_unit` double DEFAULT NULL,
  `quantity_hint` varchar(255) DEFAULT NULL,
  `quantity_reference` varchar(255) DEFAULT NULL,
  `serving_unit` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkum4m8gfwq1hbo63u5dbd2eux` (`food_name`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `food_catalog_items`
--

LOCK TABLES `food_catalog_items` WRITE;
/*!40000 ALTER TABLE `food_catalog_items` DISABLE KEYS */;
INSERT INTO `food_catalog_items` VALUES (1,'eggs',70,'Egg',6,'Enter quantity as number of large eggs','1 large egg','large egg'),(2,'chicken',1.65,'Chicken Breast',0.31,'Enter quantity in grams','100 g','g'),(3,'fish,salmon',2.08,'Fish (Salmon)',0.2,'Enter quantity in grams','100 g','g'),(4,'',2.65,'Paneer',0.18,'Enter quantity in grams','100 g','g'),(5,'',1.44,'Tofu',0.15,'Enter quantity in grams','100 g','g'),(6,'',0.59,'Greek Yogurt',0.1,'Enter quantity in grams','100 g','g'),(7,'',0.42,'Milk',0.034,'Enter quantity in milliliters','100 ml','ml'),(8,'',0.98,'Curd',0.11,'Enter quantity in grams','100 g','g'),(9,'',3.89,'Oats',0.17,'Enter quantity in grams','100 g','g'),(10,'',1.11,'Brown Rice',0.026000000000000002,'Enter quantity in grams','100 g cooked','g'),(11,'rice',1.3,'White Rice',0.024,'Enter quantity in grams','100 g cooked','g'),(12,'',120,'Chapati',3,'Enter quantity as number of medium chapatis','1 medium','medium chapati'),(13,'',110,'Roti',3,'Enter quantity as number of medium rotis','1 medium','medium roti'),(14,'',1.2,'Quinoa',0.044000000000000004,'Enter quantity in grams','100 g cooked','g'),(15,'',0.86,'Sweet Potato',0.016,'Enter quantity in grams','100 g','g'),(16,'',0.77,'Potato',0.02,'Enter quantity in grams','100 g','g'),(17,'',105,'Banana',1.3,'Enter quantity as number of medium bananas','1 medium','medium banana'),(18,'',95,'Apple',0.5,'Enter quantity as number of medium apples','1 medium','medium apple'),(19,'',62,'Orange',1.2,'Enter quantity as number of medium oranges','1 medium','medium orange'),(20,'',0.6,'Mango',0.008,'Enter quantity in grams','100 g','g'),(21,'',0.3,'Watermelon',0.006,'Enter quantity in grams','100 g','g'),(22,'',0.43,'Papaya',0.005,'Enter quantity in grams','100 g','g'),(23,'',1.6,'Avocado',0.02,'Enter quantity in grams','100 g','g'),(24,'',5.79,'Almonds',0.21,'Enter quantity in grams','100 g','g'),(25,'',5.67,'Peanuts',0.26,'Enter quantity in grams','100 g','g'),(26,'',5.53,'Cashews',0.18,'Enter quantity in grams','100 g','g'),(27,'',6.54,'Walnuts',0.15,'Enter quantity in grams','100 g','g'),(28,'',4.86,'Chia Seeds',0.17,'Enter quantity in grams','100 g','g'),(29,'',5.34,'Flax Seeds',0.18,'Enter quantity in grams','100 g','g'),(30,'',5.88,'Peanut Butter',0.25,'Enter quantity in grams','100 g','g'),(31,'',140,'Bread (Brown)',6,'Enter quantity as number of 2-slice servings','2 slices','2-slice serving'),(32,'',150,'Bread (White)',5,'Enter quantity as number of 2-slice servings','2 slices','2-slice serving'),(33,'',58,'Idli',2,'Enter quantity as number of pieces','1 piece','piece'),(34,'',133,'Dosa',3,'Enter quantity as number of plain dosas','1 plain dosa','plain dosa'),(35,'',1.2,'Upma',0.03,'Enter quantity in grams','100 g','g'),(36,'',1.3,'Poha',0.025,'Enter quantity in grams','100 g','g'),(37,'',1.31,'Pasta',0.05,'Enter quantity in grams','100 g cooked','g'),(38,'',1.38,'Noodles',0.045,'Enter quantity in grams','100 g cooked','g'),(39,'',3.45,'Soy Chunks',0.52,'Enter quantity in grams','100 g','g'),(40,'',1.64,'Chickpeas',0.09,'Enter quantity in grams','100 g cooked','g'),(41,'rajma',1.27,'Kidney Beans',0.087,'Enter quantity in grams','100 g cooked','g'),(42,'dal',1.16,'Lentils (Dal)',0.09,'Enter quantity in grams','100 g cooked','g'),(43,'',0.34,'Broccoli',0.027999999999999997,'Enter quantity in grams','100 g','g'),(44,'',0.23,'Spinach',0.028999999999999998,'Enter quantity in grams','100 g','g'),(45,'',0.41,'Carrot',0.009000000000000001,'Enter quantity in grams','100 g','g'),(46,'',0.15,'Cucumber',0.006999999999999999,'Enter quantity in grams','100 g','g'),(47,'',0.18,'Tomato',0.009000000000000001,'Enter quantity in grams','100 g','g'),(48,'',4.02,'Cheese',0.25,'Enter quantity in grams','100 g','g'),(49,'',7.17,'Butter',0.009000000000000001,'Enter quantity in grams','100 g','g'),(50,'',5.46,'Dark Chocolate',0.049,'Enter quantity in grams','100 g','g');
/*!40000 ALTER TABLE `food_catalog_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'diet_db'
--

--
-- Dumping routines for database 'diet_db'
--

--
-- Current Database: `activity_db`
--

/*!40000 DROP DATABASE IF EXISTS `activity_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `activity_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `activity_db`;

--
-- Table structure for table `activities`
--

DROP TABLE IF EXISTS `activities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `activities` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `calories_burned` double DEFAULT NULL,
  `date` date DEFAULT NULL,
  `step_count` int DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `step_goal` int DEFAULT NULL,
  `step_goal_completed` bit(1) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `activities`
--

LOCK TABLES `activities` WRITE;
/*!40000 ALTER TABLE `activities` DISABLE KEYS */;
INSERT INTO `activities` VALUES (1,0,'2026-05-03',NULL,6,1000,_binary ''),(2,0,'2026-05-06',NULL,6,2000,_binary ''),(3,0,'2026-05-10',NULL,6,1000,_binary ''),(4,80,'2026-05-12',NULL,6,2000,_binary '');
/*!40000 ALTER TABLE `activities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'activity_db'
--

--
-- Dumping routines for database 'activity_db'
--

--
-- Current Database: `progress_db`
--

/*!40000 DROP DATABASE IF EXISTS `progress_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `progress_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `progress_db`;

--
-- Table structure for table `analytics_snapshots`
--

DROP TABLE IF EXISTS `analytics_snapshots`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `analytics_snapshots` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `generated_at` datetime(6) DEFAULT NULL,
  `requested_date` date DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `view_type` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=183 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `analytics_snapshots`
--

LOCK TABLES `analytics_snapshots` WRITE;
/*!40000 ALTER TABLE `analytics_snapshots` DISABLE KEYS */;
INSERT INTO `analytics_snapshots` VALUES (1,'2026-04-29 19:27:43.520153','2026-04-27',4,'WEEKLY'),(2,'2026-04-29 19:27:44.126439','2026-04-29',4,'DAILY'),(3,'2026-04-29 19:28:29.691444','2026-04-27',4,'WEEKLY'),(4,'2026-04-29 19:28:29.751658','2026-04-29',4,'DAILY'),(5,'2026-04-29 19:28:33.245853','2026-04-27',4,'WEEKLY'),(6,'2026-04-29 19:28:33.271973','2026-04-29',4,'DAILY'),(7,'2026-04-29 19:28:35.216197','2026-04-27',4,'WEEKLY'),(8,'2026-04-29 19:28:35.328854','2026-04-29',4,'DAILY'),(9,'2026-04-29 19:28:35.816783','2026-04-27',4,'WEEKLY'),(10,'2026-04-29 19:28:35.961645','2026-04-29',4,'DAILY'),(11,'2026-05-03 16:34:45.338855','2026-04-27',5,'WEEKLY'),(12,'2026-05-03 16:34:46.216695','2026-05-03',5,'DAILY'),(13,'2026-05-03 16:37:05.641517','2026-04-27',5,'WEEKLY'),(14,'2026-05-03 16:37:05.685661','2026-05-03',5,'DAILY'),(15,'2026-05-03 16:55:08.238666','2026-04-27',6,'WEEKLY'),(16,'2026-05-03 16:55:09.185830','2026-05-03',6,'DAILY'),(17,'2026-05-03 16:57:12.276892','2026-04-27',6,'WEEKLY'),(18,'2026-05-03 16:57:12.448165','2026-05-03',6,'DAILY'),(19,'2026-05-03 17:54:34.592857','2026-04-27',6,'WEEKLY'),(20,'2026-05-03 17:54:34.741860','2026-05-03',6,'DAILY'),(21,'2026-05-03 17:54:59.685434','2026-04-27',6,'WEEKLY'),(22,'2026-05-03 17:54:59.701082','2026-05-03',6,'DAILY'),(23,'2026-05-03 17:55:44.597107','2026-04-27',6,'WEEKLY'),(24,'2026-05-03 17:55:44.612911','2026-05-03',6,'DAILY'),(25,'2026-05-03 17:59:26.119547','2026-04-27',6,'WEEKLY'),(26,'2026-05-03 17:59:26.137791','2026-05-03',6,'DAILY'),(27,'2026-05-03 17:59:46.881064','2026-04-27',6,'WEEKLY'),(28,'2026-05-03 17:59:46.896808','2026-05-03',6,'DAILY'),(29,'2026-05-03 18:03:03.887937','2026-04-27',6,'WEEKLY'),(30,'2026-05-03 18:03:03.904425','2026-05-03',6,'DAILY'),(31,'2026-05-03 18:03:11.246920','2026-05-03',6,'DAILY'),(32,'2026-05-03 18:03:11.280443','2026-04-27',6,'WEEKLY'),(33,'2026-05-03 18:03:15.309654','2026-05-03',6,'DAILY'),(34,'2026-05-03 18:03:15.309654','2026-04-27',6,'WEEKLY'),(35,'2026-05-03 18:35:33.558777','2026-04-27',6,'WEEKLY'),(36,'2026-05-03 18:35:33.881833','2026-05-03',6,'DAILY'),(37,'2026-05-03 18:35:34.440567','2026-04-27',6,'WEEKLY'),(38,'2026-05-03 18:35:34.546938','2026-05-03',6,'DAILY'),(39,'2026-05-03 18:35:51.061275','2026-04-27',6,'WEEKLY'),(40,'2026-05-03 18:35:51.173303','2026-05-03',6,'DAILY'),(41,'2026-05-03 18:37:09.031914','2026-04-27',6,'WEEKLY'),(42,'2026-05-03 18:37:09.076580','2026-05-03',6,'DAILY'),(43,'2026-05-03 18:37:47.136734','2026-04-27',6,'WEEKLY'),(44,'2026-05-03 18:37:47.136734','2026-05-03',6,'DAILY'),(45,'2026-05-03 18:37:56.403308','2026-04-27',6,'WEEKLY'),(46,'2026-05-03 18:37:56.432073','2026-05-03',6,'DAILY'),(47,'2026-05-03 18:39:05.711456','2026-04-27',6,'WEEKLY'),(48,'2026-05-03 18:39:05.759219','2026-05-03',6,'DAILY'),(49,'2026-05-03 18:39:29.693180','2026-05-03',6,'DAILY'),(50,'2026-05-03 18:39:29.784650','2026-04-27',6,'WEEKLY'),(51,'2026-05-03 18:43:41.000312','2026-04-27',6,'WEEKLY'),(52,'2026-05-03 18:43:41.060810','2026-05-03',6,'DAILY'),(53,'2026-05-03 18:43:41.615622','2026-04-27',6,'WEEKLY'),(54,'2026-05-03 18:43:41.649511','2026-05-03',6,'DAILY'),(55,'2026-05-03 19:01:54.242055','2026-04-27',6,'WEEKLY'),(56,'2026-05-03 19:01:54.242055','2026-04-27',6,'WEEKLY'),(57,'2026-05-03 19:01:55.285801','2026-05-03',6,'DAILY'),(58,'2026-05-03 19:01:55.274834','2026-05-03',6,'DAILY'),(59,'2026-05-03 19:01:57.057041','2026-04-27',6,'WEEKLY'),(60,'2026-05-03 19:01:57.446040','2026-05-03',6,'DAILY'),(61,'2026-05-03 19:03:00.463926','2026-05-03',6,'DAILY'),(62,'2026-05-03 19:03:00.302813','2026-04-27',6,'WEEKLY'),(63,'2026-05-03 19:03:03.984002','2026-04-27',6,'WEEKLY'),(64,'2026-05-03 19:03:03.996487','2026-05-03',6,'DAILY'),(65,'2026-05-03 19:07:49.506743','2026-04-27',6,'WEEKLY'),(66,'2026-05-03 19:07:49.558769','2026-05-03',6,'DAILY'),(67,'2026-05-03 19:48:10.960686','2026-04-27',6,'WEEKLY'),(68,'2026-05-03 19:48:11.119780','2026-05-03',6,'DAILY'),(69,'2026-05-03 19:48:43.876938','2026-04-27',6,'WEEKLY'),(70,'2026-05-03 19:48:43.920297','2026-05-03',6,'DAILY'),(71,'2026-05-03 19:49:15.706487','2026-04-27',6,'WEEKLY'),(72,'2026-05-03 19:49:15.706487','2026-05-03',6,'DAILY'),(73,'2026-05-03 19:49:28.164982','2026-04-27',6,'WEEKLY'),(74,'2026-05-03 19:49:28.197974','2026-05-03',6,'DAILY'),(75,'2026-05-03 19:49:31.841311','2026-04-27',6,'WEEKLY'),(76,'2026-05-03 19:49:31.898150','2026-05-03',6,'DAILY'),(77,'2026-05-03 19:49:44.232808','2026-04-27',6,'WEEKLY'),(78,'2026-05-03 19:49:44.252534','2026-05-03',6,'DAILY'),(79,'2026-05-03 19:50:41.927597','2026-04-27',6,'WEEKLY'),(80,'2026-05-03 19:50:41.951190','2026-05-03',6,'DAILY'),(81,'2026-05-03 19:50:57.128197','2026-04-27',6,'WEEKLY'),(82,'2026-05-03 19:50:57.131795','2026-05-03',6,'DAILY'),(83,'2026-05-03 19:54:11.016774','2026-04-27',6,'WEEKLY'),(84,'2026-05-03 19:54:11.036512','2026-05-03',6,'DAILY'),(85,'2026-05-03 19:57:28.779598','2026-05-03',6,'DAILY'),(86,'2026-05-03 19:57:28.763608','2026-04-27',6,'WEEKLY'),(87,'2026-05-03 19:57:28.944094','2026-04-27',6,'WEEKLY'),(88,'2026-05-03 19:57:28.964487','2026-05-03',6,'DAILY'),(89,'2026-05-06 05:55:49.165951','2026-05-04',6,'WEEKLY'),(90,'2026-05-06 05:55:49.458911','2026-05-06',6,'DAILY'),(91,'2026-05-06 05:56:57.622786','2026-05-04',6,'WEEKLY'),(92,'2026-05-06 05:56:57.730367','2026-05-06',6,'DAILY'),(93,'2026-05-06 05:59:18.115484','2026-05-06',6,'DAILY'),(94,'2026-05-06 05:59:18.077765','2026-05-04',6,'WEEKLY'),(95,'2026-05-06 05:59:52.532592','2026-05-04',6,'WEEKLY'),(96,'2026-05-06 05:59:52.621527','2026-05-06',6,'DAILY'),(97,'2026-05-06 06:00:04.723475','2026-05-04',6,'WEEKLY'),(98,'2026-05-06 06:00:04.882140','2026-05-06',6,'DAILY'),(99,'2026-05-06 06:03:17.475858','2026-05-04',6,'WEEKLY'),(100,'2026-05-06 06:03:17.691813','2026-05-06',6,'DAILY'),(101,'2026-05-06 06:05:36.261887','2026-05-04',6,'WEEKLY'),(102,'2026-05-06 06:05:36.195825','2026-05-06',6,'DAILY'),(103,'2026-05-06 06:06:02.921549','2026-05-06',6,'DAILY'),(104,'2026-05-06 06:06:03.443179','2026-05-04',6,'WEEKLY'),(105,'2026-05-06 06:08:20.082203','2026-05-04',6,'WEEKLY'),(106,'2026-05-06 06:08:20.109413','2026-05-06',6,'DAILY'),(107,'2026-05-06 06:08:34.127469','2026-05-04',6,'WEEKLY'),(108,'2026-05-06 06:08:34.160103','2026-05-06',6,'DAILY'),(109,'2026-05-06 06:08:37.316882','2026-05-04',6,'WEEKLY'),(110,'2026-05-06 06:08:37.325395','2026-05-06',6,'DAILY'),(111,'2026-05-10 10:03:38.096878','2026-05-10',6,'DAILY'),(112,'2026-05-10 10:03:37.804500','2026-05-04',6,'WEEKLY'),(113,'2026-05-10 10:03:39.184716','2026-05-04',6,'WEEKLY'),(114,'2026-05-10 10:03:39.514415','2026-05-10',6,'DAILY'),(115,'2026-05-10 10:06:22.531202','2026-05-04',6,'WEEKLY'),(116,'2026-05-10 10:06:22.649109','2026-05-10',6,'DAILY'),(117,'2026-05-10 10:07:34.124314','2026-05-10',6,'DAILY'),(118,'2026-05-10 10:07:34.273163','2026-05-04',6,'WEEKLY'),(119,'2026-05-10 10:08:26.046428','2026-05-04',6,'WEEKLY'),(120,'2026-05-10 10:08:26.045214','2026-05-10',6,'DAILY'),(121,'2026-05-10 13:22:19.204671','2026-05-04',6,'WEEKLY'),(122,'2026-05-10 13:22:19.315876','2026-05-10',6,'DAILY'),(123,'2026-05-10 13:22:20.012140','2026-05-04',6,'WEEKLY'),(124,'2026-05-10 13:22:20.050191','2026-05-10',6,'DAILY'),(125,'2026-05-10 13:22:46.188834','2026-05-04',6,'WEEKLY'),(126,'2026-05-10 13:22:46.278757','2026-05-10',6,'DAILY'),(127,'2026-05-10 13:27:21.654834','2026-05-04',6,'WEEKLY'),(128,'2026-05-10 13:27:21.740819','2026-05-10',6,'DAILY'),(129,'2026-05-10 13:59:21.413148','2026-05-04',6,'WEEKLY'),(130,'2026-05-10 13:59:21.584810','2026-05-10',6,'DAILY'),(131,'2026-05-10 16:18:49.290037','2026-05-10',6,'DAILY'),(132,'2026-05-10 16:18:49.121284','2026-05-04',6,'WEEKLY'),(133,'2026-05-10 16:27:55.788389','2026-05-04',6,'WEEKLY'),(134,'2026-05-10 16:27:55.788389','2026-05-10',6,'DAILY'),(135,'2026-05-10 16:28:29.240644','2026-05-04',6,'WEEKLY'),(136,'2026-05-10 16:28:29.371987','2026-05-10',6,'DAILY'),(137,'2026-05-10 16:28:57.890275','2026-05-04',6,'WEEKLY'),(138,'2026-05-10 16:28:57.988642','2026-05-10',6,'DAILY'),(139,'2026-05-10 16:29:24.427324','2026-05-04',6,'WEEKLY'),(140,'2026-05-10 16:29:24.559818','2026-05-10',6,'DAILY'),(141,'2026-05-10 16:29:28.202157','2026-05-04',6,'WEEKLY'),(142,'2026-05-10 16:29:28.342702','2026-05-10',6,'DAILY'),(143,'2026-05-10 16:29:50.398510','2026-05-04',6,'WEEKLY'),(144,'2026-05-10 16:29:50.498348','2026-05-10',6,'DAILY'),(145,'2026-05-10 16:30:04.111675','2026-05-10',6,'DAILY'),(146,'2026-05-10 16:30:04.178510','2026-05-04',6,'WEEKLY'),(147,'2026-05-10 16:31:03.035978','2026-05-04',6,'WEEKLY'),(148,'2026-05-10 16:31:03.139449','2026-05-10',6,'DAILY'),(149,'2026-05-10 16:32:19.697747','2026-05-10',6,'DAILY'),(150,'2026-05-10 16:32:19.699665','2026-05-04',6,'WEEKLY'),(151,'2026-05-10 16:32:31.689965','2026-05-10',6,'DAILY'),(152,'2026-05-10 16:32:31.722582','2026-05-04',6,'WEEKLY'),(153,'2026-05-10 16:32:36.728980','2026-05-04',6,'WEEKLY'),(154,'2026-05-10 16:32:36.774184','2026-05-10',6,'DAILY'),(155,'2026-05-10 17:08:57.845025','2026-05-10',6,'DAILY'),(156,'2026-05-10 17:08:57.449426','2026-05-04',6,'WEEKLY'),(157,'2026-05-10 17:08:57.838590','2026-05-10',6,'DAILY'),(158,'2026-05-10 17:08:57.449426','2026-05-04',6,'WEEKLY'),(159,'2026-05-12 11:50:44.503033','2026-05-12',6,'DAILY'),(160,'2026-05-12 11:50:43.977084','2026-05-11',6,'WEEKLY'),(161,'2026-05-12 11:50:55.741936','2026-05-04',6,'WEEKLY'),(162,'2026-05-12 11:50:55.892973','2026-05-10',6,'DAILY'),(163,'2026-05-12 11:52:12.524919','2026-05-11',6,'WEEKLY'),(164,'2026-05-12 11:52:12.828434','2026-05-12',6,'DAILY'),(165,'2026-05-12 11:52:29.075164','2026-05-11',6,'WEEKLY'),(166,'2026-05-12 11:52:29.131290','2026-05-12',6,'DAILY'),(167,'2026-05-12 11:53:02.221250','2026-05-11',6,'WEEKLY'),(168,'2026-05-12 11:53:02.270069','2026-05-12',6,'DAILY'),(169,'2026-05-12 11:53:51.763373','2026-05-11',6,'WEEKLY'),(170,'2026-05-12 11:53:51.847024','2026-05-12',6,'DAILY'),(171,'2026-05-12 11:54:06.492261','2026-05-11',6,'WEEKLY'),(172,'2026-05-12 11:54:06.792835','2026-05-12',6,'DAILY'),(173,'2026-05-12 11:54:32.475480','2026-05-11',6,'WEEKLY'),(174,'2026-05-12 11:54:32.534558','2026-05-12',6,'DAILY'),(175,'2026-05-12 11:54:48.627214','2026-05-11',6,'WEEKLY'),(176,'2026-05-12 11:54:48.644172','2026-05-12',6,'DAILY'),(177,'2026-05-12 11:54:52.866462','2026-05-12',6,'DAILY'),(178,'2026-05-12 11:54:52.864006','2026-05-11',6,'WEEKLY'),(179,'2026-05-12 12:11:38.466601','2026-05-04',6,'WEEKLY'),(180,'2026-05-12 12:11:38.554510','2026-05-10',6,'DAILY'),(181,'2026-05-12 12:12:45.347136','2026-05-11',6,'WEEKLY'),(182,'2026-05-12 12:12:45.514963','2026-05-12',6,'DAILY');
/*!40000 ALTER TABLE `analytics_snapshots` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'progress_db'
--

--
-- Dumping routines for database 'progress_db'
--

--
-- Current Database: `notification_db`
--

/*!40000 DROP DATABASE IF EXISTS `notification_db`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `notification_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `notification_db`;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `message` varchar(255) DEFAULT NULL,
  `is_read` bit(1) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=88 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,'2026-05-03 19:49:27.678252','Deepika set a step goal for 2026-05-03.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(2,'2026-05-03 19:49:27.678252','Step goal set to 1,000 for 2026-05-03.',_binary '\0','Step goal set','STEP_GOAL',6),(3,'2026-05-03 19:49:27.962954','Step goal set to 1,000 for 2026-05-03.',_binary '\0','Step goal set','STEP_GOAL',6),(4,'2026-05-03 19:49:27.962954','Deepika set a step goal for 2026-05-03.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(5,'2026-05-03 19:49:31.678205','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(6,'2026-05-03 19:49:31.678205','Step goal completed for 2026-05-03.',_binary '\0','Step goal completed','STEP_GOAL',6),(7,'2026-05-03 19:49:31.694119','Step goal completed for 2026-05-03.',_binary '\0','Step goal completed','STEP_GOAL',6),(8,'2026-05-03 19:49:31.694119','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(9,'2026-05-03 19:49:44.049121','User #6 completed workout: plank',_binary '\0','User completed workout','TRAINER_WORKOUT',5),(10,'2026-05-03 19:50:41.735821','Your trainer assigned a new workout: pushups',_binary '\0','New workout assigned','USER_WORKOUT',6),(11,'2026-05-06 05:56:55.210137','Your trainer assigned a new workout: plank',_binary '\0','New workout assigned','USER_WORKOUT',6),(12,'2026-05-06 05:59:51.488131','Your body metrics and fitness profile were updated successfully.',_binary '\0','Profile updated','PROFILE',6),(13,'2026-05-06 05:59:51.763104','Deepika updated profile details.',_binary '\0','Member profile updated','PROFILE',5),(14,'2026-05-06 05:59:51.771353','Your profile details were updated.',_binary '\0','Profile updated','PROFILE',6),(15,'2026-05-06 05:59:51.845131','Deepika updated profile details.',_binary '\0','Member profile updated','PROFILE',5),(16,'2026-05-06 05:59:51.845131','Your profile details were updated.',_binary '\0','Profile updated','PROFILE',6),(17,'2026-05-06 06:03:13.931120','Your trainer assigned a new diet plan: oats',_binary '\0','New diet assigned','USER_DIET',6),(18,'2026-05-06 06:05:29.827141','User #6 completed workout: plank',_binary '\0','User completed workout','TRAINER_WORKOUT',5),(19,'2026-05-06 06:06:00.483308','Deepika set a step goal for 2026-05-06.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(20,'2026-05-06 06:06:00.483308','Step goal set to 2,000 for 2026-05-06.',_binary '\0','Step goal set','STEP_GOAL',6),(21,'2026-05-06 06:06:01.500775','Deepika set a step goal for 2026-05-06.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(22,'2026-05-06 06:06:01.523446','Step goal set to 2,000 for 2026-05-06.',_binary '\0','Step goal set','STEP_GOAL',6),(23,'2026-05-06 06:08:19.738039','Step goal completed for 2026-05-06.',_binary '\0','Step goal completed','STEP_GOAL',6),(24,'2026-05-06 06:08:19.738039','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(25,'2026-05-06 06:08:19.765094','Step goal completed for 2026-05-06.',_binary '\0','Step goal completed','STEP_GOAL',6),(26,'2026-05-06 06:08:19.766095','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(27,'2026-05-06 06:08:33.849804','User #6 completed diet plan: oats',_binary '\0','User completed diet','TRAINER_DIET',5),(28,'2026-05-06 06:08:36.940582','User #6 completed diet plan: eggs ',_binary '\0','User completed diet','TRAINER_DIET',5),(29,'2026-05-10 10:07:31.728533','Tracked rice with 2.7g protein for the day.',_binary '','Diet log captured','DIET_LOG',6),(30,'2026-05-10 10:07:32.323092','Deepika logged rice.',_binary '\0','Member diet logged','TRAINER_DIET',5),(31,'2026-05-10 10:07:32.328741','rice was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(32,'2026-05-10 10:07:32.743230','Deepika logged rice.',_binary '\0','Member diet logged','TRAINER_DIET',5),(33,'2026-05-10 10:07:32.752306','rice was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(34,'2026-05-10 10:07:32.789349','Deepika logged rice.',_binary '','Member diet logged','TRAINER_DIET',5),(35,'2026-05-10 10:07:32.815777','rice was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(36,'2026-05-10 10:08:23.235240','Tracked eggs with 0.26g protein for the day.',_binary '','Diet log captured','DIET_LOG',6),(37,'2026-05-10 10:08:23.291148','Deepika logged eggs.',_binary '','Member diet logged','TRAINER_DIET',5),(38,'2026-05-10 10:08:23.290042','eggs was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(39,'2026-05-10 10:08:23.875864','eggs was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(40,'2026-05-10 10:08:23.876912','Deepika logged eggs.',_binary '','Member diet logged','TRAINER_DIET',5),(41,'2026-05-10 10:08:24.004864','eggs was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(42,'2026-05-10 10:08:24.004864','Deepika logged eggs.',_binary '','Member diet logged','TRAINER_DIET',5),(43,'2026-05-10 16:29:22.256240','Deepika set a step goal for 2026-05-10.',_binary '','Member step goal set','TRAINER_STEP_GOAL',5),(44,'2026-05-10 16:29:22.256240','Step goal set to 1,000 for 2026-05-10.',_binary '','Step goal set','STEP_GOAL',6),(45,'2026-05-10 16:29:23.171064','Step goal set to 1,000 for 2026-05-10.',_binary '','Step goal set','STEP_GOAL',6),(46,'2026-05-10 16:29:23.204107','Deepika set a step goal for 2026-05-10.',_binary '','Member step goal set','TRAINER_STEP_GOAL',5),(47,'2026-05-10 16:29:23.231522','Step goal set to 1,000 for 2026-05-10.',_binary '','Step goal set','STEP_GOAL',6),(48,'2026-05-10 16:29:23.233538','Deepika set a step goal for 2026-05-10.',_binary '','Member step goal set','TRAINER_STEP_GOAL',5),(49,'2026-05-10 16:29:26.978671','Deepika completed a step goal.',_binary '','Member step goal completed','TRAINER_STEP_GOAL',5),(50,'2026-05-10 16:29:27.013455','Step goal completed for 2026-05-10.',_binary '','Step goal completed','STEP_GOAL',6),(51,'2026-05-10 16:29:27.423958','Deepika completed a step goal.',_binary '','Member step goal completed','TRAINER_STEP_GOAL',5),(52,'2026-05-10 16:29:27.456927','Step goal completed for 2026-05-10.',_binary '','Step goal completed','STEP_GOAL',6),(53,'2026-05-10 16:29:27.462759','Deepika completed a step goal.',_binary '','Member step goal completed','TRAINER_STEP_GOAL',5),(54,'2026-05-10 16:29:27.558420','Step goal completed for 2026-05-10.',_binary '','Step goal completed','STEP_GOAL',6),(55,'2026-05-10 16:29:48.825432','Tracked Egg Whole with 13.0g protein for the day.',_binary '','Diet log captured','DIET_LOG',6),(56,'2026-05-10 16:29:48.952226','Egg Whole was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(57,'2026-05-10 16:29:48.963518','Deepika logged Egg Whole.',_binary '','Member diet logged','TRAINER_DIET',5),(58,'2026-05-10 16:29:49.478510','Egg Whole was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(59,'2026-05-10 16:29:49.524218','Deepika logged Egg Whole.',_binary '','Member diet logged','TRAINER_DIET',5),(60,'2026-05-10 16:29:49.524218','Egg Whole was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(61,'2026-05-10 16:29:49.593411','Deepika logged Egg Whole.',_binary '','Member diet logged','TRAINER_DIET',5),(62,'2026-05-10 16:30:01.042548','Tracked Paneer (Low Fat) with 18.0g protein for the day.',_binary '','Diet log captured','DIET_LOG',6),(63,'2026-05-10 16:30:01.501431','Deepika logged Paneer (Low Fat).',_binary '','Member diet logged','TRAINER_DIET',5),(64,'2026-05-10 16:30:01.567148','Paneer (Low Fat) was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(65,'2026-05-10 16:30:01.962938','Paneer (Low Fat) was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(66,'2026-05-10 16:30:01.977083','Deepika logged Paneer (Low Fat).',_binary '','Member diet logged','TRAINER_DIET',5),(67,'2026-05-10 16:30:02.016372','Deepika logged Paneer (Low Fat).',_binary '','Member diet logged','TRAINER_DIET',5),(68,'2026-05-10 16:30:02.015624','Paneer (Low Fat) was added for 2026-05-10.',_binary '','Diet log saved','USER_DIET',6),(69,'2026-05-10 16:31:02.307989','Your trainer assigned a new workout for 2026-05-10: Running',_binary '','New workout assigned','USER_WORKOUT',6),(70,'2026-05-10 16:32:30.978856','User #6 completed workout: Running',_binary '\0','User completed workout','TRAINER_WORKOUT',5),(71,'2026-05-10 16:32:36.201374','User #6 completed workout: Running',_binary '\0','User completed workout','TRAINER_WORKOUT',5),(72,'2026-05-12 11:52:27.466786','Your trainer assigned a new workout for 2026-05-12: Push-Ups',_binary '\0','New workout assigned','USER_WORKOUT',6),(73,'2026-05-12 11:53:01.632873','Your trainer assigned a new diet plan for 2026-05-12: Chicken Breast',_binary '\0','New diet assigned','USER_DIET',6),(74,'2026-05-12 11:54:04.569571','User #6 completed workout: Push-Ups',_binary '\0','User completed workout','TRAINER_WORKOUT',5),(75,'2026-05-12 11:54:30.825023','User #6 completed diet plan: Chicken Breast',_binary '\0','User completed diet','TRAINER_DIET',5),(76,'2026-05-12 11:54:47.506753','Step goal set to 2,000 for 2026-05-12.',_binary '\0','Step goal set','STEP_GOAL',6),(77,'2026-05-12 11:54:47.558148','Deepika set a step goal for 2026-05-12.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(78,'2026-05-12 11:54:47.943516','Step goal set to 2,000 for 2026-05-12.',_binary '\0','Step goal set','STEP_GOAL',6),(79,'2026-05-12 11:54:48.019156','Step goal set to 2,000 for 2026-05-12.',_binary '\0','Step goal set','STEP_GOAL',6),(80,'2026-05-12 11:54:48.024709','Deepika set a step goal for 2026-05-12.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(81,'2026-05-12 11:54:48.068085','Deepika set a step goal for 2026-05-12.',_binary '\0','Member step goal set','TRAINER_STEP_GOAL',5),(82,'2026-05-12 11:54:51.470104','Step goal completed for 2026-05-12.',_binary '\0','Step goal completed','STEP_GOAL',6),(83,'2026-05-12 11:54:51.468650','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(84,'2026-05-12 11:54:52.002931','Step goal completed for 2026-05-12.',_binary '\0','Step goal completed','STEP_GOAL',6),(85,'2026-05-12 11:54:52.016850','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5),(86,'2026-05-12 11:54:52.087059','Step goal completed for 2026-05-12.',_binary '\0','Step goal completed','STEP_GOAL',6),(87,'2026-05-12 11:54:52.145344','Deepika completed a step goal.',_binary '\0','Member step goal completed','TRAINER_STEP_GOAL',5);
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `support_queries`
--

DROP TABLE IF EXISTS `support_queries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_queries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `message` longtext,
  `name` varchar(255) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `subject` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `support_queries`
--

LOCK TABLES `support_queries` WRITE;
/*!40000 ALTER TABLE `support_queries` DISABLE KEYS */;
/*!40000 ALTER TABLE `support_queries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'notification_db'
--

--
-- Dumping routines for database 'notification_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-24 23:51:56
