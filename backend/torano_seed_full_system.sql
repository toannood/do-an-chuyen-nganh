-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: torano_shop
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Current Database: `torano_shop`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `torano_shop` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `torano_shop`;

--
-- Table structure for table `authsession`
--

DROP TABLE IF EXISTS `authsession`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `authsession` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_tai_khoan` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdn23ayxvpa5pkfvl8lturanlv` (`token_hash`),
  KEY `FKjulil8a6hrulwg78wuuhrgsqc` (`ma_tai_khoan`),
  CONSTRAINT `FKjulil8a6hrulwg78wuuhrgsqc` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `taikhoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `authsession`
--

LOCK TABLES `authsession` WRITE;
/*!40000 ALTER TABLE `authsession` DISABLE KEYS */;
/*!40000 ALTER TABLE `authsession` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chitietdonhang`
--

DROP TABLE IF EXISTS `chitietdonhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chitietdonhang` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `gia_ban` decimal(38,2) NOT NULL,
  `so_luong` int NOT NULL,
  `chi_tiet_san_pham_id` bigint NOT NULL,
  `ma_don_hang` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_ctdh_ctsp` (`chi_tiet_san_pham_id`),
  KEY `FK_ctdh_donhang` (`ma_don_hang`),
  CONSTRAINT `FK_ctdh_ctsp` FOREIGN KEY (`chi_tiet_san_pham_id`) REFERENCES `chitietsanpham` (`id`),
  CONSTRAINT `FK_ctdh_donhang` FOREIGN KEY (`ma_don_hang`) REFERENCES `donhang` (`ma_don_hang`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chitietdonhang`
--

