package space.qouve;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcPooledConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import org.bukkit.plugin.java.JavaPlugin;
import space.qouve.core.Claim;
import space.qouve.services.SyncClaimList;

import java.util.List;

public class TerritoryMarker extends JavaPlugin {

    private static TerritoryMarker instance;
    public static List<Claim> claims;
    private ConnectionSource connectionSource;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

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
        }
    }

    @Override
    public void onDisable() {
        if (connectionSource != null) {
            try {
                connectionSource.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static TerritoryMarker getInstance() {
        return instance;
    }
}
