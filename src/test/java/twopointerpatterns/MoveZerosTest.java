package twopointerpatterns;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * LeetCode 283 - Move Zeroes.
 * Contract: all zeros are moved to the end in place, the relative order of the
 * non-zero elements is preserved, and the same array instance is returned.
 */
class MoveZerosTest {

    private MoveZeros moveZeros;

    @BeforeEach
    void setUp() {
        moveZeros = new MoveZeros();
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                        input,                                 expected
                Arguments.of("LeetCode example 1",                new int[]{0, 1, 0, 3, 12},             new int[]{1, 3, 12, 0, 0}),
                Arguments.of("LeetCode example 2",                new int[]{0},                          new int[]{0}),
                Arguments.of("single non-zero element",            new int[]{7},                          new int[]{7}),
                Arguments.of("leading zeros",                      new int[]{0, 0, 3, 4, 5},              new int[]{3, 4, 5, 0, 0}),
                Arguments.of("trailing zeros - already compacted", new int[]{3, 4, 5, 0, 0},              new int[]{3, 4, 5, 0, 0}),
                Arguments.of("zeros interleaved",                  new int[]{0, 3, 4, 0, 5},              new int[]{3, 4, 5, 0, 0}),
                Arguments.of("no zeros - nothing moves",           new int[]{1, 2, 3, 4},                 new int[]{1, 2, 3, 4}),
                Arguments.of("all zeros",                          new int[]{0, 0, 0},                    new int[]{0, 0, 0}),
                Arguments.of("negatives keep their order",         new int[]{0, -1, 0, -2, 3},            new int[]{-1, -2, 3, 0, 0}),
                Arguments.of("duplicates keep their order",        new int[]{2, 0, 2, 0, 1, 1},           new int[]{2, 2, 1, 1, 0, 0}),
                Arguments.of("int extremes",                       new int[]{0, Integer.MIN_VALUE, 0, Integer.MAX_VALUE},
                                                                                                          new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, 0, 0})
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: {1} -> {2}")
    @MethodSource("inputs")
    @DisplayName("moves zeros to the end and preserves non-zero order")
    void movesZerosToTheEnd(String description, int[] input, int[] expected) {
        int[] nums = input.clone();

        int[] result = moveZeros.moveZero(nums);

        assertArrayEquals(expected, result, description);
    }

    @Test
    @DisplayName("works in place and returns the same array instance")
    void mutatesInPlaceAndReturnsSameInstance() {
        int[] nums = {0, 1, 0, 3, 12};

        int[] result = moveZeros.moveZero(nums);

        assertSame(nums, result, "should return the array it was given");
        assertArrayEquals(new int[]{1, 3, 12, 0, 0}, nums, "argument should be mutated in place");
    }

    @Test
    @DisplayName("large input: 10,000 elements, every other one a zero")
    void largeInput() {
        int[] nums = new int[10_000];
        for (int i = 0; i < nums.length; i++) nums[i] = (i % 2 == 0) ? 0 : i;

        moveZeros.moveZero(nums);

        for (int i = 0; i < 5_000; i++) assertEquals(2 * i + 1, nums[i], "index " + i);
        for (int i = 5_000; i < nums.length; i++) assertEquals(0, nums[i], "index " + i);
    }
}
