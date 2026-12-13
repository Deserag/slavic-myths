from collections import defaultdict

import numpy as np

from verify_individual import rot


def separate_overlapping_faces(rig):
    """Raise only coincident, overlapping outward faces on the same rigid bone."""
    planes = defaultdict(list)
    fixed = 0
    for cube in rig['cubes']:
        center = np.array(cube['center'], dtype=float)
        half_size = np.array(cube['size'], dtype=float) / 2
        pivot = np.array(cube['pivot'], dtype=float)
        rotation = tuple(cube['rotation'])
        origin = rot(np.array([rotation]))[0].T @ pivot - pivot
        local = center + origin
        for axis in range(3):
            others = [i for i in range(3) if i != axis]
            low, high = local[others]-half_size[others], local[others]+half_size[others]
            for sign in (-1, 1):
                key = (cube['bone'], rotation, axis, sign)
                depth = local[axis] + sign*half_size[axis]
                while any(abs(depth-plane)<.009 and np.all(np.minimum(high,upper)-np.maximum(low,lower)>1e-4)
                          for plane,lower,upper in planes[key]):
                    # Move this face while keeping the opposite side and the authored pivot fixed.
                    step = .032
                    local[axis] += sign*step/2
                    half_size[axis] += step/2
                    depth += sign*step
                    fixed += 1
        for axis in range(3):
            others = [i for i in range(3) if i != axis]
            low, high = local[others]-half_size[others], local[others]+half_size[others]
            for sign in (-1, 1):
                key = (cube['bone'], rotation, axis, sign)
                planes[key].append((local[axis]+sign*half_size[axis],low,high))
        cube['center'] = (local-origin).tolist()
        cube['size'] = (2*half_size).tolist()
    print(f'STARGAZER_DEPTH_SURFACES {fixed} offsets on intersecting coplanar faces')
