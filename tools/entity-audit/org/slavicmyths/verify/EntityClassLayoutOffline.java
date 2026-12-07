package org.slavicmyths.verify;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * Inspects the compiled superclass graph without initializing or loading mod classes.
 * Includes actual entity implementations whose names do not end in Entity or Boss.
 */
public final class EntityClassLayoutOffline {
    private static final String MOD = "org/slavicmyths/";
    private static final Path OUTPUT = Path.of("build/reports/refactoring/entity-class-layout.json");
    private static final Map<String, String> ROLES = new LinkedHashMap<>();
    static {
        ROLES.put("net/minecraft/world/entity/projectile/Projectile", "projectile");
        ROLES.put("net/neoforged/neoforge/entity/PartEntity", "multipart_entity");
        ROLES.put("net/minecraft/world/entity/monster/Monster", "monster");
        ROLES.put("net/minecraft/world/entity/animal/Animal", "animal");
        ROLES.put("net/minecraft/world/entity/animal/WaterAnimal", "water_animal");
        ROLES.put("net/minecraft/world/entity/Mob", "mob");
        ROLES.put("net/minecraft/world/entity/LivingEntity", "living_entity");
        ROLES.put("net/minecraft/world/entity/Entity", "other_entity");
        ROLES.put("net/minecraft/world/entity/ai/goal/Goal", "ai_goal");
        ROLES.put("net/minecraft/world/entity/ai/behavior/Behavior", "ai_behavior");
        ROLES.put("net/minecraft/world/entity/ai/control/MoveControl", "movement_control");
        ROLES.put("net/minecraft/world/entity/ai/navigation/PathNavigation", "navigation");
        ROLES.put("net/minecraft/client/renderer/entity/EntityRenderer", "client_entity_renderer");
        ROLES.put("net/minecraft/client/model/EntityModel", "client_entity_model");
        ROLES.put("net/minecraft/server/level/ServerBossEvent", "server_boss_bar");
        ROLES.put("net/minecraft/world/level/block/entity/BlockEntity", "block_entity");
    }

    private record Metadata(String name, String parent, int access) {}
    private record Row(String className, String role, String directSuperclass, String packageName,
                       boolean abstractType, boolean nested, boolean inEntityPackage, List<String> lineage) {}
    private final Map<String, Metadata> production = new TreeMap<>();
    private final Map<String, Optional<Metadata>> external = new HashMap<>();
    private final Map<String, String> unresolved = new TreeMap<>();

    private static Metadata read(InputStream raw) throws IOException {
        try (var in = new DataInputStream(raw)) {
            if (in.readInt() != 0xCAFEBABE) throw new IOException("Invalid class file");
            in.readUnsignedShort(); // minor
            in.readUnsignedShort(); // major
            Object[] pool = new Object[in.readUnsignedShort()];
            for (int i = 1; i < pool.length; i++) {
                int tag = in.readUnsignedByte();
                switch (tag) {
                    case 1 -> pool[i] = in.readUTF();
                    case 7 -> pool[i] = in.readUnsignedShort();
                    case 3, 4, 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                    case 5, 6 -> { in.skipNBytes(8); i++; }
                    case 8, 16, 19, 20 -> in.skipNBytes(2);
                    case 15 -> in.skipNBytes(3);
                    default -> throw new IOException("Unsupported constant pool tag " + tag);
                }
            }
            int access = in.readUnsignedShort();
            int type = in.readUnsignedShort(), parent = in.readUnsignedShort();
            return new Metadata(className(pool, type), parent == 0 ? null : className(pool, parent), access);
        }
    }

    private static String className(Object[] pool, int index) {
        return (String) pool[(Integer) pool[index]];
    }

