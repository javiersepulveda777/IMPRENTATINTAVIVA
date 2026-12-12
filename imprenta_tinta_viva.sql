CREATE DATABASE IF NOT EXISTS imprenta_tinta_viva;
USE imprenta_tinta_viva;

CREATE TABLE cliente (
    rut VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE pedido (
    codigo CHAR(8) PRIMARY KEY,
    tipo CHAR(3) NOT NULL,
    descripcion VARCHAR(60) NOT NULL,
    cantidad INT NOT NULL,
    fecha_ingreso DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    rut_cliente VARCHAR(10) NOT NULL,
    tamano VARCHAR(2),
    tipo_papel VARCHAR(10),
    laminado BOOLEAN,
    ancho DECIMAL(4,2),
    alto DECIMAL(4,2),
    material VARCHAR(10),
    paginas INT,
    encuadernacion VARCHAR(10),
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);
