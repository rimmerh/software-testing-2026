package ilp.cw.ilp_cw2;

public class DroneDTO {
    private String name;
    private String id;
    private CapabilityList capability;
    public DroneDTO(String name, String id, CapabilityList capability) {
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public CapabilityList getCapability() {
        return capability;
    }

    public void setCapability(CapabilityList capabilities) {
        this.capability = capabilities;
    }
}
