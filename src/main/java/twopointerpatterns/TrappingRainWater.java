package twopointerpatterns;

/**
 * Given an elevation map as an array of bar heights , compute how much rainwater the terrain trap
 *
 * Key insights
 * water above index i is min(maxLeft, maxRight) =height[i]
 * With converging pointers , if leftMax < rightMax
 * then the water at the left pointer is fully determine by left MAx alone (some bar on the right already guraantees at least leftMax), so you an settle that cell without knowing the true right maximum.
 * This removes the need for prefix-max arrays.
 */
public class TrappingRainWater {
    public int trap(int[] height) {
        int left =0, right=height.length -1;
        int leftMax =0, rightMax=0, water = 0;

        while(left < right) {
            if(height[left] < height[right]) {
                leftMax = Math.max(leftMax, height[left]);
                water += leftMax - height[left];
                left++;
            } else {
                rightMax = Math.max(rightMax, height[right]);
                water += rightMax - height[right];
                right--;
            }
        }
        return water;
    }
}
