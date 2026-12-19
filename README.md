# Pizzería EFT — Semana 9 (PMY2201)

Aplicación Android nativa en **Kotlin + Jetpack Compose** para la Evaluación Final Transversal.

## Cómo abrir y ejecutar

1. Abre **Android Studio**.
2. **File → Open** y selecciona la carpeta `PizzeriaEFT`.
3. Espera el sync de Gradle.
4. Ejecuta en un **AVD** o dispositivo (Run ▶).
5. En Android 13+, acepta el permiso de **notificaciones** cuando la app lo pida.

## Cuentas de prueba

| Rol | Correo | Contraseña |
|-----|--------|------------|
| Trabajador | `trabajador@pizzeria.cl` | `123456` |
| Cliente | `cliente@correo.cl` | `123456` |

También puedes crear cuentas nuevas en **Crear cuenta**.

## Qué incluye (alineado a la EFT)

- Login, registro y recuperar contraseña (crear clave nueva)
- Roles: **cliente** y **trabajador**
- Carta de pizzas + ingredientes extras + carrito (sin pago online) + delivery / retiro
- Pedidos con estados: En preparación, Listo para retirar, En camino, Entregado, Cancelado
- CRUD de clientes, filtros y orden
- Asignación de repartidores (solo personal)
- Avisos in-app + **notificaciones de sistema** al cambiar estado / promociones
- Banner al **perder la red de verdad** (Wi‑Fi / datos), con `NetworkCallback`
- Resumen con datos en panel trabajador e inicio del cliente
- Layout adaptativo para tablet / landscape
- Historial de actividades
- MVVM, repositorios con interfaz, mensajes claros para el usuario
- Animaciones fade entre pantallas

## Pruebas

### Unitarias (JVM)

En Android Studio: clic derecho en `app/src/test` → **Run Tests**.

Incluye:

- `PreciosTest` — tamaños, extras y totales
- `ValidacionesTest` — correo, contraseña, teléfono
- `AuthRepositorioTest` — login ok/fallo y recuperar contraseña
- `PedidoRepositorioTest` — crear, reglas de estado, filtrar y eliminar

### Instrumentadas (emulador / dispositivo)

Con un AVD encendido: clic derecho en `app/src/androidTest` → **Run Tests**.

Incluye:

- `AuthLoginInstrumentedTest` — login exitoso y fallido
- `ClientesCrudInstrumentedTest` — crear / listar / eliminar cliente
- `PedidosInstrumentedTest` — crear pedido, listo para retirar, delivery + repartidor
- `ExampleInstrumentedTest` — paquete de la app

**Evidencia sugerida para el video:** captura de la ventana Run con tests en verde + demo apagando el Wi‑Fi (aparece el banner rojo) y cambiando un pedido a “En camino” (notificación en la barra del sistema).

## Generar APK

En Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.  
El APK queda en `app/build/outputs/apk/debug/` (o release).

## Estructura del código

```
app/src/main/java/com/duoc/pizzeriaeft/
  model/       entidades del dominio
  data/        repositorios + AppContainer + RedMonitor
  viewmodel/   Auth, Cliente, Trabajador
  ui/          pantallas Compose + navegación
  util/        validaciones, precios, avisos de sistema
```
