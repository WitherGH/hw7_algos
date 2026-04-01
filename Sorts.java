public final class Sorts {
    private Sorts() {}

    public static long mergeSort(int[] a) {
        if (a.length < 2) return 0;
        int[] aux = new int[a.length];
        return mergeSort(a, aux, 0, a.length - 1);
    }

    private static long mergeSort(int[] a, int[] aux, int left, int right) {
        if (left >= right) return 0;
        int mid = left + (right - left) / 2;
        long comps = 0;
        comps += mergeSort(a, aux, left, mid);
        comps += mergeSort(a, aux, mid + 1, right);
        comps += merge(a, aux, left, mid, right);
        return comps;
    }

    private static long merge(int[] a, int[] aux, int left, int mid, int right) {
        for (int i = left; i <= right; i++) aux[i] = a[i];
        int i = left;
        int j = mid + 1;
        int k = left;
        long comps = 0;
        while (i <= mid && j <= right) {
            comps++;
            if (aux[i] <= aux[j]) a[k++] = aux[i++];
            else a[k++] = aux[j++];
        }
        while (i <= mid) a[k++] = aux[i++];
        while (j <= right) a[k++] = aux[j++];
        return comps;
    }

    public static long quickSort(int[] a) {
        return quickSort(a, 0, a.length - 1);
    }

    private static long quickSort(int[] a, int low, int high) {
        if (low >= high) return 0;
        PartitionResult part = partition(a, low, high);
        long comps = part.comps;
        comps += quickSort(a, low, part.pivotIndex - 1);
        comps += quickSort(a, part.pivotIndex + 1, high);
        return comps;
    }

    private static PartitionResult partition(int[] a, int low, int high) {
        int pivot = a[high];
        int i = low - 1;
        long comps = 0;
        for (int j = low; j < high; j++) {
            comps++;
            if (a[j] <= pivot) {
                i++;
                swap(a, i, j);
            }
        }
        swap(a, i + 1, high);
        return new PartitionResult(i + 1, comps);
    }

    public static long heapSort(int[] a) {
        int n = a.length;
        long comps = 0;
        for (int i = n / 2 - 1; i >= 0; i--) comps += heapify(a, n, i);
        for (int end = n - 1; end > 0; end--) {
            swap(a, 0, end);
            comps += heapify(a, end, 0);
        }
        return comps;
    }

    private static long heapify(int[] a, int heapSize, int root) {
        long comps = 0;
        int largest = root;
        while (true) {
            int left = 2 * largest + 1;
            int right = 2 * largest + 2;
            int candidate = largest;

            if (left < heapSize) {
                comps++;
                if (a[left] > a[candidate]) candidate = left;
            }
            if (right < heapSize) {
                comps++;
                if (a[right] > a[candidate]) candidate = right;
            }
            if (candidate == largest) break;
            swap(a, largest, candidate);
            largest = candidate;
        }
        return comps;
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    public static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    private static final class PartitionResult {
        final int pivotIndex;
        final long comps;

        PartitionResult(int pivotIndex, long comps) {
            this.pivotIndex = pivotIndex;
            this.comps = comps;
        }
    }
}