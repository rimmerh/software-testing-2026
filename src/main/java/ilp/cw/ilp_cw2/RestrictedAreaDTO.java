package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestrictedAreaDTO {

    private String name;
    private int id;
    private Location[] vertices;

    public RestrictedAreaDTO() {}
    public RestrictedAreaDTO(String name, int id, Location[] vertices) {
        this.name = name;
        this.id = id;
        this.vertices = vertices;
    }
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
