package mis.javafxhsrfare;

public class HsrFare {
    // 老師提供的車站與票價表：price[起點][終點]
    private final String[] stations = {"台北", "台中", "嘉義", "左營"};

    private final int[][] price = {
        {0, 700, 1350, 1490},
        {700, 0, 650, 790},
        {1350, 650, 0, 140},
        {1490, 790, 140, 0}
    };

    private int from;
    private int to = 1;

    public String[] getStations() {
        return stations.clone();
    }

    public void setTrip(int from, int to) {
        if (from < 0 || from >= stations.length
                || to < 0 || to >= stations.length) {
            throw new IllegalArgumentException("請選擇車站！");
        }
        if (from == to) {
            throw new IllegalArgumentException("起點和終點不能相同！");
        }
        this.from = from;
        this.to = to;
    }

    // 老師要求：傳回單張票價
    public int getFare(boolean child) {
        int fare = price[from][to];
        return child ? fare / 2 : fare;
    }

    // 額外方法：計算多張票的總金額
    public long getTotalFare(boolean child, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("購票張數必須大於 0！");
        }
        return (long) getFare(child) * quantity;
    }

    public String getDirection() {
        return from < to ? "南下" : "北上";
    }
}
