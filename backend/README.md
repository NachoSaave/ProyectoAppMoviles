# AgroAlerta · Backend (Spring Boot + SQL)

API REST con base de datos SQL (MySQL/MariaDB) que guarda **toda** la información de AgroAlerta:
cuentas del personal, cuarteles, sensores con su historial de lecturas, actuadores (válvulas, bombas,
anti-heladas) y la bitácora técnica. La app Android no trae datos fijos ni los inventa: lo que muestra
sale de estas tablas a través de la API, y cada cambio (estado de un sensor, encender/apagar un equipo)
se guarda primero aquí.

- Java 17+, Spring Boot 3.4, Spring Data JPA (Hibernate), Maven
- Contraseñas con **BCrypt**; nunca se guardan ni se devuelven en texto plano
- Sesión por **token** (`Authorization: Bearer ...`); en la base solo queda el SHA-256 del token
- Las tablas se crean solas al arrancar (`db/schema-mysql.sql` tiene el esquema equivalente):
  `usuarios`, `sesiones`, `cuarteles`, `sensores`, `lecturas`, `actuadores`, `eventos_tecnicos`, `eventos_actuadores`
- Al arrancar se crean las cuentas de demostración y, si la tabla `cuarteles` está vacía, los 3 cuarteles con sus 15 sensores y 9 actuadores

## Cómo ejecutarlo

### Opción A: con MySQL (XAMPP, WAMP, MySQL Workbench, Docker…)
1. Enciende MySQL. Por defecto se conecta a `localhost:3306` con usuario `root` sin contraseña (lo normal en XAMPP). La base `agroalerta` se crea sola.
2. Si tu MySQL tiene otro usuario o clave, defínelos antes de arrancar:
   ```bash
   # Windows (PowerShell)
   $env:DB_USER="root"; $env:DB_PASSWORD="mi_clave"
   # Linux / macOS
   export DB_USER=root DB_PASSWORD=mi_clave
   ```
3. Arranca el backend:
   - **IntelliJ IDEA**: *File → Open* → carpeta `backend` → ejecutar `AgroAlertaApplication`.
   - **Terminal** (con Maven instalado): `mvn spring-boot:run`

### Opción B: sin instalar nada (base H2 en un archivo)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
En IntelliJ: *Run configuration* → *Active profiles* = `h2`.
Los datos quedan en `backend/data/`. Para ver las tablas: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/agroalerta`, usuario `sa`).

### Comprobar que está encendido
Abre http://localhost:8080/api/estado → `{"ok":true,...}`

### Tests
`mvn test` (usan H2 en memoria, no necesitan MySQL).

## Conectar la app Android
- **Emulador**: no hay que hacer nada; la app usa `http://10.0.2.2:8080` (el PC visto desde el emulador).
- **Teléfono físico** (en la misma red Wi‑Fi que el PC): agrega en `AgroAlerta/local.properties`
  ```
  agroalerta.apiUrl=http://192.168.1.20:8080
  ```
  (reemplaza por la IP de tu PC: `ipconfig` en Windows) y vuelve a sincronizar Gradle. Si no conecta, permite Java en el firewall de Windows para el puerto 8080.

## Endpoints

| Método | Ruta | Sesión | Descripción |
|---|---|---|---|
| GET | `/api/estado` | — | Comprobar que el servidor responde |
| POST | `/api/auth/registro` | — | Crear cuenta → `{token, usuario}` |
| POST | `/api/auth/login` | — | Iniciar sesión → `{token, usuario}` |
| POST | `/api/auth/logout` | ✔ | Invalida el token actual |
| GET | `/api/usuarios/me` | ✔ | Datos de la cuenta propia |
| PUT | `/api/usuarios/me` | ✔ | Editar nombre, cargo y turno |
| PUT | `/api/usuarios/me/password` | ✔ | Cambiar contraseña (cierra las sesiones de otros dispositivos) |
| GET | `/api/usuarios` | Supervisor / Gerente | Lista de usuarios |
| GET | `/api/usuarios/{id}` | Supervisor / Gerente (o uno mismo) | Un usuario |
| PUT | `/api/usuarios/{id}/rol` | Supervisor / Gerente | Cambiar rol `{"rol":"TECNICO"}` |
| PUT | `/api/usuarios/{id}/activo` | Supervisor / Gerente | Activar/desactivar `{"activo":false}` |

### Predio (sensores y actuadores) — todas requieren sesión

