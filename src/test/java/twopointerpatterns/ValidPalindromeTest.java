package twopointerpatterns;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidPalindromeTest {

    @ParameterizedTest(name = "\"{0}\" is a palindrome")
    @ValueSource(strings = {
            "RADAR ##  ",                       // trailing symbols and spaces ignored
            "  RAdAR   ",                       // mixed case
            "A man, a plan, a canal: Panama",   // classic LeetCode example
            "No 'x' in Nixon",
            "12321",                            // digits count
            "a1b2b1a",
            "a",                                // single character
            "aa"
    })
    void returnsTrueForPalindromes(String input) {
        assertTrue(ValidPalindrome.isPalindrome(input));
    }

    @ParameterizedTest(name = "\"{0}\" is not a palindrome")
    @ValueSource(strings = {
            "race a car",
            "hello",
            "ab",
            "0P",                               // digit vs letter: must not be equal ignoring case
            "12a21b"
    })
    void returnsFalseForNonPalindromes(String input) {
        assertFalse(ValidPalindrome.isPalindrome(input));
    }

    @Test
    @DisplayName("empty string is a palindrome")
    void emptyString() {
        assertTrue(ValidPalindrome.isPalindrome(""));
    }

    @Test
    @DisplayName("string with only non-alphanumeric characters is a palindrome")
    void onlySymbols() {
        assertTrue(ValidPalindrome.isPalindrome(" .,!## "));
    }
}
