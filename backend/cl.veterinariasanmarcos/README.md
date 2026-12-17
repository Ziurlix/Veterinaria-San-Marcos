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
