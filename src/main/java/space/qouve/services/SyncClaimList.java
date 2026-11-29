package space.qouve.services;

import com.j256.ormlite.dao.Dao;
import org.bukkit.Bukkit;
import space.qouve.TerritoryMarker;
import space.qouve.core.Claim;

import java.sql.SQLException;
import java.util.concurrent.CopyOnWriteArrayList;

public class SyncClaimList extends CopyOnWriteArrayList<Claim> {

    private final Dao<Claim, Integer> dao;

    public SyncClaimList(Dao<Claim, Integer> dao) throws SQLException {
        this.dao = dao;
        super.addAll(dao.queryForAll());
    }

    @Override
    public boolean add(Claim claim) {
        boolean added = super.add(claim);
        if (added) {
            TerritoryMarker.getInstance().database()
                    .run("create claim", () -> dao.create(claim));
        }
        return added;
    }

    @Override
    public boolean remove(Object o) {
        boolean removed = super.remove(o);
        if (removed && o instanceof Claim claim) {
            TerritoryMarker.getInstance().database()
                    .run("delete claim", () -> dao.delete(claim));
        }
        return removed;
    }
}
