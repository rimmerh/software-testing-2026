package ilp.cw.ilp_cw2.EndpointFunctionTests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LiveGetControllerTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void uidEndpointReturnsStudentId() {
        // 1. Call the endpoint (no api/v1 prefix!)
        ResponseEntity<String> response = restTemplate.getForEntity("/uid", String.class);

        // 2. Verify status and exact body
        assertEquals(HttpStatus.OK, response.getStatusCode());

        String body = response.getBody();
        assertNotNull(body);

        // The spec says: "without any further formatting. So, just the plain string with the s in front"
        assertEquals("s2487794", body, "The response should be the exact string, with no quotes or extra JSON formatting");
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        // 1. Call the standard Spring health endpoint
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health", String.class);

        // 2. Verify status
        assertEquals(HttpStatus.OK, response.getStatusCode());

        // 3. Verify JSON body contains "status": "UP"
        String body = response.getBody();
        assertNotNull(body);

        // Use ObjectMapper to safely parse the JSON
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(body);

        assertTrue(jsonNode.has("status"), "Health response must contain a 'status' field");
        assertEquals("UP", jsonNode.get("status").asText(), "Health status must be UP");
    }
}