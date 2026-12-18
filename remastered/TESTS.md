# Validación de 0.21.0 en Linux

Con Java 25, Minecraft 26.3 y NeoForge 26.3.0.119 en Linux pasaron los 50 escenarios obligatorios, 49 del mod y uno de Minecraft, tanto con `./gradlew --offline clean build runGameTestServer` como en un MDK separado con el JAR en mods. También pasó `python verify_content.py`. Gradle informa de API obsoletas y no hay pruebas JUnit en src/test. El catálogo de 188 definiciones conserva paridad parcial.

El cliente del MDK reconoció 0.21.0, cargó recursos con Brasa-26.3.zip activo e inició el sonido con salida nula. Se detuvo manualmente tras la carga en modo sin pantalla. No se verificaron una partida gráfica, Windows, dos clientes ni rendimiento.

## Nuevos escenarios de GameTest

- magearea dispara seis explosivos. Comprueba daño directo y secundario, que un aliado quede ileso, los diez fragmentos de Ice Charge y la desaparición de los disparos.
- magepierce alinea dos enemigos, un aliado y otro enemigo. Ice Lance y Lightning Disc deben atravesar a los dos primeros y detenerse al llegar al aliado.
- mageguide desplaza al objetivo dos bloques tras lanzar Homing Spark. Comprueba el daño esperado y la retirada del proyectil.
- magecrowd comprueba los cinco efectos de área contra dos enemigos cercanos. Un aliado, un enemigo lejano y otro detrás de piedra deben permanecer intactos.
- magechain comprueba los tres niveles de daño de Chain Lightning y Lightning Web, el bloqueo del último salto por piedra y la protección de un aliado.
- mageretry fija el primer intento en Frost Ray e interpone un gólem aliado. Sin alternativas útiles, Arc también falla y quedan 100 puntos de maná. Con Blinding Flash disponible, el enemigo queda cegado y el saldo baja a 80. El gólem no recibe daño ni efectos.

mageeffects recorre ahora los 19 proyectiles, ocho canalizaciones y once ataques directos. Estas pruebas combinan llamadas a los controladores en un mundo de servidor y escenarios con IA activa. No miden la frecuencia natural de selección ni sustituyen una sesión de juego con clientes reales.

# Validación de 0.20.0 en Linux

En Linux con Minecraft 26.3, NeoForge 26.3.0.119 y Java 25, la compilación limpia con runGameTestServer pasó los 44 escenarios obligatorios (43 del mod y uno de Minecraft). En otro MDK con el JAR en mods pasaron los mismos 44. Las copias del JAR coincidieron por SHA-256.

## Cuatro escenarios nuevos

- outfit recorre las 32 piezas, comprueba ranura y capacidad, agota el objeto con hurtAndBreak y comprueba la retirada de atributos. Equipa cuatro piezas de fuego, comprueba el coste tras cada pieza, la ausencia de descuento en hielo y el reparto del coste de Rayo de fuego. Lanza Bola de fuego con seis puntos y recarga el sombrero en la mesa con dos cristales sin consumir un tercero.
- identify verifica la prioridad de la mano secundaria frente a la barra cuando el pergamino está en la principal. Comprueba la exclusión del inventario general, el rechazo del segundo cobro por libro conocido y la identificación desde la otra mano en creativo. Recorre las cuatro posiciones nuevas del sorteo de Aprendiz.
- upgrade aplica tres mejoras de almacenamiento y tres de sintonización en la mesa, rechaza un cuarto nivel y el exceso total, vincula la octava ranura y usa un tomo de Aprendiz. Comprueba con el códec de ItemStack el saldo, la selección y los componentes tras la lectura. Verifica el límite inferior de una varita especializada y las cuatro posiciones nuevas del sorteo de Avanzado.
- enchanted aplica las nueve mejoras a una varita maestra. Comprueba la inmutabilidad de los datos originales, el aumento de alcance, radio, duración y el enfriamiento. Comprueba los niveles guardados por una entidad de área, el gasto del método de impacto cuerpo a cuerpo, una baja atribuida al jugador, la recarga de una sola varita por absorción y las dos manos tras 50 ticks. No se midió el daño de un ataque manual de un cliente.

## Incidencias

La primera compilación de la seda utilizó un método inexistente para quitar la reparación. Se corrigió construyendo sus componentes explícitamente. Las pruebas iniciales de armadura y descubrimiento pasaron junto con los otros 40 escenarios. La primera implementación del condensador dependía de inventoryTick. Dos ejecuciones no mostraron recarga a los 50 ticks, incluso con el jugador en el recinto. Se sustituyó por un evento de servidor cada 50 ticks que procesa las 36 ranuras normales y la mano secundaria una vez por jugador activo.

El verificador Python contrasta 58 huellas de archivos de equipo, traducciones en dos idiomas, enlaces de modelo y ocho definiciones de equipo. Las pruebas no cubren todas las combinaciones de las nueve mejoras con los 188 hechizos, ni el comportamiento de otros mods.

El cliente del segundo MDK cargó el mod, los recursos, el motor de sonido y los atlas con SDL sin pantalla y salida de audio nula. No hubo errores del mod en el registro de arranque. Estaban presentes examplemod y Brasa. El cliente se cerró deliberadamente tras la carga. No se comprobó visualmente la armadura en partida. Permanecen pendientes las pruebas de Windows, clientes reales, reinicios de servidor convencional y rendimiento bajo carga.

