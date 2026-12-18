# Arquitectura
El servidor valida el uso mediante la interacción normal de Minecraft. Los componentes de la varita viajan con el inventario. Los efectos visuales usan partículas vanilla y no requieren clases de cliente.

Wizardry registra objetos, bloque, sonidos y datos de mundo. Wand mantiene mana y slot como componentes persistentes con sincronización vanilla. Magic acepta una solicitud por jugador y tick, comprueba mano principal, estado y recursos, y solo cobra al tener éxito. El enfriamiento vanilla se comparte entre varitas de aprendiz. El rayo cobra 3 y 2 cada medio segundo y comprueba impactos en ticks pares.

Los proyectiles transitorios guardan posición, velocidad y propietario en el servidor, hasta 256 por dimensión. Cada paso recorta la trayectoria contra bloques antes de consultar entidades. La descarga de nivel limpia la lista. No hay predicción ni paquetes propios. Los efectos usan partículas del juego. Falta validar el coste de los envíos con varios observadores.

## 0.2.0
Boon define una combinación de efectos con duración y amplificador. SpellBook remite al registro del mundo y la mesa valida el rango antes de reemplazar la ranura. Las mejoras con preparación se resuelven en el servidor al completar el tiempo. Los proyectiles conservan la potencia de salida aunque cambie la varita.

Study almacena descubrimientos, el máximo rango alcanzado y hasta cinco usos recientes mediante un attachment persistente de NeoForge. La ventana es de 1200 ticks. El primer uso multiplica la progresión por cinco y repetir puede reducirla hasta el 75 %. Tome comprueba el rango y conserva experiencia sobrante, escuela, maná y selección. El registro de XP se ejecuta cada 20 ticks en Frost Ray.

## 0.3.0
Flight configura la trayectoria y el efecto al impactar. Magic limita cada barrido por el primer bloque y excluye objetivos ya alcanzados. El conjunto de identificadores solo se crea para proyectiles penetrantes. Frost usa atributos y se cancela al apagar al portador. Protection aplica las defensas físicas mediante atributos y consulta la etiqueta ebwizardry:magic en LivingIncomingDamageEvent para las defensas mágicas.

## 0.4.0
Burst aplica el efecto primario y consulta una sola caja por impacto. Filtra por distancia al cuadrado, equipo, espectador, permisos de combate e inmunidades implementadas. La cola por dimensión procesa su longitud al inicio del tick. Los nuevos fragmentos esperan al siguiente tick. El límite de 256 trayectorias y el rechazo de fragmentos explosivos evitan recursión. Utility aplica curación, alimentación y movimiento desde el servidor. La esquiva toma la dirección lateral de la última entrada conocida.

## 0.5.0
Wand usa onUseTick y onStopUsing. Magic descuenta la carga inicial para calcular el tiempo efectivo del rayo. Channel guarda el identificador y el enfriamiento de cada canalización activa en el servidor, sin retener al jugador tras su desconexión. Al terminar se retira la entrada antes de emitir el sonido y aplicar el enfriamiento. Los rayos recorren la misma trayectoria recortada que los proyectiles. El servidor calcula el impacto cada dos ticks y el daño cada diez.

## 0.6.0
Lightning usa la trayectoria recortada por Magic.clip para el primer impacto y la validación compartida Burst.canHit para todas las víctimas. La consulta esférica mide la distancia hasta los pies de cada objetivo. La primera rama reserva sus objetivos secundarios antes de calcular los terciarios. Cada víctima tiene una única entrada por lanzamiento. Con los parámetros originales se ejecutan como máximo seis consultas de área y se alcanzan hasta 16 entidades. La dispersión no es recursiva.

## 0.7.0
Lightning.strike valida el bloque y consulta la altura de la luz del cielo en la columna cargada. Construye el paquete vanilla de aparición para clientes a 128 bloques o menos que sigan ese chunk. El rayo visual tiene vida limitada por Minecraft y nunca se agrega al nivel del servidor. El servidor calcula el daño una sola vez y conserva la velocidad anterior de los afectados. Red de relámpagos reutiliza el cálculo de ramas de Lightning y la gestión de uso de Channel. Únicamente consulta objetivos cada diez ticks de canalización.

## 0.8.0
Lightning.firstTarget centraliza la búsqueda del primer objetivo de Arco eléctrico, Relámpago en cadena y Red de relámpagos. La trayectoria se recorta en la primera colisión con bloques. El arco simple termina tras el impacto, sin reservar la lista de ramas. Destello cegador usa la consulta esférica y filtra soportes de armadura, aliados y lanzador antes de aplicar el efecto en el servidor.

## 0.9.0
Charge usa un estado temporal por jugador en servidor. Se elimina por impacto, obstáculo, expiración, parálisis, cambio de dimensión o desconexión. La duración y la potencia se toman al lanzar. El servidor sincroniza la velocidad y comprueba el volumen de contacto y la línea de visión. Durante la embestida se cancela el daño de atacantes vivos dentro del margen de contacto.

