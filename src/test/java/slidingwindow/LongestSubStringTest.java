package slidingwindow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LeetCode 3 - Longest Substring Without Repeating Characters.
 * Contract: returns the length of the longest contiguous run of distinct characters.
 * The implementation indexes a 128-slot table by char, so it assumes ASCII input;
 * the out-of-contract cases below document what happens beyond that.
 */
class LongestSubStringTest {

    private LongestSubString longestSubString;

    @BeforeEach
    void setUp() {
        longestSubString = new LongestSubString();
    }

    /** Reference implementation: grow from every start until a character repeats. */
    private static int bruteForceLongest(String s) {
        int best = 0;
        for (int start = 0; start < s.length(); start++) {
            Set<Character> seen = new HashSet<>();
            for (int end = start; end < s.length(); end++) {
                if (!seen.add(s.charAt(end))) break;
                best = Math.max(best, end - start + 1);
            }
        }
        return best;
    }

    // ---------------------------------------------------------------- positive

    static Stream<Arguments> inputs() {
        return Stream.of(
                //            description,                              input,            expected length
                Arguments.of("LeetCode example 1",                      "abcabcbb",       3),   // "abc"
                Arguments.of("LeetCode example 2 - all the same",       "bbbbb",          1),   // "b"
                Arguments.of("LeetCode example 3",                      "pwwkew",         3),   // "wke"
                Arguments.of("single character",                        "a",              1),
                Arguments.of("two distinct characters",                 "ab",             2),
                Arguments.of("two identical characters",                "aa",             1),
                Arguments.of("every character distinct",                "abcdef",         6),
                Arguments.of("duplicate outside the window",            "abba",           2),   // the >= left guard
                Arguments.of("stale index must not pull left back",     "dvdf",           3),   // "vdf"
                Arguments.of("stale index, longer run after it",        "tmmzuxt",        5),   // "mzuxt"
                Arguments.of("longest run at the start",                "abcdeaaa",       5),   // "abcde"
                Arguments.of("longest run at the end",                  "aaaabcde",       5),   // "abcde"
                Arguments.of("longest run in the middle",               "aabcdeaa",       5),   // "abcde"
                Arguments.of("alternating pair",                        "abababab",       2),
                Arguments.of("case is significant",                     "aA",             2),
                Arguments.of("digits and symbols count",                "0123!@#",        7),
                Arguments.of("space is an ordinary character",          "a b a",          3),   // "a b"
                Arguments.of("single space",                            " ",              1),
                Arguments.of("tab and newline are distinct",            "a\tb\nc",        5),
                Arguments.of("repeat separated by one character",       "abcb",           3)    // "abc"
        );
    }

    @ParameterizedTest(name = "[{index}] {0}: \"{1}\" -> {2}")
    @MethodSource("inputs")
    @DisplayName("returns the length of the longest run of distinct characters")
    void returnsLongestRun(String description, String input, int expectedLength) {
        assertEquals(expectedLength, longestSubString.lengthOfLongestSubstring(input), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("agrees with the grow-from-every-start reference")
    void agreesWithBruteForce(String description, String input, int ignoredExpectedLength) {
        assertEquals(bruteForceLongest(input), longestSubString.lengthOfLongestSubstring(input), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inputs")
    @DisplayName("result never exceeds the input's distinct-character count")
    void resultIsBoundedByDistinctCount(String description, String input, int ignoredExpectedLength) {
        long distinct = input.chars().distinct().count();

        assertTrue(longestSubString.lengthOfLongestSubstring(input) <= distinct,
                description + ": run longer than the distinct-character count " + distinct);
    }

    @Test
    @DisplayName("a string of all distinct ASCII characters returns its full length")
    void allDistinctAsciiReturnsFullLength() {
        StringBuilder sb = new StringBuilder();
        for (char c = 32; c < 127; c++) sb.append(c);   // every printable ASCII character, once
        String s = sb.toString();

        assertEquals(s.length(), longestSubString.lengthOfLongestSubstring(s));
    }

    @Test
    @DisplayName("long run buried in a long string of repeats")
    void longRunInsideLongInput() {
        String repeats = "a".repeat(10_000);
        String s = repeats + "abcdefghij" + repeats;

        assertEquals(10, longestSubString.lengthOfLongestSubstring(s));
    }

    @Test
    @DisplayName("large random lowercase input matches the reference")
    void largeRandomInputMatchesReference() {
        Random random = new Random(42);   // fixed seed: reproducible
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5_000; i++) sb.append((char) ('a' + random.nextInt(26)));
        String s = sb.toString();

        assertEquals(bruteForceLongest(s), longestSubString.lengthOfLongestSubstring(s));
    }

    @Test
    @DisplayName("repeated calls do not leak state between inputs")
    void repeatedCallsAreIndependent() {
        assertEquals(3, longestSubString.lengthOfLongestSubstring("abcabcbb"));
        assertEquals(1, longestSubString.lengthOfLongestSubstring("bbbbb"));
        assertEquals(3, longestSubString.lengthOfLongestSubstring("abcabcbb"));
    }

    // ---------------------------------------------------------------- negative / edge

    @Nested
    @DisplayName("negative and edge cases")
    class NegativeCases {

        @Test
        @DisplayName("null string -> NullPointerException")
        void nullStringThrows() {
            assertThrows(NullPointerException.class, () -> longestSubString.lengthOfLongestSubstring(null));
        }

        @Test
        @DisplayName("empty string -> 0")
        void emptyString() {
            assertEquals(0, longestSubString.lengthOfLongestSubstring(""));
        }
    }

    @Nested
    @DisplayName("out of contract: characters beyond ASCII")
    class OutOfContract {

        @Test
        @DisplayName("accented letter -> ArrayIndexOutOfBoundsException")
        void accentedLetterThrows() {
            // lastIndex is int[128], so any char above 127 indexes past the end
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> longestSubString.lengthOfLongestSubstring("café"));
        }

        @Test
        @DisplayName("CJK character -> ArrayIndexOutOfBoundsException")
        void cjkCharacterThrows() {
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> longestSubString.lengthOfLongestSubstring("日本語"));
        }

        @Test
        @DisplayName("DEL (127) is the last char that still fits")
        void lastSupportedCharacter() {
            assertEquals(2, longestSubString.lengthOfLongestSubstring("a" + (char) 127));
        }
    }
}
