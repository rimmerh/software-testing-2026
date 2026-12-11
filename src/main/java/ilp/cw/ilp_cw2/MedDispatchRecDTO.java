package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.cglib.core.Local;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class MedDispatchRecDTO {

    @NotNull
    private String id;
    @Valid
    @NotNull
    private LocalDate date;
    @Valid
    @NotNull
    private LocalTime time;
    @Valid
    @NotNull
    private Requirement requirements;
    @Valid
    @NotNull
    @JsonProperty("delivery")
    private Position destination;
    public MedDispatchRecDTO(String id, LocalDate date, LocalTime time, Requirement requirements, Position destination) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.requirements = requirements;
        this.destination = destination;
    }
    public MedDispatchRecDTO() {}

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
