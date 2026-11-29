# F4A Backend

API monolítica para la tienda F4A. Un único Spring Boot sirve la API REST y usa PostgreSQL en Neon.

## Arquitectura CMRS

Código principal en `src/main/java/F4A/web`:

- `Controller/`: endpoints REST y DTO de entrada/salida.
- `Model/`: entidades JPA; separadas en `autenticacion` y `catalogo`.
- `Repository/`: acceso a datos Spring Data JPA.
- `Service/`: lógica de negocio y seguridad.
- `configuracion/`: configuración transversal de Spring Security, OpenAPI y datasource.
- `WebApplication.java`: punto de entrada del monolito.

Las carpetas agrupan por capa, con subpaquetes por dominio. No son microservicios.

## Catálogo y CRUD

- `/api/v2/products`
- `/api/v2/categories`
- `/api/v2/platforms`
- `/api/v2/countries`
- `/api/v2/activation-regions`

Los `GET` del catálogo son públicos, para que un visitante pueda ver la tienda sin cuenta. Las operaciones de escritura (`POST`, `PUT`, `DELETE`) requieren JWT de `ADMIN`.

Cada producto tiene `precio`, `stock` y `esOferta`. `data.sql` siembra de forma idempotente roles, categorías, plataformas, países, regiones y nueve productos de ejemplo.

## Imágenes de productos

- Subir: `POST /api/v2/products/{productId}/images`, `multipart/form-data`, campo `archivo`.
- Leer: `GET /api/v2/products/{productId}/images/{imageId}`.
- Eliminar: `DELETE /api/v2/products/{productId}/images/{imageId}`.
- Formatos aceptados: JPEG, PNG y WebP; máximo 2 MB por archivo.

Por la región actual de Neon, las imágenes se guardan como `bytea` en PostgreSQL. Es adecuado para la entrega académica y archivos pequeños; para una tienda en producción conviene migrarlas a almacenamiento de objetos S3-compatible.

## Disponibilidad

`GET /health` devuelve `200 {"status":"UP"}` si el proceso está vivo. Configura Render con Health Check Path `/health`. UptimeRobot puede monitorizar `https://f4a-backend.onrender.com/health`; el monitor se crea en UptimeRobot, fuera del repositorio. El chequeo informa disponibilidad, pero no garantiza que Render o Neon nunca fallen.

## Configuración y ejecución

La app lee `.env` y `.env.local`. Variables requeridas:

- `DATABASE_URL`: URI PostgreSQL de Neon.
- `JWT_SECRET`: clave aleatoria de al menos 32 bytes.
- `JWT_EXPIRATION_SECONDS`: opcional; valor por defecto `3600`.

```bash
./mvnw spring-boot:run
```

### PostgreSQL local (opcional)

`docker-compose.yml` levanta un PostgreSQL 17 en el puerto `5444` con las mismas credenciales de referencia que se usaron para configurar Neon. No lo usa Render ni es necesario para desplegar; sirve como entorno local equivalente cuando no se quiere depender de la nube.

```bash
docker compose up -d
```

Requiere `POSTGRES_DB`, `POSTGRES_USER` y `POSTGRES_PASSWORD` en el entorno.

Swagger: `/swagger-ui/index.html`. Los roles `ADMIN`, `CLIENTE` y `VENDEDOR` se inicializan idempotentemente desde `src/main/resources/data.sql`.
