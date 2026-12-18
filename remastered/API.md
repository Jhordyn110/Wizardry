# API experimental 0.2.0
La clase pública wizardry.SpellBook permite a otro mod registrar mejoras compuestas por efectos de Minecraft. Ambos lados necesitan los registros de objetos. El servidor lee el registro de mundo ebwizardry:spell al iniciar. En el DeferredRegister.Items del complemento registrar el libro y añadir sus modelos y traducciones.

```java
items.registerItem("respirar", p -> new wizardry.SpellBook(p,
    net.minecraft.resources.Identifier.parse("ejemplo:respirar")));
```

En data/ejemplo/ebwizardry/spell/respirar.json guardar

```json
{
  "tier": 2, "element": "earth", "cost": 30, "chargeup": 15, "cooldown": 250,
  "effects": [{"effect":"minecraft:water_breathing","ticks":1200,"amplifier":0}]
}
```

Añadir la traducción spell.ejemplo.respirar. Usar niveles 0 a 3, duración de 1 a 12000 ticks, amplificador de 0 a 10, hasta cuatro efectos, maná de 0 a 1000, preparación de 0 a 200 y espera de 0 a 12000 ticks. Los registros propios requieren al menos un efecto o un proyectil y nombres de hasta 256 caracteres. Las acciones Heal, Blink y Frost Ray usan Java y no admiten preparación configurable. El datapack examples/curacion sustituye heal. Actualizar los paquetes 0.1 para incluir tier.

Los 37 registros locales ejercitan el mecanismo de libros. Falta probar un complemento externo y exponer una API para comportamientos Java arbitrarios.

## Proyectiles de 0.3.0
Un libro externo admite una lista de efectos sobre el lanzador o una definición projectile. En esta segunda modalidad, el servidor calcula la trayectoria y el daño al impactar. Ejemplo de datos de un proyectil de hielo con dos impactos como máximo.

```json
{
  "element": "ice", "tier": 2, "cost": 20, "chargeup": 5, "cooldown": 20,
  "damage": 10, "range": 15, "effect_duration": 300,
  "projectile": {
    "lifetime": 120, "gravity": true, "max_hits": 2,
    "impact": "ebwizardry:frost", "strength": 0
  }
}
```

lifetime limita la vida a 1–200 ticks. En vuelo recto, la velocidad es alcance dividido por vida. Con gravedad se estima el alcance horizontal desde la altura de salida, con aceleración de 0,05 bloques por tick al cuadrado y arrastre de 0,99. max_hits admite de 1 a 16 objetivos diferentes. knockback_strength multiplica la velocidad por un valor de 0 a 1. impact identifica el efecto de estado y strength su amplificador de 0 a 4. Las sustituciones antiguas de fireball y magic_missile requieren ahora projectile.

La etiqueta de daño ebwizardry:magic incluye minecraft:magic y minecraft:indirect_magic. Ward reduce solo el daño de la etiqueta. La compatibilidad con daños de terceros requiere añadir sus tipos y comprobarlos.

## Áreas en 0.4.0
El objeto projectile.burst configura la explosión al impactar. kind admite fire, spark, smoke, poison, force o ice. radius va de 1 a 12 bloques. max_targets va de 1 a 64 y solo cuenta objetivos secundarios. damage dentro de burst representa el daño secundario, mientras que damage en la raíz corresponde al impacto directo. duration y strength del área son independientes del efecto directo. shards admite de 0 a 16 para ice. Si ice_shard contiene otra explosión, se desactiva la fragmentación para evitar ciclos.

Con gravity activada, los proyectiles con área tienen aceleración de 0,03 bloques por tick al cuadrado. Los demás conservan 0,05. Ejemplo de datos de referencia en src/main/resources/data/ebwizardry/ebwizardry/spell/poison_bomb.json. Las propiedades utility solo se aplican a los comportamientos registrados en Magic.

## Rayos en 0.5.0
Las cinco definiciones integradas aceptan chargeup y cooldown en ticks. cost se reparte entre dos pulsos por segundo a 20 TPS. El primer pulso recibe el punto sobrante si el coste es impar. En life_drain se admite heal_factor entre 0 y 1. En ray_of_purification se admite undead_damage_multiplier entre 1 y 10. El campo effect_duration expresa ticks y burn_duration expresa segundos. Los nombres de las conductas están fijados en Java. Registrar un libro externo por sí solo no añade una conducta de canalización.

