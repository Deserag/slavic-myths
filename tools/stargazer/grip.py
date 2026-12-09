"""Owner-requested correction to the original V2 right-hand grip. Keep base archive immutable."""
def correct_grip(rig):
    sword=rig['bones']['sword']
    assert sword['parent']=='upper_r_hand' and sword['pivot']==[13,41,0]
    # The handle now crosses the closed fist, perpendicular to the forearm.
    sword['rotation']=[0,0,-90]
    hand=[c for c in rig['cubes'] if c['bone']=='upper_r_hand']
    assert len(hand)==6
    centers=[[13,42,1.65]]+[[10.85+i*1.45,40.5,-1.05] for i in range(4)]+[[10.25,42.4,-1.25]]
    sizes=[[5.6,4.6,2.4]]+[[1.25,3.8,2.3]]*4+[[1.7,2.8,2.2]]
    rotations=[[0,0,0]]+[[-18,0,0]]*4+[[0,0,24]]
    for cube,center,size,rotation in zip(hand,centers,sizes,rotations):
        cube.update(center=center,size=size,rotation=rotation,pivot=center)
    assert len(rig['cubes'])==2427 and len(rig['bones'])==71
    assert all(9.5<=c['center'][0]<=16.5 for c in hand)
