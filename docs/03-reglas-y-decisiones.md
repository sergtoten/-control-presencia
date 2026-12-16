# 03 · Reglas de trabajo y decisiones de diseño

## Reglas de trabajo (del usuario, heredadas de chess-software)
1. **"respro"** → regenerar los cuatro .md de resumen (01-estado, 02-enunciado, 03-reglas-y-decisiones, 04-proyecto).
2. **Solo marcar algo como hecho si el usuario lo confirma explícitamente.** Lo visto en código → "detectado, pendiente de confirmación".
3. Revisar el código del usuario contra el enunciado y **avisar** de los errores; no corregirlos sin preguntar.
4. **Validar solo donde aporta seguridad**: casos de uso, servicios y adaptadores de entrada (datos que manda el usuario). Nada de validaciones defensivas en el modelo ni en código interno (sin null-checks repetidos ni try/catch "por si acaso"). Si hay duda, preguntar.
5. El usuario prefiere escribir el código él mismo y que se le revise; pide que se escriba cuando se atasca. Si dice "no necesito código", dar solo guía.
6. **Tests: Claude puede escribirlos**, pero antes debe proponer la lista de casos para que el usuario descarte los que no vea necesarios.
7. **Preguntar antes de cambios grandes** (varios archivos, mover paquetes, cambiar contratos o puertos).
8. Los .md y `CLAUDE.md` son **solo de uso personal**: no se suben al repositorio público (excluir con `.git/info/exclude`).
9. No hacer commits ni push salvo que el usuario lo pida. Mensajes de commit descriptivos.

## Arquitectura hexagonal (reglas)
- Las dependencias apuntan hacia dentro. El modelo de dominio no importa servicios de dominio, puertos ni infraestructura.
- Servicios de dominio dependen solo del modelo; puertos en `application`; adaptadores (HTTP, ficheros/BD) en `infrastructure`.
- Los casos de uso no dependen del framework HTTP.
- **Sin dependencias circulares.**
- Reglas de cada tipo de horario **explícitas** (una clase/estrategia por tipo), no `if` dispersos (lo pide el enunciado).
- La hora actual entra por un puerto `Clock` (para probar retrasos y salidas tempranas sin depender del reloj real).

