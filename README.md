# Gestor de incidencias

Aplicación Android (Kotlin + Jetpack Compose) que inicia sesión y gestiona incidencias a través de una API REST propia en C# con ASP.NET Core. Todos los datos son ficticios.

Cada incidencia tiene: `id`, `titulo`, `descripcion` y `estado` (`Abierta` o `Resuelta`).

## Estructura del repositorio

```
/api       API ASP.NET Core (.NET 8) en cuatro capas
/android   App Android (Compose, Material 3, Retrofit + OkHttp)
```

### Arquitectura de la API

| Capa | Proyecto | Responsabilidad | Depende de |
|---|---|---|---|
| Dominio | `src/Dominio` | Entidad `Incidencia`, enum `EstadoIncidencia` y reglas de validación (título y descripción obligatorios) | nada |
| Aplicación | `src/Aplicacion` | Casos de uso (`IncidenciaServicio`, `AuthServicio`), DTOs y contratos (`IIncidenciaRepositorio`, `IGeneradorToken`, `IValidadorCredenciales`) | Dominio |
| Infraestructura | `src/Infraestructura` | Persistencia en memoria con datos ficticios, generación de JWT y validación de la cuenta de prueba | Aplicación, Dominio |
| Presentación | `src/Presentacion` | Endpoints HTTP, autenticación JWT Bearer, configuración y composición de dependencias | Aplicación, Infraestructura |

Almacenamiento: **en memoria** (se reinicia con la API y arranca con 5 incidencias de ejemplo).

### Endpoints

| Método | Ruta | Auth | Respuestas |
|---|---|---|---|
| POST | `/api/auth/login` | No | 200 (token), 400 (campos vacíos), 401 (credenciales incorrectas) |
| GET | `/api/incidencias` | Bearer | 200, 401 |
| GET | `/api/incidencias/{id}` | Bearer | 200, 401, 404 |
| POST | `/api/incidencias` | Bearer | 201, 400, 401 |
| PUT | `/api/incidencias/{id}` | Bearer | 200, 400, 401, 404 |
| PATCH | `/api/incidencias/{id}/estado` | Bearer | 200, 400, 401, 404 |
| DELETE | `/api/incidencias/{id}` | Bearer | 204, 401, 404 |

Ejemplo de cuerpo para crear: `{ "titulo": "Monitor parpadea", "descripcion": "Parpadea al iniciar." }`

## Requisitos

- .NET SDK 8 o superior
- Android Studio (versión reciente) con JDK 17 (incluido) y SDK de Android 35
- Un emulador de Android (x86_64) o un teléfono con depuración USB

## 1. Ejecutar la API

```powershell
cd api
dotnet run --project src/Presentacion
```

La API escucha en `http://0.0.0.0:5080`. Compruébalo abriendo `http://localhost:5080/`, que responde `{"servicio":"Gestor de incidencias API","estado":"ok"}`.

### Cuenta de prueba

La cuenta es ficticia y se define en `api/src/Presentacion/appsettings.Development.json`:

```json
{ "CuentaPrueba": { "Usuario": "demo", "Password": "Demo1234!" } }
```

Para **crear o cambiar** la cuenta sin tocar el archivo, usa variables de entorno antes de arrancar la API:

```powershell
$env:CuentaPrueba__Usuario = "otro"
$env:CuentaPrueba__Password = "OtraClave123!"
dotnet run --project src/Presentacion
```

(En un entorno que no sea Development, esta es la única forma de definirla.)

### Clave del JWT

La clave de firma **no está en el repositorio**. En desarrollo, la API genera una clave aleatoria al arrancar, por lo que **al reiniciar la API los tokens anteriores dejan de ser válidos** (la app pedirá iniciar sesión de nuevo). Para usar una clave fija, o fuera de Development:

```powershell
$env:Jwt__Clave = "una-clave-larga-de-al-menos-32-caracteres"
```

El token expira a los 30 minutos (`Jwt:ExpiracionMinutos`) y sin margen de tolerancia.

## 2. Configurar la URL de la API en Android

La URL se lee de `android/local.properties` (archivo local, ignorado por Git). Si no se define, se usa la del emulador.

| Escenario | `api.base.url` |
|---|---|
| Emulador de Android Studio | `http://10.0.2.2:5080/` (valor por defecto, no hace falta configurar nada) |
| Teléfono físico (misma red Wi-Fi que la PC) | `http://<IP-de-tu-PC>:5080/` |

Para un teléfono físico:

1. Averigua la IP de la PC con `ipconfig` (campo *IPv4*).
2. Copia `android/local.properties.example` como `android/local.properties` y deja una línea como:
   `api.base.url=http://192.168.1.50:5080/`
3. Permite el puerto 5080 en el firewall de Windows si la conexión falla.
4. Sincroniza Gradle (*Sync Now*) y vuelve a ejecutar la app.

