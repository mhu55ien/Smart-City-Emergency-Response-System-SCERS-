package scers.model;

import java.time.LocalDateTime;

public class AssistanceRecord {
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
}