# Validación de 0.19.0 local

En Linux con Java 25, Minecraft 26.3 y NeoForge 26.3.0.119, `./gradlew --offline clean build runGameTestServer` pasó los 40 escenarios obligatorios. Se repitió runGameTestServer en un segundo MDK con el JAR copiado a mods. Pasaron los mismos 40 (39 del mod y uno de Minecraft). NeoForge actualizó el archivo TOML de la versión anterior para incorporar las opciones nuevas. Se conservaron avisos de obsolescencia de auxiliares de GameTest.

## Escenarios nuevos y ampliados

- mageloot mata a un mago malvado con daño sin jugador y comprueba la entrega de tres a cinco cristales. La elección de libro se comprueba por separado, pasando del misil solo a un equipo con Bola de hielo. La probabilidad y el incremento de Saqueo se contrastan en el JSON. No se estimaron por muestreo.
- magemana alterna la opción dentro de un bloque con restauración, comprueba el modo clásico, selección sin saldo, coste inicial del rayo, cancelación al no poder pagar otro pulso y recarga limitada.
- shop comprueba el cobro real del menú usando una oferta controlada de oro, ofertas generadas, nivel de varitas, tomos, reposición, conservación de usos y tope de 12. customers usa dos jugadores de prueba conectados al mismo servidor con canales internos y dos libros distintos. Comprueba acceso exclusivo y relevo del cliente.
- variants prueba el talismán con zombi, esqueleto y legión, la etiqueta de no muertos, el vínculo tras reconstrucción y el resultado sin el objeto. army y zones usan los tipos nuevos. spirits comprueba además salud, silla, monta y desmontaje.
- control comprueba el hechizo Baba y slimerider verifica tamaño, resistencia a asfixia, rechazo de otro pasajero, daño, lentitud y retirada al caducar.
- remnant verifica atributos, resistencia mágica, serialización del origen y lectura de los siete valores de Element. No se forzó cada resultado aleatorio del botín.
- wild comprueba la supervivencia sin dueño de dos espectros y un fénix, la adquisición de un mago neutral y el daño. biomes comprueba los pesos en los datos de tres biomas cargados, sin medir frecuencia en partidas.
- obstacle ejecuta el controlador de forma determinista con un destino bloqueado. Verifica los 60 ticks de espera, 40 de trabajo, protección de roca madre y desactivación. Falta comprobar con mods de protección externos.
- verify_content.py contrasta los registros con living.json, los 12 huevos, traducciones, 12 huellas nuevas y los valores del botín del mago. También verifica recursos del catálogo de hechizos.

## Incidencias de desarrollo

El caballo espiritual requería la etiqueta can_equip_saddle. Se añadió y se verificó el montaje real del jugador de prueba. Una compilación concurrente durante otro ensayo retiró temporalmente Routes$Journey y el servidor de desarrollo abortó. Se repitió la compilación limpia sin sobrescribir clases en uso y se validó el JAR aparte. No se superponen builds y GameTests del mismo directorio.

El cliente del segundo MDK inició con SDL sin pantalla y salida de sonido nula. Se cargaron ebwizardry, atlas y motor de sonido sin errores del mod en el registro. Estaban presentes examplemod y el paquete Brasa. Se detuvo el proceso deliberadamente tras la carga. Los modelos usan animación Java. No se inspeccionaron en una partida. Faltan Windows, dos clientes reales, pruebas de reconexión y reinicio en servidor convencional, descarga de chunks durante combate y mediciones de carga. Los servidores GameTest no sustituyen esas comprobaciones.

# Validación de 0.18.0 en Linux

Con Java 25, NeoForge 26.3.0.119 y Minecraft 26.3 pasaron los 31 escenarios obligatorios (30 del mod y uno de Minecraft) tanto en el proyecto como en otro MDK con el JAR en mods.

- repertoire recorre las 20 posiciones del sorteo de nivel y 192 equipamientos entre escuelas y facciones. Verifica la ausencia de duplicados y el nivel y especialización de la varita. Lee npc=false con el códec de Fireball sin invalidar su definición para jugadores.
- mageeffects comprueba un impacto por proyectil, un pulso por rayo y el resultado de cada efecto directo. Son 26 ataques. No cubre todas sus variantes, duraciones y resistencias.
- magebeam comprueba la preparación, el estado activo y la pérdida de 15 puntos de vida tras cinco pulsos de daño eléctrico.
- interrupt interpone un gólem aliado en un rayo de escarcha. Comprueba la interrupción sin daño adicional, el reinicio tras la espera y la cancelación por interferencia arcana.
- magestate comprueba el equipo al reconstruir la entidad. Queda pendiente reiniciar un servidor convencional con jugadores reales.

El verificador estático contrasta los 26 permisos de IA del catálogo antiguo y la definición de ejemplo. No se ha probado la instalación del datapack en un mundo con jugadores, Windows ni el rendimiento con carga.

El cliente del segundo MDK cargó ebwizardry, los atlas y el motor de sonido con SDL sin pantalla y salida de audio nula. Estaban presentes examplemod y Brasa. Se detuvo deliberadamente tras la carga. No se verificaron las animaciones en partida.

# Validación de 0.17.0 en Linux

Java 25, NeoForge 26.3.0.119 y Minecraft 26.3. Se añadieron tres escenarios de GameTest.

