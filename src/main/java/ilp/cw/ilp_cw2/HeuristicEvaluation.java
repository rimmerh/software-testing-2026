package ilp.cw.ilp_cw2;

public class HeuristicEvaluation {
    private double hScore;
    private Boolean allowed;
    private Position position;

    public HeuristicEvaluation(double hScore, Boolean allowed, Position position) {
        this.hScore = hScore;
        this.allowed = allowed;
        this.position = position;
    }
    public double getScore(){
        // Score only reflects the heuristic score, because all steps have the same cost
        return hScore;
    }
    public Boolean getAllowed() {
        return allowed;
    }
    public Position getPosition() {
        return position;
    }

}
