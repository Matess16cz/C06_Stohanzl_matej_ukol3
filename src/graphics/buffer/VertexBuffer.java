package graphics.buffer;

import transforms.Point3D;

public class VertexBuffer {

    private final Point3D[] vertices;

    public VertexBuffer(Point3D... vertices) {
        this.vertices = vertices.clone();
    }

    public int size() {
        return vertices.length;
    }

    public Point3D get(int index) {
        return vertices[index];
    }

}
