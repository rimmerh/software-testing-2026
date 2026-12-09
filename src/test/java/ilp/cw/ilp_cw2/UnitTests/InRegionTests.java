package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.Region;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class InRegionTests {

    // Build convex region
    // Build concave region
    // (don't worry about incomplete regions yet)

    // Test corners
    // Test midpoints of each line
    // Points inside and outside region (incl. concave areas)

    // Triangle
    private static final Region triangleRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(1, 2),
            new Position(2, 0),
            new Position(0, 0)
    });

    // Square
    private static final Region squareRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(4, 0),
            new Position(4, 4),
            new Position(0, 4),
            new Position(0, 0)
    });

    // Hexagon
    private static final Region hexagonRegion = new Region(new Position[]{
            new Position(1, 0),
            new Position(3, 0),
            new Position(4, 2),
            new Position(3, 4),
            new Position(1, 4),
            new Position(0, 2),
            new Position(1, 0)
    });

    // Irregular quadrilateral
    private static final Region irregularRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(5, 1),
            new Position(3, 4),
            new Position(-2, 2),
            new Position(0, 0)
    });

    // Capital I: bars 6 wide x 2 tall, stem 2 wide, overall 6 x 8
    // Concave notches: left (x 0-2, y 2-6) and right (x 4-6, y 2-6)
    private static final Region concaveRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(6, 0),
            new Position(6, 2),
            new Position(4, 2),   // bottom of right notch
            new Position(4, 6),   // top of right notch
            new Position(6, 6),
            new Position(6, 8),
            new Position(0, 8),
            new Position(0, 6),
            new Position(2, 6),   // top of left notch
            new Position(2, 2),   // bottom of left notch
            new Position(0, 2),
            new Position(0, 0)
    });

    // Square C: 6x6 outer, walls 1 thick, 4x4 hollow centre,
    // 0.2-unit opening in the right wall
    private static final Region almostEnclosedRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(6, 0),
            new Position(6, 2.9),   // bottom edge of opening
            new Position(5, 2.9),
            new Position(5, 1),
            new Position(1, 1),   // inner bottom-left corner
            new Position(1, 5),   // inner top-left corner
            new Position(5, 5),
            new Position(5, 3.1),
            new Position(6, 3.1),   // top edge of opening
            new Position(6, 6),
            new Position(0, 6),
            new Position(0, 0)
    });
}