-- ============================================================
-- VIAJES AJT - DATOS SEMILLA PARA DESARROLLO (T-SQL / SQL Server)
-- Script idempotente (IF NOT EXISTS). Nunca ejecuta DROP DATABASE.
-- Cuentas de prueba:
--   admin@viajesajt.pe   -> admin123
--   cliente@viajesajt.pe -> cliente123
-- ============================================================

USE viajes_ajt;
GO

-- 0. ROLES, CIUDADES Y TRANSPORTES BASE
IF NOT EXISTS (SELECT 1 FROM roles WHERE nombre = N'CLIENTE')
    INSERT INTO roles (nombre, descripcion) VALUES (N'CLIENTE', N'Reserva paquetes, paga y registra reclamaciones');
IF NOT EXISTS (SELECT 1 FROM roles WHERE nombre = N'ADMINISTRADOR')
    INSERT INTO roles (nombre, descripcion) VALUES (N'ADMINISTRADOR', N'Arma paquetes, valida pagos y responde reclamaciones');

IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Lima' AND pais = N'Peru')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Lima', N'Peru');
IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Cusco' AND pais = N'Peru')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Cusco', N'Peru');
IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Arequipa' AND pais = N'Peru')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Arequipa', N'Peru');
IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Iquitos' AND pais = N'Peru')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Iquitos', N'Peru');
IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Cancun' AND pais = N'Mexico')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Cancun', N'Mexico');
IF NOT EXISTS (SELECT 1 FROM ciudades WHERE nombre = N'Buenos Aires' AND pais = N'Argentina')
    INSERT INTO ciudades (nombre, pais) VALUES (N'Buenos Aires', N'Argentina');

IF NOT EXISTS (SELECT 1 FROM transportes WHERE nombre = N'LATAM Airlines')
    INSERT INTO transportes (nombre, tipo, activo) VALUES (N'LATAM Airlines', N'AEREO', 1);
IF NOT EXISTS (SELECT 1 FROM transportes WHERE nombre = N'Sky Airline')
    INSERT INTO transportes (nombre, tipo, activo) VALUES (N'Sky Airline', N'AEREO', 1);
IF NOT EXISTS (SELECT 1 FROM transportes WHERE nombre = N'Cruz del Sur')
    INSERT INTO transportes (nombre, tipo, activo) VALUES (N'Cruz del Sur', N'TERRESTRE', 1);
GO

-- 1. PERSONAS BASE Y PASAJEROS DE PRUEBA
IF NOT EXISTS (SELECT 1 FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'00000001')
    INSERT INTO personas (nombres, apellidos, tipo_documento, numero_documento, fecha_nacimiento, telefono)
    VALUES (N'Administrador', N'Principal AJT', N'DNI', N'00000001', '1985-05-15', N'999888777');

IF NOT EXISTS (SELECT 1 FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'72345678')
    INSERT INTO personas (nombres, apellidos, tipo_documento, numero_documento, fecha_nacimiento, telefono)
    VALUES (N'Juan Carlos', N'Pérez Gómez', N'DNI', N'72345678', '1995-10-20', N'987654321');

IF NOT EXISTS (SELECT 1 FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'80112233')
    INSERT INTO personas (nombres, apellidos, tipo_documento, numero_documento, fecha_nacimiento, telefono)
    VALUES (N'Mateo', N'Pérez Salas', N'DNI', N'80112233', '2025-09-10', NULL);

IF NOT EXISTS (SELECT 1 FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'74556677')
    INSERT INTO personas (nombres, apellidos, tipo_documento, numero_documento, fecha_nacimiento, telefono)
    VALUES (N'Lucía', N'Salas Torres', N'DNI', N'74556677', '1997-03-12', N'955443322');
GO

-- 2. USUARIOS (admin123 y cliente123 con hash BCrypt)
DECLARE @idRolAdmin TINYINT = (SELECT id_rol FROM roles WHERE nombre = N'ADMINISTRADOR');
DECLARE @idRolCliente TINYINT = (SELECT id_rol FROM roles WHERE nombre = N'CLIENTE');
DECLARE @idPerAdmin INT = (SELECT id_persona FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'00000001');
DECLARE @idPerCliente INT = (SELECT id_persona FROM personas WHERE tipo_documento = N'DNI' AND numero_documento = N'72345678');