## Electricidad en 0.6.0
En chain_lightning el campo damage corresponde a primary_damage. El objeto chain conserva secondary_damage y tertiary_damage entre 0 y 100, secondary_range y tertiary_range entre 1 y 12, secondary_max_targets entre 0 y 8 y tertiary_max_targets entre 0 y 4 por rama. Un límite cero desactiva los saltos de ese nivel. En lightning_pulse el objeto utility contiene effect_radius de 1 a 16 y repulsion_velocity de 0 a 3. La velocidad se expresa en bloques por tick. Reiniciar el mundo para aplicar los cambios.

## Electricidad en 0.7.0
lightning_web comparte el objeto chain de chain_lightning. damage expresa el daño del primer impacto de cada pulso. cost es el coste de veinte ticks de canalización. La definición debe incluir chain para que la mesa permita vincular el libro. lightning_bolt usa range y damage junto a cost, cooldown, tier, element y chargeup. No activa fuego ni transforma bloques.

## Electricidad en 0.8.0
La definición arc utiliza range y damage. En blinding_flash se usa utility.effect_radius para el radio de 1 a 16 bloques y effect_duration para la duración de 1 a 12000 ticks. En ambos casos se conservan cost, tier, element, chargeup y cooldown. Los archivos están en data/ebwizardry/ebwizardry/spell dentro del paquete.

## Electricidad en 0.9.0
En charge, el objeto utility acepta charge_speed en bloques por tick hasta 3, duration entre 1 y 60 ticks y knockback_strength de 0 a 2. En paralysis, utility.critical_health se expresa en puntos de salud de 0 a 100 y utility.player_effect_duration_multiplier admite valores entre 0 y 1. effect_duration expresa la duración base en ticks y chargeup la preparación. Los libros reutilizan el formato documentado anteriormente.

## Proyectiles guiados de 0.10.0
El objeto projectile acepta seeking_strength entero entre 0 y 8. El valor indica el margen de búsqueda en bloques. El disco usa disc igual a true y max_hits entre 1 y 16. lifetime se mide en ticks. Los valores originales de la chispa son 25 de alcance, 50 ticks y margen 5. Para el disco son 30 de alcance, 30 ticks y margen 5. La guía ajusta la dirección sin garantizar que vaya a acertar.

## Electricidad en 0.11.0
En static_aura, damage define el daño de respuesta y effects contiene el efecto ebwizardry:static_aura. En lightning_hammer, damage corresponde al daño directo y effect_duration a la vida total en ticks. El objeto utility contiene effect_radius de 1 a 16 bloques, attack_interval de 1 a 1200 ticks, secondary_max_targets de 1 a 32 y splash_damage de 0 a 100. El identificador de modelo ebwizardry:lightning_hammer se utiliza internamente mediante el componente de modelo del objeto mostrado.

## Campos eléctricos de 0.12.0
Los comportamientos de Field están asociados a los identificadores lightning_sigil y stormcloud. Ambos usan range y damage en la raíz y utility.effect_radius entre 1 y 16. En el sigilo, damage corresponde a direct_damage. El encadenamiento se configura con utility.secondary_range entre 1 y 16, utility.secondary_max_targets entre 0 y 32 y utility.splash_damage entre 0 y 100. La nube admite effect_duration entre 1 y 12000 ticks. El intervalo de 150 ticks por víctima está en Java como en 1.12.2.

Para ajustar el sigilo, copia la carpeta examples/sigilo a datapacks del mundo y reinicia. El ejemplo limita los objetivos secundarios a dos. No cambies el identificador. El registro de nuevos comportamientos Java por terceros sigue pendiente.

## Clima e invocaciones de 0.13.0
Spell.Special agrupa propiedades opcionales en la raíz del JSON mediante MapCodec. Los datapacks anteriores conservan sus rutas.

