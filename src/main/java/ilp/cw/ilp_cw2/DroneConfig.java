package ilp.cw.ilp_cw2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * Makes Mapper and DroneManager Spring beans so they can be injected into the
 * controller (and into tests). Skip any bean that is already annotated
 * with @Component/@Service elsewhere.
 */
@Configuration
public class DroneConfig {

    @Bean
    public Mapper mapper() {
        return new Mapper();
    }

    // false (default) = live endpoint data, true = local test data.
    // Tests switch it on with @SpringBootTest(properties = "drone.use-test-data=true")
    @Bean
    public DroneManager droneManager(@Value("${drone.use-test-data:false}") boolean useTestData) throws IOException {
        System.out.println("droneManager bean: useTestData=" + useTestData);
        DroneManager manager = new DroneManager();
        if (useTestData) {
            manager.loadFromFiles("src/test/resources/testJson/");
        }
        else
        {
            manager.loadFromEndpoint();
        }
        return manager;
    }
}
