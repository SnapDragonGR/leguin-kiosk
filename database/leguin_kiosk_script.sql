-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Table `admin_table`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `admin_table` (
  `admin_ID` INT NOT NULL,
  `admin_username` VARCHAR(45) NOT NULL,
  `admin_password` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`admin_ID`),
  UNIQUE INDEX `admin_ID_UNIQUE` (`admin_ID` ASC) VISIBLE,
  UNIQUE INDEX `admin_username_UNIQUE` (`admin_username` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `drinks`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `drinks` (
  `drink_id` INT NOT NULL,
  `drink_name` VARCHAR(60) NOT NULL,
  `drink_swedish_name` VARCHAR(60) NOT NULL,
  `drink_price` DECIMAL(6,2) NOT NULL,
  `drink_dietRestriction` VARCHAR(50) NULL DEFAULT NULL,
  `drink_stock` INT UNSIGNED NOT NULL,
  `drink_description` TEXT NOT NULL,
  `drink_size` CHAR(3) NOT NULL,
  `drink_swedish_description` TEXT NOT NULL,
  PRIMARY KEY (`drink_id`),
  UNIQUE INDEX `drink_ID_UNIQUE` (`drink_id` ASC) VISIBLE,
  UNIQUE INDEX `drink_name_UNIQUE` (`drink_name` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `fries`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `fries` (
  `fries_id` INT NOT NULL,
  `fries_name` VARCHAR(60) NOT NULL,
  `fries_swedish_name` VARCHAR(60) NOT NULL,
  `fries_description` TEXT NOT NULL,
  `fries_swedish_description` TEXT NOT NULL,
  `fries_price` DECIMAL(6,2) NOT NULL,
  `fries_dietRestriction` VARCHAR(50) NULL DEFAULT NULL,
  `fries_stock` INT UNSIGNED NOT NULL,
  `fries_size` CHAR(3) NOT NULL,
  PRIMARY KEY (`fries_id`),
  UNIQUE INDEX `fries_ID_UNIQUE` (`fries_id` ASC) VISIBLE,
  UNIQUE INDEX `fries_name_UNIQUE` (`fries_name` ASC) VISIBLE,
  UNIQUE INDEX `fries_swedish_name_UNIQUE` (`fries_swedish_name` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `meal`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal` (
  `meal_id` INT NOT NULL,
  `meal_name` VARCHAR(60) NOT NULL,
  `meal_swedish_name` VARCHAR(60) NOT NULL,
  `meal_description` TEXT NOT NULL,
  `meal_swedish_description` TEXT NOT NULL,
  `meal_dietRestriction` VARCHAR(50) NULL DEFAULT NULL,
  `meal_price` DECIMAL(6,2) NOT NULL,
  `meal_stock` INT UNSIGNED NOT NULL,
  `meal_kids` TINYINT(1) NULL,
  PRIMARY KEY (`meal_id`),
  UNIQUE INDEX `meal_ID_UNIQUE` (`meal_id` ASC) VISIBLE,
  UNIQUE INDEX `meal_name_UNIQUE` (`meal_name` ASC) VISIBLE,
  UNIQUE INDEX `meal_swedish_name_UNIQUE` (`meal_swedish_name` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `meal_drinks`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_drinks` (
  `meal_id` INT NOT NULL,
  `drink_id` INT NOT NULL,
  `drink_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`meal_id`, `drink_id`),
  INDEX `drink_ID_idx` (`drink_id` ASC) VISIBLE,
  CONSTRAINT `drink_ID`
    FOREIGN KEY (`drink_id`)
    REFERENCES `drinks` (`drink_id`),
  CONSTRAINT `mealD_ID`
    FOREIGN KEY (`meal_id`)
    REFERENCES `meal` (`meal_id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `meal_fries`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_fries` (
  `meal_id` INT NOT NULL,
  `fries_id` INT NOT NULL,
  `fries_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`meal_id`, `fries_id`),
  INDEX `fries_ID_idx` (`fries_id` ASC) VISIBLE,
  CONSTRAINT `fries_ID`
    FOREIGN KEY (`fries_id`)
    REFERENCES `fries` (`fries_id`),
  CONSTRAINT `meal_ID`
    FOREIGN KEY (`meal_id`)
    REFERENCES `meal` (`meal_id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `sauce`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `sauce` (
  `sauce_id` INT NOT NULL AUTO_INCREMENT,
  `sauce_name` VARCHAR(60) NOT NULL,
  `sauce_name_swedish` VARCHAR(60) NOT NULL,
  `sauce_description` TEXT NOT NULL,
  `sauce_description_swedish` TEXT NOT NULL,
  `sauce_price` DECIMAL(6,2) NOT NULL,
  `sauce_stock` INT UNSIGNED NOT NULL,
  `sauce_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  PRIMARY KEY (`sauce_id`),
  UNIQUE INDEX `sauce_id_UNIQUE` (`sauce_id` ASC) VISIBLE,
  UNIQUE INDEX `sauce_name_UNIQUE` (`sauce_name` ASC) VISIBLE,
  UNIQUE INDEX `sauce_name_swedish_UNIQUE` (`sauce_name_swedish` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `meal_sauce`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_sauce` (
  `meal_id` INT NOT NULL,
  `sauce_id` INT NOT NULL,
  `sauce_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`meal_id`, `sauce_id`),
  INDEX `sauce_IDmeal_idx` (`sauce_id` ASC) VISIBLE,
  CONSTRAINT `meal_IDsauce`
    FOREIGN KEY (`meal_id`)
    REFERENCES `meal` (`meal_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `sauce_IDmeal`
    FOREIGN KEY (`sauce_id`)
    REFERENCES `sauce` (`sauce_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `meat`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meat` (
  `meat_id` INT NOT NULL AUTO_INCREMENT,
  `meat_name` VARCHAR(60) NOT NULL,
  `meat_name_swedish` VARCHAR(60) NOT NULL,
  `meat_description` TEXT NOT NULL,
  `meat_description_swedish` TEXT NOT NULL,
  `meat_price` DECIMAL(6,2) NOT NULL,
  `meat_stock` INT UNSIGNED NOT NULL,
  `meat_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  `meat_size_kids` TINYINT(1) NOT NULL,
  PRIMARY KEY (`meat_id`),
  UNIQUE INDEX `meat_id_UNIQUE` (`meat_id` ASC) VISIBLE,
  UNIQUE INDEX `meat_name_UNIQUE` (`meat_name` ASC) VISIBLE,
  UNIQUE INDEX `meat_name_swedish_UNIQUE` (`meat_name_swedish` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bread`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bread` (
  `bread_id` INT NOT NULL AUTO_INCREMENT,
  `bread_name` VARCHAR(60) NOT NULL,
  `bread_name_swedish` VARCHAR(60) NOT NULL,
  `bread_description` TEXT NOT NULL,
  `bread_description_swedish` TEXT NOT NULL,
  `bread_price` DECIMAL(6,2) NOT NULL,
  `bread_stock` INT NOT NULL,
  `bread_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  `bread_size_kids` TINYINT(1) NOT NULL,
  PRIMARY KEY (`bread_id`),
  UNIQUE INDEX `bread_id_UNIQUE` (`bread_id` ASC) VISIBLE,
  UNIQUE INDEX `bread_name_UNIQUE` (`bread_name` ASC) VISIBLE,
  UNIQUE INDEX `bread_name_swedish_UNIQUE` (`bread_name_swedish` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `burger`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `burger` (
  `burger_id` INT NOT NULL AUTO_INCREMENT,
  `bread_id` INT NOT NULL,
  `burger_name` VARCHAR(60) NOT NULL,
  `burger_name_swedish` VARCHAR(60) NOT NULL,
  `burger_description` TEXT NOT NULL,
  `burger_description_swedish` TEXT NOT NULL,
  `burger_price` DECIMAL(6,2) NOT NULL,
  `burger_stock` INT UNSIGNED NOT NULL,
  `burger_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  `kids_size_burger` TINYINT(1) NOT NULL,
  PRIMARY KEY (`burger_id`),
  UNIQUE INDEX `burger_ID_UNIQUE` (`burger_id` ASC) VISIBLE,
  UNIQUE INDEX `burger_name_UNIQUE` (`burger_name` ASC) VISIBLE,
  UNIQUE INDEX `burger_name_swedish_UNIQUE` (`burger_name_swedish` ASC) VISIBLE,
  INDEX `bread_id_idx` (`bread_id` ASC) VISIBLE,
  CONSTRAINT `bread_id`
    FOREIGN KEY (`bread_id`)
    REFERENCES `bread` (`bread_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `vegetable`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `vegetable` (
  `vegetable_id` INT NOT NULL AUTO_INCREMENT,
  `vegetable_name` VARCHAR(60) NOT NULL,
  `vegetable_name_swedish` VARCHAR(60) NOT NULL,
  `vegetable_description` TEXT NOT NULL,
  `vegetable_description_swedish` TEXT NOT NULL,
  `vegetable_price` DECIMAL(6,2) NOT NULL,
  `vegetable_stock` INT UNSIGNED NOT NULL,
  `vegetable_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  PRIMARY KEY (`vegetable_id`),
  UNIQUE INDEX `vegetable_id_UNIQUE` (`vegetable_id` ASC) VISIBLE,
  UNIQUE INDEX `vegetable_name_UNIQUE` (`vegetable_name` ASC) VISIBLE,
  UNIQUE INDEX `vegetable_name_swedish_UNIQUE` (`vegetable_name_swedish` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `burger_sauce`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `burger_sauce` (
  `burger_id` INT NOT NULL,
  `sauce_id` INT NOT NULL,
  `sauce_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`burger_id`, `sauce_id`),
  INDEX `sauce_id_idx` (`sauce_id` ASC) VISIBLE,
  CONSTRAINT `burger_id`
    FOREIGN KEY (`burger_id`)
    REFERENCES `burger` (`burger_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `sauce_id`
    FOREIGN KEY (`sauce_id`)
    REFERENCES `sauce` (`sauce_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `burger_vegetable`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `burger_vegetable` (
  `burger_id` INT NOT NULL,
  `vegetable_id` INT NOT NULL,
  `vegetable_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`burger_id`, `vegetable_id`),
  INDEX `vegetable_id_idx` (`vegetable_id` ASC) VISIBLE,
  CONSTRAINT `burger_idVeg`
    FOREIGN KEY (`burger_id`)
    REFERENCES `burger` (`burger_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `vegetable_id`
    FOREIGN KEY (`vegetable_id`)
    REFERENCES `vegetable` (`vegetable_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `meal_burger`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_burger` (
  `burger_id` INT NOT NULL,
  `meal_id` INT NOT NULL,
  `count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`burger_id`, `meal_id`),
  INDEX `mealID_buger_idx` (`meal_id` ASC) VISIBLE,
  CONSTRAINT `burgerID_meal`
    FOREIGN KEY (`burger_id`)
    REFERENCES `burger` (`burger_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `mealID_buger`
    FOREIGN KEY (`meal_id`)
    REFERENCES `meal` (`meal_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `burger_meat`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `burger_meat` (
  `burger_id` INT NOT NULL,
  `meat_id` INT NOT NULL,
  `burger_meat_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`burger_id`, `meat_id`),
  INDEX `meatID_burger_idx` (`meat_id` ASC) VISIBLE,
  CONSTRAINT `burgerID_meat`
    FOREIGN KEY (`burger_id`)
    REFERENCES `burger` (`burger_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `meatID_burger`
    FOREIGN KEY (`meat_id`)
    REFERENCES `meat` (`meat_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `nuggets`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `nuggets` (
  `nugget_id` INT NOT NULL AUTO_INCREMENT,
  `nugget_name` VARCHAR(60) NOT NULL,
  `nugget_name_swedish` VARCHAR(60) NOT NULL,
  `nugget_description` TEXT NOT NULL,
  `nugget_description_swedish` TEXT NOT NULL,
  `nugget_price` DECIMAL(6,2) NOT NULL,
  `nugget_stock` INT UNSIGNED NOT NULL,
  `nugget_diet_restriction` VARCHAR(50) NULL DEFAULT NULL,
  `nugget_size` CHAR(3) NOT NULL,
  PRIMARY KEY (`nugget_id`),
  UNIQUE INDEX `nugget_name_UNIQUE` (`nugget_name` ASC) VISIBLE,
  UNIQUE INDEX `nugget_id_UNIQUE` (`nugget_id` ASC) VISIBLE,
  UNIQUE INDEX `nugget_name_swedish_UNIQUE` (`nugget_name_swedish` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `meal_nugget`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_nugget` (
  `meal_id` INT NOT NULL,
  `nugget_id` INT NOT NULL,
  `nugget_count` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`meal_id`, `nugget_id`),
  INDEX `nuggetIDmeal_idx` (`nugget_id` ASC) VISIBLE,
  CONSTRAINT `mealIDnuggets`
    FOREIGN KEY (`meal_id`)
    REFERENCES `meal` (`meal_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `nuggetIDmeal`
    FOREIGN KEY (`nugget_id`)
    REFERENCES `nuggets` (`nugget_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `cart`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `cart` (
  `cart_id` INT NOT NULL AUTO_INCREMENT,
  `items` VARCHAR(1000) NOT NULL,
  `final_price` DECIMAL(6,2) NOT NULL,
  PRIMARY KEY (`cart_id`),
  UNIQUE INDEX `cart_id_UNIQUE` (`cart_id` ASC) VISIBLE)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `translations`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `translations` (
  `en_name` VARCHAR(250) NOT NULL,
  `sv_name` VARCHAR(250) NOT NULL,
  PRIMARY KEY (`en_name`, `sv_name`))
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
