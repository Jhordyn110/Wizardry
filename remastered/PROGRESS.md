# Versión 0.21.0 local

Fase 6 en curso. El repertorio aumenta de 26 a 43 ataques entre los que se eligen hasta cuatro por mago. Incluye los 19 proyectiles de las definiciones habilitadas para NPC. Se incorporan hechizos de área, descargas encadenadas y reintentos sin repetir candidatos fallidos.

Con Java 25, Minecraft 26.3 y NeoForge 26.3.0.119 en Linux pasaron los 50 escenarios obligatorios, 49 del mod y uno de Minecraft, tanto con `./gradlew --offline clean build runGameTestServer` como en un MDK separado con el JAR en mods. También pasó `python verify_content.py`. Gradle informa de API obsoletas y no hay pruebas JUnit en src/test. El catálogo de 188 definiciones conserva paridad parcial.

El cliente del MDK reconoció 0.21.0, cargó recursos con Brasa-26.3.zip activo e inició el sonido con salida nula. Se detuvo manualmente tras la carga en modo sin pantalla. No se verificaron una partida gráfica, Windows, dos clientes ni rendimiento.

## Archivos y problemas

Se modificaron Mage, MageSpells, MageShot, MageRay, Magic, Guidance, Burst, Lightning y Checks, junto con gradle.properties, verify_content.py, audit.py, los informes generados y la documentación. Al comparar EntityAIAttackSpell se detectó que un ataque bloqueado agotaba el turno. Ahora se prueba otra opción y se difiere el inicio de la canalización hasta que el primer pulso tenga éxito. Se corrigió el verificador para excluir la ranura vacía none, que carece de JSON de hechizo.

## Continuación

Abrir /workspace/usuario/remastered con JDK 25. Ejecutar `python verify_content.py` y `./gradlew clean build runGameTestServer`. Para regenerar la auditoría usar `python audit.py` con javalang 0.13.0 y el código original en ../src, seguido de `python coverage_report.py`. Evitar recompilar en la misma carpeta mientras se ejecuta Minecraft.

Leer MAGES.md y ENTITIES.md. El siguiente objetivo es reproducir los 20 ticks de seguimiento y la precisión por dificultad, con pruebas frente a obstáculos y enemigos en movimiento. Quedan la revisión de otras criaturas, los efectos diferidos de las mejoras, la comprobación visual del equipo, la persistencia con reinicio y dos clientes reales. No pasar por cerrada la fase 6.

# Versión 0.20.0 local

Fase 6 en curso. Se completaron las categorías de mercancía de EntityWizard.getRandomItemOfTier con la distribución original de Aprendiz en modo de descubrimiento. Los magos ya venden armaduras de seda, pergaminos de identificación y las nueve mejoras de varita. Las 32 piezas aportan defensa con reserva, reducción de coste por escuela y recarga en la mesa. Las varitas pueden alcanzar ocho ranuras. Las mejoras se conservan al ascender con tomos. Se mantiene el catálogo de 188 hechizos y los 23 identificadores de criaturas vivas.

## Archivos

Nuevos WizardArmour.java, WandUpgrade.java, IdentificationScroll.java, EQUIPMENT.md, outfit_textures.json, 42 iconos con modelos y definiciones de objeto, ocho definiciones de equipo y 16 capas. Se modificaron Wizardry, WizardShop, Wand, Magic, Spell, Study, Channel, Zone, Field, Cataclysm, Checks, las traducciones, gradle.properties, audit.py, verify_content.py, informes y documentación. No se alteró el original.

## Pruebas y problemas

Pasaron los 44 escenarios en el proyecto con una compilación limpia. El condensador inicialmente no recargó el inventario del jugador de prueba a los 50 ticks. Se sustituyó el método de inventario del objeto por una revisión de inventario desde el evento de servidor y se mantuvo la comprobación de ambas manos. Se corrigió también la construcción de los componentes de seda. Consultar TESTS.md para los ensayos del paquete instalado y las limitaciones restantes. Sin mediciones de carga.

## Siguiente sesión

Desde /workspace/usuario/remastered con Java 25 ejecutar `python verify_content.py` y `./gradlew clean build runGameTestServer`. Rehacer la auditoría con `python audit.py` y `python coverage_report.py` teniendo ../src disponible y javalang 0.13.0. Evitar recompilar en la misma carpeta mientras corre el servidor. Leer EQUIPMENT.md, ENTITIES.md y KNOWN_ISSUES.md. Mantener las copias locales y no redistribuir.

