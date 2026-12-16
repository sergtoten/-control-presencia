# 02 · Enunciado (Ingeniería de Software 2, ULPGC): "Sistema de control de presencia"

Fuente: `proyecto_extraordinario_control_presencia.pdf` (carpeta `AssistApp`). Este documento recoge todo su contenido para no tener que consultar el PDF.

## 1. Objetivos
- **Proyecto extraordinario individual, no kata**: se desarrolla una sola vez, sin vídeo. Se entrega en **repositorio público**. El **README es la explicación evaluable**: ejecución de frontends y backend, arquitectura de sistemas, arquitectura hexagonal, capturas obligatorias, verificación e ideas propias.
- Sistema de control de presencia: registrar asistencia, definir horarios y consultar el cumplimiento horario de personas o equipos.
- **Dificultad principal: el dominio.** No todas las organizaciones usan el mismo tipo de horario. Como mínimo:
  - **corrido** (oficina),
  - **partido** (tienda o restaurante),
  - **turnos o guardias** (hospital, servicios con cobertura continua).
- Backend + aplicaciones/módulos frontend diferenciados. Mínimo tres interfaces:
  1. registrar asistencia,
  2. consultar presencia o incidencias,
  3. definir horarios, turnos o reglas de calendario.
- Se espera arquitectura de sistemas clara, contratos explícitos frontend/backend y separación interna entre dominio, casos de uso, puertos, adaptadores, persistencia y presentación.

Competencias: arquitectura de sistemas (varios frontends, backend, BD, contratos); modelar empleados, horarios, turnos, guardias, fichajes, incidencias, calendarios y reglas de cómputo; distinguir corrido / partido / turnos rotatorios / guardias / excepciones; casos de uso para fichar, consultar y administrar horarios; hexagonal en backend; frontends separados; **persistir los eventos de presencia de forma trazable y auditable**; documentar contratos, configuración, ejecución y límites.

## 2. Requisitos
- Backend + **al menos tres** aplicaciones o módulos frontend claramente diferenciados: registro de asistencia, consulta de presencia/incidencias y definición de horarios.
- Registrar entradas y salidas, asociarlas a una persona, **evaluarlas contra un horario asignado** y consultar el estado: presencia actual, ausencias, retrasos, horas trabajadas, incidencias o desviaciones.
- Soportar varios tipos de horario (mínimo los tres casos de arriba).
- No hace falta un producto administrativo completo, pero debe quedar claro **qué reglas se implementan, qué límites hay y cómo se representa cada tipo de horario en el dominio**.
- La arquitectura se explica en dos niveles: sistemas (frontends, backend, BD, contratos) e interna (casos de uso, dominio, puertos, adaptadores).

### Desarrollo e ideas propias
Construcción progresiva con commits que muestren avance real y una **aportación personal ajustada al dominio** (ejemplos del enunciado: gestión de guardias, incidencias justificadas, calendario de festivos, alertas por retraso, exportación de informes, reglas especiales por centro de trabajo). Pasos sugeridos:
1. Modelo mínimo: persona, contrato o asignación, horario, tramo horario, turno, guardia, fichaje e incidencia.
2. Tipos de horario con ejemplos concretos: oficina con jornada continua, restaurante con mañana y tarde, hospital con turno o guardia.
3. Contratos frontend/backend: rutas HTTP, cuerpos JSON, errores y operaciones.
4. Backend: registrar fichajes, consultar registros, definir horarios y calcular el cumplimiento básico.
5. Interfaz para fichar entrada y salida (simple y reproducible).
6. Interfaz de consulta: registros, incidencias o resumen por persona y periodo.
7. Interfaz de administración: horarios, turnos, tramos o guardias.
8. Idea propia descrita en el README sin desviar el objetivo principal.

### Requisitos funcionales
1. Backend ejecutable de forma independiente.
2. Frontend de registro de asistencia: entrada, salida y estado actual.
3. Frontend de consulta: registros por persona, día, periodo o incidencia.
4. Frontend de definición de horarios: corrido, partido y turnos/guardias.
5. Comunicación frontend/backend por HTTP con JSON u otra alternativa documentada.
6. Contrato documentado: rutas, cuerpos de petición, respuestas y errores.
7. Modelo de dominio con personas, horarios, tramos, turnos/guardias, fichajes e incidencias.
8. **Asignación de un horario a una persona o grupo durante un periodo.**
9. Registro persistente de fichajes con **fecha, hora, persona, tipo de evento y origen**.
10. Consulta de presencia actual o estado diario: presente, ausente, retraso, salida pendiente, incidencia o equivalente.
11. Cálculo básico de horas trabajadas o desviación respecto al horario esperado.
12. Gestión de errores: **persona inexistente, fichaje duplicado o incoherente, horario no asignado, fecha fuera de periodo, datos incompletos**.
13. Configuración documentada de puertos, base de datos, datos iniciales y ejecución local.

