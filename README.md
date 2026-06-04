# Sistema de Solicitudes de Crédito

Aplicación full-stack para gestionar solicitudes de crédito. Los **usuarios** crean solicitudes y consultan su historial; los **administradores** las aprueban o rechazan con un comentario.

| Capa | Tecnología |
|---|---|
| Backend | Java 21 · Spring Boot 3.3 · Spring Security · JWT · JPA/Hibernate |
| Frontend | Angular 21 · Standalone components · Signals |
| Base de datos | MySQL 8 en AWS RDS (sin contenedor local) |
| Infraestructura | Docker · docker-compose |

---

## Levantar el proyecto

**Requisito:** Docker y Docker Compose instalados.

```bash
# Desde la raíz del proyecto (credit-app/)
docker-compose up --build
```

Levanta dos contenedores:

| Contenedor | URL | Descripción |
|---|---|---|
| `credit-frontend` | http://localhost:4200 | SPA Angular servida por nginx |
| `credit-backend` | http://localhost:8080 | API REST · Swagger en `/swagger-ui.html` |

Al arrancar, el backend crea automáticamente el usuario administrador si no existe:

```
usuario:    admin
contraseña: admin1234
```

Para detener: `Ctrl + C` y luego `docker-compose down`.

### Variables de entorno

Todas tienen valores por defecto funcionales. Para sobreescribir, crea un archivo `.env` en la raíz del proyecto antes de ejecutar `docker-compose up`.

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_URL` | URL del cluster RDS de pruebas | URL JDBC de la base de datos |
| `DB_USERNAME` | `Test1` | Usuario de la BD |
| `DB_PASSWORD` | `Bluecore` | Contraseña de la BD |
| `JWT_SECRET` | Clave demo en Base64 | Secreto de firma JWT |
| `JWT_EXPIRATION_MS` | `3600000` | Vigencia del token en ms (1 hora) |
| `ADMIN_USUARIO` | `admin` | Usuario del administrador inicial |
| `ADMIN_CONTRASENA` | `admin1234` | Contraseña del administrador inicial |

Ejemplo de `.env`:

```env
JWT_SECRET=mi-secreto-productivo-en-base64
ADMIN_CONTRASENA=contrasena-segura
```

---

## Tests

```bash
cd backend
mvn test
```

28 tests unitarios con JUnit 5 + Mockito:

| Clase | Tests | Qué cubre |
|---|---|---|
| `CreditApplicationServiceTest` | 16 | Validaciones de monto/plazo, estados, comentario obligatorio, listados |
| `ClienteServiceTest` | 5 | Registro, contraseña encriptada, duplicados |
| `AuthServiceTest` | 4 | Login con rol correcto, registro devuelve USUARIO |
| `JwtServiceTest` | 3 | Generación, validación y token malformado |

---

## Roles y rutas

| Ruta | Rol |
|---|---|
| `/login` | Público |
| `/registro` | Público |
| `/mis-solicitudes` | USUARIO |
| `/mis-solicitudes/nueva` | USUARIO |
| `/solicitudes` | ADMINISTRADOR |

Tras el login el frontend redirige automáticamente según el rol recibido en la respuesta.