Siguiente objetivo de fase 6, ampliar los ataques disponibles para magos y comparar sus decisiones de combate con el legado. Quedan las pruebas con dos clientes reales y reinicio de servidor, el aspecto del equipo en partida y la validación de mejoras en efectos diferidos. Las armaduras avanzadas y sus bonificaciones siguen pendientes. Las torres se abordarán en fase 7.

# Versión 0.19.0 local

Fase 6. Se completó el registro de las 23 criaturas de entity/living y los 12 huevos originales. La paridad de comportamiento y la validación de la fase siguen abiertas. No se publicó nada. La base 1.12.2 permanece intacta.

## Trabajo realizado

Se añadieron tipos para esbirros y variantes, el talismán en mano secundaria, la baba como pasajero, el vestigio y los siete polvos espectrales. Se recuperaron texturas de espíritus y gólem. Se ampliaron comercio, reposición, botín y aparición natural. El consumo de maná de magos y la rotura de obstáculos son configurables y están desactivados por defecto. Ver ENTITIES.md y MAGES.md.

Se añadieron Minions, MagicSlime, Remnant, RemnantRenderer, WizardLoot, WildMobs, MageObstacle, living.json y ENTITIES.md. Cambios en WizardShop, Mage, MageSpells, MageRay, MageShot, Wizardry, Army, Summons, SummonRenderers, Phoenix, ShadowWraith, Spirits, Zone, Control, ServerSettings, Checks, gradle.properties, ejemplos, recursos, etiquetas, biomas, botín, traducciones, scripts de auditoría y documentación.

## Comprobaciones e incidencias

Pasaron 40 escenarios en el proyecto y 40 con el JAR instalado en otro MDK. El cliente cargó recursos y sonido sin pantalla. Se corrigieron la etiqueta de montura y la identificación del vínculo bond en el verificador. Una ejecución intermedia coincidió con una recompilación y se interrumpió al faltar una clase. Mantener las ejecuciones del mismo directorio en serie. Ver TESTS.md. Sin resultados de rendimiento.

## Continuación

Desde /workspace/usuario/remastered con JDK 25, ejecutar `python verify_content.py` y `./gradlew clean build runGameTestServer`. Con el original en ../src y javalang 0.13.0, regenerar los informes con `python audit.py` y `python coverage_report.py`. Revisar los límites de ENTITIES.md. El próximo objetivo es verificar la persistencia en un servidor convencional y el aspecto en clientes, ampliar el repertorio y las mercancías restantes, y corregir diferencias antes de las torres de fase 7. No hay EULA aceptada en los directorios de ejecución de este proyecto. Conservar los archivos para uso privado.

# Versión 0.18.0 local

Fase 6 en curso. Los magos de ambas facciones eligen entre 26 ataques. Se guardan hasta cuatro hechizos en el equipo. La selección tiene en cuenta distancia, inmunidades y efectos activos. Hay canalización interrumpible y una opción de datapack para excluir ataques de la IA. Se mantienen los 188 libros con paridad parcial.

Se añadieron MageSpells.java, MageRay.java, MAGES.md y examples/magos. Se modificaron Mage, MageShot, Battle, Channel, Spell, Checks, gradle.properties, verify_content.py, audit.py, informes de cobertura y paridad, instrucciones y documentación de desarrollo.

Se ajustaron los escenarios de duelo e inmunidad para equipar ataques concretos y que el sorteo no altere sus resultados. Pasaron la compilación limpia, la comprobación de recursos y las 31 pruebas obligatorias tanto en el proyecto como con el JAR instalado en un segundo MDK. Ver TESTS.md. Falta comprobar el datapack en una partida y medir rendimiento. Si no queda ningún ataque válido el mago puede mantener la pose de preparación mientras reintenta.

Continuar en /workspace/usuario/remastered con Java 25. Ejecutar `python verify_content.py`, `python coverage_report.py` y `./gradlew clean build runGameTestServer`. Para regenerar FEATURE_PARITY.md usar `python audit.py` con javalang 0.13.0 y el original en ../src. Siguiente objetivo de fase 6, comparar las ofertas de WizardShop con EntityWizard, ampliar el comercio y sus pruebas. Quedan ataques, gestión de maná, botín, otras entidades y validación con dos clientes. Mantener el original intacto y los artefactos en privado.

# Versión 0.17.0 local

La fase 6 sigue en curso. Pasaron los 27 escenarios en el proyecto y en un MDK separado con el JAR instalado. El cliente sin pantalla cargó recursos y sonido. Ver TESTS.md. Se añadieron magos neutrales y hostiles, apariencias, decisiones básicas de ataque, curación, interacción comercial y persistencia. Se mantienen los 188 libros y las tres invocaciones de 0.16.0. El original sigue intacto. Uso privado, sin publicación.

