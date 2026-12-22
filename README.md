# 🌙 Digital Detox

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose (Material Design 3)** orientada a mejorar el descanso y reducir el uso del teléfono mediante sesiones de desconexión monitoreadas, gamificación y personalización en tiempo real.

---

## 📱 Funcionalidades Principales

- **Monitoreo de Sesiones en Segundo Plano:**
  - Temporizador circular animado para ciclos de desconexión de **8 horas**.
  - `Foreground Service` con detección de desbloqueo de pantalla (`ACTION_USER_PRESENT`) para supervisar el progreso en tiempo real.
  - Soporte para **Modo Estricto** (detiene la sesión al desbloquear) y **Modo Flexible** (ventana de gracia de 30 segundos usando Escudos).
- **Sistema de Progresión y Gamificación:**
  - Ganancia de experiencia (XP), subida de niveles, rachas diarias, escudos y logros desbloqueables.
  - Diálogos de celebración y respuesta háptica en interacciones clave.
- **Perfil Personalizable en Tiempo Real:**
  - Selección de **Iconos**, **Marcos de Prestigio** y **Títulos Épicos** mediante un panel desplegable (`ModalBottomSheet`) con carrusel horizontal e indicador de desplazamiento.
  - Sincronización inmediata entre la pantalla de **Perfil** y la tarjeta resumen de **Inicio** (`AvatarDashboardCard`).
- **Estadísticas y Recordatorios:**
  - Resumen de noches completadas, mejor racha y gráfica semanal dibujada con `Canvas`.
  - Recordatorio nocturno configurable con notificaciones locales programadas mediante **WorkManager**.
- **Configuración Global:**
  - **Modo Claro / Modo Oscuro** con switch animado Sol/Luna aplicado al instante sin reiniciar la aplicación.
  - Control de volumen del 1 al 100.
  - Persistencia local ligera con **Jetpack DataStore (Preferences)**.

---

## 🛠️ Tecnologías y Arquitectura

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material Design 3
- **Arquitectura:** MVVM (Model-View-ViewModel)
- **Estado y Reactividad:** Kotlin Coroutines & `StateFlow`
- **Persistencia:** Jetpack DataStore (Preferences)
- **Trabajo en Segundo Plano:** Foreground Service & WorkManager
- **Navegación:** `ModalNavigationDrawer`

---

## 📂 Estructura General del Proyecto

```text
app/src/main/java/com/tuusuario/digitaldetox/
├── data/               # Repositorios y persistencia con Jetpack DataStore
├── model/              # Modelos de estado (AvatarState, AvatarOption, títulos, logros)
├── service/            # Foreground Service de monitoreo y Workers de notificaciones
├── ui/
│   ├── components/     # Componentes reutilizables (tarjetas, indicadores, diálogos)
│   ├── screens/        # Pantallas (Inicio, Perfil, Estadísticas, Configuración)
│   └── theme/          # Colores, tipografía y soporte dinámico Claro/Oscuro
├── viewmodel/          # ViewModels (lógica de negocio y StateFlow)
└── MainActivity.kt     # Punto de entrada y contenedor principal
```
