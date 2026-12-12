package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {

    private static final int SEGMENTS = 16;

    protected Curve(Cubic cubic) {
        super(
            new VertexBuffer(getVertices(cubic)),
            new IndexBuffer(getIndices())
        );
    }

    public Curve(Mat4 basic, Point3D[] points) {
        this(new Cubic(basic, points));
    }

    private static int[] getIndices() {
        int[] edges = new int[SEGMENTS * 2];
        for (int i = 0; i < SEGMENTS; i++) {
            edges[i * 2] = i;
            edges[i * 2 + 1] = i + 1;
        }
        return edges;
    }

    private static Point3D[] getVertices(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            vertices[i] = cubic.compute((double) i / SEGMENTS);
        }
        return vertices;
    }

    public static Curve coons() {
        return new Curve(
            Cubic.COONS,
            new Point3D[] {
                new Point3D(0, -1.1, 0),
                new Point3D(0, -3.7, 0.32),
                new Point3D(0, -0.37, -0.28),
                new Point3D(0, 1.1, 0),
            }
        );
    }

    public static Curve ferguson() {
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[] {
                    new Point3D(0, -1.1, 0),
                    new Point3D(0, -3.7, 0.32),
                    new Point3D(0, -0.37, -0.28),
                    new Point3D(0, 1.1, 0),
                }
        );
    }

}
