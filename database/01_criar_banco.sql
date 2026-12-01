-- Execute no MySQL Workbench com uma conta com permissao para criar bancos.
-- NAO apaga tabelas nem cadastros existentes.
CREATE DATABASE IF NOT EXISTS aapm
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE aapm;
-- As tabelas pessoa, produto e movimentacao sao gerenciadas pelo JPA
-- quando o Spring Boot inicia (spring.jpa.hibernate.ddl-auto=update).
SHOW TABLES;