- mages genera ambas entidades con equipo, comprueba la adquisición de objetivos y la preparación sin daño inicial. Un gólem aliado interpuesto deja intactos a ambos magos durante el primer intercambio. Se comprueban curaciones de cuatro y ocho puntos y el daño de los ataques tras retirar el gólem.
- magestate verifica la elección de misil frente a inmunidad al hielo, invisibilidad, creativo, equipo compartido, muro, bloqueo de curación y recuperación al retirar la interferencia. Se guardan ambos magos, se recrean desde los datos y se comprueban UUID, apariencia, escuela, salud y varita antes de reinsertarlos.
- shop abre el menú real con un jugador de prueba conectado. Comprueba las cuatro ofertas, la exclusividad de sesión, venta de un libro por cinco cristales, rechazo de pago incompleto y compra descontando ambas entradas. Verifica el descubrimiento, cierre, lectura de los usos y del libro ofrecido, rechazo del mago malvado y la relación de ambas facciones con un jugador de supervivencia.
- verify_content.py compara los hashes de 28 texturas con los archivos originales y comprueba los huevos y traducciones. Los escenarios no prueban todas las combinaciones posibles de ofertas ni simulan intercambios concurrentes de dos clientes humanos.

La compilación limpia y runGameTestServer pasaron los 27 escenarios obligatorios en el proyecto y en el segundo MDK con el JAR en mods. Las dos copias del JAR dieron el mismo SHA-256. Se mantienen avisos de obsolescencia en el registro de pruebas y el auxiliar de jugadores de GameTest. El primer intento del duelo se corrigió para distinguir el disparo de la curación. La prueba de comercio distingue el jugador conectado de GameTest, que informa del modo creativo, de un jugador de prueba creado expresamente en supervivencia.

Se inició runClient en el segundo MDK con SDL sin pantalla y sonido nulo. Se cargaron los recursos de ebwizardry, el motor de sonido y los atlas sin errores registrados del mod. Estaban presentes examplemod y Brasa. El proceso se detuvo deliberadamente. Las animaciones de los magos se realizan en Java. Queda pendiente la inspección de las capas en partida, la prueba de un servidor convencional, Windows y las mediciones de rendimiento.

# Validación 0.16.0 en Linux

En el proyecto, 24 escenarios obligatorios superados con Java 25, Minecraft 26.3 y NeoForge 26.3.0.119. Se conservan las pruebas de la versión anterior. Los dos nuevos escenarios usan jugadores de GameTest y criaturas con IA desactivada como blancos.

- legend invoca el fénix con una varita maestra, comprueba el coste de 150 y lo restaura desde los datos guardados. Verifica salud 30 e inmunidad al fuego. Antes del primer ataque comprueba la altura, el objetivo y la salud íntegra del enemigo. En el tick 90 exige daño y fuego en el enemigo y salud completa en el aliado. Luego invoca el gigante por 100 de maná, lo restaura y comprueba altura de 2,9 bloques, inmunidad a la escarcha de los hechizos que usan Burst.frostImmune y 300 ticks de escarcha al ejecutar el golpe. A los 610 ticks comprueba que el fénix haya desaparecido y el gigante siga vivo.
- shadow invoca el espectro por 100 de maná. Tras restaurarlo comprueba salud 30 e inmunidad al marchitamiento. En el tick 25 verifica que haya elegido al enemigo sin dañarlo. En el tick 65 comprueba una pérdida mínima de ocho puntos de salud y marchitamiento.
- En ambas pruebas la restauración implica serializar y volver a crear la entidad con el mismo UUID, propietario y vencimiento. Queda por verificar la recarga de chunks, desconexión del propietario y reinicio completo del servidor.
- verify_content.py compara los SHA-256 de los dos PNG originales, cuenta las piezas declaradas en las dos mallas y verifica los nombres en ambos idiomas. Esta prueba no comprueba el aspecto dentro de una partida.

Se repitieron los 24 escenarios en un MDK separado con el JAR en mods. La compilación de pruebas y la copia instalada tenían el mismo SHA-256. El cliente de ese MDK abrió una ventana SDL sin pantalla, cargó mod/ebwizardry con Brasa y examplemod e inició los atlas y el motor de sonido con salida nula. Se detuvo tras el arranque. Las animaciones de esta versión se calculan en Java. No se verificaron en una partida gráfica ni se midió el rendimiento.

# Validación 0.15.0 en Linux

Java 25, Minecraft 26.3, NeoForge 26.3.0.119. La compilación limpia y runGameTestServer pasaron 22 escenarios obligatorios en el proyecto y en otro MDK con el mismo JAR en mods. Son 21 escenarios del mod y uno del juego. Los once escenarios nuevos agrupan varias pruebas y no representan 188 ensayos completos de todas las condiciones.

