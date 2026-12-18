"""Check modern definitions against the archived source inventory. Run from remastered."""
from pathlib import Path
import json

def read(p):
    return json.loads(p.read_text(encoding='utf-8'))

data=Path('src/main/resources/data/ebwizardry')
assets=Path('src/main/resources/assets/ebwizardry')
inventory=read(Path('spells.json'))
definitions=list((data/'ebwizardry/spell').glob('*.json'))
assert len(definitions)==188
for file in definitions:
    original=inventory[file.stem]
    modern=read(file)
    for key in ('cost','cooldown','chargeup','element'):
        assert modern[key]==original[key], (file,key)
    assert modern['tier']==['novice','apprentice','advanced','master'].index(original['tier'])
    properties=original['base_properties']
    for key,value in modern.get('parameters',{}).items(): assert properties[key]==value
    for key,value in modern.get('utility',{}).items(): assert properties[key]==value
    book='spell_book_'+file.stem
    model=read(assets/'items'/(book+'.json'))['model']['model']
    assert model=='ebwizardry:item/'+book,model
    assert (assets/'models/item'/(book+'.json')).is_file()
    for lang in ('en_us','es_es'):
        translations=read(assets/'lang'/(lang+'.json'))
        assert translations['item.ebwizardry.'+book] and translations['spell.ebwizardry.'+file.stem]
    if file.stem in ('chain_lightning','lightning_web'):
        assert modern['damage']==properties['primary_damage']
        assert modern['chain']=={k:v for k,v in properties.items() if k not in ('primary_damage','range')}
    if file.stem in ('lightning_sigil','stormcloud'):
        assert modern['range']==properties['range']
        assert modern['damage']==properties.get('direct_damage',properties.get('damage'))
        assert modern.get('effect_duration')==properties.get('duration')
        assert modern['utility']=={k:v for k,v in properties.items() if k not in ('range','duration','direct_damage','damage')}
    if file.stem=='invoke_weather': assert modern['thunderstorm_chance']==properties['thunderstorm_chance']
    if file.stem=='thunderstorm':
        assert dict(**modern['chain'],**modern['utility'],lightning_bolts=modern['lightning_bolts'])==properties
    if file.stem.startswith('summon_') or file.stem.endswith('_swarm'):
        assert all(modern[k]==v for k,v in properties.items())
    if file.stem in ('fire_sigil','frost_sigil'):
        assert modern.get('effect_strength')==properties.get('effect_strength')
        assert (assets/'textures/item'/(file.stem+'.png')).is_file()
    if file.stem=='lightning_hammer':
        assert modern['damage']==properties['direct_damage'] and modern['effect_duration']==properties['duration']
        assert modern['utility']=={k:v for k,v in properties.items() if k not in ('range','duration','direct_damage')}
    if 'projectile' in modern:
        flight=modern['projectile']
        expected={'iceball':'ebwizardry:frost','dart':'minecraft:weakness','ice_lance':'ebwizardry:frost','ice_shard':'ebwizardry:frost','darkness_orb':'minecraft:wither'}
        assert expected.get(file.stem)==flight.get('impact')
        assert flight.get('strength')==properties.get('effect_strength',properties.get('direct_effect_strength'))
        assert flight.get('knockback_strength')==properties.get('knockback_strength')
        assert flight.get('gravity',False)==('burst' in flight or file.stem in ('ice_shard','dart','ice_lance'))
        assert (flight.get('max_hits',1)>1)==(file.stem in ('ice_lance','lightning_disc'))
        assert flight.get('seeking_strength')==properties.get('seeking_strength')
        assert flight.get('disc',False)==(file.stem=='lightning_disc')
        if file.stem in ('homing_spark','lightning_disc'):
            assert flight['lifetime']==(50 if file.stem=='homing_spark' else 30)
        if 'burst' in flight:
            burst=flight['burst']
            assert burst['radius']==properties.get('blast_radius',properties.get('effect_radius'))
            for key,old in [('damage','splash_damage'),('max_targets','secondary_max_targets'),('shards','ice_shards'),('duration','splash_effect_duration'),('strength','splash_effect_strength')]:
                if old in properties:
                    assert burst[key]==properties[old]
            if 'direct_damage' in properties:
                assert modern['damage']==properties['direct_damage']
            if 'direct_effect_duration' in properties:
                assert modern['effect_duration']==properties['direct_effect_duration']
    for effect in modern.get('effects',[]):
        key=effect['effect'].split(':')[1]
        assert properties[key+'_duration']==effect['ticks']
        assert properties[key+'_strength']==effect['amplifier']
    for k in ('damage','health','range','burn_duration','effect_duration','heal_factor','undead_damage_multiplier'):
        if k in properties:
            assert properties[k]==modern.get(k,modern.get('parameters',{}).get(k))
