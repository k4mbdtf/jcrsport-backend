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