- army comprueba rechazo sin maná, cantidad, coste, equipo, propietario, afinidad y caducidad de grupos de criaturas.
- battle y travel ejercitan efectos ofensivos, canalización, movimiento, maldiciones, cocina y mesa portátil.
- zones comprueba gasto y creación de campos, daño inmediato, trampa y aparición de zombis. No recorre todas las fases de cada campo.
- terrain comprueba bloques temporales, acceso al cofre de Ender, minería, cultivo y control del tiempo según reglas. No valida la retirada natural de cada bloque.
- cataclysm verifica que aparezcan los proyectiles y el campo, además del daño o estado inicial en ataques de área. No sigue cada proyectil hasta el impacto.
- gear verifica equipo, disparo, imbuición y retirada al forzar el vencimiento. No simula un cofre durante una desconexión.
- spirits comprueba vínculo, afinidad, montura del caballo y conversión de vaca en champiñaca.
- control verifica efectos, vínculo con el objetivo, montura de posesión y liberación al forzar el vencimiento.
- routes verifica empuje del garfio, captura y suelta de tierra, guardado de destinos y rechazo sin círculo. Verifica el plazo de 75 ticks y adelanta el vencimiento para comprobar la llegada.
- revival usa dos jugadores de prueba en equipo. Se estableció salud cero y se llamó a die para provocar la muerte. El intento temprano fue rechazado sin gasto. Tras 205 ticks se verificaron gasto, nueva entidad de jugador, mitad de salud y posición.

En el segundo MDK, runClient con SDL offscreen y sonido nulo abrió ventana, incorporó mod/ebwizardry al gestor de recursos, cargó los atlas e inició el motor de sonido. Se detuvo el proceso deliberadamente. Estaban presentes examplemod y el paquete Brasa. Hubo avisos del icono de ventana, servicios externos y modelo del bloque de ejemplo. No se jugó una partida gráfica. Ningún resultado acredita Windows, un servidor de producción, dos clientes reales, equivalencia con el binario original ni rendimiento.

Repetir con `python verify_content.py`, `python coverage_report.py` y `./gradlew clean build runGameTestServer`. El índice de origen se puede regenerar con `python audit.py` si se conserva ../src y javalang 0.13.0. La prueba de inventario comprueba libros reutilizables con los cuatro niveles de varita. La comprobación estática incluye las 188 definiciones, traducciones, costes y modelos.

# Validación 0.14.0 en Linux

Con Java 25, Minecraft 26.3 y NeoForge 26.3.0.119 se completaron las once pruebas obligatorias del servidor de GameTest en el proyecto y en un segundo MDK con el JAR en mods. Diez escenarios proceden del mod y uno de Minecraft. Los jugadores de los escenarios son jugadores de prueba. Las tareas JUnit no tienen fuentes.

- familiars comprueba la carga de diez ticks, el cobro de 40 y las propiedades del Blaze. En el tick 50 el enemigo aún tenía sus 24 puntos. En el 90 tenía como máximo 19 y estaba ardiendo. El aliado interpuesto conservó 24 puntos y no ardió. El gólem costó 15 de maná, se identificó como minecraft:snow_golem y rechazó al Blaze aliado como objetivo. Se protegió al gólem de daños ambientales para aislar la caducidad. Seguía activo 605 ticks después de su creación y el Blaze ya se había retirado.
- snowshot comprueba el consumo de un punto, el rechazo sin maná y el impacto en un Blaze salvaje, cuya salud pasó de 20 a 17.
- bounds bloquea las columnas de invocación y verifica que el intento no consume maná ni activa enfriamiento. Con espacio disponible crea ocho gólems, comprueba el rechazo sin coste del noveno y vuelve a lanzar después de eliminar uno. Se usó la configuración predeterminada.
- reloadMob guarda la entidad con TagValueOutput, reconstruye con TagValueInput y EntitySpawnReason.LOAD, comprueba el UUID, el dueño y la caducidad, retira la entidad anterior y reinserta la copia. Se aplicó a ambos espectros, el elemental de tormenta, el Blaze y el gólem de nieve. Los escenarios continúan con las copias. No es un reinicio del servidor.
- verify_content.py comprobó las 65 definiciones, libros, idiomas y recursos, además de la variante de duración de examples/blaze. No se activó el ejemplo en una partida.

SHA-256 del JAR probado
`2f1bb6a87480f2023c67a186c622f0991f8f01f2b2605f1f372e4a0cf42c8357`

El cliente del segundo MDK inició con SDL offscreen, salida de audio nula y el paquete Brasa-26.3.zip ya presente. Cargó recursos de Wizardry, sonido y animaciones sin avisos específicos de Wizardry. El proceso se terminó deliberadamente después de la carga. Faltan la revisión visual y auditiva en partida, Windows, varios jugadores reales, reinicio y mediciones de rendimiento.

# Validación 0.13.0 en Linux
Se ejecutaron compilaciones Gradle después de los módulos de clima, invocaciones, configuración, sigilos y espectro de hielo. Pasaron las ocho pruebas obligatorias en el proyecto y en el segundo MDK cargando el JAR desde mods. Son siete escenarios de Wizardry y uno de Minecraft. Las tareas JUnit no tienen fuentes. El entorno usó Minecraft 26.3, NeoForge 26.3.0.119 y Java 25.

