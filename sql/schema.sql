-- Skrip pembuatan database Dilarang Lewat
CREATE DATABASE IF NOT EXISTS db_benteng CHARACTER SET utf8mb4;
USE db_benteng;

CREATE TABLE IF NOT EXISTS pemain (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nama   VARCHAR(30) NOT NULL UNIQUE,
    dibuat TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS skor (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    id_pemain INT NOT NULL,
    skor      INT NOT NULL,
    tingkat   VARCHAR(10) NOT NULL,
    gelombang INT NOT NULL,
    waktu     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pemain) REFERENCES pemain(id) ON DELETE CASCADE
);

-- Data contoh
INSERT IGNORE INTO pemain(nama) VALUES ('Jaw'), ('Budi'), ('Sari');

INSERT INTO skor(id_pemain, skor, tingkat, gelombang) VALUES
  ((SELECT id FROM pemain WHERE nama = 'Jaw'),  2700, 'Sulit', 10),
  ((SELECT id FROM pemain WHERE nama = 'Jaw'),  3160, 'Mudah', 10),
  ((SELECT id FROM pemain WHERE nama = 'Budi'),  820, 'Mudah',  5),
  ((SELECT id FROM pemain WHERE nama = 'Sari'), 1450, 'Sulit',  7);
