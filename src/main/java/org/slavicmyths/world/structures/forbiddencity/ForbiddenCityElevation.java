package org.slavicmyths.world.structures.forbiddencity;

/** Pure elevation rules shared by manual and native generation. Sea is the first Y above water. */
public final class ForbiddenCityElevation {
    public static int street(int minY,int maxExclusive,int sea,int highestFloor){
        // Fit the fixed building envelope into the dimension, not relative to the water surface.
        int maxStreet=maxExclusive-1-ForbiddenCityPlan.FIXED_TOP;
        int lower=minY;
        int upper=Math.min(maxStreet,sea-2);
        if(upper<lower)throw new IllegalArgumentException("Недостаточно места для подводного основания: вода Y="+sea+", доступная высота "+minY+".."+(maxExclusive-1)+".");
        return Math.max(lower,Math.min(upper,Math.min(sea-12,highestFloor)));
    }
    private ForbiddenCityElevation(){}
}
