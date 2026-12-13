package com.mindlab.app.content

/**
 * Conceptos del módulo de Psicología. Cada uno tiene explicación y una actividad interactiva:
 * un cuestionario (QuizActivity) o un experimento (DemoActivity, implementado en ui/psychology/Demos.kt).
 */
data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correct: Int,
    val explanation: String
)

sealed interface Activity
data class QuizActivity(val intro: String, val questions: List<QuizQuestion>) : Activity
data class DemoActivity(val demoId: String) : Activity

data class Concept(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val paragraphs: List<String>,
    val keyIdea: String,
    val sources: String,
    val activity: Activity
) {
    val isExperiment: Boolean get() = activity is DemoActivity
}

object ConceptBank {
    val categories = listOf(
        "Sesgos cognitivos",
        "Percepción y atención",
        "Memoria",
        "Expectativas y psicología social",
        "Lenguaje corporal"
    )

    fun byId(id: String): Concept? = concepts.firstOrNull { it.id == id }

    val concepts: List<Concept> = listOf(
        Concept(
            id = "confirmacion", category = "Sesgos cognitivos", title = "Sesgo de confirmación",
            summary = "Buscamos datos que confirman lo que ya creemos.",
            paragraphs = listOf(
                "Tendemos a buscar, recordar e interpretar la información de forma que encaje con lo que ya pensamos. No es mala fe: es un atajo mental que ahorra esfuerzo.",
                "Un detective que se enamora de una hipótesis puede pasar por alto las pruebas que la contradicen. Por eso conviene preguntarse: ¿qué dato me haría cambiar de opinión?"
            ),
            keyIdea = "Para comprobar una regla no basta con buscar ejemplos que la cumplen: hay que buscar los casos que podrían romperla.",
            sources = "Wason (1966), tarea de selección de cuatro cartas.",
            activity = DemoActivity("wason")
        ),
        Concept(
            id = "anclaje", category = "Sesgos cognitivos", title = "Efecto de anclaje",
            summary = "La primera cifra que vemos condiciona nuestras estimaciones.",
            paragraphs = listOf(
                "Cuando estimamos una cantidad, nos apoyamos en un número de partida, aunque sea irrelevante. Después ajustamos, pero casi siempre de forma insuficiente.",
                "Se ha observado en negociaciones de precios, en estimaciones de fechas y de cantidades. Incluso un número elegido al azar puede influir."
            ),
            keyIdea = "Antes de dar una cifra, pregúntate de dónde viene el número de partida y si tiene algo que ver con lo que estimas.",
            sources = "Tversky y Kahneman (1974); Strack y Mussweiler (1997).",
            activity = DemoActivity("anchoring")
        ),
        Concept(
            id = "encuadre", category = "Sesgos cognitivos", title = "Efecto de encuadre",
            summary = "La misma información, presentada de otra forma, cambia lo que decidimos.",
            paragraphs = listOf(
                "Decidimos de forma distinta según un resultado se presente como una ganancia («se salvan 200») o como una pérdida («mueren 400»), aunque sean exactamente lo mismo.",
                "Solemos evitar el riesgo cuando algo se presenta como ganancia y aceptarlo cuando se presenta como pérdida."
            ),
            keyIdea = "Antes de decidir, reformula el problema con el encuadre contrario y comprueba si tu elección cambia.",
            sources = "Tversky y Kahneman (1981).",
            activity = DemoActivity("framing")
        ),
        Concept(
            id = "jugador", category = "Sesgos cognitivos", title = "Falacia del jugador",
            summary = "Creemos que tras una racha, «tiene que» tocar lo contrario.",
            paragraphs = listOf(
                "En un proceso aleatorio sin memoria (una moneda, una ruleta), cada resultado es independiente de los anteriores. Una racha no «compensa» nada.",
                "En 1913, en un casino de Montecarlo, la bola cayó en negro 26 veces seguidas, y muchos jugadores perdieron fortunas apostando al rojo porque «ya tocaba»."
            ),
            keyIdea = "Los dados, las monedas y la ruleta no tienen memoria.",
            sources = "Tversky y Kahneman (1971).",
            activity = QuizActivity(
                "Responde a estas situaciones.",
                listOf(
                    QuizQuestion(
                        "Una moneda justa ha salido cara 5 veces seguidas. ¿Qué probabilidad hay de que la siguiente sea cara?",
                        listOf("Menos del 50 %: ya toca cruz", "Más del 50 %: está en racha", "Exactamente el 50 %", "No se puede saber"),
                        2,
                        "Cada lanzamiento es independiente. La probabilidad sigue siendo el 50 %, sin importar lo que salió antes."
                    ),
                    QuizQuestion(
                        "En una lotería sale 7-14-21-28-35-42. ¿Es menos probable que cualquier otra combinación?",
                        listOf("Sí, es demasiado ordenada", "No: todas las combinaciones concretas tienen la misma probabilidad", "Sí, nunca ha salido antes", "Depende del día"),
                        1,
                        "Nos parece rara por estar ordenada, pero cada combinación concreta tiene exactamente la misma probabilidad."
                    ),
                    QuizQuestion(
                        "Un jugador piensa: «llevo 8 rondas perdiendo; ahora me toca ganar». ¿Qué sesgo es?",
                        listOf("Falacia del jugador", "Efecto halo", "Efecto de anclaje", "Efecto Barnum"),
                        0,
                        "Es la falacia del jugador: creer que un resultado aleatorio «debe compensar» los anteriores."
                    )
                )
            )
        ),
        Concept(
            id = "supervivencia", category = "Sesgos cognitivos", title = "Sesgo de supervivencia",
            summary = "Solo vemos lo que sobrevivió; lo que cayó por el camino no aparece.",
            paragraphs = listOf(
                "Si analizamos únicamente los casos que «llegaron hasta el final», sacamos conclusiones sesgadas, porque no vemos los que se quedaron por el camino.",
                "Ejemplo clásico: en la Segunda Guerra Mundial se pensó en reforzar los aviones en las zonas donde los que volvían tenían más impactos. El estadístico Abraham Wald señaló lo contrario: había que reforzar donde los aviones que regresaban no tenían impactos, porque los alcanzados ahí no volvían."
            ),
            keyIdea = "Pregúntate siempre: ¿qué casos no estoy viendo porque no llegaron hasta aquí?",
            sources = "Abraham Wald, Statistical Research Group, Universidad de Columbia (1943).",
            activity = QuizActivity(
                "Aplica el sesgo de supervivencia.",
                listOf(
                    QuizQuestion(
                        "Los aviones que volvían tenían impactos en alas y fuselaje, pero casi ninguno en los motores. ¿Dónde recomendó reforzar Wald?",
                        listOf("En alas y fuselaje", "En los motores", "En todo por igual", "Solo en la cola"),
                        1,
                        "Si casi no había impactos en motores entre los que volvían, es porque los aviones alcanzados en los motores no regresaban."
                    ),
                    QuizQuestion(
                        "«Muchos grandes empresarios dejaron los estudios, así que estudiar no hace falta». ¿Cuál es el fallo?",
                        listOf(
                            "Solo vemos a los que triunfaron; faltan los muchos que dejaron los estudios y no triunfaron",
                            "Los empresarios mienten",
                            "Falta saber su edad",
                            "No hay ningún fallo"
                        ),
                        0,
                        "Mirar solo a los casos de éxito oculta a todos los que hicieron lo mismo y fracasaron."
                    ),
                    QuizQuestion(
                        "Un libro analiza 10 empresas exitosas y concluye lo que tienen en común. ¿Qué falta para saber si eso causa el éxito?",
                        listOf(
                            "Mirar también empresas que fracasaron con esas mismas características",
                            "Analizar más años de las exitosas",
                            "Preguntar a sus directivos",
                            "Nada: la conclusión es válida"
                        ),
                        0,
                        "Sin comparar con las que fracasaron, no sabemos si esas características distinguen a las que triunfan."
                    )
                )
            )
        ),
        Concept(
            id = "barnum", category = "Sesgos cognitivos", title = "Efecto Barnum (o Forer)",
            summary = "Aceptamos como personales descripciones vagas que valen para casi todos.",
            paragraphs = listOf(
                "Tendemos a considerar muy acertadas descripciones de personalidad que en realidad son generales y ambiguas, sobre todo si las creemos hechas para nosotros.",
                "Es una de las razones por las que algunos horóscopos y tests poco rigurosos parecen acertar."
            ),
            keyIdea = "Si una descripción te encaja, pregúntate si también encajaría a cualquier otra persona.",
            sources = "Forer (1949).",
            activity = DemoActivity("barnum")
        ),
        Concept(
            id = "mullerlyer", category = "Percepción y atención", title = "Ilusión de Müller-Lyer",
            summary = "Dos líneas iguales parecen distintas por las flechas de sus extremos.",
            paragraphs = listOf(
                "El cerebro no mide el mundo como una regla: lo interpreta. Las aletas en los extremos de una línea cambian la longitud que percibimos aunque las dos líneas sean idénticas.",
                "Saber que es una ilusión no la hace desaparecer: la percepción es automática."
            ),
            keyIdea = "Percibir no es medir: verifica con una herramienta antes de fiarte del ojo.",
            sources = "Müller-Lyer (1889).",
            activity = DemoActivity("mullerlyer")
        ),
        Concept(
            id = "contraste", category = "Percepción y atención", title = "Contraste simultáneo",
            summary = "El mismo gris parece más claro o más oscuro según lo que lo rodea.",
            paragraphs = listOf(
                "El brillo y el color que percibimos dependen del entorno. Un mismo gris se ve más claro sobre un fondo oscuro y más oscuro sobre un fondo claro.",
                "Este efecto explica por qué, en investigación, no deben compararse detalles «a ojo» si el contexto es distinto."
            ),
            keyIdea = "Lo que percibes de un objeto depende también de lo que hay a su alrededor.",
            sources = "Chevreul (1839).",
            activity = DemoActivity("contrast")
        ),
        Concept(
            id = "inatencion", category = "Percepción y atención", title = "Ceguera por falta de atención",
            summary = "Si estás concentrado en una tarea, puedes no ver algo inesperado.",
            paragraphs = listOf(
                "Cuando la atención se centra en algo, podemos no percibir objetos inesperados aunque estén a plena vista.",
                "En el experimento del gorila, muchas personas que contaban pases de balón no vieron a alguien disfrazado de gorila cruzar la escena. No es un fallo de la vista, sino del foco de la atención."
            ),
            keyIdea = "La atención es un foco limitado: lo que no atiendes, a menudo no lo ves.",
            sources = "Simons y Chabris (1999). La demostración de la app es una versión simplificada.",
            activity = DemoActivity("inattention")
        ),
        Concept(
            id = "falsamemoria", category = "Memoria", title = "Falsos recuerdos",
            summary = "Podemos recordar con seguridad cosas que no ocurrieron.",
            paragraphs = listOf(
                "La memoria no es una grabación: se reconstruye cada vez que recordamos, y rellena huecos con lo que «tiene sentido».",
                "Tras estudiar palabras relacionadas con «dormir» (cama, sueño, almohada…), muchas personas recuerdan haber visto también la palabra «dormir», aunque nunca apareció."
            ),
            keyIdea = "La sensación de seguridad al recordar no garantiza que el recuerdo sea exacto.",
            sources = "Deese (1959); Roediger y McDermott (1995).",
            activity = DemoActivity("drm")
        ),
        Concept(
            id = "posicionserial", category = "Memoria", title = "Efecto de posición serial",
            summary = "Recordamos mejor el principio y el final de una lista.",
            paragraphs = listOf(
                "Al aprender una lista, solemos recordar mejor los primeros elementos (efecto de primacía) y los últimos (efecto de recencia) que los del medio.",
                "Saberlo ayuda a estudiar: conviene dedicar más repasos a lo que queda en el centro."
            ),
            keyIdea = "Lo que queda en medio de una lista es lo más fácil de olvidar: repásalo más.",
            sources = "Murdock (1962).",
            activity = DemoActivity("serialpos")
        ),
        Concept(
            id = "calidofrio", category = "Expectativas y psicología social", title = "Primeras impresiones y expectativas",
            summary = "Una sola palabra puede cambiar la impresión global que nos formamos de alguien.",
            paragraphs = listOf(
                "En un experimento clásico, dos grupos leyeron la misma lista de rasgos de una persona; solo cambiaba una palabra: «cálida» o «fría». Quienes leyeron «cálida» la valoraron de forma mucho más favorable en otros rasgos.",
                "Las expectativas y las etiquetas influyen en cómo interpretamos todo lo que viene después, y por eso conviene contrastar las primeras impresiones."
            ),
            keyIdea = "Las etiquetas y las primeras impresiones tiñen la interpretación de todo lo demás.",
            sources = "Asch (1946).",
            activity = DemoActivity("warmcold")
        ),
        Concept(
            id = "espectador", category = "Expectativas y psicología social", title = "Efecto espectador",
            summary = "Cuanta más gente presencia una emergencia, menos probable es que cada uno ayude.",
            paragraphs = listOf(
                "Cuando hay más testigos, la responsabilidad se difumina: cada persona espera que otra actúe o interpreta la calma de los demás como señal de que no pasa nada grave.",
                "En experimentos de Darley y Latané, quienes creían ser los únicos testigos de una emergencia simulada ayudaban antes que quienes creían que había más testigos. El famoso caso de Kitty Genovese, que inspiró esta investigación, se contó en la prensa de forma muy exagerada."
            ),
            keyIdea = "Si ves una emergencia, actúa y pide ayuda de forma directa: no des por hecho que otro lo hará.",
            sources = "Darley y Latané (1968).",
            activity = QuizActivity(
                "Aplica lo que has leído.",
                listOf(
                    QuizQuestion(
                        "En un andén con 30 personas, alguien se desploma y nadie se mueve. ¿Qué mecanismo puede estar actuando?",
                        listOf("Difusión de la responsabilidad: cada uno espera que otro actúe", "Todos son insensibles", "Falta de sonido", "Efecto halo"),
                        0,
                        "Con muchos testigos la responsabilidad se reparte y cada persona tiende a esperar a que actúe otra."
                    ),
                    QuizQuestion(
                        "Si necesitas ayuda en un lugar concurrido, ¿qué estrategia es más eficaz según la investigación?",
                        listOf(
                            "Dirigirte a una persona concreta: «Usted, la de la chaqueta azul, llame al 112»",
                            "Pedir ayuda a gritos en general",
                            "Esperar a que alguien se ofrezca",
                            "Mirar fijamente a todos"
                        ),
                        0,
                        "Señalar a una persona concreta concentra la responsabilidad y reduce la difusión."
                    ),
                    QuizQuestion(
                        "En el experimento de Darley y Latané, ¿quiénes ayudaron más rápido?",
                        listOf("Quienes creían ser los únicos testigos", "Quienes creían que había más testigos", "No hubo diferencias", "Los más jóvenes"),
                        0,
                        "A menos testigos percibidos, más rápido se ayudó: es el efecto espectador."
                    )
                )
            )
        ),
        Concept(
            id = "conformidad", category = "Expectativas y psicología social", title = "Conformidad con el grupo",
            summary = "A veces decimos lo que dice el grupo aunque veamos que está equivocado.",
            paragraphs = listOf(
                "En los experimentos de Asch, los participantes debían decir qué línea coincidía con otra, delante de un grupo de cómplices que daban a propósito una respuesta incorrecta unánime. Algo más de un tercio de las respuestas de los participantes siguió al grupo, aunque la correcta era evidente.",
                "La presión disminuía notablemente si había al menos otra persona que discrepaba del grupo."
            ),
            keyIdea = "Un solo aliado que discrepa reduce mucho la presión de conformarse.",
            sources = "Asch (1951, 1956).",
            activity = QuizActivity(
                "Comprueba lo que has aprendido.",
                listOf(
                    QuizQuestion(
                        "¿Qué mostró el experimento de Asch?",
                        listOf(
                            "Una parte importante de las respuestas siguió al grupo aunque fuera claramente errónea",
                            "Nadie se dejó influir",
                            "Todos siempre se conformaron",
                            "Los participantes no entendieron la tarea"
                        ),
                        0,
                        "Aproximadamente un tercio de las respuestas críticas siguió al grupo, aunque no todo el mundo se conformó siempre."
                    ),
                    QuizQuestion(
                        "¿Qué ayuda a resistir la presión del grupo según la investigación?",
                        listOf("Tener al menos un aliado que discrepe también", "Esperar a que hablen todos", "Hablar más rápido", "Cambiar de grupo cada vez"),
                        0,
                        "Cuando otra persona rompía la unanimidad, la conformidad bajaba de forma notable."
                    ),
                    QuizQuestion(
                        "En una reunión todos asienten ante una idea claramente errónea. ¿Qué hábito reduce el riesgo de conformarte?",
                        listOf(
                            "Anotar tu opinión antes de oír al grupo y compartirla",
                            "Esperar a ver qué dicen los demás",
                            "Aceptar para evitar conflictos",
                            "Votar siempre el último"
                        ),
                        0,
                        "Fijar tu criterio antes de conocer el del grupo hace más difícil dejarse arrastrar."
                    )
                )
            )
        ),
        Concept(
            id = "mentiras", category = "Lenguaje corporal", title = "Lenguaje corporal y mentiras",
            summary = "No existe una señal única y fiable de mentira.",
            paragraphs = listOf(
                "El lenguaje corporal comunica mucho, pero no hay un gesto que delate siempre una mentira. Los análisis que reúnen cientos de estudios muestran que las personas aciertan alrededor del 54 % de las veces al juzgar si alguien miente, apenas por encima del azar (50 %).",
                "Muchas creencias populares (evitar la mirada, moverse mucho, tocarse la cara) no se sostienen en los datos. Esta sección no te dará un truco para «cazar mentirosos»: te mostrará por qué es tan difícil y cómo evitar errores."
            ),
            keyIdea = "Un gesto aislado no demuestra nada. Contrasta siempre con hechos verificables.",
            sources = "DePaulo y cols. (2003); Bond y DePaulo (2006); National Research Council (2003) sobre el polígrafo.",
            activity = QuizActivity(
                "¿Mito o respaldado por la evidencia?",
                listOf(
                    QuizQuestion(
                        "«Quien evita mirar a los ojos está mintiendo.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "La aversión de la mirada no es un indicador fiable de mentira. Mucha gente evita mirar a los ojos por timidez, cultura o nerviosismo."
                    ),
                    QuizQuestion(
                        "«Al juzgar si alguien miente, las personas aciertan solo un poco más que al azar.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        1,
                        "Los metaanálisis sitúan la precisión media en torno al 54 %."
                    ),
                    QuizQuestion(
                        "«Existe un gesto concreto, como tocarse la nariz, que delata siempre una mentira.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "No se ha encontrado ninguna señal que aparezca siempre al mentir. Los gestos varían según la persona y la situación."
                    ),
                    QuizQuestion(
                        "«Un gesto aislado, sin contexto, no basta para saber si alguien miente.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        1,
                        "Los gestos son ambiguos: el mismo nerviosismo aparece en personas sinceras que se sienten bajo sospecha."
                    ),
                    QuizQuestion(
                        "«El polígrafo detecta directamente cuándo se miente.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "El polígrafo mide activación fisiológica (pulso, sudor, respiración), que también aparece por nervios o miedo. No mide mentiras."
                    )
                )
            )
        ),
        Concept(
            id = "emociones", category = "Lenguaje corporal", title = "Expresiones y emociones",
            summary = "La cara aporta pistas, pero su significado depende del contexto.",
            paragraphs = listOf(
                "Las expresiones faciales aportan información, pero su significado cambia con el contexto, la cultura y la persona. Una sonrisa puede indicar alegría, cortesía o incomodidad.",
                "Una revisión amplia de la evidencia (Barrett y cols., 2019) concluye que no se puede inferir con fiabilidad el estado emocional de alguien solo a partir de su cara."
            ),
            keyIdea = "Interpreta las expresiones como hipótesis que hay que contrastar, no como certezas.",
            sources = "Barrett y cols. (2019); Aviezer y cols. (2008).",
            activity = QuizActivity(
                "¿Mito o respaldado por la evidencia?",
                listOf(
                    QuizQuestion(
                        "«Una sonrisa significa siempre que la persona está contenta.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "Sonreímos también por cortesía, nervios o incomodidad."
                    ),
                    QuizQuestion(
                        "«Las microexpresiones permiten leer con seguridad lo que siente alguien.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "La evidencia no respalda que se puedan leer con seguridad: son breves, poco frecuentes y difíciles de interpretar."
                    ),
                    QuizQuestion(
                        "«El contexto cambia mucho cómo interpretamos una expresión facial.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        1,
                        "El mismo rostro se interpreta de forma muy distinta según el cuerpo y la situación que lo acompañan."
                    ),
                    QuizQuestion(
                        "«Cruzar los brazos significa siempre que alguien está a la defensiva.»",
                        listOf("Mito", "Respaldado por la evidencia"),
                        0,
                        "Puede significar frío, comodidad o simple costumbre. Sin contexto, el gesto no dice nada fiable."
                    )
                )
            )
        )
    )
}
