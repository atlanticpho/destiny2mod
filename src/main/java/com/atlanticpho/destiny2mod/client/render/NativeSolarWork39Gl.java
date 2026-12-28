package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;

/** Actual GL draws for the original type24 meshes; whole-skill admission stays closed. */
final class NativeSolarWork39Gl {
    record BoundDraw(NativeSolarMaterialGl.RasterPipeline pipeline,
                     NativeSolarOwnedMaterialBindings.BoundStage vertex,
                     NativeSolarOwnedMaterialBindings.BoundStage pixel,
                     NativeSolarMaterialGl.Framebuffer framebuffer,
                     NativeSolarGlRenderStates.Prepared originalStateTables, NativeSolarRenderStates.Indices selectedStates,
                     NativeSolarGlRenderStates.SourceDynamic dynamicStates) {
        BoundDraw {
            Objects.requireNonNull(pipeline); Objects.requireNonNull(vertex); Objects.requireNonNull(pixel);
            Objects.requireNonNull(framebuffer); Objects.requireNonNull(originalStateTables);
            Objects.requireNonNull(selectedStates); Objects.requireNonNull(dynamicStates);
        }
    }
    private enum Mesh { NORMAL, ALTERNATE, QUERY, AUXILIARY }
    private record Geometry(int vertices, int indices, int count, int stride) {}
    private record VaoKey(int program, Mesh mesh) {}
    private final NativeSolarMaterialGl device;
    private final NativeSolarOcclusionQueries queries;
    private final GeometryStore geometry;
    NativeSolarWork39Gl(NativeSolarMaterialGl actualDevice, NativeSolarOcclusionQueries actualQueries,
                       GeometryStore geometry) {
        RenderSystem.assertOnRenderThread(); device = Objects.requireNonNull(actualDevice); queries = Objects.requireNonNull(actualQueries);
        this.geometry = geometry;
    }

    /**1EF372 copies the element flag byte to18EFE07. All three owned AD20 rows contain1. */
    void element(int originalPoolIndex, NativeSolarWork39.Element source, BoundDraw draw) {
        RenderSystem.assertOnRenderThread();
        Mesh mesh = (source.flags() & 255) != 0 ? Mesh.ALTERNATE : Mesh.NORMAL;
        prepare(draw);
        queries.drawFlare(originalPoolIndex, () -> draw(mesh, draw));
    }

    /**18EFF60 encloses exactly the original48-index query geometry. */
    void query(int originalPoolIndex, BoundDraw draw) {
        RenderSystem.assertOnRenderThread(); prepare(draw); queries.drawQuery(originalPoolIndex, () -> draw(Mesh.QUERY, draw));
    }

    /**1EF5C4..1EF65B uses the separate six-vertex float3 auxiliary mesh without a predicate. */
    void auxiliary(BoundDraw draw) { RenderSystem.assertOnRenderThread(); prepare(draw); draw(Mesh.AUXILIARY, draw); }

    private void prepare(BoundDraw draw) {
        device.bindRaster(draw.pipeline(), draw.vertex(), draw.pixel());
        device.applyOriginalRenderStates(draw.originalStateTables(), draw.selectedStates(), draw.dynamicStates());
    }
    private void draw(Mesh mesh, BoundDraw draw) {
        Geometry source = geometry.mesh(mesh);
        int program = draw.pipeline().vertex().program();
        int vao = geometry.array(mesh, program);
        device.drawOriginalIndexed(vao, draw.framebuffer(), GL11.GL_TRIANGLES, source.count(),
                GL11.GL_UNSIGNED_SHORT, 0L, 0, 1);
    }
    static final class GeometryStore implements AutoCloseable {
        private final NativeSolarOriginalMath math;
        private final Map<Mesh, Geometry> geometry = new HashMap<>();
        private final Map<VaoKey, Integer> vaos = new HashMap<>();

