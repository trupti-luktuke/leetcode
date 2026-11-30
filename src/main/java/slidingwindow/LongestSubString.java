package slidingwindow;

import java.util.Arrays;

/**
 * LC3 Fint the longest substing of a given string that contains no repeated character.
 */
public class LongestSubString {

    public int lengthOfLongestSubstring(String s) {
        int[] lastIndex = new int[128];
        Arrays.fill(lastIndex, -1);
        int left =0, best =0;

        for(int right=0; right < s.length(); right++) {
            char c = s.charAt(right);
            if(lastIndex[c] >= left) {
                left = lastIndex[c] +1; // jump past the duplicates
            }
            lastIndex[c] = right;
            best = Math.max(best, right-left+1);
        }
        return best;
    }
}
