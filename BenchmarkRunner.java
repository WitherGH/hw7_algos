import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

public class BenchmarkRunner {
    private static final String[] ALGORITHMS = {"merge", "quick", "heap"};

    public static void main(String[] args) throws Exception {
        int[] sizes = new int[]{1000, 5000, 10000, 20000, 50000, 100000};
        int trials = 7;
        long seed = 123456789L;

        warmUp();
        runBenchmarks(sizes, trials, seed, "benchmark_raw.csv", "benchmark_avg.csv");

        System.out.println("Done.");
        System.out.println("Raw CSV: benchmark_raw.csv");
        System.out.println("Avg CSV: benchmark_avg.csv");
    }

    private static void warmUp() {
        Random r = new Random(42L);
        for (int k = 0; k < 8; k++) {
            int[] base = randomArray(r, 5000);
            int[] a1 = Arrays.copyOf(base, base.length);
            int[] a2 = Arrays.copyOf(base, base.length);
            int[] a3 = Arrays.copyOf(base, base.length);
            Sorts.mergeSort(a1);
            Sorts.quickSort(a2);
            Sorts.heapSort(a3);
        }
    }

    private static void runBenchmarks(int[] sizes, int trials, long seed, String rawCsv, String avgCsv) throws IOException {
        long[][] sumTime = new long[sizes.length][ALGORITHMS.length];
        long[][] sumComp = new long[sizes.length][ALGORITHMS.length];

        try (BufferedWriter rawOut = new BufferedWriter(new FileWriter(rawCsv))) {
            rawOut.write("n,trial,algorithm,time_ns,comparisons\n");
            Random r = new Random(seed);

            for (int si = 0; si < sizes.length; si++) {
                int n = sizes[si];
                for (int t = 1; t <= trials; t++) {
                    int[] base = randomArray(r, n);
                    for (int ai = 0; ai < ALGORITHMS.length; ai++) {
                        Result result = runOne(ALGORITHMS[ai], base);
                        rawOut.write(n + "," + t + "," + ALGORITHMS[ai] + "," + result.timeNs + "," + result.comps + "\n");
                        sumTime[si][ai] += result.timeNs;
                        sumComp[si][ai] += result.comps;
                    }
                }
            }
        }

        try (BufferedWriter avgOut = new BufferedWriter(new FileWriter(avgCsv))) {
            avgOut.write("n,algorithm,avg_time_ns,avg_comparisons\n");
            for (int si = 0; si < sizes.length; si++) {
                int n = sizes[si];
                for (int ai = 0; ai < ALGORITHMS.length; ai++) {
                    avgOut.write(n + "," + ALGORITHMS[ai] + "," + (sumTime[si][ai] / trials) + "," + (sumComp[si][ai] / trials) + "\n");
                }
            }
        }
    }

    private static Result runOne(String algorithm, int[] base) {
        int[] a = Arrays.copyOf(base, base.length);
        long start = System.nanoTime();
        long comps;
        if (algorithm.equals("merge")) comps = Sorts.mergeSort(a);
        else if (algorithm.equals("quick")) comps = Sorts.quickSort(a);
        else comps = Sorts.heapSort(a);
        long time = System.nanoTime() - start;
        if (!Sorts.isSorted(a)) throw new IllegalStateException("Not sorted: " + algorithm);
        return new Result(time, comps);
    }

    private static int[] randomArray(Random r, int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = r.nextInt();
        return a;
    }

    private static final class Result {
        final long timeNs;
        final long comps;

        Result(long timeNs, long comps) {
            this.timeNs = timeNs;
            this.comps = comps;
        }
    }
}