- weather valida la carga de 15 ticks, la lluvia entre 6000 y 17999 ticks y el despeje. Comprueba el rechazo de la tormenta bajo techo, un salto secundario de diez puntos invocado directamente y el coste del lanzamiento real bajo cielo abierto. No cuenta las descargas aleatorias ni comprueba estadísticamente la probabilidad del 20 %.
- summons comprueba el coste de 40 y 100, la carga, la salud inicial de 20 y 30, la preferencia por un enemigo frente a un aliado, el primer arco de tres puntos y el disco de doce. Se deja al espectro sin IA para verificar su retirada al caducar. Se comprueba que el aliado conserve 20 puntos.
- icepet comprueba coste, carga y ausencia de daño anticipado. El primer fragmento reduce de 20 a 14 la salud del objetivo y aplica escarcha. El espectro desaparece al terminar el plazo.
- sigils verifica 6 y 8 puntos de daño inmediato, dos cobros de 10, fuego restante de al menos 195 ticks y escarcha de amplificador 1 con al menos 195 ticks restantes.
- Continúan pasando casting, fields y hammer. verify_content.py coteja el catálogo de 62 identificadores con las propiedades inventariadas, los libros, traducciones, texturas, eventos de sonido y las recetas de cristales.
- El cliente del segundo MDK cargó recursos y motor de sonido con SDL offscreen, el paquete Brasa-26.3.zip presente y sin salida de audio física. Se cerró deliberadamente tras la carga. Se registró un aviso de modelo del bloque de examplemod. Falta observar el renderizado en partida y escuchar los efectos.
- No se probaron Windows, jugadores reales, reinicios, cambios de dimensión, límites de invocación con configuración modificada ni carga masiva. No se han medido FPS, TPS, MSPT, memoria o tráfico.

SHA-256 del JAR probado
`72dfb7a0cf342f95370e14c30b1bd2382eb902c8a42dd2e5dc7c783a99856347`

# Validación 0.12.0 en Linux

Se utilizó Java 25, Minecraft 26.3 y NeoForge 26.3.0.119. La compilación limpia y runGameTestServer pasaron las cuatro pruebas obligatorias, tres de Wizardry y una de Minecraft. No hay pruebas JUnit. Los jugadores de GameTest son jugadores de prueba integrados.

- El escenario fields comprueba maná insuficiente, coste de 10 y 60, carga de la nube, enfriamientos y rechazo del solapamiento sin cobro. Verifica dos entidades aptas para guardarse y la ida y vuelta de sus datos con el codec JSON. No se probó un reinicio ni la descarga del chunk.
- Se comprobó que el sigilo se mantuviera ante un aliado y una criatura invulnerable. Dos víctimas con diez puntos quedaron con cuatro y seis. Se verificó el consumo de una sola construcción y la retirada de otro sigilo por su propietario. No se probó el límite de tres saltos con cuatro víctimas.
- El gólem conservó 100 puntos en el tick 140 y tenía 92 en el 160 y 84 en el 310. El aliado mantuvo sus diez puntos y la nube ya había desaparecido en el tick 605.
- La primera ejecución con una entidad invulnerable falló en el tick 4. Tras excluir de forma explícita los objetivos con invulnerabilidad permanente, el escenario pasó. La primera versión de la prueba tampoco compilaba por el cambio de nombre de setPermanentlyInvulnerable.
- verify_content.py cotejó 55 definiciones, recursos, sonidos, libros y el ejemplo de datapack. El ejemplo no se activó en una partida. No se han medido FPS, TPS, memoria ni red. Pendientes Windows, multijugador real y verificación visual en partida.

En el segundo proyecto NeoForge se cargó ebwizardry-0.12.0-local.jar desde mods y volvieron a pasar las cuatro pruebas. El SHA-256 del binario probado es 627259b239f3aad0515c0f3f7c5433ee5e5326560f2b879615df3ea61bb6c5cd.

La reconstrucción con Gradle desde una extracción limpia de las fuentes y los recursos, usando las dependencias disponibles en caché, produjo el mismo SHA-256. El modelo del sigilo generó una advertencia inicial por la referencia particle ausente. Se agregó esa referencia al atlas de objetos y a verify_content.py.

El segundo arranque del cliente en el MDK con SDL offscreen, audio sin salida y el paquete Brasa-26.3.zip ya presente cargó recursos y sonido sin la advertencia del sigilo. Se terminó el proceso deliberadamente tras la carga. No fue una partida manual ni un cierre normal.

# Validación 0.11.0 en Linux
La batería de GameTests incluye una prueba de Minecraft, la prueba compuesta de Wizardry y una específica para el martillo. Las pruebas usan jugadores integrados. El segundo proyecto es un MDK de ejemplo con el JAR en mods.

- Aura estática. Se verificaron la vinculación, el consumo de 40 puntos, los 600 ticks registrados, el enfriamiento y el guardado de la varita. Con aura en ambos gólems, un golpe cercano de dos puntos provocó una única respuesta de cuatro. No hubo respuesta a diez bloques ni ante una fuente con el tipo de daño de flecha. No se disparó una flecha real en esta prueba.
- Martillo. Se rechazaron el techo, el maná insuficiente y la carga anticipada. Se comprobaron el cobro de 100 puntos, el enfriamiento, la aparición de una sola construcción, el componente de modelo, los 50 bloques de caída, los diez puntos de daño directo y la ausencia de descarga anticipada. Se midieron ocho víctimas en la primera descarga, seis puntos de daño por descarga, una segunda descarga y la exclusión del propietario, el aliado y una criatura fuera de radio. Se comprobó que el martillo existiera en el tick 598 y hubiera desaparecido en el 603.
- En la primera configuración coincidían dos jugadores de prueba con el mismo nombre. La descarga afectó a siete enemigos de los ocho previstos. Tras separar los escenarios apareció otro fallo de exclusión con un gólem situado en el borde. Se trasladaron el origen y el control a posiciones interiores y se verificó el control también durante el segundo pulso. No se aisló la causa exacta de los fallos iniciales.
- Se conservan la geometría del martillo y el PNG original. El primer arranque indicó que la textura en entity no pertenecía al atlas de objetos. Se trasladó a item y solo se actualizaron sus dos referencias en el modelo. Se comprobaron estáticamente 53 definiciones y libros, traducciones, recetas de cristal y cabeceras Ogg. Faltan pruebas de interfaz y orientación del modelo en partida, Windows, multijugador real y rendimiento.

