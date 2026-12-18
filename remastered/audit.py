"""Ejecutar desde remastered con javalang 0.13.0."""
from pathlib import Path
import javalang as j, json
base=Path('../src')
assets=base/'main/resources/assets/ebwizardry'
index={}
living=json.loads(Path('living.json').read_text())
mage_textures=json.loads(Path('mage_textures.json').read_text())
rows=['# Paridad con 4.3.20','', 'Rutas relativas a src. El análisis estático no valida el juego.','','|Elemento|Origen|Estado|Prueba|','|---|---|---|---|']
def row(name,p):
    checks={
        'heal':'salud completa y recuperación de 4',
        'blink':'destino junto a cara de bloque',
        'fireball':'5 de daño, fuego, coste y enfriamiento',
        'magic_missile':'3 de daño, coste y enfriamiento',
        'frost_ray':'3 de daño, escarcha y cobros de 3 y 2',
        'flame_ray':'fuego, muro, coste y agotamiento',
        'lightning_bolt':'cielo abierto, techo, coste, enfriamiento, aliados y daño sin empuje',
        'lightning_web':'carga, daño 5/4/3, cobro 8 y 7, fallo de puntería y agotamiento',
        'arc':'fallo, alcance, muro, maná y primer objetivo válido',
        'blinding_flash':'área vacía, radio, duración, aliados y armaduras',
        'charge':'coste, velocidad, diez pasos, pared, daño y empuje',
        'paralysis':'carga, muro, duración, daño crítico y restauración de IA',
        'homing_spark':'guía lateral, aliado, daño, coste y caducidad de 50 pasos',
        'lightning_disc':'carga, dos impactos, aliado, muro y caducidad de 30 pasos',
        'static_aura':'coste, duración, contraataque único, distancia y exclusión de proyectiles',
        'lightning_sigil':'colocación, coste, impacto y salto',
        'invoke_weather':'lluvia y despeje, carga y coste',
        'thunderstorm':'techo, coste y encadenamiento',
        'summon_lightning_wraith':'invocación, coste, descarga y caducidad',
        'summon_storm_elemental':'invocación, coste, disco y caducidad',
        'fire_sigil':'impacto, coste y combustión',
        'frost_sigil':'impacto, coste, nivel y duración de escarcha',
        'summon_ice_wraith':'coste, carga, proyectil, escarcha y caducidad',
        'summon_blaze':'carga, vínculo, proyectil y caducidad',
        'summon_snow_golem':'coste, entidad vanilla y persistencia',
        'snowball':'coste, proyectil y daño a Blaze',
        'summon_zombie':'coste, cantidad, propietario, tipo y duración',
        'summon_skeleton':'coste, cantidad, propietario, tipo y duración',
        'summon_wither_skeleton':'coste, cantidad, propietario, tipo y duración',
        'summon_skeleton_legion':'coste, cantidad, propietario, tipo y duración',
        'spider_swarm':'coste, cantidad, propietario, tipo y duración',
        'silverfish_swarm':'coste, cantidad, propietario, tipo y duración',
        'vex_swarm':'coste, cantidad, propietario, tipo y duración',
        'summon_iron_golem':'coste, cantidad, propietario, tipo y duración',
        'summon_ice_giant':'army y legend, vínculo, recarga, tamaño y escarcha de 300 ticks',
        'poison':'GameTest de combate, maná y efecto',
        'wither':'GameTest de combate, maná y efecto',
        'freeze':'GameTest de combate, maná y efecto',
        'ignite':'GameTest de combate, maná y efecto',
        'whirlwind':'GameTest de combate, maná y efecto',
        'banish':'GameTest de combate, maná y efecto',
        'mind_trick':'GameTest de combate, maná y efecto',
        'containment':'GameTest de combate, maná y efecto',
        'arcane_jammer':'GameTest de combate, maná y efecto',
        'reversal':'GameTest de combate, maná y efecto',
        'plague_of_darkness':'GameTest de combate, maná y efecto',
        'forests_curse':'GameTest de combate, maná y efecto',
        'shockwave':'GameTest de combate, maná y efecto',
        'enrage':'GameTest de combate, maná y efecto',
        'intimidate':'GameTest de combate, maná y efecto',
        'invigorating_presence':'GameTest de combate, maná y efecto',
        'empowering_presence':'GameTest de combate, maná y efecto',
        'font_of_mana':'GameTest de combate, maná y efecto',
        'fireskin':'GameTest de combate, maná y efecto',
        'ice_shroud':'GameTest de combate, maná y efecto',
        'fire_breath':'impacto y maná',
        'guardian_beam':'impacto y maná',
        'iceball':'impacto y maná',
        'force_arrow':'impacto y maná',
        'levitation':'canalización, movimiento o protección y coste',
        'glide':'canalización, movimiento o protección y coste',
        'flight':'canalización, movimiento o protección y coste',
        'shield':'canalización, movimiento o protección y coste',
        'shadow_ward':'canalización, movimiento o protección y coste',
        'pocket_workbench':'uso, condiciones y maná',
        'pocket_furnace':'uso, condiciones y maná',
        'phase_step':'uso, condiciones y maná',
        'curse_of_soulbinding':'aplicación, coste y efectos',
        'curse_of_enfeeblement':'aplicación, coste y efectos',
        'curse_of_undeath':'aplicación, coste y efectos',
        'mark_sacrifice':'aplicación, coste y efectos',
        'transience':'aplicación, coste y efectos',
        'remove_curse':'aplicación, coste y efectos',
        'ring_of_fire':'GameTest de lanzamiento y construcción',
        'healing_aura':'GameTest de lanzamiento y construcción',
        'blizzard':'GameTest de lanzamiento y construcción',
        'radiant_totem':'GameTest de lanzamiento y construcción',
        'withering_totem':'GameTest de lanzamiento y construcción',
        'arrow_rain':'GameTest de lanzamiento y construcción',
        'hailstorm':'GameTest de lanzamiento y construcción',
        'combustion_rune':'GameTest de lanzamiento y construcción',
        'snare':'GameTest de lanzamiento y construcción',
        'forcefield':'GameTest de lanzamiento y construcción',
        'zombie_apocalypse':'GameTest de lanzamiento y construcción',
        'tornado':'GameTest de lanzamiento y construcción',
        'boulder':'GameTest de lanzamiento y construcción',
        'decay':'GameTest de lanzamiento y construcción',
        'fangs':'GameTest de lanzamiento y construcción',
        'celestial_smite':'GameTest de lanzamiento y construcción',
        'detonate':'GameTest de lanzamiento y construcción',
        'light':'terrain, activación o restricción por regla de mundo',
        'conjure_block':'terrain, activación o restricción por regla de mundo',
        'spectral_pathway':'terrain, activación o restricción por regla de mundo',
        'cobwebs':'terrain, activación o restricción por regla de mundo',
        'forest_of_thorns':'terrain, activación o restricción por regla de mundo',
        'frost_barrier':'terrain, activación o restricción por regla de mundo',
        'wall_of_frost':'terrain, activación o restricción por regla de mundo',
        'permafrost':'terrain, activación o restricción por regla de mundo',
        'arcane_lock':'terrain, activación o restricción por regla de mundo',
        'mine':'terrain, activación o restricción por regla de mundo',
        'telekinesis':'terrain, activación o restricción por regla de mundo',
        'growth_aura':'terrain, activación o restricción por regla de mundo',
        'divination':'terrain, activación o restricción por regla de mundo',
        'vanishing_box':'terrain, activación o restricción por regla de mundo',
        'speed_time':'terrain, activación o restricción por regla de mundo',
        'dragon_fireball':'GameTest cataclysm, lanzamiento y efecto inicial',
        'wither_skull':'GameTest cataclysm, lanzamiento y efecto inicial',
        'shulker_bullet':'GameTest cataclysm, lanzamiento y efecto inicial',
        'greater_fireball':'GameTest cataclysm, lanzamiento y efecto inicial',
        'earthquake':'GameTest cataclysm, lanzamiento y efecto inicial',
        'firestorm':'GameTest cataclysm, lanzamiento y efecto inicial',
        'ice_age':'GameTest cataclysm, lanzamiento y efecto inicial',
        'ice_spikes':'GameTest cataclysm, lanzamiento y efecto inicial',
        'disintegration':'GameTest cataclysm, lanzamiento y efecto inicial',
        'meteor':'GameTest cataclysm, lanzamiento y efecto inicial',
        'black_hole':'GameTest cataclysm, creación del campo',
        'conjure_armour':'GameTest gear, equipo temporal e imbuición',
        'conjure_bow':'GameTest gear, equipo temporal e imbuición',
        'conjure_sword':'GameTest gear, equipo temporal e imbuición',
        'conjure_pickaxe':'GameTest gear, equipo temporal e imbuición',
        'frost_axe':'GameTest gear, equipo temporal e imbuición',
        'flaming_axe':'GameTest gear, equipo temporal e imbuición',
        'flamecatcher':'GameTest gear, equipo temporal e imbuición',
        'imbue_weapon':'GameTest gear, equipo temporal e imbuición',
        'freezing_weapon':'GameTest gear, equipo temporal e imbuición',
        'flaming_weapon':'GameTest gear, equipo temporal e imbuición',
        'summon_phoenix':'spirits y legend, recarga, vuelo, aliado, daño, fuego y caducidad',
        'summon_shadow_wraith':'spirits y shadow, recarga, inmunidad y proyectil',
        'summon_spirit_wolf':'GameTest spirits, invocación y vínculo',
        'summon_spirit_horse':'GameTest spirits, invocación y vínculo',
        'metamorphosis':'GameTest spirits, transformación y señuelo',
        'decoy':'GameTest spirits, transformación y señuelo',
        'bubble':'GameTest control, estados y objetivos',
        'entrapment':'GameTest control, estados y objetivos',
        'slime':'GameTest control, estados y objetivos',
        'ice_statue':'GameTest control, estados y objetivos',
        'petrify':'GameTest control, estados y objetivos',
        'possession':'GameTest control, estados y objetivos',
        'mind_control':'GameTest control, estados y objetivos',
        'muffle':'GameTest control, estados y objetivos',
        'mirage':'GameTest control, estados y objetivos',
        'frost_step':'GameTest control, estados y objetivos',
        'slow_time':'GameTest control, estados y objetivos',
        'sixth_sense':'GameTest control, estados y objetivos',
        'grapple':'GameTest routes, movimiento, destino y restricciones',
        'greater_telekinesis':'GameTest routes, movimiento, destino y restricciones',
        'transportation':'GameTest routes, movimiento, destino y restricciones',
        'clairvoyance':'GameTest routes, movimiento, destino y restricciones',
        'resurrection':'revival, muerte, espera, maná, salud y posición del aliado',
        'stormcloud':'carga, daño periódico y caducidad',
        'lightning_hammer':'carga, cielo, caída, daño directo, límite, descargas y caducidad',
        'chain_lightning':'carga, muro, maná, 10/8/6 de daño, límites por rama y aliados',
        'lightning_pulse':'suelo, radio, empuje, objetivo vertical, maná y aliados',
        'lightning_ray':'daño, muro, coste y agotamiento',
        'life_drain':'daño, curación de 0,7, muro y agotamiento',
        'ray_of_purification':'carga, ceguera, daño doble a zombi y enfriamiento al soltar',
        'apprentice_wand':'maná inicial, copia y lanzamiento',
        'arcane_workbench':'recarga con límite',
        'magic_crystal':'consumo al recargar'
    }
    for spell in 'agility darkvision fire_resistance water_breathing invisibility font_of_vitality ward greater_ward oakflesh ironflesh diamondflesh'.split():
        checks[spell]='vinculación, carga, coste, efecto, duración y guardado'
    for projectile in 'ice_shard ice_lance dart darkness_orb firebolt lightning_arrow thunderbolt'.split():
        checks[projectile]='impacto, maná, enfriamiento y objetivo posterior' 
    for area in 'firebomb spark_bomb poison_bomb smoke_bomb force_orb ice_charge'.split():
        checks[area]='impacto directo, daño de área, exclusión del lanzador y límite de alcance'
    for utility in 'leap evade cure_effects replenish_hunger satiety greater_heal group_heal heal_ally'.split():
        checks[utility]='condición inválida sin coste, lanzamiento, resultado y enfriamiento'
    if name.endswith('_wand') and (Path('src/main/resources/assets/ebwizardry/items')/(name+'.json')).exists():
        checks.setdefault(name,'nivel y afinidad' if name.count('_')==2 else 'nivel y vinculación')
    checks.update(spell_book='188 libros y 4 niveles',arcane_tome='3 mejoras y excedente')
    status='Pendiente'
    test='Sin prueba'
    if name in checks and (p.name in ('Spells.java','WizardryBlocks.java') or (p.name=='WizardryItems.java' and (name.endswith('_wand') or name in ('spell_book','magic_crystal','arcane_tome'))) or p.parent==assets/'spells' or (name=='arcane_workbench' and p.parent==assets/'recipes')):
        status='Parcial'
        test='GameTest · '+checks[name].removeprefix('GameTest ') if p.parent.name!='recipes' else 'Solo carga'
    if p.parent==assets/'recipes' and (Path('src/main/resources/data/ebwizardry/recipe')/p.name).exists():
        status,test='Parcial','Carga de datos'
    if p.name=='WizardryItems.java' and name in 'spectral_sword spectral_pickaxe spectral_bow spectral_helmet spectral_chestplate spectral_leggings spectral_boots flaming_axe frost_axe flamecatcher'.split():
        status,test='Parcial','GameTest gear · ver TESTS.md'
    if name=='transportation_stone' and p.name in ('WizardryBlocks.java','WizardryItems.java'):
        status,test='Parcial','GameTest routes · círculo de ocho bloques'
    if p.name=='WizardryBlocks.java' and name in ('crystal_block','crystal_ore'):
        status,test='Parcial','Carga de datos, sin prueba de extracción'
    if p.name in ('WizardData.java','ItemWand.java','ItemSpellBook.java','WorldGenCrystalOre.java'):
        status,test='Parcial','Ver TESTS.md'
    if p.stem in ('EntityBlazeMinion','SummonSnowGolem','EntityLightningWraith','EntityStormElemental','EntityIceWraith','EntityFireSigil','EntityFrostSigil','EntityLightningSigil','EntityStormcloud','Thunderstorm','InvokeWeather','SpellMinion'):
        status,test='Parcial','GameTest de comportamiento · ver TESTS.md'
    if p.stem in ('EntityIceLance','EntityLightningDisc','EntitySpark','EntityFirebomb','EntityPoisonBomb','EntitySmokeBomb','EntitySparkBomb','EntityIceCharge','EntityForceOrb'):
        status,test='Parcial','Proyectil simulado en servidor · magepierce, mageguide o magearea según el tipo'
    if p.stem in ('ChainLightning','Arc','LightningWeb','ForestsCurse','BlindingFlash','Intimidate','Shockwave','PlagueOfDarkness'):
        status,test='Parcial','Ataque de mago · magechain, mageeffects o magecrowd según el tipo'
    if p.stem in ('EntityWizard','EntityEvilWizard','EntityAIAttackSpell'):
        status,test='Parcial','GameTest mages, magestate, shop, repertoire, magebeam, interrupt, mageeffects, magearea, magepierce, mageguide, magecrowd, magechain y mageretry'
    if p.stem in {entry['original'] for entry in living['types'].values()}:
        status,test='Parcial','Registro y pruebas por grupo en ENTITIES.md y TESTS.md'
    if p.stem in ('ISummonedCreature','EntitySummonedCreature','ISpellCaster','IIntelligentSpellCaster'):
        status,test='Parcial','Composición mediante Bond, Army, MageSpells y control del servidor'
    if p.stem=='EntityAIBreakObstacle':
        status,test='Parcial','GameTest obstacle, opción desactivada por defecto'
    if p.stem=='EntityAISelectSpell':
        status,test='Reimplementada','La clase de origen devuelve false. Ver MageSpells y repertoire'
    if p.stem in ('ModelRemnant','RenderRemnant','RenderSpiritHorse','RenderSpiritWolf','RenderSpectralGolem'):
        status,test='Parcial','Renderer de cliente sin validación visual en partida'
    if p.stem in ('WizardSpell','EvilWizardSpellBooksEnabled') or p==assets/'loot_tables/entities/evil_wizard.json':
        status,test='Parcial','GameTest mageloot y verificación de la tabla'
    if p.parent==assets/'loot_tables/entities/remnant':
        status,test='Parcial','Una tabla moderna con siete variantes, GameTest remnant'
    if p.name=='WizardryItems.java' and name in ('charm_minion_variants','spectral_dust'):
        status,test='Parcial','GameTest variants y remnant'
    if p.is_relative_to(assets/'textures') and str(p.relative_to(assets/'textures')) in living['hashes']:
        status,test='Parcial','Integridad SHA-256 con verify_content.py'
    if p.stem in ('RenderWizard','RenderEvilWizard','ModelWizard','ModelWizardArmour'):
        status,test='Parcial','Capas del cliente, falta revisión gráfica'
    if p.stem=='ItemWizardArmour' or (p.name=='WizardryItems.java' and name.startswith(('wizard_hat','wizard_robe','wizard_leggings','wizard_boots'))):
        status,test='Parcial','GameTest outfit · seda, protección, recarga y coste elemental'
    if p.stem=='ItemIdentificationScroll' or (p.name=='WizardryItems.java' and name=='identification_scroll'):
        status,test='Parcial','GameTest identify · descubrimiento de libros'
    if p.stem in ('ItemWandUpgrade','WandHelper') or (p.name=='WizardryItems.java' and name in 'storage_upgrade siphon_upgrade condenser_upgrade range_upgrade duration_upgrade cooldown_upgrade blast_upgrade attunement_upgrade melee_upgrade'.split()):
        status,test='Parcial','GameTest upgrade y enchanted · ver EQUIPMENT.md'
    if p.parent==assets/'textures/items' and p.stem.startswith(('upgrade_','wizard_hat','wizard_robe','wizard_leggings','wizard_boots','identification_scroll')):
        status,test='Parcial','Integridad del icono original con verify_content.py'
    if p.name=='WizardryItems.java' and name=='astral_diamond':
        status,test='Parcial','Registro y uso en precios de nivel maestro'
    if p.is_relative_to(assets/'textures') and str(p.relative_to(assets/'textures')) in mage_textures:
        status,test='Parcial','SHA-256 del PNG original'
    if p.stem in ('EntityPhoenix' ,'EntityShadowWraith','EntityIceGiant'):
        status,test='Parcial','GameTest legend o shadow, consultar TESTS.md'
    if p.stem in ('ModelPhoenix','ModelIceGiant','RenderIceGiant','RenderPhoenix'):
        status,test='Parcial','Modelos trasladados, falta revisión visual en partida'
    if p.parent==assets/'textures/entity' and p.stem in ('phoenix','ice_giant','ice_wraith','lightning_wraith','fire_sigil','frost_sigil','lightning_sigil'):
        status,test='Parcial','PNG cotejado, pendiente revisión en partida'
    rows.append(f'|{name}|{p.relative_to(base)}|{status}|{test}|')
for p in sorted(base.rglob('*.java')):
    try: tree=j.parse.parse(p.read_text().replace('[]::new','::new'))
    except j.parser.JavaSyntaxError as e: raise ValueError(p) from e
    types=[n.name for _,n in tree.filter(j.tree.TypeDeclaration)]
    fields=[d.name for _,f in tree.filter(j.tree.FieldDeclaration) if 'static' in f.modifiers for d in f.declarators]
    index[str(p.relative_to(base))]=dict(types=types,imports=[i.path for i in tree.imports],fields=fields,methods=[n.name for _,n in tree.filter(j.tree.MethodDeclaration)])
    for name in types: row(name,p)
    if p.parent.name=='registry':
        for name in fields: row(name,p)
spells={}
for p in sorted(assets.rglob('*')):
    if p.is_file():
        row(p.stem,p)
        if p.parent==assets/'spells': spells[p.stem]=json.loads(p.read_text())
for name,data in [('java',index),('spells',spells)]:
    Path(name+'.json').write_text(json.dumps(data,indent=2)+'\n')
Path('FEATURE_PARITY.md').write_text('\n'.join(rows)+'\n')
print(len(index),len(spells),sum(len(a['types']) for a in index.values()))
