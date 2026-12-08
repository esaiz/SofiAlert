# De dónde sacar los datos de la NBA

Análisis del 8-dic-2026 para recuperar SofiAlert. La app daba a cada partido de la NBA una puntuación de 0 a 5 según sus estadísticas. La página de Heroku que cargaba la app ya no existe, pero el servicio sigue funcionando en el blog y en Bluesky (ver el apartado siguiente).

## Lo que sigue funcionando hoy

Lo que sigue se ha visto desde fuera, en páginas públicas, el 8-dic-2026. Lo marcado como *inferencia* hay que confirmarlo con quienes lo montaron.

**SofiAlert sigue vivo, pero ya no en Heroku.**

- **Cabecera del blog** (`lacronicadesdeelsofa.com`). Una barra «#SofiAlert» con los partidos del día anterior: el logo de cada equipo, la puntuación con un decimal y un enlace a nba.com con `?watch`. No enseña el marcador. Los partidos del 7-dic eran:
  - Warriors–Pelicans: 4,4.
  - Hornets–Raptors: 4,2.
  - Heat–Pacers: 3,6.
  - Nets–Bulls: 1,4.
- **Versión web:** `https://lacronicadesdeelsofa.com/sofialert/app`. Es una página de WordPress con la misma lista y es la sucesora de `safe-coast-8411.herokuapp.com/app1`. La página `/sofialert/` enlaza esta versión web y la app de Google Play (`com.lacronicadesdeelsofa.sofialert`). No he comprobado si la app sigue publicada.
- **Bot de Bluesky:** `@sofialertbot.bsky.social` («De 0 a 5... te puntuo los partidos de la NBA»). Publica un mensaje por partido, con imagen: «🤖 #SofiAlert / 📅 07-12-2026 / Golden State Warriors - New Orleans Pelicans / 🛋 4.4/5 Sofis».

**Cómo está hecho.** Es una *inferencia*, sacada del HTML y de las horas de publicación.

- **WordPress solo muestra las puntuaciones; no las calcula.** La barra la genera el servidor dentro del tema hijo `lcdes3`, sin ningún script del navegador. Además está instalado el plugin `wp-data-access`, que sirve para gestionar tablas propias de la base de datos. Lo más probable es que un proceso externo escriba las puntuaciones en una tabla de WordPress y que el tema las lea de ahí.
- **Los datos salen de nba.com.** Los enlaces usan los identificadores de partido de la NBA (`0022601215`) y los logos son de `cdn.nba.com`. Probablemente se usa el marcador en vivo de `cdn.nba.com` o `stats.nba.com`, que son las fuentes de la librería `nba_api`.
- **Se ejecuta cada 15 minutos.** El bot publica siempre a los minutos :04, :19, :34 o :49, poco después de que acabe cada partido. Por ejemplo, el Heat–Pacers salió a las 02:49 UTC y el último del día a las 04:04 UTC.

