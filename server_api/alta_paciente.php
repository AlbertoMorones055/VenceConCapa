<?php
require 'config.php';
$data = input_json();
$nombre = trim($data['nombre_completo'] ?? '');
$edad = intval($data['edad'] ?? 0);
$id_centro = 1;

if ($nombre === '' || $edad <= 0) {
    echo json_encode(['success' => false, 'message' => 'Datos incompletos']);
    exit;
}

$conn->begin_transaction();
try {
    $stmt = $conn->prepare("INSERT INTO pacientes (codigo_acceso, nombre_completo, edad, id_centro, estado) VALUES ('TEMP', ?, ?, ?, 'activo')");
    $stmt->bind_param('sii', $nombre, $edad, $id_centro);
    $stmt->execute();
    $id = $conn->insert_id;
    $codigo = sprintf('PAC-ZAPII-%04d', $id);
    $stmt2 = $conn->prepare("UPDATE pacientes SET codigo_acceso=? WHERE id_paciente=?");
    $stmt2->bind_param('si', $codigo, $id);
    $stmt2->execute();
    $today = date('Y-m-d');
    $stmt3 = $conn->prepare("INSERT INTO rachas (id_paciente, fecha_inicio_libre) VALUES (?, ?)");
    $stmt3->bind_param('is', $id, $today);
    $stmt3->execute();
    $conn->commit();
    echo json_encode(['success' => true, 'id_paciente' => $id, 'codigo_acceso' => $codigo]);
} catch (Exception $e) {
    $conn->rollback();
    echo json_encode(['success' => false, 'message' => 'No se pudo dar de alta']);
}
?>
