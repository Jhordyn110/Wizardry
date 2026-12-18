# Equipo y comercio de 0.20.0

## Probar en un mundo local

Usa un mundo de prueba con comandos. Retira el JAR anterior y utiliza la misma versión en cliente y servidor. La tienda de un mago nuevo permite comprar libros, varitas, tomos, armadura básica, pergaminos de identificación y mejoras especiales. Las ofertas existentes se conservan. Cada tienda selecciona una muestra y no garantiza un objeto concreto.

Para comprobar una combinación sin depender del sorteo puedes usar los comandos siguientes.

```mcfunction
/give @s ebwizardry:apprentice_wand
/give @s ebwizardry:arcane_workbench
/give @s ebwizardry:storage_upgrade
/give @s ebwizardry:attunement_upgrade
/give @s ebwizardry:spell_book_blink
/give @s ebwizardry:identification_scroll
/give @s ebwizardry:wizard_hat_fire
/give @s ebwizardry:wizard_robe_fire
/give @s ebwizardry:wizard_leggings_fire
/give @s ebwizardry:wizard_boots_fire
/give @s ebwizardry:magic_crystal 8
```

1. Sostén un pergamino y coloca un libro desconocido en la otra mano. Usa el pergamino. Busca primero en la mano principal, luego en la secundaria y después en las nueve ranuras de acceso rápido. Identifica solo un libro por uso. No modifica el libro ni concede experiencia. Conserva el pergamino si no hay ningún candidato o si estás en creativo.
2. Coloca la mesa arcana. Con la varita en la mano principal y la mejora en la secundaria, usa la mesa. Cada aplicación válida consume una unidad, incluso en creativo. Si alcanzas el límite, la mejora permanece intacta. Con almacenamiento I la varita de Aprendiz pasa de 1000 a 1150 de capacidad y conserva su saldo.
3. Aplica sintonización. Fuera de la mesa, agáchate y usa la varita para seleccionar la nueva ranura vacía. Vincula un libro con la mesa igual que en las cinco ranuras iniciales.
4. Equipa las cuatro piezas de fuego. Bola de fuego pasa de 10 a 6 puntos de maná. Para restaurar la protección de una pieza descargada, sostenla en la mano principal y usa la mesa con un cristal en la secundaria. Cada cristal normal aporta hasta 100 puntos.

## Seda de mago

| Pieza | Defensa | Reserva |
|---|---:|---:|
| Sombrero | 2 | 165 |
| Túnica | 5 | 240 |
| Pantalones | 4 | 225 |
| Botas | 2 | 195 |

Hay ocho variantes de cada pieza, la neutral y las siete especializaciones. Cada pieza de la escuela del hechizo reduce en 10 % el coste base, incluso cuando ya no proporciona defensa. La reducción es aditiva y se trunca el total antes de dividir la canalización entre pulsos. La reserva absorbe el desgaste de la armadura. Al agotarse, el objeto permanece y pierde sus atributos defensivos hasta la recarga.

## Mejoras de varita

Cada mejora admite tres niveles. La suma de niveles se limita a 3, 5, 7 o 9 según el rango de la varita elemental. La varita neutral tiene tres puntos adicionales. Se conserva la mejora al cambiar de rango con un tomo.

| ID de objeto en ebwizardry | Efecto por nivel |
|---|---|
| storage_upgrade | 15 % más capacidad, sin crear maná |
| attunement_upgrade | Una ranura adicional, hasta ocho |
| condenser_upgrade | Un punto de maná cada 50 ticks en el inventario del jugador |
| siphon_upgrade | Cinco puntos por nivel más un sorteo de 0 a 4 por baja. Solo recarga una varita y excluye invocaciones vinculadas |
| melee_upgrade | Dos puntos de ataque adicionales si hay maná. Consume cuatro puntos por nivel al golpear |
| range_upgrade | 25 % más de alcance base |
| duration_upgrade | 25 % más de duración de efectos y vida de invocaciones temporales en las propiedades admitidas |
| cooldown_upgrade | 15 % menos de espera |
| blast_upgrade | 25 % más de radio en áreas y explosiones compatibles |

Los modificadores actúan sobre las propiedades del hechizo, sin cambiar sus definiciones JSON. No todos los comportamientos especiales usan las mismas propiedades. Las distancias enteras se redondean y persisten algunos límites de seguridad de las áreas. Las comprobaciones no cubren todas las combinaciones entre mejoras, hechizos, encantamientos y efectos. La seda usa geometría de armadura de Minecraft con las texturas de Wizardry. Siguen pendientes el modelo de sombrero propio y las variantes de sabio, mago de batalla y brujo.
