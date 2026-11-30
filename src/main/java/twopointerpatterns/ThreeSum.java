package twopointerpatterns;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * LC 15 Find al unique triplets in an array that sum  to zero
 */
public class ThreeSum {

    public List<List<Integer>> threeSums(int [] nums) {
        Arrays.sort(nums);

        List<List<Integer>> result = new ArrayList<>();

        for(int i=0;i< nums.length-2; i++) {
            if(nums[i] > 0) break;  // sorted: no zero-sum

            if(i > 0 && nums[i] == nums[i-1]) continue; //skip duplicates

            int left = i+1, right = nums.length-1;

            while (left < right) {
                int sum = nums[i] +nums[left] + nums[right];

                if(sum < 0) {
                    left++;
                } else if (sum > 0) {
                    right--;
                } else {
                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));
                    while( left < right && nums[left] == nums[left+1]) left++;
                    while(left <right && nums[right]== nums[right-1]) right--;
                    left++;
                    right--;
                }
            }
        }
        return result;
    }
}
