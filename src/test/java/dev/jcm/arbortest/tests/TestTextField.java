package dev.jcm.arbortest.tests;

import dev.jcm.arbor.Arbor;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.interactable.TextField;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import net.minecraft.network.chat.Component;

public class TestTextField implements UIComponent {
    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Center(
                new Column.Builder().withSpacing(5).build(
                        new Sized(
                                Size.staticSize(200, 20),
                                new TextField.Builder()
                                        .withHintText(Component.literal("Hint Text"))
                                        .withOnChange(Arbor.LOGGER::info).build()
                        ),
                        new Button.Builder()
                                .withOnPress((d) -> Arbor.LOGGER.info("meow"))
                                .build(new Text.Builder("meow").build())
                )
        );
    }
}
