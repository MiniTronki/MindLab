package com.mindlab.app.content

import kotlin.math.abs

/**
 * Pregunta de opción múltiple con explicación.
 * Para añadir más contenido basta con sumar entradas a las listas de abajo:
 * la app las baraja y evita repetir las que ya has jugado.
 */
data class Puzzle(
    val id: String,
    val difficulty: Int,          // 1 fácil, 2 medio, 3 difícil
    val prompt: String,
    val correct: String,
    val wrong: List<String>,
    val explanation: String
)

object ContentPicker {
    fun tierForLevel(level: Int): Int = when {
        level <= 3 -> 1
        level <= 7 -> 2
        else -> 3
    }

    /** Prefiere preguntas no vistas y de la dificultad más cercana; si ya has visto todas, vuelve a empezar. */
    fun pick(bank: List<Puzzle>, seen: Set<String>, tier: Int): Puzzle {
        val unseen = bank.filter { it.id !in seen }
        val pool = if (unseen.isNotEmpty()) unseen else bank
        val best = pool.minOf { abs(it.difficulty - tier) }
        return pool.filter { abs(it.difficulty - tier) == best }.random()
    }
}

object RiddleBank {
    val puzzles = listOf(
        Puzzle("ri01", 1, "Tiene ciudades pero no casas, montañas pero no árboles, agua pero no peces. ¿Qué es?",
            "Un mapa", listOf("Un país", "Un sueño", "Una fotografía"),
            "Un mapa dibuja ciudades, montañas y agua, pero solo como representación."),
        Puzzle("ri02", 1, "Cuanto más lo secas, más se moja. ¿Qué es?",
            "La toalla", listOf("El sol", "El pelo", "El jabón"),
            "La toalla absorbe el agua al secar, así que cada vez está más mojada."),
        Puzzle("ri03", 1, "Siempre está delante de ti, pero no se puede ver. ¿Qué es?",
            "El futuro", listOf("El aire", "Un espejo", "La sombra"),
            "El futuro siempre está por delante y aún no existe, así que no se puede ver."),
        Puzzle("ri04", 1, "Tiene manos pero no puede aplaudir. ¿Qué es?",
            "Un reloj", listOf("Un guante", "Un maniquí", "Una estatua"),
            "Las manecillas de un reloj son sus «manos»."),
        Puzzle("ri05", 1, "Vuela sin alas y llora sin ojos. ¿Qué es?",
            "Una nube", listOf("Un fantasma", "Un pájaro", "Una mariposa"),
            "La nube se desplaza por el cielo y «llora» cuando llueve."),
        Puzzle("ri06", 1, "¿Qué pesa más: un kilo de plumas o un kilo de hierro?",
            "Pesan lo mismo", listOf("El kilo de hierro", "El kilo de plumas", "No se puede saber"),
            "Un kilo es un kilo: lo que cambia es el volumen, no el peso."),
        Puzzle("ri07", 1, "Tienes una sola cerilla y entras en una habitación oscura con una vela, una lámpara de aceite y una chimenea con leña. ¿Qué enciendes primero?",
            "La cerilla", listOf("La vela", "La lámpara", "La chimenea"),
            "Sin encender antes la cerilla no se puede encender nada más."),
        Puzzle("ri08", 2, "Soy ligero como una pluma, pero ni el hombre más fuerte puede sostenerme más de unos minutos. ¿Qué soy?",
            "El aliento", listOf("El humo", "Una burbuja", "El eco"),
            "Nadie puede aguantar la respiración mucho más de unos minutos."),
        Puzzle("ri09", 2, "Se rompe en cuanto lo nombras. ¿Qué es?",
            "El silencio", listOf("Un espejo", "Una promesa", "El hielo"),
            "Al decir «silencio» en voz alta, el silencio desaparece."),
        Puzzle("ri10", 2, "Si me tienes, quieres compartirme. Si me compartes, ya no me tienes. ¿Qué soy?",
            "Un secreto", listOf("Un regalo", "Un pastel", "Dinero"),
            "Al compartir un secreto deja de ser secreto."),
        Puzzle("ri11", 2, "Tiene cuello pero no cabeza, y lleva un tapón. ¿Qué es?",
            "Una botella", listOf("Una camisa", "Una jirafa", "Una lámpara"),
            "La botella tiene cuello y un tapón; una camisa tiene cuello pero no tapón."),
        Puzzle("ri12", 2, "Cuanto más le quitas, más grande se hace. ¿Qué es?",
            "Un agujero", listOf("Un pastel", "Una sombra", "Una montaña"),
            "Cada puñado de tierra que sacas agranda el agujero."),
        Puzzle("ri13", 2, "Te pertenece, pero los demás lo usan más que tú. ¿Qué es?",
            "Tu nombre", listOf("Tu casa", "Tu móvil", "Tu sombra"),
            "Tu nombre lo dicen más los demás que tú mismo."),
        Puzzle("ri14", 2, "Un tren eléctrico viaja hacia el norte y el viento sopla hacia el oeste. ¿Hacia dónde va el humo?",
            "No hay humo", listOf("Hacia el norte", "Hacia el oeste", "Hacia el sur"),
            "Los trenes eléctricos no producen humo."),
        Puzzle("ri15", 2, "Si un gallo pone un huevo en lo alto de un tejado a dos aguas, ¿hacia qué lado cae?",
            "Los gallos no ponen huevos", listOf("Hacia el lado del viento", "Hacia el lado más inclinado", "Se queda en la cima"),
            "El truco está en la premisa: los gallos no ponen huevos."),
        Puzzle("ri16", 2, "Una madre tiene cuatro hijas y cada una de ellas tiene un hermano. ¿Cuántos hijos tiene la madre?",
            "Cinco", listOf("Cuatro", "Ocho", "Nueve"),
            "El hermano es el mismo para las cuatro: 4 hijas + 1 hijo = 5."),
        Puzzle("ri17", 3, "Un hombre mira un retrato y dice: «No tengo hermanos, pero el padre de ese hombre es el hijo de mi padre». ¿Quién aparece en el retrato?",
            "Su hijo", listOf("Su padre", "Él mismo", "Su sobrino"),
            "Sin hermanos, «el hijo de mi padre» soy yo. Así que el padre del retratado soy yo: es mi hijo."),
        Puzzle("ri18", 3, "En un lago hay un nenúfar que duplica su tamaño cada día. Si tarda 48 días en cubrir todo el lago, ¿cuántos días tardó en cubrir la mitad?",
            "47 días", listOf("24 días", "46 días", "12 días"),
            "Si cada día duplica, un día antes de cubrirlo todo cubría justo la mitad."),
        Puzzle("ri19", 3, "Un bate y una pelota cuestan 1,10 € en total. El bate cuesta 1 € más que la pelota. ¿Cuánto cuesta la pelota?",
            "0,05 €", listOf("0,10 €", "0,15 €", "0,01 €"),
            "Pelota 0,05 € y bate 1,05 €: suman 1,10 € y el bate cuesta 1 € más."),
        Puzzle("ri20", 3, "Si cinco máquinas hacen cinco piezas en cinco minutos, ¿cuánto tardan cien máquinas en hacer cien piezas?",
            "5 minutos", listOf("100 minutos", "20 minutos", "1 minuto"),
            "Cada máquina hace una pieza en cinco minutos; con cien máquinas, cien piezas en esos mismos cinco minutos.")
    )
}

