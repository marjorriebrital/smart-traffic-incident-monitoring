package ph.butuan.smarttraffic.dao;

import ph.butuan.smarttraffic.model.Incident;
import ph.butuan.smarttraffic.model.IncidentSearchCriteria;

import java.util.List;
import java.util.Optional;

public interface IncidentDao {
    Incident create(Incident incident);

    Optional<Incident> findById(long id);

    List<Incident> search(IncidentSearchCriteria criteria);

    void update(Incident incident);

    void deleteById(long id);
}
