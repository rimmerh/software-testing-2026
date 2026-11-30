package ilp.cw.ilp_cw2;

public class DeliveryPathDTO {
    private double totalCost;
    private int totalMoves;
    private DronePath[] dronePaths;

    public DeliveryPathDTO() {
    }

    public DeliveryPathDTO(double totalCost, int totalMoves, DronePath[] dronePaths) {
        this.totalCost = totalCost;
        this.totalMoves = totalMoves;
        this.dronePaths = dronePaths;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }

    public DronePath[] getDronePaths() {
        return dronePaths;
    }

    public void setDronePaths(DronePath[] dronePaths) {
        this.dronePaths = dronePaths;
    }
}
