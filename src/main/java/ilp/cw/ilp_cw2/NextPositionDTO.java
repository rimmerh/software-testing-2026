package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class NextPositionDTO {
    
    @NotNull (message = "Field 'start' mispelled or missing")
    private Position start;

    @NotNull (message = "Field 'angle' mispelled or missing")
    @Min(value = 0)
    @Max(value = 360)
    private double angle;

    // Getters and setters
    public Position getStart() {
        return start;
    }

    public void setStart(Position currentPosition) {
        this.start = currentPosition;
    }

    public double getAngle() {
        return angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }
}
