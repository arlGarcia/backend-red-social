# Backend - Red Social Periferia

Este repositorio contiene la lógica de negocio y los servicios del ecosistema de la Red Social Periferia, construidos bajo una arquitectura de microservicios.

## 🚀 Tecnologías
*   **Java 17**
*   **Spring Boot 3.2.5**
*   **PostgreSQL** (Base de datos relacional)
*   **Spring Security + JWT** (Autenticación)
*   **Flyway/SQL Init** (Control de versiones de base de datos)
*   **JDBC Template / JPA** (Persistencia y procedimientos almacenados)

## 📦 Microservicios
El ecosistema se divide en 4 servicios independientes:

1.  **auth-service**: Gestiona el registro, inicio de sesión y emisión de tokens JWT.
2.  **users-service**: Administra perfiles de usuario y sincronización de identidades.
3.  **posts-service**: Maneja el feed de publicaciones y la creación de contenido.
4.  **likes-service**: Registra interacciones y emite notificaciones en tiempo real vía WebSockets (STOMP).

## 🛠️ Ejecución Local
Para ejecutar los servicios individualmente (sin Docker), asegúrese de tener una instancia de PostgreSQL corriendo y use:
```bash
./mvnw spring-boot:run
```

## 📖 Documentación API
Cada servicio expone su documentación interactiva mediante Swagger una vez iniciado:
*   Auth: `http://localhost:8081/swagger-ui.html`
*   Users: `http://localhost:8082/swagger-ui.html`
*   Posts: `http://localhost:8083/swagger-ui.html`
*   Likes: `http://localhost:8084/swagger-ui.html`
