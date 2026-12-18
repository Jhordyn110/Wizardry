# Auditoría estática de Jhordyn110/Wizardry
Base 1.12.2 c0be747, versión 4.3.20. Conservar ../src intacto. Créditos y condiciones en ../CREDITS.md y ../LICENSE.md. Sin distribución. La etiqueta 4.3.6 de Electroblob77 (24fb4cf) coincide byte a byte en los cinco JSON. Falta contraste con JAR.

Ejecutar python audit.py con javalang 0.13.0. java.json recoge tipos, campos estáticos, métodos e imports de 592 unidades (706 declaraciones de tipo). Se normalizan referencias a constructores de arrays en memoria por limitación del analizador. spells.json incluye 189 definiciones contando none. FEATURE_PARITY.md desglosa recursos y declaraciones. No se ha revisado manualmente cada rama.

En electroblob/wizardry, registry/Spells registra magic_missile como SpellArrow y fireball como SpellProjectile con quemadura. spell/FrostRay canaliza y daña cada diez ticks, Heal comprueba salud y contempla absorción por artefacto, Blink busca espacio junto a la cara alcanzada y admite montura con amuleto. item/ItemWand distribuye el coste continuo en dos cobros por segundo redondeando el primero hacia arriba. Settings fija 100 por cristal y 1000 de capacidad de aprendiz. constants/Tier y Element separan rango y afinidad. Revisar mejoras, vinculación y descubrimiento en item, inventory, tileentity y data antes de migrar guardados.

WizardryGuiHandler conecta contenedores con client/gui. Sustituir proxies, eventos FML antiguos, TileEntity, metadatos, GL directo y paquetes IMessage. ItemWand envía PacketCastSpell a toda la dimensión, riesgo de tráfico innecesario. Limitar a observadores cercanos. Revisar permisos de teletransporte, chunks y frecuencia de paquetes. integration contiene JEI, Baubles y Antique Atlas. Ninguna integración moderna verificada.

## Ampliación
Se cotejaron Spells, SpellBuff, ItemWand, WizardData, Settings, WorldGenCrystalOre y las recetas de cristal. Se conservan los costes y tiempos de las once definiciones migradas. Los siete elementos especializados se suman a la magia neutral. La mena original realiza siete intentos, tamaño cinco, altura 5 a 29 inclusive. La distribución exacta cambia con el generador moderno. Ver KNOWN_ISSUES.md para las divergencias.

## Fase 5 · proyectiles y defensas
Se cotejaron registry/Spells, spell/SpellArrow, spell/SpellProjectile, las entidades de proyectil, las clases PotionFrost y Potion*Flesh, Settings y WizardryEventHandler. Thunderbolt, Firebolt, Lightning Arrow y Darkness Orb duran 8, 6, 20 y 60 ticks. Las tres flechas balísticas usan la velocidad horizontal original calculada a partir de altura y alcance. Se limita su vida para evitar acumulación. Las propiedades de impacto, duración, coste, preparación, rango y nivel se comprueban contra spells.json con verify_content.py.

Oakflesh añade tres puntos de armadura y 20 % de salud base. Ironflesh añade cuatro de armadura y 0,3 de resistencia al empuje. Diamondflesh aporta cuatro de armadura y tres de dureza. Las tres reducen en un 10 % la velocidad por nivel. Ward y Greater Ward reducen magia en un 20 % y 40 % con varita neutral.

## Fase 5 · áreas y utilidad
Se revisaron EntityFirebomb, EntityPoisonBomb, EntityIceCharge, EntitySparkBomb, EntitySmokeBomb, EntityForceOrb y el cálculo de velocidad de SpellProjectile. En EntityUtils.getEntitiesWithinRadius el bucle termina tras descartar una entidad fuera del radio. La migración comprueba todas. Spark Bomb selecciona hasta cuatro secundarios válidos ordenando por proximidad si hay más. En el código original se recortaba la lista antes de excluir lanzador y blanco.

HealAlly considera válido un objetivo vivo aunque tenga salud completa. GroupHeal incluye al lanzador y aliados. CureEffects utilizaba la curación por leche. El efecto de consumo de leche en 26.3 llama a removeAllEffects. Se verificaron Leap y Evade, GreaterHeal, Satiety y ReplenishHunger con sus fuentes y estadísticas.

## Canalización 0.5.0
Se revisaron spell/FlameRay, LightningRay, FrostRay, LifeDrain, RayOfPurification, SpellRay e item/ItemWand, junto con los JSON de hechizos y sonidos. Los cinco alcanzan diez bloques. FlameRay y LightningRay cuestan cinco por segundo. LifeDrain cura el 35 % del daño nominal. RayOfPurification usa 10 ticks de carga, aplica 60 ticks de ceguera y duplica el daño contra no muertos. Su enfriamiento original se aplica al finalizar.

## Descargas eléctricas 0.6.0
Se revisaron spell/ChainLightning.java, spell/LightningPulse.java, util/EntityUtils.java y los JSON de propiedades y sonidos. El original devuelve falso si la cadena no encuentra una entidad o el pulso se lanza en el aire. getEntitiesWithinRadius interrumpe la revisión tras eliminar al primer candidato fuera de radio. La nueva consulta verifica la distancia de todos los candidatos. El pulso antiguo divide por cero si coinciden las coordenadas horizontales.

