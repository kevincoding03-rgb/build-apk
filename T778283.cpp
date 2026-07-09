#include <cstdio>
#include <algorithm>
using namespace std;

const int MAXN = 1005;

int M, N, K, L, D;
int hCount[MAXN]; // hCount[i]: 讲话对数跨越第 i 行与第 i+1 行之间的横向通道
int vCount[MAXN]; // vCount[j]: 讲话对数跨越第 j 列与第 j+1 列之间的纵向通道

struct Node {
    int cnt, idx;
};

// ===== 1. 快速排序：按 cnt 降序、idx 升序 =====
void quickSort(Node a[], int l, int r) {
    if (l >= r) return;
    int i = l, j = r;
    Node pivot = a[(l + r) / 2];
    while (i <= j) {
        while (a[i].cnt > pivot.cnt || (a[i].cnt == pivot.cnt && a[i].idx < pivot.idx)) i++;
        while (a[j].cnt < pivot.cnt || (a[j].cnt == pivot.cnt && a[j].idx > pivot.idx)) j--;
        if (i <= j) {
            swap(a[i], a[j]);
            i++; j--;
        }
    }
    quickSort(a, l, j);
    quickSort(a, i, r);
}

// ===== 2. 归并排序：按 cnt 降序、idx 升序 =====
Node tmp[MAXN];
void mergeSort(Node a[], int l, int r) {
    if (l >= r) return;
    int mid = (l + r) / 2;
    mergeSort(a, l, mid);
    mergeSort(a, mid + 1, r);
    int i = l, j = mid + 1, k = l;
    while (i <= mid && j <= r) {
        if (a[i].cnt > a[j].cnt || (a[i].cnt == a[j].cnt && a[i].idx < a[j].idx))
            tmp[k++] = a[i++];
        else
            tmp[k++] = a[j++];
    }
    while (i <= mid) tmp[k++] = a[i++];
    while (j <= r) tmp[k++] = a[j++];
    for (int t = l; t <= r; t++) a[t] = tmp[t];
}

// ===== 3. 堆排序：按 idx 升序（用于输出） =====
void siftDown(int a[], int n, int i) {
    while (true) {
        int largest = i;
        int l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && a[l] > a[largest]) largest = l;
        if (r < n && a[r] > a[largest]) largest = r;
        if (largest != i) {
            swap(a[i], a[largest]);
            i = largest;
        } else break;
    }
}
void heapSort(int a[], int n) {
    for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, n, i);
    for (int i = n - 1; i > 0; i--) {
        swap(a[0], a[i]);
        siftDown(a, i, 0);
    }
}

int main() {
    scanf("%d %d %d %d %d", &M, &N, &K, &L, &D);
    for (int i = 0; i < D; i++) {
        int x, y, p, q;
        scanf("%d %d %d %d", &x, &y, &p, &q);
        if (x == p) {
            // 同一行，左右相邻 -> 纵向通道
            int col = min(y, q);
            vCount[col]++;
        } else {
            // 同一列，前后相邻 -> 横向通道
            int row = min(x, p);
            hCount[row]++;
        }
    }

    // 横向通道候选：行边界 1..M-1，用快速排序选前 K
    Node hNodes[MAXN];
    int hn = 0;
    for (int i = 1; i < M; i++) hNodes[hn++] = {hCount[i], i};
    quickSort(hNodes, 0, hn - 1);
    int hSel[MAXN];
    for (int i = 0; i < K; i++) hSel[i] = hNodes[i].idx;
    heapSort(hSel, K);
    for (int i = 0; i < K; i++) {
        printf("%d", hSel[i]);
        if (i < K - 1) printf(" ");
    }
    printf("\n");

    // 纵向通道候选：列边界 1..N-1，用归并排序选前 L
    Node vNodes[MAXN];
    int vn = 0;
    for (int i = 1; i < N; i++) vNodes[vn++] = {vCount[i], i};
    mergeSort(vNodes, 0, vn - 1);
    int vSel[MAXN];
    for (int i = 0; i < L; i++) vSel[i] = vNodes[i].idx;
    heapSort(vSel, L);
    for (int i = 0; i < L; i++) {
        printf("%d", vSel[i]);
        if (i < L - 1) printf(" ");
    }
    printf("\n");

    return 0;
}
