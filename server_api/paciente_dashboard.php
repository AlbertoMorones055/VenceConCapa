<?php
require 'config.php';
$id = intval($_GET['id_paciente'] ?? 0);

$patient = $conn->query("SELECT id_paciente, codigo_acceso, nombre_completo, edad, estado FROM pacientes WHERE id_paciente=$id")->fetch_assoc();
$streak = $conn->query("SELECT dias_libre, dias_activo_app, ultima_actividad FROM rachas WHERE id_paciente=$id")->fetch_assoc();
$appointment = $conn->query("SELECT fecha_cita, hora_cita, lugar, responsable, estado_cita FROM citas WHERE id_paciente=$id AND estado_cita='pendiente' ORDER BY fecha_cita ASC, hora_cita ASC LIMIT 1")->fetch_assoc();
$activities = [];
$res = $conn->query("SELECT id_actividad, titulo, descripcion, tipo_respuesta, fecha_limite, estado FROM actividades WHERE id_paciente=$id ORDER BY fecha_limite ASC");
while ($row = $res->fetch_assoc()) { $activities[] = $row; }

echo json_encode(['success' => true, 'patient' => $patient, 'streak' => $streak, 'appointment' => $appointment, 'activities' => $activities]);
?>
