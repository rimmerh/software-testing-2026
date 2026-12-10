package ilp.cw.ilp_cw2.EndpointFunctionTests;

import ilp.cw.ilp_cw2.InRegionDTO;
import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.Region;
import ilp.cw.ilp_cw2.controllers.DistanceController;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class InRegionTests {

    private final DistanceController distanceController = new DistanceController();  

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

    @Test
    void inRegionTest(){
        Region region = createTestRegion();
        Position insidePosition = new Position(BigDecimal.ONE, BigDecimal.ONE);

        InRegionDTO dto = new InRegionDTO();
        dto.setRegion(region);
        dto.setPosition(insidePosition);

        assert(distanceController.isInRegion(dto).getBody().equals(true));
    }

    @Test
    void doesNotContainPositionTest(){
        Region region = createTestRegion();
        Position outsidePosition1 = new Position(BigDecimal.valueOf(3), BigDecimal.valueOf(1));
        Position outsidePosition2 = new Position(BigDecimal.valueOf(1), BigDecimal.valueOf(3));
        Position outsidePosition3 = new Position(BigDecimal.valueOf(-1), BigDecimal.valueOf(1));
        Position outsidePosition4 = new Position(BigDecimal.valueOf(1), BigDecimal.valueOf(-1));
        
        InRegionDTO dto = new InRegionDTO();
        dto.setRegion(region);
        dto.setPosition(outsidePosition1);
        assert(distanceController.isInRegion(dto).getBody().equals(false));

        dto.setPosition(outsidePosition2);
        assert(distanceController.isInRegion(dto).getBody().equals(false));

        dto.setPosition(outsidePosition3);
        assert(distanceController.isInRegion(dto).getBody().equals(false));

        dto.setPosition(outsidePosition4);
        assert(distanceController.isInRegion(dto).getBody().equals(false));
    }

    @Test
    void borderlinePositionTest(){
        Region region = createTestRegion();
        Position borderPosition1 = new Position(BigDecimal.ZERO, BigDecimal.ONE);
        Position borderPosition2 = new Position(BigDecimal.TWO, BigDecimal.ONE);
        Position borderPosition3 = new Position(BigDecimal.ONE, BigDecimal.ZERO);
        Position borderPosition4 = new Position(BigDecimal.ONE, BigDecimal.TWO);

        InRegionDTO dto = new InRegionDTO();
        dto.setRegion(region);

        dto.setPosition(borderPosition1);
        assert(distanceController.isInRegion(dto).getBody().equals(true));

        dto.setPosition(borderPosition2);
        assert(distanceController.isInRegion(dto).getBody().equals(true));

        dto.setPosition(borderPosition3);
        assert(distanceController.isInRegion(dto).getBody().equals(true));

        dto.setPosition(borderPosition4);
        assert(distanceController.isInRegion(dto).getBody().equals(true));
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
        InRegionDTO dto = new InRegionDTO();
        dto.setRegion(region);

        // Region has two concave sections either side
        // Both positions are outside the region

        Position outsidePosition1 = new Position(BigDecimal.valueOf(2), BigDecimal.ONE);
        dto.setPosition(outsidePosition1);
        assert(!region.containsPosition(outsidePosition1));

        Position outsidePosition2 = new Position(BigDecimal.ZERO, BigDecimal.ONE);
        dto.setPosition(outsidePosition2);
        assert(!region.containsPosition(outsidePosition2));
    }

}
