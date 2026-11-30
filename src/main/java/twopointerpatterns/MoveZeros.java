package twopointerpatterns;

/**
 * LC 283 Move all zeros in an array to the end in place whie
 * keeping the relative order of the nonzero elements.
 *
 * Key insigt : same read/write compaction , swap instead of overwrite so zeros naturally end up behind
 * the write pointer with no secodn fill pass
 */
public class MoveZeros {

    public int[] moveZero(int [] nums) {
        int write =0;
        for(int read=0; read < nums.length; read++) {
            if(nums[read] != 0) {
                int temp = nums[write];
                nums[write] = nums[read];
                nums[read] = temp;
                write++;
            }
        }
        return nums;
    }
}
