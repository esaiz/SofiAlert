# De dónde sacar los datos de la NBA

Análisis del 8-dic-2026 para recuperar SofiAlert. La app daba a cada partido de la NBA una puntuación de 0 a 5 según sus estadísticas. La web de Heroku que la calculaba se perdió, así que no se sabe qué fuente usaba.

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

- Si la app va a publicarse en Google Play o es de uso personal. Eso decide si vale la pena pagar el plan.
- La fórmula de la puntuación, con los datos del primer apartado.
- Dónde corre el proceso que calcula las puntuaciones. Heroku ya no tiene plan gratuito.