~~~
BUILD SUCCESSFUL in 3s
[02:08:06] [Server thread/INFO] [minecraft/GameTestServer]: All 3 required tests passed :)
BUILD SUCCESSFUL in 1m 2s
 - ebwizardry (jar(mods/ebwizardry-0.11.0-local.jar))
[02:08:23] [Server thread/INFO] [minecraft/GameTestServer]: All 3 required tests passed :)
BUILD SUCCESSFUL in 43s
27f930c79d67e1046ed0f42d49ba93243afc87a83354873906bcdc43f0df2518  build/libs/ebwizardry-0.11.0-local.jar
[02:07:27] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[02:07:29] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[02:07:42] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente cargó los recursos de Wizardry y Brasa sin repetir el aviso de textura del martillo. Se usaron vídeo fuera de pantalla y audio virtual. Se envió SIGTERM tras la carga y por eso runClient terminó de forma forzada. No se inspeccionó el martillo en una partida.

# Validación 0.10.0 en Linux
El servidor GameTest ejecuta una prueba de Minecraft y una prueba compuesta de Wizardry con jugador integrado. La instancia separada usa un MDK de ejemplo con el JAR instalado en mods.

- Chispa perseguidora. Se rechazó un intento con nueve puntos de maná. El lanzamiento con recursos suficientes costó diez y se rechazó la repetición inmediata. El blanco situado a un bloque del eje y a cinco de distancia frontal recibió seis de daño. La criatura posterior y el aliado interpuesto quedaron intactos.
- Disco eléctrico. Se rechazó la liberación anticipada. Tras cinco pasos de preparación consumió 25 de maná y entró en enfriamiento. El objetivo frontal y el lateral recibieron doce puntos cada uno. Un aliado y un gólem tras la pared conservaron la salud.
- Duración sin impacto. Para mantener el ensayo dentro de la estructura se serializó cada definición y se cambió solo su alcance a dos bloques en memoria. Se hicieron avanzar ambos proyectiles paso a paso en el servidor. Caducaron en los pasos 50 y 30 respectivamente. Se comprobó la pérdida de velocidad de la chispa y la velocidad constante del disco. Los ensayos de daño anteriores usan los datos originales.
- El verificador contrasta las 51 definiciones, modelos, traducciones, recetas de cristales y cabeceras Ogg. No se midieron rendimiento, multijugador real ni compatibilidad con Windows.

~~~
[19:14:16] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 35s
 - ebwizardry (jar(mods/ebwizardry-0.10.0-local.jar))
[19:14:43] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 34s
d5d463fe57d48e220df767c490ed65e1a741bf9840e1b7ae9070b9e9748af8cd  build/libs/ebwizardry-0.10.0-local.jar
[19:15:01] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[19:15:02] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[19:15:07] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente de desarrollo cargó los recursos de Wizardry y Brasa con vídeo fuera de pantalla y audio virtual. Se detuvo mediante SIGTERM tras la carga, por lo que runClient terminó de forma forzada. No se comprobó la representación ni el sonido en una partida.

# Validación 0.9.0 en Linux
Dos GameTests requeridos por instancia. Uno de Minecraft y otro compuesto de Wizardry. La segunda instancia es un MDK de ejemplo con el JAR en mods. Se usa un jugador integrado.

- Embestida. Se llamó manualmente al paso de servidor para verificar diez impulsos horizontales de velocidad 2 y fin del efecto, bloqueo contra una pared, coste, enfriamiento, daño de 8 y empuje al primer contacto. No se midió la distancia recorrida desde un cliente ni se probó la defensa contra ataques simultáneos.
- Parálisis. Se comprobó el coste al fallar contra un muro, la carga, el daño de 4 y la duración de 100 ticks en el gólem. Se aplicó directamente el efecto al jugador integrado y se comprobaron 50 ticks y el atributo de salto. Se verificó la restauración de IA tras retirar el efecto, tras expirar una variante de dos ticks y tras recibir daño hasta quedar con cuatro puntos de vida. Una criatura que ya tenía la IA desactivada la conservó así.
- Validación estática de las 49 definiciones, modelos de libro, claves EN/ES, ocho pares de recetas y cabeceras de sonido. No se probaron Windows, multijugador real, recarga de chunks ni rendimiento.

~~~
[19:09:12] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 30s
 - ebwizardry (jar(mods/ebwizardry-0.9.0-local.jar))
[19:09:34] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 21s
d6bcaa9f496dd12f8aa1aa0b5bb91376d0a83bc615dda8f1445893f42fa41d2a  build/libs/ebwizardry-0.9.0-local.jar
[19:09:55] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[19:09:56] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[19:10:02] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente cargó los recursos de Wizardry y Brasa sin pantalla y con audio virtual. Se cerró mediante SIGTERM tras iniciar el motor de sonido y runClient terminó de forma forzada. No se comprobó la apariencia ni el sonido en partida.

