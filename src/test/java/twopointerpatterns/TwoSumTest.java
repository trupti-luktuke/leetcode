package twopointerpatterns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Expects 1-based indices (LeetCode 167, "Two Sum II - Input Array Is Sorted"),
 * returned as {smallerIndex, largerIndex}.
 * When no two numbers add up to the target, an IllegalArgumentException is thrown.
 */
class TwoSumTest {

    @Test
    @DisplayName("basic example: [2,7,11,15], target 9 -> [1,2]")
    void basicExample() {
        assertArrayEquals(new int[]{1, 2}, TwoSum.twoSumIndex(new int[]{2, 7, 11, 15}, 9));
    }

    @Test
    @DisplayName("pair not at the start: [2,3,4], target 6 -> [1,3]")
    void pairSpansArray() {
        assertArrayEquals(new int[]{1, 3}, TwoSum.twoSumIndex(new int[]{2, 3, 4}, 6));
    }

    @Test
    @DisplayName("negative numbers: [-1,0], target -1 -> [1,2]")
    void negativeNumbers() {
        assertArrayEquals(new int[]{1, 2}, TwoSum.twoSumIndex(new int[]{-1, 0}, -1));
    }

    @Test
    @DisplayName("duplicates: [1,3,3,8], target 6 -> [2,3]")
    void duplicateValues() {
        assertArrayEquals(new int[]{2, 3}, TwoSum.twoSumIndex(new int[]{1, 3, 3, 8}, 6));
    }

    @Test
    @DisplayName("pair at the end: [1,2,5,9,11], target 20 -> [4,5]")
    void pairAtTheEnd() {
        assertArrayEquals(new int[]{4, 5}, TwoSum.twoSumIndex(new int[]{1, 2, 5, 9, 11}, 20));
    }

    @Test
    @DisplayName("zero target with negatives: [-5,-2,0,2,7], target 0 -> [2,4]")
    void zeroTarget() {
        assertArrayEquals(new int[]{2, 4}, TwoSum.twoSumIndex(new int[]{-5, -2, 0, 2, 7}, 0));
    }

    // ---------- Negative cases: no valid pair -> IllegalArgumentException ----------

    @Test
    @DisplayName("no pair sums to target: [1,2,3,4], target 100 -> exception")
    void noPairThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> TwoSum.twoSumIndex(new int[]{1, 2, 3, 4}, 100));
        assertEquals("No two numbers sum to 100", ex.getMessage());
    }

    @Test
    @DisplayName("same element cannot be used twice: [3,4], target 6 -> exception")
    void cannotReuseSameElement() {
        assertThrows(IllegalArgumentException.class,
                () -> TwoSum.twoSumIndex(new int[]{3, 4}, 6));
    }

    @Test
    @DisplayName("single element: [5], target 5 -> exception")
    void singleElementThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> TwoSum.twoSumIndex(new int[]{5}, 5));
    }

    @Test
    @DisplayName("empty array -> exception")
    void emptyArrayThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> TwoSum.twoSumIndex(new int[]{}, 0));
    }
}
