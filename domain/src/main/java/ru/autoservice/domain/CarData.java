package ru.autoservice.domain;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}
