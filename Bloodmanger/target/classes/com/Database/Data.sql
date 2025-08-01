-- MySQL dump 10.13  Distrib 9.2.0, for macos15.2 (arm64)
--
-- Host: localhost    Database: BloodManger
-- ------------------------------------------------------
-- Server version	9.2.0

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
-- Current Database: `BloodManger`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `BloodManger` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `BloodManger`;

--
-- Table structure for table `Admin`
--

DROP TABLE IF EXISTS `Admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Admin` (
  `AdminID` int NOT NULL,
  `Role` varchar(50) DEFAULT NULL,
  `Email` varchar(255) DEFAULT NULL,
  `Username` varchar(50) DEFAULT NULL,
  `Password` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`AdminID`),
  UNIQUE KEY `Username` (`Username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Admin`
--

LOCK TABLES `Admin` WRITE;
/*!40000 ALTER TABLE `Admin` DISABLE KEYS */;
INSERT INTO `Admin` VALUES (1,'Super Admin','admin1@hospital.com','meshari','1234'),(2,'Manager','admin2@hospital.com','ahmed','1234'),(3,'Coordinator','admin3@hospital.com','alwaleed','1234'),(4,'Supervisor','admin4@hospital.com','aziz','1234'),(5,'Assistant','admin5@hospital.com','omar','1234');
/*!40000 ALTER TABLE `Admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Appointment`
--

DROP TABLE IF EXISTS `Appointment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Appointment` (
  `AppointmentID` int NOT NULL AUTO_INCREMENT,
  `Date` datetime DEFAULT NULL,
  `Status` varchar(50) DEFAULT NULL,
  `DonorID` int DEFAULT NULL,
  `ReceiverID` int DEFAULT NULL,
  `HospitalID` int DEFAULT NULL,
  PRIMARY KEY (`AppointmentID`),
  KEY `DonorID` (`DonorID`),
  KEY `ReceiverID` (`ReceiverID`),
  KEY `HospitalID` (`HospitalID`),
  CONSTRAINT `appointment_ibfk_1` FOREIGN KEY (`DonorID`) REFERENCES `Donor` (`DonorID`),
  CONSTRAINT `appointment_ibfk_2` FOREIGN KEY (`ReceiverID`) REFERENCES `Receiver` (`ID`),
  CONSTRAINT `appointment_ibfk_3` FOREIGN KEY (`HospitalID`) REFERENCES `Hospital` (`HospitalID`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Appointment`
--

LOCK TABLES `Appointment` WRITE;
/*!40000 ALTER TABLE `Appointment` DISABLE KEYS */;
INSERT INTO `Appointment` VALUES (1,'2025-04-01','Completed',1,1,1),(2,'2025-04-02','Scheduled',2,2,2),(3,'2025-04-03','Pending',3,3,3),(4,'2025-04-04','Cancelled',4,4,4),(5,'2025-04-05','Completed',5,5,5);
/*!40000 ALTER TABLE `Appointment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Bloodstock`
--

DROP TABLE IF EXISTS `Bloodstock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Bloodstock` (
  `HospitalID` int NOT NULL,
  `BloodType` varchar(10) NOT NULL,
  `Quantity` decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (`HospitalID`,`BloodType`),
  CONSTRAINT `bloodstock_ibfk_1` FOREIGN KEY (`HospitalID`) REFERENCES `Hospital` (`HospitalID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Bloodstock`
--

LOCK TABLES `Bloodstock` WRITE;
/*!40000 ALTER TABLE `Bloodstock` DISABLE KEYS */;
INSERT INTO `Bloodstock` VALUES (1,'A+',20.50),(2,'B-',15.00),(3,'O+',25.80),(4,'AB-',10.30),(5,'A-',18.20);
/*!40000 ALTER TABLE `Bloodstock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Donation`
--

DROP TABLE IF EXISTS `Donation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Donation` (
  `DonationID` int NOT NULL,
  `Date` date DEFAULT NULL,
  `ReceiverID` int DEFAULT NULL,
  `Quantity` decimal(5,2) DEFAULT NULL,
  `HospitalID` int DEFAULT NULL,
  `DonorID` int DEFAULT NULL,
  PRIMARY KEY (`DonationID`),
  KEY `ReceiverID` (`ReceiverID`),
  KEY `HospitalID` (`HospitalID`),
  KEY `DonorID` (`DonorID`),
  CONSTRAINT `donation_ibfk_1` FOREIGN KEY (`ReceiverID`) REFERENCES `Receiver` (`ID`),
  CONSTRAINT `donation_ibfk_2` FOREIGN KEY (`HospitalID`) REFERENCES `Hospital` (`HospitalID`),
  CONSTRAINT `donation_ibfk_3` FOREIGN KEY (`DonorID`) REFERENCES `Donor` (`DonorID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Donation`
--

LOCK TABLES `Donation` WRITE;
/*!40000 ALTER TABLE `Donation` DISABLE KEYS */;
/*!40000 ALTER TABLE `Donation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Donor`
--

DROP TABLE IF EXISTS `Donor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Donor` (
  `DonorID` int NOT NULL AUTO_INCREMENT,
  `BloodType` varchar(10) DEFAULT NULL,
  `Weight` decimal(5,2) DEFAULT NULL,
  `Height` decimal(5,2) DEFAULT NULL,
  `Address` varchar(255) DEFAULT NULL,
  `ID` int DEFAULT NULL,
  `Username` varchar(50) DEFAULT NULL,
  `Password` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`DonorID`),
  UNIQUE KEY `Username` (`Username`),
  KEY `ID` (`ID`),
  CONSTRAINT `donor_ibfk_1` FOREIGN KEY (`ID`) REFERENCES `User` (`ID`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Donor`
--

LOCK TABLES `Donor` WRITE;
/*!40000 ALTER TABLE `Donor` DISABLE KEYS */;
INSERT INTO `Donor` VALUES (1,'A+',70.50,175.30,'123 Elm Street',1,'johndoe','password123'),(2,'B-',65.00,168.20,'456 Pine Street',2,'janesmith','securepass'),(3,'O+',80.20,180.50,'789 Oak Street',3,'robertbrown','pass1234'),(4,'AB-',58.40,160.10,'321 Maple Street',4,'emilywhite','emilypass'),(5,'A-',75.00,172.00,'654 Birch Street',5,'michaeljohnson','mikepass');
/*!40000 ALTER TABLE `Donor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Hospital`
--

DROP TABLE IF EXISTS `Hospital`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Hospital` (
  `HospitalID` int NOT NULL,
  `Name` varchar(255) DEFAULT NULL,
  `Location` varchar(255) DEFAULT NULL,
  `ContactInfo` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`HospitalID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Hospital`
--

LOCK TABLES `Hospital` WRITE;
/*!40000 ALTER TABLE `Hospital` DISABLE KEYS */;
INSERT INTO `Hospital` VALUES (1,'City Hospital','Downtown','123-456-7890'),(2,'General Health Center','Uptown','234-567-8901'),(3,'Saint Mary Hospital','Westside','345-678-9012'),(4,'Metro Clinic','Eastside','456-789-0123'),(5,'HealthFirst Hospital','Suburb','567-890-1234');
/*!40000 ALTER TABLE `Hospital` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Receiver`
--

DROP TABLE IF EXISTS `Receiver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Receiver` (
  `ID` int NOT NULL,
  `BloodType` varchar(10) DEFAULT NULL,
  `Address` varchar(255) DEFAULT NULL,
  `MedicalCondition` text,
  `Username` varchar(50) DEFAULT NULL,
  `Password` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`ID`),
  UNIQUE KEY `Username` (`Username`),
  CONSTRAINT `receiver_ibfk_1` FOREIGN KEY (`ID`) REFERENCES `User` (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Receiver`
--

LOCK TABLES `Receiver` WRITE;
/*!40000 ALTER TABLE `Receiver` DISABLE KEYS */;
INSERT INTO `Receiver` VALUES (1,'A+','789 Elm Street','Anemia','receiver1','recpass1'),(2,'B-','654 Pine Street','Thalassemia','receiver2','recpass2'),(3,'O+','321 Oak Street','Hemophilia','receiver3','recpass3'),(4,'AB-','987 Maple Street','Cancer Treatment','receiver4','recpass4'),(5,'A-','159 Birch Street','Surgery Recovery','receiver5','recpass5');
/*!40000 ALTER TABLE `Receiver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `User`
--

DROP TABLE IF EXISTS `User`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `User` (
  `ID` int NOT NULL,
  `FullName` varchar(255) DEFAULT NULL,
  `Date_of_Birth` date DEFAULT NULL,
  `Contact_Info` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `User`
--

LOCK TABLES `User` WRITE;
/*!40000 ALTER TABLE `User` DISABLE KEYS */;
INSERT INTO `User` VALUES (1,'John Doe','1990-05-14','john.doe@example.com'),(2,'Jane Smith','1985-08-21','jane.smith@example.com'),(3,'Robert Brown','1992-12-03','robert.brown@example.com'),(4,'Emily White','1998-07-19','emily.white@example.com'),(5,'Michael Johnson','1980-02-29','michael.johnson@example.com');
/*!40000 ALTER TABLE `User` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-03-31 21:05:00
