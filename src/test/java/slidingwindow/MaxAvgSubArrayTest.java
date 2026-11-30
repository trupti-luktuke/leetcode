package slidingwindow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LeetCode 643 - Maximum Average Subarray I.
 * Contract: returns the largest average over all contiguous subarrays of exactly
 * length k. LeetCode guarantees 1 <= k <= nums.length; the out-of-contract cases
 * below document what this implementation actually does outside that range.
 */
class MaxAvgSubArrayTest {

    private static final double DELTA = 1e-9;

    private MaxAvgSubArray maxAvgSubArray;

    @BeforeEach
    void setUp() {
        maxAvgSubArray = new MaxAvgSubArray();
    }

    /** Reference implementation: recompute every window from scratch. */
    private static double bruteForceMaxAvg(int[] nums, int k) {
        long best = Long.MIN_VALUE;
        for (int start = 0; start + k <= nums.length; start++) {
            long sum = 0;
            for (int i = start; i < start + k; i++) sum += nums[i];
            best = Math.max(best, sum);
        }
        return (double) best / k;
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                        input,                               k,  expected average
                Arguments.of("LeetCode example 1",                new int[]{1, 12, -5, -6, 50, 3},      4,  12.75),
                Arguments.of("LeetCode example 2",                new int[]{5},                         1,  5.0),
                Arguments.of("k = 1 picks the largest element",   new int[]{1, 12, -5, -6, 50, 3},      1,  50.0),
                Arguments.of("k = length averages everything",    new int[]{1, 2, 3, 4},                4,  2.5),
                Arguments.of("best window at the start",          new int[]{10, 1, 1, 1},               2,  5.5),
                Arguments.of("best window at the end",            new int[]{1, 1, 1, 10},               2,  5.5),
                Arguments.of("best window in the middle",         new int[]{1, 1, 9, 9, 1, 1},          2,  9.0),
                Arguments.of("all values equal",                  new int[]{3, 3, 3, 3},                2,  3.0),
                Arguments.of("all negative",                      new int[]{-1, -2, -3, -4},            2,  -1.5),
                Arguments.of("all negative, k = 1",               new int[]{-1, -2, -3, -4},            1,  -1.0),
                Arguments.of("all zeros",                         new int[]{0, 0, 0},                   2,  0.0),
                Arguments.of("negatives straddled by positives",  new int[]{5, -10, 5},                 3,  0.0),
                Arguments.of("non-integer average",               new int[]{1, 2},                      2,  1.5),
                Arguments.of("ties pick the same value",          new int[]{4, 0, 4, 0},                2,  2.0),
                // a window sum past Integer.MAX_VALUE: only correct because the running sum is a long
                Arguments.of("window sum overflows int",          new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE},
                                                                                                        2,  2147483647.0),
                Arguments.of("window sum underflows int",         new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE},
                                                                                                        2,  -2147483648.0)
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: k={2} -> {3}")
    @MethodSource("inputs")
    @DisplayName("returns the largest average over all windows of length k")
    void returnsMaxAverage(String description, int[] nums, int k, double expectedAverage) {
        assertEquals(expectedAverage, maxAvgSubArray.findMaxAvg(nums.clone(), k), DELTA, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("agrees with the recompute-every-window reference")
    void agreesWithBruteForce(String description, int[] nums, int k, double ignoredExpectedAverage) {
        assertEquals(bruteForceMaxAvg(nums, k), maxAvgSubArray.findMaxAvg(nums.clone(), k), DELTA, description);
    }

    @Test
    @DisplayName("does not modify the input array")
    void doesNotModifyInput() {
        int[] nums = {1, 12, -5, -6, 50, 3};

        maxAvgSubArray.findMaxAvg(nums, 4);

        assertArrayEquals(new int[]{1, 12, -5, -6, 50, 3}, nums);
    }

    @Test
    @DisplayName("every k from 1 to length agrees with the reference")
    void everyWindowSizeAgreesWithReference() {
        int[] nums = {4, -3, 7, 0, -1, 9, 2, -8, 5};

        for (int k = 1; k <= nums.length; k++) {
            assertEquals(bruteForceMaxAvg(nums, k), maxAvgSubArray.findMaxAvg(nums.clone(), k), DELTA, "k = " + k);
        }
    }

    @Test
    @DisplayName("the returned average never exceeds the largest element")
    void averageIsBoundedByTheLargestElement() {
        int[] nums = {4, -3, 7, 0, -1, 9, 2, -8, 5};
        int max = 9;

        for (int k = 1; k <= nums.length; k++) {
            assertTrue(maxAvgSubArray.findMaxAvg(nums.clone(), k) <= max + DELTA, "k = " + k);
        }
    }

    @Test
    @DisplayName("large random input matches the reference")
    void largeRandomInputMatchesReference() {
        Random random = new Random(42);   // fixed seed: reproducible
        int[] nums = new int[10_000];
        for (int i = 0; i < nums.length; i++) nums[i] = random.nextInt(20_001) - 10_000;

        assertEquals(bruteForceMaxAvg(nums, 500), maxAvgSubArray.findMaxAvg(nums.clone(), 500), DELTA);
    }

    @Test
    @DisplayName("large input of extreme values: sum stays correct in a long")
    void largeInputOfExtremeValues() {
        int[] nums = new int[1_000];
        java.util.Arrays.fill(nums, Integer.MAX_VALUE);

        assertEquals((double) Integer.MAX_VALUE, maxAvgSubArray.findMaxAvg(nums, 1_000), DELTA);
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null array -> NullPointerException")
        void nullArrayThrows() {
            assertThrows(NullPointerException.class, () -> maxAvgSubArray.findMaxAvg(null, 1));
        }

        @Test
        @DisplayName("k larger than the array -> ArrayIndexOutOfBoundsException")
        void kLargerThanArrayThrows() {
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> maxAvgSubArray.findMaxAvg(new int[]{1, 2, 3}, 4));
        }

        @Test
        @DisplayName("empty array with k = 1 -> ArrayIndexOutOfBoundsException")
        void emptyArrayThrows() {
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> maxAvgSubArray.findMaxAvg(new int[]{}, 1));
        }
    }

    @Nested
    @DisplayName("out of contract: k outside 1..nums.length")
    class OutOfContract {

        @Test
        @DisplayName("k = 0 divides by zero -> NaN")
        void zeroWindowIsNaN() {
            assertTrue(Double.isNaN(maxAvgSubArray.findMaxAvg(new int[]{1, 2, 3}, 0)),
                    "0/0 in double arithmetic is NaN, not an exception");
        }

        @Test
        @DisplayName("empty array with k = 0 -> NaN")
        void emptyArrayWithZeroWindowIsNaN() {
            assertTrue(Double.isNaN(maxAvgSubArray.findMaxAvg(new int[]{}, 0)));
        }

        @Test
        @DisplayName("negative k -> ArrayIndexOutOfBoundsException")
        void negativeWindowThrows() {
            // the fill loop is skipped, but the slide loop starts at i = k, so it reads nums[-1]
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> maxAvgSubArray.findMaxAvg(new int[]{1, 2, 3}, -1));
        }
    }
}
