package dev.jcm.arbor.components.overlay;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.components.utils.Container;
import dev.jcm.arbor.components.layout.Padding;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.overlay.OverlayHandle;
import dev.jcm.arbor.overlay.Overlays;
import dev.jcm.arbor.utils.FlexSizeBehaviour;
import dev.jcm.arbor.utils.Pad;
import dev.jcm.arbor.utils.Size;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class Dialog {
    public static OverlayHandle open(Component title, UIComponent body, DialogButton... buttons) {
        AtomicReference<OverlayHandle> handle = new AtomicReference<>();
        List<UIComponent> row = new ArrayList<>();
        for (DialogButton button : buttons) {
            row.add(new Button.Builder()
                    .withOnPress(b -> {
                        handle.get().close();
                        button.onPress().run();
                    })
                    .withSize(Size.staticSize(60, 20))
                    .build(new Center(new Text.Builder(button.label()).build())));
        }
        UIComponent content = new Container.Builder().withSizeBehaviour(FlexSizeBehaviour.MIN).withChild(
                new Padding(new Pad.Builder().all(7).build(), new Column.Builder().withSpacing(6).build(
                        new Text.Builder(title).build(),
                        body,
                        new Row.Builder().withSpacing(4).build(row)))).build();
        handle.set(Overlays.open(content, null, true, false));
        return handle.get();
    }

    public record DialogButton(Component label, Runnable onPress) {
    }
}