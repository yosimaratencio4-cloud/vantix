-- Introduce el concepto de motor de ejecución en el catálogo de acciones.
ALTER TABLE accion_catalogo ADD COLUMN motor VARCHAR(30);

UPDATE accion_catalogo SET motor = herramienta WHERE motor IS NULL;
UPDATE accion_catalogo SET motor = 'osquery'    WHERE codigo LIKE 'osquery_%';
UPDATE accion_catalogo SET motor = 'syft_grype' WHERE codigo IN ('inventario_vulns', 'actualizar_grype_db');
UPDATE accion_catalogo SET motor = 'clamav'     WHERE codigo IN ('escaneo_carpeta', 'actualizar_firmas');

ALTER TABLE accion_catalogo ALTER COLUMN motor SET NOT NULL;
