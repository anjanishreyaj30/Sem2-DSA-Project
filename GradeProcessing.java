import java.util.InputMismatchException;
import java.util.Scanner;

// ==================== Student Model ====================
class Student {
    int roll, marks[];
    String name;
    double percent;
    char grade;

    Student(int r, String n, int[] m) {
        roll = r; name = n; marks = m;
        int total = 0;
        for (int x : m) total += x;
        percent = (double) total / m.length;
        if (percent >= 90) grade = 'A';
        else if (percent >= 80) grade = 'B';
        else if (percent >= 70) grade = 'C';
        else if (percent >= 60) grade = 'D';
        else grade = 'F';
    }

    public String toString() {
        return String.format("%d  %-10s %5.2f%%  %c", roll, name, percent, grade);
    }
}

// ==================== CO2: Lists (Linked List ADT) ====================
// Custom singly linked list for storing students
class Node {
    Student data;
    Node next;
    Node(Student s) { data = s; }
}

class LinkedList {
    Node head;
    int size;

    void add(Student s) {
        Node n = new Node(s);
        if (head == null) head = n;
        else {
            Node t = head;
            while (t.next != null) t = t.next;
            t.next = n;
        }
        size++;
    }

    Student get(int i) {
        Node t = head;
        while (i-- > 0) t = t.next;
        return t.data;
    }

    void remove(int i) {
        if (i == 0) head = head.next;
        else {
            Node t = head;
            while (--i > 0) t = t.next;
            t.next = t.next.next;
        }
        size--;
    }

    int findIndexByRoll(int r) {
        Node t = head;
        for (int i = 0; t != null; i++, t = t.next)
            if (t.data.roll == r) return i;
        return -1;
    }

    Student[] toArray() {
        Student[] arr = new Student[size];
        Node t = head;
        for (int i = 0; i < size; i++, t = t.next) arr[i] = t.data;
        return arr;
    }

    void display() {
        Node t = head;
        while (t != null) {
            System.out.println(t.data);
            t = t.next;
        }
    }
}

// ==================== CO3: Stacks and Queues ====================
// Stack (LIFO) using linked list – for undo functionality
class StackNode {
    String op;
    StackNode next;
    StackNode(String op) { this.op = op; }
}

class Stack {
    StackNode top;

    void push(String op) {
        StackNode n = new StackNode(op);
        n.next = top;
        top = n;
    }

    String pop() {
        if (top == null) return null;
        String s = top.op;
        top = top.next;
        return s;
    }

    boolean isEmpty() { return top == null; }
}

// Queue (FIFO) using linked list – for pending tasks
class QueueNode {
    String task;
    QueueNode next;
    QueueNode(String t) { task = t; }
}

class Queue {
    QueueNode front, rear;

    void enqueue(String t) {
        QueueNode n = new QueueNode(t);
        if (rear == null) front = rear = n;
        else {
            rear.next = n;
            rear = n;
        }
    }

    String dequeue() {
        if (front == null) return null;
        String t = front.task;
        front = front.next;
        if (front == null) rear = null;
        return t;
    }

    void display() {
        QueueNode q = front;
        while (q != null) {
            System.out.println("  " + q.task);
            q = q.next;
        }
    }
}

// ==================== CO4: Hashing and Heaps ====================
// Hash table with separate chaining for O(1) student lookup
class HashEntry {
    int key;
    Student value;
    HashEntry next;
    HashEntry(int k, Student v) { key = k; value = v; }
}

class HashTable {
    private final int SIZE = 10;
    private HashEntry[] buckets = new HashEntry[SIZE];

    private int hash(int k) { return Math.abs(k) % SIZE; }

    void put(Student s) {
        int idx = hash(s.roll);
        HashEntry e = new HashEntry(s.roll, s);
        if (buckets[idx] == null) buckets[idx] = e;
        else {
            HashEntry cur = buckets[idx];
            while (cur.next != null) cur = cur.next;
            cur.next = e;
        }
    }

    Student get(int roll) {
        int idx = hash(roll);
        HashEntry cur = buckets[idx];
        while (cur != null) {
            if (cur.key == roll) return cur.value;
            cur = cur.next;
        }
        return null;
    }

