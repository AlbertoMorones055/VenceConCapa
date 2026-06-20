<?php
require 'config.php';
$data = input_json();
$id_paciente = intval($data['id_paciente'] ?? 0);
$titulo = $data['titulo'] ?? '';
$descripcion = $data['descripcion'] ?? '';
$fecha_limite = $data['fecha_limite'] ?? '';
$tipo = $data['tipo_respuesta'] ?? 'texto';
$id_admin = 1;
$stmt = $conn->prepare("INSERT INTO actividades (id_paciente, id_administrador, titulo, descripcion, tipo_respuesta, fecha_limite) VALUES (?, ?, ?, ?, ?, ?)");
$stmt->bind_param('iissss', $id_paciente, $id_admin, $titulo, $descripcion, $tipo, $fecha_limite);
$ok = $stmt->execute();
echo json_encode(['success' => $ok, 'id_actividad' => $conn->insert_id]);
?>
