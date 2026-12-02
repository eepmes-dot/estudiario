-- Tablas de Estudiario. Se ejecutan al arrancar (BaseDatos.iniciar).

-- --- usuarios ---
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE COLLATE NOCASE,
    hash_contrasena TEXT NOT NULL,
    creado_en TEXT NOT NULL
);

-- --- asignaturas (de un usuario) ---
CREATE TABLE IF NOT EXISTS asignaturas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    nombre TEXT NOT NULL COLLATE NOCASE,
    color TEXT NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    UNIQUE (usuario_id, nombre)
);

-- --- tareas (de una asignatura) ---
CREATE TABLE IF NOT EXISTS tareas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    asignatura_id INTEGER NOT NULL,
    titulo TEXT NOT NULL,
    descripcion TEXT,
    fecha_limite TEXT,
    prioridad TEXT NOT NULL,
    estado TEXT NOT NULL,
    FOREIGN KEY (asignatura_id) REFERENCES asignaturas (id)
);

-- --- sesiones de estudio ---
CREATE TABLE IF NOT EXISTS sesiones (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    asignatura_id INTEGER NOT NULL,
    tarea_id INTEGER,
    minutos INTEGER NOT NULL CHECK (minutos BETWEEN 1 AND 600),
    fecha TEXT NOT NULL,
    notas TEXT,
    FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    FOREIGN KEY (asignatura_id) REFERENCES asignaturas (id),
    FOREIGN KEY (tarea_id) REFERENCES tareas (id)
);

-- índices: búsquedas más rápidas
CREATE INDEX IF NOT EXISTS idx_asignaturas_usuario ON asignaturas (usuario_id);
CREATE INDEX IF NOT EXISTS idx_tareas_asignatura ON tareas (asignatura_id);
CREATE INDEX IF NOT EXISTS idx_sesiones_usuario_fecha ON sesiones (usuario_id, fecha);
