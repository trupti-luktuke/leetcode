package twopointerpatterns;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * LeetCode 42 - Trapping Rain Water.
 * Contract: returns the total water trapped above the bars. Water above index i is
 * min(maxLeft, maxRight) - height[i], never negative. Terrain that cannot hold water
 * (fewer than three bars, monotonic, or flat) traps 0.
 */
class TrappingRainWaterTest {

    private TrappingRainWater trappingRainWater;

    @BeforeEach
    void setUp() {
        trappingRainWater = new TrappingRainWater();
    }

    /** Reference implementation using prefix/suffix maxima - the definition, spelled out. */
    private static int bruteForceTrap(int[] height) {
        int n = height.length;
        if (n == 0) return 0;

        int[] leftMax = new int[n];
        int[] rightMax = new int[n];

        leftMax[0] = height[0];
        for (int i = 1; i < n; i++) leftMax[i] = Math.max(leftMax[i - 1], height[i]);

        rightMax[n - 1] = height[n - 1];
        for (int i = n - 2; i >= 0; i--) rightMax[i] = Math.max(rightMax[i + 1], height[i]);

        int water = 0;
        for (int i = 0; i < n; i++) water += Math.min(leftMax[i], rightMax[i]) - height[i];
        return water;
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                        input,                                          expected water
                Arguments.of("LeetCode example 1",                new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1},  6),
                Arguments.of("LeetCode example 2",                new int[]{4, 2, 0, 3, 2, 5},                    9),
                Arguments.of("single one-deep valley",            new int[]{2, 0, 2},                             2),
                Arguments.of("two separate valleys",              new int[]{3, 0, 2, 0, 4},                       7),
                Arguments.of("deep narrow well",                  new int[]{5, 0, 5},                             5),
                Arguments.of("wide flat basin",                   new int[]{3, 0, 0, 0, 3},                       9),
                Arguments.of("stepped basin",                     new int[]{5, 1, 2, 1, 5},                      11),
                Arguments.of("shorter wall caps the water",       new int[]{9, 0, 1},                             1),
                Arguments.of("strictly increasing - no basin",    new int[]{1, 2, 3, 4, 5},                       0),
                Arguments.of("strictly decreasing - no basin",    new int[]{5, 4, 3, 2, 1},                       0),
                Arguments.of("flat terrain",                      new int[]{3, 3, 3, 3},                          0),
                Arguments.of("all zeros",                         new int[]{0, 0, 0},                             0),
                Arguments.of("peak in the middle traps nothing",  new int[]{1, 2, 3, 2, 1},                       0),
                Arguments.of("trailing wall only",                new int[]{0, 0, 5},                             0)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: {1} -> {2}")
    @MethodSource("inputs")
    @DisplayName("returns the total water trapped")
    void returnsTrappedWater(String description, int[] height, int expectedWater) {
        assertEquals(expectedWater, trappingRainWater.trap(height.clone()), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("agrees with the prefix/suffix-maxima reference")
    void agreesWithBruteForce(String description, int[] height, int ignoredExpectedWater) {
        assertEquals(bruteForceTrap(height), trappingRainWater.trap(height.clone()), description);
    }

    @Test
    @DisplayName("does not modify the input array")
    void doesNotModifyInput() {
        int[] height = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};

        trappingRainWater.trap(height);

        assertArrayEquals(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}, height);
    }

    @Test
    @DisplayName("large basin: two walls of 1,000 around 1,000 empty cells")
    void largeBasin() {
        int[] height = new int[1_002];
        height[0] = 1_000;
        height[1_001] = 1_000;

        assertEquals(1_000_000, trappingRainWater.trap(height));
    }

    @Test
    @DisplayName("large sawtooth terrain matches the reference")
    void largeSawtoothMatchesReference() {
        int[] height = new int[10_000];
        for (int i = 0; i < height.length; i++) height[i] = (i % 2 == 0) ? 0 : 1;

        assertEquals(bruteForceTrap(height), trappingRainWater.trap(height.clone()));
    }

    @Test
    @DisplayName("large random terrain matches the reference")
    void largeRandomMatchesReference() {
        Random random = new Random(42);   // fixed seed: reproducible
        int[] height = new int[5_000];
        for (int i = 0; i < height.length; i++) height[i] = random.nextInt(100);

        assertEquals(bruteForceTrap(height), trappingRainWater.trap(height.clone()));
    }

    @Test
    @DisplayName("flat terrain of every height from 0 to 50 traps nothing")
    void flatTerrainTrapsNothing() {
        for (int h = 0; h <= 50; h++) {
            int[] height = new int[20];
            Arrays.fill(height, h);

            assertEquals(0, trappingRainWater.trap(height), "flat terrain at height " + h);
        }
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null array -> NullPointerException")
        void nullArrayThrows() {
            assertThrows(NullPointerException.class, () -> trappingRainWater.trap(null));
        }

        @Test
        @DisplayName("empty array -> 0")
        void emptyArray() {
            assertEquals(0, trappingRainWater.trap(new int[]{}));
        }

        @Test
        @DisplayName("single bar -> 0")
        void singleBar() {
            assertEquals(0, trappingRainWater.trap(new int[]{7}));
        }

        @Test
        @DisplayName("two bars cannot trap water -> 0")
        void twoBars() {
            assertEquals(0, trappingRainWater.trap(new int[]{5, 5}));
        }
    }
}
