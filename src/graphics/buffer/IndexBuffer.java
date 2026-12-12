package graphics.buffer;

public class IndexBuffer {

    private final int[] indices;

    public IndexBuffer(int... indices) {
        this.indices = indices.clone();
    }

    public int size() {
        return indices.length;
    }

    public int get(int index) {
        return indices[index];
    }

}
