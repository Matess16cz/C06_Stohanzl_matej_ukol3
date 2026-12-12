package graphics.rasterizer;

import graphics.mesh.Solid;

import java.awt.Color;
import java.util.List;

public interface MeshRenderer {

    void render(Iterable<? extends Solid> solids, int color);
    void render(Iterable<? extends Solid> solids, Color color);

    default void render(Solid solid, int color) {
        render(List.of(solid), color);
    }

    default void render(Solid solid, Color color) {
        render(solid, color.getRGB());
    }

}
