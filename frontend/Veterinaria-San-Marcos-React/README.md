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
