"""Regenerate the inventory report using the archived JSON and the current datapack."""
import json
from pathlib import Path
from collections import Counter

inventory=json.loads(Path('spells.json').read_text())
inventory.pop('none')
modern={p.stem for p in Path('src/main/resources/data/ebwizardry/ebwizardry/spell').glob('*.json')}
unknown=modern-inventory.keys()
if unknown:
    raise ValueError(sorted(unknown))
names={'magic':'Magia','fire':'Fuego','ice':'Hielo','lightning':'Electricidad','necromancy':'Nigromancia',
       'earth':'Tierra','sorcery':'Hechicería','healing':'Curación'}
all_counts=Counter(s['element'] for s in inventory.values())
counts=Counter(inventory[k]['element'] for k in modern)
pending=sorted(inventory.keys()-modern)
lines=['# Cobertura de hechizos','',
       'Se cuenta cada identificador con definición incluida. Se excluye none, la ranura vacía. La presencia en el catálogo no garantiza paridad de comportamiento. El porcentaje mide únicamente la cobertura de hechizos.','',
       '| Escuela | Incluidos | Originales | Pendientes |','|---|---:|---:|---:|']
for key,total in sorted(all_counts.items()):
    lines.append(f'| {names.get(key,key)} | {counts[key]} | {total} | {total-counts[key]} |')
lines.append(f'| **Total** | **{len(modern)}** | **{len(inventory)}** | **{len(pending)}** |')
lines+=['',f'Cobertura del catálogo de {100*len(modern)/len(inventory):.1f} %.'.replace('.',',',1),'','## Pendientes por escuela']
for key in sorted(all_counts):
    lines+=['','### '+names.get(key,key),'',', '.join(f'`{x}`' for x in pending if inventory[x]['element']==key) or 'Ninguno']
Path('COVERAGE.md').write_text('\n'.join(lines)+'\n',encoding='utf-8')

# Cross-check the player-facing table with verified keys from the legacy audit.
parity={}
for line in Path('FEATURE_PARITY.md').read_text().splitlines():
    if '/ebwizardry/spells/' not in line: continue
    _,key,source,status,checks,_=line.split('|')
    if key in modern:
        assert status!='Pendiente',key
        parity[key]=checks
assert set(parity)==modern
es=json.loads(Path('src/main/resources/assets/ebwizardry/lang/es_es.json').read_text())
en=json.loads(Path('src/main/resources/assets/ebwizardry/lang/en_us.json').read_text())
tiers=['Novato','Aprendiz','Avanzado','Maestro']
lines=['# Libros y pruebas de los 188 hechizos','',
       'Los costes proceden del catálogo clásico. En canalizaciones se cobra por pulsos. La carga y el enfriamiento se expresan en ticks. Las pruebas son parciales. Consulta TESTS.md para saber qué se ha comprobado en cada grupo.','']
for school in sorted(all_counts):
    lines+=['','## '+names[school],'','| Español | English | Nivel | Maná | Carga | Enfriamiento | Comando de prueba | Comprobación |','|---|---|---|---:|---:|---:|---|---|']
    for k in sorted(modern):
        s=inventory[k]
        if s['element']!=school:continue
        title='spell.ebwizardry.'+k
        lines.append(f"|{es[title]}|{en[title]}|{tiers[int(s['tier'])] if isinstance(s['tier'],int) else tiers[['novice','apprentice','advanced','master'].index(s['tier'])]}|{s['cost']}|{s['chargeup']}|{s['cooldown']}|`/give @s ebwizardry:spell_book_{k}`|{parity[k]}|")
Path('SPELLS.md').write_text('\n'.join(lines)+'\n',encoding='utf-8')
