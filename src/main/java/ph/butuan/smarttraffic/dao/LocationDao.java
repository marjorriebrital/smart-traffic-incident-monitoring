package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.model.Location;

import java.util.List;

public interface LocationDao {
    List<Location> findAll();

    Location create(Location location);

    void update(Location location);

    void deleteById(long id);
}