IF NOT EXISTS (SELECT 1 FROM usuarios WHERE email = N'admin@viajesajt.pe')
    INSERT INTO usuarios (id_persona, id_rol, email, password_hash, activo)
    VALUES (@idPerAdmin, @idRolAdmin, N'admin@viajesajt.pe', N'$2y$10$a5VnntdFa3cvzzGBV3WgJOekn40rUtVqbOc121bgwSIu3RrWFBdnu', 1);

IF NOT EXISTS (SELECT 1 FROM usuarios WHERE email = N'cliente@viajesajt.pe')
    INSERT INTO usuarios (id_persona, id_rol, email, password_hash, activo)
    VALUES (@idPerCliente, @idRolCliente, N'cliente@viajesajt.pe', N'$2y$10$s2qgjOAprHS23gmcSR9ode4YxirGVM8j7nOwS01MEpGFdYehTJOaq', 1);
GO

-- 3. HOSPEDAJES (>= 5)
DECLARE @idCusco INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cusco');
DECLARE @idArequipa INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Arequipa');
DECLARE @idIquitos INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Iquitos');
DECLARE @idCancun INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cancun');
DECLARE @idBuenosAires INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Buenos Aires');

IF NOT EXISTS (SELECT 1 FROM hospedajes WHERE nombre = N'Hotel Monasterio Cusco')
    INSERT INTO hospedajes (id_ciudad, nombre, direccion, estrellas, telefono, activo)
    VALUES (@idCusco, N'Hotel Monasterio Cusco', N'Calle Palacios 136, Cusco', 5, N'084240456', 1);

IF NOT EXISTS (SELECT 1 FROM hospedajes WHERE nombre = N'Casa Andina Select Arequipa')
    INSERT INTO hospedajes (id_ciudad, nombre, direccion, estrellas, telefono, activo)
    VALUES (@idArequipa, N'Casa Andina Select Arequipa', N'Portal de Flores 116, Arequipa', 4, N'054202070', 1);

IF NOT EXISTS (SELECT 1 FROM hospedajes WHERE nombre = N'DoubleTree by Hilton Iquitos')
    INSERT INTO hospedajes (id_ciudad, nombre, direccion, estrellas, telefono, activo)
    VALUES (@idIquitos, N'DoubleTree by Hilton Iquitos', N'Plaza de Armas s/n, Iquitos', 4, N'065222555', 1);

IF NOT EXISTS (SELECT 1 FROM hospedajes WHERE nombre = N'Riu Palace Peninsula Cancún')
    INSERT INTO hospedajes (id_ciudad, nombre, direccion, estrellas, telefono, activo)
    VALUES (@idCancun, N'Riu Palace Peninsula Cancún', N'Blvd. Kukulcán Km 5.5, Cancún', 5, N'9988487700', 1);

IF NOT EXISTS (SELECT 1 FROM hospedajes WHERE nombre = N'Alvear Palace Hotel')
    INSERT INTO hospedajes (id_ciudad, nombre, direccion, estrellas, telefono, activo)
    VALUES (@idBuenosAires, N'Alvear Palace Hotel', N'Av. Alvear 1891, Buenos Aires', 5, N'1148082100', 1);
GO

