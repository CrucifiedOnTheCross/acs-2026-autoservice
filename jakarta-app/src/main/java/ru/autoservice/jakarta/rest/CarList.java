package ru.autoservice.jakarta.rest;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import ru.autoservice.domain.CarData;

@XmlRootElement(name = "cars")
@XmlAccessorType(XmlAccessType.FIELD)
public class CarList {
    @XmlElement(name = "car")
    private List<CarData> items = new ArrayList<>();

    public CarList() {}

    public CarList(List<CarData> items) {
        this.items = new ArrayList<>(items);
    }

    public List<CarData> getItems() { return items; }
}
