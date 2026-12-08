package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RestrictedAreaDTO {

    private String name;
    private int id;
    private Location[] vertices;

    public RestrictedAreaDTO() {}
    // @JsonProperty("vertices")
    // Might need to use ArrayNode instead - rules are different unpacking arrays
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Location[] getVertices() {
        return vertices;
    }

    public void setVertices(Location[] vertices) {
        this.vertices = vertices;
    }
}
