# AgroAlerta · Agrícola FRUTIS (Kotlin + Jetpack Compose)

App móvil para que el personal revise el estado del predio y reaccione a heladas, fugas o falta de agua.

## Flujo
1. **Login / Registro** (`PantallaLogin`, `PantallaRegistro`): la cuenta se guarda en el **backend Spring Boot** (base SQL, carpeta `../backend`), con el rol elegido. La contraseña se guarda cifrada (BCrypt en el servidor). El teléfono guarda una copia en **SQLite (Room)** para restaurar la sesión y poder entrar sin conexión si esa cuenta ya ingresó antes en ese teléfono.
2. **Sesión recordada**: al reabrir la app no pide login hasta que se presione *Cerrar sesión* (Perfil).
3. **Pantallas según rol**.

| Pantalla | Supervisor | Técnico |
|---|---|---|
| Inicio (estado del predio: sensores en vivo, alerta activa, válvulas/bombas/anti-heladas, *Cambiar* cuartel) | ✔ | Acceso restringido |
| Sensores + detalle de cada sensor | ✔ (desde Inicio) | ✔ (pantalla principal) |
| Alertas (filtro Críticas / Advertencias / Informativas) | ✔ | Acceso restringido |
| Detalle de alerta (aceptar, simular push, formulario de acción) | ✔ | Acceso restringido |
| Notificación crítica (teléfono bloqueado: *Ver en App* / *Aceptar Alerta*) | ✔ | Acceso restringido |
| Historial (alertas, lecturas y acciones por día) | ✔ | Acceso restringido |
| Perfil (datos, usuarios registrados, cerrar sesión) | ✔ completo | Solo datos y cerrar sesión |
| Formularios: reporte en terreno, umbrales, editar perfil, cambiar contraseña, registrar acción | ✔ | — |

## Formularios
Validan que los datos estén completos. **Editar perfil** y **Cambiar contraseña** se guardan en el servidor; los demás todavía muestran **"Para una futura actualización"**.

## Datos
- **Usuarios**: reales, en la base SQL del backend (`auth/UsuarioRepositorio.kt` + `remote/UsuarioApi.kt`), con caché en SQLite.
- **Cuarteles, sensores, lecturas, actuadores y bitácora técnica**: salen de la base SQL del backend (`remote/PredioApi.kt`).
  `data/PredioSincronizador.kt` pide `/api/predio` cada 4 s y guarda una copia en Room; las pantallas observan esa copia.
  La app **no** tiene valores fijos ni genera lecturas: si el servidor no responde, se ve la última copia recibida con un aviso
  (o un mensaje de "sin conexión" si nunca se recibió nada).
- **Cambios** (estado técnico de un sensor, notas de bitácora, encender/apagar válvulas, bombas o anti-heladas):
  `PredioRepositorio` los envía al servidor; solo si la base los acepta se refresca la pantalla. Sin conexión no se guardan.
- **Gráfico de tendencia** del detalle de sensor: últimas 12 lecturas reales de la tabla `lecturas`.
- **Historial**: lecturas y bitácora técnica desde la base; las alertas de ejemplo (`AgroRepositorio.alertas`) siguen en memoria.

## Cuentas de demostración (se crean solas)
- Supervisor: `operaciones@frutis.cl` / `Frutis.2026!`
- Técnico: `tecnico@frutis.cl` / `Tecnico.2026!`

## Estructura
`auth/` Room, hash, sesión y repositorio de usuarios · `remote/` cliente HTTP del backend · `data/` caché Room del predio, sincronización con el servidor, alertas de ejemplo · `components/` UI reutilizable · `nav/` rutas y barra inferior · `screen/` pantallas · `ui/theme/` tema.

## Cómo ejecutar
1. Encender el backend (ver `../backend/README.md`).
2. Abrir la carpeta `AgroAlerta` con Android Studio, sincronizar Gradle y ejecutar.
   - Emulador: se conecta solo a `http://10.0.2.2:8080`.
   - Teléfono físico: agregar `agroalerta.apiUrl=http://IP-DE-TU-PC:8080` en `local.properties` y volver a sincronizar.
