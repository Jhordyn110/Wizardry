"""Generate a flat, enclosed-in-bounds GameTest range in Minecraft 26.3 structure NBT."""
import gzip,struct
from pathlib import Path
def word(s):
    return struct.pack('>H',len(s))+s.encode()
def ints(*v):
    return struct.pack('>'+len(v)*'i',*v)
def seq(key,kind,values):
    return b'\x09'+word(key)+bytes([kind])+ints(len(values))+b''.join(values)
def xyz(key,*v):
    return seq(key,3,list(map(ints,v)))
for name,size in [('test_range',(14,6,12)),('weather_range',(23,6,23))]:
    blocks=[xyz('pos',x,y,z)+b'\x03'+word('state')+ints(int(y==0))+b'\0'
            for x in range(size[0]) for y in range(size[1]) for z in range(size[2])]
    palette=[b'\x08'+word('id')+word('minecraft:'+s)+b'\0' for s in ('air','stone')]
    data=(b'\x0a\0\0'+xyz('size',*size)+seq('entities',10,[])+seq('blocks',10,blocks)+
          seq('palette',10,palette)+b'\x03'+word('DataVersion')+ints(5023)+b'\0')
    path=Path('src/main/resources/data/ebwizardry/structure/'+name+'.nbt')
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_bytes(gzip.compress(data,mtime=0))
