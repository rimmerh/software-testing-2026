package ilp.cw.ilp_cw2.SystemTests;

import com.fasterxml.jackson.databind.JsonNode;
import ilp.cw.ilp_cw2.*;
import ilp.cw.ilp_cw2.UnitTests.InRegionTests;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveInRegionTests {
    @Autowired
    private TestRestTemplate rest;

    // Define the endpoint URL here
    private static final String ENDPOINT = "/api/v1/isInRegion";

    // Holds the region name, the Region object, the test point, and the expected boolean
    record RegionCase(String regionName, Region region, Position point, boolean expected, String label) {}

    // ---------- Dynamic CSV Loading ----------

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
    private static final Region iShapedRegion = new Region(new Position[]{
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
    // 1-unit opening in the right wall
    private static final Region almostEnclosedRegion = new Region(new Position[]{
            new Position(0, 0),
            new Position(6, 0),
            new Position(6, 2.5),   // bottom edge of opening
            new Position(5, 2.5),
            new Position(5, 1),
            new Position(1, 1),   // inner bottom-left corner
            new Position(1, 5),   // inner top-left corner
            new Position(5, 5),
            new Position(5, 3.5),
            new Position(6, 3.5),   // top edge of opening
            new Position(6, 6),
            new Position(0, 6),
            new Position(0, 0)
    });
    private static final Region incompleteRegionSquare = new Region(new Position[]{
            new Position(0, 0),
            new Position(4, 0),
            new Position(4, 4),
            new Position(0, 4),
    });
    private static final Region singlePointRegion = new Region(new Position[]{
            new Position(0,0)
    });
    private static final Region bowtieRegion = new Region(new Position[]{
            new Position(0,0),
            new Position(3,-1),
            new Position(3,1),
            new Position(0,0),
            new Position(-3, -1),
            new Position(-3, 1)
    });
    private static final Region[] completeRegions = new Region[] {
            triangleRegion,
            squareRegion,
            hexagonRegion,
            irregularRegion,
            iShapedRegion,
            almostEnclosedRegion
    };
    private static final Region[] incompleteRegions = new Region[]{
            incompleteRegionSquare,
            singlePointRegion,
            bowtieRegion
    };
    private enum Expected { INSIDE, OUTSIDE, BORDER };

    private boolean callEndpoint(Region r, Position p) {
        InRegionDTO dto = new InRegionDTO();
        dto.setRegion(r);
        dto.setPosition(p);
        var body = dto;
        ResponseEntity<JsonNode> resp = rest.postForEntity(ENDPOINT, body, JsonNode.class);
        JsonNode node = resp.getBody();

        assertNotNull(node, "endpoint should return a body");
        assertEquals(HttpStatus.OK, resp.getStatusCode(),
                () -> "Expected 200 OK, but got: " + resp.getStatusCode() + " body=" + node);

        if (node.isBoolean()) {
            return node.asBoolean();
        } else if (node.isTextual()) {
            fail("Endpoint returned 200 OK but body was a string: '" + node.asText() + "'");
        } else {
            fail("Expected a boolean, but got: " + node.getNodeType() + " (" + node + ")");
        }
        return false;
    }
    private static void check(Region region, String label, double x, double y, boolean expected) {
        assertEquals(expected, region.containsPosition(new Position(x, y)), label);
    }

    @ParameterizedTest
    @FieldSource("completeRegions")
    void regionIsComplete(Region region){
        assert(region.isRegionComplete());
    }

    @ParameterizedTest
    @FieldSource("incompleteRegions")
    void regionIsNotComplete(Region region) { assert(!region.isRegionComplete()); }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/triangle.csv", numLinesToSkip = 1)
    void triangleContainsPosition(String label, double x, double y, Expected expected) {
        check(triangleRegion, label, x, y, callEndpoint(triangleRegion, new Position(x, y)));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/square.csv", numLinesToSkip = 1)
    void squareContainsPosition(String label, double x, double y, Expected expected) {
        check(squareRegion, label, x, y, callEndpoint(squareRegion, new Position(x, y)));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/hexagon.csv", numLinesToSkip = 1)
    void hexagonContainsPosition(String label, double x, double y, Expected expected) {
        check(hexagonRegion, label, x, y, callEndpoint(hexagonRegion, new Position(x, y)));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/irregular.csv", numLinesToSkip = 1)
    void irregularContainsPosition(String label, double x, double y, Expected expected) {
        check(irregularRegion, label, x, y, callEndpoint(irregularRegion, new Position(x, y)));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/iShapedPolygon.csv", numLinesToSkip = 1)
    void iShapeContainsPosition(String label, double x, double y, Expected expected) {
        check(iShapedRegion, label, x, y, callEndpoint(iShapedRegion, new Position(x, y)));
    }

    @ParameterizedTest(name = "{0}: ({1}, {2}) -> {3}")
    @CsvFileSource(resources = "/regions/almostEnclosed.csv", numLinesToSkip = 1)
    void almostEnclosedContainsPosition(String label, double x, double y, Expected expected) {
        check(almostEnclosedRegion, label, x, y, callEndpoint(almostEnclosedRegion, new Position(x, y)));
    }
}