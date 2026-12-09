# SoftCorp · Microservicios

Backend de SoftCorp (gestión de incidencias de Soporte y Sistemas) desacoplado en microservicios
con Spring Boot 4.1 y Spring Cloud 2025.1. El frontend Angular no cambia: llama al **API Gateway**
con las mismas URLs que usaba con el monolito.

## Arquitectura

```
Angular (:4200) ──HTTP + JWT──▶ softcorp-gateway (:8080)
                                   │  rutas por path, CORS global, header X-Gateway-Request
          ┌────────────────────────┼─────────────────────────┐
          ▼                        ▼                         ▼
   ms-acceso (:8081)      ms-incidencias (:8082)      ms-soporte (:8083)
   PostgreSQL :5433  ◀─Feign─  MySQL :3307  ◀──Feign──▶  MariaDB :3308
          ▲                        ▲                         ▲
          └──── todos se registran en softcorp-eureka (:8761) ┘
                y descargan su configuración de softcorp-config (:8888)
```

| Módulo | Tipo | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|---|
| `softcorp-config` | Infraestructura | 8888 | — | Configuración centralizada (`configurations/*.yaml`) |
| `softcorp-eureka` | Infraestructura | 8761 | — | Registro y descubrimiento de servicios |
| `softcorp-gateway` | Infraestructura | 8080 | — | Única puerta de entrada; enruta por path |
| `ms-acceso` | Negocio | 8081 | PostgreSQL 16 (`acceso_db`) | HU01-HU03: login/JWT, usuarios, roles, módulos |
| `ms-incidencias` | Negocio | 8082 | MySQL 8 (`incidencias_db`) | HU04-HU06, HU10-HU12, dashboard |
| `ms-soporte` | Negocio | 8083 | MariaDB 11 (`soporte_db`) | HU07-HU09, charts de soporte |

## Ideas clave

- **Una base de datos por microservicio, cada una con un motor distinto.** Ningún microservicio lee la
  BD de otro: si necesita un dato ajeno lo pide por **OpenFeign** a la API interna (`/internal/**`) del dueño.
- **Sin claves foráneas entre servicios:** `incidencia.id_tecnico`, `solicitud_repuesto.id_incidencia`, etc.
  son solo números; la integridad la valida el código.
- **JWT stateless distribuido:** ms-acceso firma el token (incluye `userId`, `role`, módulos); los demás
  solo lo validan con la misma `jwt.secret` (servida por el Config Server) y arman el usuario desde los claims.
- **Solo se entra por el Gateway:** el Gateway agrega `X-Gateway-Request: true`; cada microservicio rechaza
  con 403 lo que no lo trae (`GatewayRequestFilter`). `FeignClientConfig` agrega ese header y reenvía el JWT.
- **Degradación elegante:** si ms-soporte no responde, reportes, historial y dashboard siguen funcionando.
- **Auditoría por microservicio** en su propia BD (en PostgreSQL esquema `auditoria`; en MySQL/MariaDB tablas `auditoria_*`).

## Ejecutar en local

Requisitos: Java 21, Maven, Docker.

```bash
# Primera vez: crear los 3 contenedores de bases de datos
docker run -d --name pg-acceso -e POSTGRES_USER=acceso -e POSTGRES_PASSWORD=acceso123 -e POSTGRES_DB=acceso_db -p 5433:5432 -v pgdata-acceso:/var/lib/postgresql/data postgres:16-alpine
docker run -d --name mysql-incidencias -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=incidencias_db -e MYSQL_USER=incidencias -e MYSQL_PASSWORD=incidencias123 -p 3307:3306 -v mysqldata-incidencias:/var/lib/mysql mysql:8.0
docker run -d --name mariadb-soporte -e MARIADB_ROOT_PASSWORD=root123 -e MARIADB_DATABASE=soporte_db -e MARIADB_USER=soporte -e MARIADB_PASSWORD=soporte123 -p 3308:3306 -v mariadbdata-soporte:/var/lib/mysql mariadb:11.4

# Levantar todo (compila y arranca en orden) / apagar
./scripts/levantar-local.sh
./scripts/detener-local.sh
```

Las tablas y los datos de prueba los crea cada microservicio al arrancar (`schema.sql` / `data.sql`).

Frontend: en el proyecto Angular, `BACKEND_URL=http://localhost:8080/api` (la URL del Gateway).

Usuarios de prueba: `jefe@sc.pe / jefe123`, `tecnico@sc.pe / tecnico123`, `sistemas@sc.pe / sistemas123`.

## Endpoints útiles

| URL | Qué muestra |
|---|---|
| http://localhost:8761 | Panel de Eureka con los microservicios registrados |
| http://localhost:8888/ms-acceso/default | Configuración que el Config Server entrega a ms-acceso |
| http://localhost:8080/actuator/gateway/routes | Rutas cargadas en el Gateway |
| http://localhost:808X/docs | Swagger de cada microservicio de negocio (X = 1, 2, 3) |
| http://localhost:808X/actuator/health | Salud de cada microservicio y de su base de datos |
