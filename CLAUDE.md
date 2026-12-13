# CLAUDE.md — Contexto del Proyecto Buseta

Este archivo resume toda la arquitectura, decisiones técnicas, funcionalidades implementadas, optimizaciones y hoja de ruta acordadas durante el desarrollo de **Buseta**.

---

## 1. Descripción general

**Buseta** (`com.example.buseta`) es una aplicación Android **100% offline**, rápida y pensada para uso con una sola mano, dirigida a despachadores o conductores de transporte intermunicipal para gestionar:
1. **Puestos de la buseta** (mapa visual por filas, pasajero, punto de recogida, equipaje en bodega y estado de pago).
2. **Encomiendas** (paquetes con filtros rápidos, cobro contra entrega y estado de entrega).
3. **Caja y manifiesto del viaje** (totales en tiempo real en efectivo, transferencia y pendiente por cobrar, más envío del manifiesto en texto plano por WhatsApp).

*(Nota histórica: al inicio del chat se prototipó brevemente un traductor offline con ML Kit, pero se reemplazó por completo a petición del usuario para construir la app **Buseta** desde cero).*

---

## 2. Stack técnico y requisitos

- **Lenguaje**: Java (`sourceCompatibility` / `targetCompatibility` = Java 11).
- **UI**: XML + `ViewBinding` + Material Design 3 (`BottomNavigationView`, `BottomSheetDialogFragment`, `RecyclerView`, `ChipGroup`, `MaterialCardView`, `ExtendedFloatingActionButton`).
- **Persistencia local**: **SQLite** mediante **Room `2.6.1`** (`room-runtime` + `annotationProcessor(room-compiler)`).
- **Arquitectura**: MVVM limpio y modular (`UI/Fragments` → `BusetaSharedViewModel` → `BusetaRepository` → `DAOs Room`).
- **Compatibilidad Android**: **`minSdk = 29` (Android 10 en adelante)**, `compileSdk = 37`, `targetSdk = 37`.
- **Gradle / AGP**: AGP `9.5.3`, Gradle `9.6.0`, catálogo en `gradle/libs.versions.toml`.
- **Permisos**: ninguno de red (operación 100% offline).
- **Recursos**: `localeFilters += listOf("es")` en `app/build.gradle.kts` para reducir el tamaño del APK.

### Dependencias principales (`gradle/libs.versions.toml`)
- `androidx.appcompat:appcompat:1.6.1`
- `com.google.android.material:material:1.10.0`
- `androidx.constraintlayout:constraintlayout:2.1.4`
- `androidx.recyclerview:recyclerview:1.3.2`
- `androidx.lifecycle:lifecycle-viewmodel:2.8.7`
- `androidx.lifecycle:lifecycle-livedata:2.8.7`
- `androidx.room:room-runtime:2.6.1` y `androidx.room:room-compiler:2.6.1`
- *(Se eliminó `activity-ktx` porque el proyecto es 100% Java).*

---

## 3. Estructura de carpetas y archivos

```text
app/src/main/java/com/example/buseta/
├── MainActivity.java                                     # Encabezado fijo, selector/creación/eliminación de turnos y BottomNavigationView (show/hide)
├── core/
│   └── util/
│       ├── CurrencyFormatter.java                        # Formato COP ("$18.000") con ThreadLocal<DecimalFormat>
│       └── ManifiestoFormatter.java                      # Genera texto plano ordenado del viaje para WhatsApp
├── data/
│   ├── local/
│   │   ├── BusetaDatabase.java                           # RoomDatabase Singleton (WAL, pool de 2 hilos, precarga inicial)
│   │   ├── entity/
│   │   │   ├── EstadoPago.java                           # PENDIENTE, PAGADO
│   │   │   ├── MetodoPago.java                           # NINGUNO, EFECTIVO, TRANSFERENCIA
│   │   │   ├── Turno.java                                # Ruta, horaSalida, totalPuestos, tarifaBasePasaje, creadoEn
│   │   │   ├── Puesto.java                               # Asiento FK->Turno, pasajero, teléfono, recogida, maletas, pago, valor
│   │   │   └── Encomienda.java                           # Paquete FK->Turno, destinatario, remitente, entrega, flete, pago, entregada
│   │   ├── model/
│   │   │   ├── ResumenPuestos.java                       # Proyección SQL agregada en tiempo real (encabezado + caja)
│   │   │   └── ResumenEncomiendas.java                   # Proyección SQL agregada en tiempo real (caja)
│   │   └── dao/
│   │       ├── TurnoDao.java                             # observarTodos, observarPorId, insertar, eliminarPorId
│   │       ├── PuestoDao.java                            # observarPorTurno, observarResumenPorTurno, actualizar, marcarComoPagado, liberarPuesto
│   │       └── EncomiendaDao.java                        # observarPorTurno, observarPorTurnoYEstadoPago, observarResumenPorTurno, cobrar, entregar, eliminar
│   └── repository/
│       └── BusetaRepository.java                         # Fachada única con escrituras y lecturas síncronas fuera del hilo principal
└── ui/
    ├── main/
    │   └── BusetaSharedViewModel.java                    # Estado compartido entre las 3 pestañas usando MediatorLiveData en Java puro
    ├── buseta/
    │   ├── BusetaMapaFragment.java                       # Pestaña 1: leyenda + mapa de asientos
    │   ├── SeatMapCell.java                              # Modelo de cuadrícula 7-spans + acortarNombre()
    │   ├── SeatMapAdapter.java                           # ListAdapter + DiffUtil + IDs estables + caché de colores
    │   └── PuestoBottomSheetDialogFragment.java          # BottomSheet Apartar / Editar / Cobrar ya / Liberar
    ├── encomiendas/
    │   ├── EncomiendasFragment.java                      # Pestaña 2: filtros Todas / Por cobrar / Pagadas + FAB
    │   ├── EncomiendaAdapter.java                        # ListAdapter + DiffUtil + badges PAGADO/COBRAR/ENTREGADA + acciones rápidas
    │   └── EncomiendaBottomSheetDialogFragment.java      # BottomSheet crear/editar/eliminar encomienda
    └── caja/
        └── CajaFragment.java                             # Pestaña 3: totales en tiempo real + botón compartir manifiesto (Intent.ACTION_SEND)
```

