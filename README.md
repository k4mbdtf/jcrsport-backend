# jcrsport-backend

Backend REST de JCRSport (Spring Boot 3, Java 17, Maven, MySQL).
Contrato de la API en [docs/API-CONTRACT.md](docs/API-CONTRACT.md).

## Variables de entorno

| Variable | Descripcion | Por defecto |
|---|---|---|
| DB_URL | URL JDBC de MySQL | jdbc:mysql://localhost:3306/jcrsport?createDatabaseIfNotExist=true&serverTimezone=America/Santiago |
| DB_USER | Usuario de MySQL | root |
| DB_PASS | Clave de MySQL | (vacia) |
| JWT_SECRET | Secreto para firmar el JWT (lo usa la rama de seguridad) | - |

## Ejecutar

```bash
mvn spring-boot:run
```

Puerto 8080. Swagger UI: http://localhost:8080/swagger-ui/index.html

---

## Seguridad, Autenticación JWT y Control de Acceso

La API utiliza **Spring Security** en modo *stateless* con tokens **JWT** (`Authorization: Bearer <token>`, vigencia de 2 horas).

### Usuarios de prueba precargados (`UsuarioDataLoader`)

| Rol | Email | Contraseña |
| :--- | :--- | :--- |
| `ADMIN` | `admin@jcrsport.cl` | `Admin123` |
| `VENDEDOR` | `vendedor@jcrsport.cl` | `Vendedor123` |
| `CLIENTE` | `cliente@jcrsport.cl` | `Cliente123` |

### Matriz de permisos por ruta (`/api/v1`)

| Recurso / Endpoint | Público (sin token) | `CLIENTE` | `VENDEDOR` | `ADMIN` |
| :--- | :---: | :---: | :---: | :---: |
| `POST /auth/login` y `POST /auth/register` | Sí | Sí | Sí | Sí |
| `GET /productos`, `GET /productos/{id}`, `GET /categorias` | Sí | Sí | Sí | Sí |
| `POST /boletas` (Checkout invitado o autenticado) | Sí | Sí | Sí | Sí |
| `GET /boletas/mis-compras` | No (`401`) | Sí (propias) | Sí | Sí |
| `GET /boletas`, `GET /boletas/{id}` | No (`401`) | No (`403`) | Sí | Sí |
| `POST / PUT / DELETE` en `/productos` y `/categorias` | No (`401`) | No (`403`) | No (`403`) | Sí |
| `CRUD` completo en `/usuarios` | No (`401`) | No (`403`) | No (`403`) | Sí |

### Documentación interactiva (Swagger UI / OpenAPI 3)

Con el servidor levantado (`mvn spring-boot:run`), accede a:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Contrato OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

Para probar endpoints protegidos en Swagger UI:
1. Ejecuta `POST /api/v1/auth/login` con uno de los usuarios de prueba y copia el campo `token`.
2. Haz clic en el botón **Authorize** (arriba a la derecha), pega el token y confirma.