LOCK TABLES `chitietdonhang` WRITE;
/*!40000 ALTER TABLE `chitietdonhang` DISABLE KEYS */;
INSERT INTO `chitietdonhang` VALUES (1,359000.00,2,1,1),(2,450000.00,1,15,1),(3,550000.00,1,20,2),(4,399000.00,2,30,3),(5,420000.00,1,45,3),(6,350000.00,1,55,4),(7,299000.00,3,65,5),(8,650000.00,1,75,6),(9,480000.00,1,80,6),(10,450000.00,2,90,7),(11,520000.00,1,105,8),(12,380000.00,1,115,9),(13,350000.00,1,120,9),(14,499000.00,2,130,10),(15,750000.00,1,140,11),(16,420000.00,1,150,12),(17,450000.00,1,160,12),(18,399000.00,2,170,13),(19,550000.00,1,180,14),(20,620000.00,1,190,15),(21,350000.00,1,195,15),(22,450000.00,1,210,16),(23,350000.00,2,220,17),(24,480000.00,1,230,18),(25,450000.00,1,235,18),(26,550000.00,2,250,19),(27,399000.00,1,260,20),(28,450000.00,2,270,21),(29,520000.00,1,285,22),(30,350000.00,1,300,23),(31,420000.00,1,305,23),(32,450000.00,1,320,24),(33,480000.00,2,340,25);
/*!40000 ALTER TABLE `chitietdonhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chitietgiohang`
--

DROP TABLE IF EXISTS `chitietgiohang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chitietgiohang` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `so_luong_mua` int NOT NULL,
  `chi_tiet_san_pham_id` bigint NOT NULL,
  `ma_gio_hang` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_ctgh_ctsp` (`chi_tiet_san_pham_id`),
  KEY `FK_ctgh_giohang` (`ma_gio_hang`),
  CONSTRAINT `FK_ctgh_ctsp` FOREIGN KEY (`chi_tiet_san_pham_id`) REFERENCES `chitietsanpham` (`id`),
  CONSTRAINT `FK_ctgh_giohang` FOREIGN KEY (`ma_gio_hang`) REFERENCES `giohang` (`ma_gio_hang`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chitietgiohang`
--

LOCK TABLES `chitietgiohang` WRITE;
/*!40000 ALTER TABLE `chitietgiohang` DISABLE KEYS */;
INSERT INTO `chitietgiohang` VALUES (1,2,1,1),(2,1,15,1),(3,1,22,2),(4,2,35,3),(5,1,50,4),(6,1,68,5),(7,1,85,6),(8,1,399,7),(9,3,381,7),(10,3,146,7),(12,1,398,7);
/*!40000 ALTER TABLE `chitietgiohang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chitietkhuyenmai`
--

DROP TABLE IF EXISTS `chitietkhuyenmai`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chitietkhuyenmai` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sale` decimal(38,2) DEFAULT NULL,
  `ma_khuyen_mai` bigint NOT NULL,
  `ma_san_pham` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_ctkm_khuyenmai` (`ma_khuyen_mai`),
  KEY `FK_ctkm_sanpham` (`ma_san_pham`),
  CONSTRAINT `FK_ctkm_khuyenmai` FOREIGN KEY (`ma_khuyen_mai`) REFERENCES `khuyenmai` (`ma_khuyen_mai`),
  CONSTRAINT `FK_ctkm_sanpham` FOREIGN KEY (`ma_san_pham`) REFERENCES `sanpham` (`ma_san_pham`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chitietkhuyenmai`
--

LOCK TABLES `chitietkhuyenmai` WRITE;
/*!40000 ALTER TABLE `chitietkhuyenmai` DISABLE KEYS */;
INSERT INTO `chitietkhuyenmai` VALUES (1,20.00,1,1),(2,20.00,1,2),(3,20.00,1,3),(4,20.00,1,4),(5,20.00,1,5),(6,15.00,2,6),(7,15.00,2,7),(8,15.00,2,8),(9,15.00,2,9),(10,15.00,2,10);
/*!40000 ALTER TABLE `chitietkhuyenmai` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chitietsanpham`
--

DROP TABLE IF EXISTS `chitietsanpham`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chitietsanpham` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `don_gia` decimal(38,2) DEFAULT NULL,
  `so_luong_ton` int DEFAULT NULL,
  `tinh_trang` enum('DANG_BAN','NGUNG_KINH_DOANH') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_kich_thuoc` bigint NOT NULL,
  `ma_mau` bigint NOT NULL,
  `ma_san_pham` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_ctsp_kichthuoc` (`ma_kich_thuoc`),
  KEY `FK_ctsp_mau` (`ma_mau`),
  KEY `FK_ctsp_sanpham` (`ma_san_pham`),
  CONSTRAINT `FK_ctsp_kichthuoc` FOREIGN KEY (`ma_kich_thuoc`) REFERENCES `kichthuoc` (`ma_kich_thuoc`),
  CONSTRAINT `FK_ctsp_mau` FOREIGN KEY (`ma_mau`) REFERENCES `mau` (`ma_mau`),
  CONSTRAINT `FK_ctsp_sanpham` FOREIGN KEY (`ma_san_pham`) REFERENCES `sanpham` (`ma_san_pham`)
) ENGINE=InnoDB AUTO_INCREMENT=429 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chitietsanpham`
--

LOCK TABLES `chitietsanpham` WRITE;
/*!40000 ALTER TABLE `chitietsanpham` DISABLE KEYS */;
INSERT INTO `chitietsanpham` VALUES (1,449000.00,79,'DANG_BAN',1,1,1),(2,449000.00,193,'DANG_BAN',2,1,1),(3,449000.00,239,'DANG_BAN',3,1,1),(4,449000.00,96,'DANG_BAN',4,1,1),(5,449000.00,36,'DANG_BAN',5,1,1),(6,449000.00,181,'DANG_BAN',1,2,1),(7,449000.00,377,'DANG_BAN',2,2,1),(8,449000.00,413,'DANG_BAN',3,2,1),(9,449000.00,347,'DANG_BAN',4,2,1),(10,449000.00,169,'DANG_BAN',5,2,1),(11,449000.00,137,'DANG_BAN',1,3,1),(12,449000.00,302,'DANG_BAN',2,3,1),(13,449000.00,291,'DANG_BAN',3,3,1),(14,449000.00,298,'DANG_BAN',4,3,1),(15,449000.00,117,'DANG_BAN',5,3,1),(16,449000.00,237,'DANG_BAN',1,4,1),(17,449000.00,430,'DANG_BAN',2,4,1),(18,449000.00,496,'DANG_BAN',3,4,1),(19,449000.00,164,'DANG_BAN',4,4,1),(20,449000.00,43,'DANG_BAN',5,4,1),(21,449000.00,36,'DANG_BAN',1,5,2),(22,449000.00,15,'DANG_BAN',2,5,2),(23,449000.00,10,'DANG_BAN',3,5,2),(24,449000.00,24,'DANG_BAN',4,5,2),(25,449000.00,10,'DANG_BAN',5,5,2),(26,449000.00,38,'DANG_BAN',1,6,2),(27,449000.00,32,'DANG_BAN',2,6,2),(28,449000.00,19,'DANG_BAN',3,6,2),(29,449000.00,5,'DANG_BAN',4,6,2),(30,449000.00,1,'DANG_BAN',5,6,2),(31,449000.00,25,'DANG_BAN',1,4,2),(32,449000.00,18,'DANG_BAN',2,4,2),(33,449000.00,38,'DANG_BAN',3,4,2),(34,449000.00,1,'DANG_BAN',4,4,2),(35,449000.00,1,'DANG_BAN',5,4,2),(36,449000.00,18,'DANG_BAN',1,3,2),(37,449000.00,32,'DANG_BAN',2,3,2),(38,449000.00,17,'DANG_BAN',3,3,2),(39,449000.00,30,'DANG_BAN',4,3,2),(40,449000.00,4,'DANG_BAN',5,3,2),(41,449000.00,68,'DANG_BAN',1,2,2),(42,449000.00,17,'DANG_BAN',2,2,2),(43,449000.00,72,'DANG_BAN',3,2,2),(44,449000.00,30,'DANG_BAN',4,2,2),(45,449000.00,18,'DANG_BAN',5,2,2),(46,449000.00,58,'DANG_BAN',1,7,2),(47,449000.00,53,'DANG_BAN',2,7,2),(48,449000.00,50,'DANG_BAN',3,7,2),(49,449000.00,72,'DANG_BAN',4,7,2),(50,449000.00,12,'DANG_BAN',5,7,2),(51,650000.00,2,'DANG_BAN',1,8,3),(52,650000.00,2,'DANG_BAN',2,8,3),(53,650000.00,1,'DANG_BAN',3,8,3),(54,650000.00,25,'DANG_BAN',4,8,3),(55,650000.00,9,'DANG_BAN',1,2,3),(56,650000.00,17,'DANG_BAN',2,2,3),(57,650000.00,17,'DANG_BAN',3,2,3),(58,650000.00,11,'DANG_BAN',4,2,3),(59,650000.00,8,'DANG_BAN',1,9,3),(60,650000.00,19,'DANG_BAN',2,9,3),(61,650000.00,17,'DANG_BAN',3,9,3),(62,650000.00,12,'DANG_BAN',4,9,3),(63,650000.00,1,'DANG_BAN',1,10,3),(64,650000.00,1,'DANG_BAN',2,10,3),(65,650000.00,1,'DANG_BAN',3,10,3),(66,650000.00,1,'DANG_BAN',4,10,3),(67,650000.00,7,'DANG_BAN',1,3,3),(68,650000.00,17,'DANG_BAN',2,3,3),(69,650000.00,15,'DANG_BAN',3,3,3),(70,650000.00,9,'DANG_BAN',4,3,3),(71,650000.00,12,'DANG_BAN',1,4,3),(72,650000.00,25,'DANG_BAN',2,4,3),(73,650000.00,13,'DANG_BAN',3,4,3),(74,650000.00,7,'DANG_BAN',4,4,3),(75,690000.00,4,'DANG_BAN',1,3,4),(76,690000.00,25,'DANG_BAN',2,3,4),(77,690000.00,7,'DANG_BAN',3,3,4),(78,690000.00,2,'DANG_BAN',4,3,4),(79,690000.00,3,'DANG_BAN',1,2,4),(80,690000.00,14,'DANG_BAN',2,2,4),(81,690000.00,5,'DANG_BAN',3,2,4),(82,690000.00,2,'DANG_BAN',4,2,4),(83,690000.00,25,'DANG_BAN',1,11,4),(84,690000.00,3,'DANG_BAN',2,11,4),(85,690000.00,2,'DANG_BAN',3,11,4),(86,690000.00,2,'DANG_BAN',4,11,4),(87,690000.00,3,'DANG_BAN',1,4,4),(88,690000.00,20,'DANG_BAN',2,4,4),(89,690000.00,22,'DANG_BAN',3,4,4),(90,690000.00,5,'DANG_BAN',4,4,4),(91,650000.00,2,'DANG_BAN',1,12,5),(92,650000.00,1,'DANG_BAN',2,12,5),(93,650000.00,25,'DANG_BAN',3,12,5),(94,650000.00,25,'DANG_BAN',4,12,5),(95,650000.00,2,'DANG_BAN',5,12,5),(96,650000.00,1,'DANG_BAN',1,1,5),(97,650000.00,1,'DANG_BAN',2,1,5),(98,650000.00,1,'DANG_BAN',3,1,5),(99,650000.00,25,'DANG_BAN',4,1,5),(100,650000.00,2,'DANG_BAN',5,1,5),(101,650000.00,1,'DANG_BAN',1,9,5),(102,650000.00,1,'DANG_BAN',2,9,5),(103,650000.00,1,'DANG_BAN',3,9,5),(104,650000.00,25,'DANG_BAN',4,9,5),(105,650000.00,3,'DANG_BAN',5,9,5),(106,650000.00,1,'DANG_BAN',1,4,5),(107,650000.00,3,'DANG_BAN',2,4,5),(108,650000.00,25,'DANG_BAN',3,4,5),(109,650000.00,2,'DANG_BAN',4,4,5),(110,650000.00,7,'DANG_BAN',5,4,5),(111,690000.00,1,'DANG_BAN',1,13,6),(112,690000.00,4,'DANG_BAN',2,13,6),(113,690000.00,6,'DANG_BAN',3,13,6),(114,690000.00,9,'DANG_BAN',4,13,6),(115,690000.00,3,'DANG_BAN',5,13,6),(116,690000.00,2,'DANG_BAN',1,12,6),(117,690000.00,3,'DANG_BAN',2,12,6),(118,690000.00,8,'DANG_BAN',3,12,6),(119,690000.00,6,'DANG_BAN',4,12,6),(120,690000.00,3,'DANG_BAN',5,12,6),(121,690000.00,2,'DANG_BAN',1,1,6),(122,690000.00,3,'DANG_BAN',2,1,6),(123,690000.00,7,'DANG_BAN',3,1,6),(124,690000.00,10,'DANG_BAN',4,1,6),(125,690000.00,6,'DANG_BAN',5,1,6),(126,690000.00,1,'DANG_BAN',1,9,6),(127,690000.00,3,'DANG_BAN',2,9,6),(128,690000.00,1,'DANG_BAN',3,9,6),(129,690000.00,7,'DANG_BAN',4,9,6),(130,690000.00,4,'DANG_BAN',5,9,6),(131,690000.00,25,'DANG_BAN',1,4,6),(132,690000.00,15,'DANG_BAN',2,4,6),(133,690000.00,11,'DANG_BAN',3,4,6),(134,690000.00,13,'DANG_BAN',4,4,6),(135,690000.00,8,'DANG_BAN',5,4,6),(136,550000.00,1,'DANG_BAN',1,14,7),(137,550000.00,25,'DANG_BAN',2,14,7),(138,550000.00,2,'DANG_BAN',3,14,7),(139,550000.00,1,'DANG_BAN',4,14,7),(140,550000.00,1,'DANG_BAN',5,14,7),(141,550000.00,1,'DANG_BAN',1,15,8),(142,550000.00,25,'DANG_BAN',2,15,8),(143,550000.00,25,'DANG_BAN',3,15,8),(144,550000.00,2,'DANG_BAN',4,15,8),(145,550000.00,1,'DANG_BAN',5,15,8),(146,279000.00,31,'DANG_BAN',1,7,9),(147,279000.00,87,'DANG_BAN',2,7,9),(148,279000.00,119,'DANG_BAN',3,7,9),(149,279000.00,108,'DANG_BAN',4,7,9),(150,279000.00,71,'DANG_BAN',5,7,9),(151,279000.00,63,'DANG_BAN',1,16,9),(152,279000.00,157,'DANG_BAN',2,16,9),(153,279000.00,145,'DANG_BAN',3,16,9),(154,279000.00,73,'DANG_BAN',4,16,9),(155,279000.00,56,'DANG_BAN',5,16,9),(156,279000.00,11,'DANG_BAN',1,1,9),(157,279000.00,15,'DANG_BAN',2,1,9),(158,279000.00,66,'DANG_BAN',3,1,9),(159,279000.00,8,'DANG_BAN',4,1,9),(160,279000.00,31,'DANG_BAN',5,1,9),(161,279000.00,42,'DANG_BAN',1,3,9),(162,279000.00,80,'DANG_BAN',2,3,9),(163,279000.00,102,'DANG_BAN',3,3,9),(164,279000.00,113,'DANG_BAN',4,3,9),(165,279000.00,71,'DANG_BAN',5,3,9),(166,279000.00,76,'DANG_BAN',1,2,9),(167,279000.00,295,'DANG_BAN',2,2,9),(168,279000.00,274,'DANG_BAN',3,2,9),(169,279000.00,222,'DANG_BAN',4,2,9),(170,279000.00,155,'DANG_BAN',5,2,9),(171,279000.00,23,'DANG_BAN',1,4,9),(172,279000.00,222,'DANG_BAN',2,4,9),(173,279000.00,225,'DANG_BAN',3,4,9),(174,279000.00,62,'DANG_BAN',4,4,9),(175,279000.00,66,'DANG_BAN',5,4,9),(176,590000.00,3,'DANG_BAN',1,1,10),(177,590000.00,7,'DANG_BAN',2,1,10),(178,590000.00,4,'DANG_BAN',3,1,10),(179,590000.00,5,'DANG_BAN',4,1,10),(180,590000.00,10,'DANG_BAN',1,2,10),(181,590000.00,21,'DANG_BAN',2,2,10),(182,590000.00,9,'DANG_BAN',3,2,10),(183,590000.00,14,'DANG_BAN',4,2,10),(184,590000.00,2,'DANG_BAN',1,4,10),(185,590000.00,3,'DANG_BAN',2,4,10),(186,590000.00,2,'DANG_BAN',3,4,10),(187,590000.00,7,'DANG_BAN',4,4,10),(188,699000.00,6,'DANG_BAN',6,17,11),(189,699000.00,2,'DANG_BAN',7,17,11),(190,699000.00,3,'DANG_BAN',8,17,11),(191,699000.00,2,'DANG_BAN',9,17,11),(192,699000.00,5,'DANG_BAN',10,17,11),(193,699000.00,3,'DANG_BAN',6,2,11),(194,699000.00,11,'DANG_BAN',7,2,11),(195,699000.00,4,'DANG_BAN',8,2,11),(196,699000.00,28,'DANG_BAN',9,2,11),(197,699000.00,8,'DANG_BAN',10,2,11),(198,699000.00,3,'DANG_BAN',6,18,11),(199,699000.00,5,'DANG_BAN',7,18,11),(200,699000.00,4,'DANG_BAN',8,18,11),(201,699000.00,24,'DANG_BAN',9,18,11),(202,699000.00,3,'DANG_BAN',10,18,11),(203,699000.00,10,'DANG_BAN',6,19,11),(204,699000.00,10,'DANG_BAN',7,19,11),(205,699000.00,21,'DANG_BAN',8,19,11),(206,699000.00,19,'DANG_BAN',9,19,11),(207,699000.00,6,'DANG_BAN',10,19,11),(208,699000.00,5,'DANG_BAN',6,1,11),(209,699000.00,9,'DANG_BAN',7,1,11),(210,699000.00,16,'DANG_BAN',8,1,11),(211,699000.00,28,'DANG_BAN',9,1,11),(212,699000.00,9,'DANG_BAN',10,1,11),(213,799000.00,17,'DANG_BAN',6,20,12),(214,799000.00,17,'DANG_BAN',7,20,12),(215,799000.00,25,'DANG_BAN',8,20,12),(216,799000.00,18,'DANG_BAN',9,20,12),(217,799000.00,15,'DANG_BAN',10,20,12),(218,799000.00,13,'DANG_BAN',6,2,12),(219,799000.00,15,'DANG_BAN',7,2,12),(220,799000.00,21,'DANG_BAN',8,2,12),(221,799000.00,16,'DANG_BAN',9,2,12),(222,799000.00,12,'DANG_BAN',10,2,12),(223,749000.00,8,'DANG_BAN',6,20,13),(224,749000.00,14,'DANG_BAN',7,20,13),(225,749000.00,11,'DANG_BAN',8,20,13),(226,749000.00,5,'DANG_BAN',9,20,13),(227,749000.00,2,'DANG_BAN',10,20,13),(228,749000.00,9,'DANG_BAN',6,2,13),(229,749000.00,12,'DANG_BAN',7,2,13),(230,749000.00,18,'DANG_BAN',8,2,13),(231,749000.00,16,'DANG_BAN',9,2,13),(232,749000.00,9,'DANG_BAN',10,2,13),(233,599000.00,1,'DANG_BAN',6,21,14),(234,599000.00,6,'DANG_BAN',7,21,14),(235,599000.00,2,'DANG_BAN',8,21,14),(236,599000.00,4,'DANG_BAN',9,21,14),(237,599000.00,1,'DANG_BAN',10,21,14),(238,599000.00,25,'DANG_BAN',6,2,14),(239,599000.00,2,'DANG_BAN',7,2,14),(240,599000.00,1,'DANG_BAN',8,2,14),(241,599000.00,4,'DANG_BAN',9,2,14),(242,599000.00,25,'DANG_BAN',10,2,14),(243,599000.00,1,'DANG_BAN',6,5,14),(244,599000.00,25,'DANG_BAN',7,5,14),(245,599000.00,1,'DANG_BAN',8,5,14),(246,599000.00,3,'DANG_BAN',9,5,14),(247,599000.00,1,'DANG_BAN',10,5,14),(248,599000.00,2,'DANG_BAN',6,4,14),(249,599000.00,5,'DANG_BAN',7,4,14),(250,599000.00,14,'DANG_BAN',8,4,14),(251,599000.00,7,'DANG_BAN',9,4,14),(252,599000.00,1,'DANG_BAN',10,4,14),(253,749000.00,17,'DANG_BAN',6,5,15),(254,749000.00,24,'DANG_BAN',7,5,15),(255,749000.00,20,'DANG_BAN',8,5,15),(256,749000.00,22,'DANG_BAN',9,5,15),(257,749000.00,15,'DANG_BAN',10,5,15),(258,749000.00,16,'DANG_BAN',6,20,15),(259,749000.00,18,'DANG_BAN',7,20,15),(260,749000.00,29,'DANG_BAN',8,20,15),(261,749000.00,21,'DANG_BAN',9,20,15),(262,749000.00,12,'DANG_BAN',10,20,15),(263,749000.00,11,'DANG_BAN',6,22,15),(264,749000.00,8,'DANG_BAN',7,22,15),(265,749000.00,19,'DANG_BAN',8,22,15),(266,749000.00,16,'DANG_BAN',9,22,15),(267,749000.00,14,'DANG_BAN',10,22,15),(268,499000.00,38,'DANG_BAN',1,17,16),(269,499000.00,30,'DANG_BAN',2,17,16),(270,499000.00,25,'DANG_BAN',3,17,16),(271,499000.00,1,'DANG_BAN',4,17,16),(272,499000.00,32,'DANG_BAN',1,2,16),(273,499000.00,22,'DANG_BAN',2,2,16),(274,499000.00,25,'DANG_BAN',3,2,16),(275,499000.00,1,'DANG_BAN',4,2,16),(276,699000.00,25,'DANG_BAN',6,23,17),(277,699000.00,45,'DANG_BAN',7,23,17),(278,699000.00,25,'DANG_BAN',8,23,17),(279,699000.00,6,'DANG_BAN',9,23,17),(280,699000.00,1,'DANG_BAN',10,23,17),(281,699000.00,25,'DANG_BAN',6,24,18),(282,699000.00,3,'DANG_BAN',7,24,18),(283,699000.00,6,'DANG_BAN',8,24,18),(284,699000.00,17,'DANG_BAN',9,24,18),(285,699000.00,2,'DANG_BAN',10,24,18),(286,599000.00,3,'DANG_BAN',6,25,19),(287,599000.00,2,'DANG_BAN',7,25,19),(288,599000.00,8,'DANG_BAN',8,25,19),(289,599000.00,7,'DANG_BAN',9,25,19),(290,599000.00,12,'DANG_BAN',10,25,19),(291,269000.00,38,'DANG_BAN',1,2,20),(292,269000.00,166,'DANG_BAN',2,2,20),(293,269000.00,226,'DANG_BAN',3,2,20),(294,269000.00,126,'DANG_BAN',4,2,20),(295,269000.00,77,'DANG_BAN',1,13,20),(296,269000.00,316,'DANG_BAN',2,13,20),(297,269000.00,355,'DANG_BAN',3,13,20),(298,269000.00,197,'DANG_BAN',4,13,20),(299,269000.00,175,'DANG_BAN',1,3,20),(300,269000.00,702,'DANG_BAN',2,3,20),(301,269000.00,815,'DANG_BAN',3,3,20),(302,269000.00,415,'DANG_BAN',4,3,20),(303,269000.00,419,'DANG_BAN',1,1,20),(304,269000.00,1230,'DANG_BAN',2,1,20),(305,269000.00,1227,'DANG_BAN',3,1,20),(306,269000.00,619,'DANG_BAN',4,1,20),(307,299000.00,25,'DANG_BAN',1,1,21),(308,299000.00,25,'DANG_BAN',2,1,21),(309,299000.00,25,'DANG_BAN',3,1,21),(310,299000.00,25,'DANG_BAN',4,1,21),(311,299000.00,25,'DANG_BAN',1,2,21),(312,299000.00,25,'DANG_BAN',2,2,21),(313,299000.00,25,'DANG_BAN',3,2,21),(314,299000.00,25,'DANG_BAN',4,2,21),(315,299000.00,4,'DANG_BAN',1,26,21),(316,299000.00,25,'DANG_BAN',2,26,21),(317,299000.00,25,'DANG_BAN',3,26,21),(318,299000.00,25,'DANG_BAN',4,26,21),(319,350000.00,25,'DANG_BAN',6,5,22),(320,350000.00,25,'DANG_BAN',7,5,22),(321,350000.00,25,'DANG_BAN',8,5,22),(322,350000.00,25,'DANG_BAN',9,5,22),(323,350000.00,25,'DANG_BAN',10,5,22),(324,350000.00,14,'DANG_BAN',6,2,22),(325,350000.00,22,'DANG_BAN',7,2,22),(326,350000.00,16,'DANG_BAN',8,2,22),(327,350000.00,1,'DANG_BAN',9,2,22),(328,350000.00,25,'DANG_BAN',10,2,22),(329,1399000.00,25,'DANG_BAN',1,2,23),(330,1399000.00,25,'DANG_BAN',2,2,23),(331,1399000.00,1,'DANG_BAN',3,2,23),(332,1399000.00,1,'DANG_BAN',4,2,23),(333,1399000.00,5,'DANG_BAN',1,22,23),(334,1399000.00,10,'DANG_BAN',2,22,23),(335,1399000.00,1,'DANG_BAN',3,22,23),(336,1399000.00,3,'DANG_BAN',4,22,23),(337,1299000.00,144,'DANG_BAN',1,20,24),(338,1299000.00,255,'DANG_BAN',2,20,24),(339,1299000.00,194,'DANG_BAN',3,20,24),(340,1299000.00,135,'DANG_BAN',4,20,24),(341,1299000.00,533,'DANG_BAN',1,2,24),(342,1299000.00,923,'DANG_BAN',2,2,24),(343,1299000.00,754,'DANG_BAN',3,2,24),(344,1299000.00,420,'DANG_BAN',4,2,24),(345,1299000.00,373,'DANG_BAN',1,27,24),(346,1299000.00,424,'DANG_BAN',2,27,24),(347,1299000.00,422,'DANG_BAN',3,27,24),(348,1299000.00,240,'DANG_BAN',4,27,24),(349,599000.00,8,'DANG_BAN',1,28,25),(350,599000.00,25,'DANG_BAN',1,3,25),(351,599000.00,19,'DANG_BAN',2,28,25),(352,599000.00,25,'DANG_BAN',2,3,25),(353,599000.00,73,'DANG_BAN',3,28,25),(354,599000.00,25,'DANG_BAN',3,3,25),(355,599000.00,87,'DANG_BAN',4,28,25),(356,599000.00,25,'DANG_BAN',4,3,25),(357,599000.00,8,'DANG_BAN',1,29,25),(358,599000.00,25,'DANG_BAN',1,30,25),(359,599000.00,25,'DANG_BAN',2,29,25),(360,599000.00,25,'DANG_BAN',2,30,25),(361,599000.00,25,'DANG_BAN',3,29,25),(362,599000.00,25,'DANG_BAN',3,30,25),(363,599000.00,20,'DANG_BAN',4,29,25),(364,599000.00,25,'DANG_BAN',4,30,25),(365,599000.00,149,'DANG_BAN',1,31,25),(366,599000.00,25,'DANG_BAN',1,32,25),(367,599000.00,236,'DANG_BAN',2,31,25),(368,599000.00,25,'DANG_BAN',2,32,25),(369,599000.00,291,'DANG_BAN',3,31,25),(370,599000.00,25,'DANG_BAN',3,32,25),(371,599000.00,136,'DANG_BAN',4,31,25),(372,599000.00,25,'DANG_BAN',4,32,25),(373,599000.00,4,'DANG_BAN',1,27,25),(374,599000.00,5,'DANG_BAN',2,27,25),(375,599000.00,28,'DANG_BAN',3,27,25),(376,599000.00,32,'DANG_BAN',4,27,25),(377,599000.00,24,'DANG_BAN',1,2,25),(378,599000.00,61,'DANG_BAN',2,2,25),(379,599000.00,273,'DANG_BAN',3,2,25),(380,599000.00,249,'DANG_BAN',4,2,25),(381,1399000.00,19,'DANG_BAN',1,1,26),(382,1399000.00,32,'DANG_BAN',2,1,26),(383,1399000.00,33,'DANG_BAN',3,1,26),(384,1399000.00,15,'DANG_BAN',4,1,26),(385,1399000.00,1,'DANG_BAN',1,2,26),(386,1399000.00,3,'DANG_BAN',2,2,26),(387,1399000.00,25,'DANG_BAN',3,2,26),(388,1399000.00,4,'DANG_BAN',4,2,26),(389,1399000.00,5,'DANG_BAN',1,20,26),(390,1399000.00,4,'DANG_BAN',2,20,26),(391,1399000.00,15,'DANG_BAN',3,20,26),(392,1399000.00,1,'DANG_BAN',4,20,26),(393,1399000.00,3,'DANG_BAN',1,33,26),(394,1399000.00,7,'DANG_BAN',2,33,26),(395,1399000.00,12,'DANG_BAN',3,33,26),(396,1399000.00,2,'DANG_BAN',4,33,26),(397,599000.00,6,'DANG_BAN',11,34,27),(398,699000.00,8,'DANG_BAN',11,2,28),(399,490000.00,15,'DANG_BAN',6,3,29),(400,490000.00,16,'DANG_BAN',7,3,29),(401,490000.00,26,'DANG_BAN',8,3,29),(402,490000.00,10,'DANG_BAN',9,3,29),(403,490000.00,12,'DANG_BAN',10,3,29),(404,490000.00,15,'DANG_BAN',6,7,29),(405,490000.00,19,'DANG_BAN',7,7,29),(406,490000.00,29,'DANG_BAN',8,7,29),(407,490000.00,19,'DANG_BAN',9,7,29),(408,490000.00,12,'DANG_BAN',10,7,29),(409,449000.00,11,'DANG_BAN',6,2,30),(410,449000.00,18,'DANG_BAN',7,2,30),(411,449000.00,18,'DANG_BAN',8,2,30),(412,449000.00,18,'DANG_BAN',9,2,30),(413,449000.00,10,'DANG_BAN',10,2,30),(414,449000.00,8,'DANG_BAN',6,13,30),(415,449000.00,5,'DANG_BAN',7,13,30),(416,449000.00,5,'DANG_BAN',8,13,30),(417,449000.00,10,'DANG_BAN',9,13,30),(418,449000.00,2,'DANG_BAN',10,13,30),(419,449000.00,17,'DANG_BAN',6,10,30),(420,449000.00,24,'DANG_BAN',7,10,30),(421,449000.00,17,'DANG_BAN',8,10,30),(422,449000.00,15,'DANG_BAN',9,10,30),(423,449000.00,9,'DANG_BAN',10,10,30),(424,449000.00,7,'DANG_BAN',6,27,30),(425,449000.00,15,'DANG_BAN',7,27,30),(426,449000.00,7,'DANG_BAN',8,27,30),(427,449000.00,16,'DANG_BAN',9,27,30),(428,449000.00,11,'DANG_BAN',10,27,30);
/*!40000 ALTER TABLE `chitietsanpham` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `danhmuc`
--

DROP TABLE IF EXISTS `danhmuc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `danhmuc` (
  `ma_danh_muc` bigint NOT NULL AUTO_INCREMENT,
  `ten_danh_muc` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_danh_muc`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `danhmuc`
--

LOCK TABLES `danhmuc` WRITE;
/*!40000 ALTER TABLE `danhmuc` DISABLE KEYS */;
INSERT INTO `danhmuc` VALUES (1,'Áo Polo'),(2,'Áo Sơ Mi'),(3,'Áo Thun'),(4,'Quần Âu'),(5,'Quần Kaki & Khác'),(6,'Quần Jeans'),(7,'Quần Shorts'),(8,'Áo Khoác & Áo Thu Đông'),(9,'Phụ Kiện'),(10,'Thời Trang Nam');
/*!40000 ALTER TABLE `danhmuc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `diachi`
--

DROP TABLE IF EXISTS `diachi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diachi` (
  `ma_dia_chi` bigint NOT NULL AUTO_INCREMENT,
  `dia_chi_cu_the` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_khach_hang` bigint NOT NULL,
  PRIMARY KEY (`ma_dia_chi`),
  KEY `FK_diachi_khachhang` (`ma_khach_hang`),
  CONSTRAINT `FK_diachi_khachhang` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khachhang` (`ma_khach_hang`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `diachi`
--

LOCK TABLES `diachi` WRITE;
/*!40000 ALTER TABLE `diachi` DISABLE KEYS */;
INSERT INTO `diachi` VALUES (1,'Số 18 Phố Tràng Tiền, Phường Tràng Tiền, Quận Hoàn Kiếm, Hà Nội',1),(2,'Tòa Charmvit Tower, 117 Trần Duy Hưng, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội',1),(3,'Số 45 Lê Duẩn, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh',2),(4,'Chung cư Landmark 81, 720A Điện Biên Phủ, Phường 22, Quận Bình Thạnh, TP. Hồ Chí Minh',2),(5,'Số 120 Nguyễn Văn Linh, Phường Nam Dương, Quận Hải Châu, Đà Nẵng',3),(6,'Số 88 Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội',4),(7,'Số 250 Nguyễn Thị Minh Khai, Phường 6, Quận 3, TP. Hồ Chí Minh',5),(8,'Số 68 Bạch Đằng, Phường Thạch Thang, Quận Hải Châu, Đà Nẵng',6);
/*!40000 ALTER TABLE `diachi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donhang`
--

DROP TABLE IF EXISTS `donhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donhang` (
  `ma_don_hang` bigint NOT NULL AUTO_INCREMENT,
  `ghi_chu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngay_lap` datetime(6) NOT NULL,
  `thanh_tien` decimal(38,2) NOT NULL,
  `trang_thai` enum('CHO_XAC_NHAN','DANG_GIAO','DANG_XU_LY','DA_HUY','HOAN_THANH') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `trang_thai_thanh_toan` enum('CHUA_THANH_TOAN','DA_THANH_TOAN','HOAN_TIEN') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_dia_chi` bigint NOT NULL,
  `ma_giam_gia` bigint DEFAULT NULL,
  `ma_khach_hang` bigint NOT NULL,
  `ma_nhan_vien` bigint DEFAULT NULL,
  `ma_phuong_thuc_thanh_toan` bigint NOT NULL,
  `ma_phuong_thuc_van_chuyen` bigint NOT NULL,
  PRIMARY KEY (`ma_don_hang`),
  KEY `FK_donhang_diachi` (`ma_dia_chi`),
  KEY `FK_donhang_giamgia` (`ma_giam_gia`),
  KEY `FK_donhang_khachhang` (`ma_khach_hang`),
  KEY `FK_donhang_nhanvien` (`ma_nhan_vien`),
  KEY `FK_donhang_pttt` (`ma_phuong_thuc_thanh_toan`),
  KEY `FK_donhang_ptvc` (`ma_phuong_thuc_van_chuyen`),
  CONSTRAINT `FK_donhang_diachi` FOREIGN KEY (`ma_dia_chi`) REFERENCES `diachi` (`ma_dia_chi`),
  CONSTRAINT `FK_donhang_giamgia` FOREIGN KEY (`ma_giam_gia`) REFERENCES `giamgia` (`ma_giam_gia`),
  CONSTRAINT `FK_donhang_khachhang` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khachhang` (`ma_khach_hang`),
  CONSTRAINT `FK_donhang_nhanvien` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhanvien` (`ma_nhan_vien`),
  CONSTRAINT `FK_donhang_pttt` FOREIGN KEY (`ma_phuong_thuc_thanh_toan`) REFERENCES `phuongthucthanhtoan` (`ma_phuong_thuc_thanh_toan`),
  CONSTRAINT `FK_donhang_ptvc` FOREIGN KEY (`ma_phuong_thuc_van_chuyen`) REFERENCES `phuongthucvanchuyen` (`ma_phuong_thuc_van_chuyen`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donhang`
--

LOCK TABLES `donhang` WRITE;
/*!40000 ALTER TABLE `donhang` DISABLE KEYS */;
INSERT INTO `donhang` VALUES (1,'Giao giờ hành chính','2026-10-12 09:15:20.000000',1198000.00,'HOAN_THANH','DA_THANH_TOAN',1,NULL,1,1,1,1),(2,'Giao lên lễ tân','2026-10-14 14:22:10.000000',545000.00,'HOAN_THANH','DA_THANH_TOAN',3,1,2,2,2,2),(3,'Gọi trước khi giao','2026-10-17 11:05:45.000000',1198000.00,'HOAN_THANH','DA_THANH_TOAN',5,2,3,1,3,1),(4,'Đóng gói cẩn thận','2026-10-19 16:40:00.000000',375000.00,'HOAN_THANH','DA_THANH_TOAN',6,NULL,4,2,1,3),(5,'Giao buổi sáng','2026-10-22 08:30:15.000000',897000.00,'HOAN_THANH','DA_THANH_TOAN',7,3,5,1,2,1),(6,'Khách nhận tại nhà','2026-10-25 10:18:22.000000',1180000.00,'HOAN_THANH','DA_THANH_TOAN',8,NULL,6,2,4,2),(7,'Giao tầng 5','2026-10-27 15:55:30.000000',840000.00,'HOAN_THANH','DA_THANH_TOAN',2,1,1,1,1,1),(8,'Kiểm tra hàng trước khi nhận','2026-10-29 19:20:10.000000',550000.00,'HOAN_THANH','DA_THANH_TOAN',4,NULL,2,2,3,1),(9,'Hàng dễ xước','2026-10-31 13:45:00.000000',705000.00,'HOAN_THANH','DA_THANH_TOAN',5,2,3,1,2,3),(10,'Để trước cửa nếu vắng nhà','2026-11-01 09:10:00.000000',1028000.00,'HOAN_THANH','DA_THANH_TOAN',6,NULL,4,2,1,1),(11,'Đơn quà tặng','2026-11-02 11:35:18.000000',650000.00,'HOAN_THANH','DA_THANH_TOAN',7,6,5,1,4,2),(12,'Giao trong tuần','2026-11-03 14:50:40.000000',900000.00,'HOAN_THANH','DA_THANH_TOAN',8,NULL,6,2,2,1),(13,'Đang vận chuyển từ kho HN','2026-11-04 10:05:00.000000',748200.00,'DANG_GIAO','DA_THANH_TOAN',1,1,1,1,2,1),(14,'Shipper thu hộ COD','2026-11-05 16:15:30.000000',580000.00,'DANG_GIAO','CHUA_THANH_TOAN',3,NULL,2,2,1,1),(15,'Giao hỏa tốc trong ngày','2026-11-06 08:45:12.000000',990000.00,'DANG_GIAO','DA_THANH_TOAN',5,3,3,1,3,2),(16,'Giao giờ hành chính','2026-11-06 17:30:00.000000',475000.00,'DANG_GIAO','CHUA_THANH_TOAN',6,NULL,4,2,1,3),(17,'Giao trước 17h','2026-11-07 10:20:45.000000',680000.00,'DANG_GIAO','DA_THANH_TOAN',7,2,5,1,2,1),(18,'Đang đóng gói tại kho','2026-11-07 15:10:00.000000',960000.00,'DANG_XU_LY','DA_THANH_TOAN',8,NULL,6,2,3,1),(19,'Chờ in phiếu gửi','2026-11-08 09:00:15.000000',1040000.00,'DANG_XU_LY','DA_THANH_TOAN',2,1,1,1,4,2),(20,'Khách đặt qua web','2026-11-08 14:40:20.000000',429000.00,'CHO_XAC_NHAN','CHUA_THANH_TOAN',3,NULL,2,NULL,1,1),(21,'Cần gọi xác nhận size','2026-11-09 08:25:30.000000',930000.00,'CHO_XAC_NHAN','CHUA_THANH_TOAN',5,NULL,3,NULL,1,1),(22,'Đơn mới đặt chiều nay','2026-11-09 16:50:10.000000',515000.00,'CHO_XAC_NHAN','CHUA_THANH_TOAN',6,3,4,NULL,1,3),(23,'Đơn mới phát sinh sáng nay','2026-11-10 10:15:00.000000',800000.00,'CHO_XAC_NHAN','CHUA_THANH_TOAN',7,NULL,5,NULL,1,1),(24,'Khách đổi ý không lấy nữa','2026-10-18 11:20:00.000000',480000.00,'DA_HUY','CHUA_THANH_TOAN',8,NULL,6,1,1,1),(25,'Hết size quần khách yêu cầu - đã hoàn tiền','2026-10-26 15:30:00.000000',940000.00,'DA_HUY','HOAN_TIEN',1,2,1,2,3,1);
/*!40000 ALTER TABLE `donhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `giamgia`
--

DROP TABLE IF EXISTS `giamgia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `giamgia` (
  `ma_giam_gia` bigint NOT NULL AUTO_INCREMENT,
  `gia_tri_giam` decimal(38,2) DEFAULT NULL,
  `loai_hinh_giam_gia` enum('GIA_TRI','PHAN_TRAM') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngay_bat_dau` datetime(6) DEFAULT NULL,
  `ngay_ket_thuc` datetime(6) DEFAULT NULL,
  `don_hang_toi_thieu` decimal(38,2) DEFAULT NULL,
  `ma_code` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `so_luong` int DEFAULT NULL,
  PRIMARY KEY (`ma_giam_gia`),
  UNIQUE KEY `UKfadbkjlqskds37yxx6t5bk75y` (`ma_code`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `giamgia`
--

LOCK TABLES `giamgia` WRITE;
/*!40000 ALTER TABLE `giamgia` DISABLE KEYS */;
INSERT INTO `giamgia` VALUES (1,10.00,'PHAN_TRAM','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',500000.00,'TORANOGIAMGIA10',50),(2,50000.00,'GIA_TRI','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',400000.00,'TORANO50K',100),(3,30000.00,'GIA_TRI','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',300000.00,'TORANO30K',100),(4,100000.00,'GIA_TRI','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',800000.00,'TORANO100K',30),(5,20000.00,'GIA_TRI','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',200000.00,'TORANO20K',100),(6,20.00,'PHAN_TRAM','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',600000.00,'TORANOGIAMGIA20',30),(7,50.00,'PHAN_TRAM','2026-01-01 00:00:00.000000','2026-12-31 23:59:59.000000',1000000.00,'TORANOGIAMGIA50',10),(8,20000.00,'GIA_TRI','2027-01-01 00:00:00.000000','2027-12-31 23:59:59.000000',200000.00,'TORANO2027',100),(9,20000.00,'GIA_TRI','2026-01-01 00:00:00.000000','2026-10-31 23:59:59.000000',200000.00,'TORANOHETHAN',100);
/*!40000 ALTER TABLE `giamgia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `giohang`
--

DROP TABLE IF EXISTS `giohang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `giohang` (
  `ma_gio_hang` bigint NOT NULL AUTO_INCREMENT,
  `tong_tien` decimal(38,2) NOT NULL,
  `ma_khach_hang` bigint NOT NULL,
  PRIMARY KEY (`ma_gio_hang`),
  KEY `FK_giohang_khachhang` (`ma_khach_hang`),
  CONSTRAINT `FK_giohang_khachhang` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khachhang` (`ma_khach_hang`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `giohang`
--

LOCK TABLES `giohang` WRITE;
/*!40000 ALTER TABLE `giohang` DISABLE KEYS */;
INSERT INTO `giohang` VALUES (1,1077000.00,1),(2,450000.00,2),(3,850000.00,3),(4,380000.00,4),(5,550000.00,5),(6,420000.00,6),(7,6097450.00,7),(8,0.00,8);
/*!40000 ALTER TABLE `giohang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hinhanh`
--

DROP TABLE IF EXISTS `hinhanh`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hinhanh` (
  `ma_anh` bigint NOT NULL AUTO_INCREMENT,
  `duong_dan` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_anh` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_san_pham` bigint NOT NULL,
  PRIMARY KEY (`ma_anh`),
  KEY `FK_hinhanh_sanpham` (`ma_san_pham`),
  CONSTRAINT `FK_hinhanh_sanpham` FOREIGN KEY (`ma_san_pham`) REFERENCES `sanpham` (`ma_san_pham`)
) ENGINE=InnoDB AUTO_INCREMENT=151 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hinhanh`
--

LOCK TABLES `hinhanh` WRITE;
/*!40000 ALTER TABLE `hinhanh` DISABLE KEYS */;
INSERT INTO `hinhanh` VALUES (1,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052318/torano_products/f1f9ptpvb4bgrzvfnd2r.png','Áo polo trơn bo kẻ HSTP904',1),(2,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052320/torano_products/wcccajo0xv5yb9pn5xeo.jpg','Áo polo trơn bo kẻ HSTP904',1),(3,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052320/torano_products/vn5t1xa6xvozhlmot4c3.jpg','Áo polo trơn bo kẻ HSTP904',1),(4,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052319/torano_products/wuy8nfymdmgk1qoauuni.jpg','Áo polo trơn bo kẻ HSTP904',1),(5,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052319/torano_products/pqcydre9uaektekx5wyw.jpg','Áo polo trơn bo kẻ HSTP904',1),(6,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052318/torano_products/nkrb8v6wtyoivuc4agdd.png','Áo polo dán seamless HSTP391',2),(7,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052321/torano_products/qqr88ho9pm2rqdj2d7ia.png','Áo polo dán seamless HSTP391',2),(8,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052321/torano_products/uobmmlubyudzcjrj84dz.jpg','Áo polo dán seamless HSTP391',2),(9,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052321/torano_products/viw9xes1gtjkdzrupesh.jpg','Áo polo dán seamless HSTP391',2),(10,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052322/torano_products/rwo8umvj24qd3vl9lyl1.jpg','Áo polo dán seamless HSTP391',2),(11,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052322/torano_products/gflscibbo0jw8lkkycv4.png','Áo polo dán seamless HSTP305',3),(12,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052324/torano_products/hgfskj5jipuaktznnqwl.jpg','Áo polo dán seamless HSTP305',3),(13,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052324/torano_products/dkehrsdgy0kuo6lg7rph.jpg','Áo polo dán seamless HSTP305',3),(14,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052325/torano_products/xwwlt200t2klkpr060e1.jpg','Áo polo dán seamless HSTP305',3),(15,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052326/torano_products/mzlzhjbuaaaq4ltou0hl.jpg','Áo polo dán seamless HSTP305',3),(16,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052324/torano_products/thpkyu9xzz5emsk8u5nf.png','Áo polo dán seamless HSTP307',4),(17,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052325/torano_products/wdrdbwawoqmwgittpper.jpg','Áo polo dán seamless HSTP307',4),(18,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052327/torano_products/uinkf0rmnfdvja3pze2a.jpg','Áo polo dán seamless HSTP307',4),(19,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052327/torano_products/if7y4ssy0mbnbdaw7vak.jpg','Áo polo dán seamless HSTP307',4),(20,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052328/torano_products/d53mz3v7r1v7xtl9bfqo.jpg','Áo polo dán seamless HSTP307',4),(21,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052327/torano_products/eumg7jtq4pzvpcckzbjv.png','Sơ mi ngắn tay trơn HSTB301',5),(22,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052328/torano_products/b23gcfkwmbp8dkn7elvi.jpg','Sơ mi ngắn tay trơn HSTB301',5),(23,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052328/torano_products/mfug4krppo35lmwvqljs.jpg','Sơ mi ngắn tay trơn HSTB301',5),(24,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052329/torano_products/fvl5wlgt6boxmh1agdis.jpg','Sơ mi ngắn tay trơn HSTB301',5),(25,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052329/torano_products/kyadeuorw2ulqe3e9d0r.jpg','Sơ mi ngắn tay trơn HSTB301',5),(26,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052330/torano_products/ortpxkwc83haccaim2hu.png','Sơ mi dài tay trơn HATB301',6),(27,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052331/torano_products/daagdagmojnzl97aggw7.jpg','Sơ mi dài tay trơn HATB301',6),(28,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052331/torano_products/r2eme3kajuwo3vnaiygn.jpg','Sơ mi dài tay trơn HATB301',6),(29,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052330/torano_products/epz6hj84wmwomupiswjz.jpg','Sơ mi dài tay trơn HATB301',6),(30,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052332/torano_products/cheti6s86jjtzhro1wyw.jpg','Sơ mi dài tay trơn HATB301',6),(31,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052332/torano_products/rwc8xidvxbjdzm2uendr.png','Sơ mi ngắn tay họa tiết HSTB808',7),(32,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052333/torano_products/aig8689iw3wyc6kgynv2.jpg','Sơ mi ngắn tay họa tiết HSTB808',7),(33,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052333/torano_products/tjckvh3wk2wqltttuuly.jpg','Sơ mi ngắn tay họa tiết HSTB808',7),(34,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052334/torano_products/obnxnkq2fakvlye85wnj.jpg','Sơ mi ngắn tay họa tiết HSTB808',7),(35,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052334/torano_products/ctkegsv0ul4n4n0mjdgy.jpg','Sơ mi ngắn tay họa tiết HSTB808',7),(36,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052334/torano_products/cdrmovmnuqq6pb1eq8jo.png','Sơ mi ngắn tay họa tiết HSTB803',8),(37,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052336/torano_products/yqhcxjlkjifnscccijvu.jpg','Sơ mi ngắn tay họa tiết HSTB803',8),(38,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052336/torano_products/lhquniifpkkgya0y2xfx.jpg','Sơ mi ngắn tay họa tiết HSTB803',8),(39,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052337/torano_products/wm2qih4iznf3mj6icdmc.jpg','Sơ mi ngắn tay họa tiết HSTB803',8),(40,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052337/torano_products/hdvwx7yquoskwzqkzzlz.jpg','Sơ mi ngắn tay họa tiết HSTB803',8),(41,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052336/torano_products/nweb4rvxbh4shhm8wvwv.png','Áo Tshirt active HSTS902',9),(42,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052338/torano_products/du3z0lnonbie6idvld7m.jpg','Áo Tshirt active HSTS902',9),(43,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052340/torano_products/zg6sndplpr1pmkbemdqo.jpg','Áo Tshirt active HSTS902',9),(44,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052340/torano_products/naxsx0fv3x8opuxcaulq.jpg','Áo Tshirt active HSTS902',9),(45,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052340/torano_products/to54smmtrzvsz00honrk.jpg','Áo Tshirt active HSTS902',9),(46,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052339/torano_products/vos8oozx95bnm1liyuf3.png','Áo Tshirt dán seamless HSTS301',10),(47,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052339/torano_products/xccb7u02fnmjbvq1fq9p.jpg','Áo Tshirt dán seamless HSTS301',10),(48,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052342/torano_products/ba5mwshdzzxtwlf6xh42.jpg','Áo Tshirt dán seamless HSTS301',10),(49,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052342/torano_products/hzahuubarowlqoeobey6.jpg','Áo Tshirt dán seamless HSTS301',10),(50,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052343/torano_products/gssy7ic3naf6d6dpghqq.jpg','Áo Tshirt dán seamless HSTS301',10),(51,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052343/torano_products/ji9nyvfbiorhjcoqdvda.png','Quần âu smart HABF801',11),(52,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052342/torano_products/ydnzolqsvfkgjjirqdza.jpg','Quần âu smart HABF801',11),(53,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052342/torano_products/erjagregrkh8thgi6hmh.jpg','Quần âu smart HABF801',11),(54,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052344/torano_products/cnn5drp0ybyjeqv3aa7z.jpg','Quần âu smart HABF801',11),(55,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052345/torano_products/uiz0vqwriphxv8nfbdpg.jpg','Quần âu smart HABF801',11),(56,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052345/torano_products/u8p2ous7o5iivzjqvmgx.png','Quần âu smart HABF802',12),(57,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052345/torano_products/g1icjxqn4melo0nogdwo.jpg','Quần âu smart HABF802',12),(58,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052345/torano_products/pqwme0b5m1tqlqpbvucy.jpg','Quần âu smart HABF802',12),(59,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052346/torano_products/t1khtxwirgmrbkenex9q.jpg','Quần âu smart HABF802',12),(60,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052347/torano_products/hf2xcdphdsxan8ppqyrh.jpg','Quần âu smart HABF802',12),(61,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052348/torano_products/wcmzteidx4atdasehcbk.png','Quần âu sidetab HABT808',13),(62,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052348/torano_products/murw9iiiz2k13zeee7q5.jpg','Quần âu sidetab HABT808',13),(63,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052348/torano_products/gajbvuuj5oskpz6pxgkb.jpg','Quần âu sidetab HABT808',13),(64,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052347/torano_products/l7youezvzptufatphiy8.jpg','Quần âu sidetab HABT808',13),(65,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052350/torano_products/ak5rbp8q7hunagzlaszp.jpg','Quần âu sidetab HABT808',13),(66,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052350/torano_products/aqnra6gnstdqddgcfs50.png','Quần đũi basic HABI801',14),(67,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052350/torano_products/yvxqtp9kki4voqqpjpo0.jpg','Quần đũi basic HABI801',14),(68,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052350/torano_products/ayedlyfkijrxivhii1dp.jpg','Quần đũi basic HABI801',14),(69,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052351/torano_products/hm1mjjzzxvnkwprn3vhn.jpg','Quần đũi basic HABI801',14),(70,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052351/torano_products/isg63h1f0qizxncntyz1.jpg','Quần đũi basic HABI801',14),(71,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052352/torano_products/kuvc1yrjwckhkltyf2uu.png','Quần đũi basic HABI800',15),(72,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052352/torano_products/n3pbxxk3ez7kvtgyky1k.jpg','Quần đũi basic HABI800',15),(73,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052353/torano_products/dd5ldjop98jfagruxqgn.jpg','Quần đũi basic HABI800',15),(74,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052354/torano_products/z8xcsvtjdpa2bee5zhga.jpg','Quần đũi basic HABI800',15),(75,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052354/torano_products/ydg2nibfxbnhe5s7d3vh.jpg','Quần đũi basic HABI800',15),(76,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052354/torano_products/s5ur0wxh5h6wip0rvmqo.png','Quần gió bộ can phối cạp chun GWCW203 - GWBW203',16),(77,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052355/torano_products/ny69n370ajqrdqiqozvh.jpg','Quần gió bộ can phối cạp chun GWCW203 - GWBW203',16),(78,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052355/torano_products/sbrq0xpirjcpp87mufdw.jpg','Quần gió bộ can phối cạp chun GWCW203 - GWBW203',16),(79,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052355/torano_products/z8iy9mcll282xbfmf2ww.jpg','Quần gió bộ can phối cạp chun GWCW203 - GWBW203',16),(80,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052356/torano_products/cqeampjc044b7yweipzw.jpg','Quần gió bộ can phối cạp chun GWCW203 - GWBW203',16),(81,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052358/torano_products/xpbpmkbtqtafekfp3kix.png','Quần Jeans basic slimfit GABJ301',17),(82,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052357/torano_products/hkuzmfhy0tok7zfcuzuq.jpg','Quần Jeans basic slimfit GABJ301',17),(83,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052358/torano_products/j0n27gw0hjltdh7bd53n.jpg','Quần Jeans basic slimfit GABJ301',17),(84,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052358/torano_products/hupgj6jxhgqu5kwteriy.jpg','Quần Jeans basic slimfit GABJ301',17),(85,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052358/torano_products/l5thexcup8aptfkdroth.jpg','Quần Jeans basic slimfit GABJ301',17),(86,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052360/torano_products/pwjwjhvkslqnet9azojz.png','Quần Jeans basic relaxedfit GABJ302',18),(87,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052360/torano_products/cbryzrsxpesqarmhsq9s.jpg','Quần Jeans basic relaxedfit GABJ302',18),(88,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052361/torano_products/dq6cnt2g3fwwytcg0v3y.jpg','Quần Jeans basic relaxedfit GABJ302',18),(89,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052360/torano_products/mtj7dleetkq6mpdqqcpn.jpg','Quần Jeans basic relaxedfit GABJ302',18),(90,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052361/torano_products/llynyhwigivtc1okmqsi.jpg','Quần Jeans basic relaxedfit GABJ302',18),(91,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052362/torano_products/b5apufpq1ak0chneks52.png','Quần Jeans xước regularfit GABJ593',19),(92,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052362/torano_products/vz0tnyd1vlvfbhb9sosg.jpg','Quần Jeans xước regularfit GABJ593',19),(93,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052363/torano_products/q7zknr2vhy26me8ckydu.jpg','Quần Jeans xước regularfit GABJ593',19),(94,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052364/torano_products/kv0asx99l3jgzsmykoa2.jpg','Quần Jeans xước regularfit GABJ593',19),(95,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052363/torano_products/cmb6x2mntn60rx3eosqk.jpg','Quần Jeans xước regularfit GABJ593',19),(96,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052364/torano_products/au2d2lxgonra9uxr5wvj.png','Quần short gió HSSB901',20),(97,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052364/torano_products/rjy7jli5leyxvfhvvw9i.jpg','Quần short gió HSSB901',20),(98,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052365/torano_products/rcmqqtxqpy1ghapkdqnm.jpg','Quần short gió HSSB901',20),(99,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052365/torano_products/j1nieqepedhsks6ri9iv.jpg','Quần short gió HSSB901',20),(100,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052366/torano_products/o3yc07iepzcmp8w23nub.jpg','Quần short gió HSSB901',20),(101,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052366/torano_products/w3rw22twyhjliwsahcwb.png','Quần short gió cạp lót chun GSBW005',21),(102,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052366/torano_products/th6pco25xwkhsu6qykno.jpg','Quần short gió cạp lót chun GSBW005',21),(103,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052366/torano_products/e0dga8j2bkabupdlr8ni.jpg','Quần short gió cạp lót chun GSBW005',21),(104,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052367/torano_products/jwdqppl4ogfuje7eph7y.jpg','Quần short gió cạp lót chun GSBW005',21),(105,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052368/torano_products/hchbmxjaxdmz6z7irkep.jpg','Quần short gió cạp lót chun GSBW005',21),(106,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052368/torano_products/fyizm8wrgxjxwy4dfkjm.png','Quần short Khaki chiết eo gấu LV FSBK015',22),(107,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052369/torano_products/ve8ikrbbnyapuuwhn5tq.jpg','Quần short Khaki chiết eo gấu LV FSBK015',22),(108,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052370/torano_products/f7mfrjqxjihutgnskwwo.jpg','Quần short Khaki chiết eo gấu LV FSBK015',22),(109,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052371/torano_products/dtff1cajzg9l8r7wprnj.jpg','Quần short Khaki chiết eo gấu LV FSBK015',22),(110,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052370/torano_products/fvchj3uiimzarcjd2qla.jpg','Quần short Khaki chiết eo gấu LV FSBK015',22),(111,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052370/torano_products/me77iypivek1zselkehf.png','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303',23),(112,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052371/torano_products/f1og87tqn6k3quqgrenh.jpg','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303',23),(113,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052372/torano_products/shd07mggcug7gr6kwvbu.jpg','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303',23),(114,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052372/torano_products/g9hcmqolcpm14jbfdzgl.jpg','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303',23),(115,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052372/torano_products/elpfgmhtzgqeuh9sfjqs.jpg','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303',23),(116,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052373/torano_products/n8d97ewowuvfsc0xtigt.jpg','Áo khoác phao 3 lớp lót bông GWCF901',24),(117,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052373/torano_products/kmllxikiipthzwt32p17.jpg','Áo khoác phao 3 lớp lót bông GWCF901',24),(118,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052373/torano_products/f1diaxnp1flqusk9z1ox.jpg','Áo khoác phao 3 lớp lót bông GWCF901',24),(119,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052374/torano_products/dikghtc0znszd8urvw3a.jpg','Áo khoác phao 3 lớp lót bông GWCF901',24),(120,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052374/torano_products/epdporbswdanbblfcjne.jpg','Áo khoác phao 3 lớp lót bông GWCF901',24),(121,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052374/torano_products/aqyt6mkhayxc8oer0hac.png','Áo khoác 2 lớp lót lông GWCU055',25),(122,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052375/torano_products/xgowcxxx6sxjagyykpyo.jpg','Áo khoác 2 lớp lót lông GWCU055',25),(123,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052375/torano_products/twrnkvtcipmfcevfuy4v.jpg','Áo khoác 2 lớp lót lông GWCU055',25),(124,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052376/torano_products/xm3dqv8i6cxceinpc7nx.jpg','Áo khoác 2 lớp lót lông GWCU055',25),(125,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052377/torano_products/trjdxymk5qb93naiezuu.jpg','Áo khoác 2 lớp lót lông GWCU055',25),(126,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052376/torano_products/idnthust0tvtgdlygru3.png','Áo khoác phao 3 lớp chần bông mũ liền GWCF303',26),(127,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052377/torano_products/wmhlkr1xtcnzzpuydcs1.jpg','Áo khoác phao 3 lớp chần bông mũ liền GWCF303',26),(128,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052378/torano_products/ujljnqgtkpk3mkabthvx.jpg','Áo khoác phao 3 lớp chần bông mũ liền GWCF303',26),(129,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052378/torano_products/phieklmtnw1sys5cqwti.jpg','Áo khoác phao 3 lớp chần bông mũ liền GWCF303',26),(130,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052379/torano_products/vi8cmnuh0xfez6xlsgfo.jpg','Áo khoác phao 3 lớp chần bông mũ liền GWCF303',26),(131,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052380/torano_products/nnuhwpnsyfsgydjcyn7k.png','Thắt lưng đầu xoay 2 màu Torano GAAL003',27),(132,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052379/torano_products/eyu0dht41p0vh0jsmazg.jpg','Thắt lưng đầu xoay 2 màu Torano GAAL003',27),(133,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052379/torano_products/ewzikcjmehc02qyz8xg8.jpg','Thắt lưng đầu xoay 2 màu Torano GAAL003',27),(134,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052380/torano_products/oaggbho5pzlyesjpysxw.jpg','Thắt lưng đầu xoay 2 màu Torano GAAL003',27),(135,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052381/torano_products/nhxi0uzwrxliw7nmh2f0.jpg','Thắt lưng đầu xoay 2 màu Torano GAAL003',27),(136,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052382/torano_products/dicjta5yexneslbysb2v.png','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007',28),(137,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052382/torano_products/oti2lomrbdoovnj7qet8.jpg','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007',28),(138,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052382/torano_products/xu1itwlw2rpztaoz4h5x.jpg','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007',28),(139,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052382/torano_products/d0tulx08sdudwewpqn4i.jpg','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007',28),(140,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052383/torano_products/zqxmqnmasnuajyzniq0r.jpg','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007',28),(141,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052384/torano_products/beskpibb6fqnxgxcnb7t.png','Short khaki HSBK800',29),(142,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052385/torano_products/eoztjtnh55wul4teo73h.jpg','Short khaki HSBK800',29),(143,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052384/torano_products/rfctjktfn4dhklh74tii.jpg','Short khaki HSBK800',29),(144,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052385/torano_products/dlt2d67nwvpjqaw6txvm.jpg','Short khaki HSBK800',29),(145,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052386/torano_products/mbcha14vtnvoyjphav0x.jpg','Short khaki HSBK800',29),(146,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052386/torano_products/p5ydwoqaltnia6sfodu0.png','Short khaki HSBK801',30),(147,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052386/torano_products/yxa2wgksbepyixwicgk9.jpg','Short khaki HSBK801',30),(148,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052386/torano_products/lrx9xsxfn1tahpnuijli.jpg','Short khaki HSBK801',30),(149,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052388/torano_products/ngxqcxf1toqyt623cxb7.jpg','Short khaki HSBK801',30),(150,'https://res.cloudinary.com/pbhco4hv/image/upload/v1794052389/torano_products/jdthdhp2dh5faybsqmw2.jpg','Short khaki HSBK801',30);
/*!40000 ALTER TABLE `hinhanh` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khachhang`
--

DROP TABLE IF EXISTS `khachhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khachhang` (
  `ma_khach_hang` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `so_dien_thoai` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ten_khach_hang` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_tai_khoan` bigint DEFAULT NULL,
  PRIMARY KEY (`ma_khach_hang`),
  KEY `FK_khachhang_taikhoan` (`ma_tai_khoan`),
  CONSTRAINT `FK_khachhang_taikhoan` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `taikhoan` (`ma_tai_khoan`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khachhang`
--

LOCK TABLES `khachhang` WRITE;
/*!40000 ALTER TABLE `khachhang` DISABLE KEYS */;
INSERT INTO `khachhang` VALUES (1,'hoangnam.hn@gmail.com','1995-04-12','0987654321','Nguyễn Hoàng Nam',5),(2,'minhduc.le@gmail.com','1998-08-20','0912345678','Lê Minh Đức',6),(3,'quocanh.tran@gmail.com','2001-11-05','0905123987','Trần Quốc Anh',7),(4,'thanhhang.pham@gmail.com','1997-02-18','0934567890','Phạm Thanh Hằng',8),(5,'ducthang.nguyen@gmail.com','2002-09-30','0978112233','Nguyễn Đức Thắng',9),(6,'vietanh.do@gmail.com','1999-06-15','0966445566','Đỗ Việt Anh',10),(7,'toan1@gmail.com',NULL,NULL,'toan1@gmail.com',11),(8,'toan@gmail.com',NULL,NULL,'toan@gmail.com',12);
/*!40000 ALTER TABLE `khachhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khuyenmai`
--

DROP TABLE IF EXISTS `khuyenmai`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khuyenmai` (
  `ma_khuyen_mai` bigint NOT NULL AUTO_INCREMENT,
  `ngay_bat_dau` datetime(6) DEFAULT NULL,
  `ngay_ket_thuc` datetime(6) DEFAULT NULL,
  `ten_khuyen_mai` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`ma_khuyen_mai`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khuyenmai`
--

LOCK TABLES `khuyenmai` WRITE;
/*!40000 ALTER TABLE `khuyenmai` DISABLE KEYS */;
INSERT INTO `khuyenmai` VALUES (1,'2026-05-01 00:00:00.000000','2026-12-31 23:59:59.000000','SIÊU SALE MÙA HÈ - GIẢM 20% TOÀN BỘ POLO & SƠ MI'),(2,'2026-06-01 00:00:00.000000','2026-12-31 23:59:59.000000','ƯU ĐÃI QUẦN ÂU & KHAKI CÔNG SỞ - GIẢM 15%');
/*!40000 ALTER TABLE `khuyenmai` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kichthuoc`
--

DROP TABLE IF EXISTS `kichthuoc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kichthuoc` (
  `ma_kich_thuoc` bigint NOT NULL AUTO_INCREMENT,
  `ten_kich_thuoc` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_kich_thuoc`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kichthuoc`
--

LOCK TABLES `kichthuoc` WRITE;
/*!40000 ALTER TABLE `kichthuoc` DISABLE KEYS */;
INSERT INTO `kichthuoc` VALUES (1,'S'),(2,'M'),(3,'L'),(4,'XL'),(5,'XXL'),(6,'29'),(7,'30'),(8,'31'),(9,'32'),(10,'33'),(11,'35');
/*!40000 ALTER TABLE `kichthuoc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mau`
--

DROP TABLE IF EXISTS `mau`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mau` (
  `ma_mau` bigint NOT NULL AUTO_INCREMENT,
  `ten_mau` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_mau`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mau`
--

LOCK TABLES `mau` WRITE;
/*!40000 ALTER TABLE `mau` DISABLE KEYS */;
INSERT INTO `mau` VALUES (1,'Xám nhạt'),(2,'Đen'),(3,'DarkNavy'),(4,'Trắng'),(5,'Trắng kem'),(6,'Xám cát nhạt'),(7,'Xám đậm'),(8,'Hồng đất'),(9,'Xanh da trời'),(10,'Nâu nhạt'),(11,'Trắng kem đậm'),(12,'Xám rêu nhạt'),(13,'Xám rêu'),(14,'Phối Trắng - Xanh Navy'),(15,'Phối đen - trắng'),(16,'Nâu'),(17,'Xám'),(18,'Xanh navy'),(19,'Xanh đá đậm'),(20,'Dark Navy'),(21,'Xanh rêu đậm'),(22,'Xanh rêu'),(23,'Dusty Blue'),(24,'Grey Sand'),(25,'Xanh da trời phai'),(26,'Dark  Navy'),(27,'Be'),(28,'Xanh đá 2'),(29,'Xanh đá 1'),(30,'Nâu rêu nhạt'),(31,'Nâu nhạt 2'),(32,'Xám be'),(33,'Nâu đậm'),(34,'Phối nâu nhạt - đen');
/*!40000 ALTER TABLE `mau` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhanvien`
--

DROP TABLE IF EXISTS `nhanvien`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhanvien` (
  `ma_nhan_vien` bigint NOT NULL AUTO_INCREMENT,
  `luong` decimal(38,2) DEFAULT NULL,
  `ten_nhan_vien` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_quan_ly` bigint DEFAULT NULL,
  `ma_tai_khoan` bigint DEFAULT NULL,
  PRIMARY KEY (`ma_nhan_vien`),
  KEY `FK_nhanvien_quanly` (`ma_quan_ly`),
  KEY `FK_nhanvien_taikhoan` (`ma_tai_khoan`),
  CONSTRAINT `FK_nhanvien_quanly` FOREIGN KEY (`ma_quan_ly`) REFERENCES `nhanvien` (`ma_nhan_vien`),
  CONSTRAINT `FK_nhanvien_taikhoan` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `taikhoan` (`ma_tai_khoan`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhanvien`
--

LOCK TABLES `nhanvien` WRITE;
/*!40000 ALTER TABLE `nhanvien` DISABLE KEYS */;
INSERT INTO `nhanvien` VALUES (1,12000000.00,'Trần Hoàng Nam',NULL,3),(2,9500000.00,'Nguyễn Mỹ Linh',1,4);
/*!40000 ALTER TABLE `nhanvien` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phuongthucthanhtoan`
--

DROP TABLE IF EXISTS `phuongthucthanhtoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `phuongthucthanhtoan` (
  `ma_phuong_thuc_thanh_toan` bigint NOT NULL AUTO_INCREMENT,
  `ten_phuong_thuc_thanh_toan` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_phuong_thuc_thanh_toan`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phuongthucthanhtoan`
--

LOCK TABLES `phuongthucthanhtoan` WRITE;
/*!40000 ALTER TABLE `phuongthucthanhtoan` DISABLE KEYS */;
INSERT INTO `phuongthucthanhtoan` VALUES (1,'Thanh toán khi nhận hàng (COD)'),(2,'Chuyển khoản Ngân hàng (VietQR)'),(3,'Ví điện tử VNPAY'),(4,'Thẻ Quốc Tế (Visa / Mastercard)');
/*!40000 ALTER TABLE `phuongthucthanhtoan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phuongthucvanchuyen`
--

DROP TABLE IF EXISTS `phuongthucvanchuyen`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `phuongthucvanchuyen` (
  `ma_phuong_thuc_van_chuyen` bigint NOT NULL AUTO_INCREMENT,
  `phi_van_chuyen` decimal(38,2) NOT NULL,
  `ten_phuong_thuc_van_chuyen` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_phuong_thuc_van_chuyen`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phuongthucvanchuyen`
--

LOCK TABLES `phuongthucvanchuyen` WRITE;
/*!40000 ALTER TABLE `phuongthucvanchuyen` DISABLE KEYS */;
INSERT INTO `phuongthucvanchuyen` VALUES (1,30000.00,'Giao hàng tiêu chuẩn (2-4 ngày)'),(2,50000.00,'Giao hàng hỏa tốc nội thành (2-4 giờ)'),(3,25000.00,'Giao hàng tiết kiệm ViettelPost (3-5 ngày)');
/*!40000 ALTER TABLE `phuongthucvanchuyen` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sanpham`
--

DROP TABLE IF EXISTS `sanpham`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sanpham` (
  `ma_san_pham` bigint NOT NULL AUTO_INCREMENT,
  `mo_ta` longtext COLLATE utf8mb4_unicode_ci,
  `ten_san_pham` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `thuong_hieu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tinh_trang` enum('DANG_BAN','NGUNG_KINH_DOANH') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ma_danh_muc` bigint NOT NULL,
  PRIMARY KEY (`ma_san_pham`),
  KEY `FK_sanpham_danhmuc` (`ma_danh_muc`),
  CONSTRAINT `FK_sanpham_danhmuc` FOREIGN KEY (`ma_danh_muc`) REFERENCES `danhmuc` (`ma_danh_muc`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sanpham`
--

LOCK TABLES `sanpham` WRITE;
/*!40000 ALTER TABLE `sanpham` DISABLE KEYS */;
INSERT INTO `sanpham` VALUES (1,'SMART SIGNATURE POLO - Lựa chọn thông minh cho lối sống hiện đại Mẫu Polo trơn bo kẻ HSTP904 mới nhà Torano đã cập bến với nhưng ưu điểm nổi bật:\nSmart Fabric — Chất liệu cao cấp thoáng mát, co giãn linh hoạt và bền form vượt trội.\n Form Smart — Phom dáng tinh gọn, tôn dáng vừa vặn, tạo vẻ ngoài sang trọng và lịch lãm.\nSmart Choice — Chất lượng cao cấp với mức giá hợp lý, dễ dàng đầu tư cho phong cách mỗi ngày.\nDù đi làm, gặp gỡ đối tác hay di chuyển cả ngày dài, chỉ với một chiếc polo đủ đẹp và đủ thoải mái để đồng hành suốt hành trình cùng anh.\n\n Phong cách lịch lãm, tinh tế, không phô trương\n Chất áo nhẹ, mềm mịn, không nhăn nhàu, nhanh khô\n Form slimfit vừa vặn, khỏe khoắn, co giãn, vận động thoải mái\n Sản phẩm tuyệt vời để mặc hoặc làm quà tặng cho người thân yêu\n📍\nMix:\n+ Quần vải (Đen/ Xanh tím than)\n+ Giày lười/Giày thể thao.\n+ Quần kaki (Đen/ Trắng/ Xanh tím than)\n+ Giày lười/Giày thể thao.\n+ Jeans\n+ Giày lười/Giày thể thao\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo polo trơn bo kẻ HSTP904','TORANO','DANG_BAN',1),(2,'Chọn Smart, mặc Smart cùng SMART EASE POLO HSTP391 nhà Torano. Ứng dụng công nghệ SMART FABRIC với 3 ưu điểm nổi bật:\n Mát lạnh dễ chịu\n Thoáng khí suốt ngày dài\n Chống UV hiệu quả dưới nắng hè\n Công nghệ KHÔNG ĐƯỜNG MAY, thoải mái vận động\n\nThiết kế tối giản, hiện đại cùng phom\nSmart Fit tôn dáng giúp SMART EASE POLO trở thành lựa chọn linh hoạt cho mọi hoạt động từ đi làm đến dạo phố, du lịch.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo polo dán seamless HSTP391','TORANO','DANG_BAN',1),(3,'Mặc nhẹ hơn, di chuyển thoải mái hơn cùng SMART AIRY POLO. Thiết kế tối giản kết hợp SMART FABRIC mỏng nhẹ, thoáng mát và hạn chế nhăn, phù hợp cho nhịp sống linh hoạt từ công sở đến du lịch hè.\nSmart Fabric: Mát lạnh, mỏng nhẹ và thoáng khí\nSmart Fit: Gọn gàng, tôn dáng dễ mặc\nSmart Choice: Tiện lợi, dễ phối cho mọi dịp\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo polo dán seamless HSTP305','TORANO','DANG_BAN',1),(4,'Bộ ba giá trị tạo nên một chiếc polo dành cho nhịp sống hiện đại:\nSmart Fabric: Mang lại cảm giác mềm mịn, co giãn 4 chiều và ít nhăn trong suốt quá trình mặc. Công nghệ IceMax hỗ trợ giảm cảm giác nóng và thoát ẩm nhanh.\nSmart Fit: Phom áo gọn gàng, tạo sự thoải mái trong từng chuyển động nhờ độ đàn hồi đa chiều của Spandex.\nSmart Choice: Nằm ở một thiết kế dễ ứng dụng, đủ linh hoạt để đồng hành từ công việc, gặp gỡ đến những hoạt động thường ngày.\nĐôi khi cảm giác thoải mái và tự tin chính là khi mặc đúng một chiếc áo phù hợp.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo polo dán seamless HSTP307','TORANO','DANG_BAN',1),(5,'Cảm nhận sự dễ chịu ngay khi chạm vào da cùng chiếc sơ mi chuẩn SMART FABRIC với sự kết hợp hoàn hảo giữa Cotton và Linen.\n\nCotton sẽ mang lại cảm giác êm ái và chịu mài mòn tốt, trong khi Linen giúp thấm hút mồ hôi tốt và giữ cơ thể luôn khô thoáng. Một chất liệu thông minh dành cho nhịp sống hiện đại - thoải mái khi đi làm, gọn gàng khi xuống phố.\nCác anh nhanh tay bổ sung vào tủ đồ hè thôi nào!\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%','Sơ mi ngắn tay trơn HSTB301','TORANO','DANG_BAN',2),(6,'Nâng cấp diện mạo chỉn chu, bảnh bao với thiết kế sơ mi dài tay SMART LINEN HATB301 mới ra mắt của TORANO. Với thiết kế Smart fit vừa vặn, tôn dáng, item còn tối ưu trải nghiệm mặc linh hoạt suốt cả ngày dài từ 8 tiếng nơi công sở đến những buổi hẹn hò sau giờ làm nhờ công nghệ\nSmart Fabric kết hợp giữa Cotton và Linen thoáng mát.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%','Sơ mi dài tay trơn HATB301','TORANO','DANG_BAN',2),(7,'Người đàn ông hiện đại không cần quá nhiều lựa chọn, họ cần một lựa chọn đúng cho mọi hoàn cảnh.\nSmart Fabric: không chỉ là chất vải mềm hay mát, đó là cảm giác mặc nhẹ từ lúc bước ra đường đến cuối ngày vẫn không bí bách, không cộm ngứa và không mất đi độ chỉn chu vốn có.\nSmart Fit: một phom dáng được tính toán để người mặc luôn trông gọn gàng, dù là ở đâu vẫn thể hiện được diện mạo có điểm nhấn.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%','Sơ mi ngắn tay họa tiết HSTB808','TORANO','DANG_BAN',2),(8,'Lần đầu TORANO ứng dụng Smart Frabic - Rayon Cotton mỏng nhẹ, thoáng mát và nhanh khô vào sản phẩm hè SS\n26. Thiết kế sơ mi Smart fit ngắn tay hiện đại, vừa thoải mái lại tôn dáng người mặc cùng họa tiết mới lạ. Một Smart choice không thể thiếu trong vali mùa du lịch này của anh.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%','Sơ mi ngắn tay họa tiết HSTB803','TORANO','DANG_BAN',2),(9,'Sinh ra để đồng hành cùng mọi chuyển động, SMART PACE TEE HSTS902 nhà Torano sở hữu chất liệu siêu nhẹ, co giãn 4 chiều linh hoạt và khả năng nhanh khô vượt trội, giúp anh luôn thoải mái từ phòng tập đến những hoạt động thường ngày.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo Tshirt active HSTS902','TORANO','DANG_BAN',3),(10,'Phiên bản áo thun active 2026 được update công nghệ dệt ICEMAX mát lạnh, thoát nhiệt và nhanh khô để anh luôn thoải mái trong mọi hoạt động. Thiết kế tối giản, dễ phối giúp anh dễ dàng \"cân\" mọi outfit từ sân tập cho đến những buổi hẹn cafe hằng ngày.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Áo Tshirt dán seamless HSTS301','TORANO','DANG_BAN',3),(11,'Chiếc quần âu smart HABF801 nhà Torano được tạo ra cho mùa hè, nơi sự thoải mái và vẻ ngoài chỉn chu cần song hành. Bề mặt vải phẳng phiu, hạn chế nhăn nhàu và co giãn cực thoải mái. Dù anh di chuyển nhiều hay ngồi lâu vẫn giữ được vẻ lịch sự, gọn gàng – đúng tinh thần “smooth” hiện đại.\n\nChiếc quần chinh phục bằng cảm giác “đúng” ngay từ lần mặc đầu tiên. Bề mặt vải mịn, phẳng và gần như miễn nhiễm với nếp nhăn giúp anh luôn giữ được vẻ ngoài chỉn chu mà không cần bận tâm chỉnh sửa.\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.','Quần âu smart HABF801','TORANO','DANG_BAN',4),(12,'Quần âu smart HABF802 với form dáng slimfit cạp lót họa tiết chuẩn chỉnh, kết hợp điểm nhấn tinh tế và hack dáng một cách tự nhiên. Quần âu mới nhà TORANO mang lại một vẻ ngoài lịch thiệp, bảnh bao cho những anh chàng công sở.\nChiếc quần âu không thể thiếu cho mùa hè này với chất vải Tech Fabric co giãn 4 chiều với 18% Spandex, linh hoạt tối đa khi di chuyển. Form Slim tôn dáng, kết hợp cùng hiệu ứng bóng nhẹ tạo vẻ ngoài tự tin trong mọi hoạt động thường ngày.\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.','Quần âu smart HABF802','TORANO','DANG_BAN',4),(13,'Quần âu sidetab HABT808 là mẫu quần âu nam cao cấp chính hãng Torano. Chất vải dày dặn, mềm mịn và không nhăn nhàu lại cực thì thoáng mát.\nAnh đang tìm kiếm chiếc quần âu lịch lãm hack chân dài? Khám phá ngay thiết kế quần âu kẻ Slimfit mới nhất vừa lên kệ của TORANO\nHọa tiết kẻ sọc mảnh ăn gian chiều cao cực đỉnh\nPhom Slimfit tôn dáng\nPhù hợp đi làm, đi tiệc hoặc đi hẹn hò\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng','Quần âu sidetab HABT808','TORANO','DANG_BAN',4),(14,'Đi chơi mùa hè, cứ chọn outfit nhẹ nhàng mà vẫn đủ lịch lãm cùng quần linen HABI801 từ TORANO. Thiết kế trẻ trung, phom relaxed fit thoải mái cùng bảng màu dễ phối giúp các anh thoải mái lên đồ cho mọi cuộc hẹn.\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.','Quần đũi basic HABI801','TORANO','DANG_BAN',5),(15,'Khẳng định phong cách thanh lịch và chỉn chu qua thiết kế quần đũi linen relaxed fit HABI800 trẻ trung từ TORANO. Chi tiết phối chun lưng vừa giúp anh di chuyển thoải mái mà vẫn có thể sơ-vin lịch sự khi cần. Một item đa dụng vừa đi làm, vừa đi chơi rất đáng để đầu tư lúc này.\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.','Quần đũi basic HABI800','TORANO','DANG_BAN',5),(16,'','Quần gió bộ can phối cạp chun GWCW203 - GWBW203','TORANO','DANG_BAN',5),(17,'📌THÔNG TIN SẢN PHẨM:\n📍Tên sản phẩm: Quần Jeans basic slimfit GABJ301\n📍 Chất liệu: Jeans dày dặn, siêu bền, không phai màu\n📍 Form dáng: basic hơi ôm\n📍 Size: 29-30-31-32-33\n📍 Xuất xứ: Việt Nam\n📍Tính năng nổi bật:\n+ Thấm hút tốt\n+ Co giãn, mềm mại, đàn hồi tốt\n+ Bền màu, không bai xù sau nhiều lần giặt\n+ Phom dáng trẻ trung, năng động\n+ Túi trước sâu rộng, thêm hai túi hậu thời trang, tiện lợi để được nhiều đồ như ví, điện thoại,...\n+ Đường may nổi chắc chắn, tinh tế\n📍 Hướng dẫn bảo quản quần jean:\n+ Sau khi mua về bạn nên ngâm chiếc quần jean của mình với nước lạnh pha muối đậm, giấm ăn hoặc phèn chua ít nhất 12 tiếng đồng hồ. Sau đó, đem xả lại bằng nước sạch. Bạn chú ý là không sử dụng xà phòng để giặt quần trong lần đầu tiên.\n+ Nên phơi quần jean trong bóng râm\n+ Giặt bằng nước lạnh\n+ Không ngâm quần jean quá lâu, chỉ ngâm 3-5 phút\n+ Nên giặt tay để quần bền màu lâu hơn.\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần Jeans basic slimfit GABJ301','TORANO','DANG_BAN',6),(18,'📌THÔNG TIN SẢN PHẨM:\n📍Tên sản phẩm: Quần Jeans basic relaxedfit GABJ302\n📍 Chất liệu: Jeans dày dặn, siêu bền, không phai màu\n📍 Form dáng: Relaxed fit > Regular fit\n📍 Size: 29-30-31-32-33\n📍 Xuất xứ: Việt Nam\n📍Tính năng nổi bật:\n+ Phom dáng thoải mái, che khuyết điểm tốt, trẻ trung, năng động\n+ Co giãn 4 chiều, mềm mại, đàn hồi tốt\n+ Bền màu, không bai xù sau nhiều lần giặt\n+ Túi trước sâu rộng, thêm hai túi hậu thời trang, tiện lợi để được nhiều đồ như ví, điện thoại,...\n+ Đường may nổi chắc chắn, tinh tế\n📍 Hướng dẫn bảo quản quần jean:\n+ Sau khi mua về bạn nên ngâm chiếc quần jean của mình với nước lạnh pha muối đậm, giấm ăn hoặc phèn chua ít nhất 12 tiếng đồng hồ. Sau đó, đem xả lại bằng nước sạch. Bạn chú ý là không sử dụng xà phòng để giặt quần trong lần đầu tiên.\n+ Nên phơi quần jean trong bóng râm\n+ Giặt bằng nước lạnh\n+ Không ngâm quần jean quá lâu, chỉ ngâm 3-5 phút\n+ Nên giặt tay để quần bền màu lâu hơn.\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần Jeans basic relaxedfit GABJ302','TORANO','DANG_BAN',6),(19,'📌THÔNG TIN SẢN PHẨM:\n📍Tên sản phẩm: Quần Jeans xước regularfit GABJ593\n📍 Chất liệu: Jeans dày dặn, siêu bền, không phai màu\n📍 Form dáng: Regularfit > Slimfit\n📍 Size: 29-30-31-32-33\n📍 Xuất xứ: Việt Nam\n📍Tính năng nổi bật:\n+ Phom dáng thoải mái, che khuyết điểm tốt, trẻ trung, năng động\n+ Co giãn 4 chiều, mềm mại, đàn hồi tốt\n+ Bền màu, không bai xù sau nhiều lần giặt\n+ Túi trước sâu rộng, thêm hai túi hậu thời trang, tiện lợi để được nhiều đồ như ví, điện thoại,...\n+ Đường may nổi chắc chắn, tinh tế\n📍 Hướng dẫn bảo quản quần jean:\n+ Sau khi mua về bạn nên ngâm chiếc quần jean của mình với nước lạnh pha muối đậm, giấm ăn hoặc phèn chua ít nhất 12 tiếng đồng hồ. Sau đó, đem xả lại bằng nước sạch. Bạn chú ý là không sử dụng xà phòng để giặt quần trong lần đầu tiên.\n+ Nên phơi quần jean trong bóng râm\n+ Giặt bằng nước lạnh\n+ Không ngâm quần jean quá lâu, chỉ ngâm 3-5 phút\n+ Nên giặt tay để quần bền màu lâu hơn.\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý:     \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần Jeans xước regularfit GABJ593','TORANO','DANG_BAN',6),(20,'📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý: \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần short gió HSSB901','TORANO','DANG_BAN',7),(21,'Quần short gió cạp lót chun GSBW005 HOT HIT cả về chất lượng lẫn thiết kế. Đây là một trong những mẫu short nam được ưa chuộng nhất hiện nay. TORANO luôn mong muốn mang đến sản phẩm tốt nhất tới khách hàng.\n📌THÔNG TIN SẢN PHẨM:\n📍Tên sản phẩm: Quần short gió cạp lót chun GSBW005\n📍Chất liệu: Gió\n📍Màu sắc: Xám nhạt, Dark Navy, Đen\n📍Phom dáng: Slimfit hơi ôm\n📍Size: S-M-L-XL\n📍Xuất xứ: Việt Nam\n📍Tính năng nổi bật:\n- Quần short nam TORANO được may từ chất liệu vải cao cấp, thấm hút mồ hôi cực tốt và co giãn vừa phải, không bai không xù sau một thời gian dài sử dụng.\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý: \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần short gió cạp lót chun GSBW005','TORANO','DANG_BAN',7),(22,'Quần short Khaki chiết eo gấu LV FSBK015 HOT HIT cả về chất lượng lẫn thiết kế. Đây là một trong những mẫu short nam được ưa chuộng nhất hiện nay. TORANO luôn mong muốn mang đến sản phẩm tốt nhất tới khách hàng.\n📌THÔNG TIN SẢN PHẨM:\n📍Tên sản phẩm: Quần short Khaki chiết eo gấu LV FSBK015\n📍Chất liệu: Kaki\n📍Màu sắc: Đen, Trắng kem\n📍Phom dáng: Slimfit hơi ôm\n📍Size: 29-30-31-32-33\n📍Xuất xứ: Việt Nam\n📍Tính năng nổi bật:\n- Quần short nam TORANO được may từ chất liệu vải cao cấp, thấm hút mồ hôi cực tốt và co giãn vừa phải, không bai không xù sau một thời gian dài sử dụng.\n📍\nHướng dẫn sử dụng:\n+ Giặt máy với chu kỳ trung bình và vòng quay ngắn\n+ Giặt với nhiệt độ tối đa 30 độ C\n+ Sấy nhẹ ở nhiệt độ thường\n+ Là ủi không quá 110 độ C\n+ Phơi bằng móc dưới bóng râm\n+ Không sử dụng chất tẩy\n📍\nLưu ý nhỏ:\n+ Không giặt chung với đồ dễ xước\n+ Cẩn thận vướng mắc khi phơi\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý: \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Quần short Khaki chiết eo gấu LV FSBK015','TORANO','DANG_BAN',7),(23,'Miền Bắc chuyển rét, anh em đã tự tin đón gió lạnh với phao béo vừa ấm áp, vừa trẻ trung và nổi bật từ TORANO chưa? Diện ngay áo phao chần bông 3 lớp giữ nhiệt tối ưu tại TORANO ngay! Giữ nhiệt dày dặn với thiết kế chần bông 3 lớp, khóa nhiệt bên trong, cản gió tối ưu. Chỉ cần phối cùng áo nỉ và quần jeans là anh đã có outfit ấm áp, phóng khoáng để bắt đầu ngày mới.\n\nÁo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303▪️ Theo đúng form chuẩn của nam giới Việt Nam\n▪️ Sản phẩm thuộc dòng áo khoác 3 lớp chần bông cao cấp thương hiệu TORANO\n▪️ Thiết kế chần bông 3 lớp nhẹ hơn, ấm hơn, giữ nhiệt tối đa\n▪️ Bo tay nhàm dính tùy chỉnh, mũ có thể tháo rời theo sở thích\n📌 HƯỚNG DẪN SỬ DỤNG\n▪️ Giặt máy chế độ nhẹ ở điều kiện thường\n▪️ Là ủi không quá 110 độ C\n▪️ Không ngâm lâu với bột giặt các sản phẩm có tính tẩy rửa\n▪️ Khi giặt nên lộn mặt trái ra để đảm bảo độ bền của lớp kháng nước Hyper Tex\n▪️ Không giặt chung với vật sắc nhọn\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng','Áo khoác 3 lớp lót bông mũ rời nhám dính cổ tay GWCP303','TORANO','DANG_BAN',8),(24,'','Áo khoác phao 3 lớp lót bông GWCF901','TORANO','DANG_BAN',8),(25,'','Áo khoác 2 lớp lót lông GWCU055','TORANO','DANG_BAN',8),(26,'Miền Bắc chuyển rét, anh em đã tự tin đón gió lạnh với phao béo vừa ấm áp, vừa trẻ trung và nổi bật từ TORANO chưa? Diện ngay áo phao chần bông 3 lớp giữ nhiệt tối ưu tại TORANO ngay! Với thiết kế túi hộp thuận tiện và chất liệu cao cấp, sản phẩm này không chỉ giữ ấm hiệu quả mà còn đảm bảo sự thoải mái tối đa.\n\nÁo khoác phao 3 lớp trơn chần bông cổ cao GWCF302▪️ Theo đúng form chuẩn của nam giới Việt Nam\n▪️ Sản phẩm thuộc dòng áo khoác 3 lớp chần bông cao cấp thương hiệu TORANO\n▪️ Thiết kế chần bông 3 lớp nhẹ hơn, ấm hơn, giữ nhiệt tối đa\n▪️ Kiểu dáng phao béo phóng khoáng, trẻ trung.\n📌 HƯỚNG DẪN SỬ DỤNG\n▪️ Giặt máy chế độ nhẹ ở điều kiện thường\n▪️ Là ủi không quá 110 độ C\n▪️ Không ngâm lâu với bột giặt các sản phẩm có tính tẩy rửa\n▪️ Khi giặt nên lộn mặt trái ra để đảm bảo độ bền của lớp kháng nước Hyper Tex\n▪️ Không giặt chung với vật sắc nhọn\n📌\nCHÍNH SÁCH ĐỔI:\n▪️ Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm nhầm size, nhầm màu; sản phẩm có lỗi của nhà sản xuất.\n▪️ Sản phẩm đổi phải đạt điều kiện:\n- Còn nguyên tem mác\n- Chưa qua sử dụng, giặt tẩy\n- Không có vết bẩn, rách\n▪️ Thời gian đổi trả: trong vòng 7 NGÀY kể từ ngày khách nhận hàng','Áo khoác phao 3 lớp chần bông mũ liền GWCF303','TORANO','DANG_BAN',8),(27,'HOÀN THIỆN PHONG ĐỘ VỚI THẮT LƯNG DA\nĐừng quên, TORANO không chỉ mang đến những thiết kế thời trang chỉn chu, mà còn có những phụ kiện cao cấp dành riêng cho người đàn ông tinh tế.\nĐược chế tác từ da bò tỉ mỉ đến từng đường cắt, khóa kim loại xử lý tinh tế, tạo điểm nhấn vừa đủ cho tổng thể outfit.\nSở hữu mẫu thắt lưng mới nhất tại TORANO ngay thôi!','Thắt lưng đầu xoay 2 màu Torano GAAL003','TORANO','DANG_BAN',9),(28,'HOÀN THIỆN PHONG ĐỘ VỚI THẮT LƯNG DA\nĐừng quên, TORANO không chỉ mang đến những thiết kế thời trang chỉn chu, mà còn có những phụ kiện cao cấp dành riêng cho người đàn ông tinh tế.\nĐược chế tác từ da bò tỉ mỉ đến từng đường cắt, khóa kim loại xử lý tinh tế, tạo điểm nhấn vừa đủ cho tổng thể outfit.\nSở hữu mẫu thắt lưng mới nhất tại TORANO ngay thôi!','Thắt lưng đầu xoay 2 hiệu ứng Torano GAAL007','TORANO','DANG_BAN',9),(29,'📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý: \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Short khaki HSBK800','TORANO','DANG_BAN',10),(30,'Short kaki HSBK801 nhà Torano với dòng chất liệu mới mang đến sự cân bằng giữa vẻ ngoài chỉn chu và cảm giác thoải mái, SMART COMFORT SHORTS giúp anh tự tin trong mọi hoàn cảnh và thoải mái trong từng bước chân.\nSmart Fabric: Chất liệu kaki mềm mại, thoáng mát, co giãn nhẹ\nSmart Fit: Form dáng rộng rãi mà vẫn tôn dáng dễ mặc\nSmart Choice: Dễ phối cùng polo hay t-shirt\nMột chiếc short cho mọi kế hoạch mùa hè.\n📌\nCHÍNH SÁCH ĐỔI:\n• Torano hỗ trợ đổi hàng trong trường hợp: sản phẩm mặc không vừa, khách không ưng sản phẩm đã đặt, sản phẩm có lỗi của nhà sản xuất.\n• Sản phẩm đổi phải đạt điều kiện: còn nguyên tem mác, chưa qua sử dụng, không có vết bẩn, rách…\n• Thời gian đổi: trong vòng 7 NGÀY kể từ ngày khách nhận hàng.\n• LƯU Ý: \n- Nếu có khiếu nại cần hỗ trợ, quý khách CẦN CÓ VIDEO QUAY LẠI QUÁ TRÌNH MỞ HÀNG để đảm bảo vấn đề sẽ được giải quyết 100%.','Short khaki HSBK801','TORANO','DANG_BAN',10);
/*!40000 ALTER TABLE `sanpham` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `taikhoan`
--

DROP TABLE IF EXISTS `taikhoan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `taikhoan` (
  `ma_tai_khoan` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `loai_tai_khoan` enum('NGUOI_DUNG','NHAN_VIEN','QUAN_TRI') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `mat_khau` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ma_tai_khoan`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `taikhoan`
--

LOCK TABLES `taikhoan` WRITE;
/*!40000 ALTER TABLE `taikhoan` DISABLE KEYS */;
INSERT INTO `taikhoan` VALUES (1,'admin@torano.vn','QUAN_TRI','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(2,'canhquy2005@gmail.com','QUAN_TRI','$2a$10$/TdahU6rlA548zoEK6VoIevTd7CQAjcg8lqXyjUIdEpy4JzrneCnO'),(3,'nv.nam@torano.vn','NHAN_VIEN','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(4,'nv.linh@torano.vn','NHAN_VIEN','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(5,'hoangnam.hn@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(6,'minhduc.le@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(7,'quocanh.tran@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(8,'thanhhang.pham@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(9,'ducthang.nguyen@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(10,'vietanh.do@gmail.com','NGUOI_DUNG','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.'),(11,'toan1@gmail.com','NGUOI_DUNG','$2a$10$BavHhGsbjjuWbNIpSEedzeDW04VhMk3v497SpIns8vivBS.At4r5S'),(12,'toan@gmail.com','NGUOI_DUNG','$2a$10$SaqKtzxibA/8sygEA.aRhe.nJsRMzwlx7T1oNB4LMnl.JhMcxeFiW'),(13,'toanadmin@gmail.com','QUAN_TRI','$2a$10$Zg1YMbTYCoAZHT2JQpaoNOjZdPvNVWTSnvhQfLxEhb3oR5Wy4olCK');
/*!40000 ALTER TABLE `taikhoan` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-02 22:29:08
