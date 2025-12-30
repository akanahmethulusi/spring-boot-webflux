package at.codefabrik.webflux;

import at.codefabrik.webflux.entity.Employee;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;

import java.util.stream.IntStream;

@SpringBootApplication
public class FebFluxMongoDbApplication {

	public static void main(String[] args) {
		SpringApplication.run(FebFluxMongoDbApplication.class, args);
	}
}