object ReasoningBank {
    val puzzles = listOf(
        Puzzle("re01", 1, "Todos los gatos son animales. Todos los animales necesitan comer. Entonces…",
            "Todos los gatos necesitan comer", listOf("Todos los animales son gatos", "Algunos gatos no comen", "Ningún animal es un gato"),
            "Si los gatos son animales y los animales comen, los gatos comen."),
        Puzzle("re02", 1, "Si llueve, el suelo se moja. El suelo está seco. ¿Qué se concluye?",
            "No ha llovido", listOf("Ha llovido poco", "Llovió ayer", "No se puede saber nada"),
            "Si hubiera llovido, el suelo estaría mojado. Está seco, luego no ha llovido."),
        Puzzle("re03", 1, "Ana es mayor que Beto y Beto es mayor que Clara. ¿Quién es la más joven?",
            "Clara", listOf("Ana", "Beto", "No se puede saber"),
            "Ana > Beto > Clara, así que Clara es la menor."),
        Puzzle("re04", 1, "Hay 3 manzanas en una mesa y tú te llevas 2. ¿Cuántas manzanas tienes tú?",
            "2", listOf("1", "3", "5"),
            "Tienes las que te llevaste: 2."),
        Puzzle("re05", 1, "Si hoy es miércoles, ¿qué día será dentro de 10 días?",
            "Sábado", listOf("Viernes", "Domingo", "Lunes"),
            "10 días son una semana más 3 días: miércoles + 3 = sábado."),
        Puzzle("re06", 1, "Un granjero tiene 17 ovejas y todas menos 9 se mueren. ¿Cuántas le quedan?",
            "9", listOf("8", "17", "0"),
            "«Todas menos 9» significa que sobreviven 9."),
        Puzzle("re07", 2, "Si llueve, el suelo se moja. El suelo está mojado. ¿Qué se puede concluir con seguridad?",
            "Nada seguro: el suelo puede mojarse por otras causas", listOf("Que ha llovido", "Que no ha llovido", "Que va a llover"),
            "Afirmar la consecuencia no demuestra la causa: alguien pudo regar el suelo."),
        Puzzle("re08", 2, "En una carrera adelantas al que va segundo. ¿En qué posición estás ahora?",
            "Segundo", listOf("Primero", "Tercero", "No se sabe"),
            "Ocupas el lugar del que adelantas: el segundo."),
        Puzzle("re09", 2, "Luis siempre miente y Marta siempre dice la verdad. Luis dice: «Marta miente». ¿Es cierto lo que dice Luis?",
            "No: Luis miente y Marta dice la verdad", listOf("Sí, Marta miente", "Depende del día", "No se puede saber"),
            "Luis siempre miente, así que su frase es falsa: Marta no miente."),
        Puzzle("re10", 2, "Todas las rosas son flores. Algunas flores se marchitan rápido. ¿Qué se puede afirmar?",
            "Nada seguro sobre si las rosas se marchitan rápido", listOf("Todas las rosas se marchitan rápido", "Algunas rosas se marchitan rápido", "Ninguna rosa se marchita rápido"),
            "Las flores que se marchitan rápido podrían no ser rosas. No se puede concluir nada."),
        Puzzle("re11", 2, "Cuatro personas se dan la mano una vez cada pareja. ¿Cuántos apretones de manos hay?",
            "6", listOf("4", "8", "12"),
            "Son las parejas posibles: 4 × 3 ÷ 2 = 6."),
        Puzzle("re12", 2, "Un tren sale de A a 60 km/h y otro de B a 40 km/h. A y B están a 200 km y salen a la vez, uno hacia el otro. ¿Cuánto tardan en cruzarse?",
            "2 horas", listOf("3 horas", "5 horas", "1 hora"),
            "Se acercan a 100 km/h, así que 200 km ÷ 100 km/h = 2 horas."),
        Puzzle("re13", 2, "¿Cuántas veces puedes restar 5 de 25?",
            "Una vez", listOf("Cinco veces", "Cuatro veces", "Veinte veces"),
            "Después de restarlo una vez, ya no tienes 25, sino 20."),
        Puzzle("re14", 3, "Tres cajas están etiquetadas «Manzanas», «Naranjas» y «Mezcla», pero todas las etiquetas están mal. Sacas una fruta de la caja «Mezcla» y es una manzana. ¿Qué contiene la caja «Naranjas»?",
            "Mezcla", listOf("Naranjas", "Manzanas", "No se puede saber"),
            "La caja «Mezcla» tiene solo manzanas. La de «Naranjas» no puede tener naranjas ni manzanas, así que tiene la mezcla."),
        Puzzle("re15", 3, "Hay dos puertas: una lleva a la libertad y otra a una trampa. Un guardia siempre dice la verdad y otro siempre miente, y no sabes cuál es cuál. Puedes hacer una pregunta a uno. ¿Cuál es la mejor?",
            "«¿Qué puerta me diría el otro guardia que es la buena?» y elegir la contraria", listOf("«¿Eres sincero?»", "«¿Qué puerta lleva a la libertad?»", "«¿Cuántos años tienes?»"),
            "Tanto si preguntas al sincero como al mentiroso, te señalarán la puerta equivocada; eliges la otra."),
        Puzzle("re16", 3, "Si todos los A son B y algunos B son C, ¿qué conclusión es válida?",
            "Ninguna conclusión segura entre A y C", listOf("Todos los A son C", "Algunos A son C", "Ningún A es C"),
            "Los B que son C podrían no ser A. No se puede concluir nada entre A y C."),
        Puzzle("re17", 3, "Un padre tiene 40 años y su hijo 10. ¿Dentro de cuántos años el padre tendrá el triple de la edad del hijo?",
            "5 años", listOf("10 años", "15 años", "3 años"),
            "40 + x = 3 × (10 + x) da x = 5. Dentro de 5 años: 45 y 15."),
        Puzzle("re18", 3, "A las 3:15, ¿qué ángulo forman las agujas del reloj?",
            "7,5°", listOf("0°", "15°", "30°"),
            "La aguja de los minutos está a 90°. La de las horas ha avanzado 15 minutos más allá de las 3, o sea 97,5°. Diferencia: 7,5°.")
    )
}

