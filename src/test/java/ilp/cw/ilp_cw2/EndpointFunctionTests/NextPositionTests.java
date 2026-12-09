package ilp.cw.ilp_cw2.EndpointFunctionTests;

import com.fasterxml.jackson.core.JsonProcessingException;
import ilp.cw.ilp_cw2.NextPositionDTO;
import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.controllers.DistanceController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

public class NextPositionTests {
    
    private final DistanceController distanceController = new DistanceController();
    @Test
    void moveNorthTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(0);

        String expectedJson = "{\"lng\":0,\"lat\":0.00015}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveNorthTest360() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(360);
        String expectedJson = "{\"lng\":0,\"lat\":0.00015}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveNorthEastTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(45);
        String expectedJson = "{\"lng\":0.00010606601718,\"lat\":0.00010606601718}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveEastTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(90);
        String expectedJson = "{\"lng\":0.00015,\"lat\":0}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveSouthEastTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(135);
        String expectedJson = "{\"lng\":0.00010606601718,\"lat\":-0.00010606601718}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveSouthTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(180);
        String expectedJson = "{\"lng\":0,\"lat\":-0.00015}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveSouthWest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(225);
        String expectedJson = "{\"lng\":-0.00010606601718,\"lat\":-0.00010606601718}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveWestTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(270);
        String expectedJson = "{\"lng\":-0.00015,\"lat\":0}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
    @Test
    void moveNorthWestTest() throws JsonProcessingException {
        NextPositionDTO dto = new NextPositionDTO();
        dto.setStart(new Position(BigDecimal.ZERO, BigDecimal.ZERO));
        dto.setAngle(315);
        String expectedJson = "{\"lng\":-0.00010606601718,\"lat\":0.00010606601718}";

        ResponseEntity<?> result = distanceController.nextPosition(dto);
        assert(expectedJson.equals(result.getBody().toString()));
    }
}