        GeometryStore(NativeSolarOriginalMath math) { this.math = Objects.requireNonNull(math); }

        void prepare(NativeSolarMcFlareRenderer.Prepared source) {
            for (var element : source.elements()) {
                array((element.flags() & 255) != 0 ? Mesh.ALTERNATE : Mesh.NORMAL,
                    source.materials().get(element.material()).pipeline().vertex().program());
            }
            array(Mesh.AUXILIARY,source.materials().get(0x80C0D558).pipeline().vertex().program());
            array(Mesh.QUERY, source.materials().get(0x80C0D541).pipeline().vertex().program());
        }

        private Geometry mesh(Mesh mesh) { return geometry.computeIfAbsent(mesh, this::upload); }

        private int array(Mesh mesh, int program) {
            return vaos.computeIfAbsent(new VaoKey(program, mesh), key -> vertexArray(key, mesh(mesh)));
        }

        private Geometry upload(Mesh mesh) {
        float[] vertices = switch (mesh) {
            case NORMAL -> NativeSolarWork39.normalVertices();
            case ALTERNATE -> NativeSolarWork39.alternateVertices();
            case QUERY -> NativeSolarWork39Query.vertices(math);
            case AUXILIARY -> NativeSolarWork39.auxiliaryVertices();
        };
        short[] indices = mesh == Mesh.QUERY ? NativeSolarWork39Query.indices()
                : NativeSolarWork39.indices(mesh == Mesh.ALTERNATE);
        int originalArrayBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        int originalCopyBuffer = GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
        int vertex = GL15.glGenBuffers(), index = GL15.glGenBuffers();
        try {
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vertex);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STATIC_DRAW);
            //Use COPY_WRITE so uploading indices does not change the caller's currently bound VAO.
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, index);
            GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER, indices, GL15.GL_STATIC_DRAW);
            return new Geometry(vertex, index, indices.length, mesh == Mesh.NORMAL || mesh == Mesh.ALTERNATE ? 16 : 12);
        } catch (RuntimeException failure) {
            GL15.glDeleteBuffers(vertex); GL15.glDeleteBuffers(index); throw failure;
        } finally {
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, originalArrayBuffer);
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, originalCopyBuffer);
        }
    }
        private int vertexArray(VaoKey key, Geometry mesh) {
        int originalVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int originalBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        int vao = GL30.glGenVertexArrays();
        try {
            GL30.glBindVertexArray(vao); GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, mesh.vertices());
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, mesh.indices());
            int position = GL20.glGetAttribLocation(key.program(), "Attribute_POSITION0");
            if (position < 0) throw new IllegalStateException("Original type24 POSITION input is absent");
            GL20.glEnableVertexAttribArray(position);
            boolean hasUv = mesh.stride() == 16;
            GL20.glVertexAttribPointer(position, hasUv ? 2 : 3, GL11.GL_FLOAT, false, mesh.stride(), 0L);
            if (hasUv) {
                int uv = GL20.glGetAttribLocation(key.program(), "Attribute_TEXCOORD0");
                if (uv < 0) throw new IllegalStateException("Original type24 TEXCOORD input is absent");
                GL20.glEnableVertexAttribArray(uv);
                GL20.glVertexAttribPointer(uv, 2, GL11.GL_FLOAT, false, mesh.stride(), 8L);
            }
            return vao;
        } catch (RuntimeException failure) { GL30.glDeleteVertexArrays(vao); throw failure; }
        finally { GL30.glBindVertexArray(originalVao); GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, originalBuffer); }
    }
        @Override public void close() {
            RenderSystem.assertOnRenderThread(); for (int vao : vaos.values()) GL30.glDeleteVertexArrays(vao);
            for (Geometry g : geometry.values()) { GL15.glDeleteBuffers(g.vertices()); GL15.glDeleteBuffers(g.indices()); }
            vaos.clear(); geometry.clear();
        }
    }
}
