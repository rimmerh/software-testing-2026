package ilp.cw.ilp_cw2;

import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

public class DroneAvailability {
    private String id;
    private Availability[] availability;

    public Boolean isAvailable(MedDispatchRec[] medDispatchRecs)
    {
        return Arrays.stream(availability).anyMatch(a -> Arrays.stream(medDispatchRecs).allMatch(mdr -> a.availableAt(mdr.getDate(), mdr.getTime())));
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Availability[] getAvailability() {
        return availability;
    }

    public void setAvailability(Availability[] availability) {
        this.availability = availability;
    }
}
