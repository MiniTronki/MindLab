package com.mindlab.app.content

/**
 * Casos de investigación. Para añadir uno nuevo: crea otro CaseFile y añádelo a CaseBank.cases.
 * Ids de pruebas: "t.." testimonios, "l.." cronología, "c.." pruebas materiales.
 */
data class Person(val name: String, val role: String)
data class Statement(val id: String, val who: String, val text: String)
data class TimeEntry(val id: String, val time: String, val text: String)
data class ClueItem(val id: String, val title: String, val text: String)
data class Hypothesis(val text: String, val correct: Boolean, val explanation: String)

data class CaseFile(
    val id: String,
    val title: String,
    val difficulty: Int,
    val tagline: String,
    val story: String,
    val people: List<Person>,
    val statements: List<Statement>,
    val timeline: List<TimeEntry>,
    val clues: List<ClueItem>,
    val question: String,
    val hypotheses: List<Hypothesis>,
    val keyEvidence: Set<String>,
    val solution: String
) {
    fun evidenceLabel(evidenceId: String): String {
        statements.firstOrNull { it.id == evidenceId }?.let { return "Testimonio de ${it.who}" }
        clues.firstOrNull { it.id == evidenceId }?.let { return it.title }
        timeline.firstOrNull { it.id == evidenceId }?.let { return "Cronología: ${it.time}" }
        return evidenceId
    }
}

object CaseBank {
    /** El caso n (empezando en 0) se desbloquea al resolver correctamente n-1 casos; los dos primeros están abiertos. */
    fun requiredSolved(index: Int): Int = maxOf(0, index - 1)

    fun byId(id: String): CaseFile? = cases.firstOrNull { it.id == id }

