# Wizardry Remastered 0.21.0 local
Prototipo de 188 hechizos con paridad parcial para pruebas privadas en un mundo nuevo. Créditos y licencia de Electroblob en src/main/resources. No redistribuir. Conservar el proyecto 1.12.2 aparte.

## Compilación y ejecución
Instalar un JDK 25 de 64 bits y configurar JAVA_HOME. Desde remastered ejecutar `./gradlew clean build` en Linux o `.\gradlew.bat clean build` en PowerShell. La primera ejecución requiere red y espacio para preparar Minecraft. Usar el mismo wrapper con las tareas runClient, runGameTestServer o runServer. El servidor convencional requiere que su responsable lea y acepte la EULA de Mojang.

Instalar Minecraft Java 26.3 con NeoForge 26.3.0.119. Copiar build/libs/ebwizardry-0.21.0-local.jar a mods en cliente y servidor. Evitar otros mods durante la validación. Hacer copia de los mundos. No abrir partidas de 1.12.2.

## Prueba en creativo con comandos
```
/give @s ebwizardry:apprentice_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:magic_crystal 16
```
Colocar la mesa. Con la varita en la mano principal, agacharse y usar para avanzar por las cinco ranuras iniciales. Soltar la tecla de agacharse para lanzar. Mantener uso para Frost Ray. Heal requiere salud incompleta. Blink apunta a una cara de bloque con espacio libre. Usar la varita sobre la mesa con cristales en la mano secundaria para recargar 100 puntos por cristal hasta 1000 en la varita de aprendiz. Probar en supervivencia para comprobar el consumo.

## Combate de magos de 0.21.0

Sustituye el JAR anterior en ambos lados. En un mundo de prueba en creativo y dificultad normal usa `/summon ebwizardry:wizard ~ ~ ~3` y `/summon minecraft:pillager ~ ~ ~9`. Cada mago dispone de hasta cuatro ataques. Consulta MAGES.md para distinguir su alcance y enfriamiento. Para ejecutar los casos de combate reproducibles usa `./gradlew runGameTestServer`.

## Equipo de 0.20.0

La tienda puede vender las 32 piezas básicas, nueve mejoras especiales de varita y el pergamino de identificación. Consulta [EQUIPMENT.md](EQUIPMENT.md) para probar las combinaciones, comprobar sus costes y usar la mesa. Si pruebas una partida antigua, busca un mago nuevo para generar ofertas con el catálogo actual.

## Criaturas y comercio de 0.19.0

Consulta [ENTITIES.md](ENTITIES.md) para probar los 23 tipos de criaturas y configurar el servidor. Retira la versión anterior de mods en ambos lados. Se recomienda una partida nueva. El consumo de maná de los magos y la rotura de obstáculos son optativos. La aparición natural de enemigos está activa por defecto. Los pesos se pueden cambiar con datapacks.

## Probar el repertorio de 0.18.0

Retira el JAR anterior. En creativo, invoca un mago con `/summon ebwizardry:wizard` y consulta su equipo con `/data get entity @e[type=ebwizardry:wizard,limit=1,sort=nearest]`. Busca el componente de hechizos en la varita. Repite con otros magos para comparar escuelas y niveles. A siete bloques del primero usa `/summon ebwizardry:evil_wizard`. Observa varios enfrentamientos. Cada mago elige entre los hechizos de su propia varita. Consulta MAGES.md para identificar los ataques.

Para excluir Bola de fuego de los ataques de magos, coloca el ZIP de ejemplo en la carpeta datapacks del mundo y reinicia el servidor o vuelve a abrir el mundo. Comprueba `/datapack list enabled`. El ZIP debe tener pack.mcmeta y data en la raíz, como examples/magos. Prueba con magos nuevos y comprueba que aún puedes lanzar Bola de fuego como jugador. Para restaurar los valores iniciales retira el ZIP y vuelve a iniciar el mundo.

## Comercio y combate de 0.17.0

En una partida nueva con trucos, usa dificultad normal y deja espacio libre. Para obtener los huevos escribe

```
/give @s ebwizardry:wizard_spawn_egg
/give @s ebwizardry:evil_wizard_spawn_egg
/give @s ebwizardry:spell_book_blink
```

