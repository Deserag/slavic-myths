"""Refine the approved Stargazer rig before baking its existing clips."""
import math


def refine(rig):
    bones, cubes = rig['bones'], rig['cubes']
    old_cloth = {name for name in bones if name.startswith('cape_')}
    hands = {name for name in bones if name.endswith('_hand')}
    for name in old_cloth:
        del bones[name]
    for clip in rig['animations'].values():
        for name in old_cloth:
            clip['tracks'].pop(name, None)
    palms = {box['bone']: box for box in cubes if box['bone'] in hands}
    for box in cubes:
        if box['bone'] in hands and box['size'][0] == 5.6:
            palms[box['bone']] = box
    cubes[:] = [box for box in cubes if box['bone'] not in old_cloth | hands]
    for name in sorted(hands):
        box = palms[name]
        x, y, z = bones[name]['pivot']
        # The sword's rest rotation turns its shaft along X through the weapon pivot.
        # Center the closed gauntlet on the actual shaft; the wrist is a separate joint.
        center = list(bones['sword']['pivot']) if name == 'upper_r_hand' else [x, y-2.6, z]
        cubes.append(dict(box, center=center, pivot=center, size=[5.7, 5.3, 5.1], rotation=[0, 0, 0]))

    def box(bone, x, y, z, width, height, depth, color):
        point = [x, y, z]
        cubes.append(dict(bone=bone, center=point, size=[width, height, depth],
                          color=color, rotation=[0, 0, 0], pivot=point))

    parent = 'mantle'
    for i, (top, width, height, depth) in enumerate((
        (63, 23, 12.5, 3.4), (52, 26, 13.5, 3.2), (40, 30, 14.5, 3.0), (27, 33, 15, 2.8),
    )):
        name = f'mantle_fold_{i}'
        z = 10.1+i*1.95
        y = top-height/2
        bones[name] = dict(parent=parent, pivot=[0, top, z], rotation=[-2.8, 0, 0])
        # Each fold has a broad center and a stepped, thinner lateral silhouette.
        # Small overlap keeps the curved mantle closed while its hinges move.
        box(name, 0, y, z, width*.76, height, depth, 'clothblue')
        for side in (-1, 1):
            box(name, side*width*.414, y-.15, z-.18, width*.18, height-.3, depth*.78, 'clothmid')
            box(name, side*(width/2-.7), y-.35, z-.27, 1.15, height-.65, depth*.66, 'clothblue')
            box(name, side*(width/2-1.6), y, z+depth*.39+.12, .58, height-.6, .38, 'goldshadow')
        for stitch in range(7):
            x = (stitch-3)*width*.115
            box(name, x, y+1.4*math.sin(stitch*1.35+i), z+depth/2+.16,
                .54, .56, .42, 'goldlit' if stitch%3==0 else 'thread')
        if i == 3:
            box(name, 0, y-height/2+.35, z+.24, width-1.1, 1.4, depth+.26, 'gold')
            box(name, 0, y-height/2-.65, z+.39, width-5, .82, depth-.18, 'violet')
        for clip in rig['animations'].values():
            end = clip['length']
            clip['tracks'][name] = {'rotation': {
                '0': [0, 0, 0], str(end*.32): [-1.4-i*.64, .5*i, 0],
                str(end*.68): [1.1+i*.36, -.4*i, 0], str(end): [0, 0, 0],
            }}
        parent = name
