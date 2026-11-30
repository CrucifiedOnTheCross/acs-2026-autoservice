package ru.autoservice.domain;

public enum RepairStatus {
    NEW("Новая"), IN_PROGRESS("В работе"), COMPLETED("Завершена");

    private final String label;

    RepairStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
