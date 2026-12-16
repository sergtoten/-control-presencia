# 05 · Qué se puede reutilizar de chess-software

Lo reutilizable es casi todo infraestructura y estilo, no dominio. Del ajedrez no sirve nada de tablero, FEN, reglas de piezas, salas, colores ni códigos de sala.

Proyecto de origen: `AJEDREZ/MIajedrez/chess-software` (módulos `game-service`, `login-service`, `register-service`, `analytics-service`, `frontend`).

## Copiar casi tal cual
| Pieza del chess | Uso en control-presencia |
|---|---|
| `UseCase` con `Input`/`Output`, `UseCaseOutput` y enum `Failure` (código HTTP + mensaje) | Casos de uso de fichar, consultar y definir horarios |
| Readers de entrada (`PlayerReader`, `GameIdReader`, `MoveReader`: regex, longitud máxima, `Optional.empty()` si falla) | `PersonIdReader` y lectores de fecha-hora, tipo de fichaje y periodo |
| `JavalinContextInput` y `Main.execute(context, useCase)` | Adaptador de entrada HTTP idéntico |
| `Settings.fromEnvironment()` y `Assembly` en `Main` | Puerto, rutas de datos y BD por variables de entorno |
| Puerto `Clock` y `SystemClock`, y tests con reloj movible (`AtomicReference<Instant>`) | **Clave**: retrasos y salidas tempranas se prueban con reloj falso |
| Dobles en memoria (`InMemoryGameStore`...) y tests de casos de uso con lambdas | Evidencia de "sustituir un adaptador por un doble" |
| `FileGameStore`, escritura atómica de `FilePresenceTracker` (temporal + `ATOMIC_MOVE`), `Optional` en `load` | Persistencia en ficheros, si se elige esa opción |
| DTOs + serializador/deserializador Gson y tests de ida y vuelta | JSON de horarios y fichajes |
| Dockerfile en dos etapas, `.dockerignore`, `docker-compose.yaml`, nginx (estáticos + `/api/` proxy), `.env` y `.env.example` | Despliegue |
| `logback.xml` (consola + fichero diario) y bind mount `./logs:/logs` | Logs |
| `start.ps1`, `stop.ps1`, `start.cmd`, `stop.cmd`, `.gitattributes` | Lanzador de un clic |
| Versiones: Javalin 7.2.4, Gson 2.15.0, JUnit 6.1.3, AssertJ 3.27.7, Java 27 | `pom.xml` base |

## Encajan especialmente con este dominio
- **Observer + data lake JSONL** (`GameEvent` sellado, `GameEventPublisher`, `DataLakeGameEventListener`): un fichaje es un evento inmutable de solo añadir. Resuelve "trazable y auditable".
- **Proyección perezosa e idempotente** de `analytics-service` (`processed_events`, `MartProjector.catchUp`): sirve para resúmenes por persona y periodo y para exportar informes (idea propia posible).
- **`DisconnectionPolicy`, `InactivityPolicy`, `GameExpiry`**: comprobación perezosa con `Clock`, sin hilos. Mismo patrón que "salida pendiente", "ausente" o "retraso" (se juzga al consultar).
- **Reglas componibles** (`CastlingMoveGenerator` con el record `CastlingSide`, y `GameRules` que las junta): modelo para "una regla explícita por tipo de horario" (corrido, partido, turno, guardia) en vez de `if` dispersos.
- **Frontend hexagonal ligera**: `ports/`, `adapters/http` y `adapters/fake`, `ServiceError`, `httpRequest`, casos de uso, `ui/` dividida, tests con `node --test` sin dependencias. Los tres frontends pueden compartir adaptadores.
- **Login y sesiones** (`login-service`, `register-service`, MySQL, `auth_request` de nginx con `X-Player-Id`): solo si se decide tener login. El enunciado lo deja como límite, así que es opcional.

## Revisado en detalle (12 dic 2026)
- **register/login:** tabla MySQL compartida (`users`, `credentials`, `sessions`) con permisos por usuario de BD. Puertos: `UserStore`, `PasswordHasher`, `CredentialStore`, `SessionStore`, `UserDirectory`, `PasswordVerifier`, `TokenGenerator`, `Clock`. Casos de uso: `RegisterUserUseCase`, `LoginUseCase`, `LogoutUseCase`, `VerifySessionUseCase`. Sesión de 24 h (`Session.start`/`isExpiredAt`). Rutas del nginx: `/api/register` y `/api/login` públicas; el resto con `auth_request /_auth` → `login-service:/session`.
- **Cambios para DNI:** `username` → `dni` (CHAR(9) UNIQUE) + `name` + `role`; lector de DNI con letra de control; cabecera `X-Person-Id`.
- **Fallos a no copiar:** JSON construido concatenando strings (usar Gson); `GRANT SELECT` en toda la tabla `users` (dar solo columnas necesarias).
- **analytics-service:** reutilizable casi entero como patrón (`EventLog`/`FileEventLog`, `MartProjector.catchUp`, `processed_events`, `MartProjection` como función pura sobre `LakeEvent` sellado). Solo cambia el dominio de los eventos y de las tablas mart.

## Lecciones a aplicar desde el principio
- Validar solo en las fronteras y devolver 400 antes de cargar nada.
- Códigos 400, 404, 409 y 403 con mensajes unificados.
- Nada de datos sensibles en la URL; identificadores validados con regex (evita path traversal).
- Una sola conexión JDBC se cae al reiniciar MySQL: usar pool o reconexión si se elige BD.
- `docs/` y `CLAUDE.md` fuera de git desde el primer commit (`.git/info/exclude`).

## Lo nuevo (no sale del chess)
- **Tiempo de calendario**: `LocalTime`, `ZoneId`, tramos que cruzan la medianoche, festivos y cambio de hora. En el chess todo era `Instant`.
- Modelo de horarios y asignaciones por periodo, y cálculo de horas y desviación.
- Corregir un fichaje sin editarlo (la corrección es un evento nuevo).

## Decisión de estructura que afecta
En el chess se duplicaron `UseCaseOutput`, `Clock` y los readers en cada servicio. Con un solo backend aquí no hace falta duplicar nada.
