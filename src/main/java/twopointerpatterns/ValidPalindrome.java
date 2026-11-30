package twopointerpatterns;

/**
 * Given a string, decide wether it reads the same forwards and backwards
 * when you consider only letters and digits and ignore case.
 *
 * converge for both ends , skipping non-alphanumeric characters.
 * No need to build a cleaned copy of the string.
 */
public class ValidPalindrome {

    static boolean isPalindrome(String s) {

        int left =0, right = s.length()-1;
        while(left < right) {
            while( left < right && !Character.isLetterOrDigit(s.charAt(left)))
                left++;
            while( left < right && !Character.isLetterOrDigit(s.charAt(right)))
                right--;
            if(Character.toLowerCase(s.charAt(left++)) != Character.toLowerCase(s.charAt(right--)))
                return false;
        }
        return true;
    }
}
