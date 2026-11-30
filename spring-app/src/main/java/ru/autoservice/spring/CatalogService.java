package ru.autoservice.spring;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import ru.autoservice.domain.*;

@Service
@Transactional
public class CatalogService {
    @PersistenceContext
    private EntityManager em;

    public List<Car> cars() {
        return repository().cars();
    }

    public Car car(long id) {
        return repository().car(id);
    }

    public Car saveCar(Long id, CarData data) {
        return repository().writeCar(id, data);
    }

    public void deleteCar(long id) {
        repository().deleteCar(id);
    }

    public List<Repair> repairs() {
        return repository().repairs();
    }

    public Repair repair(long id) {
        return repository().repair(id);
    }

    public Repair saveRepair(Long id, RepairData data) {
        return repository().writeRepair(id, data);
    }

    public void deleteRepair(long id) {
        repository().deleteRepair(id);
    }

    private CatalogRepository repository() {
        return new CatalogRepository(em);
    }
}
