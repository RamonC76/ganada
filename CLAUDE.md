# 가나다 (Ganada)

App Android (Kotlin + Jetpack Compose) para aprender coreano sin traducción. Producto de CorMen Data. Ver [README.md](README.md).

El paquete instalado (`applicationId`) es `com.cormen.ganada`; el `namespace` y las carpetas del código siguen en `com.ganada.hangeul`.

## Brand (CorMen Data)
Visual identity lives in `BRAND.md` (logo, colors, typography only). Follow it for every UI.
- Use the color tokens (`res/values/colors.xml` / `ui/theme/Color.kt`); never hard-code hex values in screens.
  Screens may use the semantic roles in `Color.kt` (`Primary`, `Accent`, `Good`, `Bad`, `Muted`, `Line`, `Ink`, `Paper`), which map to brand tokens.
- Headings: Sora. Body/labels: Inter. Fonts are bundled in `res/font/`; do not use downloadable fonts. Sora/Inter have no hangul glyphs: Korean text falls back to the system Korean font.
- Logo: use `ic_logo_icon` (vector) and `brand/logo/*.svg`; never recolor or distort it.
- Launcher icon: CorMen chip with the syllable 가 inside (white ㄱ/ㅏ, coral stroke), adaptive + monochrome in `res/drawable/ic_launcher_*.xml`.
- Do not add the general corporate imagery (flyers, cards, social pieces) to the app.
