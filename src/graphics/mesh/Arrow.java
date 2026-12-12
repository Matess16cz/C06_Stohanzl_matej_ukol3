package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Arrow extends Solid {

    public Arrow() {
        super(
            new VertexBuffer(
                new Point3D(0.0, 0.42, -0.18),
                new Point3D(0.0, 0.02, -0.18),
                new Point3D(0.0, 0.02, -0.42),
                new Point3D(0.0, -0.42, 0.0),
                new Point3D(0.0, 0.02, 0.42),
                new Point3D(0.0, 0.02, 0.18),
                new Point3D(0.0, 0.42, 0.18)
            ),
            new IndexBuffer(0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 0)
        );
    }

}
