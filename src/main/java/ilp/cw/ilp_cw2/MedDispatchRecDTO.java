package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.cglib.core.Local;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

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
    @JsonProperty("requirements")
    private Requirement requirements;
    @Valid
    @NotNull
    @JsonProperty("delivery")
    private Position destination;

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

    public Position getDestination() {
        return destination;
    }
    public List<Query> accessQueries() { return requirements.accessQueries(); }

    public Boolean getCooling() {
        return requirements.getCooling();
    }

    public Boolean getHeating() {
        return requirements.getHeating();
    }

    public double getCapacity() {
        return requirements.getCapacity();
    }

    public double getMaxCost() { return requirements.getMaxCost(); }
}
