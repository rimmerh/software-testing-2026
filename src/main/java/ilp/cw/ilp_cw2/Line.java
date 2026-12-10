package ilp.cw.ilp_cw2;

// Helper class for the ray casting method in Region.containsPosition()

public class Line {
    private Position position1;
    private Position position2;

    public Line(Position p1, Position p2)
    {
        this.position1 = p1;
        this.position2 = p2;
    }

    // Getters and setters

    public Position getPosition1() {
        return position1;
    }

    public void setPosition1(Position position1) {
        this.position1 = position1;
    }

    public Position getPosition2() {
        return position2;
    }

    public void setPosition2(Position position2) {
        this.position2 = position2;
    }

    // Methods for determining line intersection, orientation, and whether a point is on a segment were adapted from:
    // https://www.geeksforgeeks.org/check-if-two-given-line-segments-intersect/

    public boolean intersectsWithLine(Line line)
    {
        double[] p1 = new double[]{this.position1.getLng().doubleValue(), this.position1.getLat().doubleValue()};
        double[] p2 = new double[]{this.position2.getLng().doubleValue(), this.position2.getLat().doubleValue()};
        double[] q1 = new double[]{line.position1.getLng().doubleValue(), line.position1.getLat().doubleValue()};
        double[] q2 = new double[]{line.position2.getLng().doubleValue(), line.position2.getLat().doubleValue()};

        int o1 = orientation(p1, p2, q1);
        int o2 = orientation(p1, p2, q2);
        int o3 = orientation(q1, q2, p1);
        int o4 = orientation(q1, q2, p2);

        boolean intersects;

        // First case is special:
        // If the lines are collinear and overlapping, we wouldn't usually count this, but the updated region method makes it ok

        if (o1 == 0 && o2 == 0 && pointOnSegment(q1, q2, p1) && pointOnSegment(q1, q2, p2)) { intersects = true;}

        // Special point-on-line cases
        else if (o1 == 0 && pointOnSegment(p1, p2, q1)) {intersects = true;}
        else if (o2 == 0 && pointOnSegment(p1, p2, q2)) {intersects = true;}
        else if (o3 == 0 && pointOnSegment(q1, q2, p1)) {intersects = true;}
        else if (o4 == 0 && pointOnSegment(q1, q2, p2)) {intersects = true;}

        // General case
        else if (o1 != o2 && o3 != o4) { intersects = true;}


        else {intersects = false;}
        
        return intersects;
    }
    public int orientation(double[] a, double[] b, double[] c)
    {
        double crossProduct = (b[1] - a[1]) * (c[0] - b[0]) - (b[0] - a[0]) * (c[1] - b[1]);
        if (crossProduct == 0)
        {
            return 0;
            // Collinear
        }
        else if (crossProduct > 0)
        {
            return 1;
            // Clockwise
        }
        else
        {
            return 2;
            // Anticlockwise
        }
    }
    public boolean pointOnSegment(double[] a, double[] b, double[] c)
    {
        // Returns true if c lies on line segment 'ab'

        return (c[0] <= Math.max(a[0], b[0])) && (c[1] <= Math.max(a[1], b[1]))
            && (c[0] >= Math.min(a[0], b[0])) && (c[1] >= Math.min(a[1], b[1]));
    }
}
