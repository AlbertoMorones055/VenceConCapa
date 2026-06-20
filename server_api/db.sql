CREATE DATABASE IF NOT EXISTS vence_con_capa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vence_con_capa;

CREATE TABLE centros_capa (
    id_centro INT AUTO_INCREMENT PRIMARY KEY,
    nombre_centro VARCHAR(120) NOT NULL,
    direccion VARCHAR(220) NOT NULL,
    municipio VARCHAR(100) NOT NULL,
    telefono VARCHAR(25),
    latitud DECIMAL(10,7),
    longitud DECIMAL(10,7)
);

CREATE TABLE administradores (
    id_administrador INT AUTO_INCREMENT PRIMARY KEY,
    codigo_acceso VARCHAR(60) NOT NULL UNIQUE,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    nombre_completo VARCHAR(130) NOT NULL,
    estado ENUM('activo','inactivo') DEFAULT 'activo',
    id_centro INT NOT NULL,
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_centro) REFERENCES centros_capa(id_centro)
);

CREATE TABLE pacientes (
    id_paciente INT AUTO_INCREMENT PRIMARY KEY,
    codigo_acceso VARCHAR(60) NOT NULL UNIQUE,
    nombre_completo VARCHAR(130) NOT NULL,
    edad INT NOT NULL,
    id_centro INT NOT NULL DEFAULT 1,
    estado ENUM('activo','inactivo') DEFAULT 'activo',
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_centro) REFERENCES centros_capa(id_centro)
);

CREATE TABLE perfiles_paciente (
    id_perfil INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL UNIQUE,
    tipo_adiccion VARCHAR(120) NOT NULL,
    motivo_inicio TEXT,
    objetivo_personal TEXT,
    horarios_riesgo VARCHAR(160),
    fecha_personalizacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
);

CREATE TABLE citas (
    id_cita INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_administrador INT NOT NULL,
    fecha_cita DATE NOT NULL,
    hora_cita TIME NOT NULL,
    lugar VARCHAR(200) NOT NULL DEFAULT 'CAPA Zapopan II',
    responsable VARCHAR(120),
    estado_cita ENUM('pendiente','asistida','cancelada','reprogramada') DEFAULT 'pendiente',
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
    FOREIGN KEY (id_administrador) REFERENCES administradores(id_administrador)
);

CREATE TABLE actividades (
    id_actividad INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_administrador INT NOT NULL,
    titulo VARCHAR(140) NOT NULL,
    descripcion TEXT NOT NULL,
    tipo_respuesta ENUM('texto','foto','texto_foto') DEFAULT 'texto',
    fecha_asignacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    fecha_limite DATE NOT NULL,
    estado ENUM('pendiente','completada') DEFAULT 'pendiente',
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
    FOREIGN KEY (id_administrador) REFERENCES administradores(id_administrador)
);

CREATE TABLE respuestas_actividad (
    id_respuesta INT AUTO_INCREMENT PRIMARY KEY,
    id_actividad INT NOT NULL,
    id_paciente INT NOT NULL,
    respuesta_texto TEXT,
    ruta_imagen VARCHAR(255),
    fecha_entrega DATETIME DEFAULT CURRENT_TIMESTAMP,
    estado_revision ENUM('sin_revisar','revisada') DEFAULT 'sin_revisar',
    FOREIGN KEY (id_actividad) REFERENCES actividades(id_actividad),
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
);

CREATE TABLE reflexiones_diarias (
    id_reflexion INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    fecha DATE NOT NULL,
    pregunta TEXT NOT NULL,
    respuesta TEXT NOT NULL,
    estado_animo VARCHAR(60),
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
);

CREATE TABLE rachas (
    id_racha INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL UNIQUE,
    fecha_inicio_libre DATE NOT NULL,
    dias_libre INT DEFAULT 0,
    dias_activo_app INT DEFAULT 0,
    ultima_actividad DATE,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
);

CREATE TABLE notificaciones (
    id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    tipo_notificacion ENUM('reflexion','riesgo','cita','actividad','motivacion') NOT NULL,
    mensaje TEXT NOT NULL,
    fecha_hora_programada DATETIME NOT NULL,
    estado ENUM('pendiente','enviada','leida') DEFAULT 'pendiente',
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente)
);

INSERT INTO centros_capa (nombre_centro, direccion, municipio, telefono, latitud, longitud) VALUES
('CAPA Zapopan II', 'Periférico Norte Manuel Gómez Morín #9832, Colonia Chapalita Inn', 'Zapopan', '0000000000', 20.7200000, -103.3800000);

INSERT INTO administradores (codigo_acceso, usuario, nombre_completo, estado, id_centro) VALUES
('ADMIN-CAPA-ZAPII-001', 'admin', 'Administrador CAPA Zapopan II', 'activo', 1);

INSERT INTO pacientes (codigo_acceso, nombre_completo, edad, id_centro, estado) VALUES
('PAC-ZAPII-0001', 'Juan Pérez López', 22, 1, 'activo'),
('PAC-ZAPII-0002', 'María González Ruiz', 19, 1, 'activo');

INSERT INTO rachas (id_paciente, fecha_inicio_libre, dias_libre, dias_activo_app, ultima_actividad) VALUES
(1, '2026-05-01', 8, 5, '2026-05-05'),
(2, '2026-05-03', 4, 3, '2026-05-05');

INSERT INTO citas (id_paciente, id_administrador, fecha_cita, hora_cita, lugar, responsable, estado_cita) VALUES
(1, 1, '2026-05-15', '10:30:00', 'CAPA Zapopan II', 'Trabajo Social', 'pendiente'),
(2, 1, '2026-05-16', '12:00:00', 'CAPA Zapopan II', 'Psicóloga asignada', 'pendiente');

INSERT INTO actividades (id_paciente, id_administrador, titulo, descripcion, tipo_respuesta, fecha_limite, estado) VALUES
(1, 1, 'Reflexión sobre mi objetivo', 'Escribe por qué debes continuar con tu proceso y qué ganarás si evitas recaer.', 'texto', '2026-05-15', 'pendiente'),
(1, 1, 'Actividad con evidencia', 'Pasa tiempo con alguien que quieres y adjunta una foto como evidencia.', 'texto_foto', '2026-05-15', 'pendiente');
