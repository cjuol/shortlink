# Shortlink — QR personalizable (logo + colores)

Objetivo: permitir personalizar el código QR de cada enlace corto con un logo subido por el usuario y colores de frente/fondo, persistido por enlace. Rama `feat/qr` (worktree `shortlink-worktrees/qr`). Entrega: work-unit commits (sin push). Runner: `docker compose` + curl (sin Java/Maven local).

## Specs

- S1 — QR personalizable con **logo subido por el usuario** y **colores de frente/fondo**, persistido por enlace (elegido por el usuario: "Subir logo + colores").
- S2 — `POST /api/links` acepta `logo` (base64, opcional), `fgColor` y `bgColor` (`#RRGGBB`, opcionales). Default sin logo = negro sobre blanco.
- S3 — El logo se valida al crear: base64 válido, imagen decodificable (PNG/JPEG) y tamaño máximo (512 KB). Error → 400.
- S4 — `GET /api/links/{code}/qr` renderiza el QR con los colores guardados y superpone el logo centrado (con padding del color de fondo).
- S5 — Corrección de errores **H** (~30%) para tolerar el logo sin romper la lectura.
- S6 — UI: al crear un enlace se puede subir un logo y elegir colores; el QR mostrado refleja la personalización.

## Tasks

- T1 — S1,S2,S3 — Modelo de datos (columnas `logo`, `fg_color`, `bg_color` en Link) + `CreateLinkRequest` + validación de logo/color. Ruta: inline. — done.
- T2 — S4,S5 — QrService: renderizado con colores + overlay de logo + corrección H. Ruta: inline. — done.
- T3 — S2,S4 — API: `LinkController.create` y `QrController.qr` pasan la personalización; handler 400 para logo inválido. Ruta: inline. — done.
- T4 — S6 — UI: input de logo + selectores de color en el formulario de creación. Ruta: inline. — done.
- T5 — S1..S6 — README + verificación end-to-end (build Docker + curl con logo y colores). Ruta: inline. — done.

## Log

- L1 — 2026-12-11 — Pedido (verbatim): "Quiero que pueda usar distintos logos y demas".
- L2 — 2026-12-11 — Decisión (verbatim): "Subir logo + colores".
- L3 — 2026-12-11 — Contexto: QR base ya commiteado en `feat/qr` (72f9c46) con ZXing 3.5.3 (core + javase). Worktree aislado para no pisar al agente de analítica.
- L4 — 2026-12-11 — Diseño: logo como base64 en el request JSON (más simple que multipart para la UI actual), almacenado como `bytea` en Postgres. Colores `#RRGGBB` opcionales. Corrección H siempre (robusto con logo). Overlay ~22% del tamaño, con padding del color de fondo.
- L5 — 2026-12-11 — Verificación end-to-end (stack aislado puerto 8090): create sin personalización (QR b/n), con colores (`#3bf07e`/`#0a0e0c` → 2 colores exactos), con logo (píxel central = color del logo, overlay OK). Errores 400: color inválido, base64 inválido, no-imagen, logo >512 KB. Backward compatible (links existentes sin logo/color → b/n).
- L6 — 2026-12-11 — Commit: eac3826 (work-unit único, todos los T1..T5).
- L7 — 2026-12-11 — Previsualización en vivo: endpoint `POST /api/links/qr-preview` (stateless, reusa `QrService` + `LogoCodec` extraído de `LinkService`), y la UI lo llama con debounce al cambiar url/logo/colores. Lo que se ve es exactamente lo que genera el server.