Nuevos archivos Mage.java, MageShot.java, MageRenderer.java, WizardShop.java y mage_textures.json. Cambios en Wizardry, SummonRenderers, Checks, gradle.properties, recursos e idiomas, audit.py, verify_content.py e informes. Ver README.md para generar los dos magos y probar la tienda.

La compilación inicial requirió sustituir swing por swingForAttack. La prueba de duelo debía distinguir el daño del misil de la curación, por lo que se inicia con ambos magos heridos. Para el comercio se usa el jugador conectado de GameTest. Su implementación fija gameMode() a creativo, así que se usa otro jugador con modo de supervivencia explícito para comprobar la hostilidad. No se cambió la lógica del servidor para adaptar esas pruebas.

Para continuar con Java 25 en /workspace/usuario/remastered, ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. Regenerar el índice desde ../src con python audit.py y javalang 0.13.0. Las prioridades siguientes son el repertorio completo de magos, la ampliación de ofertas, pruebas gráficas y de dos clientes y el resto de entidades originales. La generación de torres corresponde a la fase 7.

# Versión 0.16.0 local

Fase 6 en curso. Las tres invocaciones phoenix, ice_giant y shadow_wraith usan los identificadores de WizardryEntities. Se trasladaron las 9 piezas del fénix y las 22 del gigante y sus texturas originales. El espectro se representa mediante partículas. El fénix sigue el terreno y canaliza Flame Ray. El gigante aplica escarcha en combate cuerpo a cuerpo. El espectro usa Darkness Orb. Se mantienen los 188 identificadores de hechizo.

Se cambiaron Summons, Army, Magic, Burst, SummonRenderers, Checks, gradle.properties, idiomas, audit.py, verify_content.py e informes. Se añadieron IceGiant, Phoenix, ShadowWraith, SummonLayers y dos PNG. El código antiguo no se modificó. Los archivos de esta versión son privados para pruebas locales.

La primera preparación de Minecraft falló con ConnectException al descargar el manifiesto. Se recuperó con el proxy HTTPS y el almacén de certificados del entorno. La compilación limpia y los 24 escenarios de GameTest pasaron en Linux, tanto en el proyecto como con el JAR en un MDK separado. El cliente sin pantalla cargó recursos y sonido. Los ensayos legend y shadow comprueban entre otras cosas que la entidad se vuelva a insertar tras guardar y leer los datos y conserve su dueño y vencimiento.

Para continuar en /workspace/usuario/remastered con Java 25, ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. Para regenerar los índices desde ../src se necesita python audit.py con javalang 0.13.0. Ver TESTS.md y KNOWN_ISSUES.md. Próximo objetivo de fase 6, portar al mago y al mago hostil con selección de objetivos, hechizos y persistencia. Pendientes la comparación visual en partida, pruebas con jugadores reales, Windows y rendimiento. No distribuir.

# Versión 0.15.0 local

Fase 5. Se completó la incorporación del catálogo de 188 hechizos de 4.3.20 y sus 188 libros. Quedan pruebas de equivalencia y diferencias jugables en KNOWN_ISSUES.md. No se han cerrado las fases 6 a 12. La copia original se mantuvo separada y no se publicó nada.

Se añadieron 123 hechizos desde la versión 0.14.0. Se cambiaron Army, Battle, Cataclysm, Channel, Checks, Control, Gear, Magic, Routes, Spell, Spirits, Summons, Terrain, Travel, Wand, Wizardry y Zone. También se cambiaron gradle.properties, recursos, receta y botín de la piedra, efectos, modelos, idiomas, audit.py, verify_content.py, coverage_report.py e informes. SPELLS.md permite localizar libros y estadísticas.

Se corrigieron incompatibilidades con BreakBlockEvent, PushReaction y mensajes de servidor. Se ajustaron los ensayos de recarga, agresor, altura de Meteor, radio de Growth Aura y recuento de invocaciones. La muerte del jugador de prueba se inicia explícitamente porque el jugador de prueba no recibió el daño de kill al entrar. El registro de muertes usa el reloj de servidor. Las pruebas finales pasaron 22 escenarios en el proyecto y en el segundo MDK con el JAR en mods. El cliente sin pantalla se detuvo tras cargar recursos y sonido. Ver TESTS.md.

