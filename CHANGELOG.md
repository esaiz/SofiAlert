# Registro de cambios

Los cambios de cada versión de SofiAlert. El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/); el número de versión es el `versionName` de la app.

## [2.0] · sin publicar en Google Play

Código terminado el 8-dic-2026 y probado en el emulador (Android 17). Para publicarla falta firmarla de forma que Google Play la acepte como actualización de la 1.0: [docs/publicar-en-google-play.md](docs/publicar-en-google-play.md).

### Cambiado

- La app muestra la versión web de SofiAlert en el blog, `https://lacronicadesdeelsofa.com/sofialert/app`, por HTTPS. La 1.0 cargaba una página de Heroku que ya no existe.
- Los partidos se abren fuera de la app, en el navegador o en la app de la NBA.
- Funciona de Android 7.0 (`minSdk` 24) a Android 17 (`targetSdk` 37). `versionCode` 2.
- Se compila con Gradle 9.9.3 (con *wrapper* y suma de comprobación), Android Gradle Plugin 9.5.3, Kotlin DSL y Java 17.

### Añadido

- Aviso cuando no hay conexión.
- Botón «atrás» con `OnBackInvokedCallback`.
- La interfaz se dibuja bajo las barras del sistema, con sus márgenes.

### Quitado

- Las dependencias: solo usa la plataforma Android (fuera `appcompat`).
- Los ficheros de proyecto de Android Studio de 2015, los APK del repositorio y el test que usaba una API retirada.

## [1.0] · 2015-03-30

Primera versión, publicada en Google Play (`com.lacronicadesdeelsofa.sofialert`): una WebView sobre la página de puntuaciones de los partidos de la NBA de La Crónica desde el Sofá, servida desde Heroku.