1. Genera primero solo al mago neutral. Interactúa con él a corta distancia con el libro en la mano principal. El primer intercambio permite entregar ese libro y recibir cinco cristales. El menú también incluye tres ofertas de libros, varitas, tomos, armaduras, pergaminos o mejoras. Los precios usan oro o esmeraldas y cristales o un diamante astral para el nivel maestro. Para pruebas puedes usar `/give @s ebwizardry:astral_diamond`.
2. Cierra el menú. Coloca un mago malvado a unos siete bloques del neutral, con visión directa. El malvado ataca a los magos neutrales y a jugadores en supervivencia, y el neutral combate a monstruos. No necesitas invocarlos por medio de una varita.
3. Observa la preparación del brazo, las trayectorias y la curación. Un obstáculo sólido debe impedir el impacto. Si comparten equipo de marcador, los magos no deben atacarse.

También funcionan `/summon ebwizardry:wizard` y `/summon ebwizardry:evil_wizard`. La aparición en torres y la generación natural siguen pendientes.

## Prueba de la versión 0.16.0

Obtén una mesa arcana y una varita maestra. Pon un libro en la mano secundaria y usa la varita sobre la mesa para aprenderlo en la ranura actual. Selecciona otra ranura antes de vincular el siguiente. Deja suficiente espacio libre alrededor y mantén pulsado el uso durante 20 ticks por lanzamiento. Los tres hechizos requieren nivel maestro.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_summon_phoenix
/give @s ebwizardry:spell_book_summon_ice_giant
/give @s ebwizardry:spell_book_summon_shadow_wraith
```

| Invocación | Maná | Qué observar |
|---|---:|---|
| Fénix | 150 | Aleteo, vuelo sobre el terreno y rayo de fuego tras la preparación |
| Gigante de hielo | 100 | Púas, marcha y escarcha al golpear en cuerpo a cuerpo |
| Espectro de sombras | 100 | Humo, partículas de portal y orbe que causa marchitamiento |

Los tres duran 600 ticks y tienen 400 ticks de enfriamiento base. En el prototipo el enfriamiento se comparte en la misma varita. Evita probar en pacífico y activa las partículas para ver el espectro. Usa los libros para que la entidad reciba su vínculo con el jugador.

## Prueba de la versión 0.15.0

Usa una partida nueva en creativo con comandos. Retira el JAR anterior de la carpeta mods. Coloca la mesa y usa los comandos siguientes.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:spell_book_light
/give @s ebwizardry:spell_book_conjure_sword
/give @s ebwizardry:spell_book_transportation
/give @s ebwizardry:transportation_stone 8
```

Pon la varita en la mano principal y el libro en la secundaria. Usa la varita sobre la mesa para vincular la ranura seleccionada. Apunta al suelo para crear una luz temporal. Conjurar espada requiere espacio de inventario. Prueba la espada antes de que expire al cabo de 1200 ticks.

Para transporte rodea un hueco con ocho piedras en un cuadrado de 3 × 3 sobre un suelo firme. Con el hechizo seleccionado, usa la varita sobre una piedra para guardar el centro. Aléjate sin descargar la zona, apunta al aire y mantén pulsado el uso durante la carga. Tras 75 ticks el servidor vuelve a comprobar el círculo. Para Clairvoyance guarda el destino usando la varita agachado sobre la cara de un bloque. Lanza el hechizo para ver la dirección en partículas.

Consulta COVERAGE.md para el recuento, TESTS.md para el alcance de las pruebas y KNOWN_ISSUES.md antes de compartir un mundo de prueba. La tabla SPELLS.md recoge los comandos, estadísticas y escenarios por identificador.

## Datos y desarrollo
El registro de mundo ebwizardry:spell usa los 188 nombres en src/main/resources/data/ebwizardry/ebwizardry/spell. El codec de Spell.java define los límites. Copiar examples/curacion a datapacks del mundo y reiniciar para cambiar la curación a seis puntos. Quitar el paquete y reiniciar para restaurar cuatro. Ver API.md para crear libros de mejoras.

## Novedades de 0.2.0
Retirar las versiones anteriores del mod antes de instalar. Usar el ejemplo de datapack actualizado. Abrir la pestaña creativa Wizardry Remastered para obtener el contenido. Con la varita en la mano principal, elegir una ranura agachándose y usando el objeto. Poner el libro en la mano secundaria y usar la varita sobre la mesa. Se reemplaza solo esa ranura y el libro se conserva. Si el nivel es insuficiente, el servidor rechaza la vinculación.

