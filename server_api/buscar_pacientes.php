<?php
require 'config.php';
$q = $_GET['q'] ?? '';
$like = '%' . $q . '%';
$stmt = $conn->prepare("SELECT id_paciente, codigo_acceso, nombre_completo, edad, estado, fecha_registro FROM pacientes WHERE nombre_completo LIKE ? OR codigo_acceso LIKE ? OR id_paciente = ? ORDER BY nombre_completo ASC LIMIT 30");
$id = intval($q);
$stmt->bind_param('ssi', $like, $like, $id);
$stmt->execute();
$res = $stmt->get_result();
$rows = [];
while ($row = $res->fetch_assoc()) { $rows[] = $row; }
echo json_encode(['success' => true, 'data' => $rows]);
?>