-- 4. PAQUETES TURÍSTICOS (>= 6, mezcla NACIONAL/INTERNACIONAL, fechas futuras 2027, pocos cupos y 1 AGOTADO)
DECLARE @idAdmin INT = (SELECT TOP 1 id_usuario FROM usuarios WHERE email = N'admin@viajesajt.pe');
DECLARE @idCusco INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cusco');
DECLARE @idArequipa INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Arequipa');
DECLARE @idIquitos INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Iquitos');
DECLARE @idCancun INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cancun');
DECLARE @idBuenosAires INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Buenos Aires');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Cusco Imperial y Machu Picchu')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idCusco, @idAdmin, N'Cusco Imperial y Machu Picchu', N'Recorrido inolvidable por la ciudad imperial de Cusco, Valle Sagrado y la ciudadela de Machu Picchu.', N'NACIONAL', '2027-02-10', '2027-02-15', 1250.00, 25, 22, N'assets/img/hero/hero-home.jpg', N'DISPONIBLE');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Cancún Caribe y Playas Paradisíacas')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idCancun, @idAdmin, N'Cancún Caribe y Playas Paradisíacas', N'Disfruta de las mejores playas del Caribe mexicano con régimen todo incluido en hotel resort 5 estrellas.', N'INTERNACIONAL', '2027-03-10', '2027-03-16', 3450.00, 20, 3, N'assets/img/hero/hero-home.jpg', N'DISPONIBLE');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Arequipa Ciudad Blanca y Cañón del Colca')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idArequipa, @idAdmin, N'Arequipa Ciudad Blanca y Cañón del Colca', N'Visita al Monasterio de Santa Catalina, miradores coloniales y avistamiento del cóndor andino.', N'NACIONAL', '2027-01-20', '2027-01-24', 890.00, 30, 28, N'assets/img/hero/hero-home.jpg', N'DISPONIBLE');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Iquitos Amazónico y Río Marañón')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idIquitos, @idAdmin, N'Iquitos Amazónico y Río Marañón', N'Expedición por la selva peruana, reserva Pacaya Samiria y lodge ecológico frente al río Amazonas.', N'NACIONAL', '2027-04-05', '2027-04-09', 1420.00, 16, 2, N'assets/img/hero/hero-home.jpg', N'DISPONIBLE');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Buenos Aires Tango y Cultura')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idBuenosAires, @idAdmin, N'Buenos Aires Tango y Cultura', N'City tour por Puerto Madero, San Telmo, La Boca y noche de gala con show de tango tradicional.', N'INTERNACIONAL', '2027-05-12', '2027-05-17', 2780.00, 18, 15, N'assets/img/hero/hero-home.jpg', N'DISPONIBLE');

IF NOT EXISTS (SELECT 1 FROM paquetes WHERE nombre = N'Cusco Semana Santa Exclusivo')
    INSERT INTO paquetes (id_ciudad_destino, id_usuario_creador, nombre, descripcion, ambito, fecha_salida, fecha_retorno, precio, cupo_total, cupos_disponibles, imagen_url, estado)
    VALUES (@idCusco, @idAdmin, N'Cusco Semana Santa Exclusivo', N'Edición especial de temporada alta con boletos de tren panorámico incluidos.', N'NACIONAL', '2027-03-25', '2027-03-29', 1690.00, 12, 0, N'assets/img/hero/hero-home.jpg', N'AGOTADO');
GO

-- 5. TRAMOS DE TRANSPORTE Y HOSPEDAJES POR PAQUETE
DECLARE @idLima INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Lima');
DECLARE @idCusco INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cusco');
DECLARE @idArequipa INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Arequipa');
DECLARE @idIquitos INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Iquitos');
DECLARE @idCancun INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Cancun');
DECLARE @idBuenosAires INT = (SELECT TOP 1 id_ciudad FROM ciudades WHERE nombre = N'Buenos Aires');

DECLARE @idLatam INT = (SELECT TOP 1 id_transporte FROM transportes WHERE nombre = N'LATAM Airlines');
DECLARE @idSky INT = (SELECT TOP 1 id_transporte FROM transportes WHERE nombre = N'Sky Airline');
DECLARE @idCruz INT = (SELECT TOP 1 id_transporte FROM transportes WHERE nombre = N'Cruz del Sur');

DECLARE @pCusco INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Cusco Imperial y Machu Picchu');
DECLARE @pCancun INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Cancún Caribe y Playas Paradisíacas');
DECLARE @pArequipa INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Arequipa Ciudad Blanca y Cañón del Colca');
DECLARE @pIquitos INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Iquitos Amazónico y Río Marañón');
DECLARE @pBuenosAires INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Buenos Aires Tango y Cultura');

