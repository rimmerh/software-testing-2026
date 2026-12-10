package ilp.cw.ilp_cw2.EndpointFunctionTests;

import ilp.cw.ilp_cw2.DistanceToDTO;
import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.controllers.DistanceController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

public class CloseToTests {
    
    private final DistanceController distanceController = new DistanceController();
    
    @Test
    void closeDistanceTest() {
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.ZERO, BigDecimal.valueOf(0.0001));
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p1);
        dto.setPosition2(p2);

        ResponseEntity<?> response = distanceController.closeTo(dto);
        assert(response.getBody().equals(true));
        assert(response.getStatusCode().is2xxSuccessful());
    }
    @Test
    void notCloseDistanceTest() {
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.ONE, BigDecimal.ONE);
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p1);
        dto.setPosition2(p2);

        ResponseEntity<?> response = distanceController.closeTo(dto);
        assert(response.getBody().equals(false));
        assert(response.getStatusCode().is2xxSuccessful());
    }
    @Test
    void zeroDistanceCheck() {
        Position p = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p);
        dto.setPosition2(p);

        ResponseEntity<?> response = distanceController.closeTo(dto);
        assert(response.getBody().equals(true));
        assert(response.getStatusCode().is2xxSuccessful());
    }
}