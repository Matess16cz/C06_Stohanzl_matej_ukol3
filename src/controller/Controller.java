package controller;

import graphics.mesh.Arrow;
import graphics.mesh.Cube;
import graphics.mesh.Curve;
import graphics.mesh.Solid;
import graphics.mesh.Tetrahedron;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private final Arrow arrow;
    private final Cube testCube;
    private final Tetrahedron tetrahedron;
    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;

    private Solid coons;

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.meshRenderer = new WireframeMeshRenderer(
            new GraphicsLineRasterizer(canvas.getRaster()),
            canvas.getRaster().getWidth(),
            canvas.getRaster().getHeight()
        );

        this.coons = Curve.coons();


        this.arrow = new Arrow();
        this.testCube = new Cube();
        this.tetrahedron = new Tetrahedron();
        toolbar.registerShapeOption("Krychle");
        toolbar.getShapeOptions().get("Krychle").setSelected(true);
        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);

        Point3D[] body = {
            new Point3D(0.0, -0.8, 0.0), // počáteční bod
            new Point3D(0.0, -0.4, 0.7),  // řídící bod
            new Point3D(0.0, 0.4, 0.7),  // řídící bod
            new Point3D(0.0, 0.8, 0.0), // koneční bod
        };

        Cubic coon = new Cubic(Cubic.COONS, body);
        Point3D point3D = coon.compute(0.5);
        System.out.println(point3D.toString());
    }

    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());
        toolbar.getArrowCheckBox().addActionListener(_ -> render());
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getShapeOptions().get("Krychle").addActionListener(_ -> render());
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
            toolbar.getShapesButton(), 0,
            toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();
        Mat4 tetrahedronModel = new Mat4Transl(0.0, 0.85, 0.0);

        meshRenderer.renderTransformed(
                tetrahedron,
                tetrahedronModel,
                camera,
                projection,
                Color.cyan.getRGB()
        );

        meshRenderer.renderTransformed(coons, camera, projection, Color.white.getRGB());

        // Draw the arrow only when its checkbox is selected.
        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(arrow, camera, projection, Color.white.getRGB());
        }

        // Draw the cube only when its option in the Shapes menu is selected.
        if (toolbar.getShapeOptions().get("Krychle").isSelected()) {
            // Rotate the cube 45 degrees around Z, then move it 0.85 units along negative Y.
            Mat4 cubeModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, -0.85, 0.0));
            meshRenderer.renderTransformed(testCube, cubeModel, camera, projection, Color.orange.getRGB());
        }

        // Draw the X, Y, and Z axes only when selected; apply view and projection, but no object model transform.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }
        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getArrowCheckBox().setSelected(true);
        toolbar.getShapeOptions().get("Krychle").setSelected(true);
        cameraController.reset();
        render();
    }

}
