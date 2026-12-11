package ilp.cw.ilp_cw2;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class Position {

    @Min (value = -180)
    @Max (value = 180)
    @NotNull
    private BigDecimal lng;
    @Min (value = -90)
    @Max (value = 90)
    @NotNull
    private BigDecimal lat;
    private final MathContext mc = new MathContext(10); // Set precision to 10 digits
    private final BigDecimal closeBoundary = BigDecimal.valueOf(0.00015);

    public Position(BigDecimal lng, BigDecimal lat) {
        this.lng = lng;
        this.lat = lat;
    }
    public Position(double lng, double lat) {
        this.lng = BigDecimal.valueOf(lng);
        this.lat = BigDecimal.valueOf(lat);
    }
    public Position(Location location)
    {
        this.lng = location.getLng();
        this.lat = location.getLat();
    }
    public Position () {}

    // Getters and setters
    public BigDecimal getLng() {
        return lng;
    }

    public void setLng(BigDecimal lng) {
        this.lng = lng;
    }

    public BigDecimal getLat() {
        return lat;
    }

    public void setLat(BigDecimal lat) {
        this.lat = lat;
    }

    public BigDecimal distanceTo(Position other) {
        
        BigDecimal latDiff = this.lat.subtract(other.lat);
        BigDecimal lngDiff = this.lng.subtract(other.lng);
        return (latDiff.pow(2).add(lngDiff.pow(2))).sqrt(mc);
    }

    public boolean isCloseTo(Position other)
    {
        BigDecimal distance = this.distanceTo(other);
        return distance.compareTo(closeBoundary) < 0;
    }

    public Position nextPosition(double angle) {
        return nextPosition(angle, closeBoundary);
    }
    public Position nextPosition(double angle, BigDecimal distance) {
        
        double rads = Math.toRadians(angle); // Convert to bearing and then radians
        BigDecimal vertical = BigDecimal.valueOf(Math.cos(rads)).multiply(distance);
        BigDecimal horizontal = BigDecimal.valueOf(Math.sin(rads)).multiply(distance);

        return new Position(this.lng.add(horizontal).setScale(14, RoundingMode.HALF_EVEN).stripTrailingZeros(), this.lat.add(vertical).setScale(14, RoundingMode.HALF_EVEN).stripTrailingZeros());
    }

    public Boolean matches(Position p)
    {
        return (p.getLng().compareTo(this.lng) == 0) && (p.getLat().compareTo(this.lat) == 0);
    }

    @Override
    public String toString(){
        return "(" + lng + ", " + lat + ")";
    }
}
