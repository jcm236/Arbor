package dev.jcm.arbor.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector2d;

public final class ScrollTranslation extends Transformation {
    private int offset;    // scrolling down makes this guy negative

    public ScrollTranslation() {
        super(new Matrix4f(), new Matrix4f());
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    @Override
    public void transform(PoseStack poseStack) {
        poseStack.translate(0, offset, 0);
    }

    @Override
    public SimpleVec2i transformPoint(SimpleVec2i pos) {
        return new SimpleVec2i(pos.x(), pos.y() - offset);
    }

    @Override
    public void transformPoint(Vector2d pos) {
        pos.y -= offset;
    }
}
