# Veterinaria San Marcos - Backend

Este backend está desarrollado con Spring Boot. Expone la API REST que usa el frontend para las cuentas, citas y pagos, y guarda la información en PostgreSQL.

## Requisitos

- Java 21 o superior
- Acceso a la base de datos PostgreSQL configurada para el proyecto

## Iniciar el backend

Desde este directorio, ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda disponible normalmente en `http://localhost:8080`. La configuración local de la aplicación está en `src/main/resources/application.properties`. Si la conexión a la base de datos no está disponible, Spring Boot no podrá iniciar correctamente.

Para sobrescribir valores de configuración sin editar ese archivo, se pueden definir variables de entorno antes de iniciar la aplicación. Por ejemplo, en PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = '<url JDBC de PostgreSQL>'
$env:SPRING_DATASOURCE_USERNAME = '<usuario>'
$env:SPRING_DATASOURCE_PASSWORD = '<contraseña>'
$env:JWT_SECRET = '<clave aleatoria de al menos 32 bytes>'
.\mvnw.cmd spring-boot:run
```

No agregues contraseñas reales a este README ni las compartas en repositorios públicos.

## Cuentas y permisos

- El registro público crea cuentas con el rol `CLIENTE`; el usuario no elige su rol.
- Los clientes pueden crear y consultar sus propias citas.
- Los vendedores pueden consultar la agenda en modo de solo lectura.
- Los administradores pueden consultar la agenda, gestionar citas y asignar roles desde la aplicación.
- El primer administrador debe habilitarse directamente en la base de datos. Después, puede asignar los roles desde la sección de administración.

### Cuenta de administrador

| Correo | Contraseña |
|---|---|
| `Admin@test.com` | `111111` |

## Agenda y citas

La agenda del personal muestra primero las citas recientes y permite avanzar por páginas. Sus filtros son independientes: se puede buscar solo por correo, mascota, día o servicio, o combinar varios. El correo se busca de forma exacta; el nombre de mascota y el servicio admiten coincidencias parciales. La fecha se presenta como `dd/mm/aaaa`.

Cada cita incluye su estado de pago. La aplicación lo actualiza cuando Transbank confirma el pago; actualmente, no hay una acción en la agenda para registrar un pago presencial.

## Rutas principales

Todas las rutas de la API comienzan con `/api/v1`:

| Ruta | Uso |
|---|---|
| `/auth/registro` y `/auth/login` | Crear cuenta e iniciar sesión |
| `/citas` | Consultar las citas propias y crear citas |
| `/citas/agenda` | Consultar y filtrar la agenda como vendedor o administrador |
| `/citas/ocupadas` | Consultar horarios ocupados |
| `/usuarios` | Buscar usuarios como administrador |
| `/usuarios/{id}/rol` | Cambiar el rol de una cuenta como administrador |
| `/pagos/iniciar` y `/pagos/confirmar` | Iniciar y confirmar pagos con Transbank |

Swagger muestra los parámetros, respuestas y requisitos de autenticación de cada ruta:

<http://localhost:8080/swagger-ui/index.html#/>

## Pruebas

Para ejecutar las pruebas del backend:

```powershell
.\mvnw.cmd test
```

## Transbank

La aplicación usa el ambiente de integración de Transbank para las pruebas. Las tarjetas y credenciales de prueba están documentadas en el README del frontend. Este ambiente no procesa pagos reales.

Los pagos reales están desactivados de forma predeterminada. Su habilitación requiere credenciales oficiales de producción, `TRANSBANK_ENVIRONMENT=production`, `TRANSBANK_PRODUCTION_ENABLED=true` y una URL HTTPS pública de retorno. Las credenciales deben guardarse fuera del repositorio.


# Veterinaria San Marcos - Frontend

Este es el sitio web de la Clínica Veterinaria San Marcos. Desde aquí se pueden revisar los servicios, crear una cuenta, agendar citas y realizar pagos en línea.

## Qué se puede hacer

- Registrarse e iniciar sesión.
- Como cliente, solicitar, revisar, editar o cancelar las propias citas.
- Pagar una cita en línea mediante Transbank Webpay Plus, en ambiente de integración.
- Como vendedor, consultar la agenda completa en modo de solo lectura.
- Como administrador, consultar y gestionar citas, buscar usuarios y cambiar sus roles.
- En la agenda del personal, ver primero las citas recientes y avanzar por páginas. Los filtros son opcionales: correo del cliente, mascota, día o categoría/servicio.
- Revisar si una cita figura como pagada o pendiente. El estado se actualiza con la confirmación de Transbank; los pagos presenciales no se registran desde la aplicación.

El filtro de día usa el formato chileno `dd/mm/aaaa`. Para el servicio se puede elegir una categoría completa o un servicio específico del catálogo.

## Tecnologías

- React y Vite
- React Router
- Bootstrap
- Flatpickr para seleccionar fechas
- Vitest y Testing Library para pruebas unitarias
- Playwright para pruebas de extremo a extremo

## Requisitos

- Node.js y npm
- Backend en ejecución para las funciones conectadas a la API

## Instalación y ejecución

Desde este directorio:

```bash
npm install
npm run dev
```

Vite muestra la dirección local en la terminal; normalmente es `http://localhost:5173`.

## Dirección de la API

Por defecto, el frontend se conecta a `http://localhost:8080/api/v1`. Para usar otra dirección, crea un archivo `.env.local` en este directorio:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Incluye el prefijo `/api/v1` y reinicia Vite después de cambiarlo. Las variables `VITE_*` se pueden ver desde el navegador: no guardes contraseñas ni claves secretas en ellas.

La configuración para iniciar el backend está en [`backend/cl.veterinariasanmarcos/README.md`](../../backend/cl.veterinariasanmarcos/README.md).

## Credenciales de administrador

| Correo | Contraseña |
|---|---|
| `Admin@test.com` | `111111` |

## Datos de prueba de Transbank

Estas tarjetas se usan únicamente en el ambiente de integración:

| Resultado | Número de tarjeta | CVV | Expiración |
|---|---|---|---|
| Aprobación | `4051 8856 0044 6623` | `123` | Cualquier fecha futura |
| Rechazo | `5186 0595 5959 0568` | `123` | Cualquier fecha futura |

Credenciales de prueba de Transbank:

- **RUT:** `11.111.111-1`
- **Clave:** `123`

No son datos para procesar pagos reales.

## Pruebas y compilación

```bash
npm test
npm run test:coverage
npm run test:e2e
npm run lint
npm run build
```

Playwright inicia Vite automáticamente en el puerto `4173` al ejecutar las pruebas de extremo a extremo. La compilación de producción queda en `dist/`; puedes revisarla localmente con `npm run preview`.

## API

Con el backend iniciado, los endpoints y sus permisos se pueden consultar en Swagger:

<http://localhost:8080/swagger-ui/index.html#/>

## Estructura principal

```text
src/
├── components/   Componentes y ventanas de la interfaz
├── context/      Estado compartido de la aplicación
├── data/         Catálogos utilizados por la interfaz
├── pages/        Páginas principales
└── service/      Comunicación con la API
```