Paralysis añade modificadores transitorios a movimiento, vuelo y salto. Solo si desactivó la IA de una criatura guarda restore_ai en un attachment serializable. El evento posterior al tick de la entidad lo consume cuando la parálisis ya no está activa. El umbral de salida se evalúa tras aplicar daño a la salud.

## 0.10.0
Guidance se asocia al proyectil en la cola limitada del servidor. Guarda el identificador de entidad y revalida su posición, alianza y visibilidad. Si no hay objetivo evita repetir la búsqueda de área en cada tick. La predicción queda limitada a 48 bloques. Se busca la criatura visible más cercana dentro del margen de la trayectoria. El disco comprueba su anchura y altura sobre el segmento de vuelo y registra las víctimas ya alcanzadas. Un bloque en la trayectoria central detiene el vuelo.

## 0.11.0
Hammer extiende Display.ItemDisplay en el servidor. El cliente recibe el tipo vanilla de visualización y el identificador del modelo 3D. El objeto mostrado no se añade al inventario ni deja botín. El servidor comprueba cielo, altura, borde y colisión con bloques en la caída. El golpe usa el volumen recorrido entre dos posiciones. Tras aterrizar solo se buscan entidades al vencer el intervalo de descarga. El martillo no se guarda y se retira al expirar o perder al propietario.

StaticAura procesa el evento posterior al daño. Comprueba distancia, tipo de fuente, daño a la salud y aliados. Una guarda por hilo evita que la respuesta active otra respuesta. Se libera en un bloque finally.

## 0.12.0
Field conserva UUID del propietario, tipo, potencia y tiempo de creación mediante un adjunto serializable de NeoForge en un ItemDisplay. El servidor procesa únicamente displays con el adjunto en EntityTickEvent.Post. La nube usa partículas y el sigilo un modelo plano del atlas de objetos. La edad se calcula según el reloj del mundo, por lo que descargar la zona no otorga tiempo extra. No se mantiene el chunk cargado. Con propietario ausente se suspende el daño y se limpia la entidad al superar los 600 ticks desde el lanzamiento. La definición se consulta en el registro del mundo. Las consultas locales por tick mantienen la detección de cruces rápidos y el intervalo individual de la nube. Falta medir su coste con muchos campos simultáneos.

## 0.13.0
Weather usa el estado de clima del servidor y solo acepta invoke_weather en el mundo principal. Cada impacto de thunderstorm requiere una columna cargada y suelo dentro del borde. Lightning.impact y Lightning.branch separan daño directo y cadenas. Los rayos visuales no activan fuego, cobre ni pararrayos.

Summons registra tres tipos de entidad y sus atributos. El adjunto Bond contiene el UUID y el instante de caducidad. Los ataques se ejecutan en el servidor. La búsqueda de víctimas nuevas se espacia diez ticks y comprueba visibilidad. La caducidad también se evalúa con la IA suspendida. Se reutiliza la cola limitada de Magic para el disco y el fragmento con gravedad. SummonRenderers se registra únicamente en el cliente. Los dos espectros usan el modelo de Blaze con los PNG originales. El elemental se dibuja mediante partículas locales. ServerSettings expone dos opciones sincronizadas.

Field conserva la clave cloud para leer los campos anteriores. Cuando falta sigil, toma lightning_sigil como valor inicial. Los dos sigilos adicionales tienen modelos independientes y heredan la comprobación de propiedad al retirarlos.

## Fuego y nieve de 0.14.0
BlazeMinion comparte la IA de ráfagas entre las tres variantes voladoras y registra blaze_minion con inmunidad al fuego. El cliente usa BlazeRenderer sin textura adicional. SummonedFireball hereda el impacto de SmallFireball. Filtra entidades en el servidor, se descarta al tocar un bloque y deja de existir si pierde al invocador o supera 100 ticks. No se guarda para evitar que una recarga convierta un proyectil protegido en una bola de fuego ordinaria.

El gólem se crea con el tipo minecraft:snow_golem. Bond conserva el dueño y un vencimiento Long.MAX_VALUE para contabilizarlo sin imponer un tiempo máximo. LivingChangeTargetEvent evita que ataque a otras invocaciones del dueño. ProjectileImpactEvent filtra impactos de bolas de nieve mágicas y de gólems vinculados. No cambia el comportamiento de las bolas de nieve lanzadas a mano por los jugadores.

## Rutas de lanzamiento de 0.15.0

Wand gestiona la mano, las ranuras y la carga. Magic.cast comprueba estado, nivel, reloj y coste. El servidor despacha el identificador y aplica el coste tras el éxito inicial. Channel gestiona los pulsos de uso y la liberación. Una acción diferida como Transportation puede cancelarse después del pago si cambia el destino.