## Rayo celestial y Red de relámpagos
Se revisaron LightningBolt.java, LightningWeb.java, SpellRay.java y los JSON originales. El primer hechizo ignora entidades al apuntar y comprueba el cielo sobre el bloque. El legado modificaba temporalmente doFireTick y usaba NBT para neutralizar el daño duplicado. En 26.3 LightningBolt.tick puede modificar cobre y pararrayos incluso en modo visual. Se separaron los efectos del daño. La red llama a onMiss al no alcanzar una entidad, mantiene el uso y aplica daño sin empuje cada diez ticks tras la carga.

## Arco eléctrico y Destello cegador
Se revisaron Arc.java, BlindingFlash.java, SpellAreaEffect.java y EntityUtils.isLiving junto con los registros, los sonidos y las dos definiciones. Arco eléctrico requiere un impacto y usa asistencia de puntería de 0,6 bloques. Destello cegador parte de los pies del lanzador, no exige línea de visión y tiene éxito sin objetivos. El efecto visual original se origina un bloque por encima de la cabeza. EntityUtils.isLiving excluye soportes de armadura.

## Embestida y Parálisis
Charge.java conserva el ángulo de mirada actualizado en cada tick, aplica velocidad horizontal y deja de impulsar al primer contacto. Se revisaron Paralysis.java y WizardryClientEventHandler.java. Los métodos de eventos de pociones del legado no filtran el efecto antes de cambiar NoAI y reactivan la IA sin comprobar el estado anterior. El código nuevo utiliza el efecto concreto y guarda si realmente desactivó la IA. La duración para jugadores usa el multiplicador del JSON. El original intenta leerlo del mapa de modificadores.

## Proyectiles guiados
Se revisaron registry/Spells, SpellProjectile, EntityMagicProjectile, EntitySpark, EntityLightningDisc, RayTracer, RenderLightningDisc y los JSON de hechizos y sonidos. La velocidad de salida sin gravedad es el alcance dividido por la duración. La predicción original abarca 15 ticks y cada corrección interpola 2/15 de la diferencia de velocidad. La chispa pierde un 1 % por paso en aire. El disco compensa esa pérdida, tiene dos bloques de ancho y medio de alto y sobrevive a impactos con entidades. El nombre inglés original es Lightning Disk y su identificador usa disc.

## Aura estática y Martillo del relámpago
Se cotejaron Spells, WizardryEventHandler, SpellConstructRanged, LightningHammer y EntityHammer con las definiciones originales. Aura estática responde a ataques cercanos a menos de diez bloques y excluye proyectiles y represalias. El martillo exige la cara superior de un bloque a cielo abierto. Se conservan la altura de 50 bloques, velocidad inicial de caída de 2, aceleración de 0,04 y factor de arrastre de 0,98. El modelo de seis elementos y su textura proceden de los recursos del árbol original.

## Construcciones eléctricas
En EntityLightningSigil, el constructor heredado toma el radio de frost_sigil. Ambos valen uno. La versión moderna usa el valor propio de lightning_sigil. El daño primario debe tener éxito para consumir la trampa. El código antiguo limitaba la lista antes de excluir a la víctima y a sus aliados. Field selecciona hasta tres objetivos válidos tras filtrarlos. En Stormcloud y EntityStormcloud la posición está cinco bloques sobre el impacto y el área va desde diez bloques por debajo de la nube hasta dos por encima. La edad de la víctima marca los pulsos cada 150 ticks. Los JSON originales fijan los costes, daños y radios del catálogo.

## Siguientes hechizos eléctricos
InvokeWeather.java limita el lanzamiento a la dimensión 0. Alterna cielo despejado y lluvia durante 300 a 899 segundos. Con lluvia nueva, thunderstorm_chance vale 0,2 y charm_storm fuerza la tormenta. Thunderstorm.java exige cielo visible y trata diez puntos de impacto con cadenas secundarias y terciarias. Antes de portar ambos, revisar permisos para modificar el clima global y la atribución de daños de los rayos.

## Invocaciones y sigilos de 0.13.0
Se revisaron SpellMinion, ISummonedCreature, ClientProxy, EntityLightningWraith, EntityIceWraith, EntityStormElemental y las clases de los tres sigilos. Los espectros originales reutilizan la geometría de Blaze. Tras 60 ticks de preparación lanzan tres ataques separados por seis ticks y descansan cien. El elemental original usa RenderBlank y partículas, tiene 30 de salud y seis de ataque. Los tres JSON fijan una criatura, radio dos y 600 ticks. Los sigilos de fuego y escarcha cuestan diez, no requieren carga y tienen 20 ticks de enfriamiento. Se cotejaron los cinco PNG de espectros y sigilos byte a byte con el árbol 1.12.2.

