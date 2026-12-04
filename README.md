# Dulce Antojo — Caso Práctico 2 (Pastelería)

Aplicación web en Spring Boot 3 (Java 21) con Thymeleaf, Spring Security, Spring Data JPA, MySQL y Spring Mail.

## Paquete base
`com.dulceantojo.pasteleria` con los subpaquetes `domain`, `repository`, `service` (+ `service.impl`), `controller`, `config`, `security`, `dto` y `exception`.

## Puesta en marcha
1. Ejecutar `database/script_pasteleria.sql` en MySQL local (crea la BD `pasteleria_ventas` y el usuario `usuario_caso_practico_02` / `123456`).
2. Definir las variables de entorno del correo (nunca se suben al repositorio):
   - `MAIL_USUARIO` — cuenta de Gmail o usuario de Mailtrap
   - `MAIL_CLAVE` — contraseña de aplicación de Gmail o clave de Mailtrap
   - Solo con Mailtrap: `MAIL_HOST=sandbox.smtp.mailtrap.io` y `MAIL_PUERTO=2525`
3. Ejecutar `mvn spring-boot:run` (o iniciar `PasteleriaApplication` desde el IDE).
4. Abrir <http://localhost:8087>.

## Credenciales de prueba
| Usuario | Clave | Rol |
|---|---|---|
| admin | Admin123* | ADMIN |
| cliente | Cliente123* | CLIENTE |

## Funcionalidad
- **Catálogo y consultas:** CRUD de categorías y postres con modal de eliminación; consulta derivada, JPQL y SQL nativa (solo ADMIN).
- **Seguridad:** login propio con BCrypt, logout, acceso denegado, roles ADMIN y CLIENTE, `sec:authorize` en las vistas.
- **Registro:** cuenta inactiva + correo con token de activación; CRUD de usuarios para ADMIN.
- **Carrito y pedidos:** carrito en sesión, validación de existencias, IVA y envío leídos de la tabla `parametro`, pedido transaccional con precio histórico.

## Captura del correo de activación
> Pegue aquí la captura del correo recibido (`![correo](docs/correo-activacion.png)`).
