package org.slavicmyths.world.dimensions.end.academy;
public interface AcademyVoxelPlan {
    AcademyMainPlan.Material material(int x,int y,int z);
    String roomName(int x,int y,int z);
}