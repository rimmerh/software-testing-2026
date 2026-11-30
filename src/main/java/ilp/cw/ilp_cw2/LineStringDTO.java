package ilp.cw.ilp_cw2;

public class LineStringDTO {

    private String type = "Feature";
    private LineStringGeometry geometry;

    public LineStringDTO(LineStringGeometry geometry) {
        this.geometry = geometry;
    }

    public LineStringDTO() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LineStringGeometry getGeometry() {
        return geometry;
    }

    public void setGeometry(LineStringGeometry geometry) {
        this.geometry = geometry;
    }
}