### Criterios de diseño
- El frontend no escribe directamente en la base de datos.
- El backend no depende de componentes visuales del frontend.
- El dominio de horarios no se mezcla con controladores HTTP ni clases de persistencia.
- El cálculo de presencia está encapsulado en casos de uso o servicios de dominio con nombres claros.
- La persistencia queda en adaptadores de salida que implementan puertos definidos por la aplicación.
- **Las reglas de corrido, partido, turno y guardia son explícitas, no condicionales dispersos** (un modelo/estrategia por tipo, no `if` por toda la aplicación).
- Los frontends se comunican con el backend mediante un adaptador o servicio de comunicación sustituible.
- Sin datos personales reales, credenciales ni BD con información sensible en el repo.
- Sin rutas absolutas ni configuración fija de máquina local.

### Verificación esperada
- Ejecutar backend y frontends desde una copia limpia del repositorio.
- Crear o cargar **tres horarios de ejemplo**: oficina (corrido), tienda/restaurante (partido) y hospital (turno/guardia).
- Asignar horarios a personas de prueba (sin datos reales).
- Registrar entrada y salida en un caso correcto.
- Registrar un retraso, una salida temprana o una incidencia y comprobar cómo aparece en la consulta.
- Consultar registros por persona y por periodo.
- Probar errores: persona inexistente, fichaje duplicado, salida sin entrada previa, horario no asignado.
- Reiniciar el backend y comprobar que fichajes y horarios persisten (si es la opción implementada).

## 3. Entregables
### 3.1 Repositorio
- Se llama **`control-presencia`** (`https://github.com/[tu cuenta]/control-presencia`). **Público.**
- La rama principal contiene la versión final evaluable.
- Commits progresivos: creación, implementación, verificación, refactorización, documentación.
- Sin binarios ni resultados de compilación: `target`, `out`, `build`, `bin`, `.class`, `.jar`, `.war`, `.zip`, `.exe`, temporales.
- `.gitignore` adecuado para Java e IntelliJ IDEA.
- Incluir `pom.xml` o `build.gradle`, `src`, `README.md` y recursos pequeños imprescindibles.
- Nunca credenciales, tokens, claves de API ni rutas personales.

### 3.2 Contenido del README
Objetivo · cómo compilar y ejecutar · dependencias y versión de JDK · estructura y clases principales · arquitectura de sistemas (frontends, backend, BD, contratos) · arquitectura del backend con clases/paquetes/módulos concretos · cómo ejecutar backend y frontends (puertos, BD, datos iniciales, dependencias) · modelo de datos (personas, horarios, tramos, turnos, guardias, fichajes, incidencias) · tipos de horario soportados con ejemplos · contrato de comunicación (rutas, JSON, respuestas, errores) · idea propia y justificación · **capturas obligatorias** (registro de asistencia, consulta de presencia, definición de horarios) · verificación realizada.

Debe quedar claro: arquitectura de sistemas; arquitectura interna del backend; tipos de horario (corrido, partido, turno/guardia); ejecución; contrato; modelo de datos; capturas; idea propia y por qué mejora el trabajo; **límites conocidos** (reglas de cómputo, concurrencia, incidencias, seguridad o permisos).

### Elementos finales a entregar
Repositorio `control-presencia`; README con ejecución, arquitectura de sistemas, modelo horario y configuración; explicación de tipos de horario e ideas propias; capturas obligatorias; evidencia de verificación de comunicación frontend/backend, persistencia y cálculo de presencia.

## 4. Evaluación
| Criterio | Peso | Evidencias esperadas |
|---|---|---|
| Cumplimiento funcional | 25 % | Registrar presencia, consultar registros y definir horarios con flujos principales completos |
| Modelo de horarios y dominio | 20 % | Corrido, partido, turnos, guardias, excepciones e incidencias representados de forma clara y extensible |
| Arquitectura de sistema y backend | 20 % | Frontend, backend, contratos, casos de uso, puertos y adaptadores separados con responsabilidades reconocibles |
| Persistencia y trazabilidad | 15 % | Empleados, horarios, fichajes, incidencias y modificaciones registrados de forma consultable y reproducible |
| README | 15 % | Permite instalar, ejecutar, entender la arquitectura, ver capturas y probar los flujos principales |
| Verificación | 5 % | Pruebas automatizadas o comprobaciones manuales documentadas de frontend, backend y casos de error |

(El PDF no ordena bien la tabla al extraer el texto; la correspondencia criterio-peso-evidencia es la más coherente, pero conviene confirmarla con el PDF.)

### Checklist antes de entregar
- Compila desde cero.
- README explica objetivo, ejecución y dependencias.
- Sin rutas absolutas personales ni credenciales.
- Commits que permitan entender el avance.
- Backend y frontends se ejecutan y comunican de forma reproducible.
- README con capturas obligatorias (registro de asistencia, consulta, definición de horarios).
- Tipos corrido, partido y turno/guardia explicados **y probados**.
- Separadas presentación, comunicación, dominio, cálculo horario y persistencia.
- Sin datos personales reales ni información sensible.
