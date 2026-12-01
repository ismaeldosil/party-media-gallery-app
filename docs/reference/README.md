# Party Gallery - Documentacion de referencia

Documentos de diseño y guias escritos al comienzo del proyecto. Describen la arquitectura
prevista, no necesariamente el estado actual del codigo. Para el estado actual de la conexion
entre la app y el servidor, ver [el plan de integracion](../PGAPP-0005-server-integration-plan.md).

## Contenido

| Documento | Tema |
|---|---|
| [frontend/README.md](frontend/README.md) | Compose Multiplatform: estructura y convenciones |
| [frontend/components/README.md](frontend/components/README.md) | Componentes de interfaz |
| [frontend/design/material3-theme.md](frontend/design/material3-theme.md) | Tema Material 3 y sistema de diseño |
| [backend/README.md](backend/README.md) | Capa de datos y red con Ktor |
| [backend/architecture/ktor-architecture.md](backend/architecture/ktor-architecture.md) | Arquitectura de la capa de red |
| [backend/api/API-Reference.md](backend/api/API-Reference.md) | Referencia de la API prevista |
| [shared/database.md](shared/database.md) | Esquema de datos |
| [shared/testing-strategy.md](shared/testing-strategy.md) | Estrategia de pruebas |
| [shared/guides/gitflow.md](shared/guides/gitflow.md) | Flujo de ramas |

## Stack

| Capa | Tecnologia |
|---|---|
| Interfaz | Compose Multiplatform 1.5 |
| Navegacion | Voyager 1.0 |
| Inyeccion de dependencias | Koin 3.5 |
| Red | Ktor Client 2.3 |
| Base local | SQLDelight 2.0 |
| Autenticacion | Firebase Auth |
| Pruebas | Kotest, MockK, Compose Test |
| Build | Gradle 8 con Kotlin DSL |
