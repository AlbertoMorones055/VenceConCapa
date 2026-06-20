# VenceConCapa - Proyecto Android con interfaces XML

Este proyecto está organizado para que las interfaces se modifiquen desde archivos XML.

## Dónde editar las pantallas

Las interfaces están en:

```text
app/src/main/res/layout/
```

Pantallas principales:

- `activity_welcome.xml` — Pantalla inicial
- `activity_access.xml` — Acceso seguro con QR/código
- `activity_patient_profile.xml` — Personalización inicial del paciente
- `activity_patient_home.xml` — Menú principal del paciente
- `activity_alert.xml` — Botón de ayuda / Quiero recaer
- `activity_patient_activities.xml` — Actividades asignadas
- `activity_activity_response.xml` — Formulario para realizar actividad
- `activity_appointments.xml` — Mis citas
- `activity_map.xml` — Centros CAPA y lugares de distracción
- `activity_admin_home.xml` — Menú administrador
- `activity_admin_patients.xml` — Pacientes
- `activity_admin_create_patient.xml` — Alta de paciente y generación QR
- `activity_admin_patient_detail.xml` — Detalle del paciente

## Dónde editar colores

```text
app/src/main/res/values/colors.xml
```

## Dónde editar estilos y tema

```text
app/src/main/res/values/styles.xml
```

## Dónde editar botones, cards y fondos

```text
app/src/main/res/drawable/
```

## Dónde está la lógica

```text
app/src/main/java/com/example/venceconcapa/
```

## Códigos de prueba

Paciente:

```text
PAC-ZAPII-0001
```

Administrador:

```text
ADMIN-CAPA-ZAPII-001
```

## Base de datos y API PHP

La carpeta `server_api/` contiene archivos PHP y `db.sql` para dejar listo el proyecto para conectar MySQL.

La app actualmente usa `MockRepository.kt` para poder navegar y probar pantallas sin servidor.
Cuando conectes la base de datos, reemplaza esas llamadas por peticiones a la API en `ApiClient.kt`.
