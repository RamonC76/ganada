# 가나다 — coreano como lengua materna

App Android (Kotlin + Jetpack Compose) que enseña coreano desde el hangul hasta C1 (≈ TOPIK 5급),
**sin traducción ni romanización**: el significado llega por imágenes, audio y contexto, como aprende un niño coreano.
La interfaz está solo en coreano y usa íconos.

## Abrir y ejecutar
1. Abrir la carpeta en Android Studio.
2. Ejecutar en un **teléfono real** (el micrófono y la escritura con el dedo se prueban mejor ahí).
3. El teléfono necesita:
   - **Voz coreana** del motor de texto a voz (Google TTS → instalar datos de voz → 한국어). Si falta, la pantalla de inicio muestra un aviso que lleva a instalarla.
   - **Internet en el primer arranque** para bajar el modelo de escritura a mano coreano de ML Kit (~20 MB). Después funciona sin conexión.
   - Reconocimiento de voz de Google con coreano (para los ejercicios de pronunciación).

## Avance y desbloqueo
- Los niveles (한글, 1급…5급) se pliegan; al entrar se abre el nivel en curso.
- **Nivel**: se abre cuando todas las unidades del nivel anterior tienen 80 o más en su prueba.
- **Unidad (subnivel)**: se abre al aprobar con 80 la anterior del mismo nivel. Las lecciones van en orden; la prueba se abre al terminarlas.
- Modo de prueba para desarrollo: en 설정, tocar 7 veces la línea "© … CorMen Data" abre todo (aparece un candado abierto). Otra vez 7 toques lo cierra.
- **내 기록** (pestaña inferior): puntos, racha, meta diaria, gráfica de 7 días, letras/palabras vistas, lecciones, unidades aprobadas y calificación de cada prueba.

## Puntos y ranking
| Acción | Puntos |
|---|---|
| Acierto a la primera / tras repetir | 10 / 5 |
| Pronunciación correcta (opcional) | +5 |
| Lección terminada / sin errores | +20 / +10 |
| Prueba aprobada / perfecta (solo la primera vez) | +50 / +50 |
| Racha: primera sesión del día | 5 × días seguidos (máx. 50) |

Meta diaria: 50 puntos. El ranking público (**순위**) muestra el top 10 de hoy, la semana, el mes y el año, con apodo (escrito en hangul con el teclado de la app). Los periodos se cortan con la hora del centro de México (`Leaderboard.ZONE`).

### Configurar Firebase (necesario para el ranking)
1. En https://console.firebase.google.com crea un proyecto y agrega una app Android con el paquete `com.cormen.ganada` (antes era `com.ganada.hangeul`; el código sigue en ese namespace). Si `google-services.json` no trae ese paquete, la app compila con el ranking sin conexión.
2. Descarga `google-services.json` y ponlo en `app/`. Sin ese archivo la app compila y funciona, pero el ranking muestra una nube tachada.
3. **Authentication** → Método de inicio de sesión → activa **Google** (elige un correo de asistencia).
   Luego, en **Configuración del proyecto → Tus apps → Ganada**, agrega la huella **SHA-1** de cada llave con la que firmes (debug: `./gradlew signingReport`; la de Play Console si publicas) y **vuelve a descargar `google-services.json`**: hasta entonces no trae el ID de cliente web y el botón de Google falla.
4. **Firestore Database** → crear (modo producción) y publicar las reglas de `firestore.rules` (pégalas en la consola o `firebase deploy --only firestore:rules`).

Leer el ranking no requiere sesión; para sumar puntos hay que iniciar sesión con Google (en el ranking solo se publica el apodo). Las reglas solo dejan a cada cuenta de Google escribir su propio registro, con puntos que solo suben (máx. 3000 por envío) y apodo de 2 a 10 caracteres. Como el cálculo de puntos ocurre en el teléfono, alguien con conocimientos podría inflar su puntaje; si el ranking se vuelve competitivo, conviene validar en el servidor con Cloud Functions o App Check.