    Student remove(int roll) {
        int idx = hash(roll);
        HashEntry cur = buckets[idx], prev = null;
        while (cur != null) {
            if (cur.key == roll) {
                if (prev == null) buckets[idx] = cur.next;
                else prev.next = cur.next;
                return cur.value;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }
}

// Max heap (binary heap) for top N students by percentage
class MaxHeap {
    Student[] heap;
    int size = 0;
    MaxHeap(int cap) { heap = new Student[cap]; }

    void insert(Student s) {
        heap[size] = s;
        int i = size++;
        while (i > 0 && heap[i].percent > heap[(i-1)/2].percent) {
            Student t = heap[i];
            heap[i] = heap[(i-1)/2];
            heap[(i-1)/2] = t;
            i = (i-1)/2;
        }
    }

    Student extractMax() {
        if (size == 0) return null;
        Student max = heap[0];
        heap[0] = heap[--size];
        heapify(0);
        return max;
    }

    void heapify(int i) {
        int l = 2*i+1, r = 2*i+2, largest = i;
        if (l < size && heap[l].percent > heap[largest].percent) largest = l;
        if (r < size && heap[r].percent > heap[largest].percent) largest = r;
        if (largest != i) {
            Student t = heap[i];
            heap[i] = heap[largest];
            heap[largest] = t;
            heapify(largest);
        }
    }

    void topN(int n) {
        MaxHeap copy = new MaxHeap(size);
        for (int i = 0; i < size; i++) copy.insert(heap[i]);
        for (int i = 0; i < n && copy.size > 0; i++)
            System.out.println(copy.extractMax());
    }
}

// ==================== CO1: Searching and Sorting ====================
class Algo {
    // Linear search (used in remove operation)
    static int linearSearch(LinkedList list, int roll) {
        return list.findIndexByRoll(roll);
    }

    // Binary search (requires sorted array by roll number)
    static int binarySearch(Student[] arr, int roll) {
        int l = 0, r = arr.length - 1;
        while (l <= r) {
            int m = (l + r) / 2;
            if (arr[m].roll == roll) return m;
            if (arr[m].roll < roll) l = m + 1;
            else r = m - 1;
        }
        return -1;
    }

    // Bubble sort
    static void bubbleSort(Student[] a) {
        for (int i = 0; i < a.length-1; i++)
            for (int j = 0; j < a.length-1-i; j++)
                if (a[j].percent > a[j+1].percent) swap(a, j, j+1);
    }

    // Insertion sort
    static void insertionSort(Student[] a) {
        for (int i = 1; i < a.length; i++) {
            Student key = a[i];
            int j = i-1;
            while (j >= 0 && a[j].percent > key.percent) {
                a[j+1] = a[j];
                j--;
            }
            a[j+1] = key;
        }
    }

    // Selection sort
    static void selectionSort(Student[] a) {
        for (int i = 0; i < a.length-1; i++) {
            int min = i;
            for (int j = i+1; j < a.length; j++)
                if (a[j].percent < a[min].percent) min = j;
            swap(a, i, min);
        }
    }

    // Merge sort
    static void mergeSort(Student[] a, int l, int r) {
        if (l < r) {
            int m = (l+r)/2;
            mergeSort(a, l, m);
            mergeSort(a, m+1, r);
            merge(a, l, m, r);
        }
    }

    private static void merge(Student[] a, int l, int m, int r) {
        Student[] L = new Student[m-l+1], R = new Student[r-m];
        for (int i = 0; i < L.length; i++) L[i] = a[l+i];
        for (int i = 0; i < R.length; i++) R[i] = a[m+1+i];
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length)
            a[k++] = (L[i].percent <= R[j].percent) ? L[i++] : R[j++];
        while (i < L.length) a[k++] = L[i++];
        while (j < R.length) a[k++] = R[j++];
    }

    // Quick sort
    static void quickSort(Student[] a, int low, int high) {
        if (low < high) {
            int pi = partition(a, low, high);
            quickSort(a, low, pi-1);
            quickSort(a, pi+1, high);
        }
    }

    private static int partition(Student[] a, int low, int high) {
        double pivot = a[high].percent;
        int i = low-1;
        for (int j = low; j < high; j++) {
            if (a[j].percent <= pivot) {
                i++;
                swap(a, i, j);
            }
        }
        swap(a, i+1, high);
        return i+1;
    }

    private static void swap(Student[] a, int i, int j) {
        Student t = a[i]; a[i] = a[j]; a[j] = t;
    }
}

// ==================== Main Application ====================
public class GradeProcessing {
    static Scanner sc = new Scanner(System.in);
    static LinkedList students = new LinkedList();          // CO2: linked list for student records
    static Stack undoStack = new Stack();                   // CO3: stack for undo
    static Queue taskQueue = new Queue();                   // CO3: queue for pending tasks
    static HashTable hashTable = new HashTable();           // CO4: hash table for instant lookup
    static MaxHeap heap = new MaxHeap(100);                 // CO4: heap for top students

