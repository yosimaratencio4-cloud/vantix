-- Catálogo de la lista blanca. La IA/el usuario elige código, nunca escribe comandos.
-- Cada acción declara el motor de ejecución ("motor") que la atiende.

INSERT INTO accion_catalogo (codigo, herramienta, motor, descripcion, esquema_parametros, riesgo) VALUES
('osquery_procesos',    'osquery',    'osquery',    'Lista de procesos en ejecución',
   '{}', 'BAJO'),
('osquery_puertos',     'osquery',    'osquery',    'Puertos abiertos y proceso asociado',
   '{}', 'BAJO'),
('osquery_inicio',      'osquery',    'osquery',    'Programas de inicio',
   '{}', 'BAJO'),
('osquery_usuarios',    'osquery',    'osquery',    'Usuarios del sistema',
   '{}', 'BAJO'),
('inventario_vulns',    'syft_grype', 'syft_grype', 'Inventario y vulnerabilidades de una ruta',
   '{"ruta":{"tipo":"ruta"}}', 'BAJO'),
('escaneo_carpeta',     'clamav',     'clamav',     'Escaneo de una carpeta (solo reporta)',
   '{"ruta":{"tipo":"ruta"}}', 'MEDIO'),
('actualizar_grype_db', 'syft_grype', 'syft_grype', 'Actualizar base de vulnerabilidades (usa red)',
   '{}', 'MEDIO'),
('actualizar_firmas',   'clamav',     'clamav',     'Actualizar firmas de ClamAV (usa red)',
   '{}', 'MEDIO');
