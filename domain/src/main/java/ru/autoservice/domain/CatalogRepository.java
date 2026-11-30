package ru.autoservice.domain;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import static ru.autoservice.domain.CatalogException.Reason.CONFLICT;
import static ru.autoservice.domain.CatalogException.Reason.INVALID_INPUT;
import static ru.autoservice.domain.CatalogException.Reason.NOT_FOUND;

public class CatalogRepository {
    private final EntityManager em;

    public CatalogRepository(EntityManager em) {
        this.em = em;
    }

    public List<Car> cars() {
        return em.createQuery("select c from Car c order by c.id", Car.class).getResultList();
    }

    public List<Repair> repairs() {
        return em.createQuery("select r from Repair r join fetch r.car order by r.id", Repair.class)
                 .getResultList();
    }

    public Car car(long id) { return require(Car.class, id, LockModeType.NONE); }
    public Repair repair(long id) { return require(Repair.class, id, LockModeType.NONE); }

    public Car writeCar(Long id, CarData data) {
        Car car = id == null ? new Car() : require(Car.class, id, LockModeType.PESSIMISTIC_WRITE);
        String plate = data.getPlate();
        car.setPlate(required(plate == null ? null : plate.toUpperCase(Locale.ROOT), 20, "Госномер"));
        car.setMake(required(data.getMake(), 80, "Марка"));
        car.setModel(required(data.getModel(), 80, "Модель"));
        car.setOwnerName(required(data.getOwnerName(), 120, "Владелец"));
        try {
            if (id == null) {
                em.persist(car);
            }
            em.flush();
        } catch (PersistenceException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new CatalogException(CONFLICT, "Такой госномер уже зарегистрирован", ex);
                }
            }
            throw ex;
        }
        return car;
    }

    public Repair writeRepair(Long id, RepairData data) {
        if (data.getCarId() == null || data.getStatus() == null) {
            throw new CatalogException(INVALID_INPUT, "Укажите автомобиль и статус заявки");
        }
        String title = required(data.getTitle(), 120, "Работа");
        String description = required(data.getDescription(), 1000, "Описание");
        Car car = require(Car.class, data.getCarId(), LockModeType.PESSIMISTIC_WRITE);
        Repair repair = id == null ? new Repair() : require(Repair.class, id, LockModeType.PESSIMISTIC_WRITE);
        repair.setCar(car);
        repair.setStatus(data.getStatus());
        repair.setTitle(title);
        repair.setDescription(description);
        if (id == null) {
            em.persist(repair);
        }
        em.flush();
        return repair;
    }

    public Car deleteCar(long id) {
        Car car = require(Car.class, id, LockModeType.PESSIMISTIC_WRITE);
        long count = em.createQuery("select count(r) from Repair r where r.car.id = :id", Long.class)
                       .setParameter("id", id).getSingleResult();
        if (count != 0) {
            throw new CatalogException(CONFLICT, "Сначала удалите заявки этого автомобиля");
        }
        em.remove(car);
        em.flush();
        return car;
    }

    public Repair deleteRepair(long id) {
        Repair repair = require(Repair.class, id, LockModeType.PESSIMISTIC_WRITE);
        em.remove(repair);
        em.flush();
        return repair;
    }

    public Repair lockRepair(long id) {
        return require(Repair.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public Car lockCar(long id) {
        return require(Car.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    private <T> T require(Class<T> type, long id, LockModeType lock) {
        T value = em.find(type, id, lock);
        if (value == null) {
            throw new CatalogException(NOT_FOUND, "Запись с идентификатором " + id + " не найдена");
        }
        return value;
    }

    private static String required(String value, int max, String label) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw new CatalogException(INVALID_INPUT,
                "Поле «" + label + "» должно содержать от 1 до " + max + " символов");
        }
        return value.strip();
    }
}
