package dev.jcm.arbor.components.overlay;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.utils.Container;
import dev.jcm.arbor.components.layout.Padding;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.overlay.OverlayHandle;
import dev.jcm.arbor.overlay.Overlays;
import dev.jcm.arbor.utils.FlexSizeBehaviour;
import dev.jcm.arbor.utils.Pad;
import dev.jcm.arbor.utils.SimpleVec2i;
import dev.jcm.arbor.utils.Size;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class ContextMenu {
    public static OverlayHandle open(SimpleVec2i at, List<Item> items) {
        AtomicReference<OverlayHandle> handle = new AtomicReference<>();
        List<UIComponent> rows = new ArrayList<>();
        for (Item item : items) {
            rows.add(new Button.Builder().withOnPress(b -> {
                        handle.get().close();
                        item.action().run();
                    }).withSize(Size.staticSize(100, 16))
                    .build(new Text.Builder(item.label()).build()));
        }
        UIComponent content = new Container.Builder().withSizeBehaviour(FlexSizeBehaviour.MIN).withChild(new Padding(new Pad.Builder().all(2).build(), new Column.Builder().withSpacing(1).build(rows))).build();
        handle.set(Overlays.open(content, at, false, true));
        return handle.get();
    }

    public record Item(Component label, Runnable action) {
    }
}
