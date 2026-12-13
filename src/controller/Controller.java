package controller;


import graphics.mesh.Curve;
import graphics.mesh.Solid;
import graphics.mesh.Tetrahedron;
import graphics.mesh.HexagonalPrism;
import graphics.mesh.ConicalSpiral;
import graphics.mesh.Torus;
import transforms.Mat4Identity;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {


    private final Tetrahedron tetrahedron;
    private final HexagonalPrism hexagonalPrism;
    private final ConicalSpiral conicalSpiral;
    private final Torus torus;
    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;

    private final Solid coons;
    private final Solid ferguson;
    private final Solid bezier;
    // Aktuálně vybrané těleso
    private Solid selectedSolid = null;
    // Modelové matice jednotlivých těles
    private Mat4 tetrahedronModel = new Mat4Transl(0.0, 0.85, 0.0);
    private Mat4 prismModel = new Mat4Transl(0.0, -0.85, 0.0);
    private Mat4 spiralModel = new Mat4Identity();
    private Mat4 torusModel = new Mat4Transl(0.0, 0.0, -0.75);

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
        ferguson = Curve.ferguson();
        bezier = Curve.bezier();


        this.tetrahedron = new Tetrahedron();
        this.hexagonalPrism = new HexagonalPrism();
        this.conicalSpiral = new ConicalSpiral();
        this.torus = new Torus();
        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
    }

    public void init() {
        registerShapeOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());

        // Překreslení scény při změně viditelnosti objektu
        toolbar.getShapeOptions().values().forEach(option ->
                option.addActionListener(e -> {
                    selectedSolid = null;
                    render();
                })
        );

        // Zobrazení všech objektů
        toolbar.getShowAllButton().addActionListener(e -> {
            toolbar.getShapeOptions().values().forEach(option ->
                    option.setSelected(true)
            );
            render();
        });