for crystal in read(data/'tags/item/crystals.json')['values']:
    element=crystal.split(':')[1].removesuffix('_crystal')
    suffix='' if element=='magic' else '_'+element
    compress=read(data/f'recipe/crystal_block{suffix}.json')
    revert=read(data/f'recipe/crystal_block_to_crystals{suffix}.json')
    assert compress['key']=={'z':crystal} and compress['pattern']==['zzz']*3
    assert revert['ingredients']==[compress['result']['id']]
    assert revert['result']==dict(id=crystal,count=9)
assert len(read(data/'tags/item/crystals.json')['values'])==8
assert read(assets/'lang/en_us.json').keys()==read(assets/'lang/es_es.json').keys()
for model in (assets/'models').rglob('*.json'):
    for tex in read(model).get('textures',{}).values():
        if tex.startswith('ebwizardry:'):
            assert (assets/'textures'/(tex.split(':')[1]+'.png')).is_file(),tex
print('OK: 188 definitions, 8 recipe pairs, EN/ES keys and model textures')
for event,definition in read(assets/'sounds.json').items():
    for sound in definition['sounds']:
        assert (assets/'sounds'/(sound.split(':')[1]+'.ogg')).read_bytes()[:4]==b'OggS',event
for name in ('flame_ray','frost_ray','lightning_ray','life_drain','ray_of_purification','lightning_web'):
    for phase in ('start','end'):
        assert f'spell.{name}.{phase}' in read(assets/'sounds.json')
print("OK: sound files and channel events")
hammer=read(assets/'models/item/lightning_hammer.json')
assert len(hammer['elements'])==6
assert set(hammer['textures'].values())=={'ebwizardry:item/lightning_hammer'}
assert read(assets/'items/lightning_hammer.json')['model']['model']=='ebwizardry:item/lightning_hammer'
print("OK: hammer geometry and item atlas path")

sigil=read(assets/'models/item/lightning_sigil.json')
assert sigil['textures']['0']=='ebwizardry:item/lightning_sigil'
assert sigil['textures']['particle']==sigil['textures']['0']
assert (assets/'textures/item/lightning_sigil.png').read_bytes()[:8]==b'\x89PNG\r\n\x1a\n'
assert read(assets/'items/lightning_sigil.json')['model']['model']=='ebwizardry:item/lightning_sigil'
base=read(data/'ebwizardry/spell/lightning_sigil.json')
base['utility']['secondary_max_targets']=2
assert read(Path('examples/sigilo/data/ebwizardry/ebwizardry/spell/lightning_sigil.json'))==base
print('OK: sigil texture, model and sample datapack override')

for entity in ('lightning_wraith','ice_wraith','storm_elemental'):
    for locale in ('en_us','es_es'):
        assert read(assets/'lang'/(locale+'.json'))['entity.ebwizardry.'+entity]
    if entity.endswith('wraith'):
        assert (assets/'textures/entity'/(entity+'.png')).read_bytes().startswith(b'\x89PNG')
for name in ('fire_sigil','frost_sigil','lightning_sigil'):
    assert read(assets/'models/item'/(name+'.json'))['textures']['particle']=='ebwizardry:item/'+name
    assert read(assets/'items'/(name+'.json'))['model']['model']=='ebwizardry:item/'+name
assert (data/'structure/weather_range.nbt').exists()
print('OK: summon names and textures, sigil models and weather fixture')

blaze=read(data/'ebwizardry/spell/summon_blaze.json')
assert blaze['minion_lifetime']==600
blaze['minion_lifetime']=300
assert read(Path('examples/blaze/data/ebwizardry/ebwizardry/spell/summon_blaze.json'))==blaze
snow=read(data/'ebwizardry/spell/summon_snow_golem.json')
assert 'minion_lifetime' not in snow and 'minion_count' not in snow
for locale in ('en_us','es_es'):
    assert read(assets/'lang'/(locale+'.json'))['entity.ebwizardry.blaze_minion']
print('OK: blaze datapack, entity keys and snow golem lifetime')

# Model textures from the archived 4.3.20 tree, also verifiable from the isolated source ZIP.
import hashlib
layers=Path('src/main/java/wizardry/SummonLayers.java').read_text()
for creature,parts,digest in [
    ('phoenix',9,'d41eca9d005e0cc749cb40ccb1a28b104e488e1e1899bbdaad0826821b9b15c5'),
    ('ice_giant',22,'9ca1aff4278f141275f77fccfe945718730fdb2e146c0daca1c5e9afde70df39')
]:
    model=layers.split(f'LayerDefinition {creature}()')[1].split('return LayerDefinition.create')[0]
    assert model.count('.addOrReplaceChild(')==parts,creature
    assert hashlib.sha256((assets/'textures/entity'/(creature+'.png')).read_bytes()).hexdigest()==digest
