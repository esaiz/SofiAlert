<div align="center">

<a href="https://lacronicadesdeelsofa.com/sofialert/"><img src="app/src/main/res/drawable/logo_sa.png" width="300" height="69" alt="Logo de SofiAlert"></a>

# SofiAlert

[Versión web](https://lacronicadesdeelsofa.com/sofialert/app) · [Google Play](https://play.google.com/store/apps/details?id=com.lacronicadesdeelsofa.sofialert) · [Bluesky](https://bsky.app/profile/sofialertbot.bsky.social)

[![Compilar](https://github.com/esaiz/SofiAlert/actions/workflows/compilar.yml/badge.svg?branch=master)](https://github.com/esaiz/SofiAlert/actions/workflows/compilar.yml)
[![Android 7.0 o superior](https://img.shields.io/badge/Android-7.0%2B-3ddc84?logo=android&logoColor=white)](app/build.gradle.kts)
[![Último commit](https://img.shields.io/github/last-commit/esaiz/SofiAlert/master?label=%C3%BAltimo%20commit&color=2f6f9f)](https://github.com/esaiz/SofiAlert/commits/master)
[![Código: MIT](https://img.shields.io/badge/c%C3%B3digo-MIT-c8202f)](LICENSE)

</div>

App Android de [La Crónica desde el Sofá](https://lacronicadesdeelsofa.com/sofialert/): puntúa de 0 a 5 los partidos de la NBA del día anterior, **sin destripar el resultado**, para decidir cuál merece la pena ver. Las puntuaciones las calcula y publica el blog. La app muestra su versión web, `https://lacronicadesdeelsofa.com/sofialert/app`, en una WebView.

- Versión 1.0 (2015): cargaba una página de Heroku que ya no existe.
- Versión 2.0 (2026): apunta a la versión web del blog. Los partidos se abren fuera de la app, en el navegador o en la app de la NBA.

Los cambios de cada versión están en [CHANGELOG.md](CHANGELOG.md).

De dónde salen los datos y cómo se calculan las puntuaciones: [docs/fuentes-de-datos-nba.md](docs/fuentes-de-datos-nba.md).

## Compilar

Hace falta Android Studio, que trae el JDK y el SDK. Gradle lo descarga el *wrapper*. Desde la terminal:

```sh
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew lintDebug            # análisis estático
./gradlew installDebug         # en el emulador o en un móvil conectado
```

Variables de entorno: `ANDROID_HOME` (SDK) y `JAVA_HOME` (JDK 17 o superior; vale el `jbr` de Android Studio).

| | |
|---|---|
| Android | Desde 7.0 (`minSdk` 24) hasta 17 (`targetSdk` 37) |
| Herramientas | Gradle 9.9.3, Android Gradle Plugin 9.5.3, Java 17 |
| Dependencias | Ninguna: solo la plataforma Android |

**Versión release.** Hay que firmarla con la clave original para publicarla como actualización de la app de Google Play. Esa clave no está en el repositorio y no debe estarlo nunca (`.gitignore` excluye `*.jks` y `*.keystore`).

## Comprobaciones

En cada *push* a `master` y en cada *pull request*, [`compilar.yml`](.github/workflows/compilar.yml) comprueba que el *wrapper* de Gradle es el oficial, compila la versión de depuración y pasa *lint*. No firma ni publica nada. Dependabot propone cada mes las versiones nuevas de Gradle, del plugin de Android y de las acciones.

## Licencia

El código, [MIT](LICENSE). Quedan fuera el nombre y el logo de SofiAlert, los iconos de la app y los contenidos de La Crónica desde el Sofá, con todos los derechos reservados.
