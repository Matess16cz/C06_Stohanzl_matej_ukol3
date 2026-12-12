package graphics.rasterizer;

import transforms.Point3D;

import java.util.Optional;

public final class LineClipper {

    public record ClippedSegment(Point3D start, Point3D end) {}

    public static Optional<ClippedSegment> clip(Point3D start, Point3D end) {
        // Start with the full segment; t measures positions from its start (0) to its end (1).
        double tExit = 1.0;
        double tEnter = 0.0;
        // Clip before perspective division. Points inside a clip plane have non-negative distances.
        double[] endDistances = planeDistances(end);
        double[] startDistances = planeDistances(start);
        for (int i = 0; i < startDistances.length; i++) {
            double endDistance = endDistances[i];
            double startDistance = startDistances[i];
            if (startDistance < 0.0 && endDistance < 0.0) {
                return Optional.empty();
            }

            if (startDistance < 0.0 || endDistance < 0.0) {
                // Update the entering or leaving parameter where the edge crosses this plane.
                double t = startDistance / (startDistance - endDistance);
                if (startDistance < 0.0) {
                    tEnter = Math.max(tEnter, t);
                } else {
                    tExit = Math.min(tExit, t);
                }

                if (tEnter > tExit) {
                    return Optional.empty();
                }
            }
        }

        Point3D clippedEnd = interpolate(start, end, tExit);
        Point3D clippedStart = interpolate(start, end, tEnter);
        // Perspective division is undefined for points at or behind the eye.
        if (clippedStart.getW() <= 0.0 || clippedEnd.getW() <= 0.0) {
            return Optional.empty();
        }
        return Optional.of(new ClippedSegment(clippedStart, clippedEnd));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private static double[] planeDistances(Point3D point) {
        // Right-handed clip volume: -w <= x,y <= w and 0 <= z <= w.
        return new double[] {
            point.getX() + point.getW(),
            point.getW() - point.getX(),
            point.getY() + point.getW(),
            point.getW() - point.getY(),
            point.getZ(),
            point.getW() - point.getZ()
        };
    }

    private static Point3D interpolate(Point3D start, Point3D end, double t) {
        // Keep homogeneous coordinates until clipping is complete; do not divide by w here.
        return new Point3D(
            start.getX() + t * (end.getX() - start.getX()),
            start.getY() + t * (end.getY() - start.getY()),
            start.getZ() + t * (end.getZ() - start.getZ()),
            start.getW() + t * (end.getW() - start.getW())
        );
    }

}