## Práctica oral
Es opcional: se apaga en 설정 → 말하기 연습 (dejan de aparecer los ejercicios de pronunciación) y cada ejercicio oral tiene un botón para omitirlo sin penalización. Quien la hace gana +5 extra por acierto.

## Acerca de
Datos de la empresa (CorMen Data) en `AboutInfo.kt`. Falta llenar sitio web, correo y **URL del aviso de privacidad** (Google Play lo exige para apps que usan micrófono).

## Tipos de ejercicio
| Tipo | Qué hace | Respuesta |
|---|---|---|
| `intro` | Presenta letra/palabra con audio e imagen | — |
| `story` | Diálogo con audio por línea | — |
| `listen_choose` | Escuchar y elegir | toque |
| `listen_write` / `look_write` / `picture_write` | Escribir a mano en **lienzo en blanco, sin guía** | ML Kit Digital Ink (`ko`), se acepta si está entre los 3 mejores candidatos |
| `picture_choose` / `text_picture` / `sentence_choose` | Imagen↔palabra, frase con hueco | toque |
| `picture_type` / `listen_type` / `sentence_type` | Teclear | **Teclado 두벌식 propio**, sin letras latinas; nunca aparece el teclado del sistema |
| `speak` | Leer en voz alta | Reconocedor de voz ko-KR + similitud por jamo ≥ 0.8 (3 intentos). También puedes grabarte y escucharte |

Las **lecciones** repiten al final lo que se falla. Las **pruebas** dan una sola oportunidad por pregunta y siempre combinan escritura, audio y grabación (lo verifica `CurriculumTest`).

## Contenido
- `tools/generate_curriculum.py` genera `app/src/main/assets/curriculum.json`.
  Para agregar lecciones, edita el script y ejecuta `python tools/generate_curriculum.py`.
- Hecho: **한글 completo** (10 unidades: vocales, consonantes, aspiradas, tensas, vocales compuestas, sílabas y 받침) y **1급** con 5 unidades (인사, 이게 뭐예요?, 숫자, 가족, 뭐 해요?).
- Ruta planeada (aparece en el mapa con 🚧): resto de 1급, y de 2급 (A2) a 5급 (C1), 6 unidades por nivel.
- Una unidad con `"lessons": []` se muestra como planeada; en cuanto tenga lecciones se activa.

## Estructura
```
app/src/main/java/com/ganada/hangeul/
  hangul/Hangul.kt            autómata 두벌식, descomposición en jamos, similitud
  data/                       modelos del plan, carga del JSON, progreso
  audio/                      voz (TTS), reconocimiento de pronunciación, grabadora
  ink/HandwritingRecognizer   ML Kit Digital Ink
  ui/                         pantallas, teclado coreano, lienzo, ejercicios
```

## Pruebas
`gradlew testDebugUnitTest`: autómata de hangul y validación del plan (sin letras latinas, ids únicos, respuestas presentes y pruebas que mezclan los tres tipos).

## Pendiente / a validar en dispositivo
- Precisión del reconocedor con **jamos sueltos** (ㄱ, ㅏ): ML Kit está entrenado sobre todo con sílabas. Por eso las vocales se escriben como sílaba (아, 어). Si las consonantes sueltas fallan seguido, conviene cambiarlas a sílaba (가) o aceptar más candidatos.
- El reconocimiento de voz depende de Google y puede "corregir" hacia palabras comunes; se toma la mejor de 5 alternativas.
- Imágenes: hoy son emoji. Para niveles B1+ hará falta ilustración propia o más contexto escrito en coreano simple.

## Marca
La interfaz sigue la guía de CorMen Data en [`BRAND.md`](BRAND.md): tokens de color en `res/values/colors.xml` y `ui/theme/Color.kt`, títulos en Sora y texto en Inter (incluidas en `res/font/`), logos en `brand/logo/`.
