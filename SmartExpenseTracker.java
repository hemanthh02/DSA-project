import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         SMART EXPENSE TRACKER — Java DSA Edition            ║
 * ║  DSA Used: LinkedList, Stack, HashMap, PriorityQueue,       ║
 * ║            Binary Search, Bubble Sort, Tree (Category)      ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class SmartExpenseTracker {

    // ─────────────────────────────────────────────
    // DATA STRUCTURES
    // ─────────────────────────────────────────────

    /** Expense node for LinkedList */
    static class Expense {
        int id;
        String name;
        double amount;
        String category;
        String date;
        Expense next; // for manual LinkedList

        Expense(int id, String name, double amount, String category, String date) {
            this.id = id;
            this.name = name;
            this.amount = amount;
            this.category = category;
            this.date = date;
            this.next = null;
        }

        @Override
        public String toString() {
            return String.format("  [#%d] %-22s ₹%8.2f  |  %-14s  |  %s",
                    id, name, amount, category, date);
        }
    }

    /** ── DSA 1: Custom Singly LinkedList to store expenses ── */
    static class ExpenseLinkedList {
        Expense head;
        int size;

        void add(Expense e) {
            if (head == null) { head = e; }
            else {
                Expense cur = head;
                while (cur.next != null) cur = cur.next;
                cur.next = e;
            }
            size++;
        }

        boolean delete(int id) {
            if (head == null) return false;
            if (head.id == id) { head = head.next; size--; return true; }
            Expense cur = head;
            while (cur.next != null) {
                if (cur.next.id == id) { cur.next = cur.next.next; size--; return true; }
                cur = cur.next;
            }
            return false;
        }

        Expense findById(int id) {
            Expense cur = head;
            while (cur != null) { if (cur.id == id) return cur; cur = cur.next; }
            return null;
        }

        /** Convert linked list to array for sorting/searching */
        Expense[] toArray() {
            Expense[] arr = new Expense[size];
            Expense cur = head; int i = 0;
            while (cur != null) { arr[i++] = cur; cur = cur.next; }
            return arr;
        }

        double totalSpent() {
            double sum = 0;
            Expense cur = head;
            while (cur != null) { sum += cur.amount; cur = cur.next; }
            return sum;
        }
    }

    /** ── DSA 2: Stack for Undo last action ── */
    static class UndoStack {
        private final Deque<Expense> stack = new ArrayDeque<>();

        void push(Expense e) { stack.push(e); }

        Expense pop() { return stack.isEmpty() ? null : stack.pop(); }

        boolean isEmpty() { return stack.isEmpty(); }
    }

    /** ── DSA 3: HashMap for category-wise grouping ── */
    static HashMap<String, Double> categoryTotals(ExpenseLinkedList list) {
        HashMap<String, Double> map = new HashMap<>();
        Expense cur = list.head;
        while (cur != null) {
            map.merge(cur.category, cur.amount, Double::sum);
            cur = cur.next;
        }
        return map;
    }

    /** ── DSA 4: PriorityQueue (Max-Heap) for Top-3 Highest Expenses ── */
    static List<Expense> topExpenses(ExpenseLinkedList list, int n) {
        PriorityQueue<Expense> maxHeap = new PriorityQueue<>(
                (a, b) -> Double.compare(b.amount, a.amount));
        Expense cur = list.head;
        while (cur != null) { maxHeap.offer(cur); cur = cur.next; }
        List<Expense> top = new ArrayList<>();
        for (int i = 0; i < n && !maxHeap.isEmpty(); i++) top.add(maxHeap.poll());
        return top;
    }

    /** ── DSA 5: Bubble Sort by amount (ascending) ── */
    static Expense[] bubbleSortByAmount(Expense[] arr) {
        int n = arr.length;
        Expense[] sorted = Arrays.copyOf(arr, n);
        for (int i = 0; i < n - 1; i++)
            for (int j = 0; j < n - i - 1; j++)
                if (sorted[j].amount > sorted[j + 1].amount) {
                    Expense tmp = sorted[j]; sorted[j] = sorted[j + 1]; sorted[j + 1] = tmp;
                }
        return sorted;
    }

    /** ── DSA 6: Binary Search by expense ID (array must be sorted by id) ── */
    static int binarySearchById(Expense[] arr, int targetId) {
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (arr[mid].id == targetId) return mid;
            else if (arr[mid].id < targetId) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    /** ── DSA 7: Category Tree Node (N-ary tree simulation) ── */
    static class CategoryNode {
        String name;
        double total;
        List<CategoryNode> children = new ArrayList<>();

        CategoryNode(String name, double total) { this.name = name; this.total = total; }
    }

    static CategoryNode buildCategoryTree(HashMap<String, Double> map) {
        CategoryNode root = new CategoryNode("All Expenses", 0);
        for (Map.Entry<String, Double> e : map.entrySet()) {
            root.total += e.getValue();
            root.children.add(new CategoryNode(e.getKey(), e.getValue()));
        }
        root.children.sort((a, b) -> Double.compare(b.total, a.total));
        return root;
    }

    static void printCategoryTree(CategoryNode node, String indent) {
        System.out.printf("%s├─ %-16s ₹%.2f%n", indent, node.name, node.total);
        for (CategoryNode child : node.children)
            System.out.printf("%s│    └── %-12s ₹%.2f%n", indent, child.name, child.total);
    }

    // ─────────────────────────────────────────────
    // APP STATE
    // ─────────────────────────────────────────────
    static ExpenseLinkedList expenseList = new ExpenseLinkedList();
    static UndoStack undoStack = new UndoStack();
    static double budgetLimit = 0;
    static String userName = "Smart User";
    static int idCounter = 1;
    static Scanner sc = new Scanner(System.in);

    // ─────────────────────────────────────────────
    // DISPLAY HELPERS
    // ─────────────────────────────────────────────
    static void line()  { System.out.println("─".repeat(65)); }
    static void dline() { System.out.println("═".repeat(65)); }

    static void banner() {
        dline();
        System.out.println("   🧠  SMART EXPENSE TRACKER  —  Java DSA Edition");
        System.out.println("   👤  User: " + userName);
        System.out.printf ("   💸  Total Spent: ₹%.2f", expenseList.totalSpent());
        if (budgetLimit > 0)
            System.out.printf("   |   Budget: ₹%.2f   |   Remaining: ₹%.2f",
                    budgetLimit, budgetLimit - expenseList.totalSpent());
        System.out.println();
        dline();
    }

    static void mainMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │         MAIN MENU               │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. ➕  Add Expense             │");
        System.out.println("  │  2. 📋  View All Expenses       │");
        System.out.println("  │  3. 🗑️   Delete Expense          │");
        System.out.println("  │  4. ↩️   Undo Last Add           │");
        System.out.println("  │  5. 📊  Reports & Analytics     │");
        System.out.println("  │  6. 💰  Set Budget Limit        │");
        System.out.println("  │  7. 🔍  Search by ID            │");
        System.out.println("  │  8. 🔃  Sort Expenses by Amount │");
        System.out.println("  │  9. 👤  Profile Settings        │");
        System.out.println("  │  0. 🚪  Exit                    │");
        System.out.println("  └─────────────────────────────────┘");
        System.out.print("  Enter choice: ");
    }

    // ─────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────
    static boolean login() {
        dline();
        System.out.println("   🔐  SMART EXPENSE TRACKER — Login");
        dline();
        System.out.print("  Username: ");
        String u = sc.nextLine().trim();
        System.out.print("  Password: ");
        String p = sc.nextLine().trim();
        if (u.equals("admin") && p.equals("1234")) {
            System.out.println("\n  ✅ Login successful! Welcome, " + u + "!\n");
            return true;
        }
        System.out.println("  ❌ Invalid credentials! (admin / 1234)");
        return false;
    }

    // ─────────────────────────────────────────────
    // FEATURE: ADD EXPENSE
    // ─────────────────────────────────────────────
    static void addExpense() {
        line();
        System.out.println("  ➕  ADD NEW EXPENSE");
        line();
        System.out.print("  Name       : ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("  ⚠️  Name cannot be empty."); return; }

        System.out.print("  Amount (₹) : ");
        double amount;
        try { amount = Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  ❌ Invalid amount."); return; }

        System.out.println("  Categories: 1.Food  2.Travel  3.Bills  4.Entertainment  5.Shopping  6.Other");
        System.out.print("  Choose (1-6): ");
        String[] cats = {"Food","Travel","Bills","Entertainment","Shopping","Other"};
        int ci;
        try { ci = Integer.parseInt(sc.nextLine().trim()) - 1; }
        catch (NumberFormatException e) { ci = 5; }
        String category = (ci >= 0 && ci < 6) ? cats[ci] : "Other";

        String date = LocalDate.now().format(DateTimeFormatter.ISO_DATE);

        // ── Budget check (mirrors JS budget alert) ──
        if (budgetLimit > 0 && (expenseList.totalSpent() + amount) > budgetLimit) {
            double exceed = (expenseList.totalSpent() + amount) - budgetLimit;
            System.out.println();
            System.out.println("  ⚠️  ╔══════════════════════════════════╗");
            System.out.printf ("  ⚠️  ║  BUDGET EXCEEDED by ₹%.2f!%n", exceed);
            System.out.println("  ⚠️  ╚══════════════════════════════════╝");
            System.out.print("  Add anyway? (y/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println("  ↩️  Expense cancelled.");
                return;
            }
        }

        Expense exp = new Expense(idCounter++, name, amount, category, date);
        expenseList.add(exp);
        undoStack.push(exp);          // push to Undo Stack (DSA 2)
        System.out.println("\n  ✅ Expense added: " + exp);
    }

    // ─────────────────────────────────────────────
    // FEATURE: VIEW ALL (LinkedList traversal)
    // ─────────────────────────────────────────────
    static void viewAll() {
        line();
        System.out.println("  📋  ALL EXPENSES  (LinkedList traversal)");
        line();
        if (expenseList.size == 0) { System.out.println("  No expenses yet."); return; }
        Expense cur = expenseList.head;
        while (cur != null) { System.out.println(cur); cur = cur.next; }
        line();
        System.out.printf("  Total: ₹%.2f   |   Count: %d%n", expenseList.totalSpent(), expenseList.size);
    }

    // ─────────────────────────────────────────────
    // FEATURE: DELETE
    // ─────────────────────────────────────────────
    static void deleteExpense() {
        line();
        System.out.println("  🗑️   DELETE EXPENSE");
        line();
        viewAll();
        System.out.print("\n  Enter Expense ID to delete: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (expenseList.delete(id))
                System.out.println("  ✅ Expense #" + id + " deleted.");
            else
                System.out.println("  ❌ ID not found.");
        } catch (NumberFormatException e) { System.out.println("  ❌ Invalid ID."); }
    }

    // ─────────────────────────────────────────────
    // FEATURE: UNDO (Stack pop)
    // ─────────────────────────────────────────────
    static void undoLast() {
        line();
        System.out.println("  ↩️   UNDO LAST ADD  (Stack)");
        line();
        Expense e = undoStack.pop();
        if (e == null) { System.out.println("  Nothing to undo."); return; }
        if (expenseList.delete(e.id))
            System.out.println("  ✅ Undone: " + e);
        else
            System.out.println("  ⚠️  Could not undo (already deleted?).");
    }

    // ─────────────────────────────────────────────
    // FEATURE: REPORTS  (HashMap + PriorityQueue + Tree)
    // ─────────────────────────────────────────────
    static void showReports() {
        line();
        System.out.println("  📊  SPENDING ANALYTICS");
        dline();

        // ── HashMap report ──
        System.out.println("  [HashMap] Category-wise Breakdown:");
        line();
        HashMap<String, Double> map = categoryTotals(expenseList);
        if (map.isEmpty()) { System.out.println("  No data."); return; }
        map.forEach((cat, total) ->
            System.out.printf("  %-16s ₹%.2f%n", cat, total));

        // ── Category Tree ──
        System.out.println();
        System.out.println("  [Tree] Category Hierarchy:");
        line();
        CategoryNode root = buildCategoryTree(map);
        printCategoryTree(root, "  ");

        // ── PriorityQueue Top-3 ──
        System.out.println();
        System.out.println("  [Max-Heap] Top 3 Highest Expenses:");
        line();
        List<Expense> top3 = topExpenses(expenseList, 3);
        if (top3.isEmpty()) { System.out.println("  No data."); }
        else top3.forEach(System.out::println);

        // ── Bar chart (ASCII) ──
        System.out.println();
        System.out.println("  [ASCII Chart] Category Spending:");
        line();
        double maxVal = map.values().stream().mapToDouble(d -> d).max().orElse(1);
        map.entrySet().stream()
           .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
           .forEach(e -> {
               int bars = (int) (e.getValue() / maxVal * 30);
               System.out.printf("  %-14s │%s ₹%.0f%n",
                       e.getKey(), "█".repeat(bars), e.getValue());
           });

        line();
        System.out.printf("  Total Spent: ₹%.2f%n", expenseList.totalSpent());
        if (budgetLimit > 0) {
            double pct = (expenseList.totalSpent() / budgetLimit) * 100;
            System.out.printf("  Budget Used: %.1f%% of ₹%.2f%n", pct, budgetLimit);
        }
    }

    // ─────────────────────────────────────────────
    // FEATURE: SET BUDGET
    // ─────────────────────────────────────────────
    static void setBudget() {
        line();
        System.out.println("  💰  SET BUDGET LIMIT");
        line();
        System.out.print("  Enter monthly budget (₹): ");
        try {
            budgetLimit = Double.parseDouble(sc.nextLine().trim());
            System.out.printf("  ✅ Budget set to ₹%.2f%n", budgetLimit);
        } catch (NumberFormatException e) { System.out.println("  ❌ Invalid amount."); }
    }

    // ─────────────────────────────────────────────
    // FEATURE: BINARY SEARCH
    // ─────────────────────────────────────────────
    static void searchById() {
        line();
        System.out.println("  🔍  BINARY SEARCH by Expense ID");
        line();
        if (expenseList.size == 0) { System.out.println("  No expenses."); return; }
        System.out.print("  Enter ID to search: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Expense[] arr = expenseList.toArray();
            // IDs are inserted in order, so array is already sorted by id
            int idx = binarySearchById(arr, id);
            if (idx == -1) System.out.println("  ❌ Expense #" + id + " not found.");
            else           System.out.println("  ✅ Found at index " + idx + ":\n" + arr[idx]);
        } catch (NumberFormatException e) { System.out.println("  ❌ Invalid ID."); }
    }

    // ─────────────────────────────────────────────
    // FEATURE: SORT (Bubble Sort)
    // ─────────────────────────────────────────────
    static void sortExpenses() {
        line();
        System.out.println("  🔃  BUBBLE SORT by Amount (ascending)");
        line();
        if (expenseList.size == 0) { System.out.println("  No expenses."); return; }
        Expense[] sorted = bubbleSortByAmount(expenseList.toArray());
        for (Expense e : sorted) System.out.println(e);
        System.out.println("\n  ✅ Sorted view (original list unchanged)");
    }

    // ─────────────────────────────────────────────
    // FEATURE: PROFILE
    // ─────────────────────────────────────────────
    static void profileSettings() {
        line();
        System.out.println("  👤  PROFILE SETTINGS");
        line();
        System.out.println("  Current Name : " + userName);
        System.out.print("  New Name (Enter to skip): ");
        String n = sc.nextLine().trim();
        if (!n.isEmpty()) { userName = n; System.out.println("  ✅ Name updated."); }
    }

    // ─────────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────────
    public static void main(String[] args) {
        // Seed sample data
        expenseList.add(new Expense(idCounter++, "Lunch at Cafe",      250.0,  "Food",          "2026-03-10"));
        expenseList.add(new Expense(idCounter++, "Uber to Office",     180.5,  "Travel",        "2026-03-10"));
        expenseList.add(new Expense(idCounter++, "Electricity Bill",  1200.0,  "Bills",         "2026-03-09"));
        expenseList.add(new Expense(idCounter++, "Netflix",            499.0,  "Entertainment", "2026-03-08"));
        expenseList.add(new Expense(idCounter++, "Groceries",          850.0,  "Shopping",      "2026-03-07"));

        if (!login()) return;

        boolean running = true;
        while (running) {
            banner();
            mainMenu();
            String choice = sc.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1" -> addExpense();
                case "2" -> viewAll();
                case "3" -> deleteExpense();
                case "4" -> undoLast();
                case "5" -> showReports();
                case "6" -> setBudget();
                case "7" -> searchById();
                case "8" -> sortExpenses();
                case "9" -> profileSettings();
                case "0" -> { running = false; System.out.println("  👋 Goodbye!"); }
                default  -> System.out.println("  ⚠️  Invalid choice. Try again.");
            }
            if (running) { System.out.print("\n  [Press Enter to continue]"); sc.nextLine(); }
        }
        sc.close();
    }
}