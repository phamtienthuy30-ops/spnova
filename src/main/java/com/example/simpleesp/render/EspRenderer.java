package com.example.simpleesp.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuBuffer.MappedView;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

public final class EspRenderer implements AutoCloseable {
   private static final RenderPipeline PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("simpleesp", "pipeline/esp_filled_through_walls"))
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .build()
   );
   private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   private static final Vector3f MODEL_OFFSET = new Vector3f();
   private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
   private final BufferAllocator allocator = new BufferAllocator(786432);
   private BufferBuilder buffer;
   private MappableRingBuffer vertexBuffer;

   public EspRenderer() {
   }

   public BufferBuilder buf() {
      if (this.buffer == null) {
         this.buffer = new BufferBuilder(this.allocator, PIPELINE.getVertexFormatMode(), PIPELINE.getVertexFormat());
      }

      return this.buffer;
   }

   public void flush(MinecraftClient mc) {
      if (this.buffer != null) {
         BuiltBuffer built = this.buffer.end();
         DrawParameters drawState = built.getDrawParameters();
         VertexFormat format = drawState.comp_749();
         GpuBuffer vertices = this.upload(drawState, format, built);
         this.draw(mc, built, drawState, vertices);
         this.vertexBuffer.rotate();
         this.buffer = null;
      }
   }

   public void discard() {
      if (this.buffer != null) {
         try {
            BuiltBuffer md = this.buffer.endNullable();
            if (md != null) {
               md.close();
            }
         } catch (RuntimeException var2) {
         }

         this.buffer = null;
      }
   }

   private GpuBuffer upload(DrawParameters drawState, VertexFormat format, BuiltBuffer built) {
      int size = drawState.comp_750() * format.getVertexSize();
      if (this.vertexBuffer == null || this.vertexBuffer.size() < size) {
         if (this.vertexBuffer != null) {
            this.vertexBuffer.close();
         }

         this.vertexBuffer = new MappableRingBuffer(() -> "simpleesp vertex buffer", 34, size);
      }

      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
      MappedView view = encoder.mapBuffer(this.vertexBuffer.getBlocking().slice(0L, built.getBuffer().remaining()), false, true);

      try {
         MemoryUtil.memCopy(built.getBuffer(), view.data());
      } catch (Throwable var10) {
         if (view != null) {
            try {
               view.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (view != null) {
         view.close();
      }

      return this.vertexBuffer.getBlocking();
   }

   private void draw(MinecraftClient mc, BuiltBuffer built, DrawParameters drawState, GpuBuffer vertices) {
      GpuBuffer indices;
      IndexType indexType;
      if (PIPELINE.getVertexFormatMode() == DrawMode.QUADS) {
         built.sortQuads(this.allocator, RenderSystem.getProjectionType().getVertexSorter());
         indices = PIPELINE.getVertexFormat().uploadImmediateIndexBuffer(built.getSortedBuffer());
         indexType = built.getDrawParameters().comp_753();
      } else {
         ShapeIndexBuffer shape = RenderSystem.getSequentialBuffer(PIPELINE.getVertexFormatMode());
         indices = shape.getIndexBuffer(drawState.comp_751());
         indexType = shape.getIndexType();
      }

      GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
         .write(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);
      RenderPass pass = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(
            () -> "simpleesp render pass", mc.getFramebuffer().getColorAttachmentView(), OptionalInt.empty(), mc.getFramebuffer().getDepthAttachmentView(), OptionalDouble.empty()
         );

      try {
         pass.setPipeline(PIPELINE);
         RenderSystem.bindDefaultUniforms(pass);
         pass.setUniform("DynamicTransforms", transforms);
         pass.setVertexBuffer(0, vertices);
         pass.setIndexBuffer(indices, indexType);
         pass.drawIndexed(0, 0, drawState.comp_751(), 1);
      } catch (Throwable var12) {
         if (pass != null) {
            try {
               pass.close();
            } catch (Throwable var11) {
               var12.addSuppressed(var11);
            }
         }

         throw var12;
      }

      if (pass != null) {
         pass.close();
      }

      built.close();
   }

   @Override
   public void close() {
      this.allocator.close();
      if (this.vertexBuffer != null) {
         this.vertexBuffer.close();
         this.vertexBuffer = null;
      }
   }
}
