package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalTime;

public class MedDispatchRecDTO {

    private String id;
    private LocalDate date;
    private LocalTime time;
    private Requirement requirements;
    private Position destination;
    public MedDispatchRecDTO(String id, LocalDate date, LocalTime time, Requirement requirements, Position destination) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.requirements = requirements;
        this.destination = destination;
    }

    public MedDispatchRecDTO() {}

    @JsonProperty("delivery")
    private void unpackDestination(JsonNode delivery)
    {
        double destinationLng = delivery.path("lng").asDouble();
        double destinationLat = delivery.path("lat").asDouble();
        this.destination = new Position(destinationLng, destinationLat);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Requirement getRequirements() {
        return requirements;
    }

    public void setRequirements(Requirement requirements) {
        this.requirements = requirements;
    }

    public Position getDestination() {
        return destination;
    }

    public void setDestination(Position destination) {
        this.destination = destination;
    }
}
