# Mobilador Free Fire (Prototipo base)

Este repositorio ya incluye:

- `:core` con lógica de sensibilidad, inyector 40ms, perfiles por arma y modelo de overlay.
- `:app` Android (Jetpack Compose) lista para abrir en Android Studio y presionar **Run**.

## Módulos

- `core/`: dominio reutilizable.
- `app/`: demo Android para probar sliders X/Y, perfiles y flush del inyector.

## Cómo abrir y ejecutar

1. Abre Android Studio > **Open** > selecciona esta carpeta.
2. Espera el Gradle Sync.
3. Selecciona configuración `app`.
4. Conecta tu teléfono o abre un emulador.
5. Presiona **Run**.

Guía detallada: `docs/ANDROID_STUDIO_SETUP.md`.

## Nota

Esta demo es para validación técnica y UI. Las funciones de inyección real deben implementarse respetando políticas de Android, permisos y términos de uso.
