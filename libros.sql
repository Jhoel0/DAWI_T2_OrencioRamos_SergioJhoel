CREATE DATABASE IF NOT EXISTS bd_libros;
USE bd_libros;

CREATE TABLE IF NOT EXISTS libros (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(100) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    isbn VARCHAR(150) NOT NULL,
    stock INT NOT NULL,
    PRIMARY KEY (id),

    CONSTRAINT uk_libros_isbn UNIQUE (isbn),
    CONSTRAINT chk_libros_stock CHECK (stock >= 0)
);