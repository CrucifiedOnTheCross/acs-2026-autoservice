package ru.autoservice.jakarta;

import jakarta.ejb.Stateless;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import java.util.function.Function;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import ru.autoservice.domain.*;

@Stateless
public class CatalogService {
    @PersistenceContext(unitName = "autoservice")
    private EntityManager em;

    @Inject
    private Event<CatalogChange> changes;

    public List<Car> cars() {
        return execute(CatalogRepository::cars);
    }

    public Car car(long id) {
        return execute(repo -> repo.car(id));
    }

    public Car saveCar(Long id, CarData data) {
        return execute(repo -> {
            CarData before = id == null ? null : CarData.from(repo.lockCar(id));
            Car entity = repo.writeCar(id, data);
            changes.fire(new CatalogChange(id == null ? "INSERT" : "UPDATE", "CAR",
                entity.getId(), before, CarData.from(entity)));
            return entity;
        });
    }

    public void deleteCar(long id) {
        execute(repo -> {
            CarData before = CarData.from(repo.deleteCar(id));
            changes.fire(new CatalogChange("DELETE", "CAR", id, before, null));
            return null;
        });
    }

    public List<Repair> repairs() {
        return execute(CatalogRepository::repairs);
    }

    public Repair repair(long id) {
        return execute(repo -> repo.repair(id));
    }

    public Repair saveRepair(Long id, RepairData data) {
        return execute(repo -> {
            RepairData before = id == null ? null : RepairData.from(repo.lockRepair(id));
            Repair entity = repo.writeRepair(id, data);
            changes.fire(new CatalogChange(id == null ? "INSERT" : "UPDATE", "REPAIR",
                entity.getId(), before, RepairData.from(entity)));
            return entity;
        });
    }

    public void deleteRepair(long id) {
        execute(repo -> {
            RepairData before = RepairData.from(repo.deleteRepair(id));
            changes.fire(new CatalogChange("DELETE", "REPAIR", id, before, null));
            return null;
        });
    }

    private <T> T execute(Function<CatalogRepository, T> call) {
        try {
            return call.apply(new CatalogRepository(em));
        } catch (CatalogException ex) {
            throw new CatalogFailure(ex);
        }
    }
}