Para retomar desde /workspace/usuario/remastered, configurar Java 25 y ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. La auditoría requiere ../src y javalang 0.13.0. Revisar FEATURE_PARITY.md junto a KNOWN_ISSUES.md. El siguiente objetivo es comparar los efectos parciales, verificar impactos, vida útil, restauración y propiedad en dos clientes y tras reinicios. Después abordar la fase 6 de entidades e IA. No usar mundos importantes.

# Versión 0.14.0 local
Fase 5 en curso. Se incluyen 65 de 188 identificadores y quedan 123. Hielo y fuego alcanzan ocho cada uno. Las fases 6 a 12 siguen abiertas. Sin publicación ni cambios en el original.

Se añadieron summon_blaze, summon_snow_golem y snowball. Se cambiaron Wizardry, Spell, Magic, Summons, SummonRenderers, Checks, gradle.properties, audit.py, verify_content.py, el catálogo, los libros, los idiomas, los informes y examples/blaze. El gólem original carece de temporizador. La versión moderna conserva esa propiedad y añade un vínculo de dueño. Las bolas de fuego del Blaze no encienden bloques.

Se verificaron once GameTests tanto en el proyecto como con el JAR instalado en el segundo MDK. La reconstrucción desde NBT conservó los datos de las cinco invocaciones. También se probaron la falta de espacio, el límite local de ocho y la liberación de una plaza. No se observaron fallos en los escenarios finales. Ver TESTS.md y KNOWN_ISSUES.md.

Para continuar desde /workspace/usuario/remastered con JDK 25, ejecutar python audit.py con javalang 0.13.0 y ../src, python coverage_report.py, python verify_content.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test instalar solo el nuevo JAR de Wizardry en run/mods y ejecutar ./gradlew runGameTestServer y ./gradlew runClient.

Siguiente objetivo de fase 5. Revisar summon_zombie y summon_skeleton y las reglas de equipamiento, combustión diurna y botín de sus entidades. Comprobar el vínculo tras guardar en disco y reiniciar un servidor real. Mantener separadas la cobertura de identificadores y la paridad de comportamiento.

# Versión 0.13.0 local
Fase 5 en curso. Hay 62 hechizos incluidos de 188 y quedan 126. Electricidad alcanza 22 de 22 identificadores, fuego 7 de 23 y hielo 6 de 23. La paridad jugable sigue siendo parcial. No se publicó el código ni el JAR.

Se añadieron Weather, Summons, SummonRenderers y ServerSettings. Cambiaron Magic, Lightning, Field, Burst, Spell, Wizardry y Checks, los scripts audit.py, make_fixture.py y verify_content.py, gradle.properties, las definiciones, modelos, sonidos, texturas, libros, traducciones, la estructura weather_range, examples/ebwizardry-synced.toml y la documentación.

Se separó la estructura de pruebas de clima para mantener los efectos en el área del escenario. Se corrigió la caducidad con IA desactivada y se añadió el impacto directo del rayo además de sus ramificaciones. La configuración sincronizada permite impedir cambios de clima y limitar invocaciones locales. Ver TESTS.md para las ocho pruebas de servidor en ambos entornos y KNOWN_ISSUES.md para las limitaciones. Falta probar las entidades tras guardar y recargar chunks, además de la presentación en partida.

Para retomar en /workspace/usuario/remastered con JDK 25, ejecutar python audit.py con javalang 0.13.0 y ../src, python coverage_report.py, python verify_content.py y ./gradlew clean build runGameTestServer. Instalar solo el nuevo JAR en /workspace/jar-test/run/mods y ejecutar allí ./gradlew runGameTestServer y ./gradlew runClient. La copia original no se modificó.

Próximo objetivo de fase 5. Auditar summon_blaze y summon_snow_golem, comprobar la persistencia de Bond y ampliar los escenarios de aliados y obstáculos. Mantener abiertas las fases 6 a 12.

# Versión 0.12.0 local
Fase 5 en curso. Hay 55 de 188 hechizos con libro y 133 pendientes. Electricidad tiene 18 de 22. Las fases 6 a 12 siguen abiertas. El código original permanece intacto y la versión es de uso local.

Se agregó Field.java y se actualizaron Checks, Magic, Spell, Wand, Utility, Lightning y Wizardry. Se añadieron definiciones, libros, traducciones, eventos de sonido y el modelo de suelo con el PNG original. También cambiaron gradle.properties, audit.py, verify_content.py, el inventario de paridad, los informes y el ejemplo examples/sigilo.

