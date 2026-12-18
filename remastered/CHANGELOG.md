# Cambios
Inventario estático de 4.3.20 y selección del MDK.

## 0.1.0-local
Añadidos varita de aprendiz, cristal, mesa con recarga, selección cíclica, cinco hechizos, componentes de datos, parámetros por datapack, recursos ES/EN, efectos y pruebas de servidor. Revisar KNOWN_ISSUES.md antes de jugar.

## 0.2.0-local
Seis mejoras, once libros reutilizables, afinidad elemental, progresión, tomos, descubrimientos y pestaña creativa. Se añadieron materiales, recetas y generación de mena. Los paquetes anteriores deben incluir tier. Ver API.md.

## 0.3.0-local
Siete proyectiles adicionales, cinco defensas, efecto de escarcha, trayectorias con gravedad y penetración limitada. Se incluye una etiqueta de tipos de daño mágico. Ejemplos y cambios de formato en API.md.

## 0.4.0-local
Se añadieron seis proyectiles de área y ocho hechizos de curación, alimentación y movilidad. Las 37 definiciones tienen libro y traducciones. El campo de GameTest tiene 14 × 6 × 12 bloques. Brasa permanece en un paquete de recursos opcional.

## 0.5.0-local
Cuatro libros y rayos nuevos, cinco canalizaciones en total. Carga previa, cobros alternos, enfriamiento al terminar y sonidos de inicio y fin. Nuevas pruebas de objetivos alineados, obstrucción, agotamiento y daño periódico.

## 0.6.0-local
Dos hechizos avanzados y sus libros. Relámpago en cadena tiene tres niveles de daño y Pulso eléctrico aplica empuje horizontal. Se recuperaron cuatro archivos de sonido y se reutiliza el inicio del rayo eléctrico. Se añadieron pruebas de selección de objetivos, límites, coste, aliados, enfriamiento y empuje.

## 0.7.0-local
Rayo celestial de nivel avanzado y Red de relámpagos de nivel maestro. Se añaden dos libros y sus traducciones. La red comparte la selección de objetivos de Relámpago en cadena y usa los sonidos de inicio y fin del Rayo eléctrico. Se incorporan controles de coste y daño al GameTest.

## 0.8.0-local
Se añaden Arco eléctrico y Destello cegador, libros en dos idiomas y los eventos de sonido originales. Se recupera flash.ogg y se reutilizan los tres sonidos de arco. El verificador contrasta los identificadores de modelo y las traducciones de todos los libros.

## 0.9.0-local
Embestida, Parálisis, dos libros, el efecto de parálisis y recuperación selectiva de la IA. Se añade coverage_report.py con el recuento reproducible por escuela en COVERAGE.md. Se excluye la ranura vacía none.

## 0.10.0-local
Chispa perseguidora y Disco eléctrico, libros, sonidos de lanzamiento e impacto y guía de proyectiles en el servidor. Se añaden pruebas de caducidad, frenado, impacto lateral, penetración y obstáculos.

## 0.11.0-local
Aura estática con contraataque y Martillo del relámpago con caída, descargas y limpieza. Se recuperan el modelo 3D y la textura originales, el icono del aura y los eventos de sonido. Nuevo escenario GameTest de larga duración para el martillo.

## 0.12.0-local
Se incorporaron Sigilo eléctrico y Nube de tormenta, ambos libros en español e inglés, textura del sigilo, sonidos, daño periódico por objetivo y retirada manual del sigilo. Se añadió un ejemplo de datapack que limita las descargas secundarias y una prueba de servidor para las dos construcciones.

## 0.13.0-local
Añadidos siete hechizos con libros y textos en español e inglés. Electricidad llega a 22 identificadores. Se incorporaron tres entidades invocadas con ataques diferenciados, dos sigilos, clima global configurable, tormenta con descargas encadenadas y límite local de invocaciones. La batería alcanza ocho pruebas de servidor incluyendo la de Minecraft.

## 0.14.0-local
Se agregaron Invocar Blaze, Invocar gólem de nieve y Bola de nieve, sus libros y traducciones. Se incorporaron filtros de aliados, pruebas de serialización de entidades y un ejemplo de datapack para la duración del Blaze.

## 0.15.0-local

- El catálogo pasó de 65 a 188 identificadores originales. Se añadieron 123 definiciones y libros con lógica de servidor, además de 11 escenarios nuevos de GameTest.
- Incorporados invocaciones, maldiciones, áreas, proyectiles, control, herramientas temporales, construcciones, transporte y resurrección. Se añadieron seis bloques temporales, la piedra de transporte y su receta.
- Los informes de cobertura producen también SPELLS.md. Cada libro conserva su coste, escuela, nivel, carga y enfriamiento base. La fidelidad de cada efecto sigue en revisión.

## 0.16.0-local

- Inicio de fase 6 con tres tipos propios de invocación. Se conservan los 188 libros.
- Recuperados dos modelos articulados, dos texturas y la representación por partículas del espectro.
- Sustituidos el daño instantáneo del espectro y el vuelo de vex por un orbe de oscuridad y un fénix que sigue el suelo y canaliza fuego.
- Añadidos legend y shadow a GameTest y verificaciones de mallas, idiomas y texturas al control estático.

## 0.17.0-local

- Añadidos los tipos wizard y evil_wizard, dos huevos, varitas por especialidad y curación automática.
- Doce apariencias y dieciséis texturas de equipo originales. Se incorpora el sombrero articulado con la cabeza y la preparación de la varita.
- Comercio con libros y cristales, precios por nivel, diamante astral, descubrimiento y persistencia de las ofertas.
- Nuevos escenarios mages, magestate y shop.

## Magos en 0.18.0

Los magos neutrales y malvados conservan hasta cuatro hechizos en su varita. Se incorporan 10 proyectiles, 7 rayos y 9 efectos directos a la selección de combate. Se añade el control npc mediante datapack y cuatro escenarios de GameTest.

## 0.19.0 local

Se completan los registros de criaturas vivas y huevos de WizardryEntities. Se agregan el vestigio, polvo espectral, baba con pasajero, variantes de esbirros, talismán, pieles espirituales, enemigos naturales, botín del mago malvado, varitas y tomos en tienda, maná y rotura de obstáculos optativos. Ver ENTITIES.md.

## 0.20.0 local

La tienda de Aprendiz ofrece armadura básica y pergaminos de identificación. La de Avanzado incluye las nueve mejoras de varita. Se añadieron 42 objetos, traducciones, iconos, equipo visual y recarga de seda. Las varitas admiten hasta ocho ranuras y 3625 puntos de maná. Ver EQUIPMENT.md.

## 0.21.0-local

Los magos pasan de 26 a 43 ataques. Se añadieron nueve proyectiles, Arc, Chain Lightning, Lightning Web y cinco efectos de área. Se recuperó el reintento en el mismo turno al fallar un lanzamiento. Los proyectiles tienen una cola acotada por mago y admiten perforación, guiado, explosiones y fragmentación. Se añadieron seis escenarios de servidor y verificación del repertorio frente al inventario.
