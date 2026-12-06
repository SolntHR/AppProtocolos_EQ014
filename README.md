# Induztek Protocolos

Aplicación móvil Android para la **formalización inmediata de protocolos de prueba eléctrica en terreno** de Induztek Ingeniería SpA (caso DSY1105 – Desarrollo de Aplicaciones Móviles, Duoc UC).

Hoy los técnicos anotan las mediciones en papel y el cliente recibe el protocolo días después. La app permite programar visitas, registrar los protocolos en terreno con fotos de evidencia, formalizarlos, entregar al cliente un **Acta de prueba en terreno**, revisar el **historial comparable** de cada equipo y administrar usuarios e instrumentos. Todos los datos viven en los **microservicios Spring Boot** del proyecto, que la app consume con **Retrofit** a través de un API Gateway.

## Integrantes — Equipo 014

| Integrante | Usuario GitHub |
|---|---|
| Solange Hernandez | [@SolntHR](https://github.com/SolntHR) |
| Matias Mazzo | [@mmazzo1411](https://github.com/mmazzo1411) |

## Repositorios

| Repositorio | Contenido |
|---|---|
| [AppProtocolos_EQ014](https://github.com/SolntHR/AppProtocolos_EQ014) | Esta aplicación Android (Kotlin + Jetpack Compose) |
| [MS-Kotlin](https://github.com/SolntHR/MS-Kotlin) | Backend: Eureka, API Gateway y microservicios de usuarios, instalaciones, instrumentos y protocolos, cada uno con su base de datos, Swagger y JaCoCo |

## Funcionalidades implementadas

| Módulo | Descripción | Referencias del caso |
|---|---|---|
| Inicio de sesión | Login con validación por campo, contraseña cifrada (SHA-256 en la app y sal + SHA-256 en el servidor) y bloqueo de cuentas desactivadas. Las cuentas nuevas reciben una **clave temporal en su correo personal** y en el primer inicio de sesión la app **obliga a crear una contraseña nueva** antes de entrar al menú. | RF-14 |
| Registro | Registro público con nombre, RUT, celular, correo personal y pregunta de seguridad. La cuenta queda pendiente hasta que un jefe técnico le asigna un perfil. | RF-22 |
| Recuperar contraseña | Por **código enviado al correo personal** (API de correo en ms-usuarios) **o** por **pregunta de seguridad**. Se ingresa siempre el correo de acceso. | — |
| Inicio por perfil | Accesos directos primero. Los accesos a **protocolos por formalizar** y **usuarios pendientes** se destacan en naranjo cuando hay algo que atender. Si la cuenta aún no tiene **pregunta de seguridad**, aparece un aviso que lleva directo a configurarla en Editar perfil. | RF-13, RF-15, RN-18 |
| Visitas | Asignar visitas con ingeniero a cargo y técnicos en terreno (con buscador por nombre). Editar si están programadas o en curso; eliminar solo si están programadas. | RF-03 |
| Registro de protocolos | Formulario **por pasos** (visita y equipo, condiciones, un paso por cada prueba, observaciones y evidencia, resumen). Los campos faltantes se marcan en rojo. Resultado automático de cada prueba, solo instrumentos con calibración vigente y **fotos de evidencia** con cámara o galería. | RF-03 a RF-06, RF-11, RN-02, RN-04 a RN-11 |
| Protocolos | Lista con filtros por estado y detalle con formalizar, observar y anular. | RF-12, RF-13, RF-21, RN-16, RN-17 |
| Acta en terreno | Documento de la visita con equipos, pruebas y resultados; registro de quien recibe (nombre, RUT validado, cargo, fecha y hora) y cierre de la visita. | RF-07, RF-08, RN-13, RN-14 |
| Historial del equipo | Protocolos del más reciente al más antiguo y alerta de variación de aislación sobre 25 %. | RF-10, RF-11, RN-09, HU-11 |
| Instalaciones y equipos | Registro de instalaciones del cliente y de equipos con TAG único por instalación. | RF-01, RF-02, HU-01, RN-01 |
| Gestión de usuarios | Jefe técnico: personal y clientes, buscador, filtro por perfil, pendientes destacados, activar/desactivar, crear y editar usuarios y **cambiar perfiles confirmando con su contraseña**. | RF-22, RN-20 |
| Instrumentos | Estado de calibración (vigente, por vencer en 30 días, vencida) y registro de nuevas calibraciones. | RF-19, RN-11, RN-12 |
| Perfil | Datos del usuario, edición y foto de perfil con **cámara** o **galería**. En Editar perfil cada usuario configura o cambia su **pregunta de seguridad**, confirmando con su contraseña actual. | RF-14 |
| Notificaciones | Avisos locales al registrar, observar, formalizar o anular un protocolo y al cerrar una visita. | RF-07, RNF-02 |

## Requisitos de la evaluación

| Requisito | Cómo se cumple |
|---|---|
| Consumo de microservicios | Retrofit 3 + Gson contra el **API Gateway** (`data/remote`). Una sola URL base en `RetrofitClient.URL_GATEWAY`. |
| Manejo de respuestas | `LlamadaApi` traduce códigos HTTP a mensajes claros: `204` = lista vacía, `400` muestra el campo rechazado, `503` servicio no disponible y sin conexión. |
| API externa | Envío de correos (código de recuperación y clave temporal de cuentas nuevas) desde ms-usuarios con SMTP. |
| Pruebas unitarias | JUnit 4 en `app/src/test` (ver tabla de pruebas). |
| Diseño visual con Material 3 | Tema propio (`ui/theme`) con paleta azul Induztek y acento naranjo para lo que requiere acción. |
| Formularios validados | Errores por campo en rojo; reglas en `util/Validaciones*.kt` y en los ViewModel. |
| Navegación | Navigation Compose con barra inferior por perfil y rutas con argumentos. |
| Gestión de estado | `StateFlow` + `UiState` por pantalla con `collectAsStateWithLifecycle`. |
| Recursos nativos | Cámara (permiso en tiempo de ejecución), galería y notificaciones locales (`POST_NOTIFICATIONS` en Android 13+). |
| Animaciones | `AnimatedVisibility`, `AnimatedContent`, `Crossfade` y transiciones entre pantallas. |
| Ícono y splash | Ícono adaptativo con el logo y splash con `core-splashscreen`. |

## Arquitectura

Patrón **MVVM** en un solo módulo:

```
app/src/main/java/com/example/appprotocolos_eq014/
├── data/
│   ├── remote/        RetrofitClient, interfaces *Api, modelos JSON y LlamadaApi
│   └── SesionPreferencias (sesión en SharedPreferences)
├── model/             Entidades, catálogos, reglas de negocio y UiState
├── repository/        Usuarios, visitas, protocolos, instrumentos, catálogo y foto de perfil
├── notificaciones/    Notificaciones locales
├── permisos/          Permisos en tiempo de ejecución
├── util/              Validaciones, formato y fechas
├── viewmodel/         ViewModels y AppViewModelFactory
└── ui/                Componentes, navegación, pantallas, estilos y tema
```

Flujo: **Pantalla → ViewModel → Repository → Retrofit → API Gateway (8090) → microservicio**.

Tecnologías: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Lifecycle ViewModel, Retrofit 3, Gson, Coil y core-splashscreen.

## Cómo ejecutar

1. Levantar el backend siguiendo el README de [MS-Kotlin](https://github.com/SolntHR/MS-Kotlin) (Eureka, los cuatro microservicios y el API Gateway en el puerto 8090).
2. Encender el túnel persistente del equipo, que publica el puerto 8090 (instalar antes la herramienta con `winget install Microsoft.devtunnel`):
   ```
   devtunnel user login -g
   devtunnel host induztek-eq014
   ```
   Debe mostrar `https://fjfh1k06-8090.brs.devtunnels.ms`, la URL que ya está en `RetrofitClient.URL_GATEWAY`.
3. **En otro computador** (por ejemplo, para evaluar), ese túnel no se puede encender porque pertenece a la cuenta del equipo. En ese caso se crea un túnel propio después de levantar el backend:
   ```
   winget install Microsoft.devtunnel
   devtunnel user login
   devtunnel host -p 8090 --allow-anonymous
   ```
   Copiar la URL que muestra (`Connect via browser: https://...-8090....devtunnels.ms`) en `URL_GATEWAY`, en `app/src/main/java/com/example/appprotocolos_eq014/data/remote/RetrofitClient.kt`, **terminada en `/`**. `--allow-anonymous` es necesario porque la app no inicia sesión en el túnel. La URL se mantiene mientras la ventana de `devtunnel host` siga abierta.
   - **Solo en el emulador** y con el backend en el mismo computador, también se puede usar `URL_GATEWAY = "http://10.0.2.2:8090/"` sin túnel (`10.0.2.2` es la dirección del computador vista desde el emulador). `res/xml/network_security_config.xml` permite HTTP únicamente hacia `10.0.2.2` y `localhost`; todo lo demás exige HTTPS. En un celular real se usa siempre un túnel.
4. Abrir el proyecto en **Android Studio** con el **Android SDK 37** y esperar la sincronización de Gradle.
5. Ejecutar en un emulador o celular con Android 7.0 (API 24) o superior con **Run ▶**.

## Usuarios de prueba

Los crea ms-usuarios al iniciar por primera vez. Todos usan la contraseña `Induztek#2026`.

| Perfil | Correo de acceso |
|---|---|
| Jefe técnico | `respinoza@induztek.ejemplo` |
| Ingeniero de pruebas | `acontreras@induztek.ejemplo` |
| Técnico de terreno | `mgodoy@induztek.ejemplo` |
| Cliente (Envasadora del Pacífico) | `mfuentes@envpacifico.ejemplo` |

- Recuperar por pregunta: con `mgodoy@induztek.ejemplo` la respuesta es `firulais`.
- Recuperar por correo: el código llega al **correo personal** de la cuenta. Los usuarios de prueba tienen correos ficticios, así que para probarlo registra una cuenta con tu correo real o cambia el correo personal de un usuario desde Gestión de usuarios.

## Pruebas unitarias y cobertura

```
./gradlew test                 # 151 pruebas unitarias (JUnit 4 + kotlinx-coroutines-test)
./gradlew coberturaPruebas     # reporte HTML en app/build/reports/jacoco/coberturaPruebas/html/index.html
./gradlew verificarCobertura   # falla si la cobertura de líneas es menor a 80 %
```

- **Qué se mide:** las capas con lógica: `viewmodel`, `repository`, `model`, `util` y `data/remote`. Se excluyen las pantallas Compose (`ui/**`, `MainActivity`), la configuración de Retrofit, las interfaces de la API, los permisos, las notificaciones y el acceso a fotos del sistema, porque dependen del dispositivo y se prueban en el emulador.
- **Cómo se prueba sin servidor:** las APIs de Retrofit se reemplazan por **APIs falsas** (`soporte/ApisFalsas.kt`, `data/FakeUsuarioApi.kt`) que devuelven datos de ejemplo (`soporte/DatosPrueba.kt`) o simulan errores. Así los ViewModel se prueban con sus repositorios reales.
- **Corrutinas:** `soporte/ReglaCorrutinas.kt` reemplaza `Dispatchers.Main` por un `UnconfinedTestDispatcher`, por lo que cada `viewModelScope.launch` termina antes de revisar el estado.
- **Sesión y fotos:** `SesionFalsa` y `FotosFalsas` (`soporte/DoblesDeAndroid.kt`) reemplazan `SharedPreferences` y el almacenamiento de fotos. Las notificaciones se inyectan como función en `ProtocolosViewModel`, `FormularioProtocoloViewModel` y `ActaViewModel`.

| Carpeta de pruebas | Qué prueba | Pruebas |
|---|---|---|
| `viewmodel/` | Login y clave temporal, registro, recuperación, perfil y pregunta de seguridad, gestión y ficha de usuarios, inicio por rol, equipos, visitas, formularios de visita, equipo e instalación, instrumentos, historial, protocolos, acta y formulario de protocolo por pasos | 59 |
| `repository/` | Llamadas a cada API, ordenamientos, reemplazos de protocolos, mediciones anteriores, cifrado de contraseñas | 18 |
| `model/` | Reglas de aislación, TTR, devanados, contactos y relé; estados de protocolo; filtros y permisos de cada pantalla | 35 |
| `util/` | RUT, teléfono, correo, contraseña, fechas, formatos y validaciones de cada formulario | 28 |
| `data/` | Conversión de respuestas del servidor y manejo de errores HTTP, de conexión y de datos | 10 |
| Otras | `ExampleUnitTest` | 1 |

## Entregables

- APK y AAB **firmados** en modo release, junto al archivo de firma **JKS**. La contraseña del JKS no se guarda en el repositorio.
- El APK entregado apunta al túnel del equipo (`https://fjfh1k06-8090.brs.devtunnels.ms/`), por lo que funciona en celulares reales y en emuladores mientras el backend y el túnel estén encendidos. `http://10.0.2.2:8090/` es solo para pruebas en el emulador y no se usa en el APK.

## Planificación

Tablero de tareas en Trello: [Desarrollo de Apps Móviles](https://trello.com/b/7FjqPLFk/desarrollo-de-apps-m%C3%B3viles)

> Todos los datos del proyecto son ficticios y fueron creados con fines académicos.