    static void addStudent() {
        System.out.print("Roll: "); int r = readInt();
        System.out.print("Name: "); String n = sc.next();
        System.out.print("Number of subjects: "); int sub = readInt();
        int[] m = new int[sub];
        for (int i = 0; i < sub; i++) {
            System.out.print("Marks " + (i+1) + ": ");
            m[i] = readInt();
        }
        Student s = new Student(r, n, m);
        students.add(s);                // CO2: linked list insertion
        hashTable.put(s);                // CO4: hash table insertion
        heap.insert(s);                  // CO4: heap insertion
        undoStack.push("Added " + n);    // CO3: stack 1push
        taskQueue.enqueue("New student added: " + n); // CO3: queue enqueue
        System.out.println("Added.");
    }

    static void removeStudent() {
        System.out.print("Enter roll to remove: ");
        int r = readInt();
        int idx = Algo.linearSearch(students, r);    // CO1: linear search
        if (idx >= 0) {
            Student s = students.get(idx);
            students.remove(idx);           // CO2: linked list deletion
            hashTable.remove(r);             // CO4: hash table deletion
            undoStack.push("Removed " + s.name); // CO3: stack push
            System.out.println("Removed.");
        } else System.out.println("Not found.");
    }

    static void searchStudent() {
        System.out.println("1. Linear by name  2. Binary by roll");
        if (readInt() == 1) {
            System.out.print("Enter name: ");
            String n = sc.next();
            for (int i = 0; i < students.size; i++) {
                Student s = students.get(i);
                if (s.name.equalsIgnoreCase(n)) System.out.println(s);
            }
        } else {
            System.out.print("Enter roll: ");
            int r = readInt();
            Student s = hashTable.get(r);    // CO4: hash table lookup
            if (s != null) System.out.println(s);
            else System.out.println("Not found.");
        }
    }

    static void sortMenu() {
        if (students.size == 0) { System.out.println("No students."); return; }
        Student[] arr = students.toArray();
        System.out.println("1.Bubble 2.Insert 3.Select 4.Merge 5.Quick");
        switch (readInt()) {
            case 1: Algo.bubbleSort(arr); break;      // CO1: bubble sort
            case 2: Algo.insertionSort(arr); break;   // CO1: insertion sort
            case 3: Algo.selectionSort(arr); break;   // CO1: selection sort
            case 4: Algo.mergeSort(arr, 0, arr.length-1); break; // CO1: merge sort
            case 5: Algo.quickSort(arr, 0, arr.length-1); break; // CO1: quick sort
            default: return;
        }
        for (Student s : arr) System.out.println(s);
    }

    static void undo() {
        String last = undoStack.pop();    // CO3: stack pop
        if (last != null) System.out.println("Undone: " + last);
        else System.out.println("Nothing to undo.");
    }

    static void showQueue() {
        System.out.println("Pending tasks:");
        taskQueue.display();               // CO3: queue traversal
    }

    static void topN() {
        System.out.print("Enter N: ");
        int n = readInt();
        heap.topN(n);                      // CO4: heap extract top N
    }

    static int readInt() {
        while (true) {
            try { return sc.nextInt(); }
            catch (InputMismatchException e) {
                System.out.print("Invalid, re-enter: ");
                sc.next();
            }
        }
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== GRADE PROCESSING (DSA INTEGRATED) ===");
            System.out.println("1. Add Student    2. Remove Student");
            System.out.println("3. List Students  4. Search Student");
            System.out.println("5. Sort Students  6. Undo Last");
            System.out.println("7. Show Queue     8. Top N Students");
            System.out.println("9. Exit");
            System.out.print("Choice: ");
            switch (readInt()) {
                case 1: addStudent(); break;
                case 2: removeStudent(); break;
                case 3: students.display(); break;        // CO2: list traversal
                case 4: searchStudent(); break;           // CO1/CO4: search
                case 5: sortMenu(); break;                // CO1: sorting
                case 6: undo(); break;                     // CO3: stack
                case 7: showQueue(); break;                // CO3: queue
                case 8: topN(); break;                     // CO4: heap
                case 9: return;
            }
        }
    }
}