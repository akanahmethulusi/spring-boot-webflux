package at.codefabrik.webflux.config;

import at.codefabrik.webflux.entity.Employee;
import at.codefabrik.webflux.repo.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class DataInitializer {
    @Autowired
    private final EmployeeRepository employeeRepository;


    public DataInitializer(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @EventListener(ApplicationStartedEvent.class)
    public void appStart() {
        if( employeeRepository.count().block() == 0) {
            IntStream.range(0, 100)
                    .mapToObj(this::generate)
                    .map(employeeRepository::save)
                    .collect(Collectors.toList())
                    .forEach(item -> item.subscribe(System.out::println, System.out::println));
            //1.Case: if OnSuccess 2.Case zurück Fehler, wenn es in System Fehler
            //andere Screibweise .subsicribe((t)->System.out.println(t), (err)->System.out.println(err))
        }
    }

    private Employee generate(int i){
        return Employee.builder()
                .name("Name" + i)
                .lastName("Lastname" + i)
                .birthDate(LocalDate.now())
                .build();
    }
}
