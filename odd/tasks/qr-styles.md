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
- S9 — **Validación al crear**: rasteriza el SVG a tamaño de descarga y decodifica con ZXing, comprobando que devuelve exactamente la URL corta. Una sola vez (no en cada descarga).
- S10 — **Fallback artístico**: si la variante completa no se lee, prueba la conservadora (centro + cruz conservan el bit, solo las 4 esquinas reproducen la imagen). Si tampoco, avisa y ofrece el clásico, sin cambiar el estilo en silencio. Preview final y descarga muestran la misma variante validada.
- S11 — `qrStatus` en el response: `ok` | `conservative` | `invalid`.

## Tasks

- T1 — S1 — Refactor: `QrEncoder` (encode → matriz + versión) + `FunctionalZones` (máscara de zonas funcionales por versión). Ruta: inline. — done.
- T2 — S2,S3 — `SvgQrRenderer` con `classic` y `marca` (redondeado + logo centrado + color). Ruta: inline. — done.
- T3 — S4 — `SvgQrRenderer` estilo `artistico` (semitono 3×3). Ruta: inline. — done.
- T4 — S5,S6,S8 — API: `style` en `Link`/`CreateLinkRequest`/`QrPreviewRequest`; salida SVG en `QrController` + preview; margen 4 módulos. Ruta: inline. — done.
- T5 — S7 — Tests: rasterizar SVG (Batik) → decodificar (ZXing), varias URLs/logos. QR de ejemplo por estilo. Ruta: inline. — done.
- T6 — S9,S10,S11 — Validación: `QrDecoder` + `QrValidationService` (variante conservadora) + `qrVariant`/`qrValid` en `Link` + `qrStatus` en response. Ruta: inline. — done.

## Log

- L1 — 2026-12-11 — Pedido (verbatim): "Implementa QR personalizados en mi acortador de enlaces … en el estilo artístico, el logo se mezcla con la cuadrícula, no queda pegado encima como una pegatina."
- L2 — 2026-12-11 — Estado previo: `QrService` acopla encode+render a PNG; logo como pegatina; `MARGIN=1`.
- L3 — 2026-12-11 — Diseño: salida **SVG** (`image/svg+xml`), tamaño fijo de descarga 512px, `viewBox` en unidades de módulo. `Encoder.encode` da la matriz pura + `version` (necesaria para la máscara funcional). Batik (test) rasteriza SVG→PNG; ZXing `QRCodeReader` decodifica.
- L4 — 2026-12-11 — Fase A (marca) y Fase B (artístico), reutilizando la misma matriz.
- L5 — 2026-12-11 — Gotcha: `ByteMatrix` está en `com.google.zxing.qrcode.encoder` (no `common`) en ZXing 3.5.3. Batik necesita `xlink:href` en `<image>`.
- L6 — 2026-12-11 — Gotcha crítico: renderizar con viewBox en unidades de módulo (escala no entera → 12.49 px/módulo) hacía que Batik suavizara y la decodificación fallara (FormatException en versiones ≥4). Fix: rejilla de submódulos con SCALE=3 y coordenadas enteras + `shape-rendering="crispEdges"`.
- L7 — 2026-12-11 — Verificación: `mvn test` verde (3 tests: 9 combos url×estilo + 4 combos logo×estilo, todos decodifican la misma URL). End-to-end: endpoint devuelve `image/svg+xml`. QRs de ejemplo en `odd/qr-examples/`.
- L8 — 2026-12-11 — Commit: 36a2839 (feature completa, T1..T5).
- L9 — 2026-12-11 — Validación al crear: `QrDecoder` (Batik rasterize + ZXing decode, extraído a main), `QrValidationService` (full → conservative → invalid), `qrVariant`/`qrValid` en `Link` (columna `qr_valid boolean not null default true` para no romper la migración con datos existentes), `qrStatus` en `LinkResponse`. Batik pasó a scope compile.
- L10 — 2026-12-11 — La variante completa decodifica incluso logos agresivos (sólido oscuro, damero), así que el fallback rara vez se dispara con logos reales. Las 3 ramas (full / solo-conservative / ninguna) se testean con un `QrDecoder` mockeado (determinista) + un test de integración real.
- L11 — 2026-12-11 — Gotcha: `ddl-auto: update` con columna `boolean not null` nueva falla en tablas con filas existentes; hace falta `default true`. Requisito 4: solo la UI consume `/qr` (ya adaptada a SVG), sin consumidores de PNG.
- L12 — 2026-12-11 — Commit: 964d4f4 (validación + fallback, T6).
- L13 — 2026-12-11 — Unión con auth/usuarios: el otro agente commiteó `1e898d1` (usuarios por invitación + aislamiento de enlaces) y `2b134ab` (UI auth) **encima** del merge QR (`2e0ebee`), así que la unión ya está en `main`. `LinkController.create/list/update/delete` combinan estilos/validación QR con `currentUser(principal)`.
- L14 — 2026-12-11 — Regresión de integración detectada: `SecurityConfig` exige JWT para `/api/**`, pero `GET /api/links/{code}/qr` lo consume la UI vía `<img src>` (sin header) y es un artefacto público. Fix: `requestMatchers(HttpMethod.GET, "/api/links/*/qr").permitAll()` antes de `/api/**`, sin tocar el resto. `qr-preview` sigue autenticado (la UI envía token).
