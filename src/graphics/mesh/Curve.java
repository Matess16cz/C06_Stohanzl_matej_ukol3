package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {

    private static final int SEGMENTS = 100;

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
                        // Řídicí body Coonsovy kubiky
                        new Point3D(-0.8, -1.32, -4.0),
                        new Point3D(0.2, -0.4, 0.8),
                        new Point3D(0, 0.4, 0.8),
                        new Point3D(-0.2, 1.32, -4.0)
                }
        );
    }

    public static Curve ferguson() {
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[] {
                        // Počáteční a koncový vrchol čtyřstěnu
                        new Point3D(-0.4, -0.3, -0.3),
                        new Point3D(0, 0, 0.4),

                        // Počáteční a koncový tečný vektor
                        new Point3D(0.5, -1.5, 0.5, 0),
                        new Point3D(-0.5, 1.5, -0.5, 0)
                }
        );
    }

    public static Curve bezier() {
        return new Curve(
                Cubic.BEZIER,
                new Point3D[] {
                        // Počáteční vrchol dolní podstavy
                        new Point3D(0.3, 0, -0.3),

                        // Řídicí body křivky
                        new Point3D(0.6, -0.8, -0.4),
                        new Point3D(-0.4, -0.8, 0.4),

                        // Koncový vrchol horní podstavy
                        new Point3D(0.3, 0, 0.3)
                }
        );
    }

}
