package collections;

import java.util.ArrayList;
import java.util.List;

final class OperationTimes {
    private final List<Long> times = new ArrayList<>();

    void add(long nanos) {
        times.add(nanos);
    }

    int count() {
        return times.size();
    }

    long total() {
        long sum = 0;
        for (long time : times) {
            sum += time;
        }
        return sum;
    }

    long mean() {
        if (times.isEmpty()) {
            return 0;
        }
        return total() / times.size();
    }
}
