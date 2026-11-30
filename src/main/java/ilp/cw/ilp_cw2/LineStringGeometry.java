package ilp.cw.ilp_cw2;

import java.math.BigDecimal;

public class LineStringGeometry {
    private double[][] coordinates;
    private String type = "LineString";

    public LineStringGeometry(double[][] coordinates) {
        this.coordinates = coordinates;
    }

    public double[][] getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(double[][] coordinates) {
        this.coordinates = coordinates;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
