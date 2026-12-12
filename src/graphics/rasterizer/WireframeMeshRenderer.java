package graphics.rasterizer;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.mesh.Solid;
import graphics.viewport.Viewport;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Point2D;
import transforms.Point3D;

import java.awt.Color;
import java.util.List;
import java.awt.geom.Line2D;

public final class WireframeMeshRenderer implements MeshRenderer {

    private final LineRasterizer lineRasterizer;
    private final Viewport viewport;

    public WireframeMeshRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.lineRasterizer = lineRasterizer;
        this.viewport = new Viewport(width, height);
    }

    @Override
    public void render(Iterable<? extends Solid> solids, int color) {
        Mat4 identity = new Mat4Identity();
        for (Solid solid : solids) {
            renderSolid(solid, identity, color);
        }
    }

    private void renderSolid(Solid solid, Mat4 transform, int color) {
        IndexBuffer indices = solid.getIndexBuffer();
        VertexBuffer vertices = solid.getVertexBuffer();

        // The index buffer stores wireframe edges as pairs of vertex indices.
        for (int i = 0; i < indices.size(); i += 2) {
            Point3D point1 = vertices.get(indices.get(i)).mul(transform);
            Point3D point2 = vertices.get(indices.get(i + 1)).mul(transform);
            rasterizeClippedSegment(point1, point2, color);
        }
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Color color) {
        render(solids, color.getRGB());
    }

    public void renderTransformed(Solid solid, Camera camera, Mat4 projection, int color) {
        renderTransformed(solid, new Mat4Identity(), camera, projection, color);
    }

    public void renderTransformed(Solid solid, Mat4 model, Camera camera, Mat4 projection, int color) {
        renderTransformed(List.of(solid), model, camera, projection, color);
    }

    private void rasterizeClippedSegment(Point3D clipPoint1, Point3D clipPoint2, int color) {
        // Clip in homogeneous clip space before mapping the endpoints to screen pixels.
        LineClipper.clip(clipPoint1, clipPoint2).ifPresent(segment -> {
            Point2D point1 = viewport.toWindow(segment.start());
            Point2D point2 = viewport.toWindow(segment.end());
            lineRasterizer.rasterize(point1, point2, color);
        });
    }

    public void renderLine(Point3D point1, Point3D point2, Camera camera, Mat4 projection, int color) {
        // Lines such as the scene axes use view and projection transforms, with no object model transform.
        Mat4 viewProjection = camera.getViewMatrix().mul(projection);
        rasterizeClippedSegment(point1.mul(viewProjection), point2.mul(viewProjection), color);
    }

    public void renderTransformed(Iterable<? extends Solid> solids, Camera camera, Mat4 projection, int color) {
        renderTransformed(solids, new Mat4Identity(), camera, projection, color);
    }

    public void renderTransformed(Iterable<? extends Solid> solids, Mat4 model, Camera camera, Mat4 projection, int color) {
        // Transform vertices through model, view, and projection space before clipping and rasterization.
        Mat4 transform = model.mul(camera.getViewMatrix()).mul(projection);
        for (Solid solid : solids) {
            renderSolid(solid, transform, color);
        }
    }

    // Výpočet nejmenší vzdálenosti kurzoru od hran tělesa
    public double distanceToSolid(Solid solid, Mat4 model,
                                  Camera camera, Mat4 projection,
                                  int mouseX, int mouseY) {

        Mat4 transform = model.mul(camera.getViewMatrix()).mul(projection);

        IndexBuffer indices = solid.getIndexBuffer();
        VertexBuffer vertices = solid.getVertexBuffer();

        double minDistance = Double.POSITIVE_INFINITY;

        for (int i = 0; i < indices.size(); i += 2) {
            Point3D point1 = vertices.get(indices.get(i)).mul(transform);
            Point3D point2 = vertices.get(indices.get(i + 1)).mul(transform);

            var clipped = LineClipper.clip(point1, point2);

            if (clipped.isEmpty()) {
                continue;
            }

            Point2D start = viewport.toWindow(clipped.get().start());
            Point2D end = viewport.toWindow(clipped.get().end());

            double distance = Line2D.ptSegDist(
                    start.getX(), start.getY(),
                    end.getX(), end.getY(),
                    mouseX, mouseY
            );

            minDistance = Math.min(minDistance, distance);
        }

        return minDistance;
    }
}