> El manifiesto activa `usesCleartextTraffic` porque la API de desarrollo usa HTTP. En producción debe usarse HTTPS.

## 3. Compilar y ejecutar la app Android

1. En Android Studio: *File → Open* y elige la carpeta `android/`.
2. Espera a que termine el *Gradle Sync*. Si avisa de que falta el wrapper de Gradle, acepta que lo genere.
3. Inicia un emulador (o conecta el teléfono) y pulsa **Run**.
4. Inicia sesión con `demo` / `Demo1234!` (con la API en ejecución).

## 4. Verificar el flujo completo

### Desde la API (PowerShell, con la API en ejecución)

```powershell
$h = "http://localhost:5080"

# 1) Sin token: debe devolver 401
try { Invoke-RestMethod "$h/api/incidencias" } catch { $_.Exception.Response.StatusCode.value__ }

# 2) Login y token
$r = Invoke-RestMethod "$h/api/auth/login" -Method Post -ContentType "application/json" -Body '{"usuario":"demo","password":"Demo1234!"}'
$auth = @{ Authorization = "Bearer $($r.token)" }

# 3) Con token: lista las incidencias (200)
Invoke-RestMethod "$h/api/incidencias" -Headers $auth
```

El archivo `api/src/Presentacion/requests.http` incluye además ejemplos de 400, 201, 200, 204 y 404 (se ejecuta con la extensión REST Client de VS Code).

### Desde la app

1. **Login:** con campos vacíos muestra errores de validación; con una contraseña incorrecta, «Usuario o contraseña incorrectos»; con las credenciales de prueba entra al listado.
2. **Listado:** muestra las incidencias con filtros Todas/Abiertas/Resueltas y se actualiza al deslizar hacia abajo.
3. **Crear:** botón «Nueva incidencia». Con título o descripción vacíos muestra el error de validación.
4. **Editar:** toca una tarjeta o el icono del lápiz; se puede cambiar título, descripción y estado.
5. **Cambiar estado:** botón «Marcar resuelta» / «Reabrir» en cada tarjeta.
6. **Eliminar:** icono de papelera con diálogo de confirmación.
7. **Error de conexión:** detén la API y desliza para actualizar; aparece el mensaje de error de conexión con opción de reintentar.
8. **Sesión expirada o inválida:** reinicia la API (la clave de desarrollo cambia, así que el token guardado deja de ser válido) y realiza cualquier acción; la API responde 401 y la app vuelve al login con el aviso «Tu sesión expiró o no es válida».

## Seguridad

- El login valida las credenciales (comparación en tiempo constante) y emite un JWT firmado con HMAC-SHA256 que incluye emisor, audiencia y expiración.
- Todo `/api/incidencias` exige `Authorization: Bearer <token>`; sin token o con token inválido o vencido, la API responde **401**.
- En Android, un interceptor de OkHttp añade el Bearer a cada petición y, si recibe 401, borra el token y lleva al login.
- No hay claves ni contraseñas reales en el repositorio. La cuenta `demo` es ficticia.
- Limitación conocida: el token se guarda en `SharedPreferences` sin cifrar, suficiente para esta práctica.

## JWT vs OAuth 2.0

**No son comparables uno a uno, porque resuelven problemas distintos.**

- **JWT (JSON Web Token, RFC 7519)** es un *formato de token*: un JSON con datos (claims como el usuario, la expiración o el emisor) firmado digitalmente. El servidor puede verificarlo sin consultar una base de datos, porque toda la información y la firma viajan en el propio token.
- **OAuth 2.0 (RFC 6749)** es un *marco de autorización*: define roles (propietario del recurso, cliente, servidor de autorización, servidor de recursos) y flujos (por ejemplo, código de autorización con PKCE) para que una aplicación obtenga acceso limitado a los recursos de un usuario **sin recibir su contraseña**, normalmente con *scopes* y *refresh tokens*. Es lo que ocurre con «Iniciar sesión con Google».

Relación entre ambos: OAuth 2.0 no obliga a usar un formato concreto; sus *access tokens* pueden ser JWT o tokens opacos. Y un JWT puede usarse sin OAuth.

**En este proyecto** se usa un **login directo con usuario y contraseña que emite un JWT propio**: la API actúa a la vez como servidor de autenticación y de recursos, el token lo valida ella misma con su clave y no hay delegación a terceros, *scopes* ni *refresh tokens*. Por eso es «JWT Bearer» y no «OAuth 2.0». OAuth 2.0 (junto con OpenID Connect para la identidad) tendría sentido si se quisiera iniciar sesión con un proveedor externo o dar acceso a otras aplicaciones.

## Tecnologías

- API: C#, ASP.NET Core 8 (Minimal APIs), JWT Bearer, almacenamiento en memoria.
- Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit + OkHttp + Gson, ViewModel con estado observable.
