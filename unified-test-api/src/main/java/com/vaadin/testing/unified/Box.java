package com.vaadin.testing.unified;

/**
 * Where an element is drawn on the screen: its border box, in CSS pixels, from the top left of the page's Viewport,
 * as the browser lays it out ({@code getBoundingClientRect()}). An element the page doesn't render has an empty box.
 * Read with {@link UnifiedElement#getBox()}, in a real browser.
 *
 * @param x from the Viewport's left edge; negative when scrolled past
 * @param y from the Viewport's top edge; negative when scrolled past
 * @param width at least 0
 * @param height at least 0
 */
public record Box(double x, double y, double width, double height) {

    /**
     * This box as fractions of {@code outer}: {@code 0.25} for a left edge a quarter of the way across it,
     * {@code 0.5} for a width of half of it. What {@code assertThat(wrapper).isPlacedAt(..)} compares.
     *
     * @throws IllegalArgumentException if {@code outer} is empty, so nothing is a fraction of it
     */
    public Box within(Box outer) {
        if (outer.width <= 0 || outer.height <= 0) {
            throw new IllegalArgumentException("Nothing is a fraction of an empty box: " + outer);
        }
        return new Box((x - outer.x) / outer.width, (y - outer.y) / outer.height, width / outer.width,
                height / outer.height);
    }

    /** {@code 120 × 40 at 10, 20}, in CSS pixels, as a failure shows it. */
    @Override
    public String toString() {
        return number(width) + " × " + number(height) + " at " + number(x) + ", " + number(y);
    }

    /** A number of pixels to a tenth: {@code 120}, {@code 12.5}. */
    private static String number(double value) {
        return java.math.BigDecimal.valueOf(Math.round(value * 10) / 10.0).stripTrailingZeros().toPlainString();
    }
}
