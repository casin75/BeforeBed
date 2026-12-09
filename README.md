# 🌙 Before Bed

Diario nocturno al estilo BeReal: cada noche la app te avisa y respondes 3 preguntas sobre lo que has aprendido en el día, valoras tu ánimo y, si quieres, añades una foto.

Proyecto de PMDM · 2º DAM · SAFA Nuestra Señora de los Reyes · Curso 2026-2027

**Tecnología:** Kotlin · Views/XML · Navigation · Room (SQLite) · SharedPreferences · WorkManager · Min SDK 26

## Estructura

```
com.casin75.beforebed
├── BeforeBedApp.kt        → crea la BD, el repositorio y las preferencias (una sola vez)
├── MainActivity.kt        → contenedor de pantallas + menú inferior
├── data/
│   ├── model/             → Entrada, Respuesta, Pregunta, EntradaConRespuestas
│   ├── db/                → AppDatabase, EntradaDao, PreguntaDao
│   ├── prefs/             → PrefsManager (usuario y ajustes)
│   └── repo/              → EntradaRepository (lo que usan las pantallas)
├── ui/
│   ├── login/             → LoginFragment
│   ├── inicio/            → InicioFragment
│   ├── diario/            → DiarioFragment, DetalleFragment, adapter/
│   └── ajustes/           → AjustesFragment
└── notificaciones/        → aviso de cada noche
```

## Reparto

| Parte | Responsable | Rama |
|---|---|---|
| Estructura, base de datos, revisión y merge | Elías Ponce | `main` |
| Login | _por asignar_ | `feature/login` |
| Inicio (preguntas del día) | _por asignar_ | `feature/inicio` |
| Diario + Detalle | _por asignar_ | `feature/diario` |
| Ajustes + notificación | _por asignar_ | `feature/ajustes` |

Las tareas están en la pestaña **Issues** / **Projects** del repositorio.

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
1. Cada uno trabaja **solo en su carpeta** de `ui/` y en sus layouts.
2. Nadie hace push directo a `main`: todo por **Pull Request**, que revisa y mergea Elías.
3. `AndroidManifest.xml`, los archivos de Gradle y `data/` **solo los toca Elías**. Si necesitas algo, pídelo.
4. Textos en `strings.xml` con tu prefijo: `login_`, `inicio_`, `diario_`, `detalle_`, `ajustes_`.
5. Para leer o guardar datos usa siempre el repositorio:
   ```kotlin
   val app = requireActivity().application as BeforeBedApp
   app.repository   // entradas y preguntas
   app.prefs        // usuario y ajustes
   ```
