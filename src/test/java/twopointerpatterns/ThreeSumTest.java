package twopointerpatterns;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LeetCode 15 - 3Sum.
 * Contract: returns every unique triplet that sums to zero. Triplets may come back in
 * any order, so these tests compare them as a set; each triplet itself is expected in
 * ascending order. Note the method sorts the caller's array in place.
 */
class ThreeSumTest {

    private ThreeSum threeSum;

    @BeforeEach
    void setUp() {
        threeSum = new ThreeSum();
    }

    /** Order-insensitive view of the result, so the tests pin the contract and not the traversal order. */
    private static Set<List<Integer>> asSet(List<List<Integer>> triplets) {
        return new HashSet<>(triplets);
    }

    private static Set<List<Integer>> expected(int[]... triplets) {
        Set<List<Integer>> set = new HashSet<>();
        for (int[] t : triplets) {
            List<Integer> triplet = new ArrayList<>(t.length);
            for (int v : t) triplet.add(v);
            set.add(triplet);
        }
        return set;
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                       input,                              expected triplets
                Arguments.of("LeetCode example 1",               new int[]{-1, 0, 1, 2, -1, -4},
                        new int[][]{{-1, -1, 2}, {-1, 0, 1}}),
                Arguments.of("LeetCode example 2 - no triplet",  new int[]{0, 1, 1},
                        new int[][]{}),
                Arguments.of("LeetCode example 3 - all zeros",   new int[]{0, 0, 0},
                        new int[][]{{0, 0, 0}}),
                Arguments.of("four zeros - still one triplet",   new int[]{0, 0, 0, 0},
                        new int[][]{{0, 0, 0}}),
                Arguments.of("exactly one triplet",              new int[]{-1, 0, 1},
                        new int[][]{{-1, 0, 1}}),
                Arguments.of("unsorted input is handled",        new int[]{2, -1, -1},
                        new int[][]{{-1, -1, 2}}),
                Arguments.of("all positive - none",              new int[]{1, 2, 3, 4},
                        new int[][]{}),
                Arguments.of("all negative - none",              new int[]{-1, -2, -3, -4},
                        new int[][]{}),
                Arguments.of("sums to zero only in pairs",       new int[]{-1, 1, -2, 2},
                        new int[][]{}),
                Arguments.of("duplicates collapse to one",       new int[]{-2, 0, 0, 2, 2},
                        new int[][]{{-2, 0, 2}}),
                Arguments.of("repeated value used twice",        new int[]{-4, 2, 2, 2},
                        new int[][]{{-4, 2, 2}}),
                Arguments.of("symmetric range -5..5",            new int[]{-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5},
                        new int[][]{{-5, 0, 5}, {-5, 1, 4}, {-5, 2, 3},
                                    {-4, -1, 5}, {-4, 0, 4}, {-4, 1, 3},
                                    {-3, -2, 5}, {-3, -1, 4}, {-3, 0, 3}, {-3, 1, 2},
                                    {-2, -1, 3}, {-2, 0, 2},
                                    {-1, 0, 1}}),
                Arguments.of("large magnitudes",                 new int[]{-2000000000, -2000000000, 0, 2000000000, 2000000000},
                        new int[][]{{-2000000000, 0, 2000000000}})
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("finds every unique zero-sum triplet")
    void findsAllUniqueTriplets(String description, int[] input, int[][] expectedTriplets) {
        List<List<Integer>> result = threeSum.threeSums(input.clone());

        assertEquals(expected(expectedTriplets), asSet(result), description);
    }

    @Test
    @DisplayName("every returned triplet sums to zero")
    void everyTripletSumsToZero() {
        List<List<Integer>> result = threeSum.threeSums(new int[]{-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5});

        assertTrue(result.size() > 0, "expected some triplets to verify");
        for (List<Integer> triplet : result) {
            assertEquals(3, triplet.size(), "triplet size: " + triplet);
            assertEquals(0, triplet.get(0) + triplet.get(1) + triplet.get(2), "sum of " + triplet);
        }
    }

    @Test
    @DisplayName("no duplicate triplets are returned")
    void noDuplicateTriplets() {
        int[] heavyDuplicates = {-2, -2, -2, 0, 0, 0, 2, 2, 2, 1, 1, -1, -1};

        List<List<Integer>> result = threeSum.threeSums(heavyDuplicates);

        assertEquals(result.size(), asSet(result).size(), "result contains duplicates: " + result);
    }

    @Test
    @DisplayName("each triplet is in ascending order")
    void tripletsAreSortedAscending() {
        List<List<Integer>> result = threeSum.threeSums(new int[]{-4, -1, -1, 0, 1, 2});

        for (List<Integer> triplet : result) {
            assertTrue(triplet.get(0) <= triplet.get(1) && triplet.get(1) <= triplet.get(2),
                    "not ascending: " + triplet);
        }
    }

    @Test
    @DisplayName("large input: 3,000 elements")
    void largeInput() {
        int[] nums = new int[3_000];
        for (int i = 0; i < nums.length; i++) nums[i] = i - 1_500;   // -1500..1499

        List<List<Integer>> result = threeSum.threeSums(nums);

        assertTrue(result.contains(List.of(-1_499, 0, 1_499)), "expected the widest triplet");
        assertEquals(result.size(), asSet(result).size(), "result contains duplicates");
        for (List<Integer> triplet : result) {
            assertEquals(0, triplet.get(0) + triplet.get(1) + triplet.get(2), "sum of " + triplet);
        }
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null array -> NullPointerException")
        void nullArrayThrows() {
            assertThrows(NullPointerException.class, () -> threeSum.threeSums(null));
        }

        @Test
        @DisplayName("empty array -> no triplets")
        void emptyArray() {
            assertEquals(List.of(), threeSum.threeSums(new int[]{}));
        }

        @Test
        @DisplayName("single element -> no triplets")
        void singleElement() {
            assertEquals(List.of(), threeSum.threeSums(new int[]{0}));
        }

        @Test
        @DisplayName("two elements -> no triplets")
        void twoElements() {
            assertEquals(List.of(), threeSum.threeSums(new int[]{0, 0}));
        }
    }

    @Nested
    @DisplayName("side effects")
    class SideEffects {

        @Test
        @DisplayName("sorts the caller's array in place")
        void sortsInputInPlace() {
            int[] nums = {-1, 0, 1, 2, -1, -4};

            threeSum.threeSums(nums);

            assertEquals("[-4, -1, -1, 0, 1, 2]", java.util.Arrays.toString(nums),
                    "threeSums sorts its argument; callers that need the original order must pass a copy");
        }
    }
}
