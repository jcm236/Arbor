package dev.jcm.arbortest.tests;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.utils.Container;
import dev.jcm.arbor.components.utils.Padding;
import dev.jcm.arbor.components.utils.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.menu.ArborContainerMenu;
import dev.jcm.arbor.menu.UIMenu;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Pad;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.network.chat.Component;

import java.util.Objects;
import java.util.function.Function;

/**
 * Tests sync and actions end to end:
 * - "time" changes every tick on the server (continuous sync)
 * - "level" changes only when a button's action runs on the server (the action and sync round trip)
 */
public class TestSync extends UIMenu {

    public TestSync() {
        // Registered once: this UIMenu is shared by every player, so handlers take the menu and player as arguments.
        action("add_level", (menu, player) -> player.giveExperienceLevels(1));
        action("reset_level", (menu, player) -> player.setExperienceLevels(0));
    }

    @Override
    public void setupSync(ArborContainerMenu menu) {
        // Runs on both sides in this order. The getters only run on the server.
        menu.syncInt("time", () -> (int) (menu.level.getGameTime() % 1_000_000));
        menu.syncInt("level", () -> menu.getPlayer().experienceLevel);
    }

    @Override
    public UIComponent build(Layout layout, Theme theme, ArborContainerMenu menu) {
        return new Container.Builder().withChild(new Padding(new Pad.Builder().all(7).build(),
                new Column.Builder().withSpacing(4).build(
                        new DynamicText<>(menu.<Integer>synced("time"), t -> "Server time: " + t),
                        new DynamicText<>(menu.<Integer>synced("level"), l -> "XP level: " + l),
                        new Button.Builder()
                                .withOnPress(b -> menu.sendAction("add_level"))
                                .build(new Text.Builder("+1 level").build()),
                        new Button.Builder()
                                .withOnPress(b -> menu.sendAction("reset_level"))
                                .build(new Text.Builder("Reset").build())
                ))).build();
    }

    @Override
    public Component getTitle() {
        return Component.literal("Arbor sync test");
    }

    @Override
    public SimpleVec2i getSize() {
        return new SimpleVec2i(140, 90);
    }

    /**
     * Text that follows a variable by polling it each tick.
     */
    private static final class DynamicText<T> extends DynamicUIComponent {
        private final ReadOnlyVariable<T> value;
        private final Function<T, String> format;
        private T shown;

        DynamicText(ReadOnlyVariable<T> value, Function<T, String> format) {
            this.value = value;
            this.format = format;
        }

        @Override
        public void tick() {
            if (!Objects.equals(shown, value.getValue())) rebuild();
        }

        @Override
        public UIComponent build(Layout layout, Theme theme) {
            shown = value.getValue();
            return new Text.Builder(format.apply(shown)).build();
        }
    }
}
