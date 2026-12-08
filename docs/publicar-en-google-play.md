# Publicar SofiAlert 2.0 en Google Play

Comprobado el 8-dic-2026. Las reglas de firma salen de la ayuda de Play Console, [Use Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756). La cuenta de desarrollador es del autor.

## La versión publicada (2015)

Datos sacados del APK de 2015 que hay en el historial de git (commit `7249945`):

| | |
|---|---|
| Paquete | `com.lacronicadesdeelsofa.sofialert` |
| Versión | `versionCode` 1, `versionName` 1.0, `targetSdk` 21 |
| Certificado | `CN=Esteban Saiz, L=London, ST=London, C=UK`, válido hasta el 23-mar-2040 |
| SHA-256 | `33:99:8F:14:85:2D:1D:72:CA:8C:A7:03:77:00:E4:14:FE:20:91:12:3D:27:40:E5:E2:5D:B2:59:3F:32:32:DD` |
| SHA-1 | `41:DC:F0:AA:86:28:EF:56:1D:7B:00:E4:E2:C6:C4:E4:A7:F0:5B:9B` |
| Algoritmo | RSA de **1024 bits** con SHA1withRSA. `keytool` ya la marca como débil: «It will be disabled in a future update» |

Una actualización tiene que ir firmada de forma que Google Play la acepte como la misma app. Qué hace falta depende de si la app está en Play App Signing.

## Qué hay que mirar en Play Console

1. **Si la app sigue en la cuenta** y en qué estado está: publicada, retirada o suspendida. Mirar también si hay avisos en «Estado de la política».
2. **Si está en Play App Signing.** Está en la página de firma de la app («Play app signing»; en la ayuda se llega por *Protected with Play › Manage Play app signing*).
   - Si está activada, la página muestra dos certificados: la clave de firma de la app y la clave de subida. Anota la huella SHA-256 de cada uno.
   - Si no está activada, la página ofrece activarla.
3. **El `versionCode` publicado.** La 2.0 lleva `versionCode` 2: tiene que ser mayor que el que esté publicado.

## Los tres casos

**A. Está en Play App Signing.** Es el caso más fácil.
- Google guarda la clave de firma. Para subir solo hace falta la **clave de subida**.
- Si la clave de subida no aparece, no pasa nada: se crea una nueva y se pide el cambio en «Request upload key reset», subiendo su certificado en PEM:

  ```sh
  keytool -genkeypair -v -keystore sofialert-subida.jks -alias subida -keyalg RSA -keysize 4096 -validity 9125
  keytool -export -rfc -keystore sofialert-subida.jks -alias subida -file subida.pem
  ```
- Además se puede pedir la mejora de la clave de firma («Upgrade key»), para dejar atrás la de 1024 bits. Según la ayuda, se aplica sin condiciones desde Android 17. En Android 13–16 se aplica la clave clásica más reciente, y en Android 7–12 lo comprueba Play Protect.

**B. No está en Play App Signing, pero aparece el fichero de la clave de 2015.**
- El certificado de la tabla de arriba coincide con el que tenga el fichero. Para comprobarlo:

  ```sh
  keytool -list -v -keystore <fichero>
  ```
- Para activar Play App Signing, la ayuda dice que se sube una copia cifrada de la clave original con la herramienta PEPK y que conviene crear una clave de subida nueva.
- **Hay una incógnita.** La misma ayuda pide claves RSA de 2048 bits o más cuando son propias, y la de 2015 tiene 1024. No dice qué pasa con una clave antigua más débil al activarlo. Lo dirá Play Console al intentarlo.

**C. No está en Play App Signing y la clave de 2015 se ha perdido.** La ayuda es tajante: «This key cannot be reset if you manage it yourself and lose it». No se puede actualizar la app. Habría que publicarla como una app nueva, con otro `applicationId`, y retirar la antigua.

## Dónde buscar la clave de 2015

En 2015 se trabajaba en un Mac: el `proguard-rules.pro` original apuntaba a `/Users/estebansaiz/Library/Android/sdk`. Lo más probable es que sea un fichero `.jks` o `.keystore` en ese Mac o en una copia de seguridad suya. Además del fichero hacen falta su contraseña, el alias de la clave y la contraseña de la clave.

## Secretos: cómo se manejan

- El fichero de la clave **nunca va al repositorio**: `.gitignore` excluye `*.jks`, `*.keystore` y `keystore.properties`. Se guarda en el Bitwarden personal o fuera de `~/dev`.
- Las contraseñas no se pegan en el chat ni en ningún fichero versionado.
  - Gradle las leerá de un `keystore.properties` local, fuera de git, o de variables de entorno.
  - La compilación firmada la lanza el autor, o un agente sin leer ese fichero.

## Lo que pedirá la ficha antes de publicar

Al subir la versión, Play Console pedirá completar lo que falte de la ficha. Es probable que una app de 2015 tenga pendiente casi todo esto:

- La sección de seguridad de los datos. La app no recoge datos; la página que muestra es del blog.
- La clasificación de contenido y el público objetivo.
- La URL de la política de privacidad. El blog tiene una, enlazada al pie de la página.
- Las declaraciones de anuncios y de acceso a la app.
- Capturas de pantalla actuales. Las del emulador valen.

**Formato.** Se sube un Android App Bundle (`./gradlew bundleRelease`) si la app está en Play App Signing, como en el caso A o en el B una vez activado. La ayuda no aclara si una app antigua que no esté en Play App Signing puede seguir subiendo APK.