- Army y Spirits amplían Summons. El vínculo conserva dueño y vencimiento. Las metas se vuelven a aplicar al cargar las criaturas.
- Battle y Travel tratan efectos, maldiciones, movimiento e inventario. Control usa efectos registrados para las mejoras personales y datos adjuntos en los objetivos. Zone.DATA se comparte entre campos, proyectiles y control. Su marca temporal indica inicio para campos y vencimiento para criaturas controladas.
- Zone usa entidades de visualización del juego. Cataclysm utiliza proyectiles del juego y resuelve impactos explosivos sin destruir bloques. Terrain programa la retirada de bloques y controla la interacción con contenedores cerrados.
- Gear registra herramientas, arcos y armadura. Los componentes expiry e imbuement se guardan en la pila. Routes conserva los destinos en datos del jugador. Los viajes activos, los bloques sostenidos y el registro de muertes son temporales y no se restauran al reiniciar.

El código común carece de dependencias del renderizador. Faltan pruebas cruzadas de recarga, protección de terrenos, multijugador y convivencia con otros complementos.

## Entidades de 0.16.0

Summons registra los tres tipos y sus atributos. Army gestiona la propiedad del gigante y el fénix. El espectro usa Summons.Combat y la cola de proyectiles de Magic. Las decisiones de objetivo se espacian diez ticks sin objetivo. Phoenix usa un intervalo inicial de 60 ticks y canalizaciones de 140. El gigante obtiene sus metas de cuerpo a cuerpo de IceGiant y el efecto de escarcha de Army.

SummonLayers construye las mallas mediante las capas de modelos de NeoForge. SummonRenderers registra las capas exclusivamente en cliente. El fénix mueve cuello, alas, cola y plumas. El gigante utiliza las fórmulas de marcha y ataque de IronGolemModel sobre la geometría recuperada, sin la capa de grietas ni flores. ShadowWraith genera partículas locales sin enviar posiciones de partículas en cada tick.

## Magos y comercio de 0.17.0

Mage y Mage.Evil comparten navegación y lanzamiento. Solo la variante hostil implementa Enemy. El servidor escanea objetivos cada diez ticks cuando no tiene uno, comprueba equipo y visibilidad y vuelve a validar la relación de hostilidad al impactar. MageShot conserva como máximo un proyectil activo por mago y comprueba los chunks antes de trazar cada tramo. No conserva disparos en vuelo tras descargar la entidad.

La apariencia sincronizada empaqueta especialidad y una de seis caras. Otro dato sincronizado señala la preparación. MageRenderer registra las capas exclusivamente en el cliente. La escuela, la cara, los dos temporizadores y la tienda se guardan en la entidad. El equipo se serializa mediante la clase base.

WizardShop usa Merchant, MerchantMenu y MerchantOffers.CODEC. El menú de Minecraft descuenta ambas entradas. La receta de compra se adapta al libro sostenido porque cada hechizo usa un objeto independiente y el coste moderno especifica el objeto exacto. El contador de usos se conserva al cambiar el libro. La compra de un libro amplía Study.known sin conceder experiencia de lanzamiento.

## Magos en 0.18.0

MageSpells genera la lista al equipar al mago. Wand.BINDINGS conserva los ataques junto al objeto. El servidor filtra la selección por objetivo y alcance. MageShot procesa proyectiles, MageRay comprueba la trayectoria de efectos directos y rayos. Battle y Channel comparten efectos entre jugadores y magos. Una canalización dura hasta 50 ticks y comprueba obstáculos cada dos ticks.

## 0.19.0 local

Minions registra tipos propios que reutilizan comportamientos de Minecraft. Army mantiene los vínculos y reconoce invocaciones antiguas. Summons separa las criaturas con dueño de las que controla WildMobs. MageObstacle solo conserva una posición visible previa. El servidor consulta las reglas de destrucción al iniciar y al completar la acción. WizardLoot y Remnant usan funciones registradas de botín. Las capas del vestigio se registran solo en cliente.

## 0.20.0 local

WizardArmour intercepta el desgaste, conserva la pieza agotada y restituye sus atributos con un cristal. Study.discover centraliza el descubrimiento por tienda o pergamino. WandUpgrade aplica las propiedades sobre una copia de Spell y conserva intacto el registro. Una caché de 128 posiciones en el servidor distingue las definiciones por identidad y niveles. Los campos, zonas y determinados proyectiles guardan los niveles de lanzamiento para resolver efectos posteriores.

## Ataques de magos en 0.21.0

MageSpells separa elegibilidad, selección y ejecución. Mage administra una cola de hasta 32 trayectorias. Cada tick procesa solo las que ya estaban presentes al empezar, así que los fragmentos de hielo se mueven a partir del siguiente tick. Un lanzador puede volver a disparar tras el enfriamiento aunque continúe en vuelo una lanza anterior.

MageShot consulta la hostilidad del lanzador antes de resolver un impacto. Burst y Guidance comparten código entre jugadores y criaturas. Lightning reserva los blancos de cada rama para impedir que un enemigo reciba varios saltos de la misma descarga. Los magos comprueban la visibilidad desde cada origen. MageSpells.area restringe los efectos a 64 enemigos visibles dentro del radio. El límite afecta al número de víctimas, no al coste de enumerar candidatos.
