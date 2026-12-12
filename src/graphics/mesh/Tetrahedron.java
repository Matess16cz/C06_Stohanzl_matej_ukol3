package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Tetrahedron extends Solid {

    public Tetrahedron() {
        super(
                new VertexBuffer(
                        new Point3D(-0.4, -0.3, -0.3),
                        new Point3D(0.4, -0.3, -0.3),
                        new Point3D(0, 0.4, -0.3),
                        new Point3D(0, 0, 0.4)
                ),
                new IndexBuffer(
                        0, 1,
                        1, 2,
                        2, 0,
                        0, 3,
                        1, 3,
                        2, 3
                )
        );
    }
}