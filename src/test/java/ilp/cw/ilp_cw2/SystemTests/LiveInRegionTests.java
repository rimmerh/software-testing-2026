package ilp.cw.ilp_cw2.SystemTests;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveInRegionTests {

    // Create InRegion DTOs from restrictedAreas.json and random positions
    // Confirm everything lines up
    // Also include tests using the prepared regions and positions / edge cases
}