| Método | Ruta | Quién | Descripción |
|---|---|---|---|
| GET | `/api/predio` | todos | Cuarteles + sensores (con sus últimas 12 lecturas en `serie`) + actuadores, en una llamada. La app la pide cada 4 s |
| GET | `/api/cuarteles` | todos | Cuarteles |
| GET | `/api/sensores?cuartelId=norte` | todos | Sensores (filtro opcional por cuartel) |
| GET | `/api/sensores/{id}` | todos | Un sensor |
| GET | `/api/sensores/{id}/lecturas?limite=50` | todos | Historial de lecturas (más nueva primero, máx. 500) |
| PUT | `/api/sensores/{id}/estado-tecnico` | Técnico / Supervisor | `{"estado":"EN_MANTENCION","observacion":"..."}` (OK, EN_MANTENCION, ERROR). Queda en la bitácora |
| GET | `/api/eventos-tecnicos?limite=100` | todos | Bitácora técnica |
| POST | `/api/eventos-tecnicos` | Técnico / Supervisor | Nota sin cambiar estado: `{"sensorId":"norte_caudal","observacion":"..."}` |
| GET | `/api/actuadores?cuartelId=sur` | todos | Actuadores y su estado actual |
| GET | `/api/actuadores/{id}` | todos | Un actuador |
| PUT | `/api/actuadores/{id}/estado` | Técnico / Supervisor | `{"estado":"Apagada"}`. Válvulas y bombas: `Activa`/`Apagada`; anti-heladas: `Encendida`/`En espera` |
| GET | `/api/actuadores/{id}/eventos` | todos | Quién cambió el equipo y cuándo |

El Gerente puede consultar todo, pero no cambiar estados (responde 403).

### Lecturas desde las estaciones de campo

| Método | Ruta | Autenticación | Descripción |
|---|---|---|---|
| POST | `/api/estaciones/lecturas` | cabecera `X-Clave-Estacion` | Guarda lecturas en la tabla `lecturas` y actualiza el valor actual del sensor |

```bash
curl -X POST http://localhost:8080/api/estaciones/lecturas \
     -H "Content-Type: application/json" -H "X-Clave-Estacion: $ESTACIONES_CLAVE" \
     -d '{"lecturas":[{"sensorId":"norte_temperatura","valor":1.4},{"sensorId":"norte_humedad","valor":23}]}'
```
- La clave se define con la variable de entorno `ESTACIONES_CLAVE`. Si no está definida, la ruta responde 403 (deshabilitada).
- `registradaEn` (ISO-8601) es opcional; si falta se usa la hora del servidor. Una lectura atrasada va al historial sin reemplazar el valor actual.
- El estado de la medición (Operativo / Advertencia / Crítico) lo calcula el servidor (`UmbralesSensor`): temperatura ≤ 2 °C crítico, ≤ 4 °C advertencia; humedad de suelo < 20 % crítico, < 25 % advertencia; estanque ≤ 35 % crítico, ≤ 50 % advertencia.
- Valores físicamente imposibles (p. ej. humedad 150 %) se rechazan con 400.

### Simulador de estaciones
Mientras no haya hardware conectado, el **simulador** genera cada 4 s una lectura por sensor y la **guarda en la base de datos** por el mismo camino que las estaciones reales (los sensores marcados en `ERROR` no envían). Así la app siempre lee de la base, nunca de valores inventados en el teléfono.
Para apagarlo cuando lleguen datos reales: `SIMULADOR_ACTIVO=false` (o `agroalerta.simulador.activo=false`).
La tabla `lecturas` conserva 30 días (`agroalerta.lecturas.dias-retencion`); se limpia cada noche.

Los errores siempre vienen como `{"mensaje": "..."}` (la app muestra ese texto).

Ejemplo:
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"email":"operaciones@frutis.cl","password":"Frutis.2026!"}'
```

## Cuentas de demostración
| Rol | Correo | Contraseña |
|---|---|---|
| Supervisor | operaciones@frutis.cl | Frutis.2026! |
| Técnico | tecnico@frutis.cl | Tecnico.2026! |
| Gerente | gerente@frutis.cl | Gerente.2026! |

Para no crearlas (p. ej. en producción): `agroalerta.demo.crear-usuarios=false`.
Para no crear el predio de ejemplo: `agroalerta.demo.crear-predio=false`.

## Antes de usarlo en producción
- Servir por **HTTPS** (hoy es HTTP para desarrollo).
- Cambiar `ddl-auto=update` por migraciones (Flyway) y usar un usuario de MySQL que no sea `root`.
- Apagar el simulador (`SIMULADOR_ACTIVO=false`) y definir una `ESTACIONES_CLAVE` larga y aleatoria.
- El registro deja elegir cualquier rol, igual que la app; conviene que solo un Supervisor/Gerente pueda asignar Supervisor o Gerente.
