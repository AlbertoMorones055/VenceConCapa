<?php
require 'config.php';
$data = input_json();
$role = $data['role'] ?? '';
$codigo = $data['codigo'] ?? '';

if ($role === 'admin') {
    $stmt = $conn->prepare("SELECT id_administrador, codigo_acceso, usuario, nombre_completo, estado FROM administradores WHERE codigo_acceso=? AND estado='activo' LIMIT 1");
} else {
    $stmt = $conn->prepare("SELECT id_paciente, codigo_acceso, nombre_completo, edad, estado FROM pacientes WHERE codigo_acceso=? AND estado='activo' LIMIT 1");
}
$stmt->bind_param('s', $codigo);
$stmt->execute();
$result = $stmt->get_result();
if ($row = $result->fetch_assoc()) {
    echo json_encode(['success' => true, 'role' => $role, 'data' => $row]);
} else {
    echo json_encode(['success' => false, 'message' => 'Código inválido o usuario inactivo']);
}
?>