    val cases: List<CaseFile> = listOf(
        CaseFile(
            id = "case01", title = "El cuadro desaparecido", difficulty = 1,
            tagline = "Un museo, una alarma y diez minutos sin cámaras.",
            story = "El Museo Municipal cerró a las 20:30. A las 22:15, la vigilante nocturna descubrió que el cuadro «Atardecer en Triana» había desaparecido de la sala 3, en el ala sur. Las ventanas están cerradas por dentro y sin marcas. Hay que averiguar quién se lo llevó.",
            people = listOf(
                Person("Marta Solís", "vigilante nocturna"),
                Person("Luis Ortega", "restaurador"),
                Person("Pilar Vega", "directora del museo")
            ),
            statements = listOf(
                Statement("t1", "Marta Solís", "Hice mi ronda por el ala norte entre las 21:00 y las 22:00. La sala 3 está en el ala sur y no pasé por allí hasta las 22:15, cuando vi el marco vacío."),
                Statement("t2", "Luis Ortega", "Salí del museo a las 20:45, antes de que se activara la alarma. No volví a entrar."),
                Statement("t3", "Pilar Vega", "Estuve en mi despacho, al teléfono con un comprador de arte, hasta las 22:00. Después me fui a casa sin pasar por las salas.")
            ),
            timeline = listOf(
                TimeEntry("l1", "20:30", "El museo cierra al público."),
                TimeEntry("l2", "20:45", "Luis Ortega ficha su salida del edificio."),
                TimeEntry("l3", "21:00", "Se activa la alarma de las salas."),
                TimeEntry("l4", "21:40", "Las cámaras de las salas dejan de grabar durante diez minutos."),
                TimeEntry("l5", "22:15", "Marta encuentra el marco vacío.")
            ),
            clues = listOf(
                ClueItem("c1", "Lector de rondas", "El lector registró a Marta en el ala norte a las 21:05, 21:25, 21:45 y 21:58. Ir de un ala a la otra lleva 8 minutos."),
                ClueItem("c2", "Panel de seguridad", "Las cámaras solo se desactivan con un código de administrador. A las 21:40 se usó el código de la directora."),
                ClueItem("c3", "Registro telefónico", "La llamada de Pilar con el comprador terminó a las 21:30. No hay más llamadas desde su despacho esa noche."),
                ClueItem("c4", "Control de accesos", "La puerta del ala sur se abrió a las 21:38 con una llave maestra. Solo existen dos: la de la directora y la de la vigilante. Ninguna tarjeta registró entradas al edificio después de las 20:45."),
                ClueItem("c5", "Ventanas", "Todas cerradas por dentro, sin marcas de forzado.")
            ),
            question = "¿Quién se llevó el cuadro?",
            hypotheses = listOf(
                Hypothesis("Marta, la vigilante", false, "Marta tenía una llave maestra, pero el lector de rondas la sitúa en el ala norte a las 21:25 y a las 21:45. Cruzar de un ala a otra lleva 8 minutos: no pudo abrir la puerta sur a las 21:38 y estar de vuelta a las 21:45."),
                Hypothesis("Luis, el restaurador", false, "Luis fichó su salida a las 20:45 y ninguna tarjeta registra una nueva entrada al edificio. No pudo volver a entrar."),
                Hypothesis("Pilar, la directora", true, "Pilar dijo que estuvo al teléfono hasta las 22:00, pero la llamada terminó a las 21:30. A las 21:38 se usó una llave maestra (la suya es una de las dos) y a las 21:40 su código desactivó las cámaras."),
                Hypothesis("Un ladrón externo", false, "Las ventanas están cerradas por dentro y no hay entradas al edificio registradas. Alguien con llave maestra y código de administrador actuó desde dentro.")
            ),
            keyEvidence = setOf("t3", "c2", "c3", "c4"),
            solution = "La directora mintió sobre su coartada: su llamada acabó a las 21:30, no a las 22:00. Justo después se abrió la puerta del ala sur con una llave maestra y se desactivaron las cámaras con su código. Marta no pudo ser (los tiempos de ronda no cuadran) y Luis ya se había ido."
        ),
        CaseFile(
            id = "case02", title = "El trofeo del club", difficulty = 1,
            tagline = "Una vitrina abierta sin forzar y una copia de llave.",
            story = "El Club de Ajedrez Torre Blanca guardaba su trofeo en una vitrina cerrada con llave. El sábado por la mañana la vitrina apareció abierta y el trofeo había desaparecido. El cristal está intacto y la cerradura no está forzada.",
            people = listOf(
                Person("Andrés Pardo", "presidente"),
                Person("Berta Luna", "tesorera"),
                Person("Camilo Ríos", "monitor de ajedrez"),
                Person("Daniela Soto", "socia veterana")
            ),
            statements = listOf(
                Statement("t1", "Andrés Pardo", "La llave de la vitrina es solo mía y la llevo siempre en el bolsillo. El viernes cerré el club a las 21:00 y me fui a casa."),
                Statement("t2", "Berta Luna", "Me quedé contando la recaudación hasta las 21:30. Al salir, la vitrina seguía cerrada y el trofeo estaba dentro."),
                Statement("t3", "Camilo Ríos", "Salí a las 21:00 junto con Andrés. Nos despedimos en la puerta y me fui directo a casa. No volví hasta el sábado."),
                Statement("t4", "Daniela Soto", "Pasé el viernes sobre las 20:00 a recoger mi bufanda. Vi a Andrés darle a Camilo una copia de la llave para sacar el trofeo el domingo, para unas fotos.")
            ),
            timeline = listOf(
                TimeEntry("l1", "20:00", "Daniela pasa por el club a recoger su bufanda."),
                TimeEntry("l2", "21:00", "Andrés y Camilo salen del club; Andrés cierra la puerta principal."),
                TimeEntry("l3", "21:30", "Berta sale del club y activa la alarma."),
                TimeEntry("l4", "22:10", "La alarma se desactiva y vuelve a activarse a las 22:25."),
                TimeEntry("l5", "Sábado 10:00", "Se descubre la vitrina abierta.")
            ),
            clues = listOf(
                ClueItem("c1", "Cámara de la panadería", "Graba la puerta del club: Camilo entra a las 22:08 y sale a las 22:24 con una mochila más llena."),
                ClueItem("c2", "Registro de la alarma", "A las 22:10 se desactivó con el código de monitor. Ese código solo lo tiene Camilo."),
                ClueItem("c3", "Cerrajería", "El jueves Andrés encargó una copia de la llave de la vitrina."),
                ClueItem("c4", "Caja y fichajes", "La caja de Berta cuadra y su tarjeta de salida marca las 21:30; no hay más fichajes suyos."),
                ClueItem("c5", "Vitrina", "Cerradura intacta y sin huellas ajenas: se abrió con llave.")
            ),
            question = "¿Quién se llevó el trofeo?",
            hypotheses = listOf(
                Hypothesis("Andrés, el presidente", false, "Andrés encargó la copia, pero salió a las 21:00 y la cámara de la panadería muestra a Camilo, no a él, entrando a las 22:08. Tener la llave no prueba haberla usado."),
                Hypothesis("Berta, la tesorera", false, "Berta salió a las 21:30 y vio el trofeo en su sitio. Su salida está fichada y no vuelve a entrar."),
                Hypothesis("Camilo, el monitor", true, "Camilo dijo que no volvió, pero la cámara lo muestra entrando a las 22:08 y la alarma se desactivó con su código. Tenía además la copia de la llave que Andrés le dio."),
                Hypothesis("Daniela, la socia", false, "Daniela solo estuvo a las 20:00, cuando el trofeo seguía allí. No tiene copia de la llave ni código de alarma.")
            ),
            keyEvidence = setOf("t4", "c1", "c2", "c3"),
            solution = "Camilo recibió una copia de la llave (Daniela lo vio y la cerrajería lo confirma), pero afirmó que no volvió al club. La cámara y el código de la alarma lo contradicen: volvió a las 22:08 y salió con una mochila llena."
        ),
        CaseFile(
            id = "case03", title = "El examen filtrado", difficulty = 1,
            tagline = "Una foto con mancha de café y una hora de sobra.",
            story = "El examen final de Historia apareció en un grupo de mensajería el miércoles por la tarde, antes de la prueba del jueves. El profesor Ramos lo imprimió y lo dejó en su cajón de la sala de profesores. La foto filtrada muestra el examen con una mancha de café en una esquina.",
            people = listOf(
                Person("Irene Castro", "alumna delegada"),
                Person("Hugo Meler", "alumno"),
                Person("Nuria Gil", "ayudante de laboratorio"),
                Person("Sr. Paredes", "profesor de guardia")
            ),
            statements = listOf(
                Statement("t1", "Prof. Ramos", "Imprimí el examen a las 17:00. A las 17:20 derramé el café sobre una esquina y salí de la sala a las 17:35, dejando el examen en mi cajón sin llave."),
                Statement("t2", "Irene Castro", "Estuve en el patio con mis compañeros hasta las 18:30. No tengo acceso a la sala de profesores."),
                Statement("t3", "Hugo Meler", "A las 18:00 estaba en el club de lectura, en la biblioteca. Pregunta a la bibliotecaria."),
                Statement("t4", "Nuria Gil", "Terminé de preparar el laboratorio y salí del edificio a las 17:30. No volví a entrar hasta el jueves."),
                Statement("t5", "Sr. Paredes", "Hice la guardia de patio de 17:30 a 18:30. No entré en la sala de profesores en toda la tarde.")
            ),
            timeline = listOf(
                TimeEntry("l1", "17:00", "El profesor Ramos imprime el examen."),
                TimeEntry("l2", "17:20", "Se derrama el café sobre el examen."),
                TimeEntry("l3", "17:35", "Ramos sale de la sala de profesores."),
                TimeEntry("l4", "18:05", "Se toma la foto filtrada (dato del archivo)."),
                TimeEntry("l5", "18:12", "La foto se publica en el grupo de mensajería.")
            ),
            clues = listOf(
                ClueItem("c1", "La foto", "Se ve la mancha de café, el cajón de Ramos y el borde del escritorio de la sala de profesores. Fue tomada a las 18:05."),
                ClueItem("c2", "Accesos a la sala de profesores", "Ramos: entra 16:55, sale 17:35. Nuria Gil: entra 17:55, sale 18:10. No hay más accesos esa tarde."),
                ClueItem("c3", "Cámara del patio", "Muestra a Irene entre sus compañeros de 17:45 a 18:30 y al Sr. Paredes de guardia durante todo ese tiempo."),
                ClueItem("c4", "Hoja de asistencia", "La bibliotecaria confirma que Hugo estuvo en el club de lectura de 17:50 a 19:00."),
                ClueItem("c5", "Puerta principal", "La tarjeta de Nuria registra una entrada al edificio a las 17:50.")
            ),
            question = "¿Quién fotografió y filtró el examen?",
            hypotheses = listOf(
                Hypothesis("Irene, la delegada", false, "La cámara del patio la sitúa con sus compañeros entre las 17:45 y las 18:30, y la foto se hizo dentro de la sala a las 18:05."),
                Hypothesis("Hugo, el alumno", false, "Hugo estaba en la biblioteca de 17:50 a 19:00, con firma de asistencia."),
                Hypothesis("Nuria, la ayudante", true, "Nuria dijo que salió a las 17:30 y no volvió, pero su tarjeta registra una entrada a las 17:50 y entra en la sala de profesores a las 17:55. La foto es de las 18:05, mientras ella estaba dentro."),
                Hypothesis("El Sr. Paredes", false, "Estuvo de guardia en el patio toda la tarde según la cámara, y no figura en los accesos a la sala.")
            ),
            keyEvidence = setOf("t4", "c1", "c2", "c5"),
            solution = "La mancha de café sitúa la foto después de las 17:20, y los accesos dejan una sola persona dentro de la sala a las 18:05: Nuria. Mintió al decir que no había vuelto al edificio."
        ),
        CaseFile(
            id = "case04", title = "La receta robada", difficulty = 2,
            tagline = "Un cuaderno con una página doblada y un cambio de restaurante.",
            story = "El restaurante La Brasa guarda la receta de su plato estrella, el «arroz de la abuela», en un cuaderno dentro de un cajón con llave. El jueves, el restaurante rival El Fogón anunció un «arroz de la abuela» idéntico, que estrenó el viernes. El chef sospecha que alguien copió la receta.",
            people = listOf(
                Person("Bernardo Íñiguez", "chef y dueño"),
                Person("Tomás Vidal", "segundo de cocina"),
                Person("Elisa Ríos", "camarera"),
                Person("Gustavo Pons", "proveedor de pescado")
            ),
            statements = listOf(
                Statement("t1", "Tomás Vidal", "Tengo llave del cajón, sí, pero en dos años no lo he abierto jamás. Yo ejecuto los platos; la receta completa solo la sabe el chef."),
                Statement("t2", "Elisa Ríos", "Yo solo sirvo mesas. El martes vi a Gustavo curioseando cerca del cajón de la cocina, por eso lo digo."),
                Statement("t3", "Gustavo Pons", "Reparto el pescado a las 7:00 y no paso del almacén. Mi tarjeta ni siquiera abre la puerta de la cocina."),
                Statement("t4", "Bernardo Íñiguez", "El lunes por la noche el cuaderno estaba en su sitio. El miércoles encontré una página doblada y el cajón sin marcas de forzado.")
            ),
            timeline = listOf(
                TimeEntry("l1", "Lunes 23:00", "Bernardo guarda el cuaderno en el cajón."),
                TimeEntry("l2", "Martes 07:00-07:15", "Reparto de pescado de Gustavo, solo en el almacén."),
                TimeEntry("l3", "Martes 15:30", "Tomás termina su turno de mañana y se va."),
                TimeEntry("l4", "Martes 16:20-16:32", "Alguien entra en la cocina durante el descanso entre servicios."),
                TimeEntry("l5", "Miércoles 10:00", "Bernardo nota la página doblada."),
                TimeEntry("l6", "Jueves", "El Fogón anuncia su arroz; lo estrena el viernes.")
            ),
            clues = listOf(
                ClueItem("c1", "Cámara de la cocina", "A las 16:20 entra una persona con delantal de sala; no se le ve la cara. Abre el cajón con una llave y se queda 12 minutos."),
                ClueItem("c2", "Taquillas del personal", "No tienen candado. La llave del cajón de Tomás estaba en su taquilla el martes."),
                ClueItem("c3", "Perfil público de Elisa", "El jueves publicó que «empieza el lunes en El Fogón»."),
                ClueItem("c4", "Fichajes", "Tomás fichó su salida a las 15:30 del martes y no volvió hasta el miércoles."),
                ClueItem("c5", "Accesos de Gustavo", "Su tarjeta solo abre el almacén y la cámara del almacén lo muestra allí durante todo el reparto.")
            ),
            question = "¿Quién copió la receta?",
            hypotheses = listOf(
                Hypothesis("Tomás, el segundo de cocina", false, "Tenía llave, pero fichó su salida a las 15:30 y no estaba a las 16:20. Su llave estaba en una taquilla sin candado, accesible para cualquiera."),
                Hypothesis("Elisa, la camarera", true, "A las 16:20 entró alguien con delantal de sala y abrió el cajón con una llave que cualquiera pudo coger de la taquilla de Tomás. Elisa se marcha a El Fogón y, al acusar a Gustavo, desvía la atención."),
                Hypothesis("Gustavo, el proveedor", false, "Su tarjeta solo abre el almacén y la cámara lo muestra allí. El cajón no se abrió durante su reparto."),
                Hypothesis("Bernardo, el chef", false, "La receta es suya y no tiene motivo para copiarla; además la página doblada y la cámara apuntan a otra persona.")
            ),
            keyEvidence = setOf("c1", "c2", "c3", "c4"),
            solution = "Alguien con delantal de sala abrió el cajón el martes por la tarde con la llave de Tomás, que estaba en una taquilla sin candado. Tomás ya se había ido y Gustavo no tenía acceso. Elisa, que acusó a Gustavo sin pruebas, empieza a trabajar en el restaurante rival."
        ),
        CaseFile(
            id = "case05", title = "El correo falso", difficulty = 2,
            tagline = "Una orden de transferencia firmada por alguien que volaba.",
            story = "El lunes a las 9:10 el departamento de finanzas recibió un correo del director general ordenando una transferencia de 5.000 €. El director asegura que no lo escribió. Hay que averiguar quién usó su cuenta.",
            people = listOf(
                Person("Álvaro Rey", "director general"),
                Person("Raquel Mena", "finanzas"),
                Person("Sergio Lara", "informática"),
                Person("Paula Cano", "secretaria del director"),
                Person("Iván Blas", "becario")
            ),
            statements = listOf(
                Statement("t1", "Álvaro Rey", "Yo no envié nada. A las 8:15 estaba embarcando; aterricé a las 11:00 y mi móvil estuvo en modo avión."),
                Statement("t2", "Raquel Mena", "Recibí el correo a las 9:10 y, como venía del director, preparé la transferencia a las 9:20. Llegué a la oficina a las 9:12."),
                Statement("t3", "Sergio Lara", "Teletrabajo los lunes. Estuve conectado desde casa toda la mañana por VPN."),
                Statement("t4", "Paula Cano", "Llegué a las 9:20 y ya había revuelo. Yo gestiono su agenda, no su correo."),
                Statement("t5", "Iván Blas", "A las 9:00 empezó la formación de RR. HH. en la sala de la planta baja; no salí hasta las 11:00.")
            ),
            timeline = listOf(
                TimeEntry("l1", "08:15", "El director embarca; su móvil pasa a modo avión."),
                TimeEntry("l2", "09:09", "Alguien inicia sesión con las credenciales del director en el puesto compartido PC-3F-07."),
                TimeEntry("l3", "09:10", "Sale el correo que ordena la transferencia."),
                TimeEntry("l4", "09:20", "Raquel prepara la transferencia."),
                TimeEntry("l5", "11:00", "El director aterriza.")
            ),
            clues = listOf(
                ClueItem("c1", "Billete y embarque", "El director embarcó a las 8:15; no pudo escribir el correo."),
                ClueItem("c2", "Registro de red", "El correo se envió desde la red interna, no desde la VPN, desde el puesto compartido PC-3F-07 de la planta 3."),
                ClueItem("c3", "Control de accesos de la planta 3", "09:04 tarjeta de Paula. 09:12 tarjeta de Raquel. Nadie más hasta las 09:30."),
                ClueItem("c4", "Hoja de firmas de la formación", "Iván firmó a las 9:00 y a las 10:45 en la sala de la planta baja."),
                ClueItem("c5", "Registro de VPN", "Sergio estuvo conectado desde su casa de 8:30 a 14:00."),
                ClueItem("c6", "Agenda de Paula", "Paula guarda anotadas las claves de acceso del director «para reservar viajes».")
            ),
            question = "¿Quién envió el correo falso?",
            hypotheses = listOf(
                Hypothesis("Raquel, de finanzas", false, "Su tarjeta entra en la planta 3 a las 9:12, después de que se enviara el correo (9:10). Ella lo recibió y obedeció."),
                Hypothesis("Sergio, de informática", false, "El correo salió de la red interna, no de la VPN, y Sergio estuvo conectado por VPN desde casa. Físicamente no pudo estar en PC-3F-07."),
                Hypothesis("Paula, la secretaria", true, "Paula entró en la planta 3 a las 9:04, cinco minutos antes del inicio de sesión, y dijo que llegó a las 9:20. Conoce las claves del director. Era la única persona en la planta a esa hora."),
                Hypothesis("Iván, el becario", false, "Estaba en la formación de la planta baja con firma a las 9:00 y a las 10:45.")
            ),
            keyEvidence = setOf("t4", "c2", "c3", "c6"),
            solution = "El director no pudo ser (volaba). El correo salió de un puesto físico de la planta 3 a las 9:09-9:10, y solo Paula estaba allí en ese momento (Raquel llegó a las 9:12). Paula mintió sobre su hora de llegada y conocía las claves del director."
        ),
        CaseFile(
            id = "case06", title = "El manuscrito de la biblioteca", difficulty = 2,
            tagline = "Cuatro frases, una sola verdadera.",
            story = "En la biblioteca del instituto ha desaparecido el manuscrito antiguo de «El mapa de Almonte». Solo cuatro personas tenían llave de la vitrina: Aitor, Blanca, Carlos y Dalia. Exactamente una de ellas se lo llevó. El bibliotecario las conoce bien y afirma que, de las cuatro frases que dijeron, solo una es verdadera.",
            people = listOf(
                Person("Aitor", "estudiante"),
                Person("Blanca", "estudiante"),
                Person("Carlos", "estudiante"),
                Person("Dalia", "estudiante")
            ),
            statements = listOf(
                Statement("t1", "Aitor", "Yo no fui."),
                Statement("t2", "Blanca", "Fue Aitor."),
                Statement("t3", "Carlos", "Fue Blanca."),
                Statement("t4", "Dalia", "Yo no fui.")
            ),
            timeline = emptyList(),
            clues = listOf(
                ClueItem("c1", "Dato del bibliotecario", "De las cuatro frases, solo una es verdadera."),
                ClueItem("c2", "Vitrina", "Solo una persona se llevó el manuscrito.")
            ),
            question = "¿Quién se llevó el manuscrito?",
            hypotheses = listOf(
                Hypothesis("Aitor", false, "Si fuera Aitor: «Yo no fui» (falsa), «Fue Aitor» (verdadera), «Fue Blanca» (falsa), «Yo no fui» de Dalia (verdadera). Salen 2 verdaderas, no 1."),
                Hypothesis("Blanca", false, "Si fuera Blanca: Aitor (verdadera), Blanca (falsa), Carlos (verdadera), Dalia (verdadera). Salen 3 verdaderas."),
                Hypothesis("Carlos", false, "Si fuera Carlos: Aitor (verdadera), Blanca (falsa), Carlos (falsa), Dalia (verdadera). Salen 2 verdaderas."),
                Hypothesis("Dalia", true, "Si fuera Dalia: «Yo no fui» de Aitor (verdadera), «Fue Aitor» (falsa), «Fue Blanca» (falsa), «Yo no fui» de Dalia (falsa). Sale exactamente 1 verdadera, como dice el bibliotecario.")
            ),
            keyEvidence = setOf("t1", "t2", "t3", "t4", "c1"),
            solution = "Se prueba cada culpable posible y se cuentan las frases verdaderas. Solo si la culpable es Dalia hay exactamente una frase verdadera (la de Aitor)."
        ),
        CaseFile(
            id = "case07", title = "El servicio de plata", difficulty = 3,
            tagline = "El culpable siempre miente; los inocentes, nunca.",
            story = "Durante un banquete desapareció el servicio de plata. Lo robó exactamente uno de los cuatro camareros. El maître sabe que el culpable siempre miente y que los inocentes siempre dicen la verdad. Cada camarero hizo una declaración.",
            people = listOf(
                Person("Alba", "camarera"),
                Person("Bruno", "camarero"),
                Person("Clara", "camarera"),
                Person("Dani", "camarero")
            ),
            statements = listOf(
                Statement("t1", "Alba", "El culpable es Clara o Dani."),
                Statement("t2", "Bruno", "Alba dice la verdad."),
                Statement("t3", "Clara", "Yo no lo hice."),
                Statement("t4", "Dani", "Bruno miente.")
            ),
            timeline = listOf(
                TimeEntry("l1", "22:00", "Se sirve el postre; el servicio de plata aún está en el aparador."),
                TimeEntry("l2", "22:30", "Se descubre que falta.")
            ),
            clues = listOf(
                ClueItem("c1", "Regla del maître", "Hay un único culpable. El culpable siempre miente. Los inocentes siempre dicen la verdad.")
            ),
            question = "¿Quién robó el servicio de plata?",
            hypotheses = listOf(
                Hypothesis("Alba", false, "Si Alba mintiera (culpable), Bruno sería inocente y diría la verdad: «Alba dice la verdad» sería cierto, pero Alba miente. Contradicción."),
                Hypothesis("Bruno", false, "Si Bruno fuera el culpable, Alba sería inocente y diría la verdad, pero «el culpable es Clara o Dani» sería falso. Contradicción."),
                Hypothesis("Clara", false, "Si Clara fuera la culpable, Dani sería inocente y diría la verdad: «Bruno miente». Pero Bruno, inocente, dice la verdad. Contradicción."),
                Hypothesis("Dani", true, "Si Dani es el culpable: Alba (inocente) dice la verdad, porque es Dani; Bruno (inocente) dice la verdad, porque Alba dice la verdad; Clara (inocente) dice la verdad; Dani miente al decir que Bruno miente. Todo cuadra.")
            ),
            keyEvidence = setOf("t1", "t2", "t3", "t4", "c1"),
            solution = "Se prueba cada culpable y se comprueba si las declaraciones cuadran con la regla del maître. Solo Dani produce un escenario sin contradicciones."
        ),
        CaseFile(
            id = "case08", title = "El código de la caja fuerte", difficulty = 3,
            tagline = "Cuatro sospechosos, dos pistas falsas y una información clave.",
            story = "El jueves a las 17:42 se abrió sin forzar la caja fuerte de la joyería Brillante y faltan nueve piezas. La cámara grabó de espaldas a una persona con capucha en la trastienda entre las 17:40 y las 17:45. Estatura media, no se distingue si es hombre o mujer.",
            people = listOf(
                Person("Leandro Ferrer", "dueño"),
                Person("Carla Ibáñez", "encargada"),
                Person("Darío Sala", "dependiente"),
                Person("Eva Lozano", "limpiadora externa")
            ),
            statements = listOf(
                Statement("t1", "Leandro Ferrer", "A las 17:41 estaba en el banco pagando una factura. Tengo el justificante con la hora."),
                Statement("t2", "Carla Ibáñez", "Salí a comer a las 17:00 con mi hermana y volví a las 18:10. Ella lo confirmará."),
                Statement("t3", "Darío Sala", "Estaba solo en el almacén recontando existencias. No tengo testigos, pero yo no sé el código nuevo ni lo he visto."),
                Statement("t4", "Eva Lozano", "Yo limpio de 19:00 a 21:00; a esa hora de la tarde ni estaba. Eso sí, tengo llave de la puerta trasera.")
            ),
            timeline = listOf(
                TimeEntry("l1", "Lunes", "Se cambia el código de la caja fuerte."),
                TimeEntry("l2", "17:00", "Carla sale a comer."),
                TimeEntry("l3", "17:40", "Entra en la trastienda una persona encapuchada."),
                TimeEntry("l4", "17:42", "Se abre la caja con el código correcto."),
                TimeEntry("l5", "17:45", "La persona sale por la puerta trasera."),
                TimeEntry("l6", "18:00", "Darío da la alarma."),
                TimeEntry("l7", "18:10", "Carla vuelve de comer.")
            ),
            clues = listOf(
                ClueItem("c1", "Justificante bancario", "El banco confirma el pago de Leandro a las 17:41, en una sucursal a 20 minutos de la tienda."),
                ClueItem("c2", "El código", "El código nuevo solo lo conocen Leandro y Carla, y no está escrito en ningún sitio. A Darío se lo iban a dar el viernes."),
                ClueItem("c3", "Antecedentes", "Darío tuvo una denuncia por un hurto menor en 2015, archivada."),
                ClueItem("c4", "Puerta trasera", "Se abre libremente desde dentro. La cerradura exterior, con llave, no fue usada: no hay registro de apertura exterior."),
                ClueItem("c5", "Restaurante", "Carla pagó la comida con tarjeta a las 17:05. No hay más datos: el local no tiene cámaras y su hermana no precisa horas.")
            ),
            question = "¿Quién abrió la caja fuerte?",
            hypotheses = listOf(
                Hypothesis("Leandro, el dueño", false, "Conocía el código, pero el banco confirma que a las 17:41 estaba pagando a 20 minutos de la tienda."),
                Hypothesis("Carla, la encargada", true, "La caja se abrió con el código correcto y solo Leandro y Carla lo conocían. Leandro estaba en el banco. Carla es la única que conocía el código y no tiene coartada comprobable a las 17:42: su comida solo se confirma hasta las 17:05."),
                Hypothesis("Darío, el dependiente", false, "Tiene antecedentes y no tiene coartada, pero no conocía el código nuevo. Sus antecedentes son una pista falsa: no demuestran nada sobre este robo."),
                Hypothesis("Eva, la limpiadora", false, "Tiene llave de la puerta trasera, pero esa cerradura exterior no se usó y no conocía el código. Otra pista falsa."),
                Hypothesis("No hay datos suficientes para señalar a nadie", false, "Sí los hay: el código acota a dos personas y el banco descarta a una. Falta, eso sí, probar cómo lo hizo, pero la deducción es posible.")
            ),
            keyEvidence = setOf("c1", "c2", "c5"),
            solution = "Abrir la caja exigía conocer el código nuevo: solo Leandro y Carla. Leandro estaba en el banco. Los antecedentes de Darío y la llave de Eva son distracciones. La conclusión por eliminación es Carla; para sentenciarla habría que reunir pruebas adicionales, pero es la única hipótesis compatible con todo lo conocido."
        )
    )
}
