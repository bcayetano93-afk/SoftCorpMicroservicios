-- Incidencias migradas desde Neon (mismos IDs).
-- id_registrado_por / id_tecnico: 1=jefe, 2=tecnico (Luis), 3=sistemas, 4=atorres (Ana), 5=crojas (Carlos)
INSERT IGNORE INTO incidencia (id_incidencia, codigo_equipo, problema, usuario_responsable, area, medio_reporte,
                               fecha_registro, id_registrado_por, id_tecnico, fecha_asignacion, estado,
                               ubicacion_equipo, fecha_traslado, fecha_solucion) VALUES
(1, 'PC-ADM-014', 'No inicia Windows', 'Rosa Paredes', 'Administración', 'TELEFONO', '2026-10-16 05:54:50', 3, 2, '2026-10-16 01:41:34', 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(2, 'PC-VEN-003', 'Impresora no reconocida', 'Miguel Ramos', 'Ventas', 'EMAIL', '2026-10-16 05:54:50', 1, 4, '2026-10-16 01:41:42', 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(3, 'PC-RRHH-008', 'Disco duro dañado', 'Pedro Salas', 'Recursos Humanos', 'EMAIL', '2026-10-16 05:54:50', 1, 5, '2026-10-16 05:54:50', 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(4, 'PC-LOG-011', 'Teclado no responde', 'Elena Cruz', 'Logística', 'TELEFONO', '2026-10-16 05:54:50', 3, 5, '2026-10-16 05:54:50', 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(5, 'PC-FIN-021', 'Conexión a red intermitente', 'Lucía Vega', 'Finanzas', 'TELEFONO', '2026-10-16 05:54:50', 1, 4, '2026-10-16 05:54:50', 'SOLUCIONADO', 'OFICINA_USUARIO', NULL, '2026-11-15 01:58:31'),
(6, 'PC-ADM-015', 'Hay una linea negra en medio de la pantalla', 'Elena Cruz', 'Logística', 'EMAIL', '2026-10-16 01:50:00', 1, NULL, NULL, 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(7, 'PC-CONT-09', 'No enciende el monitor', 'María Gómez', 'Contabilidad', 'TELEFONO', '2026-10-16 02:40:44', 1, 2, '2026-10-16 02:41:43', 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(8, 'PC-CONT-005', 'Fuente de poder quemada', 'Marcos Díaz', 'Contabilidad', 'EMAIL', '2026-11-11 01:58:31', 1, 2, '2026-11-11 01:58:31', 'SOLUCIONADO', 'AREA_SOPORTE', NULL, '2026-11-12 01:58:31'),
(9, 'PC-VEN-012', 'Lentitud extrema por disco lleno y caché', 'Sofía Castro', 'Ventas', 'TELEFONO', '2026-11-13 01:58:31', 3, 4, '2026-11-13 01:58:31', 'SOLUCIONADO', 'OFICINA_USUARIO', NULL, '2026-11-14 01:58:31'),
(10, 'PC-ADM-019', 'Memoria RAM defectuosa con pantallazo azul', 'Raúl Quispe', 'Administración', 'EMAIL', '2026-11-14 01:58:31', 1, 2, '2026-11-14 01:58:31', 'SOLUCIONADO', 'AREA_SOPORTE', '2026-11-14 05:58:31', '2026-11-27 08:34:47'),
(11, 'PC-ADM-690', 'Se apaga a cada rato', 'Rosa Paredes', 'Administración', 'TELEFONO', '2026-11-18 19:59:34', 1, NULL, NULL, 'PENDIENTE', 'OFICINA_USUARIO', NULL, NULL),
(12, 'PC-CONT-005', 'Sectores dañados en disco principal y errores de lectura', 'Marcos Díaz', 'Contabilidad', 'TELEFONO', '2026-11-05 23:19:03', 3, 4, '2026-11-05 23:19:03', 'SOLUCIONADO', 'AREA_SOPORTE', '2026-11-06 23:19:03', '2026-11-07 23:19:03'),
(13, 'PC-CONT-005', 'Sobrecalentamiento y apagado repentino del CPU', 'Marcos Díaz', 'Contabilidad', 'EMAIL', '2026-11-13 23:19:03', 1, 2, '2026-11-13 23:19:03', 'SOLUCIONADO', 'OFICINA_USUARIO', NULL, '2026-11-14 23:19:03');