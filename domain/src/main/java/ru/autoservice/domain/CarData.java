package ru.autoservice.domain;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@XmlRootElement(name = "car")
@XmlAccessorType(XmlAccessType.FIELD)
public class CarData {
    private Long id;
    private String plate;
    private String make;
    private String model;
    private String ownerName;

    public static CarData from(Car entity) {
        CarData data = new CarData();
        data.id = entity.getId();
        data.plate = entity.getPlate();
        data.make = entity.getMake();
        data.model = entity.getModel();
        data.ownerName = entity.getOwnerName();
        return data;
    }
}