Probar con una varita maestra y el libro Fuente de vitalidad. Una vez vinculado, apartarse de la mesa y mantener uso durante 20 ticks. Las mejoras avanzadas requieren 15 ticks. Agilidad y Visión oscura son instantáneas. Los tomos se aplican como los libros y se consumen. Exigen el nivel inmediatamente superior y 1500, 3500 o 6000 puntos de progresión respectivamente en supervivencia.

En terreno nuevo del mundo normal se configura cristal entre Y 5 y 29. Extraer con pico de hierro o mejor. Para la varita de novato, colocar pepita de oro abajo a la izquierda, palo en el centro y cristal arriba a la derecha. Los libros avanzados y tomos todavía requieren creativo o comandos.

## Prueba de 0.3.0
Elegir una varita avanzada o maestra. Usar el libro de Lanza de Hielo en la mano secundaria y la varita en la principal sobre la mesa. Apuntar a dos enemigos alineados y mantener uso durante cinco ticks. La lanza atraviesa ambos objetivos. Protección mágica superior reduce el daño de magia directa e indirecta un 40 % con varita neutral.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:spell_book_ice_lance
/give @s ebwizardry:spell_book_greater_ward
```

## Prueba de 0.4.0
Con una varita maestra, vincular cada libro en una ranura distinta sobre la mesa. Probar primero con enemigos separados por dos bloques. Bomba de Humo causa ceguera sin daño directo. Los proyectiles de área también explotan al tocar un bloque. Salto y Esquiva requieren estar en el suelo.

```
/give @s ebwizardry:spell_book_spark_bomb
/give @s ebwizardry:spell_book_smoke_bomb
/give @s ebwizardry:spell_book_ice_charge
/give @s ebwizardry:spell_book_leap
/give @s ebwizardry:spell_book_evade
```

Para probar Brasa, colocar su ZIP opcional sin extraer en resourcepacks, activarlo y obtener la varita con /give @s ebwizardry:master_fire_wand. No se necesita para los hechizos.

## Probar los rayos en 0.5.0
En un mundo de pruebas con comandos, conseguir una varita avanzada y una mesa. Vincular un libro por ranura como se indica arriba.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_flame_ray
/give @s ebwizardry:spell_book_lightning_ray
/give @s ebwizardry:spell_book_life_drain
/give @s ebwizardry:spell_book_ray_of_purification
```

Apuntar a un enemigo a menos de diez bloques y mantener el botón de uso. Probar el drenaje con salud incompleta. El Rayo de purificación tarda medio segundo en activarse a 20 TPS. Contra un zombi su daño base pasa de dos a cuatro. Soltar tras la activación inicia dos segundos de enfriamiento de la varita.

## Probar los hechizos eléctricos de 0.6.0
Retirar la versión anterior de mods. Usar un mundo nuevo de pruebas con comandos.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_chain_lightning
/give @s ebwizardry:spell_book_lightning_pulse
```

Colocar la mesa. Con la varita en la mano principal y el primer libro en la secundaria, usar la varita sobre la mesa. Para el segundo libro, cambiar de ranura agachándose y usando la varita lejos de la mesa. Repetir la vinculación.

Relámpago en cadena requiere mantener el botón de uso cinco ticks apuntando a un enemigo a diez bloques o menos. Para ver los saltos, colocar otros enemigos a tres o cuatro bloques de distancia entre sí. Pulso eléctrico solo se activa con los pies en el suelo y repele a los enemigos en un radio de tres bloques. Ambos consumen 25 de maná. El pulso consume maná aunque no haya enemigos.

## Probar Rayo celestial y Red de relámpagos en 0.7.0
Retira el JAR anterior. En un mundo de prueba con comandos, consigue la varita maestra, la mesa y ambos libros.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_lightning_bolt
/give @s ebwizardry:spell_book_lightning_web
```

Usa la varita sobre la mesa con el libro en la mano secundaria. Agáchate y usa la varita lejos de la mesa para pasar a otra ranura. Vincula el segundo libro.

