package ru.autoservice.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import ru.autoservice.domain.Car;

@SpringBootApplication
@EntityScan(basePackageClasses = Car.class)
public class AutoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutoServiceApplication.class, args);
    }
}
