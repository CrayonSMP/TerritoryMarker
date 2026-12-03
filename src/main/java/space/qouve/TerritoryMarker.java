package space.qouve;

import com.github.retrooper.packetevents.PacketEvents;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcPooledConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.java.JavaPlugin;
import space.qouve.behavior.AbstractBehavior;
import space.qouve.behavior.Behaviors;
import space.qouve.commands.TerritoryMarkerCommand;
import space.qouve.commands.sub.*;
import space.qouve.config.Settings;
import space.qouve.core.Claim;
import space.qouve.services.ClaimService;
import space.qouve.services.DatabaseExecutor;
import space.qouve.services.GriefTimeScheduler;
import space.qouve.services.SyncClaimList;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TerritoryMarker extends JavaPlugin {

    private static TerritoryMarker instance;
    public static List<Claim> claims;
    private ConnectionSource connectionSource;
    private DatabaseExecutor database;
    private GriefTimeScheduler griefTimeScheduler;
    public ClaimService claimService;
    private ScheduledTask autoSaveTask;

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        database = new DatabaseExecutor(getLogger());
        PacketEvents.getAPI().init();

        try {
            Class.forName("org.mariadb.jdbc.Driver");
            String url = "jdbc:mariadb://" + getConfig().getString("database.host") + ":" + getConfig().getInt("database.port") + "/" + getConfig().getString("database.database");
            String user = getConfig().getString("database.user");
            String password = getConfig().getString("database.password");
            connectionSource = new JdbcPooledConnectionSource(url, user, password);

            TableUtils.createTableIfNotExists(connectionSource, Claim.class);

            Dao<Claim, Integer> claimDao = DaoManager.createDao(connectionSource, Claim.class);
            Claim.dao = claimDao;

            claimService = new ClaimService();
            AbstractBehavior.setClaimService(claimService);

            claims = new SyncClaimList(claimDao);

            getLogger().info("TerritoryMarker enabled! " + claims.size() + " Claims loaded.");
        } catch (Exception e) {
            getLogger().severe("Database-Error on start: " + e.getMessage());
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        registerCommand("tm", "TerritoryMarker commands", List.of("territorymarker"),
                new TerritoryMarkerCommand()
                        .register(new CreateSubCommand(claimService))
                        .register(new BehaviorSubCommand(claimService))
                        .register(new InfoSubCommand(claimService))
                        .register(new ChangeRadiusSubCommand(claimService))
                        .register(new DeleteSubCommand(claimService))
                        .register(new ChangeColorSubCommand())
                        .register(new GriefSubCommand())
                        .register(new ReloadSubCommand()));

        scheduleAutoSave();

        for (Behaviors entry : Behaviors.values()) {
            getServer().getPluginManager().registerEvents(entry.get(), this);
        }

        claims.forEach(claim -> {
            claim.getBehaviors().forEach(behavior -> {
                behavior.onBehaviorEnable(claim);
            });
        });

        griefTimeScheduler = new GriefTimeScheduler(this);
        griefTimeScheduler.start();
    }

    private void scheduleAutoSave() {
        if (autoSaveTask != null) autoSaveTask.cancel();
        long minutes = Settings.autoSaveMinutes();
        autoSaveTask = getServer().getAsyncScheduler().runAtFixedRate(this,
                task -> database.run("auto-save", this::saveAllClaims),
                minutes, minutes, TimeUnit.MINUTES);
    }

    public void reloadSettings() {
        reloadConfig();
        scheduleAutoSave();
        if (griefTimeScheduler != null) griefTimeScheduler.reload();
        for (Behaviors behavior : Behaviors.values()) behavior.get().onConfigReload();
    }

    @Override
    public void onDisable() {
        getServer().getAsyncScheduler().cancelTasks(this);
        if (griefTimeScheduler != null) griefTimeScheduler.stop();

        if (claims != null) {
            claims.forEach(claim -> claim.getBehaviors()
                    .forEach(behavior -> behavior.onBehaviorDisable(claim)));
        }

        PacketEvents.getAPI().terminate();

        if (database != null) {
            if (claims != null) database.run("final save", this::saveAllClaims);
            database.shutdown();
        }

        if (connectionSource != null) {
            try {
                connectionSource.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (claims != null) claims.clear();
    }

    private void saveAllClaims() throws SQLException {
        for (Claim claim : claims) {
            Claim.dao.update(claim);
        }
    }

    public DatabaseExecutor database() {
        return database;
    }

    public static TerritoryMarker getInstance() {
        return instance;
    }

    public GriefTimeScheduler getGriefTimeScheduler() {
        return griefTimeScheduler;
    }
}