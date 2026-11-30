package ru.autoservice.jakarta.rest;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import ru.autoservice.domain.RepairData;

@XmlRootElement(name = "repairs")
@XmlAccessorType(XmlAccessType.FIELD)
public class RepairList {
    @XmlElement(name = "repair")
    private List<RepairData> items = new ArrayList<>();

    public RepairList() {}

    public RepairList(List<RepairData> items) {
        this.items = new ArrayList<>(items);
    }

    public List<RepairData> getItems() { return items; }
}
