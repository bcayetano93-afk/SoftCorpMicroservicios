-- Datos de soporte migrados desde Neon (mismos IDs). INSERT IGNORE = si el id ya existe, se omite (idempotente).
-- id_incidencia → incidencias de ms-incidencias (7, 8, 10, 12, 13...)
-- id_tecnico / id_autor → usuarios de ms-acceso: 2=Luis Mendoza, 4=Ana Torres, 5=Carlos Rojas

-- HU07: solicitudes de repuesto
INSERT IGNORE INTO solicitud_repuesto (id_solicitud, id_incidencia, id_tecnico, codigo_repuesto, nombre_repuesto, cantidad,
                                       justificacion, trasladar_equipo, fecha_traslado, estado, fecha_solicitud, fecha_respuesta) VALUES
(1, 8, 2, 'REP-PSU-001', 'Fuente de poder ATX 500W', 1, 'La fuente original no enciende tras corte eléctrico', TRUE, '2026-11-11 01:58:31', 'RECIBIDO', '2026-11-15 01:58:31', '2026-11-12 01:58:31'),
(2, 10, 2, 'REP-RAM-008', 'Memoria RAM DDR4 8GB 3200MHz', 1, 'Módulo actual arroja errores en diagnóstico de memoria', TRUE, '2026-11-14 05:58:31', 'RECIBIDO', '2026-11-15 01:58:31', '2026-11-27 08:34:07'),
(3, 12, 4, 'REP-SSD-002', 'Disco SSD NVMe 512GB', 1, 'El disco mecánico presenta sectores defectuosos irrecuperables', TRUE, '2026-11-06 23:19:03', 'RECIBIDO', '2026-11-06 23:19:03', '2026-11-07 23:19:03'),
(4, 7, 2, 'REP-SSD-001', 'Disco SSD 512GB TEAMGROUP', 2, 'requiero este repuesto con urgencia', FALSE, NULL, 'SOLICITADO', '2026-11-27 08:26:48', NULL);

-- HU08: informes técnicos
INSERT IGNORE INTO informe_tecnico (id_informe, id_incidencia, id_tecnico, diagnostico, solucion_aplicada,
                                    piezas_cambiadas, lugar_solucion, fecha_informe) VALUES
(1, 5, 4, 'Cable UTP con conector RJ45 flojo en el punto de red', 'Se crimpó un nuevo conector RJ45 y se verificó conectividad estable', 'Conector RJ45 Cat6', 'OFICINA_USUARIO', '2026-11-13 01:58:31'),
(2, 8, 2, 'Fuente de poder sin voltaje de salida en riel de 12V', 'Se trasladó el CPU a soporte, se reemplazó la fuente y se probó estabilidad', 'Fuente de poder ATX 500W (REP-PSU-001)', 'AREA_SOPORTE', '2026-11-12 01:58:31'),
(3, 12, 4, 'Diagnóstico SMART en estado crítico con fallos de lectura', 'Se trasladó a soporte, se reemplazó el disco por SSD NVMe y se clonó el sistema', 'Disco SSD NVMe 512GB (REP-SSD-002)', 'AREA_SOPORTE', '2026-11-07 23:19:03'),
(4, 13, 2, 'Pasta térmica reseca y obstrucción de polvo en disipador del procesador', 'Limpieza interna completa y cambio de pasta térmica en oficina del usuario', 'Pasta térmica', 'OFICINA_USUARIO', '2026-11-14 23:19:03'),
(5, 10, 2, 'MEMORIA RAM SIN MANTENIMIENTO CON POLVO', 'LIMPIEZA DE RAM Y MANTENIMIENTO', NULL, 'AREA_SOPORTE', '2026-11-27 08:34:47');

-- HU09: diccionario de fallas
INSERT IGNORE INTO diccionario_falla (id_falla, codigo_falla, titulo, categoria, sintomas, causa_probable,
                                      solucion, id_autor, created_at, updated_at) VALUES
(1, 'FAL-WIN-001', 'Windows no inicia tras actualización', 'SISTEMA_OPERATIVO', 'Pantalla azul o bucle de reparación automática al encender', 'Corrupción de archivos de arranque BCD o actualización incompleta', 'Ingresar a Modo de recuperación, ejecutar bootrec /fixmbr, bootrec /rebuildbcd y sfc /scannow.', 2, '2026-11-15 01:58:31', NULL),
(2, 'FAL-RED-002', 'Conexión de red intermitente', 'RED', 'Desconexiones continuas del sistema corporativo o ping con pérdida de paquetes', 'Conector RJ45 deteriorado o controlador de tarjeta de red desactualizado', 'Probar con cable certificado, recrimpar conector RJ45 y reinstalar driver Ethernet.', 4, '2026-11-15 01:58:31', NULL),
(3, 'FAL-IMP-003', 'Impresora en red no reconocida', 'IMPRESORA', 'Documentos quedan en cola y el equipo muestra estado Sin conexión', 'Cambio de IP asignada por DHCP o servicio Spooler detenido', 'Reiniciar cola de impresión (net stop/start spooler) y asignar IP fija en el puerto TCP/IP.', 5, '2026-11-15 01:58:32', NULL),
(4, 'FAL-HW-004', 'Pantallazos azules frecuentes (BSOD)', 'HARDWARE', 'Reinicios inesperados con código MEMORY_MANAGEMENT', 'Módulo de memoria RAM dañado o contactos sulfatados', 'Ejecutar MemTest86, limpiar pines con alcohol isopropílico o solicitar reemplazo de RAM.', 2, '2026-11-15 01:58:32', NULL),
(5, 'FAL-RED-001', 'Sin conexión a internet', 'RED', 'El equipo muestra red sin acceso a internet', 'Cable de red dañado o DHCP sin respuesta', 'Revisar el cable, ejecutar ipconfig /renew y reiniciar el router', 2, '2026-11-18 20:21:41', NULL);
