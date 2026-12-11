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
| POST   | `/api/links`                | Crea un enlace corto `{"url": "...", "logo": "<base64>", "fgColor": "#RRGGBB", "bgColor": "#RRGGBB"}` (logo y colores opcionales) |
| GET    | `/{code}`                   | Redirige y emite un evento de click      |
| GET    | `/api/links/{code}/stats`   | Métricas: total, por día, hora, referrer, dispositivo, navegador y país |
| GET    | `/api/links/{code}/qr`      | Código QR (PNG) del enlace corto         |
| POST   | `/api/links/qr-preview`     | Previsualiza un QR (PNG) sin guardar `{"data": "...", "logo": "<base64>", "fgColor": "#RRGGBB", "bgColor": "#RRGGBB"}` |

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