La API actual usa setPermanentlyInvulnerable en la prueba. La primera prueba ampliada detectó la desaparición prematura de un campo con objetivos protegidos. Se añadió un filtro explícito de invulnerabilidad permanente. El cliente avisó de una referencia particle ausente en el modelo del sigilo. Se añadió la referencia al PNG y se amplió el verificador. La compilación limpia, los cuatro GameTests en los dos entornos y la carga de recursos sin la advertencia del sigilo se verificaron en Linux. Consultar TESTS.md para los resultados y KNOWN_ISSUES.md para las diferencias. Queda por verificar la persistencia en disco y el anillo de la nube.

Para retomar en /workspace/usuario/remastered con Java 25, ejecutar python audit.py con javalang 0.13.0 y ../src, python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. Para la segunda prueba copiar solo el JAR actual a /workspace/jar-test/run/mods y ejecutar allí ./gradlew runGameTestServer y ./gradlew runClient.

Siguiente objetivo de fase 5. Migrar invoke_weather y thunderstorm tras la revisión inicial en AUDIT.md. Quedan además summon_lightning_wraith y summon_storm_elemental en electricidad.

# Versión 0.11.0 local
Fase 5 en curso. 53 de 188 identificadores con libro y 135 pendientes. Electricidad tiene 16 de 22. Ver COVERAGE.md. La rama local sigue sin publicarse.

Se añadieron Hammer.java y StaticAura.java. Se modificaron Lightning, Wizardry, Checks, Spell, Magic, Utility, gradle.properties, audit.py, verify_content.py y los documentos del proyecto. Además de las dos definiciones y sus libros se incorporaron el modelo 3D y la textura originales del martillo, sonidos e icono del aura. El árbol de 1.12.2 permanece intacto.

La primera carga del cliente detectó la textura fuera del atlas de objetos. Se movió a textures/item y se adaptaron las referencias del modelo y la validación. Se actualizó la llamada a knockback para la firma de 26.3. El escenario inicial del martillo no alcanzó los ocho objetivos previstos. Se separaron los escenarios de los jugadores integrados y se cambió la posición del control de distancia para evitar el límite físico del campo. La prueba de 600 ticks pasó tras esos ajustes. Ver TESTS.md. El martillo no se conserva al descargar chunks, no se recoge con anillo y su representación en una partida sigue sin verificarse.

Para continuar en /workspace/usuario/remastered con JDK 25, ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test dejar solo la nueva versión de Wizardry en run/mods, ejecutar ./gradlew runGameTestServer y luego ./gradlew runClient. El inventario se regenera con python audit.py usando javalang 0.13.0 y ../src.

Siguiente objetivo de fase 5. Revisar Lightning Sigil y Stormcloud, con énfasis en la vida útil de las construcciones, el disparo contra objetivos válidos y el comportamiento al descargar chunks. Las fases 6 a 12 están abiertas.

# Versión 0.10.0 local
Fase 5 en curso. 51 de 188 identificadores con libro, 137 pendientes. Electricidad tiene 14 de 22. Ver COVERAGE.md. No se ha publicado la versión local.

Se añadió Guidance.java y se modificaron Flight, Magic, Wizardry, Checks, gradle.properties, verify_content.py, audit.py y la documentación. Se incorporaron las definiciones y los libros homing_spark y lightning_disc, traducciones y sonidos de lanzamiento e impacto. El árbol original de 1.12.2 se conserva en ../src.

No hubo errores de compilación en esta tanda. Se verificó la búsqueda lateral, el impacto del disco en dos objetivos, el bloqueo por obstáculos y la duración de ambos proyectiles. Siguen pendientes la textura animada del disco, las pruebas con jugadores reales y las fases 6 a 12. Ver TESTS.md y KNOWN_ISSUES.md.

Para retomar, entrar en /workspace/usuario/remastered con JDK 25. Ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. Instalar un solo JAR de Wizardry en /workspace/jar-test/run/mods y repetir ./gradlew runGameTestServer desde /workspace/jar-test. Para los recursos usar ./gradlew runClient. El inventario se regenera con python audit.py, javalang 0.13.0 y ../src.

Siguiente objetivo de fase 5. Revisar Lightning Hammer y Static Aura en la fuente original y comprobar sus efectos sobre varios objetivos y aliados.

# Versión 0.9.0 local
Fase 5 en curso. Hay 49 hechizos de 188, excluyendo none. Faltan 139 por incorporar y queda por comprobar la paridad de los ya incorporados. Electricidad tiene 12 de 22. COVERAGE.md recoge los identificadores pendientes. Las fases 6 a 12 siguen abiertas y quedan comprobaciones de las fases iniciales. No hay fecha de finalización verificada.

