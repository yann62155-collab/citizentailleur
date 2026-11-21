package fr.citizen.tailleur.zone;

import fr.citizen.tailleur.CitizenTailleur;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;

/** Zones de tailleur, sauvegardées dans le monde (data/citizentailleur.dat). */
public class ZoneData extends SavedData {

    public record Zone(String name, String dimension, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        public static Zone of(String name, String dimension, BlockPos a, BlockPos b) {
            return new Zone(name, dimension,
                    Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                    Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
        }

        public boolean contains(String dim, BlockPos p) {
            return dimension.equals(dim)
                    && p.getX() >= minX && p.getX() <= maxX
                    && p.getY() >= minY && p.getY() <= maxY
                    && p.getZ() >= minZ && p.getZ() <= maxZ;
        }

        public String describe() {
            return name + " [" + dimension + "] (" + minX + " " + minY + " " + minZ + ") → (" + maxX + " " + maxY + " " + maxZ + ")";
        }
    }

    private static final SavedData.Factory<ZoneData> FACTORY =
            new SavedData.Factory<>(ZoneData::new, ZoneData::load, null);

    private final Map<String, Zone> zones = new LinkedHashMap<>();

    public static ZoneData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, CitizenTailleur.MODID);
    }

    public Map<String, Zone> all() {
        return zones;
    }

    public void put(Zone z) {
        zones.put(z.name().toLowerCase(), z);
        setDirty();
    }

    public boolean remove(String name) {
        boolean had = zones.remove(name.toLowerCase()) != null;
        if (had) setDirty();
        return had;
    }

    public Zone find(String dim, BlockPos pos) {
        for (Zone z : zones.values()) if (z.contains(dim, pos)) return z;
        return null;
    }

    private static ZoneData load(CompoundTag tag, HolderLookup.Provider registries) {
        ZoneData data = new ZoneData();
        ListTag list = tag.getList("zones", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            data.zones.put(c.getString("name").toLowerCase(), new Zone(c.getString("name"), c.getString("dim"),
                    c.getInt("x1"), c.getInt("y1"), c.getInt("z1"), c.getInt("x2"), c.getInt("y2"), c.getInt("z2")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Zone z : zones.values()) {
            CompoundTag c = new CompoundTag();
            c.putString("name", z.name());
            c.putString("dim", z.dimension());
            c.putInt("x1", z.minX());
            c.putInt("y1", z.minY());
            c.putInt("z1", z.minZ());
            c.putInt("x2", z.maxX());
            c.putInt("y2", z.maxY());
            c.putInt("z2", z.maxZ());
            list.add(c);
        }
        tag.put("zones", list);
        return tag;
    }
}
