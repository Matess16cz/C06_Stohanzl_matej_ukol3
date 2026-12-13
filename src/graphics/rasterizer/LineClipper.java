package graphics.rasterizer;

import transforms.Point3D;

import java.util.Optional;

public final class LineClipper {

    public record ClippedSegment(Point3D start, Point3D end) {}

    public static Optional<ClippedSegment> clip(Point3D start, Point3D end) {

        // Zahození bodů ležících v rovině kamery nebo za kamerou
        if (start.getW() <= 0.0 || end.getW() <= 0.0) {
            return Optional.empty();
        }

        double[] startDistances = planeDistances(start);
        double[] endDistances = planeDistances(end);

        // Striktní ořezávání úsečky podle všech šesti rovin
        for (int i = 0; i < startDistances.length; i++) {
            if (startDistances[i] < 0.0 || endDistances[i] < 0.0) {
                return Optional.empty();
            }
        }

        // Oba koncové body leží uvnitř zobrazovacího objemu
        return Optional.of(new ClippedSegment(start, end));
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


}
