-- Migración para bases de datos ya creadas antes de la introducción de motores.
-- Es idempotente: se puede ejecutar sobre un esquema que ya tenga la columna.

ALTER TABLE accion_catalogo ADD COLUMN IF NOT EXISTS motor VARCHAR(30);

-- Backfill: cada acción apunta al motor que la ejecuta.
UPDATE accion_catalogo SET motor = herramienta WHERE motor IS NULL;
UPDATE accion_catalogo SET motor = 'osquery'    WHERE codigo LIKE 'osquery_%';
UPDATE accion_catalogo SET motor = 'syft_grype' WHERE codigo IN ('inventario_vulns', 'actualizar_grype_db');
UPDATE accion_catalogo SET motor = 'clamav'     WHERE codigo IN ('escaneo_carpeta', 'actualizar_firmas');

ALTER TABLE accion_catalogo ALTER COLUMN motor SET NOT NULL;
