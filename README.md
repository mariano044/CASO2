# Dulce Antojo — Caso Práctico 2 (Pastelería)

Aplicación web en Spring Boot 3 (Java 21) con Thymeleaf, Spring Security, Spring Data JPA, MySQL y Spring Mail.

## Paquete base
`com.dulceantojo.pasteleria` con los subpaquetes `domain`, `repository`, `service` (+ `service.impl`), `controller`, `config`, `security`, `dto` y `exception`.



## Credenciales de prueba
| Usuario | Clave | Rol |
|---|---|---|
| admin | Admin123* | ADMIN |
| cliente | Cliente123* | CLIENTE |

## Funcionalidad
- **Catálogo y consultas:** CRUD de categorías y postres con modal de eliminación; consulta derivada, JPQL y SQL nativa (solo ADMIN).
- **Seguridad:** login propio con BCrypt, logout, acceso denegado, roles ADMIN y CLIENTE, `sec:authorize` en las vistas.
- **Registro:** cuenta inactiva CRUD de usuarios para ADMIN.
- **Carrito y pedidos:** carrito en sesión, validación de existencias
