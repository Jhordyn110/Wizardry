# Repertorio de magos de 0.21.0

Cada mago recibe hasta cuatro hechizos de esta lista. Las probabilidades por nivel se aplican antes de resolver los casos sin candidatos. La columna de enfriamiento incluye los 30 ticks de espera de la IA. En los rayos el plazo empieza al terminar la canalización.

## Proyectiles

| Hechizo | Identificador | Nivel | Alcance en bloques | Enfriamiento en ticks |
|---|---|---|---:|---:|
| Misil mágico | `magic_missile` | Novato | 14 | 35 |
| Disparo de Fuego | `firebolt` | Aprendiz | 14 | 40 |
| Bola de fuego | `fireball` | Aprendiz | 14 | 45 |
| Bola de hielo | `iceball` | Aprendiz | 14 | 45 |
| Fragmento de Hielo | `ice_shard` | Aprendiz | 14 | 40 |
| Dardo | `dart` | Novato | 14 | 40 |
| Flecha de Rayo | `lightning_arrow` | Aprendiz | 14 | 50 |
| Rayo | `thunderbolt` | Novato | 12 | 45 |
| Orbe de la Oscuridad | `darkness_orb` | Avanzado | 14 | 50 |
| Flecha de Fuerza | `force_arrow` | Aprendiz | 14 | 50 |
| Lanza de Hielo | `ice_lance` | Avanzado | 14 | 50 |
| Chispa perseguidora | `homing_spark` | Aprendiz | 14 | 50 |
| Disco eléctrico | `lightning_disc` | Avanzado | 14 | 90 |
| Bomba de Fuego | `firebomb` | Aprendiz | 10 | 55 |
| Bomba de Humo | `smoke_bomb` | Novato | 10 | 50 |
| Bomba de Veneno | `poison_bomb` | Aprendiz | 10 | 55 |
| Bomba de Chispa | `spark_bomb` | Aprendiz | 10 | 55 |
| Carga de Hielo | `ice_charge` | Avanzado | 14 | 60 |
| Orbe de Fuerza | `force_orb` | Avanzado | 10 | 50 |

## Rayos canalizados

| Hechizo | Identificador | Nivel | Alcance en bloques | Enfriamiento en ticks |
|---|---|---|---:|---:|
| Rayo de fuego | `flame_ray` | Aprendiz | 10 | 30 |
| Rayo de escarcha | `frost_ray` | Aprendiz | 10 | 30 |
| Rayo eléctrico | `lightning_ray` | Aprendiz | 10 | 30 |
| Drenaje vital | `life_drain` | Aprendiz | 10 | 30 |
| Rayo de guardián | `guardian_beam` | Avanzado | 12 | 80 |
| Rayo de purificación | `ray_of_purification` | Avanzado | 10 | 70 |
| Aliento de fuego | `fire_breath` | Maestro | 10 | 100 |
| Red de relámpagos | `lightning_web` | Maestro | 10 | 100 |

## Efectos directos

| Hechizo | Identificador | Nivel | Alcance en bloques | Enfriamiento en ticks |
|---|---|---|---:|---:|
| Veneno | `poison` | Aprendiz | 10 | 50 |
| Marchitar | `wither` | Aprendiz | 10 | 50 |
| Encender | `ignite` | Novato | 10 | 40 |
| Congelar | `freeze` | Novato | 10 | 40 |
| Remolino de Viento | `whirlwind` | Aprendiz | 10 | 45 |
| Parálisis | `paralysis` | Avanzado | 10 | 90 |
| Truco Mental | `mind_trick` | Novato | 8 | 70 |
| Perturbador Arcano | `arcane_jammer` | Avanzado | 10 | 80 |
| Contención | `containment` | Avanzado | 10 | 90 |
| Arco eléctrico | `arc` | Novato | 8 | 45 |
| Relámpago en cadena | `chain_lightning` | Avanzado | 10 | 80 |

## Efectos de área

| Hechizo | Identificador | Nivel | Alcance en bloques | Enfriamiento en ticks |
|---|---|---|---:|---:|
| Destello cegador | `blinding_flash` | Aprendiz | 5 | 90 |
| Maldicion del Bosque | `forests_curse` | Maestro | 5 | 230 |
| Plaga de la Oscuridad | `plague_of_darkness` | Maestro | 5 | 230 |
| Onda de Choque | `shockwave` | Maestro | 5 | 180 |
| Intimidar | `intimidate` | Aprendiz | 8 | 130 |


## Comparación con EntityAIAttackSpell de 4.3.20

EntityWizard y EntityEvilWizard construyen la tarea con velocidad 0,5, alcance 14, espera base de 30 ticks y canalización de hasta 50 ticks. Mage y MageRay usan esos parámetros. El original retira cada intento fallido de una copia de la lista y vuelve a sortear. Aquí se descartan antes los hechizos sin alcance, maná o utilidad y se sortean los demás sin repetir un fallo. Por ejemplo, si un gólem aliado intercepta un rayo, el mago puede usar un destello contra el enemigo visible detrás del gólem en el mismo turno.

Queda una diferencia de movimiento. La tarea de 1.12.2 detiene la navegación tras 20 ticks de visión continua dentro del alcance. En esta versión el mago se detiene al preparar el ataque o canalizar y busca un objetivo cada diez ticks cuando carece de uno. El radio de las áreas de la tabla se mide desde el lanzador. El alcance de las descargas indica el primer objetivo.
