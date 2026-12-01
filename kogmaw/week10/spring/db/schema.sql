-- Run against an empty MySQL database before starting the prod profile.
CREATE DATABASE IF NOT EXISTS movie_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE movie_db;
CREATE TABLE IF NOT EXISTS member (
  member_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(254) NOT NULL,
  password VARCHAR(60) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT uk_member_email UNIQUE (email),
  CONSTRAINT uk_member_nickname UNIQUE (nickname)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rating (
  rating_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  member_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  score TINYINT NOT NULL,
  comment TEXT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT uk_rating_member_movie UNIQUE (member_id, movie_id),
  CONSTRAINT fk_rating_member FOREIGN KEY (member_id) REFERENCES member(member_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS favorite (
  favorite_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  member_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT uk_favorite_member_movie UNIQUE (member_id, movie_id),
  CONSTRAINT fk_favorite_member FOREIGN KEY (member_id) REFERENCES member(member_id)
) ENGINE=InnoDB;
