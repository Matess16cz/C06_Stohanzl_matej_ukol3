package controller;

import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import view.Canvas;
import transforms.Mat4OrthoRH;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

public final class CameraController extends MouseAdapter {

    private Camera camera;
    private Point lastPosition;
    private final Canvas canvas;
    private final Mat4 perspectiveProjection;
    private final Mat4 orthogonalProjection;
    private boolean perspective = true;
    private final Runnable onCameraChanged;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        this.canvas = canvas;
        this.onCameraChanged = onCameraChanged;
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.perspectiveProjection = createProjection(width, height, near, far);

        double aspect = (double) width / height;

        this.orthogonalProjection = new Mat4OrthoRH(
                2.5 * aspect, 2.5, near, far
        );
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(-0.05);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(0.05);
            case KeyEvent.VK_P -> perspective = !perspective;
            case KeyEvent.VK_SHIFT -> camera = camera.up(0.1);
            case KeyEvent.VK_CONTROL -> camera = camera.down(0.1);
            default -> {
                return false;
            }
        }
        return true;
    }

    public void reset() {
        camera = new Camera(new Vec3D(-2.0, 0.0, 0.0), 0.0, 0.0, 1.0, true);
        perspective = true;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        canvas.requestFocusInWindow();

        // Kameru ovládáme pouze pravým tlačítkem myši
        if (SwingUtilities.isRightMouseButton(e)) {
            lastPosition = e.getPoint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private static Mat4 createProjection(int width, int height, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        double aspect = (double) width / height;
        return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return perspective ? perspectiveProjection : orthogonalProjection;
    }

}
