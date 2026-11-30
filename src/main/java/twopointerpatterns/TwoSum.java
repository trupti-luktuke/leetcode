package twopointerpatterns;

/**
 * Given a 1-indexed sorted array and a target, return the indices of the two elements that sum to the target.
 */
public class TwoSum {

    static int[] twoSumIndex(int[] nums, int target) {
        // TODO: implement (two pointers from both ends). Tests in TwoSumTest expect 1-based indices.
        int left =0, right = nums.length-1;
        while(left < right) {
            int sum = nums[left] + nums[right];
            if( sum == target) return new int[]{left+1, right+1};
            if(sum < target) left++;
            else right--;
        }
        throw new IllegalArgumentException("No two numbers sum to " + target);
    }
}
