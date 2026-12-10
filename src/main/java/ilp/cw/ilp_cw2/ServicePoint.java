package ilp.cw.ilp_cw2;

public class ServicePoint {
    private String name;
    private String id;
    private Position position;

    public ServicePoint(String name, String id, Position position) {
        this.name = name;
        this.id = id;
        this.position = position;
    }
    public ServicePoint(ServicePointDTO dto)
    {
        this.name = dto.getName();
        this.id = dto.getId();
        this.position = dto.getPosition();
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

    public void setPosition(Position position) {
        this.position = position;
    }
}