Se añadieron Charge.java, Paralysis.java, coverage_report.py y COVERAGE.md. Se modificaron Lightning, Utility, Magic, Wizardry, Spell, Checks, las definiciones, libros, efecto y sonidos, gradle.properties, audit.py, verify_content.py y documentación. La rama no se ha publicado. El legado en ../src permanece intacto.

Se evitó reactivar la IA de criaturas que ya la tenían desactivada. Pasaron la compilación limpia y los GameTests de las dos instancias. Siguen pendientes la recarga de chunks, persistencia al reiniciar, observación del movimiento desde un cliente y juego multijugador real. Ver TESTS.md y KNOWN_ISSUES.md.

Para continuar con JDK 25, entrar en /workspace/usuario/remastered y ejecutar python verify_content.py, python coverage_report.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test instalar solo el JAR nuevo de Wizardry en run/mods y ejecutar ./gradlew runGameTestServer y ./gradlew runClient. python audit.py requiere javalang 0.13.0 y ../src. El siguiente objetivo de fase 5 es revisar Homing Spark y Lightning Disc con sus proyectiles y ciclos de vida.

# Versión 0.8.0 local
Fase 5 en curso. 47 hechizos con libro y 32 varitas. Esta entrega añade Arco eléctrico y Destello cegador a partir de la fuente 4.3.20. No se ha publicado nada.

Se modificaron Lightning.java, Magic.java, Spell.java, Wizardry.java, Checks.java, gradle.properties, audit.py, verify_content.py y los documentos del proyecto. Se añadieron dos definiciones, modelos, claves en español e inglés y el sonido flash.ogg. Los tres clips de arco ya estaban disponibles. La fuente de 1.12.2 se conserva en ../src.

No se encontró un fallo de compilación en esta entrega. Arco eléctrico no consume maná cuando falla. Destello cegador funciona incluso sin objetivos y se limita a 64 víctimas. Se verifican por separado los enlaces entre ítems y modelos de los 47 libros, las traducciones y los datos originales. Ver TESTS.md y KNOWN_ISSUES.md.

Para retomar, usar JDK 25 en /workspace/usuario/remastered. Ejecutar python verify_content.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test dejar un único JAR de Wizardry en run/mods y lanzar ./gradlew runGameTestServer seguido de ./gradlew runClient. Para regenerar el inventario, python audit.py requiere javalang 0.13.0 y ../src.

Próximo objetivo de fase 5. Revisar Charge y Paralysis con sus eventos y efectos asociados. Antes de implementar la parálisis hay que verificar la restauración de la IA al expirar, recibir daño o descargar la entidad. Queda pendiente la validación manual en cliente, el multijugador y las fases 6 a 12.

# Versión 0.7.0 local
Fase 5 en curso. Hay 45 hechizos con libro y 32 varitas. Rayo celestial y Red de relámpagos se basan en la fuente 4.3.20. No se ha publicado la rama local.

Cambios en Lightning.java, Channel.java, Magic.java, Spell.java, Wizardry.java, Checks.java, gradle.properties, audit.py y verify_content.py. Se añadieron modelos, traducciones, eventos de sonido y definiciones de datapack. El código de 1.12.2 permanece intacto en ../src.

Se evitó un problema del rayo visual de Minecraft que puede alterar cobre y activar pararrayos en el servidor. La nueva implementación limita el efecto visual a los clientes cercanos. No se han probado en una partida conectada el paquete de aparición, el trueno ni el uso de la varita. Ver TESTS.md y KNOWN_ISSUES.md.

Para continuar, entrar en /workspace/usuario/remastered con JDK 25. Ejecutar python verify_content.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test mantener solo el nuevo JAR de Wizardry en run/mods y ejecutar ./gradlew runGameTestServer y luego ./gradlew runClient. Para actualizar FEATURE_PARITY.md usar python audit.py con javalang 0.13.0 y ../src.

Siguiente objetivo de fase 5. Revisar arc y blinding_flash y contrastar sus propiedades con el legado antes de migrarlos. Permanecen pendientes los efectos continuos de canalización, la validación en multijugador y las fases 6 a 12.

# Versión 0.6.0 local
Fase 5 en curso. Hay 43 hechizos con libro y 32 varitas. Se incorporaron Relámpago en cadena y Pulso eléctrico a partir de la fuente 4.3.20. No se ha publicado la rama local.

Archivos modificados en esta versión. Lightning.java, Magic.java, Wizardry.java, Utility.java, Spell.java, Checks.java, gradle.properties, audit.py, verify_content.py, definiciones, modelos, traducciones, sonidos y documentación. El código original sigue intacto en ../src.

