# NotariaX - Backend

Microservicios en Spring Boot que dan soporte a la aplicación móvil NotariaX (trámites notariales, firmas y usuarios).

## Integrantes

- Vicente Zapata - Backend (microservicios Spring Boot)
- Brahyan Rojas - Aplicación Android (Kotlin + Jetpack Compose)

## Funcionalidades

- Registro, inicio de sesión y recuperación de clave de usuarios.
- Consulta, edición y eliminación de usuarios por RUT.
- CRUD de trámites notariales.
- Registro de firma de un trámite y consulta de su estado.
- Base de datos H2 persistente en `./data/notariax`.

## Endpoints

URL base: `http://localhost:8080` (desde el emulador de Android: `http://10.0.2.2:8080`).

### Usuarios

| Método | Ruta | Descripción | Cuerpo de entrada | Respuesta |
|---|---|---|---|---|
| POST | `/usuarios/registro` | Registra un usuario | `UsuarioRequest` | `201` con `UsuarioResponse`, `409` si el RUT existe |
| POST | `/usuarios/login` | Inicia sesión por email y contraseña | `LoginRequest` | `200` con `UsuarioResponse`, `401` si no coincide |
| POST | `/usuarios/recuperar` | Solicita recuperación de clave | `RecuperarClaveRequest` | `200` |
| GET | `/usuarios/{rut}` | Obtiene un usuario | - | `200` con `UsuarioResponse`, `404` si no existe |
| PUT | `/usuarios/{rut}` | Actualiza un usuario | `UsuarioRequest` | `200` con `UsuarioResponse`, `404` si no existe |
| DELETE | `/usuarios/{rut}` | Elimina un usuario | - | `204`, `404` si no existe |

### Trámites

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| POST | `/tramites` | Crea un trámite | `201` con el trámite |
| GET | `/tramites?rut={rut}` | Lista los trámites de un RUT (sin `rut` lista todos) | `200` con la lista |
| GET | `/tramites/{id}` | Obtiene un trámite | `200` o `404` |
| PUT | `/tramites/{id}` | Actualiza un trámite | `200` o `404` |
| DELETE | `/tramites/{id}` | Elimina un trámite | `204` o `404` |

### Firmas

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| POST | `/firmas` | Registra la firma de un trámite con `tokenPin` (`FirmaRequest`) | `201` con la firma, `404` si el trámite no existe, `409` si ya está firmado |
| GET | `/firmas/tramite/{tramiteId}` | Estado de firma de un trámite | `200` o `404` |

### API externa (consumida por la aplicación Android)

La pantalla Home de la aplicación consume JSONPlaceholder mediante Retrofit y Gson. Es independiente del backend Spring Boot.

URL base: `https://jsonplaceholder.typicode.com/`

GET:
- `/posts`
- `/posts/{id}`
- `/comments`
- `/albums`
- `/photos`
- `/todos`
- `/users`

POST:
- `/posts` (publicación de ejemplo, demostrativa: la API responde pero no guarda el registro)

## Pasos para ejecutar

1. Requisitos: JDK 17 o superior (probado con JDK 21).
2. Clonar el repositorio:
   ```
   git clone https://github.com/Faneto777/notariax-backend.git
   cd notariax-backend
   ```
3. Ejecutar la aplicación:
   - Windows: `mvnw.cmd spring-boot:run`
   - Linux/macOS: `./mvnw spring-boot:run`
4. La API queda disponible en `http://localhost:8080`.
5. Consola H2 (opcional): `http://localhost:8080/h2-console` con JDBC URL `jdbc:h2:file:./data/notariax`, usuario `sa` y sin contraseña.
6. Ejecutar pruebas unitarias: `mvnw.cmd test` (o `./mvnw test`).

## Capturas

- APK firmado y archivo `.jks`: [pendiente].
- Pruebas de endpoints en Postman: [pendiente].
