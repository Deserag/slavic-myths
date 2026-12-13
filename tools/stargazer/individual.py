"""Authored Stargazer timelines in server ticks. Never modifies accepted V2 geometry."""
import math
import numpy as np

# duration, exact server action/impact ticks, authored pose choreography
TIMELINES = {
 'slash': (18,[8],[(0,'N'),(4,'A'),(8,'B'),(11,'B'),(18,'N')]),
 'combo': (40,[8,15,26,33],[(0,'N'),(4,'A'),(8,'B'),(11,'C'),(15,'D'),(20,'N'),(22,'E'),(26,'F'),(29,'G'),(33,'H'),(40,'N')]),
 'sky_cut': (44,[24],[(0,'N'),(12,'E'),(20,'G'),(24,'H'),(29,'H'),(44,'N')]),
 'ring_cut': (43,[18],[(0,'N'),(9,'W'),(15,'A'),(18,'D'),(24,'R'),(34,'W'),(43,'N')]),
 'dash': (30,[14],[(0,'N'),(8,'L'),(12,'L'),(14,'F'),(18,'F'),(30,'N')]),
 'meteors': (60,[20,24,28,32,36,40,44,48,52,56],[(0,'N'),(12,'M'),(20,'P'),(22,'M'),(24,'P'),(26,'M'),(28,'P'),(30,'M'),(32,'P'),(34,'M'),(36,'P'),(38,'M'),(40,'P'),(44,'Q'),(56,'Q'),(60,'N')]),
 'great_meteor': (100,[26,64],[(0,'N'),(16,'M'),(26,'U'),(53,'U'),(60,'M'),(64,'P'),(75,'Q'),(100,'N')]),
 'gravity': (84,[24,68],[(0,'N'),(12,'M'),(24,'U'),(42,'U'),(60,'V'),(68,'Q'),(84,'N')]),
 'shift': (72,[24,42,60],[(0,'N'),(16,'S'),(24,'T'),(28,'N'),(34,'S'),(42,'T'),(46,'N'),(52,'S'),(60,'T'),(72,'N')]),
 'black_hole': (120,[24,103],[(0,'N'),(16,'K'),(24,'O'),(48,'O'),(72,'K'),(95,'K'),(103,'P'),(108,'Q'),(120,'N')]),
 'constellation': (64,[36],[(0,'N'),(12,'S'),(23,'U'),(32,'V'),(36,'X'),(44,'X'),(64,'N')]),
 'eclipse': (120,[24,54,84],[(0,'N'),(16,'K'),(24,'O'),(46,'O'),(54,'L'),(66,'N'),(76,'A'),(84,'B'),(96,'B'),(120,'N')]),
 'execution': (90,[26,44,58],[(0,'N'),(18,'M'),(26,'U'),(39,'V'),(44,'E'),(52,'G'),(58,'H'),(67,'H'),(90,'N')]),
 'portal_cut': (64,[30,40,50],[(0,'N'),(16,'S'),(24,'A'),(30,'B'),(35,'C'),(40,'D'),(45,'E'),(50,'F'),(54,'Q'),(64,'N')]),
 'orbits': (108,[24,34,40,50,56,66,72,82,88,98],[(0,'N'),(16,'M'),(24,'S'),(34,'B'),(40,'M'),(50,'P'),(56,'K'),(66,'O'),(72,'M'),(82,'U'),(88,'V'),(98,'X'),(108,'N')]),
 'apocalypse': (126,[34,72,88,100,112],[(0,'N'),(18,'K'),(34,'U'),(56,'U'),(66,'M'),(72,'P'),(82,'A'),(88,'B'),(94,'C'),(100,'D'),(106,'G'),(112,'H'),(126,'N')]),
}
AUXILIARY = {
 'walk': (24,[],[(0,'N'),(6,'WALK_L'),(12,'N'),(18,'WALK_R'),(24,'N')]),
 'hover': (48,[],[(0,'N'),(12,'FLOAT'),(24,'N'),(36,'FLOAT'),(48,'N')]),
 'phase_change': (30,[],[(0,'N'),(10,'M'),(19,'U'),(24,'V'),(30,'N')]),
 'death': (20,[],[(0,'N'),(7,'K'),(14,'FALL'),(20,'FALL')]),
}

def sample(track,t):
    pairs=sorted((float(k),np.array(v,dtype=float)) for k,v in track.items())
    return np.array([np.interp(t,[p[0] for p in pairs],[p[1][i] for p in pairs]) for i in range(3)])

