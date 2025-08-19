package ug.navigate;

import java.util.*;


public class QuickSort {
    public static <T> void sort(List<T> list, Comparator<T> cmp) {
        if (list == null || list.size() < 2) return;
        qs(list,0, list.size() -1, cmp, new Random(42));
    }

    private static <T> void qs(List<T> a, int l, int r, Comparator<T> c, Random rnd) {
        if (l >= r) return; // base case
        int i = l, j = r;
        T pivot = a.get(l + rnd.nextInt(r - l + 1)); // random pivot
        while (i <= j) {
            while (c.compare(a.get(i), pivot) < 0) i++;
            while (c.compare(a.get(j), pivot) > 0) j--;
            if (i <= j) {
                Collections.swap(a, i, j);
                i++;
                j--;
            }
        }
        if (l < j) qs(a, l, j, c, rnd); // sort left part
        if (i < r) qs(a, i, r, c, rnd); // sort right part
    }

}