Con Rayo celestial apunta a un bloque al aire libre a menos de 40 bloques y mantén el uso medio segundo a 20 TPS. Cuesta 40 de maná y tiene cuatro segundos de enfriamiento. Con Red de relámpagos apunta a un grupo de enemigos a menos de diez bloques y mantén pulsado. La carga dura 15 ticks. A partir de entonces consume 15 de maná por segundo a 20 TPS, incluso si pierdes el objetivo. Al terminar se aplican 70 ticks de enfriamiento.

## Probar Arco eléctrico y Destello cegador en 0.8.0
En un mundo de pruebas con comandos, usa estos objetos.

```
/give @s ebwizardry:apprentice_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_arc
/give @s ebwizardry:spell_book_blinding_flash
```

Coloca la mesa y úsala con la varita en la mano principal y el libro de Arco eléctrico en la secundaria. Aléjate de la mesa, agáchate y usa la varita para cambiar de ranura. Repite la vinculación con el otro libro.

Arco eléctrico es de novato. Apunta a una criatura a menos de ocho bloques. Solo consume maná cuando acierta. Destello cegador es de aprendiz y se activa al instante incluso sin enemigos. Afecta a las criaturas válidas en un radio de cinco bloques, incluidas las que están detrás de una pared. La ceguera dura 15 segundos a 20 TPS. En criaturas, la respuesta al efecto depende de su IA.

## Probar Embestida y Parálisis en 0.9.0
Retira el JAR anterior y usa un mundo de pruebas nuevo con comandos.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_charge
/give @s ebwizardry:spell_book_paralysis
```

Coloca la mesa. Usa la varita sobre ella con el primer libro en la mano secundaria. Aléjate de la mesa y usa la varita mientras te agachas para cambiar de ranura. Vincula el segundo libro.

Prueba Embestida en terreno llano y despejado. Dirige la mirada hacia delante para avanzar hasta diez ticks o hasta el primer contacto. Para Parálisis, apunta a una criatura a menos de diez bloques y mantén el uso diez ticks. Cuesta 20 de maná aunque falles. La criatura recupera la movilidad antes de tiempo si recibe daño que la deje con cuatro puntos de salud o menos.

Consulta COVERAGE.md para ver el recuento de los hechizos originales por escuela y la lista pendiente. Ejecuta python coverage_report.py para regenerarlo.

## Probar los proyectiles guiados de 0.10.0
Retira el JAR anterior. En un mundo de prueba con comandos usa una varita avanzada y la mesa.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_homing_spark
/give @s ebwizardry:spell_book_lightning_disc
```

Usa la varita sobre la mesa con un libro en la mano secundaria. Agáchate y usa la varita lejos de la mesa para elegir otra ranura antes de vincular el segundo libro.

Para probar la Chispa perseguidora, apunta un bloque a un lado de una criatura situada a cinco bloques. Para probar el Disco eléctrico, alinea dos enemigos frente a una pared y mantén el botón de uso cinco ticks. La chispa termina al primer impacto y el disco puede atravesar a varios enemigos.

## Probar Aura estática y Martillo del relámpago en 0.11.0
En un mundo de prueba nuevo con comandos, consigue una varita maestra y los dos libros.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_static_aura
/give @s ebwizardry:spell_book_lightning_hammer
```

Coloca la mesa y usa la varita sobre ella con el primer libro en la mano secundaria. Aléjate, agáchate y usa la varita para cambiar de ranura. Repite la vinculación para el segundo libro.

Aura estática cuesta 40 de maná y dura 30 segundos a 20 TPS. En supervivencia, recibe un golpe cuerpo a cuerpo para comprobar el contraataque. Para el martillo, apunta a la cara superior de un bloque a cielo abierto y mantén el uso durante 25 ticks. Se necesitan 100 puntos de maná. El martillo desciende desde 50 bloques de altura y descarga electricidad cada dos segundos tras aterrizar. Su vida total incluye la caída.

## Probar los campos eléctricos de 0.12.0
Con una mesa arcana colocada, usa estos comandos en creativo.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:spell_book_lightning_sigil
/give @s ebwizardry:spell_book_stormcloud
```

Sostén la varita en la mano principal y un libro en la otra. Usa la varita sobre la mesa. Agáchate y haz clic derecho al aire para cambiar de ranura antes de vincular el segundo libro. Apunta a la cara superior de un bloque a menos de diez bloques.

