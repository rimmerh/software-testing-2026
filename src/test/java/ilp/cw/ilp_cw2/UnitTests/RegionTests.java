package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.Region;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class RegionTests {

    // Helper function for creating a 2x2 square region
    private Region createTestRegion() {
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TWO, BigDecimal.ZERO);
        Position p3 = new Position(BigDecimal.TWO, BigDecimal.TWO);
        Position p4 = new Position(BigDecimal.ZERO, BigDecimal.TWO);
        Position p5 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);

        Position[] positions = {p1, p2, p3, p4, p5};
        return new Region(positions);
    }


    /

    @Test
    void createRegionTest(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TWO, BigDecimal.ZERO);
        Position p3 = new Position(BigDecimal.TWO, BigDecimal.TWO);
        Position p4 = new Position(BigDecimal.ZERO, BigDecimal.TWO);
        Position p5 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);

        Position[] positions = {p1, p2, p3, p4, p5};
        Region region = new Region(positions);
        
        assert(region.getVertices().length == 5);
        assert(region.getVertices()[0] == p1);
        assert(region.getVertices()[1] == p2);
        assert(region.getVertices()[2] == p3);
        assert(region.getVertices()[3] == p4);
        assert(region.getVertices()[4] == p5);
    }

    @Test
    void isRegionCompleteTest(){
        Region region = createTestRegion();
        assert(region.isRegionComplete());
    }

    @Test
    void incompleteRegionTest(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TWO, BigDecimal.ZERO);
        Position p3 = new Position(BigDecimal.TWO, BigDecimal.TWO);
        Position p4 = new Position(BigDecimal.ZERO, BigDecimal.TWO);

        Position[] positions = {p1, p2, p3, p4};
        Region region = new Region(positions);

        assert(!region.isRegionComplete());
    }

    @Test
    void containsPositionTest(){
        Region region = createTestRegion();
        Position insidePosition = new Position(BigDecimal.ONE, BigDecimal.ONE);

        assert(region.containsPosition(insidePosition));
    }

    @Test
    void doesNotContainPositionTest(){
        Region region = createTestRegion();
        Position outsidePosition1 = new Position(BigDecimal.valueOf(3), BigDecimal.valueOf(1));
        Position outsidePosition2 = new Position(BigDecimal.valueOf(1), BigDecimal.valueOf(3));
        Position outsidePosition3 = new Position(BigDecimal.valueOf(-1), BigDecimal.valueOf(1));
        Position outsidePosition4 = new Position(BigDecimal.valueOf(1), BigDecimal.valueOf(-1));

        assert(!region.containsPosition(outsidePosition1));
        assert(!region.containsPosition(outsidePosition2));
        assert(!region.containsPosition(outsidePosition3));
        assert(!region.containsPosition(outsidePosition4));
    }

    @Test
    void borderlinePositionTest(){
        Region region = createTestRegion();
        Position borderPosition1 = new Position(BigDecimal.ZERO, BigDecimal.ONE);
        Position borderPosition2 = new Position(BigDecimal.TWO, BigDecimal.ONE);
        Position borderPosition3 = new Position(BigDecimal.ONE, BigDecimal.ZERO);
        Position borderPosition4 = new Position(BigDecimal.ONE, BigDecimal.TWO);

        assert(region.containsPosition(borderPosition1));
        assert(region.containsPosition(borderPosition2));
        assert(region.containsPosition(borderPosition3));
        assert(region.containsPosition(borderPosition4));
    }

    @Test
    void concaveRegionTest(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TWO, BigDecimal.ZERO);
        Position p3 = new Position(BigDecimal.valueOf(1.5), BigDecimal.ONE);
        Position p4 = new Position(BigDecimal.TWO, BigDecimal.TWO);
        Position p5 = new Position(BigDecimal.ZERO, BigDecimal.TWO);
        Position p6 = new Position(BigDecimal.valueOf(0.5), BigDecimal.ONE);
        Position p7 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);

        Position[] positions = {p1, p2, p3, p4, p5, p6, p7};
        Region region = new Region(positions);

        // Region has two concave sections either side
        // Both positions are outside the region

        Position outsidePosition1 = new Position(BigDecimal.valueOf(2), BigDecimal.ONE);
        Position outsidePosition2 = new Position(BigDecimal.ZERO, BigDecimal.ONE);

        assert(!region.containsPosition(outsidePosition1));
        assert(!region.containsPosition(outsidePosition2));
    }
}
