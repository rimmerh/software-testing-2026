package ilp.cw.ilp_cw2;

public class ServicePoint {
    private final String name;
    private final String id;
    private final Position position;
    public ServicePoint(ServicePointDTO dto)
    {
        this.name = dto.getName();
        this.id = dto.getId();
        this.position = dto.getPosition();
    }

    public String getId() {
        return id;
    }

    public Position getPosition() {
        return position;
    }
}
