# Shortlink — estilos de QR (clásico, marca, artístico)

Objetivo: separar la codificación (ZXing → matriz lógica) del renderizado (SVG) y añadir dos estilos al selector — **marca** (módulos redondeados + color + logo centrado) y **artístico** (logo integrado por semitono) — conservando el clásico como opción por defecto. Rama `feat/qr` (worktree `shortlink-worktrees/qr`). Runner: `docker` + `mvn test` (sin Java/Maven local).

## Specs

- S1 — ZXing genera la **matriz lógica** (una celda por módulo, sin escalado, `Encoder.encode` con `MARGIN=0`); un **renderizador SVG** la dibuja. Misma matriz para los tres estilos.
- S2 — Tres estilos: **clásico** (cuadrados, default), **marca** (módulos de datos redondeados, color oscuro configurable, logo centrado opcional) y **artístico** (logo por semitono).
- S3 — **Marca**: datos redondeados + logo pequeño centrado (se ajusta si rompe lectura). Zonas funcionales intactas.
- S4 — **Artístico**: cada módulo de datos se divide en 3×3; el centro conserva el valor lógico con alto contraste y los 8 submódulos reproducen la imagen. Trabaja también los módulos claros. Zonas funcionales (finder+separadores, alineación, timing, formato/versión) intactas.
- S5 — Mismo renderizador para preview y descarga. Margen limpio de **4 módulos por lado**. Corrección H para estilos con imagen (sin tapar % fijo a ciegas).
- S6 — Reutiliza el flujo de imágenes (logo `bytea`, `LogoCodec`); acepta PNG/JPEG; no incrusta SVG sin sanear.
- S7 — Los tres estilos decodifican la misma URL corta. Tests rasterizan el SVG a tamaño de descarga y lo vuelven a decodificar (varias longitudes, logos claros/oscuros). QR de ejemplo por estilo para cámara real; distinguir pruebas automáticas de las pendientes en móvil.
- S8 — No cambia redirecciones ni rompe la API (endpoints create/redirect/stats intactos; `style` es aditivo). Clásico por defecto.

## Tasks

- T1 — S1 — Refactor: `QrEncoder` (encode → matriz + versión) + `FunctionalZones` (máscara de zonas funcionales por versión). Ruta: inline. — done.
- T2 — S2,S3 — `SvgQrRenderer` con `classic` y `marca` (redondeado + logo centrado + color). Ruta: inline. — done.
- T3 — S4 — `SvgQrRenderer` estilo `artistico` (semitono 3×3). Ruta: inline. — done.
- T4 — S5,S6,S8 — API: `style` en `Link`/`CreateLinkRequest`/`QrPreviewRequest`; salida SVG en `QrController` + preview; margen 4 módulos. Ruta: inline. — done.
- T5 — S7 — Tests: rasterizar SVG (Batik) → decodificar (ZXing), varias URLs/logos. QR de ejemplo por estilo. Ruta: inline. — done.

## Log

- L1 — 2026-12-11 — Pedido (verbatim): "Implementa QR personalizados en mi acortador de enlaces … en el estilo artístico, el logo se mezcla con la cuadrícula, no queda pegado encima como una pegatina."
- L2 — 2026-12-11 — Estado previo: `QrService` acopla encode+render a PNG; logo como pegatina; `MARGIN=1`.
- L3 — 2026-12-11 — Diseño: salida **SVG** (`image/svg+xml`), tamaño fijo de descarga 512px, `viewBox` en unidades de módulo. `Encoder.encode` da la matriz pura + `version` (necesaria para la máscara funcional). Batik (test) rasteriza SVG→PNG; ZXing `QRCodeReader` decodifica.
- L4 — 2026-12-11 — Fase A (marca) y Fase B (artístico), reutilizando la misma matriz.
- L5 — 2026-12-11 — Gotcha: `ByteMatrix` está en `com.google.zxing.qrcode.encoder` (no `common`) en ZXing 3.5.3. Batik necesita `xlink:href` en `<image>`.
- L6 — 2026-12-11 — Gotcha crítico: renderizar con viewBox en unidades de módulo (escala no entera → 12.49 px/módulo) hacía que Batik suavizara y la decodificación fallara (FormatException en versiones ≥4). Fix: rejilla de submódulos con SCALE=3 y coordenadas enteras + `shape-rendering="crispEdges"`.
- L7 — 2026-12-11 — Verificación: `mvn test` verde (3 tests: 9 combos url×estilo + 4 combos logo×estilo, todos decodifican la misma URL). End-to-end: endpoint devuelve `image/svg+xml`. QRs de ejemplo en `odd/qr-examples/`.
- L8 — 2026-12-11 — Commit: 36a2839 (feature completa, T1..T5).
