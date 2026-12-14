package dev.jcm.arbor.components.utils;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class Tabs extends DynamicUIComponent {
    private final List<Component> titles;
    private final List<UIComponent> pages;   // create pages once, so their state survives switching
    private int selected;

    public Tabs(List<Component> titles, List<UIComponent> pages) {
        this.titles = titles;
        this.pages = pages;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        List<UIComponent> buttons = new ArrayList<>();
        for (int i = 0; i < titles.size(); i++) {
            int index = i;
            Component title = i == selected ? titles.get(i).copy().withStyle(ChatFormatting.UNDERLINE) : titles.get(i);
            buttons.add(new Button.Builder()
                    .withSize(Size.staticSize(60, 20))
                    .withOnPress(b -> {
                        selected = index;
                        rebuild();
                    }).build(new Center(new Text.Builder(title).build())));
        }
        return new Column.Builder().withSpacing(4).build(new Row.Builder().withSpacing(2).build(buttons), pages.get(selected));
    }
}
