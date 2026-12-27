package org.geysermc.mcprotocollib.protocol.data.game.inventory.property;

/**
 * Container properties of a brewing stand.
 */
public enum BrewingStandProperty implements ContainerProperty {
    /**
     * Ticks remaining until the potions finish brewing.
     * Counts down from {@link #DATA_TOTAL_BREW_TIME} to 0.
     */
    DATA_BREW_TIME,

    /**
     * Brewing operations left from the current fuel.
     */
    DATA_FUEL_USES,

    /**
     * Ticks the current brewing operation takes in total.
     * Usually 400, or less when the brewing stand brews faster.
     */
    DATA_TOTAL_BREW_TIME,

    /**
     * Brewing operations the current fuel provided in total.
     */
    DATA_TOTAL_FUEL_USES;

    private static final BrewingStandProperty[] VALUES = values();

    public static BrewingStandProperty from(int id) {
        return VALUES[id];
    }
}