- Sigilo eléctrico cuesta 10 de maná. Atrae a una criatura enemiga hasta el símbolo. Para retirar tu propio sigilo, agáchate y usa la varita sobre él a menos de cinco bloques.
- Nube de tormenta cuesta 60. Mantén el botón de uso durante diez ticks. La nube aparece cinco bloques sobre el punto elegido y dura treinta segundos a 20 TPS. Las descargas dependen de la edad de cada criatura, por lo que no todas reciben el golpe al mismo tiempo.

## Probar los siete hechizos de 0.13.0

Instala solo la nueva versión en mods. En una partida de pruebas con comandos usa la mesa arcana y estos objetos.

```
/give @s ebwizardry:master_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_invoke_weather
/give @s ebwizardry:spell_book_thunderstorm
/give @s ebwizardry:spell_book_summon_lightning_wraith
/give @s ebwizardry:spell_book_summon_storm_elemental
/give @s ebwizardry:spell_book_summon_ice_wraith
/give @s ebwizardry:spell_book_fire_sigil
/give @s ebwizardry:spell_book_frost_sigil
```

Vincula cada libro desde la mano secundaria con la varita en la principal. La varita admite cinco ranuras de base, ampliables a ocho. Para probar los siete puedes usar otra varita o volver a vincular dos ranuras. Cambia de ranura al agacharte y hacer clic derecho al aire.

| Hechizo | Maná | Carga en ticks | Prueba |
|---|---:|---:|---|
| Invocar el clima | 30 | 15 | Alterna lluvia y despeje en el mundo principal. Afecta al servidor entero. |
| Tormenta eléctrica | 100 | 20 | Busca un espacio abierto con suelo alrededor y sin techo. |
| Invocar espectro eléctrico | 40 | 10 | Coloca un enemigo a cinco bloques y espera la carga de tres segundos. |
| Invocar elemental de tormenta | 100 | 20 | Observa cómo lanza el disco contra un enemigo visible. |
| Invocar espectro de hielo | 40 | 10 | Comprueba la escarcha tras el primer fragmento. |
| Sigilo de fuego | 10 | 0 | Apunta a la cara superior de un bloque y atrae a una criatura. |
| Sigilo de escarcha | 10 | 0 | Comprueba la reducción de movimiento sobre la trampa. |

El servidor genera config/ebwizardry-synced.toml. Para impedir cambios globales de clima desde varitas establece allowWeatherChanges en false. nearbySummonLimit limita las invocaciones vivas del mismo dueño en una caja de 32 bloques por eje alrededor del jugador en el momento de lanzar. El valor inicial es 8. Cero desactiva las invocaciones. Ver examples/ebwizardry-synced.toml.

## Prueba rápida de 0.14.0

En un mundo nuevo con comandos, coloca una mesa arcana y usa estos objetos.

```
/give @s ebwizardry:advanced_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:spell_book_summon_blaze
/give @s ebwizardry:spell_book_summon_snow_golem
/give @s ebwizardry:spell_book_snowball
```

Vincula los libros en tres ranuras distintas. Para cada uno, lleva la varita en la mano principal y el libro en la secundaria y usa la mesa. Cambia de ranura agachándote y haciendo clic derecho al aire.

| Hechizo | Nivel | Maná | Cómo probarlo |
|---|---|---:|---|
| Invocar Blaze | Avanzado | 40 | Mantén el uso 10 ticks. Deja espacio a tu alrededor y un enemigo visible a seis bloques. El Blaze prepara una ráfaga y desaparece tras 600 ticks. |
| Invocar gólem de nieve | Aprendiz | 15 | Lanza en terreno abierto y en un bioma fresco. Se comporta como un gólem de Minecraft y puede morir por calor o daño. No tiene temporizador. |
| Bola de nieve | Novato | 1 | Apunta a un Blaze salvaje. La bola le inflige tres puntos. No se espera ese daño contra criaturas normales. |

Los gólems de nieve invocados cuentan para nearbySummonLimit mientras estén vivos y cerca del jugador. Una zona sin espacio libre impide la invocación. El ejemplo examples/blaze reduce la duración a 300 ticks. Copia la carpeta blaze en datapacks del mundo y reinicia. Retírala y reinicia para restaurar la duración de las nuevas invocaciones.
