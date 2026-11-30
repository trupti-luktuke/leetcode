package twopointerpatterns;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * LeetCode 26 - Remove Duplicates from Sorted Array.
 * Contract: returns k = number of unique values, and the first k slots of nums
 * hold those unique values in their original (sorted) order. Slots after k don't matter.
 */
class RemoveDupsTest {

    private RemoveDups removeDups;

    @BeforeEach
    void setUp() {
        removeDups = new RemoveDups();
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> sortedInputs() {
        return Stream.of(
                //            description,                         input,                                  expected unique prefix
                Arguments.of("LeetCode example 1",                  new int[]{1, 1, 2},                     new int[]{1, 2}),
                Arguments.of("LeetCode example 2",                  new int[]{0, 0, 1, 1, 1, 2, 2, 3, 3, 4}, new int[]{0, 1, 2, 3, 4}),
                Arguments.of("single element",                      new int[]{7},                           new int[]{7}),
                Arguments.of("two equal elements",                  new int[]{5, 5},                        new int[]{5}),
                Arguments.of("two different elements",              new int[]{5, 6},                        new int[]{5, 6}),
                Arguments.of("all unique - nothing removed",        new int[]{1, 2, 3, 4, 5},               new int[]{1, 2, 3, 4, 5}),
                Arguments.of("all the same value",                  new int[]{9, 9, 9, 9, 9},               new int[]{9}),
                Arguments.of("duplicates only at the start",        new int[]{1, 1, 1, 2, 3},               new int[]{1, 2, 3}),
                Arguments.of("duplicates only at the end",          new int[]{1, 2, 3, 3, 3},               new int[]{1, 2, 3}),
                Arguments.of("duplicates only in the middle",       new int[]{1, 2, 2, 2, 3},               new int[]{1, 2, 3}),
                Arguments.of("negative numbers and zero",           new int[]{-3, -3, -1, 0, 0, 2},          new int[]{-3, -1, 0, 2}),
                Arguments.of("int extremes",                        new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 0, Integer.MAX_VALUE, Integer.MAX_VALUE},
                                                                                                             new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE})
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: {1} -> {2}")
    @MethodSource("sortedInputs")
    @DisplayName("returns the unique count and compacts unique values to the front")
    void removesDuplicates(String description, int[] input, int[] expectedPrefix) {
        int[] nums = input.clone();

        int k = removeDups.removeDuplicates(nums);

        assertEquals(expectedPrefix.length, k, "unique count for " + description);
        assertArrayEquals(expectedPrefix, Arrays.copyOf(nums, k), "first k elements for " + description);
    }

    @Test
    @DisplayName("all-unique input is left unchanged")
    void allUniqueArrayIsUnchanged() {
        int[] nums = {1, 2, 3, 4};

        removeDups.removeDuplicates(nums);

        assertArrayEquals(new int[]{1, 2, 3, 4}, nums);
    }

    @Test
    @DisplayName("large input: 10,000 elements, each value repeated 10 times")
    void largeInput() {
        int[] nums = new int[10_000];
        for (int i = 0; i < nums.length; i++) nums[i] = i / 10;   // 0..999, each 10 times

        int k = removeDups.removeDuplicates(nums);

        assertEquals(1_000, k);
        for (int i = 0; i < k; i++) assertEquals(i, nums[i]);
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null array -> NullPointerException")
        void nullArrayThrows() {
            assertThrows(NullPointerException.class, () -> removeDups.removeDuplicates(null));
        }

        @Test
        @DisplayName("empty array -> 0 unique values")
        void emptyArrayReturnsZero() {
            assertEquals(0, removeDups.removeDuplicates(new int[]{}));
        }

        static Stream<Arguments> unsortedInputs() {
            return Stream.of(
                    // input violates the "sorted" precondition: only ADJACENT duplicates are removed
                    Arguments.of(new int[]{1, 2, 1},       3, new int[]{1, 2, 1}),
                    Arguments.of(new int[]{2, 2, 1, 1},    2, new int[]{2, 1}),
                    Arguments.of(new int[]{3, 1, 3, 1, 3}, 5, new int[]{3, 1, 3, 1, 3})
            );
        }

        @ParameterizedTest(name = "unsorted {0} -> k={1}, prefix {2}")
        @MethodSource("unsortedInputs")
        @DisplayName("unsorted input: only adjacent duplicates are removed (precondition not met)")
        void unsortedInputRemovesOnlyAdjacentDuplicates(int[] input, int expectedK, int[] expectedPrefix) {
            int[] nums = input.clone();

            int k = removeDups.removeDuplicates(nums);

            assertEquals(expectedK, k);
            assertArrayEquals(expectedPrefix, Arrays.copyOf(nums, k));
        }
    }
}