IF @pCusco IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_transportes WHERE id_paquete = @pCusco)
BEGIN
    INSERT INTO paquete_transportes (id_paquete, id_transporte, id_ciudad_origen, id_ciudad_destino, tramo, orden, codigo_servicio, fecha_hora_salida, fecha_hora_llegada) VALUES
    (@pCusco, @idLatam, @idLima, @idCusco, N'IDA', 1, N'LA-2015', '2027-02-10 07:00:00', '2027-02-10 08:20:00'),
    (@pCusco, @idLatam, @idCusco, @idLima, N'RETORNO', 2, N'LA-2016', '2027-02-15 18:00:00', '2027-02-15 19:20:00');
END

IF @pCancun IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_transportes WHERE id_paquete = @pCancun)
BEGIN
    INSERT INTO paquete_transportes (id_paquete, id_transporte, id_ciudad_origen, id_ciudad_destino, tramo, orden, codigo_servicio, fecha_hora_salida, fecha_hora_llegada) VALUES
    (@pCancun, @idLatam, @idLima, @idCancun, N'IDA', 1, N'LA-2450', '2027-03-10 08:00:00', '2027-03-10 14:15:00'),
    (@pCancun, @idLatam, @idCancun, @idLima, N'RETORNO', 2, N'LA-2451', '2027-03-16 15:30:00', '2027-03-16 21:45:00');
END

IF @pArequipa IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_transportes WHERE id_paquete = @pArequipa)
BEGIN
    INSERT INTO paquete_transportes (id_paquete, id_transporte, id_ciudad_origen, id_ciudad_destino, tramo, orden, codigo_servicio, fecha_hora_salida, fecha_hora_llegada) VALUES
    (@pArequipa, @idCruz, @idLima, @idArequipa, N'IDA', 1, N'CDS-410', '2027-01-20 20:00:00', '2027-01-21 10:30:00'),
    (@pArequipa, @idSky, @idArequipa, @idLima, N'RETORNO', 2, N'H2-5102', '2027-01-24 17:00:00', '2027-01-24 18:30:00');
END

IF @pIquitos IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_transportes WHERE id_paquete = @pIquitos)
BEGIN
    INSERT INTO paquete_transportes (id_paquete, id_transporte, id_ciudad_origen, id_ciudad_destino, tramo, orden, codigo_servicio, fecha_hora_salida, fecha_hora_llegada) VALUES
    (@pIquitos, @idSky, @idLima, @idIquitos, N'IDA', 1, N'H2-5301', '2027-04-05 09:15:00', '2027-04-05 11:05:00'),
    (@pIquitos, @idSky, @idIquitos, @idLima, N'RETORNO', 2, N'H2-5302', '2027-04-09 16:40:00', '2027-04-09 18:30:00');
END

IF @pBuenosAires IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_transportes WHERE id_paquete = @pBuenosAires)
BEGIN
    INSERT INTO paquete_transportes (id_paquete, id_transporte, id_ciudad_origen, id_ciudad_destino, tramo, orden, codigo_servicio, fecha_hora_salida, fecha_hora_llegada) VALUES
    (@pBuenosAires, @idLatam, @idLima, @idBuenosAires, N'IDA', 1, N'LA-2429', '2027-05-12 22:30:00', '2027-05-13 04:55:00'),
    (@pBuenosAires, @idLatam, @idBuenosAires, @idLima, N'RETORNO', 2, N'LA-2428', '2027-05-17 19:00:00', '2027-05-17 21:50:00');
END

DECLARE @hCusco INT = (SELECT TOP 1 id_hospedaje FROM hospedajes WHERE nombre = N'Hotel Monasterio Cusco');
DECLARE @hCancun INT = (SELECT TOP 1 id_hospedaje FROM hospedajes WHERE nombre = N'Riu Palace Peninsula Cancún');
DECLARE @hArequipa INT = (SELECT TOP 1 id_hospedaje FROM hospedajes WHERE nombre = N'Casa Andina Select Arequipa');
DECLARE @hIquitos INT = (SELECT TOP 1 id_hospedaje FROM hospedajes WHERE nombre = N'DoubleTree by Hilton Iquitos');
DECLARE @hBuenosAires INT = (SELECT TOP 1 id_hospedaje FROM hospedajes WHERE nombre = N'Alvear Palace Hotel');

