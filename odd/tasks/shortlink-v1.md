# Shortlink — acortador de URLs con analítica event-driven

Objetivo: servicio event-driven de acortamiento de URLs con analítica de clicks, para el portfolio. Producer Spring Boot (Java 21) publica eventos `click` a RabbitMQ; consumer Python agrega en PostgreSQL; API de lectura expone métricas. Rama `main`. Entrega: work-unit commits (sin push inicial). Runner: `docker compose` + tests.

## Specs

- S1 — Sistema **event-driven** (elegido por el usuario). Productor publica eventos, consumidor los procesa de forma asíncrona.
- S2 — Consumer en **Python** (elegido por el usuario), con pika.
- S3 — Dominio **URL shortener + analytics** (elegido por el usuario): crear enlace corto, redirigir, y en cada redirección emitir un evento de click que se agrega en métricas por día/referrer/user-agent.
- S4 — Producer en **Spring Boot 3 / Java 21**: `POST /api/links` (crear), `GET /{code}` (redirigir + publicar evento), `GET /api/links/{code}/stats` (métricas agregadas).
- S5 — Persistencia en **PostgreSQL** (enlaces + agregados de clicks). Mensajería en **RabbitMQ** (evento `click`).
- S6 — Demo reproducible con **Docker Compose** (producer + consumer + rabbitmq + postgres), desplegable en el VPS.
- S7 — Sin inventar datos: nombres, credenciales de demo y textos propios del proyecto.

## Tasks

- T1 — S4,S6 — Esqueleto: repositorio, Docker Compose (postgres + rabbitmq), scaffolding Spring Boot compilable en Docker. Ruta: inline. Commit: c7c725a — done.
- T2 — S3,S4 — Producer: crear enlace, redirigir + publicar evento click, tests. Ruta: inline. Commit: c7c725a — done.
- T3 — S2,S3,S5 — Consumer Python (pika): consumir, agregar por día/referrer/UA, persistir, tests. Ruta: inline. Commit: c7c725a — done.
- T4 — S4,S5 — API de lectura (stats por enlace). Ruta: inline. Commit: c7c725a — done.
- T5 — S6,S7 — Integración end-to-end, README, deploy a VPS. Ruta: inline. Commit: a29f9e7 — done (deploy en https://shortlink.cjuol.es).

## Log

- L1 — 2026-12-11 — Pedido (verbatim): "Vamos a empezar con proyectos para rellenar el portfolio" → crear proyectos nuevos.
- L2 — 2026-12-11 — Decisión (verbatim): "Sistema event-driven".
- L3 — 2026-12-11 — Decisión (verbatim): "Python (recomendado)" para el consumer.
- L4 — 2026-12-11 — Decisión (verbatim): "URL shortener + analytics" como dominio.
- L5 — 2026-12-11 — Entorno: sin Java/Maven local; build del producer en Docker (Maven + Temurin 21). Python 3.14 local. Docker 28 + Compose 2.40.
- L6 — 2026-12-11 — Gotchas Spring Boot 4.2: starter AMQP renombrado (`spring-boot-starter-rabbitmq`), Jackson 2 añadido explícito + jsr310 para `Instant`. Ver end-to-end OK (302 + agregación por día/referrer). Commit c7c725a.
- L7 — 2026-12-11 — UI web añadida (commit a29f9e7) + consumer con retry. Deploy en VPS: https://shortlink.cjuol.es (Cloudflare proxied → nginx → 127.0.0.1:8095), cert letsencrypt separado.