    private void index(Path root) throws IOException {
        if (!Files.isDirectory(root)) return;
        try (var paths = Files.walk(root)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".class")).sorted().toList()) {
                Metadata type = read(Files.newInputStream(path));
                if (!type.name().startsWith(MOD)) continue;
                if (production.putIfAbsent(type.name(), type) != null)
                    throw new IllegalStateException("Duplicate compiled class: " + type.name());
            }
        }
    }

    private Optional<Metadata> lookup(String name) {
        Metadata own = production.get(name);
        if (own != null) return Optional.of(own);
        return external.computeIfAbsent(name, key -> {
            try (InputStream input = EntityClassLayoutOffline.class.getClassLoader().getResourceAsStream(key + ".class")) {
                if (input == null) return Optional.empty();
                return Optional.of(read(input));
            } catch (IOException failure) {
                unresolved.put(key, failure.toString());
                return Optional.empty();
            }
        });
    }

    private List<String> lineage(Metadata type) {
        var parents = new ArrayList<String>();
        Set<String> seen = new HashSet<>();
        String name = type.parent();
        while (name != null) {
            if (!seen.add(name)) throw new IllegalStateException("Cyclic superclass graph: " + type.name());
            parents.add(name);
            var info = lookup(name);
            if (info.isEmpty()) {
                unresolved.putIfAbsent(name, "Missing superclass of " + type.name());
                break;
            }
            name = info.get().parent();
        }
        return parents;
    }

    private static String dotted(String name) {
        return name == null ? null : name.replace('/', '.');
    }

    private void verifyMigrations() throws IOException {
        var manifest = JsonParser.parseString(Files.readString(Path.of("tools/refactoring/entity_migrations.json")))
                .getAsJsonObject().getAsJsonArray("migrations");
        for (var element : manifest) {
            var row = element.getAsJsonObject();
            String old = row.get("old").getAsString().replace('.', '/');
            String current = row.get("new").getAsString().replace('.', '/');
            if (production.containsKey(old) || !production.containsKey(current))
                throw new IllegalStateException("Compiled migration not unique: " + old + " -> " + current);
        }
    }

    private void report() throws IOException {
        if (production.isEmpty()) throw new IllegalStateException("No compiled production classes");
        verifyMigrations();
        var rows = new ArrayList<Row>();
        var counts = new TreeMap<String, Integer>();
        var outside = new TreeMap<String, Integer>();
        for (Metadata type : production.values()) {
            List<String> lineage = lineage(type);
            String role = ROLES.entrySet().stream().filter(entry -> lineage.contains(entry.getKey()))
                    .map(Map.Entry::getValue).findFirst().orElse(null);
            if (role == null) continue;
            boolean nested = type.name().substring(type.name().lastIndexOf('/') + 1).contains("$");
            boolean entityPackage = type.name().startsWith(MOD + "entity/");
            counts.merge(role, 1, Integer::sum);
            if (!nested && !entityPackage && !role.startsWith("client_") && !role.equals("block_entity")) {
                outside.merge(role, 1, Integer::sum);
            }
            rows.add(new Row(dotted(type.name()), role, dotted(type.parent()),
                    dotted(type.name().substring(0, type.name().lastIndexOf('/'))),
                    (type.access() & 0x0400) != 0, nested, entityPackage,
                    lineage.stream().map(EntityClassLayoutOffline::dotted).toList()));
        }
        if (rows.stream().noneMatch(row -> row.role().equals("monster"))
                || rows.stream().noneMatch(row -> row.role().equals("projectile"))) {
            throw new IllegalStateException("Entity classification cannot resolve the native hierarchy");
        }
        var result = new LinkedHashMap<String, Object>();
        result.put("compiled_classes", production.size());
        result.put("classified", rows.size());
        result.put("roles", counts);
        result.put("top_level_outside_entity_package", outside);
        result.put("classes", rows);
        result.put("unresolved_superclasses", unresolved);
        result.put("scope", "Compiled superclass graph, no class initialization or game startup. "
                + "Roles are not registry counts or boss ranks; nested classes are included. "
                + "Block entities and client visual classes are reported separately.");
        Files.createDirectories(OUTPUT.getParent());
        Files.writeString(OUTPUT, new GsonBuilder().setPrettyPrinting().create().toJson(result) + "\n");
        System.out.println("PASS compiled entity layout: " + production.size() + " classes, "
                + rows.size() + " classified, " + unresolved.size() + " unresolved superclass names");
        System.out.println("Entity roles: " + counts);
        System.out.println("Top-level outside entity package: " + outside);
    }

    public static void main(String[] args) throws IOException {
        var audit = new EntityClassLayoutOffline();
        for (String root : args) audit.index(Path.of(root));
        audit.report();
    }
}
