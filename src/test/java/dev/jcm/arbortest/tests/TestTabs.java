package dev.jcm.arbortest.tests;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.BoundText;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.components.interactable.ListView;
import dev.jcm.arbor.components.interactable.NumberSpinner;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.components.utils.Tabs;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class TestTabs implements UIComponent {

    private final Variable<Integer> count = new Variable<>(10);

    // Tabs owns its selected index, and the pages own their state (ListView scroll), so the whole
    // thing is created once here. Creating it in build() would reset both on every relayout.
    private final Tabs tabs = new Tabs(List.of(Component.literal("Spinner"), Component.literal("List"), Component.literal("Text")), List.of(new Column.Builder().withSpacing(4).build(new NumberSpinner(count, 0, 99, 1), new BoundText<>(count, c -> "count = " + c)), new Sized(Size.staticSize(120, 80), new ListView.Builder().withSpacing(2).build(rows())), new Text.Builder("Third page").build()));

    private static List<UIComponent> rows() {
        List<UIComponent> rows = new ArrayList<>();
        for (int i = 1; i <= 20; i++) rows.add(new Text.Builder("Row " + i).build());
        return rows;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Center(tabs);
    }
}