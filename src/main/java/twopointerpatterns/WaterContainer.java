package twopointerpatterns;

/**
 * Given vertical line heights on an x-axis choose two lines that together with
 * the x=axis hold the most water, and eturn the maximum area.
 *
 * Key insigt - start with widest container and move the shorter side inward , moving the taller side wont help,
 * width shrinks and height stays capped by the shorter line, so those pairs safely discarded
 */
public class WaterContainer {

    public int maxArea(int [] height) {
        int left = 0, right =height.length-1, best =0;
        while( left < right) {
            int area =( right -left) * Math.min(height[left] , height[right]);
            best = Math.max(best, area);

            if(height[left] < height[right]) left++;
            else right--;
        }
        return best;
    }
}