IF @pCusco IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_hospedajes WHERE id_paquete = @pCusco)
    INSERT INTO paquete_hospedajes (id_paquete, id_hospedaje, fecha_checkin, fecha_checkout, tipo_habitacion, regimen)
    VALUES (@pCusco, @hCusco, '2027-02-10', '2027-02-15', N'DOBLE', N'DESAYUNO');

IF @pCancun IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_hospedajes WHERE id_paquete = @pCancun)
    INSERT INTO paquete_hospedajes (id_paquete, id_hospedaje, fecha_checkin, fecha_checkout, tipo_habitacion, regimen)
    VALUES (@pCancun, @hCancun, '2027-03-10', '2027-03-16', N'DOBLE', N'TODO_INCLUIDO');

IF @pArequipa IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_hospedajes WHERE id_paquete = @pArequipa)
    INSERT INTO paquete_hospedajes (id_paquete, id_hospedaje, fecha_checkin, fecha_checkout, tipo_habitacion, regimen)
    VALUES (@pArequipa, @hArequipa, '2027-01-21', '2027-01-24', N'DOBLE', N'DESAYUNO');

IF @pIquitos IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_hospedajes WHERE id_paquete = @pIquitos)
    INSERT INTO paquete_hospedajes (id_paquete, id_hospedaje, fecha_checkin, fecha_checkout, tipo_habitacion, regimen)
    VALUES (@pIquitos, @hIquitos, '2027-04-05', '2027-04-09', N'FAMILIAR', N'MEDIA_PENSION');

IF @pBuenosAires IS NOT NULL AND NOT EXISTS (SELECT 1 FROM paquete_hospedajes WHERE id_paquete = @pBuenosAires)
    INSERT INTO paquete_hospedajes (id_paquete, id_hospedaje, fecha_checkin, fecha_checkout, tipo_habitacion, regimen)
    VALUES (@pBuenosAires, @hBuenosAires, '2027-05-13', '2027-05-17', N'DOBLE', N'DESAYUNO');
GO

-- 6. RESERVAS DE EJEMPLO (PAGADA y PENDIENTE), PASAJEROS (INCLUYENDO INFANTE) Y PAGOS
DECLARE @idCliente INT = (SELECT TOP 1 id_usuario FROM usuarios WHERE email = N'cliente@viajesajt.pe');
DECLARE @idAdmin INT = (SELECT TOP 1 id_usuario FROM usuarios WHERE email = N'admin@viajesajt.pe');
DECLARE @idPerCliente INT = (SELECT TOP 1 id_persona FROM personas WHERE numero_documento = N'72345678');
DECLARE @idPerInfante INT = (SELECT TOP 1 id_persona FROM personas WHERE numero_documento = N'80112233');
DECLARE @idPerAdulto2 INT = (SELECT TOP 1 id_persona FROM personas WHERE numero_documento = N'74556677');
DECLARE @pCusco INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Cusco Imperial y Machu Picchu');
DECLARE @pCancun INT = (SELECT TOP 1 id_paquete FROM paquetes WHERE nombre = N'Cancún Caribe y Playas Paradisíacas');

