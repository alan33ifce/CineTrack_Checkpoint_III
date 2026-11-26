CREATE DATABASE IF NOT EXISTS cinetrack
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cinetrack;

CREATE TABLE IF NOT EXISTS generos (
    id_genero INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_genero)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    PRIMARY KEY (id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS filmes (
    id_filme INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(200) NOT NULL,
    ano INT NOT NULL,
    id_genero INT NOT NULL,
    PRIMARY KEY (id_filme),
    CONSTRAINT fk_filmes_generos
        FOREIGN KEY (id_genero) REFERENCES generos(id_genero)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS avaliacoes (
    id_avaliacao INT NOT NULL AUTO_INCREMENT,
    nota DECIMAL(3,1) NOT NULL,
    comentario TEXT,
    id_usuario INT NOT NULL,
    id_filme INT NOT NULL,
    PRIMARY KEY (id_avaliacao),
    CONSTRAINT fk_avaliacoes_usuarios
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    CONSTRAINT fk_avaliacoes_filmes
        FOREIGN KEY (id_filme) REFERENCES filmes(id_filme),
    CONSTRAINT ck_nota_intervalo CHECK (nota >= 0 AND nota <= 10)
) ENGINE=InnoDB;

