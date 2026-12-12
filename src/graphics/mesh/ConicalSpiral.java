package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class ConicalSpiral extends Solid {

    private static final int SEGMENTS = 200;

    public ConicalSpiral() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        double radius = 0.35;
        double height = 0.8;
        int turns = 5;

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            double angle = 2 * Math.PI * turns * t;

            double r = radius * t;

            double x = r * Math.cos(angle);
            double y = r * Math.sin(angle);
            double z = height / 2 - height * t;

            vertices[i] = new Point3D(x, y, z);
        }

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {
        int[] indices = new int[SEGMENTS * 2];

        for (int i = 0; i < SEGMENTS; i++) {
            indices[2 * i] = i;
            indices[2 * i + 1] = i + 1;
        }

        return new IndexBuffer(indices);
    }
}