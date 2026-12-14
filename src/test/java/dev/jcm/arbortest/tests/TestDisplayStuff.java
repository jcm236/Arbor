package dev.jcm.arbortest.tests;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.BoundText;
import dev.jcm.arbor.components.display.EnergyBar;
import dev.jcm.arbor.components.display.FluidTank;
import dev.jcm.arbor.components.display.ProgressBar;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.layout.Direction;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

public class TestDisplayStuff implements UIComponent {

    private static final int ENERGY_CAPACITY = 10_000;
    private static final int TANK_CAPACITY = 8_000;

    private final Variable<Float> progress = new Variable<>(0f);
    private final Variable<Integer> energy = new Variable<>(0);
    private final Variable<Integer> capacity = new Variable<>(ENERGY_CAPACITY);
    private final Variable<FluidStack> water = new Variable<>(FluidStack.EMPTY, FluidStack::isFluidStackIdentical);
    private final Variable<FluidStack> lava = new Variable<>(new FluidStack(Fluids.LAVA, TANK_CAPACITY / 2), FluidStack::isFluidStackIdentical);
    private int ticks;

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Center(new Column.Builder().withSpacing(8).build(new Row.Builder().withSpacing(4).build(new ProgressBar(progress, new SimpleVec2i(60, 8), Direction.RIGHT, 0xFF20C020), new ProgressBar(progress, new SimpleVec2i(60, 8), Direction.LEFT, 0xFF2080F0)), new Row.Builder().withSpacing(8).build(new ProgressBar(progress, new SimpleVec2i(8, 50), Direction.UP, 0xFFF0C020), new ProgressBar(progress, new SimpleVec2i(8, 50), Direction.DOWN, 0xFFC020F0), new EnergyBar(energy, capacity, new SimpleVec2i(12, 50)), new FluidTank(water, TANK_CAPACITY, new SimpleVec2i(18, 50)), new FluidTank(lava, TANK_CAPACITY, new SimpleVec2i(34, 50)) // wider than one 16px tile
        ), new BoundText<>(progress, p -> "progress = " + Math.round(p * 100) + "%"), new Ticker(this::step)));
    }

    /**
     * Sweeps everything from empty to full over 5 seconds, then starts again.
     */
    private void step() {
        ticks++;
        float t = (ticks % 100) / 100f;
        progress.setValue(t);
        energy.setValue(Math.round(ENERGY_CAPACITY * t));
        int amount = Math.round(TANK_CAPACITY * t);
        water.setValue(amount == 0 ? FluidStack.EMPTY : new FluidStack(Fluids.WATER, amount));
    }

    /**
     * Runs an action every tick and draws nothing.
     */
    private static final class Ticker extends DynamicUIComponent {
        private final Runnable action;

        Ticker(Runnable action) {
            this.action = action;
        }

        @Override
        public void tick() {
            action.run();
        }

        @Override
        public UIComponent build(Layout layout, Theme theme) {
            return null;
        }
    }
}