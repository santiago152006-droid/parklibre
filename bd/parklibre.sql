-- =====================================================================
--  Parqueadero ParkLibre - Script de la base de datos (SQLite)
--  Programación 1 - Parcial tercer corte - Variante 1
--  Estudiante: Santiago Rodriguez
--
--  2 tablas:
--    tipo_vehiculo : catálogo de tipos (CARRO, MOTO, BICICLETA)
--    vehiculo      : cada registro de ingreso/salida de un vehículo
--
--  Nota: la aplicación ejecuta estas mismas sentencias al iniciar
--  (clase parklibre.persistencia.ConexionBD), así que no es obligatorio
--  correr el script a mano.
-- =====================================================================

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS tipo_vehiculo (
    codigo  TEXT PRIMARY KEY,                -- CARRO, MOTO, BICICLETA
    nombre  TEXT NOT NULL UNIQUE
);

INSERT OR IGNORE INTO tipo_vehiculo (codigo, nombre) VALUES
    ('CARRO', 'Carro'),
    ('MOTO', 'Moto'),
    ('BICICLETA', 'Bicicleta');

CREATE TABLE IF NOT EXISTS vehiculo (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo           TEXT    NOT NULL,
    identificador  TEXT    NOT NULL,         -- siempre en mayúsculas
    propietario    TEXT    NOT NULL,
    fecha_ingreso  TEXT    NOT NULL,         -- 'aaaa-mm-dd hh:mm'
    fecha_salida   TEXT,                     -- NULL mientras está dentro
    lavado         INTEGER NOT NULL DEFAULT 0 CHECK (lavado IN (0, 1)),
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (tipo) REFERENCES tipo_vehiculo (codigo),
    CONSTRAINT ck_salida_posterior CHECK (fecha_salida IS NULL OR fecha_salida > fecha_ingreso)
);

-- Un mismo identificador no puede estar dos veces dentro (sin salida) al mismo tiempo.
CREATE UNIQUE INDEX IF NOT EXISTS ux_vehiculo_dentro
    ON vehiculo (identificador) WHERE fecha_salida IS NULL;
