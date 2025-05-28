DROP TABLE IF EXISTS `admin_table`;

CREATE TABLE `admin_table` (
  `admin_ID` int NOT NULL,
  `admin_username` varchar(45) NOT NULL,
  `admin_password` varchar(45) NOT NULL,
  PRIMARY KEY (`admin_ID`),
  UNIQUE KEY `admin_ID_UNIQUE` (`admin_ID`),
  UNIQUE KEY `admin_username_UNIQUE` (`admin_username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;