El filtro antiguo omitía candidatos fuera de radio y el empuje podía dividir por cero. Se corrigieron ambas situaciones y se añadió un límite de 64 víctimas al pulso. Los GameTests de proyecto y JAR instalado pasaron en Linux. Ver TESTS.md y KNOWN_ISSUES.md para los límites de la validación.

Para continuar, entrar en /workspace/usuario/remastered con JDK 25 y ejecutar python verify_content.py y ./gradlew clean build runGameTestServer. Repetir en /workspace/jar-test con un solo JAR de Wizardry en run/mods. Para actualizar FEATURE_PARITY.md usar python audit.py con javalang 0.13.0 y ../src.

Siguiente objetivo de fase 5. Comparar LightningBolt y LightningWeb, revisar el comportamiento ante protección de terrenos, inmunidades y coste de red. Faltan pruebas con jugadores conectados y las fases 6 a 12 siguen abiertas.

# Versión 0.5.0 local
Fase 5 en curso. 41 hechizos con libros y cinco rayos canalizados. Se mantienen las 32 varitas y el paquete Brasa opcional. No se ha publicado nada. La versión de origen auditada es la 4.3.20 del repositorio, sin comparación binaria con 4.3.6.

Cambios en Channel, Magic, Wand, Wizardry, Spell y Checks. Se añadieron cuatro definiciones de datapack, libros y modelos, textos EN/ES, sonidos de inicio y final, y validación en verify_content.py y audit.py. Se modificaron gradle.properties y los documentos de desarrollo, paridad y pruebas.

El diagnóstico inicial intentaba leer un campo privado de Minecraft. Se retiró esa lectura y se mide salud y maná. La prueba de Carga de hielo mezclaba la explosión con los fragmentos aleatorios y falló en ambas instancias. Ahora se mide la explosión un tick después del lanzamiento y se comprueban los fragmentos tres ticks después de la primera lectura. Los resultados se documentan en TESTS.md.

Para continuar, entrar en /workspace/usuario/remastered con JDK 25. Ejecutar python verify_content.py y ./gradlew clean build runGameTestServer. En /workspace/jar-test mantener solo el nuevo JAR de Wizardry en run/mods y ejecutar ./gradlew runGameTestServer y luego ./gradlew runClient. Para regenerar el inventario, python audit.py necesita javalang 0.13.0 y ../src.

Próximo objetivo de fase 5. Revisar ChainLightning y LightningPulse en la fuente original y probar objetivos múltiples, límites de alcance y aliados. Pendientes de validación la canalización en un cliente conectado, la muerte, el cambio de dimensión y las protecciones de terreno. Las fases 6 a 12 siguen abiertas.

# Versión 0.4.0 local
Fase 5 en curso. 37 hechizos y libros, de los cuales 14 son nuevos en esta entrega. Rama remastered-local en /workspace/usuario, sin publicación. El árbol de 1.12.2 se conserva aparte. Brasa sigue siendo opcional.

Cambios en Burst, Utility, Flight, Magic, Spell, Wizardry, Checks, recursos, make_fixture.py, audit.py, verify_content.py y documentación. La prueba anterior de empuje del rayo falló en las dos instancias con la estructura de un bloque. Se creó un campo de 14 × 6 × 12 y se comprueba tanto el desplazamiento como el impulso. La causa exacta de la intermitencia no quedó aislada. Ver TESTS.md.

Para retomar, entrar en /workspace/usuario/remastered con JDK 25. Ejecutar python verify_content.py y ./gradlew clean build runGameTestServer. Para probar el binario, copiar únicamente el nuevo JAR del mod a /workspace/jar-test/run/mods y ejecutar ./gradlew runGameTestServer desde /workspace/jar-test. Repetir runClient para los recursos. El mundo de prueba no sustituye un servidor con jugadores.

Siguiente objetivo de fase 5: comparar los hechizos de rayo y canalización con el legado, controlar permisos antes de congelar agua y nieve, verificar el tiempo de inmunidad de impactos consecutivos y la persistencia real en multijugador. Aún faltan familias completas, entidades propias y las fases posteriores. Los detalles históricos siguientes no sustituyen el estado actual.

# Versión 0.3.0 local
Fase 5 parcial. Hay 23 hechizos con sus libros, incluidos siete proyectiles nuevos y cinco defensas. Se conservan las 32 varitas. El original sigue intacto en /workspace/usuario/src. No se ha publicado la rama remastered-local.

Cambios en Flight, Magic, Spell, Frost, Protection, Wizardry y Checks, registros de datos, modelos, sonidos, iconos, traducciones, scripts de comprobación y documentación. El primer ensayo sobre un mismo gólem dio resultados intermitentes y se separaron los objetivos. Ver TESTS.md para las validaciones de la versión empaquetada y KNOWN_ISSUES.md para límites.