// Skrytí všech objektů
        toolbar.getHideAllButton().addActionListener(e -> {
            toolbar.getShapeOptions().values().forEach(option ->
                    option.setSelected(false)
            );
            selectedSolid = null;
            render();
        });
    }

    // Registrace objektů do nabídky zobrazovaných tvarů
    private void registerShapeOptions() {
        toolbar.registerShapeOption("Čtyřstěn");
        toolbar.registerShapeOption("Šestiboký hranol");
        toolbar.registerShapeOption("Torus");
        toolbar.registerShapeOption("Kuželová spirála");
        toolbar.registerShapeOption("Fergusonova kubika");
        toolbar.registerShapeOption("Bézierova kubika");
        toolbar.registerShapeOption("Coonsova kubika");
    }

    // Kontrola viditelnosti objektu
    private boolean isShapeVisible(String shapeName) {
        return toolbar.getShapeOptions().get(shapeName).isSelected();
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
                if (cameraController.handleKeyPressed(e.getKeyCode())
                        || handleSolidKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
        // Výběr tělesa levým tlačítkem myši
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    selectSolid(e.getX(), e.getY());
                }
            }
        });
    }

    // Výběr tělesa podle vzdálenosti kurzoru od jeho hran
    private void selectSolid(int mouseX, int mouseY) {
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        Solid[] solids = {
                tetrahedron,
                hexagonalPrism,
                conicalSpiral,
                torus
        };

        Mat4[] models = {
                tetrahedronModel,
                prismModel,
                spiralModel,
                torusModel
        };

        String[] shapeNames = {
                "Čtyřstěn",
                "Šestiboký hranol",
                "Kuželová spirála",
                "Torus"
        };

        double minDistance = 8.0;
        selectedSolid = null;

        for (int i = 0; i < solids.length; i++) {

            // Skrytá tělesa nelze vybrat
            if (!isShapeVisible(shapeNames[i])) {
                continue;
            }

            double distance = meshRenderer.distanceToSolid(
                    solids[i],
                    models[i],
                    camera,
                    projection,
                    mouseX,
                    mouseY
            );

            if (distance < minDistance) {
                minDistance = distance;
                selectedSolid = solids[i];
            }
        }

        render();
    }

    // Aplikace transformace na vybrané těleso
    private void transformSelectedSolid(Mat4 transformation) {
        if (selectedSolid == tetrahedron) {
            tetrahedronModel = tetrahedronModel.mul(transformation);
        } else if (selectedSolid == hexagonalPrism) {
            prismModel = prismModel.mul(transformation);
        } else if (selectedSolid == conicalSpiral) {
            spiralModel = spiralModel.mul(transformation);
        } else if (selectedSolid == torus) {
            torusModel = torusModel.mul(transformation);
        }
    }

    // Transformace tělesa kolem jeho vlastního počátku
    private void transformSelectedSolidLocal(Mat4 transformation) {
        if (selectedSolid == tetrahedron) {
            tetrahedronModel = transformation.mul(tetrahedronModel);
        } else if (selectedSolid == hexagonalPrism) {
            prismModel = transformation.mul(prismModel);
        } else if (selectedSolid == conicalSpiral) {
            spiralModel = transformation.mul(spiralModel);
        } else if (selectedSolid == torus) {
            torusModel = transformation.mul(torusModel);
        }
    }

    // Ovládání transformací vybraného tělesa
    private boolean handleSolidKeyPressed(int keyCode) {
        if (selectedSolid == null) {
            return false;
        }

        switch (keyCode) {
            case KeyEvent.VK_LEFT ->
                    transformSelectedSolid(new Mat4Transl(0, 0.1, 0));

            case KeyEvent.VK_RIGHT ->
                    transformSelectedSolid(new Mat4Transl(0, -0.1, 0));

            case KeyEvent.VK_UP ->
                    transformSelectedSolid(new Mat4Transl(0, 0, 0.1));

            case KeyEvent.VK_DOWN ->
                    transformSelectedSolid(new Mat4Transl(0, 0, -0.1));

            case KeyEvent.VK_PAGE_UP ->
                    transformSelectedSolid(new Mat4Transl(0.1, 0, 0));

            case KeyEvent.VK_PAGE_DOWN ->
                    transformSelectedSolid(new Mat4Transl(-0.1, 0, 0));

            // Rotace kolem osy X
            case KeyEvent.VK_1 ->
                    transformSelectedSolidLocal(new Mat4RotX(0.1));

            case KeyEvent.VK_2 ->
                    transformSelectedSolidLocal(new Mat4RotX(-0.1));

// Rotace kolem osy Y
            case KeyEvent.VK_3 ->
                    transformSelectedSolidLocal(new Mat4RotY(0.1));

            case KeyEvent.VK_4 ->
                    transformSelectedSolidLocal(new Mat4RotY(-0.1));

// Rotace kolem osy Z
            case KeyEvent.VK_5 ->
                    transformSelectedSolidLocal(new Mat4RotZ(0.1));

            case KeyEvent.VK_6 ->
                    transformSelectedSolidLocal(new Mat4RotZ(-0.1));

            // Zvětšení tělesa
            case KeyEvent.VK_PLUS, KeyEvent.VK_ADD, KeyEvent.VK_EQUALS ->
                    transformSelectedSolidLocal(new Mat4Scale(1.1));

// Zmenšení tělesa
            case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT ->
                    transformSelectedSolidLocal(new Mat4Scale(1.0 / 1.1));

            default -> {
                return false;
            }
        }

        return true;
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        if (isShapeVisible("Čtyřstěn")) {
            meshRenderer.renderTransformed(
                    tetrahedron,
                    tetrahedronModel,
                    camera,
                    projection,
                    selectedSolid == tetrahedron
                            ? Color.yellow.getRGB()
                            : Color.cyan.getRGB()
            );
        }

        if (isShapeVisible("Šestiboký hranol")) {
            meshRenderer.renderTransformed(
                    hexagonalPrism,
                    prismModel,
                    camera,
                    projection,
                    selectedSolid == hexagonalPrism
                            ? Color.yellow.getRGB()
                            : Color.magenta.getRGB()
            );
        }

        if (isShapeVisible("Kuželová spirála")) {
            meshRenderer.renderTransformed(
                    conicalSpiral,
                    spiralModel,
                    camera,
                    projection,
                    selectedSolid == conicalSpiral
                            ? Color.yellow.getRGB()
                            : Color.green.getRGB()
            );
        }

        if (isShapeVisible("Torus")){
            meshRenderer.renderTransformed(
                    torus,
                    torusModel,
                    camera,
                    projection,
                    selectedSolid == torus
                            ? Color.yellow.getRGB()
                            : Color.orange.getRGB()
            );
        }

        if (isShapeVisible("Fergusonova kubika")){
            // Vykreslení Fergusonovy kubiky
            meshRenderer.renderTransformed(
                    ferguson,
                    tetrahedronModel,
                    camera,
                    projection,
                    new Color(255, 100, 100).getRGB()
            );
        }

        if (isShapeVisible("Bézierova kubika")){
            // Vykreslení Bézierovy kubiky
            meshRenderer.renderTransformed(
                    bezier,
                    prismModel,
                    camera,
                    projection,
                    new Color(100, 150, 255).getRGB()
            );
        }

        if (isShapeVisible("Coonsova kubika")){
            // Vykreslení Coonsovy kubiky
            meshRenderer.renderTransformed(
                    coons,
                    torusModel,
                    camera,
                    projection,
                    new Color(255, 150, 220).getRGB()
            );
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
        selectedSolid = null;
        // Obnovení viditelnosti všech objektů
        toolbar.getShapeOptions().values().forEach(option ->
                option.setSelected(true)
        );

        // Obnovení původních modelových matic
        tetrahedronModel = new Mat4Transl(0.0, 0.85, 0.0);
        prismModel = new Mat4Transl(0.0, -0.85, 0.0);
        spiralModel = new Mat4Identity();
        torusModel = new Mat4Transl(0.0, 0.0, -0.75);

        cameraController.reset();
        render();
    }

}
