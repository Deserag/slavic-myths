package org.slavicmyths.ships;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Versioned shipyard blueprint. Both menu actions and placed vessels use the
 * same immutable validated state. Old V2-V8 ships have no ShipBlueprint tag
 * and must continue through their original fixed-hull geometry path.
 */
public record ShipBuildConfiguration(ShipSectionPlan.ShipClass shipClass,
        int extraLength, int extraWidth, List<Integer> sailTiers,
        int decks, boolean bridge, boolean cabin, int hullRevision, boolean correctedLength, String wood, ShipSailAppearance sails) {
    public ShipBuildConfiguration(ShipSectionPlan.ShipClass type,int length,int width,List<Integer> tiers,
            int decks,boolean bridge,boolean cabin,int revision,boolean corrected,String wood) {
        this(type,length,width,tiers,decks,bridge,cabin,revision,corrected,wood,ShipSailAppearance.DEFAULT);
    }
    /** Explicit refit only: old saved block coordinates retain revision 1. */
    public ShipBuildConfiguration withTallRig(){
        if(hullRevision!=1)return this;
        return new ShipBuildConfiguration(shipClass,extraLength,extraWidth,sailTiers,decks,bridge,cabin,5,false,wood,sails);
    }
    public ShipBuildConfiguration withSails(ShipSailAppearance value){
        return new ShipBuildConfiguration(shipClass,extraLength,extraWidth,sailTiers,decks,bridge,cabin,hullRevision,correctedLength,wood,value);
    }
    public ShipBuildConfiguration(ShipSectionPlan.ShipClass type,int length,int width,List<Integer> sails,
            int decks,boolean bridge,boolean cabin,int revision,boolean corrected) {
        this(type,length,width,sails,decks,bridge,cabin,revision,corrected,"original");
    }
    public ShipBuildConfiguration withWood(String selected) {
        return new ShipBuildConfiguration(shipClass,extraLength,extraWidth,sailTiers,decks,bridge,cabin,hullRevision,correctedLength,selected,sails);
    }
    /** Existing constructor keeps its original saved-layout interpretation. */
    public ShipBuildConfiguration(ShipSectionPlan.ShipClass shipClass, int extraLength,
            int extraWidth, List<Integer> sailTiers, int decks, boolean bridge,
            boolean cabin, int hullRevision) {
        this(shipClass, extraLength, extraWidth, sailTiers, decks, bridge, cabin,
                hullRevision, false);
    }

    public ShipBuildConfiguration(ShipSectionPlan.ShipClass shipClass, int extraLength,
            int extraWidth, List<Integer> sailTiers, int decks, boolean bridge, boolean cabin) {
        this(shipClass, extraLength, extraWidth, sailTiers, decks, bridge, cabin, 1);
    }

    public static final int VERSION = 1;
    public static final String NBT_KEY = "ShipBlueprint";

    public ShipBuildConfiguration {
        if(sails==null)throw new IllegalArgumentException("Missing sail presentation");
        if (wood == null || (!wood.equals("original") && !wood.matches("[a-z0-9_.-]+:[a-z0-9_]+_planks")) || wood.length()>100)
            throw new IllegalArgumentException("Invalid ship wood");
        if (hullRevision < 1 || hullRevision > 5
                || (hullRevision == 2 && shipClass != ShipSectionPlan.ShipClass.LARGE
                        && shipClass != ShipSectionPlan.ShipClass.LARGEST)
                || (hullRevision == 3 && shipClass != ShipSectionPlan.ShipClass.LARGE)
                || (hullRevision == 4 && shipClass != ShipSectionPlan.ShipClass.LARGEST)
                || (hullRevision == 5 && shipClass != ShipSectionPlan.ShipClass.SMALL && shipClass != ShipSectionPlan.ShipClass.MEDIUM))
            throw new IllegalArgumentException("Unsupported hull revision");
        if (correctedLength && hullRevision != 3 && hullRevision != 4)
            throw new IllegalArgumentException("Invalid corrected length profile");
        ShipSectionPlan.validate(shipClass, extraLength, extraWidth);
        if (sailTiers == null) throw new IllegalArgumentException("Missing sails");
        sailTiers = List.copyOf(sailTiers);
        for(int mast:sails.overrides().keySet())if(mast>=sailTiers.size())throw new IllegalArgumentException("Unknown mast override");
        new ShipSuperstructurePlan(shipClass,
                hullRevision == 3 && shipClass == ShipSectionPlan.ShipClass.LARGE
                        ? 15 + extraWidth * 2 : hullWidth(shipClass, extraWidth),
                profileLength(shipClass, extraLength, extraWidth, hullRevision, correctedLength),
                sailTiers, decks, bridge, cabin, hullRevision);
    }

    public static int hullWidth(ShipSectionPlan.ShipClass type, int extraWidth) {
        int base = switch (type) {
            case SMALL -> 7;
            case MEDIUM -> 13;
            case LARGE, LARGEST -> 21;
        };
        return Math.addExact(base, Math.multiplyExact(extraWidth, 2));
    }

    public static int hullLength(ShipSectionPlan.ShipClass type, int extraLength) {
        int base = switch (type) {
            case SMALL -> 11;
            case MEDIUM -> 21;
            case LARGE -> 33;
            case LARGEST -> 51;
        };
        return Math.addExact(base, Math.multiplyExact(extraLength, 4));
    }

    /** Keep legacy class IDs readable without allowing rejected hulls to be built. */
    public boolean withdrawn() {
        return shipClass == ShipSectionPlan.ShipClass.LARGEST && hullRevision != 4
                || shipClass == ShipSectionPlan.ShipClass.LARGE && hullRevision != 3;
    }

    public int width() {
        return hullRevision == 3 && shipClass == ShipSectionPlan.ShipClass.LARGE
                ? 15 + extraWidth * 2 : hullWidth(shipClass, extraWidth);
    }
    private static int profileLength(ShipSectionPlan.ShipClass type,
            int extraLength, int extraWidth, int revision, boolean correctedLength) {
        int base = hullLength(type, extraLength);
        if (revision != 3 && revision != 4) return base;
        int width = revision == 3 ? 15 + extraWidth * 2 : hullWidth(type, extraWidth);
        int minimum = (int)Math.ceil(width * 3.6D);
        if ((minimum & 1) == 0) minimum++;
        // Legacy layouts must retain their exact world footprint on load.
        if (!correctedLength) return Math.max(base, minimum);
        return Math.addExact(Math.max(hullLength(type, 0), minimum),
                Math.multiplyExact(extraLength, 4));
    }

    public int length() {
        return profileLength(shipClass, extraLength, extraWidth, hullRevision, correctedLength);
    }

    /** Prospective length cap for this width, including an explicit legacy upgrade. */
    public int maximumLength() {
        return profileLength(shipClass, shipClass.maxLength, extraWidth, hullRevision,
                hullRevision == 3 || hullRevision == 4);
    }

    /** Conservative planar bound, including the actual forward spar and a margin. */
    public double physicalRadius() {
        double bow = length() / 2D
                + (hullRevision == 4 ? 19D : hullRevision == 3 ? 4D : 1D);
        return Math.hypot(width() / 2D + 1D, bow);
    }

    /** The largest supported corrected hull is 25 x 103, with a forward spar.
     * Broad-phase only; no full block scan is needed to find a candidate. */
    public static final double MAX_INTERACTION_REACH = 80D;

    public ShipSuperstructurePlan structure() {
        return new ShipSuperstructurePlan(shipClass, width(), length(),
                sailTiers, decks, bridge, cabin, hullRevision);
    }

    public static ShipBuildConfiguration initial(ShipSectionPlan.ShipClass type) {
        
        return new ShipBuildConfiguration(type, 0, 0,
                type == ShipSectionPlan.ShipClass.LARGEST ? List.of(1, 1, 1, 1)
                        : type == ShipSectionPlan.ShipClass.LARGE ? List.of(1, 1) : List.of(1),
                1, false, false, type == ShipSectionPlan.ShipClass.LARGEST ? 4
                        : type == ShipSectionPlan.ShipClass.LARGE ? 3 : 5,
                type == ShipSectionPlan.ShipClass.LARGE
                        || type == ShipSectionPlan.ShipClass.LARGEST);
    }

    public ShipBuildConfiguration resize(int lengthSections, int widthSections) {
        // Opt in only through a deliberate length upgrade, not a save/load
        // or an unrelated cabin, mast or width modification.
        boolean nextProfile = correctedLength || (hullRevision == 3 || hullRevision == 4)
                && lengthSections > extraLength;
        return new ShipBuildConfiguration(shipClass, lengthSections, widthSections,
                sailTiers, decks, bridge, cabin, hullRevision, nextProfile, wood, sails);
    }

    public ShipBuildConfiguration withSail(int mast, int tier) {
        List<Integer> next = new ArrayList<>(sailTiers);
        if (mast < 0 || mast > next.size())
            throw new IllegalArgumentException("Unsupported mast index");
        if (mast == next.size()) next.add(tier);
        else next.set(mast, tier);
        return new ShipBuildConfiguration(shipClass, extraLength, extraWidth,
                next, decks, bridge, cabin, hullRevision, correctedLength, wood, sails);
    }

    public ShipBuildConfiguration withDecks(int count) {
        return new ShipBuildConfiguration(shipClass, extraLength, extraWidth,
                sailTiers, count, bridge, cabin, hullRevision, correctedLength, wood, sails);
    }

    public ShipBuildConfiguration withBridge(boolean enabled) {
        return new ShipBuildConfiguration(shipClass, extraLength, extraWidth,
                sailTiers, decks, enabled, cabin, hullRevision, correctedLength, wood, sails);
    }

    public ShipBuildConfiguration withCabin(boolean enabled) {
        return new ShipBuildConfiguration(shipClass, extraLength, extraWidth,
                sailTiers, decks, bridge, enabled, hullRevision, correctedLength, wood, sails);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", VERSION);
        if (hullRevision != 1) tag.putInt("HullRevision", hullRevision);
        if (correctedLength) tag.putBoolean("CorrectedLength", true);
        tag.putString("Class", shipClass.name());
        if(!sails.equals(ShipSailAppearance.DEFAULT))tag.put("SailAppearance",sails.save());
        if (!wood.equals("original")) tag.putString("Wood",wood);
        tag.putInt("ExtraLength", extraLength);
        tag.putInt("ExtraWidth", extraWidth);
        tag.putIntArray("Sails", sailTiers.stream().mapToInt(Integer::intValue).toArray());
        tag.putInt("Decks", decks);
        tag.putBoolean("Bridge", bridge);
        tag.putBoolean("Cabin", cabin);
        return tag;
    }

    /** Reject malformed or future formats rather than silently reducing size. */
    public static ShipBuildConfiguration load(CompoundTag tag) {
        if (tag == null || tag.getInt("Version") != VERSION
                || !tag.contains("Class", Tag.TAG_STRING)
                || !tag.contains("Sails", Tag.TAG_INT_ARRAY)
                || !tag.contains("Decks", Tag.TAG_INT)
                || !tag.contains("ExtraLength", Tag.TAG_INT)
                || !tag.contains("ExtraWidth", Tag.TAG_INT)
                || !tag.contains("Bridge", Tag.TAG_BYTE)
                || !tag.contains("Cabin", Tag.TAG_BYTE)
                || (tag.contains("SailAppearance")&&!tag.contains("SailAppearance",Tag.TAG_COMPOUND))
                || (tag.contains("Wood") && !tag.contains("Wood",Tag.TAG_STRING))
                || (tag.contains("CorrectedLength") && !tag.contains("CorrectedLength", Tag.TAG_BYTE)))
            throw new IllegalArgumentException("Invalid ship blueprint format");
        ShipSectionPlan.ShipClass type = ShipSectionPlan.ShipClass.valueOf(tag.getString("Class"));
        List<Integer> sails = new ArrayList<>();
        for (int tier : tag.getIntArray("Sails")) sails.add(tier);
        return new ShipBuildConfiguration(type, tag.getInt("ExtraLength"),
                tag.getInt("ExtraWidth"), sails, tag.getInt("Decks"),
                tag.getBoolean("Bridge"), tag.getBoolean("Cabin"),
                tag.contains("HullRevision", Tag.TAG_INT) ? tag.getInt("HullRevision") : 1,
                tag.getBoolean("CorrectedLength"),tag.contains("Wood",Tag.TAG_STRING)?tag.getString("Wood"):"original",tag.contains("SailAppearance",Tag.TAG_COMPOUND)?ShipSailAppearance.load(tag.getCompound("SailAppearance")):ShipSailAppearance.DEFAULT);
    }

    /** Compact string for synced entity metadata, validated on every decode. */
    public String wire() {
        StringBuilder out = new StringBuilder();
        out.append(shipClass.name()).append(':').append(extraLength).append(':')
                .append(extraWidth).append(':').append(decks).append(':')
                .append(bridge ? '1' : '0').append(':').append(cabin ? '1' : '0').append(':');
        for (int i = 0; i < sailTiers.size(); i++) {
            if (i != 0) out.append(',');
            out.append(sailTiers.get(i));
        }
        if (hullRevision != 1) out.append(":").append(hullRevision);
        if (correctedLength) out.append(":1");
        if (!wood.equals("original")) out.append("~").append(wood);
        if(!sails.equals(ShipSailAppearance.DEFAULT))out.append("!").append(sails.wire());
        return out.toString();
    }

    public static ShipBuildConfiguration fromWire(String value) {
        if (value == null || value.length() > 16384)
            throw new IllegalArgumentException("Invalid blueprint wire value");
        String[] appearance=value.split("!",-1);if(appearance.length>2)throw new IllegalArgumentException("Invalid sail metadata");
        String[] material=appearance[0].split("~",-1);
        if(material.length>2)throw new IllegalArgumentException("Invalid wood metadata");
        String[] parts = material[0].split(":", -1);
        if (parts.length != 7 && parts.length != 8 && parts.length != 9)
            throw new IllegalArgumentException("Wrong blueprint fields");
        List<Integer> sails = new ArrayList<>();
        if (!parts[6].isEmpty()) for (String tier : parts[6].split(","))
            sails.add(Integer.parseInt(tier));
        if (!parts[4].equals("0") && !parts[4].equals("1")
                || !parts[5].equals("0") && !parts[5].equals("1")
                || parts.length == 9 && !parts[8].equals("1"))
            throw new IllegalArgumentException("Invalid blueprint flags");
        return new ShipBuildConfiguration(
                ShipSectionPlan.ShipClass.valueOf(parts[0]),
                Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                sails, Integer.parseInt(parts[3]), parts[4].equals("1"),
                parts[5].equals("1"), parts.length >= 8 ? Integer.parseInt(parts[7]) : 1,
                parts.length == 9,material.length==2?material[1]:"original",appearance.length==2?ShipSailAppearance.fromWire(appearance[1]):ShipSailAppearance.DEFAULT);
    }
}