object LateralBank {
    val puzzles = listOf(
        Puzzle("la01", 1, "Antes de que se descubriera el Everest, ¿cuál era la montaña más alta del mundo?",
            "El Everest", listOf("El Mont Blanc", "El Kilimanjaro", "No había ninguna"),
            "Que nadie lo hubiera descubierto no cambia que ya existía."),
        Puzzle("la02", 1, "¿Cuántos meses del año tienen 28 días?",
            "Los doce", listOf("Solo febrero", "Ninguno", "Dos"),
            "Todos los meses tienen al menos 28 días."),
        Puzzle("la03", 1, "¿Qué puede viajar por todo el mundo y quedarse siempre en una esquina?",
            "Un sello", listOf("Una brújula", "Un mapa", "Una sombra"),
            "El sello va en la esquina del sobre y viaja con la carta."),
        Puzzle("la04", 2, "Un hombre empuja su coche hasta un hotel y se arruina. ¿Qué ha pasado?",
            "Jugaba al Monopoly: el coche es su ficha y el hotel le cuesta todo", listOf("Le robaron el coche", "El hotel era carísimo", "Perdió el coche en una apuesta"),
            "En el Monopoly existe la ficha del coche, y caer en un hotel ajeno puede arruinarte."),
        Puzzle("la05", 2, "Un hombre yace muerto en medio de un campo con un paquete sin abrir al lado. No hay huellas. ¿Qué ha pasado?",
            "Saltó de un avión y su paracaídas no se abrió", listOf("Lo envenenaron con el paquete", "Murió de frío", "Le cayó un rayo"),
            "El «paquete sin abrir» es el paracaídas, y no hay huellas porque cayó del cielo."),
        Puzzle("la06", 2, "Un hombre entra en un bar y pide un vaso de agua. El camarero le apunta con una pistola y el hombre dice «gracias» y se marcha. ¿Por qué?",
            "Tenía hipo y el susto se lo quitó", listOf("Era un atraco", "Quería agua con hielo", "El camarero era su enemigo"),
            "Pedía agua para quitarse el hipo; el susto cumplió la misma función."),
        Puzzle("la07", 2, "Dos madres y dos hijas piden tres hamburguesas, una para cada una. ¿Cómo es posible?",
            "Son tres personas: abuela, madre e hija", listOf("Una no tenía hambre", "Compartieron una", "Pidieron otra después"),
            "La madre es a la vez hija de la abuela: dos madres y dos hijas, pero solo tres personas."),
        Puzzle("la08", 2, "Una mujer da a luz a dos niños el mismo día, a la misma hora, de los mismos padres, y no son gemelos. ¿Cómo es posible?",
            "Son trillizos (o más hermanos del mismo parto)", listOf("Uno es adoptado", "Nacieron en años distintos", "Es imposible"),
            "Hay un tercer hermano del mismo parto: son trillizos."),
        Puzzle("la09", 2, "Un hombre construye una casa con las cuatro paredes orientadas al sur. Un oso pasa por la ventana. ¿De qué color es el oso?",
            "Blanco", listOf("Pardo", "Negro", "Gris"),
            "Solo en el Polo Norte las cuatro paredes pueden mirar al sur, y allí viven los osos polares."),
        Puzzle("la10", 2, "Dos hombres juegan al ajedrez cinco partidas y cada uno gana tres. ¿Cómo es posible?",
            "No juegan entre ellos: cada uno juega contra otras personas", listOf("Hubo trampas", "Hubo un empate", "Es imposible"),
            "Nadie dijo que jugaran el uno contra el otro."),
        Puzzle("la11", 2, "El señor y la señora Pérez tienen seis hijas y cada hija tiene un hermano. ¿Cuántas personas hay en la familia?",
            "Nueve", listOf("Quince", "Ocho", "Catorce"),
            "2 padres + 6 hijas + 1 hijo (el mismo hermano de todas) = 9."),
        Puzzle("la12", 3, "Un hombre vive en el piso 20. Cada día baja en ascensor a la calle. Al volver, sube en ascensor hasta el piso 10 y el resto por las escaleras, salvo los días de lluvia, que llega hasta el 20 en ascensor. ¿Por qué?",
            "Es bajo y solo alcanza el botón del piso 10; los días de lluvia usa el paraguas", listOf("Le gusta hacer ejercicio", "El ascensor falla a partir del piso 10", "Vive en realidad en el piso 10"),
            "No llega al botón del piso 20, pero con el paraguas sí."),
        Puzzle("la13", 3, "Un hombre aparece muerto, colgado de una cuerda a 30 cm del suelo, en una habitación cerrada por dentro y sin muebles. Hay un charco de agua bajo sus pies. ¿Cómo lo hizo?",
            "Se subió a un bloque de hielo que se derritió", listOf("Se subió a una silla que retiraron", "Alguien entró y se llevó los muebles", "Murió antes de colgarse"),
            "El bloque de hielo sirvió de apoyo, se derritió y solo quedó el charco."),
        Puzzle("la14", 3, "Un padre y su hijo tienen un accidente de coche. El padre muere y al hijo lo llevan al hospital. El cirujano dice: «No puedo operarlo, es mi hijo». ¿Cómo es posible?",
            "El cirujano es su madre", listOf("Es un error del cirujano", "El padre no había muerto", "El cirujano es su abuelo"),
            "La solución es sencilla; el prejuicio de pensar que un cirujano es hombre es lo que despista.")
    )
}
