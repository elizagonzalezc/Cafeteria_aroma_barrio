-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: aroma_barrio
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
-- Table structure for table `cliente`
--

DROP TABLE IF EXISTS `cliente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente` (
  `id_cliente` bigint NOT NULL AUTO_INCREMENT,
  `rut` varchar(12) NOT NULL,
  `nombre` varchar(60) NOT NULL,
  `telefono` decimal(9,0) NOT NULL,
  `correo` varchar(120) NOT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `rut` (`rut`),
  CONSTRAINT `chk_cliente_correo` CHECK (regexp_like(`correo`,_utf8mb4'^[^@ ]+@[^@ ]+\\.[^@ ]+$')),
  CONSTRAINT `chk_cliente_rut` CHECK (regexp_like(`rut`,_utf8mb4'^[0-9]{7,8}-[0-9K]$',_utf8mb4'c'))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente`
--

LOCK TABLES `cliente` WRITE;
/*!40000 ALTER TABLE `cliente` DISABLE KEYS */;
INSERT INTO `cliente` VALUES (1,'20871958-0','Ely',222222222,'abc@def.cl');
/*!40000 ALTER TABLE `cliente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_estado_pedido`
--

DROP TABLE IF EXISTS `historial_estado_pedido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_estado_pedido` (
  `id_historial` bigint NOT NULL AUTO_INCREMENT,
  `id_pedido` bigint NOT NULL,
  `estado` enum('Recibido','En Preparación','Listo','Entregado') NOT NULL,
  `fecha_hora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_historial`),
  KEY `idx_historial_pedido` (`id_pedido`),
  CONSTRAINT `fk_historial_pedido` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_estado_pedido`
--

LOCK TABLES `historial_estado_pedido` WRITE;
/*!40000 ALTER TABLE `historial_estado_pedido` DISABLE KEYS */;
INSERT INTO `historial_estado_pedido` VALUES (1,1,'Recibido','2026-12-08 23:01:42'),(2,1,'En Preparación','2026-12-08 23:01:45'),(3,1,'Listo','2026-12-08 23:01:48'),(4,1,'Entregado','2026-12-08 23:01:50'),(5,2,'Recibido','2026-12-08 23:22:18'),(6,2,'En Preparación','2026-12-08 23:22:22'),(7,2,'Listo','2026-12-08 23:22:23'),(8,2,'Entregado','2026-12-08 23:22:24');
/*!40000 ALTER TABLE `historial_estado_pedido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido`
--

DROP TABLE IF EXISTS `pedido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido` (
  `id_pedido` bigint NOT NULL AUTO_INCREMENT,
  `codigo_pedido` varchar(8) NOT NULL,
  `fecha` date NOT NULL,
  `monto_base` decimal(10,2) NOT NULL,
  `estado` enum('Recibido','En Preparación','Listo','Entregado') NOT NULL DEFAULT 'Recibido',
  `tipo_pedido` enum('LOCAL','PARA_LLEVAR') NOT NULL,
  `id_cliente` bigint NOT NULL,
  PRIMARY KEY (`id_pedido`),
  UNIQUE KEY `codigo_pedido` (`codigo_pedido`),
  KEY `idx_pedido_cliente` (`id_cliente`),
  KEY `idx_pedido_fecha` (`fecha`),
  KEY `idx_pedido_estado` (`estado`),
  CONSTRAINT `fk_pedido_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_pedido_codigo` CHECK (regexp_like(`codigo_pedido`,_utf8mb4'^PED-[0-9]{4}$')),
  CONSTRAINT `chk_pedido_monto` CHECK ((`monto_base` between 1000 and 200000))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido`
--

LOCK TABLES `pedido` WRITE;
/*!40000 ALTER TABLE `pedido` DISABLE KEYS */;
INSERT INTO `pedido` VALUES (1,'PED-0001','2026-12-08',14100.00,'Entregado','LOCAL',1),(2,'PED-0002','2026-12-08',6700.00,'Entregado','PARA_LLEVAR',1);
/*!40000 ALTER TABLE `pedido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_local`
--

DROP TABLE IF EXISTS `pedido_local`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_local` (
  `id_pedido` bigint NOT NULL,
  `numero_mesa` tinyint NOT NULL,
  `cantidad_comensales` tinyint NOT NULL,
  PRIMARY KEY (`id_pedido`),
  CONSTRAINT `fk_pedido_local` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_pedido_local_comensales` CHECK ((`cantidad_comensales` between 1 and 8)),
  CONSTRAINT `chk_pedido_local_mesa` CHECK ((`numero_mesa` between 1 and 25))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_local`
--

LOCK TABLES `pedido_local` WRITE;
/*!40000 ALTER TABLE `pedido_local` DISABLE KEYS */;
INSERT INTO `pedido_local` VALUES (1,2,2);
/*!40000 ALTER TABLE `pedido_local` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_para_llevar`
--

DROP TABLE IF EXISTS `pedido_para_llevar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_para_llevar` (
  `id_pedido` bigint NOT NULL,
  `tipo_empaque` enum('Estándar','Eco-Sustentable','Térmico') NOT NULL,
  `tiempo_retiro_minutos` smallint NOT NULL,
  PRIMARY KEY (`id_pedido`),
  CONSTRAINT `fk_pedido_para_llevar` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_pedido_retiro` CHECK ((`tiempo_retiro_minutos` between 5 and 60))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_para_llevar`
--

LOCK TABLES `pedido_para_llevar` WRITE;
/*!40000 ALTER TABLE `pedido_para_llevar` DISABLE KEYS */;
INSERT INTO `pedido_para_llevar` VALUES (2,'Eco-Sustentable',5);
/*!40000 ALTER TABLE `pedido_para_llevar` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 23:27:54