def build(rig):
    src=rig['animations']; bones=rig['bones']; zero=np.zeros(3)
    main=['body','head','upper_l','upper_l_fore','upper_l_hand','upper_r','upper_r_fore','upper_r_hand','lower_l','lower_l_fore','lower_l_hand','lower_r','lower_r_fore','lower_r_hand','sword','book']
    def origin(clip,t):
        return {b:sample(src[clip]['tracks'][b]['rotation'],t) if 'rotation' in src[clip]['tracks'].get(b,{}) else zero.copy() for b in main}
    poses={'N':origin('sword_combo',0)}
    for key,t in zip('ABCDEFGH',[.22,.39,.57,.73,1.10,1.28,1.47,1.64]):poses[key]=origin('sword_combo',t)
    for key,t in zip('MPQ',[.65,1.9,2.4]):poses[key]=origin('meteor_cast',t)
    def variant(key,base,**changes):
        poses[key]={b:v.copy() for b,v in poses[base].items()}
        for b,v in changes.items():poses[key][b]=np.array(v,dtype=float)
    # Deliberately different gestures: free palms, closed grimoire, guarded blade and body weight.
    variant('W','A',body=[0,-32,-4],upper_r=[-18,-20,12],upper_l=[-8,0,-12])
    variant('R','D',body=[4,52,4],upper_l=[8,0,-10])
    variant('L','E',body=[14,-12,-4],head=[-6,5,0],upper_l=[8,0,-8])
    variant('U','M',body=[-6,0,0],head=[-18,0,0],upper_l=[-35,0,-24],upper_l_fore=[-35,0,-8],lower_r=[35,0,28],lower_l=[28,0,-15])
    variant('V','U',body=[-2,-10,2],head=[-8,7,0],upper_l=[-28,-12,-21],lower_r=[23,10,20])
    variant('S','M',body=[-3,-12,-2],head=[0,12,0],upper_l=[-18,-18,-12],upper_l_fore=[-18,0,-8],lower_r=[12,18,16])
    variant('T','P',body=[4,14,2],head=[3,-12,0],upper_l=[24,14,15],lower_r=[30,-12,-4])
    variant('K','M',body=[7,0,0],head=[15,0,0],upper_l=[-14,0,-10],upper_l_fore=[-18,0,-8],lower_r=[20,0,15])
    variant('O','K',body=[8,0,-3],head=[9,0,0],upper_l=[-23,12,-16],upper_l_fore=[-28,0,-10],lower_r=[34,-10,24])
    variant('X','P',body=[2,8,1],head=[-5,0,0],upper_l=[-8,-10,-15],upper_l_fore=[-16,0,-6],lower_r=[37,0,19])
    variant('WALK_L','N',body=[2,2,-2],head=[0,-2,1],upper_l=[4,0,-2],lower_r=[-6,0,2])
    variant('WALK_R','N',body=[2,-2,2],head=[0,2,-1],upper_l=[-4,0,-2],lower_r=[6,0,2])
    variant('FLOAT','N',body=[-3,0,1],head=[-3,0,0],upper_l=[-5,0,-4],lower_r=[7,0,5])
    variant('FALL','N',body=[22,0,-5],head=[25,0,4],upper_l=[10,0,-4],upper_r=[8,0,5],lower_l=[8,0,-4],lower_r=[10,0,5])
    clips={}
    for name,(duration,events,keys) in (TIMELINES|AUXILIARY).items():
        tracks={};times=range(duration+1)
        def put(b,ch,t,v):tracks.setdefault(b,{}).setdefault(ch,{})[f'{t/20:.4f}']=[round(float(x),4) for x in v]
        for t in times:
            j=next((i for i in range(1,len(keys)) if t<=keys[i][0]),len(keys)-1)
            t0,p0=keys[j-1];t1,p1=keys[j];f=(t-t0)/max(1,t1-t0);f=f*f*(3-2*f)
            for b in main:put(b,'rotation',t,poses[p0][b]*(1-f)+poses[p1][b]*f)
            if name=='ring_cut':
                # Continuous 360-degree sweep; the equivalent final orientation is neutral.
                fspin=max(0,min(1,(t-11)/18));spin=360*fspin*fspin*(3-2*fspin)
                put('root','rotation',t,[0,spin,0])
            elif name=='walk':
                stride=math.sin(t*2*math.pi/duration)
                put('leg_-1','rotation',t,[17*stride,0,0]);put('leg_1','rotation',t,[-17*stride,0,0])
                put('root','position',t,[0,.55*abs(stride),0])
            # Linked folds trail the shoulders, with a delayed motion towards the hem.
            strength=math.sin(math.pi*t/duration)**2
            turn=float((poses[p0]['body']*(1-f)+poses[p1]['body']*f)[1])
            moving=name in ('walk','dash','hover')
            put('mantle','rotation',t,[-(8 if moving else 4)*strength,turn*.11,0])
            for k in range(4):
                wave=math.sin((t-k*1.8)*.21)
                put(f'mantle_fold_{k}','rotation',t,[
                    strength*((-2.4 if moving else -1.3)+(.7+k*.4)*wave),
                    turn*.018*strength,strength*.46*wave])
            for i in range(8):put(f'panel_{i}','rotation',t,[strength*2*math.cos(i*math.pi/4+t*.15),0,strength*.7*math.sin(t*.2+i)])
            for i in range(5):
                phase=i*2*math.pi/5+(2*math.pi*t/duration if name in ('walk','hover') else t*.085)
                put(f'satellite_{i+1}','position',t,[2.2*math.sin(phase),1.7*math.cos(phase),1.2*math.sin(phase+1)])
        # Book is rigid: no cover bones; its grip remains the approved lower-left hand.
        clips[name]={'length':duration/20,'loop':name in ('walk','hover'),'tracks':tracks,'event_ticks':events}
    rig['animations'].update(clips)
    return clips