- invoke_weather acepta thunderstorm_chance de 0 a 1. La probabilidad inicial es 0,2 al comenzar la lluvia.
- thunderstorm acepta lightning_bolts de 1 a 10, utility.effect_radius de 1 a 16 y chain con el mismo formato de chain_lightning. El máximo de secondary_max_targets es ahora 12. El impacto directo usa el daño de lightning_bolt.
- Las tres invocaciones requieren minion_count de 1 a 4, summon_radius de 1 a 6 y minion_lifetime de 1 a 12000 ticks. Toman sus ataques de arc, lightning_disc e ice_shard. El coste y el enfriamiento corresponden al lanzamiento de la invocación.
- Los sigilos de fuego y hielo leen utility.effect_radius, range y damage. Para fuego, burn_duration se expresa en segundos. Para escarcha, effect_duration se expresa en ticks y effect_strength es el amplificador de 0 a 4.

Los identificadores de comportamiento se seleccionan en Magic.cast. La extensión pública de comportamientos por otros mods queda pendiente.

## Configuración por datos de 0.14.0
- summon_blaze admite minion_count de 1 a 4, summon_radius de 1 a 6 y minion_lifetime de 1 a 12000 ticks. examples/blaze muestra una duración de 300 ticks.
- summon_snow_golem admite summon_radius de 1 a 6. Siempre crea un gólem de nieve convencional sin tiempo de expiración. Omitir minion_count y minion_lifetime.
- snowball usa range de 1 a 48 para calcular la velocidad de salida de una bola de nieve nativa. No requiere projectile. El daño lo determina la entidad de Minecraft.

## Propiedades adicionales de 0.15.0

El campo opcional `parameters` permite números de 0 a 24000. Cada comportamiento consume claves específicas. Los nombres no reconocidos se ignoran. No todas las claves heredadas tienen aún un efecto jugable. Reemplaza el JSON completo en un datapack del mundo y reinicia. Por ejemplo, para que la luz dure 60 segundos a 20 TPS usa `data/ebwizardry/ebwizardry/spell/light.json` con este contenido.

```json
{"cost":5,"cooldown":15,"chargeup":0,"element":"sorcery","tier":0,"range":4,"parameters":{"duration":1200}}
```

La duración de un objeto conjurado se indica en `parameters.item_lifetime`. Las invocaciones normales mantienen `minion_lifetime`, `minion_count` y `summon_radius` en la raíz. Clairvoyance usa `parameters.range` para mantener su alcance separado del límite de trazado de 48 bloques. Cambiar datos no crea nuevas clases de comportamiento.

## Magos en 0.18.0

El campo booleano opcional `npc` en la raíz de cada definición vale true por defecto. Usar false para excluir un ataque del sorteo y la selección de magos sin afectar al jugador. El registro de datos requiere reiniciar el mundo. El ejemplo examples/magos reemplaza toda la definición de fireball y puede entrar en conflicto con otro paquete que cambie ese archivo. Solo se admiten las acciones de MAGES.md. Activar el campo por sí solo no implementa una acción nueva.

## 0.19.0 local

Las funciones ebwizardry:wizard_spell y ebwizardry:spectral_dust operan en tablas de botín de entidad. La primera resuelve un libro del equipo del mago malvado y devuelve una pila vacía si no hay candidato. La segunda elige polvo espectral según el vestigio. Consulta data/ebwizardry/loot_table/entities para ver ambas definiciones.

## 0.20.0 local

El componente ebwizardry:upgrades es un entero de 18 bits. Los campos de dos bits empiezan en las posiciones definidas explícitamente por WandUpgrade.Kind. La ausencia del componente corresponde a cero mejoras. Nunca modificar el entero directamente para aplicar un objeto. Usar la validación del servidor en la mesa. El componente bindings admite de cinco a ocho identificadores. Las ranuras activas se calculan según la sintonización.

## Repertorio de criaturas en 0.21.0

MAGES.md enumera los 43 identificadores admitidos. Para excluir uno del repertorio, sobrescribe su definición completa en data/ebwizardry/ebwizardry/spell y fija `npc` en `false`, como en examples/magos. La opción no impide al jugador usar el hechizo. Habilitar la propiedad requiere también un comportamiento implementado en MageSpells. Las áreas leen utility.effect_radius y las descargas usan los límites y el daño de chain.