## Fuego y nieve de 0.14.0
Se cotejaron las declaraciones de Spells, SummonSnowGolem, SpellMinion, EntityBlazeMinion, SpellThrowable, los tres JSON y sounds.json. SummonSnowGolem crea un EntitySnowman normal, sin minion_count ni minion_lifetime. La implementación lee el radio del JSON, que coincide con los dos bloques del código antiguo. EntityBlazeMinion conserva el ataque del Blaze y sustituye la selección de objetivos. El coste es 40 y la duración es 600 ticks. SpellThrowable calcula la velocidad como el alcance dividido por la raíz de dos veces la altura de salida entre la gravedad. Snowball usa alcance 15, gravedad 0,03, altura de ojos menos 0,1 y dispersión 1.

## Catálogo de 0.15.0

Se volvió a indexar la copia de 4.3.20 en ../src. El análisis de 592 archivos Java encontró 706 declaraciones de tipos. De los 189 JSON de hechizo se excluye la ranura vacía none. Los 188 restantes tienen libro, traducción, definición y ruta de ejecución. verify_content.py compara cada coste, tiempo de carga, enfriamiento, escuela y nivel. Las propiedades restantes se contrastan de forma parcial. La tabla generada por coverage_report.py cruza cada entrada con FEATURE_PARITY.md. El código antiguo sigue siendo necesario para regenerar el índice con audit.py. Los índices incluidos permiten verificar la copia aislada.

Se cotejaron los registros Spells y WizardryItems, las familias SpellMinion y SpellConjuration, las entidades de área y los manejadores de efectos. Transportation usa un perímetro de ocho piedras con dos bloques libres en el centro. Su receta clásica produce dos piedras. Metamorphosis conserva ciclos concretos por especie. Resurrection espera al aliado muerto y restaura media vida. Los detalles de los modelos, el botín y la persistencia requieren una revisión adicional. No se dispuso del binario antiguo para una prueba comparativa.

## Fase 6, primera entrega

Se revisaron WizardryEntities, ClientProxy, WizardrySounds, EntityAIAttackSpell, EntityPhoenix, EntityIceGiant, EntityShadowWraith y los modelos y renderizadores correspondientes. La base usa una textura de 64 × 64 para el fénix y una de 128 × 128 para el gigante. El espectro se registraba con RenderBlank y generaba partículas en el cliente. Las rotaciones de las púas se trasladaron al sistema de pivotes locales de Minecraft. Se conserva el origen de los PNG mediante verificaciones SHA-256 en verify_content.py.

## 0.17.0 · Magos

Se revisaron EntityWizard, EntityEvilWizard, EntityAIAttackSpell, WizardryEntities, RenderWizard, RenderEvilWizard, ModelWizard y ModelWizardArmour. Ambos usan 30 puntos de vida, velocidad 0,5, distancia de lanzamiento 14 y espera base 30. La curación clásica es de 4 u 8 puntos según especialidad y el intervalo posterior depende de la vida restante. La selección original genera tres hechizos además del misil básico. La implementación actual usa una selección reducida.

RenderWizard y RenderEvilWizard indexan seis texturas cada uno. Se recuperaron los doce PNG y dieciséis del equipo normal y elemental, incluidas las capas de piernas. mage_textures.json permite comprobarlos sin la carpeta original. El sombrero usa las posiciones y ángulos de los seis segmentos originales. Se omitió el adorno festivo.

## Magos en 0.18.0

En EntityWizard.populateSpells se revisaron el misil inicial, los tres sorteos sin repetición y la alternativa sin filtro de escuela y nivel. Se contrastaron el equipo de EntityEvilWizard, los tiempos de EntityAIAttackSpell y enabled.npcs en los JSON originales. El alcance actual de esta migración se detalla en MAGES.md.

## 0.19.0 local

El archivo living.json recoge los 23 tipos de entity/living registrados en WizardryEntities y los 12 con huevo. Incluye huellas de 12 texturas. La clase EntityAISelectSpell del original no ejecuta ninguna tarea. La selección se implementa en MageSpells. Se contrastaron las reglas de EntityAIBreakObstacle, los precios de Settings, las reposiciones de EntityWizard y la función WizardSpell. El modelo de vestigio parte de ModelRemnant y RenderRemnant. El botín de siete escuelas se resuelve con una sola tabla y una función.

## 0.20.0 local

Se revisaron EntityWizard.getRandomItemOfTier, WizardryItems.Materials.SILK, ItemWizardArmour, ItemIdentificationScroll, InventoryUtils.getPrioritisedHotbarAndOffhand, los límites en Settings, WandHelper.upgradeMap, ItemWand y el evento de absorción de maná. El intervalo por defecto de Settings es 50 ticks, aunque un comentario antiguo menciona 1,5 segundos. La seda usa multiplicador 15 y defensas 2, 5, 4, 2 de cabeza a pies. outfit_textures.json conserva las huellas de 58 archivos.

## Ataques de criaturas en 0.21.0

El cruce de Spells.java, las definiciones y la habilitación de NPC aporta 19 proyectiles. Arc, ChainLightning y LightningWeb se apoyan en SpellRay. Los cinco efectos de área se enumeran en MAGES.md. LightningPulse queda fuera de la selección porque el código original solo implementa el lanzamiento del jugador. El indicador de datos por sí solo no demuestra que un mago pueda lanzarlo.