# Validación 0.8.0 en Linux
En el proyecto y en una instancia MDK con el JAR instalado se ejecutaron dos GameTests requeridos, uno de Minecraft y otro compuesto de Wizardry. Este último utiliza un jugador integrado y llamadas al motor del servidor. No son 47 sesiones independientes.

- Arco eléctrico. Se probó la varita de novato con un objetivo fuera de alcance, otro tras un bloque y maná insuficiente. Se comprobó que un fallo no consume maná y que un impacto válido cuesta 5 y causa 3 de daño al primer enemigo. Un aliado interpuesto, un objetivo posterior y uno lejano quedaron intactos. Se verificó el rechazo de un lanzamiento inmediato y la expiración del enfriamiento.
- Destello cegador. Se comprobaron maná insuficiente, lanzamiento sin enemigos válidos y consumo de 20. La ceguera de nivel I duró 300 ticks según el efecto registrado, tanto en el límite de cinco bloques como tras un muro. Se excluyeron el lanzador, el aliado, el soporte de armadura y el objetivo fuera de la esfera. No se midió el comportamiento posterior de la IA.
- El verificador comparó las definiciones con el inventario, revisó los modelos y nombres EN/ES de los 47 libros, ocho pares de recetas y las cabeceras de audio. Sin pruebas de rendimiento, Windows ni multijugador real.

~~~
[19:00:40] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 30s
 - ebwizardry (jar(mods/ebwizardry-0.8.0-local.jar))
[19:01:07] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 21s
e1ea6ae35d5380be4e36c63563a60e44700258f4bafe743364be53f58569b4f1  build/libs/ebwizardry-0.8.0-local.jar
[19:01:24] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[19:01:26] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[19:01:32] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente cargó los recursos de Wizardry y Brasa sin pantalla y con audio virtual. Se cerró mediante SIGTERM después de iniciar el motor de sonido, por lo que runClient terminó de forma forzada. No se comprobó la apariencia ni la reproducción audible dentro de una partida.
 
# Validación 0.7.0 en Linux
Se ejecutó una prueba de Minecraft y otra compuesta de Wizardry tanto en el proyecto como en un MDK de ejemplo con el JAR instalado. La prueba usa un jugador integrado y llamadas controladas a los métodos de uso de la varita. No son 45 partidas independientes.

- Rayo celestial. Se rechazaron maná insuficiente, carga incompleta y techo. Se retiró el techo y se comprobó el lanzamiento sobre el bloque pese a una entidad interpuesta. El gólem cercano perdió cinco puntos sin arder ni recibir empuje. El aliado, el objetivo lejano y la entidad interpuesta quedaron intactos. Se comprobaron el cobro de 40 puntos, el rechazo inmediato del segundo lanzamiento y la expiración del enfriamiento.
- Red de relámpagos. Durante los primeros 15 ticks simulados no hubo cobro. El primer pulso consumió ocho puntos e infligió 5, 4 y 3 de daño. El segundo, con un muro delante, consumió siete. El siguiente intento sin maná terminó el uso y activó el enfriamiento. No se verificó la trayectoria visual ni el daño sostenido contra jugadores.
- El análisis estático comparó 45 definiciones, ocho pares de recetas, textos EN/ES, modelos y cabeceras Ogg. No se midió rendimiento ni se probó Windows o multijugador real.

~~~
[18:54:16] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 30s
 - ebwizardry (jar(mods/ebwizardry-0.7.0-local.jar))
[18:54:49] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 25s
7dec9003bdfd158ff9d004bc767e3970c02f2e6e7cc3181d985f1b7ef3b08ee0  build/libs/ebwizardry-0.7.0-local.jar
[18:55:06] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[18:55:07] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[18:55:13] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente de desarrollo cargó los recursos de Wizardry y Brasa sin pantalla y con audio virtual. Se cerró mediante SIGTERM después de iniciar el motor de sonido. Por ello runClient finalizó de forma forzada. No se vio ni escuchó el rayo en una partida.
 
# Validación 0.6.0 en Linux
Se ejecutó una prueba de Minecraft y otra compuesta de Wizardry con un jugador integrado tanto en el proyecto como en el MDK de ejemplo con el JAR instalado. No son 43 partidas independientes.

- Relámpago en cadena. Se verificó el fallo sin objetivo, contra un muro y con maná insuficiente. Se simularon cinco ticks de uso. Se comprobaron los 25 puntos de coste, el enfriamiento, los daños de 10, 8 y 6, el límite de cinco secundarios y el de dos terciarios en una rama. Se comprobó que el equipo del lanzador no recibiera daño.
- Pulso eléctrico. Se verificó el rechazo en el aire, el cobro único, el daño de 8 a tres bloques, la exclusión de un objetivo en la esquina del volumen, la protección de aliados, la velocidad horizontal de 0,8 y la ausencia de empuje al coincidir las posiciones horizontales.
- verify_content.py contrastó las 43 definiciones y comprobó los modelos, las claves de traducción, ocho pares de recetas y las cabeceras de los sonidos. Sin pruebas de carga masiva, Windows ni usuarios externos.

~~~
[18:50:34] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 26s
 - ebwizardry (jar(mods/ebwizardry-0.6.0-local.jar))
[18:51:01] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 25s
c83a93a75885d7efbf20fa50c82f0df030d34952977281c10c14df816c4682fc  build/libs/ebwizardry-0.6.0-local.jar
[18:51:19] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[18:51:20] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[18:51:25] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
Se cargaron los recursos de Wizardry y Brasa en el cliente de desarrollo sin pantalla y con audio virtual. Se envió SIGTERM tras la carga, de modo que runClient terminó de forma forzada. No se comprobó la apariencia en partida ni la reproducción audible.
 
