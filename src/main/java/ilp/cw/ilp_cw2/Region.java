package ilp.cw.ilp_cw2;

import java.math.BigDecimal;
import java.util.Arrays;

public class Region {
    
    private String name;
    private Position[] vertices;

    public Region() {}
    public Region(Position[] vertices) {
        this.vertices = vertices;
    }

    public Region(RestrictedAreaDTO restrictedAreaDTO)
    {
        name = restrictedAreaDTO.getName();
        vertices = Arrays.stream(restrictedAreaDTO.getVertices()).map(Position::new).toArray(Position[]::new);
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Position[] getVertices() {
        return vertices;
    }

    public void setVertices(Position[] vertices) {
        this.vertices = vertices;
    }

    public boolean isRegionComplete()
    {
        Position start = Arrays.stream(this.vertices).toList().getFirst();
        Position end = Arrays.stream(this.vertices).toList().getLast();

        return (start.matches(end));
    }

    public boolean containsPosition(Position p)
    {
        // Latitude = y
        // Longitude = x

        BigDecimal maxLng = BigDecimal.ZERO;
        Line[] lines = new Line[vertices.length - 1];

        for (int i = 0; i < vertices.length - 1; i++) {
            if (vertices[i].getLng().compareTo(maxLng) == 1) {maxLng = vertices[i].getLng();}
            lines[i] = new Line(vertices[i], vertices[i + 1]);
        }

        Position endOfRay = new Position(maxLng.add(BigDecimal.ONE), p.getLat());
        Line ray = new Line(p, endOfRay);

        // Ray casting method for checking if the region contains the position
        // Even number of intersections = outside
        // Odd number of intersections = inside

        // First check for a borderline case
        // If the position is examined to be on any of the region's edges, we count this as inside

        double[] positionCoords = new double[]{p.getLng().doubleValue(), p.getLat().doubleValue()};
        for (Line l: lines) {
            
            double[] e1 = new double[]{l.getPosition1().getLng().doubleValue(), l.getPosition1().getLat().doubleValue()};
            double[] e2 = new double[]{l.getPosition2().getLng().doubleValue(), l.getPosition2().getLat().doubleValue()};

            if (l.pointOnSegment(e1, e2, positionCoords) && l.orientation(e1, e2, positionCoords) == 0)
            {
                return true;
            }
        }

        // Otherwise, ray casting is used

        int intersections = 0;
        for (Line l: lines) {
            if (l.intersectsWithLine(ray)) {intersections++;}
        }

        return intersections % 2 == 1;
    }
}
