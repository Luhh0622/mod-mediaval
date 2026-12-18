import json,os
from PIL import Image,ImageDraw
A='src/main/resources/assets/forja/'
for d in ('textures/item','textures/gui','models/item','lang'): os.makedirs(A+d,exist_ok=True)
O=(22,16,14,255)
def c(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
MET={'hierro':('e6e4de','a8a6a0','63615f'),'diamante':('c4fff4','4fc2b8','1f6f74'),'netherita':('8a7d84','51464d','2b242a')}
WOOD=[c('9a6d40'),c('6e4a28'),c('45301b')]; LEA=[c('8c3a2c'),c('5c2018')]; BR=[c('e0b860'),c('97712c')]
def draw(kind,met):
    L,M,D=map(c,MET[met]); im=Image.new('RGBA',(32,32)); p=im.putpixel
    def pt(x,y,col):
        if 0<=x<32 and 0<=y<32: p((x,y),col)
    def shaft(a,b,w=WOOD,wrap=False):   # diagonal desde (a,31-a)
        for i in range(a,b+1):
            col=w[1] if not wrap else LEA[(i//2)%2]
            pt(i,31-i,col); pt(i+1,31-i,w[2] if not wrap else LEA[1]); pt(i,30-i,w[0] if not wrap else LEA[0])
    def blade(a,b,half):
        for i in range(a,b+1):
            h=min(half,max(0,(b-i)//2))
            for k in range(-h,h+1):
                x,y=i+k,31-i+k
                pt(x,y,L if k<0 else D if k>0 else M); 
                if k<h: pt(x+1,y,L if k<0 else D)
    def guard(a,size):
        for k in range(-size,size+1):
            x,y=a+k,31-a+k; pt(x,y,BR[0]); pt(x+1,y,BR[1])
    def pommel(a=2):
        for x in range(a-1,a+2):
            for y in range(30-a,33-a): pt(x,y,BR[0] if x+y<31 else BR[1])
    def head(poly):
        m=Image.new('L',(32,32)); ImageDraw.Draw(m).polygon(poly,fill=255)
        for x in range(32):
            for y in range(32):
                if m.getpixel((x,y)):
                    up=y==0 or not m.getpixel((x,y-1)); dn=y==31 or not m.getpixel((x,y+1))
                    pt(x,y,L if up else D if dn else M)
    if kind=='mandoble': shaft(3,9,wrap=True); blade(11,30,3); guard(10,6); pommel()
    if kind=='daga': shaft(8,12,wrap=True); blade(14,25,2); guard(13,3); pommel(7)
    if kind=='estoque':
        shaft(4,9,wrap=True); blade(11,30,1); guard(10,4); pommel(3)
        for q in [(8,18),(9,17),(10,17),(11,18),(7,19),(7,20),(14,24),(14,23),(13,25),(12,25),(6,21),(7,22),(9,24),(10,25)]: pt(*q,BR[0])
    if kind=='lanza': shaft(1,22); blade(23,30,3); guard(22,2)
    if kind=='martillo':
        shaft(2,23); shaft(3,9,wrap=True)
        head([(15,10),(22,3),(31,12),(24,19)]); head([(15,10),(11,9),(15,14)])
        for q in [(22,8),(27,12)]: pt(*q,BR[0])
    if kind=='hacha':
        shaft(2,25); shaft(3,9,wrap=True)
        head([(20,9),(16,4),(19,1),(25,2),(28,6),(23,9)]); head([(24,9),(27,7),(30,10),(31,15),(28,18),(25,13),(22,11)])
        pt(23,8,BR[0]); pt(24,7,BR[0])
    src=im.copy()
    for x in range(32):
        for y in range(32):
            if not src.getpixel((x,y))[3] and any(0<=x+a<32 and 0<=y+b<32 and src.getpixel((x+a,y+b))[3] for a,b in ((1,0),(-1,0),(0,1),(0,-1))): p((x,y),O)
    return im
scale={'mandoble':1.5,'martillo':1.35,'lanza':1.8,'daga':0.8,'hacha':1.3,'estoque':1.35}
sheet=Image.new('RGBA',(768,384),(150,150,150,255))
for i,k in enumerate(scale):
    for j,m in enumerate(MET):
        n=f'{k}_{m}'; t=draw(k,m); t.save(A+f'textures/item/{n}.png')
        b=t.resize((128,128),0); sheet.paste(b,(i*128,j*128),b)
        s=scale[k]; S=[s*0.85]*3; F=[s*0.68]*3
        json.dump({"parent":"minecraft:item/handheld","textures":{"layer0":"forja:item/"+n},"display":{
          "thirdperson_righthand":{"rotation":[0,-90,55],"translation":[0,4+2*(s-1),0.5],"scale":S},
          "thirdperson_lefthand":{"rotation":[0,90,-55],"translation":[0,4+2*(s-1),0.5],"scale":S},
          "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,3.2,1.13],"scale":F},
          "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1.13,3.2,1.13],"scale":F}}},open(A+f'models/item/{n}.json','w'))
sheet.save('/home/claude/prev.png')
g=Image.new('RGBA',(256,256)); d=ImageDraw.Draw(g)
d.rectangle((0,0,247,203),fill=c('4a3120'),outline=O); d.rectangle((2,2,245,201),outline=c('b0682c'))
for y in range(14,202,12): d.line((3,y,244,y),fill=c('3c271a'))
d.rectangle((108,16,200,116),fill=c('d8c296'),outline=O)
d.rectangle((112,89,191,94),fill=c('2a1a10'))
for x,y in [(90,30),(90,52),(90,74),(216,76)]+[(44+i*18,122+j*18) for i in range(9) for j in range(3)]+[(44+i*18,180) for i in range(9)]:
    d.rectangle((x-1,y-1,x+16,y+16),fill=c('8b6f52'),outline=c('241609')); d.line((x,y+16,x+16,y+16),fill=c('c9a878'))
d.rectangle((204,16,243,56),fill=c('2a1a10'),outline=c('e0b860'))
for x,y in [(4,4),(241,4),(4,197),(241,197)]: d.rectangle((x,y,x+2,y+2),fill=c('e0b860'))
g.save(A+'textures/gui/forja.png')
names=dict(mandoble=('Mandoble','Greatsword'),martillo=('Martillo de guerra','War Hammer'),lanza=('Lanza','Spear'),daga=('Daga','Dagger'),hacha=('Hacha de guerra','War Axe'),estoque=('Estoque','Estoc'))
ab=dict(mandoble=('Barrido: daña a enemigos cercanos','Cleave: hurts nearby foes'),martillo=('Ignora parte de la armadura','Bypasses some armor'),lanza=('Castiga cargas; débil de cerca','Punishes charges; weak up close'),daga=('+80% por la espalda','+80% from behind'),hacha=('Reduce 30% la armadura, 4 s','-30% armor for 4s'),estoque=('+50% tras 2 s de pausa','+50% after a 2s pause'))
met=dict(hierro=('de hierro','Iron'),diamante=('de diamante','Diamond'),netherita=('de netherita','Netherite'))
ui={'screen.forja':('Forja','Forge'),'screen.forja.start':('Forjar','Forge'),'screen.forja.damage':('Daño: %s','Damage: %s'),'screen.forja.speed':('Velocidad: %s','Speed: %s'),'screen.forja.reach':('Alcance: %s','Reach: %s'),'screen.forja.durability':('Durabilidad: %s','Durability: %s'),'screen.forja.need.metal':('Metal: %s/%s','Metal: %s/%s'),'screen.forja.need.stick':('Palos: %s/%s','Sticks: %s/%s'),'screen.forja.need.leather':('Cuero: %s/%s','Leather: %s/%s'),'effect.forja.quebranto':('Quebranto','Sundered')}
for i,code in enumerate(('es_es','en_us')):
    L={k:v[i] for k,v in ui.items()}
    for k,v in names.items():
        L['kind.forja.'+k]=v[i].replace(' de guerra','').replace('War ',''); L['ability.forja.'+k]=ab[k][i]
        for m,w in met.items(): L[f'item.forja.{k}_{m}']=f'{v[0]} {w[0]}' if i==0 else f'{w[1]} {v[1]}'
    for code2 in ([code,'es_cl','es_mx','es_ar'] if i==0 else [code]): json.dump(L,open(A+f'lang/{code2}.json','w'),ensure_ascii=False)
for tag in ('enchantable/sharp_weapon','enchantable/durability','enchantable/weapon','enchantable/fire_aspect'):
    f=f'src/main/resources/data/minecraft/tags/item/{tag}.json'; os.makedirs(os.path.dirname(f),exist_ok=True)
    json.dump({"values":[f'forja:{k}_{m}' for k in scale for m in MET]},open(f,'w'))