for loc in ['en_us','es_es']:
    language=read(assets/'lang'/(loc+'.json'))
    for entity in ['phoenix','ice_giant','shadow_wraith']:
        assert language['entity.ebwizardry.'+entity]
print('OK: phoenix and ice giant part counts and texture hashes, all three summon names')

skins=read(Path('mage_textures.json'))
assert len(skins)==28
for file,digest in skins.items():
    assert hashlib.sha256((assets/'textures'/file).read_bytes()).hexdigest()==digest,file
for kind in ('wizard','evil_wizard'):
    assert (assets/'items'/(kind+'_spawn_egg.json')).is_file()
    for loc in ('en_us','es_es'):
        lang=read(assets/'lang'/(loc+'.json'))
        assert lang['entity.ebwizardry.'+kind] and lang['item.ebwizardry.'+kind+'_spawn_egg']
        assert lang['item.ebwizardry.astral_diamond']
print('OK: 12 original mage skins, 16 armour textures and both spawn eggs')

# The NPC override must leave the player version intact.
base=Path('data/ebwizardry/ebwizardry/spell/fireball.json')
npc=read(Path('examples/magos')/base)
assert npc.pop('npc') is False and npc==read(Path('src/main/resources')/base)
import re
pool=re.findall(r'\x60([a-z_]+)\x60',Path('MAGES.md').read_text(encoding='utf-8'))
assert len(pool)==len(set(pool))==43
mage_code=Path('src/main/java/wizardry/MageSpells.java').read_text(encoding='utf-8')
groups={}
for key in ('PROJECTILES','RAYS','DIRECT','AREAS'):
    body=mage_code.split(key+'=List.of(')[1].split(');')[0].replace('BASIC','"magic_missile"')
    groups[key]=re.findall('"([a-z_]+)"',body)
assert pool==sum(groups.values(),[])
assert set(groups['PROJECTILES'])=={f.stem for f in definitions
    if inventory[f.stem]['enabled']['npcs'] and 'projectile' in read(f)}
for name in pool:
    assert inventory[name]['enabled']['npcs'] and (data/'ebwizardry/spell'/(name+'.json')).is_file()
print('OK: 43 NPC spells enabled in the original catalogue and player-safe example override')

living=read(Path('living.json'))
assert len(living['types'])==23
java=Path('src/main/java/wizardry')
registry='\n'.join((java/(name+'.java')).read_text() for name in ['Minions','Mage','Summons','Remnant'])
ids=re.findall(r'(?:(?<!Study\.)TYPES\.register|=type)\("([a-z_]+)"',registry)
assert sorted(ids)==sorted(living['types']),ids
for lang in ['es_es','en_us']:
    strings=read(assets/'lang'/(lang+'.json'))
    for kind,entry in living['types'].items():
        assert strings['entity.ebwizardry.'+kind]
        if entry['egg']:
            assert strings['item.ebwizardry.'+kind+'_spawn_egg']
            assert read(assets/'items'/(kind+'_spawn_egg.json'))['model']['model']
for path,digest in living['hashes'].items():
    assert hashlib.sha256((assets/'textures'/path.replace('items/','item/')).read_bytes()).hexdigest()==digest,path
common,rare=read(data/'loot_table/entities/evil_wizard.json')['pools']
assert common['entries'][0]['modifier'][0]['count']=={'type':'minecraft:uniform','min':3,'max':5}
chance=rare['condition']['terms'][1]
assert chance['unenchanted_chance']==.05 and chance['enchanted_chance']['base']==.06
assert chance['enchanted_chance']['per_level_above_first']==.01
print('OK: 23 living entity IDs, 12 spawn eggs, 12 original textures and evil wizard loot bounds')

outfit=read(Path('outfit_textures.json'))
assert len(outfit)==58
for file,digest in outfit.items():
    assert hashlib.sha256((assets/file).read_bytes()).hexdigest()==digest,file
    if file.startswith('textures/item/'):
        name=Path(file).stem
        for locale in ('es_es','en_us'):
            assert read(assets/'lang'/(locale+'.json'))['item.ebwizardry.'+name]
        assert read(assets/'items'/(name+'.json'))['model']['model']=='ebwizardry:item/'+name
        assert read(assets/'models/item'/(name+'.json'))['textures']['layer0']=='ebwizardry:item/'+name
for suffix in ['','_fire','_ice','_lightning','_necromancy','_earth','_sorcery','_healing']:
    name='wizard_armour'+suffix
    layers=read(assets/'equipment'/(name+'.json'))['layers']
    for layer in ['humanoid','humanoid_leggings']:
        assert layers[layer][0]['texture']=='ebwizardry:'+name
        assert 'textures/entity/equipment/'+layer+'/'+name+'.png' in outfit
print('OK: 32 pieces, 16 equipment layers, 9 upgrades and the identification scroll')
