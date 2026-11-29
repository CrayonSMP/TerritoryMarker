package space.qouve;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcPooledConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import org.bukkit.plugin.java.JavaPlugin;
import space.qouve.commands.TerritoryMarkerCommand;
import space.qouve.commands.sub.CreateSubCommand;
import space.qouve.core.Claim;
import space.qouve.listeners.ClaimListener;
import space.qouve.services.DatabaseExecutor;
import space.qouve.services.SyncClaimList;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TerritoryMarker extends JavaPlugin {

    private static final long AUTO_SAVE_MINUTES = 5;

    private static TerritoryMarker instance;
    public static List<Claim> claims;
    private ConnectionSource connectionSource;
    private DatabaseExecutor database;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        database = new DatabaseExecutor(getLogger());

        try {
            Class.forName("org.mariadb.jdbc.Driver");
            String url = "jdbc:mariadb://" + getConfig().getString("database.host") + ":" + getConfig().getInt("database.port") + "/" + getConfig().getString("database.database");
            String user = getConfig().getString("database.user");
            String password = getConfig().getString("database.password");
            connectionSource = new JdbcPooledConnectionSource(url, user, password);

            TableUtils.createTableIfNotExists(connectionSource, Claim.class);

            Dao<Claim, Integer> claimDao = DaoManager.createDao(connectionSource, Claim.class);
            Claim.dao = claimDao;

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
                        .register(new CreateSubCommand()));
        getServer().getPluginManager().registerEvents(new ClaimListener(), this);

        getServer().getAsyncScheduler().runAtFixedRate(this,
                task -> database.run("auto-save", this::saveAllClaims),
                AUTO_SAVE_MINUTES, AUTO_SAVE_MINUTES, TimeUnit.MINUTES);
    }

    @Override
    public void onDisable() {
        getServer().getAsyncScheduler().cancelTasks(this);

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
}