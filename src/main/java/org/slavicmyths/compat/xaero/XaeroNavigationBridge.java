package org.slavicmyths.compat.xaero;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.navigation.*;
import org.slavicmyths.navigation.client.MapIntegrationBridge;
import xaero.common.XaeroMinimapSession;
import xaero.common.minimap.waypoints.*;
import xaero.hud.minimap.waypoint.WaypointColor;

/** Isolated adapter for pinned Minimap 26.5.0. Uses public methods, no reflection/mixins.
 * Core persistence is the source of truth. Temporary display copies never serialize
 * into Xaero files; only our exact object references are modified or removed.
 */
public final class XaeroNavigationBridge implements MapIntegrationBridge {
    private static final String GROUP="Slavic Myths";
    private XaeroMinimapSession session;
    private WaypointWorld world;
    private WaypointSet set,trackedSet,publishedSelection;
    private Waypoint trackedCopy;
    private NavigationState publishedState;
    private final Map<UUID,Waypoint> owned=new HashMap<>();
    @Override public boolean publish(NavigationState state,ResourceLocation dimension){
        try{return publishAvailable(state,dimension);}
        catch(RuntimeException|LinkageError unavailable){clear();com.mojang.logging.LogUtils.getLogger().debug("Optional Xaero guidance unavailable",unavailable);return false;}
    }
    private boolean publishAvailable(NavigationState state,ResourceLocation dimension){
        if(state==null||dimension==null){clear();return false;}

        var current=XaeroMinimapSession.getCurrentSession();if(current==null){clear();return false;}
        var manager=current.getWaypointsManager();if(manager==null){clear();return false;}var next=manager.getCurrentWorld();
        if(next==null||next.getDimId()==null||!next.getDimId().location().equals(dimension)){clear();return false;}
        if(session!=current||world!=next){clear();session=current;world=next;}
        if(!state.preferences.contains(NavigationState.Preference.XAERO)){clear();return false;}
        if(publishedState==state&&set!=null&&world.getCurrentSet()==publishedSelection)return state.tracked!=null&&owned.containsKey(state.tracked)&&(world.getCurrentSet()==set||trackedCopy!=null);
        if(!world.getSets().containsKey(GROUP))world.addSet(GROUP);
        set=world.getSets().get(GROUP);if(set==null){clear();return false;}Set<UUID> wanted=new HashSet<>();
        for(var marker:state.markers.values()){
            if(!marker.dimension().equals(dimension)||!state.visible(marker)||
               marker.area()!=null&&marker.area().state()==SearchArea.State.INSIDE_SEARCH_AREA)continue;
            wanted.add(marker.id());Waypoint point=owned.get(marker.id());
            String name=Component.translatable(marker.name()).getString();
            if(marker.area()!=null)name=Component.translatable("navigation.slavicmyths.area_name",name,marker.area().radius()).getString();
            if(marker.id().equals(state.tracked))name="▶ "+name;
            if(point==null){point=new Waypoint(marker.x(),marker.y(),marker.z(),name,marker.category().symbol,color(marker.category()));
                point.setTemporary(true);point.setThirdPartyOrigin(ResourceLocation.fromNamespaceAndPath("slavicmyths","navigation/"+marker.id()));
                owned.put(marker.id(),point);set.add(point);}
            point.setName(name);point.setX(marker.x());point.setY(marker.y());point.setZ(marker.z());
            point.setColor(color(marker.category()).ordinal());point.setSymbol(marker.category().symbol);
            point.setYIncluded(marker.area()==null);point.setVisibility(WaypointVisibilityType.GLOBAL);
        }
        for(UUID id:List.copyOf(owned.keySet()))if(!wanted.contains(id)){set.remove(owned.remove(id));}
        if(trackedCopy!=null&&trackedSet!=null)trackedSet.remove(trackedCopy);
        trackedCopy=null;trackedSet=null;
        var active=world.getCurrentSet();
        var tracked=state.markers.get(state.tracked);
        if(active!=null&&active!=set&&tracked!=null&&wanted.contains(tracked.id())){
            String label=Component.translatable(tracked.name()).getString();
            if(tracked.area()!=null)label=Component.translatable("navigation.slavicmyths.area_name",label,tracked.area().radius()).getString();
            trackedCopy=new Waypoint(tracked.x(),tracked.y(),tracked.z(),"▶ "+label,tracked.category().symbol,color(tracked.category()));
            trackedCopy.setTemporary(true);
            trackedCopy.setThirdPartyOrigin(ResourceLocation.fromNamespaceAndPath("slavicmyths","navigation/active/"+tracked.id()));
            trackedCopy.setYIncluded(tracked.area()==null);trackedCopy.setVisibility(WaypointVisibilityType.GLOBAL);
            trackedSet=active;trackedSet.add(trackedCopy);
        }
        manager.updateWaypoints();
        publishedState=state;publishedSelection=active;
        // Never switch the user's selected set or claim equivalence while our set is hidden.
        return state.tracked!=null&&owned.containsKey(state.tracked)&&(world.getCurrentSet()==set||trackedCopy!=null);
    }
    private static WaypointColor color(MarkerCategory category){return switch(category){
        case GREY_WOLF->WaypointColor.GRAY;case YAGA->WaypointColor.DARK_PURPLE;case WAYSTONE->WaypointColor.AQUA;case KURGAN->WaypointColor.GRAY;
        case BANDIT->WaypointColor.DARK_RED;case BOSS->WaypointColor.RED;case QUEST->WaypointColor.GOLD;
        case SPECIAL_LOCATION->WaypointColor.GREEN;case EVENT->WaypointColor.YELLOW;};}
    @Override public void clear(){
        var previousSession=session;var previousSet=set;var points=List.copyOf(owned.values());var previousTrackSet=trackedSet;var previousTrack=trackedCopy;
        // Reset our state before touching optional integration during session teardown.
        owned.clear();set=null;trackedSet=null;trackedCopy=null;world=null;session=null;publishedState=null;publishedSelection=null;
        try {
            if(previousSet!=null)for(var point:points)previousSet.remove(point);
            if(previousTrackSet!=null&&previousTrack!=null)previousTrackSet.remove(previousTrack);
            if(previousSession!=null&&XaeroMinimapSession.getCurrentSession()==previousSession){
                var manager=previousSession.getWaypointsManager();
                if(manager!=null)manager.updateWaypoints();
            }
        } catch(RuntimeException|LinkageError unavailable){
            com.mojang.logging.LogUtils.getLogger().debug("Xaero session closed during navigation cleanup",unavailable);
        }
    }
}
