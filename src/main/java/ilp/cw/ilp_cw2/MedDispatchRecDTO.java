package ilp.cw.ilp_cw2;

import java.time.LocalDate;
import java.time.LocalTime;

public class MedDispatchRecDTO {

    private String id;
    private LocalDate date;
    private LocalTime time;
    private Requirement requirements;
    private Delivery delivery;

    public MedDispatchRecDTO(String id, LocalDate date, LocalTime time, Requirement requirements, Delivery delivery) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.requirements = requirements;
        this.delivery = delivery;
    }

    public MedDispatchRecDTO() {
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

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }
}
