# Cómo importar y probar en Android Studio (ya con módulo `app`)

## Requisitos

- Android Studio reciente.
- JDK 17 o 21 (recomendado 21 en IDE).
- SDK Android 34 instalado.

## Abrir proyecto

1. Android Studio > **Open**.
2. Selecciona carpeta `musictu`.
3. Espera el sync de Gradle.

## Ejecutar la app

1. En la barra superior, elige configuración **app**.
2. Elige emulador o dispositivo físico.
3. Presiona **Run**.

## Qué vas a ver

Pantalla demo con:

- Slider X/Y (rango 0.01..10.0).
- Botón “Aplicar sensibilidad”.
- Selector de arma + botón “Aplicar perfil”.
- Simulación de inyector por lotes con “Simular flush”.

## Si algo falla en sync

- `File > Settings > Build Tools > Gradle > Gradle JDK`: pon JDK 21.
- Reintenta **Sync Project with Gradle Files**.
- Verifica internet para descargar dependencias.
