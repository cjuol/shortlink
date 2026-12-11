# Shortlink

Acortador de URLs con analítica de clicks, construido como sistema **event-driven**.

Cada vez que un enlace corto se resuelve, el productor publica un evento `click`
en RabbitMQ. Un consumidor Python lo agrega en PostgreSQL por día y por referrer,
y una API de lectura expone las métricas.

## Arquitectura

```
cliente ──GET /{code}──▶ producer (Spring Boot) ──publica ClickEvent──▶ RabbitMQ
                            │                                            │
                            └── redirige a la URL original            consumer (Python)
                                                                         │
                                          PostgreSQL ◀──── agrega por día/referrer ──┘
```

- **producer/** — Spring Boot 4 / Java 21. Crea enlaces, redirige y publica eventos.
- **consumer/** — Python (pika). Consume eventos y hace upsert de agregados.
- **postgres** — enlaces + agregados de clicks.
- **rabbitmq** — transporte de eventos.

## Endpoints

| Método | Ruta                        | Descripción                              |
|--------|-----------------------------|------------------------------------------|
| POST   | `/api/links`                | Crea un enlace corto `{"url": "...", "logo": "<base64>", "fgColor": "#RRGGBB", "bgColor": "#RRGGBB", "style": "classic\|marca\|artistico"}` (opcionales; `style` por defecto `classic`) |
| GET    | `/{code}`                   | Redirige y emite un evento de click      |
| GET    | `/api/links/{code}/stats`   | Métricas: total, por día, hora, referrer, dispositivo, navegador y país |
| GET    | `/api/links/{code}/qr`      | Código QR del enlace (SVG). **Público** (sin JWT): se carga con `<img src>` y solo reproduce la URL corta, que ya redirige pública |
| POST   | `/api/links/qr-preview`     | Previsualiza un QR (SVG) sin guardar `{"data": "...", "logo": "<base64>", "fgColor": "#RRGGBB", "bgColor": "#RRGGBB", "style": "..."}` |

## Estilos de QR

Tres estilos, con la misma URL corta codificada (ZXing, corrección H):

- **clásico** (default): módulos cuadrados.
- **marca**: módulos de datos redondeados + logo centrado (opcional) + color.
- **artístico**: logo integrado por semitono (cada módulo de datos en 3×3; el centro conserva el bit, los 8 submódulos reproducen la imagen).

El QR se sirve como **SVG** (`image/svg+xml`) con margen limpio de 4 módulos. QRs de ejemplo por estilo en `odd/qr-examples/` (regenerables con `mvn test`).

Al crear un enlace se **valida** el QR: se rasteriza el SVG a tamaño real de descarga y se decodifica con ZXing, comprobando que devuelva exactamente la URL corta (una sola vez, no en cada descarga). Si el artístico no se lee, se prueba la variante conservadora (menos peso de la imagen). El response incluye `qrStatus`: `ok`, `conservative` (solo lee la variante conservadora) o `invalid` (no se lee; la UI avisa y ofrece el clásico, sin cambiar el estilo en silencio).

## Ejecutar localmente

```sh
docker compose up --build
```

- API: `http://localhost:8080`
- RabbitMQ management UI: `http://localhost:15672` (shortlink / shortlink)

```sh
# crear un enlace (QR personalizable: logo base64 + colores opcionales)
curl -X POST http://localhost:8080/api/links \
  -H 'Content-Type: application/json' \
  -d '{"url": "https://example.com", "fgColor": "#3bf07e", "bgColor": "#0a0e0c"}'

# resolverlo (redirige y cuenta el click)
curl -i http://localhost:8080/CODIGO

# ver métricas
curl http://localhost:8080/api/links/CODIGO/stats
```

## Configuración

El productor y el consumidor se configuran por variables de entorno
(ver `docker-compose.yml`): conexión a Postgres, RabbitMQ y URL base.
