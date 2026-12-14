package dev.jcm.arbor.build;

import com.mojang.blaze3d.platform.Window;
import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.overlay.OverlayHandle;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class BuiltUI {
    private final BuildContext context;
    private final List<OpenOverlay> overlays = new ArrayList<>();

    private final AbstractContainerEventHandler overlayInput = new AbstractContainerEventHandler() {
        @Override
        public @NotNull List<? extends GuiEventListener> children() {
            return overlays.isEmpty() ? List.of() : top().ctx.eventListeners();
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            if (overlays.isEmpty()) return false;
            OpenOverlay top = top();
            if (top.contains(x, y)) {
                super.mouseClicked(x, y, button);
                return true;
            }
            if (top.closeOnOutside) {
                top.close();
                return true;
            }
            return top.modal;
        }

        @Override
        public boolean mouseScrolled(double x, double y, double delta) {
            if (overlays.isEmpty()) return false;
            if (top().contains(x, y)) {
                super.mouseScrolled(x, y, delta);
                return true;
            } else {
                return top().modal;
            }
        }

        @Override
        public boolean keyPressed(int key, int scanCode, int modifiers) {
            if (overlays.isEmpty()) return false;
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                top().close();
                return true;
            }
            return super.keyPressed(key, scanCode, modifiers) || top().modal;
        }

        @Override
        public boolean isMouseOver(double x, double y) {
            return !overlays.isEmpty();
        }
    };
    private boolean built;
    private Layout layout;
    private Theme theme;
    private UIComponent root;

    public BuiltUI() {
        this(new ArrayList<>());
    }

    public BuiltUI(List<GuiEventListener> listenerSink) {
        this.context = new BuildContext(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), listenerSink, new ArrayList<>());
    }

    public void build(Layout layout, Theme theme, UIComponent root) {
        this.layout = layout.copy();
        this.theme = theme;
        this.root = root;
        layoutAll();
    }

    private void layoutAll() {
        destroyRoot();
        context.clear();
        context.eventListeners().add(overlayInput);
        UIBuilder.build(layout.copy(), theme, root, context);
        for (OpenOverlay overlay : this.overlays) {
            if (!overlay.isOpen()) continue;
            overlay.build();
        }
        built = true;
    }

    private void destroyRoot() {
        for (DynamicUIComponent c : context.dynamicUIComponents()) c.destroyTree();
    }

    public void destroy() {
        this.destroyRoot();
        for (OpenOverlay o : new ArrayList<>(overlays)) {
            o.close();
        }
    }

    public void tick() {
        if (built && UIBuilder.rebuildAndTickDynamicUIComponents(context.dynamicUIComponents())) {
            this.layoutAll();
        }
        for (OpenOverlay o : new ArrayList<>(this.overlays)) { // CME fuel otherwise maybe
            if (UIBuilder.rebuildAndTickDynamicUIComponents(o.ctx.dynamicUIComponents())) {
                o.build();
            }
        }
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        boolean blocked = !overlays.isEmpty() && top().modal;
        for (Renderable r : context.renderables()) {
            r.render(g, blocked ? -1 : mx, blocked ? -1 : my, pt);
        }
    }

    private OpenOverlay top() {
        return overlays.get(overlays.size() - 1);
    }

    public void renderTooltips(GuiGraphics g, int mx, int my, float pt) {
        boolean blocked = !overlays.isEmpty() && top().modal;
        for (Renderable r : context.tooltips()) {
            r.render(g, blocked ? -1 : mx, blocked ? -1 : my, pt);
        }
    }

    public void renderOverlays(GuiGraphics g, int mx, int my, float pt) {
        if (overlays.isEmpty()) return;
        Window window = Minecraft.getInstance().getWindow();
        OpenOverlay top = top();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (OpenOverlay overlay : overlays) {
            boolean blocked = overlay != top;
            int omx = blocked ? -1 : mx;
            int omy = blocked ? -1 : my;
            if (overlay.modal) g.fill(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), 0x80000000);
            for (Renderable r : overlay.ctx.renderables()) r.render(g, omx, omy, pt);
            for (Renderable r : overlay.ctx.tooltips()) r.render(g, omx, omy, pt);
        }
        g.pose().popPose();
    }

    public OverlayHandle openOverlay(UIComponent content, @Nullable SimpleVec2i anchor, boolean modal, boolean closeOnOutside) {
        OpenOverlay overlay = new OpenOverlay(content, anchor, modal, closeOnOutside);
        overlay.build();
        overlays.add(overlay);
        return overlay;
    }

    public boolean hasOverlays() {
        return !overlays.isEmpty();
    }

    private final class OpenOverlay implements OverlayHandle {
        final UIComponent content;
        final @Nullable SimpleVec2i anchor;
        final boolean modal, closeOnOutside;
        final BuildContext ctx = new BuildContext();
        SimpleVec2i pos = SimpleVec2i.zero(), size = SimpleVec2i.zero();

        private OpenOverlay(UIComponent content, @Nullable SimpleVec2i anchor, boolean modal, boolean closeOnOutside) {
            this.content = content;
            this.anchor = anchor;
            this.modal = modal;
            this.closeOnOutside = closeOnOutside;
        }

        void build() {
            for (DynamicUIComponent d : ctx.dynamicUIComponents()) d.destroyTree();
            ctx.clear();
            Window window = Minecraft.getInstance().getWindow();
            int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
            size = UIBuilder.measure(new Layout(w, h), theme, content);
            pos = anchor == null ? new SimpleVec2i((w - size.x()) / 2, (h - size.y()) / 2)          // centred
                    : new SimpleVec2i(Math.max(0, Math.min(anchor.x(), w - size.x())),  // kept on screen
                    Math.max(0, Math.min(anchor.y(), h - size.y())));
            UIBuilder.build(new Layout(size.x(), size.y(), pos.x(), pos.y()), theme, content, ctx);
        }

        boolean contains(double x, double y) {
            return SimpleVec2i.within((int) x, (int) y, pos, size);
        }

        @Override
        public void close() {
            if (overlays.remove(this)) {
                for (DynamicUIComponent d : ctx.dynamicUIComponents()) d.destroyTree();
            }
        }

        @Override
        public boolean isOpen() {
            return overlays.contains(this);
        }
    }
}
