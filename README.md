# MindLab

App Android gratuita de entrenamiento cognitivo (Kotlin + Jetpack Compose). Funciona sin conexión y guarda todo en el teléfono.

## Conseguir el APK (sin programar nada)

1. Crea una cuenta gratuita en https://github.com
2. Pulsa **New repository**, ponle el nombre `MindLab`, déjalo en **Private** o **Public** y crea el repositorio.
3. En la página del repositorio pulsa **uploading an existing file**.
4. Descomprime el ZIP de MindLab y arrastra TODO su contenido (incluida la carpeta `.github`) a la ventana del navegador. Pulsa **Commit changes**.
5. Abre la pestaña **Actions**. Verás "Compilar APK de MindLab" en marcha (tarda unos 5-10 minutos la primera vez).
6. Cuando salga con un ✔ verde, entra en esa ejecución y, abajo, en **Artifacts**, descarga **MindLab-APK**. Es un ZIP que contiene `app-debug.apk`.
7. Pasa el APK al móvil, ábrelo y acepta "Instalar apps de origen desconocido" cuando Android lo pida.

Si sale una ✘ roja: abre la ejecución, copia el texto del error del paso "Compilar APK" y envíaselo a Claude.