# Validación 0.5.0 en Linux
El servidor de GameTest ejecuta una prueba de Minecraft y una prueba compuesta de Wizardry. El jugador está integrado en la prueba. Los tiempos de uso de la varita se introducen por medio de onUseTick. Para el daño repetido de Rayo eléctrico se dejan pasar diez ticks del servidor entre los dos impactos.

- Los cinco rayos se activaron con la varita maestra. Se comprobaron el daño al primer objetivo, la protección del objetivo posterior, la obstrucción con un bloque, el coste de ambos pulsos y el cese por agotamiento en los rayos sin carga.
- El Rayo de fuego prendió al objetivo. Drenaje vital subió la salud de 10 a 10,7. El Rayo de purificación no cobró durante la preparación, aplicó 60 ticks de ceguera, infligió cuatro puntos a un zombi y entró en enfriamiento al soltar.
- El gólem alcanzado por Rayo eléctrico tenía 97 puntos de salud al inicio y al octavo tick, y 94 en el décimo. Se consumieron cinco puntos de maná.
- La prueba anterior de Carga de hielo esperaba 100 de salud tras la explosión, pero obtuvo 94 en ambos entornos. Un fragmento de hielo causa seis puntos. Ahora se verifica la salud antes de mover los fragmentos y se comprueba después que cualquier daño al objetivo secundario concuerde con la escarcha y el daño del fragmento. No se fuerza una trayectoria aleatoria determinada.
- verify_content.py compara 41 definiciones con el inventario original, ocho pares de recetas, claves EN/ES, texturas y cabeceras Ogg. El análisis estático no garantiza la reproducción de audio.
- No se validaron multijugador real, Windows, rendimiento ni interacción manual. Se mantienen los avisos de obsolescencia de getKey y makeMockServerPlayerInLevel en las pruebas.

## Resultados del proyecto y de la instalación en el MDK de ejemplo
~~~
[18:46:37] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 42s
 - ebwizardry (jar(mods/ebwizardry-0.5.0-local.jar))
[18:46:46] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 42s
23ff701770da96af9913c712371c6083fcb137f766ece1e5d080b13807823951  build/libs/ebwizardry-0.5.0-local.jar
[18:47:02] [Render thread/INFO] [mojang/Window]: Created window using SDL video driver: offscreen
[18:47:04] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[18:47:09] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
~~~
El cliente de desarrollo cargó Brasa y Wizardry con vídeo fuera de pantalla y audio virtual. Se detuvo intencionalmente tras la carga de recursos. No se inspeccionó una partida ni se escucharon los sonidos.

# Validación local 0.4.0 en Linux
Se ejecutaron dos GameTests requeridos en cada instancia. Uno es de Minecraft y otro agrupa las comprobaciones del mod con un jugador embebido. No son 37 sesiones de juego independientes.

- Los seis proyectiles de área se lanzaron contra un grupo. Se comprobó vida del blanco directo y del secundario, objetivo fuera de radio, lanzador, maná, enfriamiento, límite de cuatro chispas, fuego, veneno, humo, empuje y escarcha. La cantidad de fragmentos se cotejó en JSON. No se midieron todos sus impactos aleatorios.
- Los ocho hechizos de utilidad se verificaron con condiciones válidas e inválidas, incluido un muro frente a Curar aliado. Se comprobó la variación de velocidad en servidor, sin conexión real de cliente.
- El fallo previo de empuje se produjo con objetivos fuera de una estructura demasiado pequeña. Se amplió el campo, se midió desplazamiento o velocidad positiva y se repitieron las pruebas. Persisten las limitaciones históricas sobre daño consecutivo.
- La segunda instancia usa el MDK de ejemplo, carga Wizardry desde run/mods y activa ebwizardry.tests. El cliente cargó Brasa sin pantalla ni dispositivo de audio. Se cerró mediante SIGTERM tras iniciar, de ahí el código 143. No se comprobó la apariencia ni la prioridad en pantalla. Se observaron avisos de conectividad de Mojang y del bloque del mod de ejemplo.
- No se probó un launcher convencional ni una partida multijugador. No se modificó la EULA del servidor de producción ni se midió rendimiento.

La última compilación limpia y los dos GameTests volvieron a pasar en 31 segundos. El JAR resultó idéntico byte por byte al probado en la segunda instancia.

## Evidencia
~~~
[18:03:18] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 46s
 - ebwizardry (jar(mods/ebwizardry-0.4.0-local.jar))
[18:04:10] [Server thread/INFO] [minecraft/GameTestServer]: All 2 required tests passed :)
BUILD SUCCESSFUL in 53s
 - ebwizardry (jar(mods/ebwizardry-0.4.0-local.jar))
[18:03:35] [Render thread/INFO] [minecraft/ReloadableResourceManager]: Reloading ResourceManager: vanilla, vanilla, file/Brasa-26.3.zip, mod_resources, mod/neoforge, mod/ebwizardry, mod/examplemod
[18:03:47] [Render thread/INFO] [minecraft/SoundEngine]: Sound engine started
[18:03:48] [Render thread/INFO] [ne.ne.ne.cl.en.an.js.AnimationLoader/]: Loaded 0 entity animations
~~~
