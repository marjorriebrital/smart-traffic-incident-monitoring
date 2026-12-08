package ph.butuan.smarttraffic.model;

import java.time.LocalDate;

public final class ActivityLogSearchCriteria {
    private final String searchText;
    private final String action;
    private final LocalDate fromDate;
    private final LocalDate toDate;

    public ActivityLogSearchCriteria(String searchText, String action, LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date must not be after end date.");
        }
        this.searchText = searchText == null ? "" : searchText.trim();
        this.action = action == null || action.isBlank() ? "" : action.trim();
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public static ActivityLogSearchCriteria all() {
        return new ActivityLogSearchCriteria("", "", null, null);
    }

    public String getSearchText() {
        return searchText;
    }

    public String getAction() {
        return action;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }
}
