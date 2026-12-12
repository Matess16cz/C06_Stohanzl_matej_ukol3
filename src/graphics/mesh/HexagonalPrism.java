package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class HexagonalPrism extends Solid {

    public HexagonalPrism() {
        super(createVertices(), createIndices());
    }

    private static VertexBuffer createVertices() {
        Point3D[] vertices = new Point3D[12];

        double radius = 0.3;
        double height = 0.6;

        for (int i = 0; i < 6; i++) {
            double angle = 2 * Math.PI * i / 6;

            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);

            // Dolní podstava
            vertices[i] = new Point3D(x, y, -height / 2);

            // Horní podstava
            vertices[i + 6] = new Point3D(x, y, height / 2);
        }

        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createIndices() {
        int[] indices = new int[36];
        int index = 0;

        for (int i = 0; i < 6; i++) {
            int next = (i + 1) % 6;

            // Hrany dolní podstavy
            indices[index++] = i;
            indices[index++] = next;

            // Hrany horní podstavy
            indices[index++] = i + 6;
            indices[index++] = next + 6;

            // Spojení obou podstav
            indices[index++] = i;
            indices[index++] = i + 6;
        }

        return new IndexBuffer(indices);
    }
}