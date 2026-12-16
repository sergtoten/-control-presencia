# Diagramas de control-presencia

Diagramas UML en `docs/diagrams/`. Cada imagen es un `.drawio.svg`: se ve aquí y se edita abriéndola en draw.io (plugin *Diagrams.net Integration* de IntelliJ, draw.io Desktop o [app.diagrams.net](https://app.diagrams.net)). Borde discontinuo = pendiente o propuesta.

## General

### Arquitectura general
Frontends, nginx, los servicios, MySQL, data lake y marts, con las dependencias entre servicios y las cabeceras `X-Org-Id`, `X-Person-Id` y `X-Role`.

![Arquitectura general](diagrams/control-presencia%28Arquitectura-general%29.drawio.svg)

[Abrir diagrama en draw.io](diagrams/control-presencia%28Arquitectura-general%29.drawio.svg)

## Servicios

### register-service · hecho
Da de alta personas (DNI, email, nombre y contraseña con hash) sin rol. Publica el evento `UserRegistered` al data lake.

![Diagrama de register-service](diagrams/register-service/register-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/register-service/register-service.drawio.svg)

### login-service · parcial
Inicia y cierra sesión con DNI o email y valida la sesión para nginx (`X-Person-Id`). Falta devolver el rol en la organización (`X-Role`).

![Diagrama de login-service](diagrams/login-service/login-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/login-service/login-service.drawio.svg)

### organization-service · en curso
Gestiona organizaciones y membresías con rol por organización (`ADMIN`, `MANAGER`, `EMPLOYEE`). Hechas las reglas de membresía; faltan puertos, casos de uso y adaptadores.

![Diagrama de organization-service](diagrams/organization-service/organization-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/organization-service/organization-service.drawio.svg)

### schedule-service · propuesta
Define horarios con una regla explícita por tipo (corrido, partido, turno, guardia) y los asigna por periodo. Responde qué intervalos se esperan para una persona un día.

![Diagrama de schedule-service](diagrams/schedule-service/schedule-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/schedule-service/schedule-service.drawio.svg)

### clock-service · propuesta
Guarda los fichajes de entrada y salida como un log inmutable; una corrección es un evento nuevo. Valida duplicados, salida sin entrada y horario no asignado.

![Diagrama de clock-service](diagrams/clock-service/clock-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/clock-service/clock-service.drawio.svg)

### presence-service · propuesta
Compara los fichajes con los intervalos esperados para calcular estado del día, retrasos, horas trabajadas e incidencias. Se evalúa al consultar, sin `if` por tipo de horario.

![Diagrama de presence-service](diagrams/presence-service/presence-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/presence-service/presence-service.drawio.svg)

### analytics-service · propuesta
Lee el data lake de todos los servicios y construye los marts en MySQL con una proyección perezosa e idempotente.

![Diagrama de analytics-service](diagrams/analytics-service/analytics-service.drawio.svg)

[Abrir diagrama en draw.io](diagrams/analytics-service/analytics-service.drawio.svg)
