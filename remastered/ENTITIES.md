# Entidades vivas de 0.19.0

Se registraron los 23 identificadores de criaturas de WizardryEntities y sus 12 huevos. La tabla cubre las clases originales de entity/living. Las construcciones y proyectiles de hechizo tienen otro ciclo de vida y no entran en este recuento. La columna final describe el alcance de las pruebas, sin implicar paridad total.

| Identificadores en ebwizardry | Implementación | Comprobación |
|---|---|---|
| zombie_minion, skeleton_minion, wither_skeleton_minion | Minions, Army, Summons | army comprueba invocación, coste y vínculo. zones incluye el apocalipsis |
| husk_minion, stray_minion | Minions, Army | variants equipa y retira el talismán y reconstruye los esbirros |
| spider_minion, silverfish_minion, vex_minion, spectral_golem | Minions, Army | army verifica tipos, cantidad, propietario y caducidad programada |
| spirit_horse, spirit_wolf, decoy | Minions, Spirits | spirits invoca, verifica protección frente al dueño y prueba montar el caballo |
| magic_slime | MagicSlime, Control | control y slimerider verifican el pasajero, dos pulsos y la retirada |
| blaze_minion, ice_wraith, lightning_wraith | Summons, WildMobs | icepet, wild y biomes cubren invocación o presencia en biomas según el tipo |
| shadow_wraith, storm_elemental | ShadowWraith, Summons | shadow y summons comprueban las variantes invocadas |
| phoenix, ice_giant | Phoenix, IceGiant, SummonLayers | legend incluye el combate de las invocaciones |
| wizard, evil_wizard | Mage, WizardShop, MageObstacle, MageSpells, MageRay, MageShot, WizardLoot | Ver MAGES.md y TESTS.md |
| remnant | Remnant, RemnantRenderer | remnant comprueba salud, resistencia mágica, origen y las siete escuelas |

## Prueba local

1. Usa una copia de un mundo de prueba con comandos. En creativo busca los huevos en la pestaña de Wizardry. Para explorar una criatura sin combate, usa por ejemplo `/summon ebwizardry:remnant ~ ~1 ~ {NoAI:1b,Element:2}`.
2. Para probar variantes, usa `/give @s ebwizardry:charm_minion_variants`, coloca el talismán en la mano secundaria y lanza Invocar zombi o Invocar esqueleto desde una varita. Retira el talismán antes de repetir. Esta vía es local hasta migrar los accesorios originales.
3. Lanza Baba sobre una criatura sin pasajeros. Cada 16 ticks recibe un punto de daño mágico y lentitud III durante 20 ticks. La baba se retira al terminar la duración o perder el vínculo. Los slimes son inmunes.
4. Crea un mago neutral sin enemigos cerca y abre su tienda. El oro y las esmeraldas tienen valores 3 y 6. Se añaden cristales o, en nivel maestro, un diamante astral. Al negociar hay un 80 % de probabilidad de programar una reposición tras 40 ticks sin cliente. Se amplía la capacidad de ventas agotadas en 2 a 12 usos y se añade una oferta hasta alcanzar 12. Las tiendas antiguas con más ofertas no se recortan.
5. Prueba a derrotar al mago malvado sin Saqueo. Debe soltar entre tres y cinco cristales con el botín de criaturas activado. El libro requiere muerte a manos de un jugador, una tirada del 5 % más un punto porcentual por nivel de Saqueo y un ataque elegible distinto de Misil mágico.

## Ajustes del servidor

Con el juego cerrado, edita config/ebwizardry-synced.toml. El ejemplo está en examples/ebwizardry-synced.toml. Reinicia después de los cambios.

| Opción | Valor inicial | Efecto |
|---|---|---|
| naturalEnemySpawns | true | Aparición natural de magos malvados y espectros de hielo y electricidad en el mundo principal |
| mageBreakObstacles | false | Permite intentar romper un obstáculo tras 60 ticks sin ruta y 40 de trabajo. Requiere los permisos de NeoForge y mobGriefing. No actúa sobre bloques con entidad |
| evilWizardsDropSpellBooks | true | Permite el libro infrecuente |
| magesUseMana | false | Activa el gasto de la varita del mago en ataques, canalización y curación |
| mageManaPerSecond | 5 | Recarga cada 20 ticks, limitada a la capacidad del objeto. El valor 0 desactiva la recarga |
| nearbySummonLimit | 8 | Límite local de invocaciones de cada dueño |

Los pesos de aparición están en data/ebwizardry/neoforge/biome_modifier. Los magos malvados tienen peso 3, los espectros eléctricos 1 y los de hielo 3. Los espectros eléctricos necesitan tormenta y los de hielo usan una lista de biomas nevados sin bosque. Los pesos compiten con las demás entradas de monstruos. No son porcentajes de aparición.

## Límites

Las variantes de esbirros conservan parte de la IA de las clases de Minecraft. Los huevos usan iconos de Minecraft. El señuelo usa el modelo de un zombi momificado con el nombre del jugador. Los espectros y el elemental todavía requieren comparación de efectos. El caballo usa la textura antigua con geometría moderna pendiente de inspección. Los ejemplares sin dueño no reproducen necesariamente el comportamiento de una invocación vinculada. Desde 0.20.0 la tienda ofrece armaduras básicas, pergaminos de identificación y mejoras especiales. Consulta EQUIPMENT.md. Faltan parte del repertorio de magos, la vía de supervivencia de ciertos objetos y la comprobación con clientes reales.
