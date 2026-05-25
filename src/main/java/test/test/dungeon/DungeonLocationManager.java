package test.test.dungeon;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public class DungeonLocationManager {

    private final File file;
    private final FileConfiguration config;

    public DungeonLocationManager(JavaPlugin plugin) {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        this.file = new File(plugin.getDataFolder(), "dungeon-locations.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void setEntrancePortal(Location location) {
        saveLocation("entrance-portal", location);
    }

    public Location getEntrancePortal() {
        return loadLocation("entrance-portal");
    }

    public void setDungeonSpawn(Location location) {
        saveLocation("dungeon-spawn", location);
    }

    public Location getDungeonSpawn() {
        return loadLocation("dungeon-spawn");
    }

    public boolean isNearEntrancePortal(Location location) {
        Location entrance = getEntrancePortal();

        if (entrance == null || location.getWorld() == null || entrance.getWorld() == null) {
            return false;
        }

        if (!location.getWorld().getName().equals(entrance.getWorld().getName())) {
            return false;
        }

        // 지옥문 내부에서 이벤트가 발생하는 위치가 살짝 다를 수 있어서 반경 4블록 허용
        return location.distanceSquared(entrance) <= 16;
    }

    private void saveLocation(String path, Location location) {
        if (location.getWorld() == null) {
            return;
        }

        config.set(path + ".world", location.getWorld().getName());
        config.set(path + ".x", location.getX());
        config.set(path + ".y", location.getY());
        config.set(path + ".z", location.getZ());
        config.set(path + ".yaw", location.getYaw());
        config.set(path + ".pitch", location.getPitch());

        save();
    }

    private Location loadLocation(String path) {
        String worldName = config.getString(path + ".world");

        if (worldName == null) {
            return null;
        }

        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            return null;
        }

        double x = config.getDouble(path + ".x");
        double y = config.getDouble(path + ".y");
        double z = config.getDouble(path + ".z");
        float yaw = (float) config.getDouble(path + ".yaw");
        float pitch = (float) config.getDouble(path + ".pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setReturnSpawn(Location location) {
        saveLocation("return-spawn", location);
    }

    public Location getReturnSpawn() {
        return loadLocation("return-spawn");
    }
}