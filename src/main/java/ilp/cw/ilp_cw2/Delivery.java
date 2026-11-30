package ilp.cw.ilp_cw2;

public class Delivery {
    private double lng;
    private double lat;

    public Delivery(double lng, double lat) {
        this.lng = lng;
        this.lat = lat;
    }

    public Delivery() {
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }
}
