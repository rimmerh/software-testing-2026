package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public class ServicePointDTO {

    private String name;
    private String id;
    private Position position;
    @JsonProperty("location")
    private void unpackLocation(JsonNode location)
    {
        double lng = location.path("lng").asDouble();
        double lat = location.path("lat").asDouble();
        this.position = new Position(lng, lat);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Location location) {
        this.position = position;
    }
}
