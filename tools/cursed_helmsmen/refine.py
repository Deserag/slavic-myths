"""V2 visual corrections in unscaled authoring coordinates (front = -Z)."""

def refine(female, B, C, bone, box, line):
    if not female:
        # Visible sideburns / stepped temple locks under the hat, front to back.
        for side in (-1, 1):
            for i in range(5):
                x=side*(3.74+.11*(i%2)); z=-2.65+i*.83
                y=34.55-.13*i
                n=bone(f'temple_{side}_{i}',(x,y,z),'head')
                for j in range(3):
                    yy=y-.72-j*1.35; xx=x+side*(.10*j)
                    box(n,(xx,yy,z+.08*j),(.76,1.52,.88),('hair','hairlight','hairdark')[(i+j)%3],(0,0,side*(3+j*3)))
                    box(n,(xx+side*.39,yy+.10,z+.07*j),(.15,1.18,.40),'hairlight')
        return
    # Keep the original gear, replace the square-faced, heavy brow construction.
    def face(c):
        return c['bone']=='head' and c['center'][2]<-3.40 and c['center'][1]<34.0 and c['color'] in ('skin','shade','bone','black','eye')
    C[:]=[c for c in C if not face(c)]
    # Broad forehead, stepped jaw and subtle cheek planes; distinct feminine face.
    for c in C:
        if c['bone']=='head' and c['color']=='skin' and c['size'][1]>7:
            c['center'][1]=31.45; c['size']=[7.1,6.6,6.8]; c['pivot']=c['center'][:]
    box('head',(0,29.03,-.35),(5.65,2.1,5.9),'skin')
    box('head',(0,28.22,-1.03),(4.5,.9,4.75),'skin')
    box('head',(0,30.23,-3.39),(5.55,3.8,.47),'skin')
    box('head',(0,28.67,-3.38),(4.55,.91,.38),'skin')
    for s in (-1,1):
        box('head',(s*1.75,31.42,-3.71),(2.38,1.15,.22),'black',(0,0,s*3))
        box('head',(s*1.69,31.4,-3.84),(1.54,.65,.14),'eye')
        box('head',(s*1.72,31.98,-3.84),(2.38,.22,.21),'hairdark',(0,0,s*4))
        box('head',(s*1.74,32.43,-3.59),(1.94,.18,.18),'shade',(0,0,s*6))
        box('head',(s*2.35,30.18,-3.66),(1.28,.6,.35),'bone',(0,0,s*10))
        box('head',(s*2.53,29.60,-3.51),(.46,.61,.18),'shade')
    box('head',(0,30.37,-3.71),(.68,1.05,.48),'skin')
    box('head',(0,29.97,-3.93),(.8,.33,.23),'bone')
    box('head',(0,28.96,-3.65),(1.64,.25,.18),'rust')
    box('head',(0,28.77,-3.70),(1.15,.15,.15),'shellshade')
    # Refine the upper silhouette and independently narrow articulated arms.
    for n,b in B.items():
        if n.startswith(('R_arm','L_arm','R_forearm','L_forearm','R_hand','L_hand','harpoon')):
            b['pivot'][0] *= .87
    for c in C:
        n=c['bone']; x,y,z=c['center']; sx,sy,sz=c['size']
        if n.startswith(('R_arm','L_arm','R_forearm','L_forearm','R_hand','L_hand')):
            c['center'][0]=x*.87; c['pivot'][0]*=.87; c['size'][0]=sx*.87; c['size'][2]=sz*.87
        elif n=='harpoon':
            c['center'][0]=x*.87;c['pivot'][0]*=.87
        elif n=='body':
            factor=.78 if y<21 else .87
            c['center'][0]=x*factor;c['pivot'][0]*=factor;c['size'][0]=sx*factor
        elif n=='hips' and y>=16.3:
            c['center'][0]=x*.82;c['pivot'][0]*=.82;c['size'][0]=sx*.82
        elif n.startswith(('R_thigh','L_thigh','R_shin','L_shin','R_foot','L_foot')):
            c['size'][0]=sx*.89;c['size'][2]=sz*.89
    # Tailored coat: clear fitted waist and flared, split long skirts.
    for c in C:
        if c['bone']=='body' and c['color']=='coat3' and c['size'][1]>9:
            c['center'][1]=24.0;c['pivot'][1]=24.0;c['size'][1]=6.4
    box('body',(0,20.45,0),(5.05,3.4,4.0),'coat3')
    box('body',(0,18.3,0),(4.6,1.6,3.9),'coat2')
    for s in (-1,1):
        box('body',(s*1.42,24.0,-2.36),(2.8,3.1,.84),'coat2',(0,0,s*-7))
        line('body',(s*2.85,26.3,-2.88),(s*1.45,22.0,-2.92),.30,'goldlight')
        line('body',(s*1.45,22.0,-2.92),(s*1.03,18.45,-2.48),.25,'goldshadow')
        for j in range(3):
            box('body',(s*.96,20.7+j*.75,-2.48),(.34,.36,.25),'gold')
    box('hips',(0,17.1,-2.50),(1.7,1.35,.42),'goldlight')
    box('hips',(0,17.1,-2.76),(1.05,.74,.15),'black')
    # More visible side-swept fringe, then long separate locks at both shoulders.
    for s in (-1,1):
        for i in range(4):
            x=s*(2.5+.40*i);z=-3.93+.18*i;y=33.95-.17*i
            n=bone(f'flowing_lock_{s}_{i}',(x,y,z),'head')
            for j in range(5):
                xx=x+s*.13*j; yy=y-j*1.85-.75; zz=z+.19*j
                box(n,(xx,yy,zz),(.61,2.0,.74),'hairlight' if i%2==0 else 'hair',(0,0,s*5))
                box(n,(xx-s*.19,yy+.08,zz-.4),(.19,1.57,.14),'hairlight')
        for j in range(4):
            x=s*(.4+j*.65);y=33.9-j*.34
            box('head',(x,y,-3.68-j*.025),(.82,1.48,.57),'hairlight' if j%2 else 'hair',(0,0,s*18))
    # Hood side plates follow the face rather than a square helmet profile.
    for c in C:
        if c['bone']=='head' and c['color'] in ('coat','coat3') and c['size'][1]>=6 and abs(c['center'][0])>3:
            c['size'][2]*=.84;c['center'][2]+=.35;c['pivot'][2]+=.35
    # Fine coat-tail flare below the waist, retained as independently animated bones.
    for n,b in B.items():
        if n.startswith(('coat_','front_coat_')):
            x,y,z=b['pivot'];f=.90+max(0,17-y)*.023;b['pivot'][0]=x*f
    for c in C:
        if c['bone'].startswith(('coat_','front_coat_')):
            x,y,z=c['center'];f=.90+max(0,17-y)*.023;c['center'][0]=x*f;c['pivot'][0]*=f
