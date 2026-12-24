package server.model;

public enum EmployeeStatus {
    OFFLINE("Не на работе"),
    WORKING("На рабочем месте"),
    ON_LUNCH("На обеде");

    private final String description;

    EmployeeStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
