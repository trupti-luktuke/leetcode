package twopointerpatterns;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * LeetCode 11 - Container With Most Water.
 * Contract: returns the largest area (width x shorter height) formed by any two lines.
 * Fewer than two lines means no container, so the area is 0.
 */
class WaterContainerTest {

    private WaterContainer waterContainer;

    @BeforeEach
    void setUp() {
        waterContainer = new WaterContainer();
    }

    /** Brute-force reference: every pair, so the two-pointer shortcut is checked against the definition. */
    private static int bruteForceMaxArea(int[] height) {
        int best = 0;
        for (int i = 0; i < height.length; i++) {
            for (int j = i + 1; j < height.length; j++) {
                best = Math.max(best, (j - i) * Math.min(height[i], height[j]));
            }
        }
        return best;
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                          input,                               expected area
                Arguments.of("LeetCode example 1",                  new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}, 49),
                Arguments.of("LeetCode example 2",                  new int[]{1, 1},                      1),
                Arguments.of("two unequal lines",                   new int[]{5, 9},                      5),
                Arguments.of("widest pair wins",                    new int[]{4, 3, 2, 1, 4},             16),
                Arguments.of("tall walls at both ends",             new int[]{100, 1, 1, 1, 100},         400),
                Arguments.of("narrow but tall pair wins",           new int[]{2, 3, 4, 5, 18, 17, 6},     17),
                Arguments.of("inner pair beats the outer pair",     new int[]{1, 2, 4, 3},                4),
                Arguments.of("symmetric dip",                       new int[]{1, 2, 1},                   2),
                Arguments.of("strictly increasing",                 new int[]{1, 2, 3, 4, 5},             6),
                Arguments.of("strictly decreasing",                 new int[]{5, 4, 3, 2, 1},             6),
                Arguments.of("all lines the same height",           new int[]{3, 3, 3, 3},                9),
                Arguments.of("zero-height lines hold nothing",      new int[]{0, 2, 0},                   0),
                Arguments.of("all zeros",                           new int[]{0, 0, 0},                   0),
                Arguments.of("single tall line is unusable",        new int[]{0, 0, 9, 0, 0},             0)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: {1} -> {2}")
    @MethodSource("inputs")
    @DisplayName("returns the largest area any two lines can hold")
    void returnsMaxArea(String description, int[] height, int expectedArea) {
        assertEquals(expectedArea, waterContainer.maxArea(height.clone()), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("agrees with the brute-force all-pairs reference")
    void agreesWithBruteForce(String description, int[] height, int ignoredExpectedArea) {
        assertEquals(bruteForceMaxArea(height), waterContainer.maxArea(height.clone()), description);
    }

    @Test
    @DisplayName("does not modify the input array")
    void doesNotModifyInput() {
        int[] height = {1, 8, 6, 2, 5, 4, 8, 3, 7};

        waterContainer.maxArea(height);

        assertArrayEquals(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}, height);
    }

    @Test
    @DisplayName("large flat input: 10,000 lines of height 1")
    void largeFlatInput() {
        int[] height = new int[10_000];
        java.util.Arrays.fill(height, 1);

        assertEquals(9_999, waterContainer.maxArea(height));
    }

    @Test
    @DisplayName("large random input matches brute force")
    void largeRandomInputMatchesBruteForce() {
        java.util.Random random = new java.util.Random(42);   // fixed seed: reproducible
        int[] height = new int[500];
        for (int i = 0; i < height.length; i++) height[i] = random.nextInt(1_000);

        assertEquals(bruteForceMaxArea(height), waterContainer.maxArea(height.clone()));
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null array -> NullPointerException")
        void nullArrayThrows() {
            assertThrows(NullPointerException.class, () -> waterContainer.maxArea(null));
        }

        @Test
        @DisplayName("empty array -> no container, area 0")
        void emptyArray() {
            assertEquals(0, waterContainer.maxArea(new int[]{}));
        }

        @Test
        @DisplayName("single line -> no container, area 0")
        void singleLine() {
            assertEquals(0, waterContainer.maxArea(new int[]{7}));
        }
    }
}
