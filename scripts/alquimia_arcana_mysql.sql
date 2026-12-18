DROP DATABASE IF EXISTS alquimia_arcana_eft;
CREATE DATABASE alquimia_arcana_eft CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE alquimia_arcana_eft;

CREATE TABLE productor (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) COLLATE utf8mb4_bin NOT NULL,
    CONSTRAINT pk_productor PRIMARY KEY (id),
    CONSTRAINT uq_productor_nombre UNIQUE (nombre),
    CONSTRAINT ck_productor_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) BETWEEN 1 AND 80)
) ENGINE=InnoDB;

CREATE TABLE tipo_pocion (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_pocion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_pocion_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

CREATE TABLE pocion (
    id INT NOT NULL AUTO_INCREMENT,
    id_tipo INT NOT NULL,
    productor_id INT NOT NULL,
    cantidad INT NOT NULL,
    tamanio INT NOT NULL,
    calidad  ENUM('Baja','Media','Alta') NOT NULL,
    botella_reutilizable BOOLEAN NOT NULL,
    CONSTRAINT pk_pocion PRIMARY KEY (id),
    CONSTRAINT fk_pocion_tipo FOREIGN KEY (id_tipo)
        REFERENCES tipo_pocion (id_tipo),
    CONSTRAINT fk_pocion_productor FOREIGN KEY (productor_id)
        REFERENCES productor (id),
    CONSTRAINT ck_pocion_cantidad CHECK (cantidad BETWEEN 0 AND 100),
    CONSTRAINT ck_pocion_tamanio CHECK (tamanio BETWEEN 10 AND 500)
) ENGINE=InnoDB;

CREATE TABLE pocion_vida (
    pocion_id INT NOT NULL,
    vida_restaurada INT NOT NULL,
    recuperacion_inmediata BOOLEAN NOT NULL,
    CONSTRAINT pk_pocion_vida PRIMARY KEY (pocion_id),
    CONSTRAINT fk_pocion_vida_pocion FOREIGN KEY (pocion_id)
        REFERENCES pocion (id) ON DELETE CASCADE,
    CONSTRAINT ck_pocion_vida_restaurada CHECK (vida_restaurada BETWEEN 1 AND 1000)
) ENGINE=InnoDB;

CREATE TABLE pocion_mana (
    pocion_id INT NOT NULL,
    mana_restaurado INT NOT NULL,
    potenciacion_magica BOOLEAN NOT NULL,
    CONSTRAINT pk_pocion_mana PRIMARY KEY (pocion_id),
    CONSTRAINT fk_pocion_mana_pocion FOREIGN KEY (pocion_id)
        REFERENCES pocion (id) ON DELETE CASCADE,
    CONSTRAINT ck_pocion_mana_restaurado CHECK (mana_restaurado BETWEEN 1 AND 1000)
) ENGINE=InnoDB;

INSERT INTO tipo_pocion (id_tipo, descripcion) VALUES (1, 'Poción de vida');
INSERT INTO tipo_pocion (id_tipo, descripcion) VALUES (2, 'Poción de maná');
