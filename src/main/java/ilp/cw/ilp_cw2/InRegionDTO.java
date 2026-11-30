package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.NotNull;

public class InRegionDTO {

    @NotNull (message = "Field 'position' mispelled or missing")
    private Position position;

    @NotNull (message = "Field 'region' mispelled or missing")
    private Region region;

    // Getters and setters
    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }
}
