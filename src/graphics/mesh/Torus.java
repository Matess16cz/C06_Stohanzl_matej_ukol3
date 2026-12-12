package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Torus extends Solid {

    private static final int MAJOR_SEGMENTS = 32;
    private static final int MINOR_SEGMENTS = 16;

    public Torus() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {
        Point3D[] vertices = new Point3D[MAJOR_SEGMENTS * MINOR_SEGMENTS];

        double majorRadius = 0.3;
        double minorRadius = 0.12;

        for (int i = 0; i < MAJOR_SEGMENTS; i++) {
            double u = 2 * Math.PI * i / MAJOR_SEGMENTS;

            for (int j = 0; j < MINOR_SEGMENTS; j++) {
                double v = 2 * Math.PI * j / MINOR_SEGMENTS;

                double x = (majorRadius + minorRadius * Math.cos(v)) * Math.cos(u);
                double y = (majorRadius + minorRadius * Math.cos(v)) * Math.sin(u);
                double z = minorRadius * Math.sin(v);

                vertices[i * MINOR_SEGMENTS + j] = new Point3D(x, y, z);
            }
        }

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {
        int[] indices = new int[MAJOR_SEGMENTS * MINOR_SEGMENTS * 4];
        int index = 0;

        for (int i = 0; i < MAJOR_SEGMENTS; i++) {
            for (int j = 0; j < MINOR_SEGMENTS; j++) {

                int current = i * MINOR_SEGMENTS + j;

                int nextMajor = ((i + 1) % MAJOR_SEGMENTS)
                        * MINOR_SEGMENTS + j;

                int nextMinor = i * MINOR_SEGMENTS
                        + (j + 1) % MINOR_SEGMENTS;

                // Hrana ve směru hlavního prstence
                indices[index++] = current;
                indices[index++] = nextMajor;

                // Hrana ve směru kruhového průřezu
                indices[index++] = current;
                indices[index++] = nextMinor;
            }
        }

        return new IndexBuffer(indices);
    }

}