package slidingwindow;

/**
 * Given daily price , choose one day to buy and later day to sell to maximum profit , return 9 if no prodit possible
 *
 */
public class BuyStock {

    public int maxProfit(int[] prices) {
        int minSoFar = Integer.MAX_VALUE, best = 0;

        for(int price : prices) {
            if(price < minSoFar) {
                minSoFar = price;
            } else {
                best = Math.max(best, price - minSoFar);
            }
        }
        return best;
    }
}