**El modelo.** Lo explicó Mario Maruenda en [el artículo de presentación](https://lacronicadesdeelsofa.com/2015/02/08/leaguepassalert/), del 8-feb-2015. La puntuación combina cuatro factores, sin pesos publicados:

1. La emoción del partido: igualdad, alternancia en el marcador y final apretado.
2. Las actuaciones individuales destacadas.
3. El acierto de los equipos, que el artículo llama «índice ofensivo».
4. La posición de los equipos en la clasificación.

El artículo pone como ejemplos de buen partido las prórrogas, una remontada de 22 puntos con 51 de Curry y 55 de Irving. Como el peor de esa temporada cita una victoria por 25 puntos sin ningún jugador por encima de 20 puntos y sin dobles-dobles.

**Para recuperar la app no hace falta ninguna fuente de datos.** Basta con que la WebView cargue `https://lacronicadesdeelsofa.com/sofialert/app` en lugar de la página de Heroku. Esa dirección ya va por HTTPS, que exige Android 9 y posteriores. El resto de este documento solo importa si se quiere rehacer el cálculo de las puntuaciones.

## Si se rehace el cálculo: fuentes

**Conclusión.** La NBA no tiene una API pública abierta. Lo que se suele llamar «la API de la NBA» son dos cosas:

- los puntos de acceso internos de nba.com, sin documentar;
- servicios de terceros.

ESPN da todo lo que necesita una puntuación, pero sus condiciones prohíben el acceso automático. Para una app que se publique, la opción limpia es un proveedor con licencia: balldontlie es el más barato de los que he comprobado.

## Qué datos necesita la puntuación

Lo que hace interesante un partido sale de estos datos:

| Dato | Para qué |
|---|---|
| Marcador final y por cuartos, prórrogas incluidas | Diferencia final, partido igualado al final, prórroga |
| Cambios de líder, empates y máxima ventaja | Alternancia y remontadas |
| Jugadas una a una (*play-by-play*) | Cómo fueron los últimos minutos |
| Probabilidad de victoria jugada a jugada | Índice de emoción: la suma de los cambios de probabilidad |
| Estadísticas de cada jugador | Actuaciones destacadas: 40 puntos o más, triples-dobles |

Con solo los marcadores sale una puntuación básica. Para una buena hacen falta, como mínimo, las estadísticas de cada jugador y el detalle jugada a jugada.

## Fuentes comprobadas

Las peticiones se hicieron el 8-dic-2026 **desde la red del trabajo**. Desde otra red el resultado de nba.com puede ser distinto. Las condiciones de cada servicio están leídas en sus páginas ese mismo día.

| Fuente | Qué pasó al pedir datos | Qué da | Condiciones |
|---|---|---|---|
| **ESPN** (`site.api.espn.com`, sin documentar) | 200, sin clave | Todo lo necesario. En un partido real (IND 138 – MIA 110, 7-dic): marcador por cuartos, cambios de líder, máxima ventaja, estadísticas de equipo y de jugador, 484 jugadas y su probabilidad de victoria | Las condiciones de Disney prohíben acceder «using a robot, spider, script, or other automated means» y cualquier uso comercial. Solo admiten el uso «personal, noncommercial» |
| **nba.com**, en vivo (`cdn.nba.com`) | 403 «Access Denied» | Marcadores, estadísticas y jugadas en vivo (lo usa la librería `nba_api`) | API no oficial y sujeta a las condiciones de NBA.com. No se ha insistido con cabeceras de navegador: el 403 es un bloqueo deliberado |
| **nba.com**, estadísticas (`stats.nba.com`) | Sin respuesta | Más de 130 puntos de acceso con estadísticas avanzadas | Según el README de `nba_api`, limita las peticiones rápidas y no responde a muchos rangos de IP de servicios en la nube (AWS, GCP, Azure). Un servidor propio en la nube puede no llegar |
| **balldontlie** (`api.balldontlie.io`) | 401 sin clave, como se esperaba | API documentada y con clave. Precios por liga, abajo | Servicio comercial con planes de pago, pensado para este uso |
| **API-Sports**, NBA v2 | 403 sin clave | — | No se pudo leer su página de precios: también devuelve 403 |
| **TheSportsDB** (clave pública de prueba) | 200, pero 0 partidos ese día | Solo resultados | No sirve: sin estadísticas |

**Planes de balldontlie para la NBA:**

| Plan | Precio | Límite | Qué incluye |
|---|---|---|---|
| Free | 0 € | 5 peticiones/min | Solo equipos, jugadores y partidos |
| All-Star | 9,99 $/mes | 60 peticiones/min | Lo anterior más las estadísticas de cada jugador por partido |
| GOAT | 39,99 $/mes | 600 peticiones/min | Lo anterior más el *box score*, las jugadas y las estadísticas avanzadas |

Hay una prueba de 7 días del plan GOAT, con el límite de 5 peticiones/min.

## Recomendación

1. **Para una app publicada:** balldontlie, empezando por All-Star. Con las estadísticas de jugador y los marcadores se puede hacer una puntuación decente. Se pasa a GOAT solo si hacen falta las jugadas para medir los finales igualados.
2. **Para diseñar la puntuación antes de pagar:** la prueba de 7 días de GOAT, guardando los datos de unos cuantos partidos para ajustar la fórmula sin repetir peticiones.
3. **ESPN y nba.com, no.** Técnicamente funcionan, pero sus condiciones prohíben el acceso automático y pueden cortar sin aviso. Si nba.com bloquea, se respeta el bloqueo.

## Cómo encaja en la app

- **La app no llama a la fuente.** Un proceso del servidor, por ejemplo una tarea programada después de cada jornada, descarga los partidos terminados, calcula la puntuación y la publica. La app solo lee esa puntuación.
  - La clave de la API no va dentro de la app: cualquiera podría extraerla del APK.
  - Se hace una petición por partido y no una por usuario, así que se respeta el límite del plan.
- **Sin destripar el resultado.** Si la idea es decidir si merece la pena ver el partido grabado, la app enseña la puntuación pero no el marcador. Es una propuesta: hay que confirmar si la versión de 2015 lo hacía así.

## Pendiente de decidir

- **Preguntar a quienes lo montaron** (el autor se encarga): qué fuente usa el proceso, dónde corre, dónde guarda las puntuaciones (¿una tabla de `wp-data-access`?) y si se pueden leer de forma estable, por ejemplo con un JSON o la API REST de WordPress, en lugar de cargar la página entera.
- Si la app va a publicarse en Google Play o es de uso personal. Eso decide si vale la pena pagar el plan.
- La fórmula de la puntuación, con los datos del primer apartado.
- Dónde corre el proceso que calcula las puntuaciones. Heroku ya no tiene plan gratuito.
