-- MySQL dump 10.13  Distrib 26.7.0, for Win64 (x86_64)
--
-- Host: localhost    Database: employeeData
-- ------------------------------------------------------
-- Server version	26.7.0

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
-- Table structure for table `addresses`
--

DROP TABLE IF EXISTS `addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `addresses` (
  `addressID` int NOT NULL AUTO_INCREMENT,
  `street` varchar(255) NOT NULL,
  `cityID` int DEFAULT NULL,
  `stateID` int DEFAULT NULL,
  `zip` varchar(10) DEFAULT NULL,
  `empID` int DEFAULT NULL,
  PRIMARY KEY (`addressID`),
  KEY `cityID` (`cityID`),
  KEY `stateID` (`stateID`),
  KEY `fk_addresses_emp` (`empID`),
  CONSTRAINT `addresses_ibfk_1` FOREIGN KEY (`cityID`) REFERENCES `cities` (`cityID`),
  CONSTRAINT `addresses_ibfk_2` FOREIGN KEY (`stateID`) REFERENCES `states` (`stateID`),
  CONSTRAINT `fk_addresses_emp` FOREIGN KEY (`empID`) REFERENCES `employees` (`empID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `addresses`
--

LOCK TABLES `addresses` WRITE;
/*!40000 ALTER TABLE `addresses` DISABLE KEYS */;
/*!40000 ALTER TABLE `addresses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cities`
--

DROP TABLE IF EXISTS `cities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cities` (
  `cityID` int NOT NULL AUTO_INCREMENT,
  `cityName` varchar(100) NOT NULL,
  PRIMARY KEY (`cityID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cities`
--

LOCK TABLES `cities` WRITE;
/*!40000 ALTER TABLE `cities` DISABLE KEYS */;
/*!40000 ALTER TABLE `cities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `demographics`
--

DROP TABLE IF EXISTS `demographics`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `demographics` (
  `empID` int NOT NULL,
  `DOB` date DEFAULT NULL,
  `mobilePhone` varchar(20) DEFAULT NULL,
  `emergencyContactName` varchar(100) DEFAULT NULL,
  `emergencyContactMobile` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`empID`),
  CONSTRAINT `demographics_ibfk_1` FOREIGN KEY (`empID`) REFERENCES `employees` (`empID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `demographics`
--

LOCK TABLES `demographics` WRITE;
/*!40000 ALTER TABLE `demographics` DISABLE KEYS */;
/*!40000 ALTER TABLE `demographics` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `division`
--

DROP TABLE IF EXISTS `division`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `division` (
  `divID` int NOT NULL,
  `Name` varchar(100) DEFAULT NULL,
  `city` varchar(50) NOT NULL,
  `addressLine1` varchar(50) NOT NULL,
  `addressLine2` varchar(50) DEFAULT NULL,
  `state` varchar(50) DEFAULT NULL,
  `country` varchar(50) NOT NULL,
  `postalCode` varchar(15) NOT NULL,
  PRIMARY KEY (`divID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `division`
--

LOCK TABLES `division` WRITE;
/*!40000 ALTER TABLE `division` DISABLE KEYS */;
INSERT INTO `division` VALUES (0,'HR','Atlanta','1 Oaktree Road','','GA','USA','30303'),(1,'Systems','Atlanta','1 Peachtree Road','','GA','USA','30303'),(2,'Marketing','Atlanta','1 Oaktree Road','','GA','USA','30303'),(999,'C-Suite','Atlanta','1 Oaktree Road','','GA','USA','30303');
/*!40000 ALTER TABLE `division` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `employee_division`
--

DROP TABLE IF EXISTS `employee_division`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employee_division` (
  `empid` int NOT NULL,
  `divID` int NOT NULL,
  PRIMARY KEY (`empid`,`divID`),
  KEY `fk_employee_division_division` (`divID`),
  CONSTRAINT `fk_employee_division_division` FOREIGN KEY (`divID`) REFERENCES `division` (`divID`),
  CONSTRAINT `fk_employee_division_employee` FOREIGN KEY (`empid`) REFERENCES `employees` (`empID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employee_division`
--

LOCK TABLES `employee_division` WRITE;
/*!40000 ALTER TABLE `employee_division` DISABLE KEYS */;
INSERT INTO `employee_division` VALUES (2,1),(5,1),(4,2),(6,2),(1,999),(3,999);
/*!40000 ALTER TABLE `employee_division` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `employee_job_titles`
--

DROP TABLE IF EXISTS `employee_job_titles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employee_job_titles` (
  `empID` int NOT NULL,
  `job_titleID` int NOT NULL,
  PRIMARY KEY (`empID`,`job_titleID`),
  KEY `fk_employee_job_titles_title` (`job_titleID`),
  CONSTRAINT `fk_employee_job_titles_employee` FOREIGN KEY (`empID`) REFERENCES `employees` (`empID`),
  CONSTRAINT `fk_employee_job_titles_title` FOREIGN KEY (`job_titleID`) REFERENCES `job_titles` (`job_titleID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employee_job_titles`
--

LOCK TABLES `employee_job_titles` WRITE;
/*!40000 ALTER TABLE `employee_job_titles` DISABLE KEYS */;
INSERT INTO `employee_job_titles` VALUES (5,101),(4,200),(6,201),(2,900),(3,901),(1,902);
/*!40000 ALTER TABLE `employee_job_titles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `employees`
--

DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employees` (
  `empID` int NOT NULL,
  `Fname` varchar(65) NOT NULL,
  `Lname` varchar(65) NOT NULL,
  `email` varchar(65) NOT NULL,
  `HireDate` date DEFAULT NULL,
  `Salary` decimal(10,2) NOT NULL,
  `SSN` varchar(12) DEFAULT NULL,
  PRIMARY KEY (`empID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employees`
--

LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES (1,'Snoopy','Beagle','Snoopy@example.com','2022-08-01',45000.00,'111-11-1111'),(2,'Charlie','Brown','Charlie@example.com','2022-07-01',48000.00,'111-22-1111'),(3,'Lucy','Doctor','Lucy@example.com','2022-07-03',55000.00,'111-33-1111'),(4,'Pepermint','Patti','Peppermint@example.com','2022-08-02',98000.00,'111-44-1111'),(5,'Linus','Blanket','Linus@example.com','2022-09-01',43000.00,'111-55-1111'),(6,'PigPin','Dusty','PigPin@example.com','2022-10-01',33000.00,'111-66-1111');
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
UNLOCK TABLES;


DELIMITER $$
CREATE TRIGGER employees_before_delete
BEFORE DELETE ON employees
FOR EACH ROW
BEGIN
  INSERT INTO deleted_payroll (payID, pay_date, earnings, fed_tax, fed_med, fed_SS,
                             state_tax, retire_401k, health_care, empID, deleted_at)
  SELECT payID, pay_date, earnings, fed_tax, fed_med, fed_SS,
         state_tax, retire_401k, health_care, empID, NOW()
  FROM payroll
  WHERE empID = OLD.empID;
END$$
DELIMITER ;

--
-- Table structure for table `job_titles`
--

DROP TABLE IF EXISTS `job_titles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_titles` (
  `job_titleID` int NOT NULL,
  `job_title` varchar(125) NOT NULL,
  PRIMARY KEY (`job_titleID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_titles`
--

LOCK TABLES `job_titles` WRITE;
/*!40000 ALTER TABLE `job_titles` DISABLE KEYS */;
INSERT INTO `job_titles` VALUES (100,'software manager'),(101,'software architect'),(102,'software engineer'),(103,'software developer'),(200,'marketing manager'),(201,'marketing associate'),(202,'marketing assistant'),(900,'Chief Exec. Officer'),(901,'Chief Finn. Officer'),(902,'Chief Info. Officer');
/*!40000 ALTER TABLE `job_titles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payroll`
--

DROP TABLE IF EXISTS `payroll`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payroll` (
  `payID` int NOT NULL AUTO_INCREMENT,
  `pay_date` date DEFAULT NULL,
  `earnings` decimal(8,2) DEFAULT NULL,
  `fed_tax` decimal(7,2) DEFAULT NULL,
  `fed_med` decimal(7,2) DEFAULT NULL,
  `fed_SS` decimal(7,2) DEFAULT NULL,
  `state_tax` decimal(7,2) DEFAULT NULL,
  `retire_401k` decimal(7,2) DEFAULT NULL,
  `health_care` decimal(7,2) DEFAULT NULL,
  `empID` int DEFAULT NULL,
  PRIMARY KEY (`payID`),
  KEY `fk_payroll_employee` (`empID`),
  CONSTRAINT `fk_payroll_employee` FOREIGN KEY (`empID`) REFERENCES `employees` (`empID`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payroll`
--

LOCK TABLES `payroll` WRITE;
/*!40000 ALTER TABLE `payroll` DISABLE KEYS */;
INSERT INTO `payroll` VALUES (1,'2024-11-30',865.38,276.92,12.55,53.65,103.85,3.46,26.83,1),(2,'2024-12-31',865.38,276.92,12.55,53.65,103.85,3.46,26.83,1),(3,'2025-01-31',865.38,276.92,12.55,53.65,103.85,3.46,26.83,1),(4,'2025-02-28',865.38,276.92,12.55,53.65,103.85,3.46,26.83,1),(5,'2025-01-31',923.08,295.38,13.38,57.23,110.77,3.69,28.62,2),(6,'2025-02-28',923.08,295.38,13.38,57.23,110.77,3.69,28.62,2),(7,'2025-01-31',1057.69,338.46,15.34,65.58,126.92,4.23,32.79,3),(8,'2025-02-28',1057.69,338.46,15.34,65.58,126.92,4.23,32.79,3),(9,'2025-01-31',1884.62,603.08,27.33,116.85,226.15,7.54,58.42,4),(10,'2025-02-28',1884.62,603.08,27.33,116.85,226.15,7.54,58.42,4),(11,'2025-01-31',826.92,264.62,11.99,51.27,99.23,3.31,25.63,5),(12,'2025-02-28',826.92,264.62,11.99,51.27,99.23,3.31,25.63,5),(13,'2025-01-31',634.62,203.08,9.20,39.35,76.15,2.54,19.67,6),(14,'2025-02-28',634.62,203.08,9.20,39.35,76.15,2.54,19.67,6);
/*!40000 ALTER TABLE `payroll` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `deleted_payroll`
--

DROP TABLE IF EXISTS `deleted_payroll`;
CREATE TABLE `deleted_payroll` LIKE `payroll`;
ALTER TABLE `deleted_payroll` ADD COLUMN `deleted_at` DATETIME DEFAULT NULL;

-- Preserve deleted payroll rows without a foreign key to employees.
DROP TRIGGER IF EXISTS `payroll_before_delete`;
DELIMITER $$
CREATE TRIGGER payroll_before_delete
BEFORE DELETE ON payroll
FOR EACH ROW
BEGIN
  INSERT INTO deleted_payroll (payID, pay_date, earnings, fed_tax, fed_med, fed_SS,
                             state_tax, retire_401k, health_care, empID, deleted_at)
  VALUES (OLD.payID, OLD.pay_date, OLD.earnings, OLD.fed_tax, OLD.fed_med, OLD.fed_SS,
          OLD.state_tax, OLD.retire_401k, OLD.health_care, OLD.empID, NOW());
END$$
DELIMITER ;



--
-- Table structure for table `states`
--

DROP TABLE IF EXISTS `states`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `states` (
  `stateID` int NOT NULL AUTO_INCREMENT,
  `abbreviation` char(2) NOT NULL,
  PRIMARY KEY (`stateID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `states`
--

LOCK TABLES `states` WRITE;
/*!40000 ALTER TABLE `states` DISABLE KEYS */;
/*!40000 ALTER TABLE `states` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-28 19:26:15