## Decisiones tomadas (por el usuario, 12 dic 2026)
- **No monolito: microservicios.** Se descarta un único backend. Se parte por capacidad de negocio, no por entidad.
- **`register-service` y `login-service` separados**, como en chess-software.
- **Entrega: 12 ene 2027.** Ir poco a poco, empezando por el primer servicio.
- **Login con DNI + contraseña** (el profesor lo pide: login y register).
- **Email en `User` (13 dic 2026):** `users` lleva `dni` (UNIQUE), `name`, `email` (UNIQUE, minúsculas); **sin rol** (el rol va en `memberships`). Se puede entrar con **DNI o email, misma contraseña**. En el **frontend**, un selector (botones/desplazamiento) para elegir "DNI" o "Correo" antes de escribir el identificador. **Decidido (14 dic 2026): el contrato lleva un solo campo `identifier` + `password`** (formulario, como `register`); el backend detecta por el formato si es DNI o email. **Orden:** primero el login básico (identifier, sesión, logout); `/session` con `X-Org-Id` y rol por organización cuando exista `organization-service`.
- **Avisos por email (más adelante, `notification-service`):** p. ej. aviso 10 min antes de acabar la franja si no ha fichado salida. Necesita planificador con `Clock`; Mailpit en el compose para desarrollo; documentar como límite (RGPD, email sin verificar).
- **MULTI-ORGANIZACIÓN (13 dic 2026, decidido; SUSTITUYE a "rol por persona", "alta y rol" y al admin sembrado):** cualquier persona se registra sin rol y puede (a) pertenecer a varias organizaciones con **rol distinto en cada una** (p. ej. `EMPLOYEE` en Mercadona, `ADMIN` en la suya) y (b) **crear una organización**, en la que pasa a ser `ADMIN`. El `ADMIN` define los horarios (corrido, partido, turno/guardia, uno o varios) e **invita** a su gente y decide quién es `EMPLOYEE` o `MANAGER`. Roles: `EMPLOYEE`, `MANAGER`, `ADMIN` (por organización). Tablas: `organizations(id, name, created_by, created_at)`, `memberships(user_id, organization_id, role)` PK compuesta, `invitations(token, organization_id, email, role, expires_at, status)` (fase 2). Nuevo **`organization-service`** (organizaciones, membresías, invitaciones); `register` solo crea personas. El frontend pide elegir la organización tras el login y la manda como `X-Org-Id`; `/session` de `login-service` comprueba la pertenencia y devuelve el rol en esa organización como `X-Role`. `users` y `sessions` **no llevan rol**. Todo lo demás (horarios, asignaciones, fichajes, incidencias, eventos del lake) lleva `organization_id`. Una persona en varias organizaciones: sí. **Invitaciones: enlace con token; el admin decide si lo envía por correo o copia el enlace.** **Fases:** 1) organización + membresías con rol; 2) invitaciones por enlace (copiar) ; 3) envío por correo (Mailpit en desarrollo). Riesgo: plazo ajustado; si no llega, volver a una organización implícita y documentarlo como límite.
- ~~**Rol por persona**~~ (superado, ver arriba), que se guarda también en la **tabla de sesión**; según el rol se permite una cosa u otra. **Roles (13 dic 2026): `EMPLOYEE`** (ficha y ve lo suyo), **`MANAGER`** (ve presencia/incidencias de otros y registra incidencias), **`ADMIN`** (define y asigna horarios, da de alta personas). El rol es de permisos y **no depende del tipo de horario**: oficina, restaurante y hospital usan los mismos roles; el tipo va en el horario asignado. Una guardia es una asignación, no un rol. `enum Role` solo en `register-service`; el resto recibe el rol como `String` en `X-Role`. Sin `shared-kernel` para esto. Límite: sin grupos/centros, un `MANAGER` ve a todos.
- ~~**Alta y rol (13 dic 2026):**~~ (SUPERADO por multi-organización: ya no hay rol global, ni registro que cree `EMPLOYEE`, ni admin inicial del `.env`; sigue vigente la idea de que nadie elige su propio rol en una organización ajena) el registro público **siempre crea `EMPLOYEE`**; el servidor ignora/rechaza cualquier `role` del cuerpo (evita escalada de privilegios). Solo un `ADMIN` autenticado cambia roles (`PUT /api/users/{id}/role`, tras `auth_request`, exige `X-Role: ADMIN`) y decide quién es `MANAGER`. **Admin inicial** (el usuario): lo crea un script de init con datos ficticios y la contraseña leída del `.env` (en el repo solo `.env.example`; ningún hash ni contraseña real). **Preguntar al profesor** cómo debe registrarse un admin. Pendiente: tras cambiar un rol, o borrar las sesiones de esa persona o hacer que `VerifySession` lea el rol de `users` (entonces `sessions` no necesita guardarlo).
- **Frontends por función, no por rol (13 dic 2026):** tres módulos como pide el enunciado, con **login único** y acceso según el rol **en la organización activa**. **Fichaje:** todos los roles. **Consulta:** `EMPLOYEE` solo lo suyo; `MANAGER` y `ADMIN` ven a todos. **Administración** (horarios, asignaciones, cambio de roles): solo `ADMIN`. El frontend solo oculta o muestra; **el permiso lo hace cumplir el backend** con `X-Role`.
- **Reparto de servicios (13 dic 2026):** `schedule-service` contiene las reglas explícitas por tipo (una clase/estrategia por corrido, partido, turno, guardia) y responde "¿qué intervalos se esperan para la persona P el día D?" (las excepciones, como festivo o baja, sobrescriben). `clock-service` guarda los fichajes. `presence-service` solo compara fichajes con esos intervalos (retraso, horas, desviación), sin `if` por tipo. Pendiente: cómo se evalúa la presencia en una guardia.
- **Observer + listener** que registre todo el recorrido de la sesión de asistencia (desde que se aplica hasta que caduca o se retira: sala, documento, archivo...). **OBLIGATORIO (13 dic 2026): el profesor lo pidió en clase**, aunque no está en el enunciado. Incluye observer + listener, **data lake** (log JSONL de solo añadir) y **marts** (proyección a MySQL, con `ANALYTICS_DB_PASSWORD` en el `.env`). Pendiente de confirmar con el profesor qué eventos exactos y si los marts son en MySQL. **Decidido (13 dic 2026): los marts los construye un `analytics-service` aparte, como en chess**; `presence-service` calcula sobre los fichajes en directo. **El data lake registra todo** (eventos de todos los servicios: registro, login/logout, cambios de rol, horarios y asignaciones, fichajes, incidencias), según lo entendido en clase; confirmar con el profesor. Reglas del lake: nunca contraseñas, hashes ni tokens; identificar con `personId`, no con DNI ni email.
- Pendientes de confirmar, arrastrados de chess-software: `UseCase` con `Input`/`Output`, `UseCaseOutput` con códigos HTTP, dobles en memoria, nginx con `auth_request`, MySQL con usuarios de BD de permisos mínimos, Gson para JSON.

- **Fichar por QR y por Bluetooth (16 dic 2026, idea del usuario; el usuario dice que el profesor lo exige):** la asistencia se podrá registrar con **código QR** (el usuario tiene una API de QR preparada) y con **Bluetooth** (viabilidad sin comprobar: cómo verificar la cercanía desde el servidor). El QR se hará con **Swing**, porque el trabajo pide implementar un "environment" (entorno) y el usuario lo hará para el QR. Riesgo conocido: depende de que la API del QR esté disponible; documentar como límite. **Por aclarar:** qué pide exactamente el profesor con el "environment" y si la app Swing sustituye o complementa al frontend web de fichaje; dónde vive la verificación (propuesta: el método es el `origin` del fichaje en `clock-service`, y `presence-service` solo lo lee); cómo se verifica Bluetooth; qué pasa si la API del QR no responde. Detalles en `01`.

