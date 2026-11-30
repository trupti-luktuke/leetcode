package slidingwindow;

/**
 * Use sliding window pattern when : you need the best (longest , shortest , max-sum , count) contiguous subarray
 * or substring satisfying a constraint - the constraint , extending a window never makes an invalid window valid
 * (for longest-type problem) or shrinking never makes a valid window invalid until it breaks (for shortest type problmes)
 * This is what lets each boundary move only forward -
 * all elements are relevent onlly through an aggregate you can maintain incrementally (sum , char, counts distinct count)
 *
 * LC-643 - Given an array ad int k, fint the contiguous subarray of exactly length k with the largest average
 *
 * Key Insight:
 * Pure fixed window, maximizing the average of a fixed-length window is maximising its sum, slide by adding the entering element
 * and subtractng the leaving one.
 */
public class MaxAvgSubArray {

    public double findMaxAvg(int[] nums, int k) {
        long sum = 0;

        for(int i=0; i<k; i++)
            sum += nums[i];

        long best = sum;

        for(int i =k; i< nums.length; i++) {
            sum += nums[i] - nums[i-k];
            best = Math.max(best, sum);
        }

        return (double) best/k;

    }
}
