package server.model;

public class Employee {
    private String fullName;
    private EmployeeStatus status;
    private String lastExpectedAnswer;

    public Employee(String fullName) {
        this.fullName = fullName;
        this.status = EmployeeStatus.OFFLINE;
    }

    public String getFullName() {
        return fullName;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setStatus(EmployeeStatus status) {
        this.status = status;
    }

    public String getLastExpectedAnswer() {
        return lastExpectedAnswer;
    }

    public void setLastExpectedAnswer(String lastExpectedAnswer) {
        this.lastExpectedAnswer = lastExpectedAnswer;
    }
}