Continuar desde /workspace/usuario/remastered. Usar JDK 25, python verify_content.py y ./gradlew clean build runGameTestServer. La instalación de pruebas en /workspace/jar-test usa el MDK de ejemplo y carga el JAR desde run/mods. Sustituir la versión anterior al actualizarlo. El servidor convencional en /workspace/smoke mantiene eula=false. No aceptar la licencia por el usuario.

Siguientes tareas de fase 5: probar impactos repetidos con tiempos controlados y obstrucciones, migrar las áreas de Firebomb, Spark Bomb, Poison Bomb e Ice Charge comprobando sus inmunidades y radio en las entidades originales. Pendientes las invocaciones, demás familias, interfaz de mesa y validación multijugador. No se midió rendimiento.

# Versión 0.2.0 local
Fases 4 y 5 parciales. Compilación correcta, 11 hechizos, 32 varitas, 11 libros, tres tomos, 8 cristales y sus bloques, fragmento, mesa y mena. Registro de mundo, efectos compuestos, pestaña creativa y progresión. Se adelantó la mena para dar acceso a la fabricación de varitas en supervivencia. Ver API.md, TESTS.md y KNOWN_ISSUES.md.

Se modificaron Wizardry, Wand, Checks, Spell, Magic, recursos y audit.py. Se añadieron Study, Tome, Boon, SpellBook y verify_content.py. Ejecutar python verify_content.py y ./gradlew clean build runGameTestServer en remastered. Continuar con pruebas de interacción real, persistencia, botín de libros y tomos, interfaz de mesa y siguientes familias de hechizos. Los pasos posteriores del plan siguen pendientes. La comparación de rango original está invertida, se documentó la decisión.

## Historial de la versión 0.1.0

# Estado local
Fase 4 parcial, hito de cinco hechizos implementado. Rama remastered-local en /workspace/usuario. Base original c0be7475b234223e5a3276e62e38e69ffa6de0ce. Todo el código nuevo está en remastered. Referencia 4.3.6 en /workspace/original. Sin publicación.

## Trabajo y archivos
- audit.py analiza el árbol legado y produce java.json, spells.json y FEATURE_PARITY.md. AUDIT.md explica alcance y límites.
- Gradle y src/main/templates fijan Minecraft 26.3, NeoForge 26.3.0.119 y Java 25. Wizardry.java registra contenido, Wand.java implementa selección y recarga, Spell.java define datos y Magic.java ejecuta efectos. Recursos en src/main/resources. Instrucciones y ejemplo en README.md y examples/curacion.
- Checks.java se activa con runGameTestServer. Pasaron el test de Minecraft y ebwizardry:casting. El segundo usa un jugador de prueba, comprueba maná, límite por tick, mesa, costes, enfriamientos, impactos en gólem, curación y Blink. Se avanza el reloj de enfriamiento explícitamente si el jugador embebido no lo ha hecho.
- Corregidos certificados de Java con el almacén del sistema en este entorno, rutas de texturas y prueba con materiales infinitos. Persisten avisos de obsolescencia del MDK y de las API de pruebas. Ver KNOWN_ISSUES.md y PERFORMANCE.md.
- Cliente iniciado con SDL_VIDEODRIVER=offscreen, ALSOFT_DRIVERS=null y LIBGL_ALWAYS_SOFTWARE=1. Se cargaron recursos y sonido sin salida física. Se detuvo el proceso tras la carga (143). El dedicado de desarrollo alcanzó Done. Falló la consulta de servicios de Mojang. No hubo prueba de conexión.

## Siguiente sesión
Desde /workspace/usuario/remastered ejecutar ./gradlew clean build runGameTestServer. Si esta máquina exige proxy, usar el host y puerto de HTTPS_PROXY en las propiedades JVM https.proxyHost y https.proxyPort y javax.net.ssl.trustStore=/etc/ssl/certs/java/cacerts. No guardar esa configuración en el proyecto. Validar controles con cliente y dedicado en red local, guardado, reconexión y canalización real. Corregir diferencias de paridad e implementar descubrimiento, inventario de mesa y API extensible antes de fase 5. Faltan las fases 5 a 12. No se dispone del JAR original ni de mediciones comparativas.
El dedicado volvió a abrir el mismo mundo en 127.0.0.1 y guardó las dimensiones al recibir SIGTERM. Gradle registró 143 al detener ambos procesos. Compilación limpia final correcta.
