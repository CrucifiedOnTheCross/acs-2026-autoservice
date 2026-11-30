package ru.autoservice.jakarta;

import ru.autoservice.domain.RepairData;
import ru.autoservice.domain.RepairStatus;

public record CatalogChange(String operation, String entityType, long entityId, Object before, Object after) {
    public boolean repairCompleted() {
        return after instanceof RepairData repair
            && repair.getStatus() == RepairStatus.COMPLETED
            && (!(before instanceof RepairData previous) || previous.getStatus() != RepairStatus.COMPLETED);
    }
}
