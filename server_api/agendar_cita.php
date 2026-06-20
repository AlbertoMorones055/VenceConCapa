<?php
require 'config.php';
$data = input_json();
$id_paciente = intval($data['id_paciente'] ?? 0);
$fecha = $data['fecha_cita'] ?? '';
$hora = $data['hora_cita'] ?? '';
$responsable = $data['responsable'] ?? '';
$id_admin = 1;
$lugar = 'CAPA Zapopan II';

$stmt = $conn->prepare("INSERT INTO citas (id_paciente, id_administrador, fecha_cita, hora_cita, lugar, responsable) VALUES (?, ?, ?, ?, ?, ?)");
$stmt->bind_param('iissss', $id_paciente, $id_admin, $fecha, $hora, $lugar, $responsable);
$ok = $stmt->execute();
echo json_encode(['success' => $ok, 'id_cita' => $conn->insert_id]);
?>
