package ph.butuan.smarttraffic.model;

import ph.butuan.smarttraffic.model.enums.IncidentStatus;
import ph.butuan.smarttraffic.model.enums.IncidentType;

import java.time.LocalDate;

public final class IncidentSearchCriteria {
    private final String searchText;
    private final IncidentType type;
    private final IncidentStatus status;
    private final LocalDate fromDate;
    private final LocalDate toDate;

    public IncidentSearchCriteria(String searchText, IncidentType type, IncidentStatus status,
                                  LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date must not be after end date.");
        }
        this.searchText = searchText == null ? "" : searchText.trim();
        this.type = type;
        this.status = status;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public static IncidentSearchCriteria all() {
        return new IncidentSearchCriteria("", null, null, null, null);
    }

    public String getSearchText() {
        return searchText;
    }

    public IncidentType getType() {
        return type;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }
}