-- Reserva 1: PAGADA (Cusco, 1 adulto + 1 infante nacional 0%)
IF NOT EXISTS (SELECT 1 FROM reservas WHERE codigo = N'AJT-100001')
BEGIN
    INSERT INTO reservas (id_usuario, codigo, estado, monto_total, fecha_reserva, fecha_expiracion, observaciones)
    VALUES (@idCliente, N'AJT-100001', N'PAGADA', 1250.00, SYSDATETIME(), DATEADD(HOUR, 48, SYSDATETIME()), N'Reserva familiar de prueba pagada');

    DECLARE @idRes1 INT = SCOPE_IDENTITY();
    INSERT INTO reserva_detalle (id_reserva, id_paquete, precio_unitario, subtotal)
    VALUES (@idRes1, @pCusco, 1250.00, 1250.00);

    DECLARE @idDet1 INT = SCOPE_IDENTITY();
    INSERT INTO reserva_pasajeros (id_reserva_detalle, id_persona, es_menor_2, precio_aplicado) VALUES
    (@idDet1, @idPerCliente, 0, 1250.00),
    (@idDet1, @idPerInfante, 1, 0.00);

    INSERT INTO pagos (id_reserva, metodo, monto, numero_operacion, comprobante_url, estado, id_usuario_verificador, fecha_verificacion)
    VALUES (@idRes1, N'YAPE', 1250.00, N'YAP-9001122', N'voucher_yape_test.jpg', N'VALIDADO', @idAdmin, SYSDATETIME());
END

-- Reserva 2: PENDIENTE (Cancún, 1 adulto + 1 infante internacional 70% = 3450 + 2415 = 5865.00)
IF NOT EXISTS (SELECT 1 FROM reservas WHERE codigo = N'AJT-100002')
BEGIN
    INSERT INTO reservas (id_usuario, codigo, estado, monto_total, fecha_reserva, fecha_expiracion, observaciones)
    VALUES (@idCliente, N'AJT-100002', N'PENDIENTE', 5865.00, SYSDATETIME(), DATEADD(HOUR, 48, SYSDATETIME()), N'Reserva internacional pendiente de validación');

    DECLARE @idRes2 INT = SCOPE_IDENTITY();
    INSERT INTO reserva_detalle (id_reserva, id_paquete, precio_unitario, subtotal)
    VALUES (@idRes2, @pCancun, 3450.00, 5865.00);

    DECLARE @idDet2 INT = SCOPE_IDENTITY();
    INSERT INTO reserva_pasajeros (id_reserva_detalle, id_persona, es_menor_2, precio_aplicado) VALUES
    (@idDet2, @idPerAdulto2, 0, 3450.00),
    (@idDet2, @idPerInfante, 1, 2415.00);

    INSERT INTO pagos (id_reserva, metodo, monto, numero_operacion, comprobante_url, estado)
    VALUES (@idRes2, N'PLIN', 5865.00, N'PLN-7788990', N'voucher_yape_test.jpg', N'PENDIENTE');
END
GO

-- 7. RECLAMACIONES DE EJEMPLO (2)
DECLARE @idCliente INT = (SELECT TOP 1 id_usuario FROM usuarios WHERE email = N'cliente@viajesajt.pe');
DECLARE @idAdmin INT = (SELECT TOP 1 id_usuario FROM usuarios WHERE email = N'admin@viajesajt.pe');
DECLARE @idRes1 INT = (SELECT TOP 1 id_reserva FROM reservas WHERE codigo = N'AJT-100001');

IF NOT EXISTS (SELECT 1 FROM reclamaciones WHERE codigo = N'REC-100001')
    INSERT INTO reclamaciones (id_usuario, id_reserva, codigo, tipo, descripcion, pedido, estado)
    VALUES (@idCliente, @idRes1, N'REC-100001', N'QUEJA', N'Demora de 15 minutos en la confirmación por correo del itinerario.', N'Enviar copia del itinerario actualizado al correo registrado.', N'NUEVO');

IF NOT EXISTS (SELECT 1 FROM reclamaciones WHERE codigo = N'REC-100002')
    INSERT INTO reclamaciones (id_usuario, id_reserva, codigo, tipo, descripcion, pedido, estado, respuesta, id_usuario_responde, fecha_respuesta)
    VALUES (@idCliente, NULL, N'REC-100002', N'RECLAMO', N'Consulta sobre equipaje permitido para infantes en vuelos nacionales.', N'Confirmar política de equipaje de mano para menores de 2 años.', N'RESUELTO', N'Se confirma que los infantes cuentan con 1 bolso de mano adicional sin costo en vuelos nacionales.', @idAdmin, SYSDATETIME());
GO