### Pruebas unitarias (`app/src/test/java/com/example/buseta/`)
- `BusetaEntitiesTest.java`: creación secuencial de puestos, etiquetas de turno, estado de encomiendas, cuadrícula de 7 spans y acortamiento de nombres.
- `ManifiestoAndCurrencyTest.java`: formato de pesos colombianos y generación completa del manifiesto con totales exactos.

---

## 4. Base de datos local (`buseta_offline.db`)

- **Motor**: SQLite embebido vía Room (`JournalMode.WRITE_AHEAD_LOGGING`, `ExecutorService` de 2 hilos).
- **Tablas**:
  - `turnos`: guarda cada despacho de viaje (`ruta`, `hora_salida`, `total_puestos`, `tarifa_base_pasaje`, `creado_en`).
  - `puestos`: llave foránea `turno_id` → `turnos(id)` con `ON DELETE CASCADE` e índice único `(turno_id, numero_puesto)`.
  - `encomiendas`: llave foránea `turno_id` → `turnos(id)` con `ON DELETE CASCADE` e índice `turno_id`.
- **Datos iniciales (`SEED_CALLBACK` en `onCreate`)**: crea 2 turnos de ejemplo (`Ocaña - El Carmen • 2:00 PM` y `El Carmen - Ocaña • 4:30 PM`), cada uno con 15 puestos libres y tarifa base `$18.000`.
- **Persistencia entre días**: los turnos anteriores **se conservan** (no se sobrescriben al crear nuevos).
- **Eliminación de turnos**: desde el selector de turno en el encabezado (`Eliminar turno`), con confirmación previa. Al borrar el turno activo, `BusetaSharedViewModel` selecciona automáticamente otro turno existente o deja la vista limpia (`Sin turnos (toca + Nueva ruta)`).
- **Valores monetarios**: almacenados en `long` (pesos COP sin decimales) para evitar errores de redondeo de punto flotante.

---

## 5. Detalles de UI y UX clave

1. **Encabezado superior fijo (`activity_main.xml` + `MainActivity.java`)**:
   - Los *insets* de `systemBars()` y `displayCutout()` se aplican a `layoutHeaderContent` (NO a `MaterialCardView`, ya que `MaterialCardView` ignora `setPadding`).
   - Fila 1: selector tocable de ruta/turno (`Ocaña - El Carmen • 2:00 PM ▼`) para cambiar o eliminar turnos.
   - Fila 2: contadores en tiempo real (`X/15 Puestos • Y Maletas`) + botón directo **`+ Nueva ruta`** más abajo para alcance cómodo con una mano.
   - El borde a borde se configura con `WindowCompat.setDecorFitsSystemWindows(getWindow(), false)`.

