package wizardry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/** Register an item with a matching world-registry spell definition. */
public final class SpellBook extends Item {
    final String spell;

    public SpellBook(Properties properties, Identifier id) {
        super(properties.stacksTo(1));
        spell = id.getNamespace().equals("ebwizardry") ? id.getPath() : id.toString();
    }
}
