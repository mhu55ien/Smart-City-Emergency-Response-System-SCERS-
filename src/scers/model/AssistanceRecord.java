package scers.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AssistanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String description;
    private LocalDateTime recordedAt;

    public AssistanceRecord(String recordId, String description) {
        this.recordId = recordId;
        this.description = description;
        this.recordedAt = LocalDateTime.now();
    }

    public AssistanceRecord(String recordId, String description, LocalDateTime recordedAt) {
        this.recordId = recordId;
        this.description = description;
        this.recordedAt = recordedAt;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    @Override
    public String toString() {
        String time = recordedAt != null
                ? recordedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : "N/A";
        return "[" + time + "] " + recordId + ": " + description;
    }
}
