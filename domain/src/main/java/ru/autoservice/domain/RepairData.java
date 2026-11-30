package ru.autoservice.domain;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "repair")
@XmlAccessorType(XmlAccessType.FIELD)
public class RepairData {
    private Long id;
    private Long carId;
    private String title;
    private String description;
    private RepairStatus status;

    public static RepairData from(Repair entity) {
        RepairData data = new RepairData();
        data.id = entity.getId();
        data.carId = entity.getCar().getId();
        data.title = entity.getTitle();
        data.description = entity.getDescription();
        data.status = entity.getStatus();
        return data;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public RepairStatus getStatus() { return status; }
    public void setStatus(RepairStatus status) { this.status = status; }
}
