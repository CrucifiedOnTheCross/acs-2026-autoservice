package ru.autoservice.domain;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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
}
