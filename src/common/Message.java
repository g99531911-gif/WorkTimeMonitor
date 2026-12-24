package common;

import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private ActionType type;
    private String employeeName;
    private String payload;

    public Message(ActionType type, String employeeName, String payload) {
        this.type = type;
        this.employeeName = employeeName;
        this.payload = payload;
    }

    public ActionType getType() {
        return type;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getPayload() {
        return payload;
    }
}