## Notas de diseño acordadas en la conversación
- DNI: validar formato y letra de control en la frontera; va en el cuerpo, nunca en la URL; por dentro todo se identifica con `personId` (UUID). DNIs de prueba ficticios.
- Contraseña con hash (BCrypt), nunca en claro; `login` mantiene el hash falso para igualar tiempos.
- **Eventos del login (14 dic 2026):** `LoginEvent` sellada con `LoggedIn`, `LoginFailed` y `LoggedOut`; fuente `login-service`, carpeta `login/` del lake. **`LoginFailed` solo se registra para personas conocidas** (contraseña incorrecta de una persona que existe); si el identificador no corresponde a nadie, no se publica evento. Nunca se registra contraseña, token, hash ni el `identifier` escrito. Los dos fallos (persona inexistente / contraseña incorrecta) devuelven lo mismo al cliente.
- El observer implica vigilancia de empleados: documentarlo en el README como límite (alcance, privacidad, RGPD).
- Mejoras sobre chess a aplicar al migrar: serializar JSON con Gson (no concatenar strings); `GRANT` por columnas (el DNI no debe leerlo cualquier servicio).

## Decisiones abiertas (preguntar al usuario antes de fijarlas)
- **Estructura:** resuelta (microservicios, ver arriba). Queda: ¿`pom.xml` raíz agregador o un `pom.xml` por servicio sin raíz (en chess-software no había raíz por indicación del profesor)? ¿Módulo `shared-kernel` o duplicar `UseCase`, `Clock`, readers por servicio como en chess?
- **Roles:** propuestos `EMPLOYEE`, `MANAGER`, `ADMIN` (ver "Decisiones tomadas"). Son por organización (ver multi-organización). Los grupos/centros dentro de una organización quedan fuera por ahora.
- **Persistencia:** ficheros (JSONL de fichajes, solo-añadir, buena trazabilidad) o base de datos (MySQL/SQLite). Los fichajes deben ser auditables: modelar como **log de eventos inmutable**; una corrección es un evento nuevo, no una edición.
- **Frontends:** tecnología (en chess-software: HTML + JS con módulos ES, sin framework) y si son tres apps o tres módulos de una misma web.
- **Cálculo de presencia:** dónde vive (servicio de dominio `PresenceEvaluator` que delega en una regla por tipo de horario).
- **Zona horaria y festivos:** cómo se tratan (turnos de noche que cruzan la medianoche, cambio de hora).
- **Identidad y permisos:** decidido que hay login (DNI + contraseña) y rol en la sesión. Roles acordados (`EMPLOYEE`, `MANAGER`, `ADMIN`); falta detallar permisos por ruta y preguntar al profesor por el alta de admin.
- **Idea propia:** opciones del enunciado: guardias, incidencias justificadas, calendario de festivos, alertas por retraso, exportación de informes, reglas por centro.
- **Versión de JDK y gestor de dependencias:** chess-software usa Java 27 y Maven; confirmar.

## Modelo de dominio (borrador, a validar con el usuario)
- `Person` (id ficticio, nombre), `Assignment` (persona o grupo + horario + periodo), `Schedule` (tipo: corrido / partido / turnos / guardia), `TimeSlot` (tramo con inicio y fin), `Shift` (turno con tramos), `OnCall` (guardia), `ClockEvent` (fichaje: persona, fecha-hora, tipo ENTRADA/SALIDA, origen), `Incident` (retraso, salida temprana, ausencia, justificada o no), `DayStatus` (presente, ausente, retraso, salida pendiente, incidencia).
- Ejemplos a implementar: oficina 08:00–15:00 corrido; restaurante 10:00–14:00 y 17:00–21:00 partido; hospital turnos de mañana/tarde/noche (noche cruza medianoche) y guardia de 24 h.

## Notas de Java acordadas (de chess-software)
- Records; `List.copyOf`/`Set.copyOf`/`Stream.toList()` inmutables; comparar constantes enum; ley de Demeter tolerada en records; excepciones unchecked para reglas rotas en el dominio.

## Pruebas
- JUnit Jupiter + AssertJ. Tests de dominio con casos concretos (retraso de 10 min, salida temprana, noche que cruza medianoche, fichaje duplicado, salida sin entrada). Tests de casos de uso con dobles en memoria y reloj fijo.

## Higiene de git
- Repo `control-presencia` público. Sin binarios, sin rutas personales ni credenciales, sin datos reales. `.idea/` fuera del repo (o solo lo imprescindible). Commits progresivos y descriptivos.
