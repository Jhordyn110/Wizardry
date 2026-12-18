# Rendimiento pendiente de medición
No se midieron FPS, TPS, MSPT, memoria ni tráfico. La duración de GameTest no es una métrica de rendimiento.

Usar dos copias del mismo mundo con semilla fija, misma JVM y RAM, misma distancia de simulación y renderizado, mismo equipo y versiones. Comparar NeoForge solo y con el JAR. Tras 2 minutos de calentamiento registrar 5 minutos por escenario, tres repeticiones. Escenarios con 1, 5, 10 y 20 jugadores, 50 magos, 100 proyectiles y varias áreas. Para la referencia sin magia conservar posiciones, recorrido y número de participantes. Informar diferencias de carga de entidades. Capturar tiempos de frame, tick medio y percentil 95, TPS, heap y bytes por segundo. El objetivo de 20 TPS y menos de 50 ms por tick no se ha validado.

## Riesgos de 0.15.0

Medir especialmente Slow Time con varios lanzadores, las búsquedas de minerales y cultivos, campos superpuestos, enjambres, proyectiles y la eliminación de entidades temporales. El servidor de pruebas funcionales usa jugadores de prueba y no permite inferir el rendimiento objetivo. No hay mediciones comparativas nuevas.

## 0.17.0

Cada mago busca objetivos cercanos sin objetivo cada diez ticks, con el instante repartido por identificador. Los disparos tienen una vida limitada y se procesa uno por mago. La selección del catálogo de libros se hace al inicializar o ampliar las ofertas. Medir el coste de visibilidad y navegación en el escenario de 50 magos. Los escenarios funcionales actuales no establecen el rendimiento.

## Magos en 0.18.0

En la prueba de 50 magos registrar por separado los atacantes activos, rayos simultáneos y proyectiles. Repetir con los mismos equipos y posiciones guardados para aislar la variación del sorteo. Pendiente de medición.

## 0.19.0 local

No se midieron FPS, TPS, MSPT, tráfico ni memoria en esta versión. Para repetir el escenario de magos, registrar también naturalEnemySpawns, mageBreakObstacles y magesUseMana. Los GameTests de IA y las comprobaciones de pesos de bioma no miden tiempos ni frecuencias observadas.

## 0.20.0 local

Se acotó a 128 entradas la caché de modificaciones de hechizos. Los niveles de equipo se comprueban solo en pulsos de pago y los condensadores cada 50 ticks. Aún no hay mediciones comparativas de rendimiento.

## 0.21.0

Se limitaron la cola de proyectiles y el número de afectados por área. Falta medir el coste de visibilidad y búsqueda con 50 magos, 100 proyectiles y las cuatro cargas de jugadores. Sin mediciones nuevas de FPS, TPS, MSPT, memoria ni tráfico.
