# Spring Boot Reactive REST API mit WebFlux und MongoDB

Dieses Projekt ist eine reaktive REST-API, implementiert mit **Spring Boot WebFlux** und einer nicht-blockierenden **MongoDB**-Datenbankanbindung. 
Es nutzt das reaktive Programmiermodell von Project Reactor (Mono und Flux) und läuft in einem Docker-Container.

## Wichtige Hinweise zur reaktiven Umstellung

Bei der Entwicklung einer reaktiven Anwendung müssen alle Komponenten auf den reaktiven Stack abgestimmt sein.  
**Nicht erlaubt**: klassische blockierende Komponenten wie Spring Data JPA, Spring MVC oder der synchrone MongoDB-Treiber.  

**Stattdessen verwenden**:
- `spring-boot-starter-webflux` (statt `spring-boot-starter-web`)
- Reaktiven MongoDB-Treiber (`spring-boot-starter-data-mongodb-reactive`)

## Verwendete Dependencies (pom.xml)

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-mongodb-reactive</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <!-- Test dependencies -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>


Projektstruktur

src/main/java
├── com.codefabrik.webflux
    ├── WeFluxMongoDbApplication.java     # Startklasse
    ├── api
    │   └── EmloyeeController.java        # REST-Endpunkte
    ├── entity
    │   └── Employee.java                 # Document-Entity (Lombok @Data, @Document)
    ├── repository
    │   └── EmloyeeRepository.java        # Erbt von ReactiveMongoRepository<Kunde, String>
    └── config
        └── DataInitializer.java          # Beim Anfang hinzufügt Daten für die Datenbanken



Reaktive Rückgabetypen im Controller

Einzelnes Objekt abrufen (GET /employee/{id})
→ Rückgabetyp: Mono<Employee>
Mono repräsentiert 0 oder 1 Element (asynchron und nicht-blockierend).
Alle Objekte abrufen (GET /employees)
→ Rückgabetyp: Flux<Employee>
Flux repräsentiert 0 bis n Elemente als Stream.

Beispiel im EmployeeController:

@GetMapping("/{id}")
public Mono<Employee> getById(@PathVariable String id) {
    return employeeRepository.findById(id);
}

@GetMapping
public Flux<Employee> getAll() {
    return employeeRepository.findAll();
}


Initiale Daten beim Anwendungsstart einfügen
Es wurden keine separaten Endpunkte zum Anlegen von Daten implementiert. Stattdessen werden beim Start der Anwendung 
100 Beispieldatensätze in die MongoDB-Datenbank eingefügt – aber nur, wenn die Collection noch leer ist.
Dies geschieht in der config/DataInitilaizer mit einem @EventListener(ApplicationStartedEvent.class):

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

Erklärung des reaktiven Datenflusses

IntStream.range(0, 100).map(this::generateEmployee)
→ Erzeugt 100 Kunde-Objekte synchron.
.map(employeeRepository::save)
→ Jeder Kunde wird asynchron in die DB gespeichert. save() liefert ein Mono<Employee>.
"map" sorgt dafür, dass die Monos „aufgeklappt“ und sequentiell verarbeitet werden.
.collectList() → Sammelt alle gespeicherten Kunden in einer Mono<List<Employee>>.
.subscribe() → Startet die gesamte reaktive Kette (ohne subscribe() passiert nichts!).

Die generate-Methode

private Employee generateEmployee(int i){
        return Employee.builder()
                .name("Name" + i)
                .lastName("Lastname" + i)
                .birthDate(LocalDate.now())
                .build();
    }

<img width="1260" height="176" alt="Bildschirmfoto 2025-12-30 um 15 33 55" src="https://github.com/user-attachments/assets/b6168c21-05df-4430-80a9-53d14d68128c" />

Grundlagen von Reactive Streams
Reactive Streams definiert vier zentrale Schnittstellen:

Publisher – Produziert Daten (z. B. Flux und Mono implementieren dies)
Subscriber – Konsumiert Daten
Subscription – Steuert den Datenfluss (Backpressure)
Processor – Kombiniert Publisher und Subscriber

Der Aufruf von .subscribe() verbindet einen Subscriber mit einem Publisher und startet den Datenfluss.
Docker-Unterstützung
Das Projekt enthält ein Dockerfile für den Build eines Containers:

services:
  mongo:
    image: mongo
    ports:
      - '27017:27017'
    command: --serviceExecutor adaptive


Testen der API

Alle Kunden: GET http://localhost:8080/employees
Einzelner Kunde: GET http://localhost:8080/employee/{id}

Die Anwendung läuft vollständig nicht-blockierend und skaliert gut bei hoher Last.


<img width="1106" height="453" alt="Bildschirmfoto 2025-12-30 um 16 05 24" src="https://github.com/user-attachments/assets/73f42c3f-9731-4469-95d5-43e3b0c791fd" />
