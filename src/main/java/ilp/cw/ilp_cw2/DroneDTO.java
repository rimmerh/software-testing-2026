package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class DroneDTO {
    @NotBlank
    private String name;
    @Positive
    private int id;
    private CapabilityList capability;
    public DroneDTO(String name, int id, CapabilityList capability) {
        this.name = name;
        this.id = id;
        this.capability = capability;
    }

    // Default Jackson constructor
    public DroneDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public CapabilityList getCapability() {
        return capability;
    }
    public void setCapability(CapabilityList capabilities) {
        this.capability = capabilities;
    }
}
