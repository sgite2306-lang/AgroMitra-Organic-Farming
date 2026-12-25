-- =====================================================================
-- AgroMitra – Organic Farming Guidance System
-- MySQL 8.x Database Schema
-- =====================================================================

CREATE DATABASE IF NOT EXISTS agromitra_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE agromitra_db;

-- 1. Admin Users
CREATE TABLE IF NOT EXISTS admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_admin_users_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Organic Fertilizers
CREATE TABLE IF NOT EXISTS organic_fertilizers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    ingredients TEXT NOT NULL,
    preparation_method TEXT NOT NULL,
    application_rate VARCHAR(255) NOT NULL,
    benefits TEXT NOT NULL,
    best_for_crops VARCHAR(255) NOT NULL,
    image_url VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_organic_fertilizers_name UNIQUE (name),
    INDEX idx_fertilizers_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Natural Pest Controls
CREATE TABLE IF NOT EXISTS pest_controls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    pest_target VARCHAR(200) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    ingredients TEXT NOT NULL,
    preparation_method TEXT NOT NULL,
    application_method TEXT NOT NULL,
    precautions TEXT NOT NULL,
    effectiveness_notes VARCHAR(300) NOT NULL,
    image_url VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_pest_controls_name UNIQUE (name),
    INDEX idx_pest_controls_category (category),
    INDEX idx_pest_controls_target (pest_target)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Sustainable Farming Techniques
CREATE TABLE IF NOT EXISTS sustainable_techniques (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    category VARCHAR(60) NOT NULL,
    summary TEXT NOT NULL,
    detailed_steps TEXT NOT NULL,
    benefits TEXT NOT NULL,
    resource_requirements VARCHAR(300) NOT NULL,
    season_applicability VARCHAR(120) NOT NULL,
    image_url VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_sustainable_techniques_title UNIQUE (title),
    INDEX idx_techniques_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Crop Guidance
CREATE TABLE IF NOT EXISTS crop_guidance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    crop_name VARCHAR(120) NOT NULL,
    crop_type VARCHAR(60) NOT NULL,
    season VARCHAR(40) NOT NULL,
    soil_type VARCHAR(180) NOT NULL,
    water_requirement VARCHAR(180) NOT NULL,
    spacing VARCHAR(120) NOT NULL,
    duration_days INT NOT NULL,
    organic_nutrient_plan TEXT NOT NULL,
    pest_management_tips TEXT NOT NULL,
    harvest_notes TEXT NOT NULL,
    recommended_fertilizer_id BIGINT NULL,
    recommended_pest_control_id BIGINT NULL,
    image_url VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_crop_guidance_name UNIQUE (crop_name),
    CONSTRAINT fk_crop_recommended_fertilizer
        FOREIGN KEY (recommended_fertilizer_id)
        REFERENCES organic_fertilizers (id)
        ON DELETE SET NULL,
    CONSTRAINT fk_crop_recommended_pest_control
        FOREIGN KEY (recommended_pest_control_id)
        REFERENCES pest_controls (id)
        ON DELETE SET NULL,
    INDEX idx_crop_type (crop_type),
    INDEX idx_crop_season (season)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
