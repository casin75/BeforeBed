# 🌙 Before Bed

Diario nocturno al estilo BeReal: cada noche la app te avisa y respondes 3 preguntas sobre lo que has aprendido en el día, valoras tu ánimo y, si quieres, añades una foto. En el Diario ves todas tus noches y una gráfica de cómo de feliz has estado. Tiene modo claro y oscuro.

Proyecto de PMDM · 2º DAM · SAFA Nuestra Señora de los Reyes · Curso 2026-2027

**Tecnología:** Kotlin · Views/XML · Navigation · Room (SQLite) · SharedPreferences · WorkManager · Min SDK 26

## Estructura

```
com.casin75.beforebed
├── BeforeBedApp.kt        → crea la base de datos y las preferencias (una sola vez)
├── MainActivity.kt        → contenedor de pantallas + menú inferior
├── datos/                 → base de datos (Room) y preferencias
│   ├── Entrada, Pregunta, Respuesta, EntradaConRespuestas   (tablas)
│   ├── DiarioDao          → todas las consultas
│   ├── BaseDatos          → crea la base de datos con las 3 preguntas
│   └── Preferencias       → nombre y ajustes del aviso (SharedPreferences)
├── pantallas/
│   ├── login/             → LoginFragment
│   ├── inicio/            → InicioFragment (preguntas, racha y foto del día)
│   ├── diario/            → DiarioFragment, DetalleFragment, EntradaAdapter, GraficaAnimo
│   └── ajustes/           → AjustesFragment (aviso, hora, modo oscuro y nombre)
└── notificaciones/        → Avisos + AvisoWorker (aviso de cada noche)
```

## Reparto

| Parte | Responsable | Rama | Issue |
|---|---|---|---|
| Estructura, base de datos, Inicio, foto del día, revisión y merge | Elías Ponce Casín (EPC) | `feature/inicio-EPC`, `feature/foto-EPC` | #18, #20 |
| Login | Carlos Alberto Castillo (CAC) | `feature/login-CAC` | #19 |
| Diario + Detalle | Carlos Castillo Parras (CCP) | `feature/diario-CCP` | #21 |
| Ajustes + notificación nocturna | Manuel Poza Delgado (MPD) | `feature/ajustes-MPD` | #22 |

Las tareas están en la pestaña **Issues** del repositorio.

## Permisos

| Permiso | Dónde se pide | Para qué |
|---|---|---|
| `POST_NOTIFICATIONS` | Login (Android 13+) | Aviso de cada noche |
| `CAMERA` | Inicio, al pulsar "Hacer foto" | Foto del día (con FileProvider) |

## Cómo trabajar

```bash
git clone https://github.com/casin75/BeforeBed.git
git checkout -b feature/login          # tu rama
git pull origin main                   # antes de empezar cada día
git add .
git commit -m "Login: guardar nombre del usuario"
git push -u origin feature/login       # y abre un Pull Request a main
```

**Normas**
1. Cada uno trabaja **solo en su carpeta** de `pantallas/` y en sus layouts.
2. Nadie hace push directo a `main`: todo por **Pull Request**, que revisa y mergea Elías.
3. `AndroidManifest.xml`, los archivos de Gradle y `datos/` **solo los toca Elías**. Si necesitas algo, pídelo.
4. Textos en `strings.xml` con tu prefijo: `login_`, `inicio_`, `diario_`, `detalle_`, `ajustes_`.
5. Para leer o guardar datos:
   ```kotlin
   val app = requireActivity().application as BeforeBedApp
   app.dao     // entradas y preguntas (base de datos)
   app.prefs   // nombre y ajustes
   ```