2. **Mapa de asientos (Pestaña 1 — Buseta)**:
   - `GridLayoutManager` de 7 columnas: `[Izq 1 (2)] [Izq 2 (2)] [Pasillo (1)] [Der (2)]`, con fila superior fija de cabina (`Conductor` + `Puerta`), escalable de 4 a 45 puestos.
   - Colores: gris/borde verde (**Disponible**), verde sólido (**Ocupado y Pagado**), naranja sólido (**Ocupado y Por pagar**).
   - Al tocar un asiento se abre `PuestoBottomSheetDialogFragment` con Chips rápidos de recogida (`Terminal`, `El Parque`, `La Y`, `Hospital`, `Otro`), switch + contador `-`/`+` de maletas, pago (`Ya pagó` [Efectivo/Transferencia] vs. `Paga al subir / Debe`), valor prellenado con la tarifa del turno y botones **Guardar puesto**, **Cobrar ya** y **Liberar puesto**.

3. **Encomiendas (Pestaña 2)**:
   - Filtros reactivos en `ChipGroup`: **Todas**, **Por cobrar**, **Pagadas**.
   - Tarjetas con badge `PAGADO` / `COBRAR` y `ENTREGADA`, botones rápidos **Cobrado** (elige Efectivo/Transferencia) y **Entregado / Deshacer entrega**.
   - FAB `+ Nueva Encomienda` abre `EncomiendaBottomSheetDialogFragment` con chips de tipo rápido (`Caja`, `Sobre`, `Bulto`, `Bolsa`).

4. **Caja y Manifiesto (Pestaña 3)**:
   - Combina en tiempo real `ResumenPuestos` + `ResumenEncomiendas`: Total recaudado, Efectivo, Transferencia, Pendiente por cobrar en ruta, desglose de pasajeros y de encomiendas.
   - Botón **Compartir manifiesto por WhatsApp** que consulta los datos en segundo plano y abre `Intent.ACTION_SEND` (`text/plain`) mediante `Intent.createChooser`.

---

## 6. Optimizaciones aplicadas y peso del APK

- **Peso medido tras refactorización (`minSdk = 29`)**:
  - **APK Release (R8 + recursos en español)**: **`3.67 MB`** (`app/build/outputs/apk/release/app-release-unsigned.apk`).
  - **APK Debug**: **`11.78 MB`** (`app/build/outputs/apk/debug/app-debug.apk`, `.dex` sin comprimir por defecto en Android 10+ para arranque rápido en ART; `resources.arsc` reducido de `1.04 MB` a `546 KB`).
- **Optimizaciones de rendimiento**:
  - `ListAdapter` + `DiffUtil` + `setHasStableIds(true)` + `setHasFixedSize(true)` + `setSupportsChangeAnimations(false)` en ambos `RecyclerView`.
  - Caché de colores en `ViewHolder`.
  - Cambio de pestañas en `MainActivity` con `add` + `show/hide` por tag (0 ms de reinflado y conserva scroll).
  - `ThreadLocal<DecimalFormat>` en `CurrencyFormatter` y recorte de nombre sin regex en `SeatMapCell.acortarNombre`.
  - `MediatorLiveData` puro en Java en `BusetaSharedViewModel` (evitando incompatibilidades de `Transformations.switchMap` con lambdas Java en Lifecycle 2.8+).

---

## 7. Hoja de ruta futura (Servidor + PostgreSQL y mejoras opcionales)

- **Conexión futura con servidor PostgreSQL (arquitectura Offline-First)**:
  - **No se elimina Room/SQLite**: la app sigue escribiendo localmente para no fallar sin señal en carretera.
  - Se conecta una API REST (Spring Boot / Node / FastAPI / Supabase) respaldada por **PostgreSQL**, sincronizando con **Retrofit + WorkManager**.
  - Campos recomendados al crear la migración v2 de Room para sincronización multi-buseta:
    1. `uuid` (`String` único global) o `remoteId` para evitar colisiones de IDs entre teléfonos.
    2. `estadoSync` (`PENDIENTE_SYNC` / `SINCRONIZADO`).
    3. `empresaId`, `vehiculoId`, `conductorId` para multi-vehículo en plataforma.
- **Mejoras UX opcionales identificadas**:
  - Mostrar fecha corta en la etiqueta de cada turno (ej. `12 dic • Ocaña - El Carmen • 2:00 PM`) y ordenar los más recientes primero para distinguir turnos repetidos de distintos días.
  - Opción de archivar/filtrar historial de turnos antiguos o mover un pasajero de asiento.

---

## 8. Notas de compilación en este entorno Windows

En esta máquina el `java.exe` por defecto en `PATH` es Oracle JRE 8, que falla con Gradle 9.6. Para compilar desde PowerShell, establecer siempre `JAVA_HOME` a JDK 21:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain
```

Para generar también el APK Release optimizado con R8:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\gradlew.bat :app:assembleRelease --no-daemon --console=plain
```
