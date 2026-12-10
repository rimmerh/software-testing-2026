package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.NotNull;

public class DistanceToDTO {

    @NotNull (message = "Field 'position1' mispelled or missing")
    private Position position1;

    @NotNull (message = "Field 'position2' mispelled or missing")
    private Position position2;

    public DistanceToDTO() {}
    public DistanceToDTO(Position position1, Position position2) {
        this.position1 = position1;
        this.position2 = position2;
    }

    // Getters and setters
    public Position getPosition1() {
        return position1;
    }

    public void setPosition1(Position position1) {
        this.position1 = position1;
    }

    public Position getPosition2() {
        return position2;
    }

    public void setPosition2(Position position2) {
        this.position2 = position2;
    }
}
