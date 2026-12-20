/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JavaMaterials {
    private JavaMaterials() {
    }

    private static void add(Map<String, ExerciseMaterial> map, String string, String string2, String string3) {
        map.put(string, new ExerciseMaterial("Practice.java", string2, string3));
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        JavaMaterials.add(linkedHashMap, "java-types", "public final class Practice {\n    /** \u6570\u91cf\u5fc5\u987b\u4e3a\u6b63\uff0c\u5355\u4ef7\u5206\u503c\u4e0d\u53ef\u4e3a\u8d1f\uff1b\u683c\u5f0f\u6216\u8303\u56f4\u9519\u8bef\u629b\u5f02\u5e38\u3002 */\n    public static long total(String quantity, String unitCents) {/*<implement>*/\n        int count = Integer.parseInt(quantity);\n        long unit = Long.parseLong(unitCents);\n        if (count <= 0 || unit < 0) throw new IllegalArgumentException(\"\u975e\u6cd5\u6570\u91cf\u6216\u5355\u4ef7\");\n        // \u5148\u8f6c long \u907f\u514d int \u4e58\u6cd5\u6ea2\u51fa\uff1bmultiplyExact \u8fdb\u4e00\u6b65\u68c0\u6d4b long \u6ea2\u51fa\u3002\n        return Math.multiplyExact((long) count, unit);\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (total(\"3\", \"199\") != 597) throw new AssertionError();\n    }\n}\n", "\u5148\u89e3\u6790\u5e76\u6821\u9a8c\uff0c\u518d\u4f7f\u7528 multiplyExact \u68c0\u6d4b long \u6ea2\u51fa\u3002NumberFormatException \u4e5f\u662f IllegalArgumentException\uff1b\u8865\u6d4b\u975e\u6570\u5b57\u3001\u8d85\u51fa int \u6570\u91cf\u8303\u56f4\u53ca long \u4e58\u6cd5\u6ea2\u51fa\u3002");
        JavaMaterials.add(linkedHashMap, "java-branches", "public final class Practice {\n    public static int fee(long minutes) {/*<implement>*/\n        if (minutes < 0) throw new IllegalArgumentException(\"\u5206\u949f\u4e0d\u53ef\u4e3a\u8d1f\");\n        if (minutes <= 30) return 0;\n        long chargeable = minutes - 30;\n        long hours = chargeable / 60 + (chargeable % 60 == 0 ? 0 : 1);\n        return (int) Math.min(hours, 6) * 5;\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (fee(30) != 0 || fee(90) != 5 || fee(91) != 10 || fee(Long.MAX_VALUE) != 30) throw new AssertionError();\n    }\n}\n", "\u7528\u5546\u4e0e\u4f59\u6570\u5411\u4e0a\u53d6\u6574\uff0c\u907f\u514d minutes + 59 \u6ea2\u51fa\uff1b\u5148\u5c01\u9876\u5c0f\u65f6\u6570\u518d\u4e58\u8d39\u7528\u3002\u8865\u6d4b\u8d1f\u6570\u300131 \u5206\u949f\u548c\u5c01\u9876\u8fb9\u754c\u3002");
        JavaMaterials.add(linkedHashMap, "java-loops", "import java.math.BigDecimal;\nimport java.util.List;\npublic final class Practice {\n    public record Summary(int valid, int invalid, BigDecimal total) {}\n    public static Summary summarize(List<String> rows) {/*<implement>*/\n        int valid = 0, invalid = 0;\n        BigDecimal total = BigDecimal.ZERO;\n        for (String row : rows) {\n            if (row == null || row.isBlank()) continue;\n            String value = row.trim();\n            if (\"END\".equals(value)) break;\n            try {\n                BigDecimal amount = new BigDecimal(value);\n                if (amount.signum() < 0) { invalid++; continue; }\n                total = total.add(amount); valid++;\n            } catch (NumberFormatException error) { invalid++; }\n        }\n        return new Summary(valid, invalid, total);\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Summary s = summarize(List.of(\"1.25\", \"bad\", \"\", \"END\", \"999\"));\n        if (s.valid() != 1 || s.invalid() != 1 || s.total().compareTo(new BigDecimal(\"1.25\")) != 0) throw new AssertionError();\n    }\n}\n", "blank/null \u8df3\u8fc7\uff0cEND \u505c\u6b62\uff1b\u53ea\u6355\u83b7\u8f6c\u6362\u9519\u8bef\uff0c\u4e0d\u541e\u6389\u6240\u6709\u5f02\u5e38\u3002\u91d1\u989d\u4e0d\u53ef\u53d8\uff0c\u7d2f\u52a0\u65f6\u5fc5\u987b\u4f7f\u7528 add \u7684\u8fd4\u56de\u503c\u3002");
        JavaMaterials.add(linkedHashMap, "java-methods", "import java.math.*;\npublic final class Practice {\n    public static BigDecimal calculate(BigDecimal base, BigDecimal tax) {\n        return calculate(base, BigDecimal.ONE, tax);\n    }\n    public static BigDecimal calculate(BigDecimal base, BigDecimal discount, BigDecimal tax) {/*<implement>*/\n        validate(base, discount, tax);\n        return applyTax(applyDiscount(base, discount), tax).setScale(2, RoundingMode.HALF_UP);\n    /*</implement>*/}\n    private static void validate(BigDecimal base, BigDecimal discount, BigDecimal tax) {/*<implement>*/\n        if (base == null || discount == null || tax == null || base.signum() < 0 || tax.signum() < 0\n            || discount.signum() < 0 || discount.compareTo(BigDecimal.ONE) > 0) throw new IllegalArgumentException();\n    /*</implement>*/}\n    private static BigDecimal applyDiscount(BigDecimal base, BigDecimal discount) {/*<implement>*/\n        return base.multiply(discount);\n    /*</implement>*/}\n    private static BigDecimal applyTax(BigDecimal value, BigDecimal tax) {/*<implement>*/\n        return value.multiply(BigDecimal.ONE.add(tax));\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (calculate(BigDecimal.TEN, new BigDecimal(\"0.1\")).compareTo(new BigDecimal(\"11.00\")) != 0) throw new AssertionError();\n    }\n}\n", "discount \u662f 0 \u5230 1 \u7684\u4ef7\u683c\u4e58\u6570\uff0ctax \u662f\u975e\u8d1f\u7a0e\u7387\u3002\u91cd\u8f7d\u59d4\u6258\u7edf\u4e00\u5b9e\u73b0\uff0c\u6700\u540e\u820d\u5165\uff1bJava \u4f20\u9012\u5f15\u7528\u503c\u7684\u526f\u672c\uff0cBigDecimal \u4e0d\u53ef\u53d8\u3002");
        JavaMaterials.add(linkedHashMap, "java-arrays", "public final class Practice {\n    private final boolean[][] seats;\n    public Practice(int rows, int columns) {\n        if (rows <= 0 || columns <= 0) throw new IllegalArgumentException();\n        seats = new boolean[rows][columns];\n    }\n    private void check(int row, int column) {\n        if (row < 0 || row >= seats.length || column < 0 || column >= seats[0].length) throw new IndexOutOfBoundsException();\n    }\n    public boolean reserve(int row, int column) {/*<implement>*/\n        check(row, column);\n        if (seats[row][column]) return false;\n        seats[row][column] = true; return true;\n    /*</implement>*/}\n    public boolean cancel(int row, int column) {/*<implement>*/\n        check(row, column);\n        boolean previous = seats[row][column]; seats[row][column] = false; return previous;\n    /*</implement>*/}\n    public boolean[][] snapshot() {/*<implement>*/\n        boolean[][] copy = new boolean[seats.length][];\n        for (int i = 0; i < seats.length; i++) copy[i] = seats[i].clone();\n        return copy;\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Practice room = new Practice(2, 3); room.reserve(0, 0);\n        room.snapshot()[0][0] = false;\n        if (!room.snapshot()[0][0] || room.reserve(0, 0)) throw new AssertionError();\n    }\n}\n", "\u4e8c\u7ef4\u6570\u7ec4\u9700\u8981\u9010\u884c\u590d\u5236\uff1b\u53ea\u590d\u5236\u5916\u5c42\u4ecd\u5171\u4eab\u884c\u6570\u7ec4\u3002\u672c\u9898\u4e0d\u8981\u6c42\u7ebf\u7a0b\u5b89\u5168\u3002\u6d4b\u8bd5\u8d8a\u754c\u3001\u91cd\u590d\u53d6\u6d88\u4e0e\u5feb\u7167\u9694\u79bb\u3002");
        JavaMaterials.add(linkedHashMap, "java-strings", "import java.time.Instant;\npublic final class Practice {\n    public record Log(String userId, String action, Instant time) {}\n    public static Log parse(String line) {/*<implement>*/\n        if (line == null) throw new IllegalArgumentException();\n        String[] parts = line.split(\"\\\\|\", -1);\n        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) throw new IllegalArgumentException(\"\u5b57\u6bb5\u4e0d\u5b8c\u6574\");\n        return new Log(parts[0], parts[1], Instant.parse(parts[2]));\n    /*</implement>*/}\n    public static String summarize(Log log) {/*<implement>*/\n        return new StringBuilder().append(log.userId()).append(\":\").append(log.action()).append(\"@\").append(log.time()).toString();\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (!\"u:login@2026-01-01T00:00:00Z\".equals(summarize(parse(\"u|login|2026-01-01T00:00:00Z\")))) throw new AssertionError();\n    }\n}\n", "\u7ad6\u7ebf\u662f\u6b63\u5219\u5143\u5b57\u7b26\uff0c\u9700\u8981\u8f6c\u4e49\uff1bsplit \u7684 -1 \u53c2\u6570\u4fdd\u7559\u672b\u5c3e\u7a7a\u5b57\u6bb5\uff0c\u518d\u6821\u9a8c\u3002\u65f6\u95f4\u91c7\u7528 ISO-8601 Instant\u3002");
        JavaMaterials.add(linkedHashMap, "java-encapsulation", "public final class Practice {\n    private long cents;\n    public Practice(long initialCents) {\n        if (initialCents < 0) throw new IllegalArgumentException();\n        cents = initialCents;\n    }\n    public long balance() { return cents; }\n    public void deposit(long amount) {/*<implement>*/\n        if (amount <= 0) throw new IllegalArgumentException();\n        // \u5148\u5b8c\u6210\u8ba1\u7b97\u518d\u8d4b\u503c\uff1b\u6ea2\u51fa\u629b\u5f02\u5e38\u65f6\u539f\u4f59\u989d\u4fdd\u6301\u4e0d\u53d8\u3002\n        cents = Math.addExact(cents, amount);\n    /*</implement>*/}\n    public boolean withdraw(long amount) {/*<implement>*/\n        if (amount <= 0) throw new IllegalArgumentException();\n        if (amount > cents) return false;\n        cents -= amount; return true;\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Practice account = new Practice(100);\n        if (account.withdraw(101) || account.balance() != 100) throw new AssertionError();\n    }\n}\n", "\u4f59\u989d\u5b57\u6bb5\u79c1\u6709\uff0c\u6784\u9020\u5668\u548c\u884c\u4e3a\u65b9\u6cd5\u5171\u540c\u7ef4\u62a4\u4e0d\u53d8\u91cf\u3002\u4ee5\u5206\u4e3a\u5355\u4f4d\u5e76\u68c0\u67e5\u52a0\u6cd5\u6ea2\u51fa\uff1b\u8fd9\u4e0d\u662f\u7ebf\u7a0b\u5b89\u5168\u94f6\u884c\u7cfb\u7edf\u3002");
        JavaMaterials.add(linkedHashMap, "java-polymorphism", "import java.util.function.Consumer;\npublic final class Practice {\n    public interface Notifier { void send(String message); }\n    public static final class Email implements Notifier {\n        private final Consumer<String> transport;\n        public Email(Consumer<String> transport) { this.transport = transport; }\n        @Override public void send(String message) {/*<implement>*/\n            if (message == null || message.isBlank()) throw new IllegalArgumentException();\n            transport.accept(\"email:\" + message);\n        /*</implement>*/}\n    }\n    public static final class Sms implements Notifier {\n        private final Consumer<String> transport;\n        public Sms(Consumer<String> transport) { this.transport = transport; }\n        @Override public void send(String message) {/*<implement>*/\n            if (message == null || message.isBlank()) throw new IllegalArgumentException();\n            transport.accept(\"sms:\" + message);\n        /*</implement>*/}\n    }\n    public static void notifyUser(Notifier notifier, String text) { notifier.send(text); }\n    public static void main(String[] args) {\n        java.util.List<String> sent = new java.util.ArrayList<>();\n        notifyUser(new Email(sent::add), \"hello\"); notifyUser(new Sms(sent::add), \"hello\");\n        if (sent.size() != 2) throw new AssertionError();\n    }\n}\n", "\u8c03\u7528\u65b9\u4f9d\u8d56\u63a5\u53e3\uff0c\u65e0 instanceof \u5206\u652f\u3002\u4f20\u8f93\u5668\u7528\u4f9d\u8d56\u6ce8\u5165\u66ff\u6362\uff0c\u6d4b\u8bd5\u4e0d\u5b9e\u9645\u53d1\u77ed\u4fe1\uff1b\u4f20\u8f93\u5931\u8d25\u5f02\u5e38\u5411\u4e0a\u4f20\u64ad\u3002");
        JavaMaterials.add(linkedHashMap, "java-equality", "import java.util.*;\npublic final class Practice {\n    private final String id;\n    private String name;\n    public Practice(String id, String name) { this.id = Objects.requireNonNull(id); this.name = name; }\n    public void rename(String name) { this.name = name; }\n    @Override public boolean equals(Object other) {/*<implement>*/\n        return this == other || other instanceof Practice product && id.equals(product.id);\n    /*</implement>*/}\n    @Override public int hashCode() {/*<implement>*/\n        return id.hashCode();\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Set<Practice> products = new HashSet<>();\n        Practice p = new Practice(\"1\", \"A\"); products.add(p); p.rename(\"B\");\n        if (!products.contains(new Practice(\"1\", \"C\")) || p.equals(null)) throw new AssertionError();\n    }\n}\n", "\u76f8\u7b49\u6027\u53ea\u4f9d\u8d56\u4e0d\u53ef\u53d8 ID\uff0chashCode \u5fc5\u987b\u9075\u5b88\u76f8\u7b49\u5951\u7ea6\u3002final \u7c7b\u907f\u514d\u5b50\u7c7b\u7834\u574f\u5bf9\u79f0\u6027\uff1b\u4fee\u6539 name \u4e0d\u5f71\u54cd\u96c6\u5408\u5b9a\u4f4d\u3002");
        JavaMaterials.add(linkedHashMap, "java-money", "import java.math.*;\npublic final class Practice {\n    public static BigDecimal settle(String price, int count, String discount) {/*<implement>*/\n        BigDecimal unit = new BigDecimal(price), rate = new BigDecimal(discount);\n        if (count <= 0 || unit.signum() < 0 || rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0) throw new IllegalArgumentException();\n        return unit.multiply(BigDecimal.valueOf(count)).multiply(rate).setScale(2, RoundingMode.HALF_UP);\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (settle(\"0.10\", 3, \"1\").compareTo(new BigDecimal(\"0.30\")) != 0 || !settle(\"2.345\", 1, \"1\").equals(new BigDecimal(\"2.35\"))) throw new AssertionError();\n    }\n}\n", "\u5341\u8fdb\u5236\u5b57\u7b26\u4e32\u6784\u9020\u907f\u514d double \u8bef\u5dee\uff0c\u6700\u7ec8\u91d1\u989d\u7edf\u4e00\u4e24\u4f4d\uff1b\u6570\u503c\u76f8\u7b49\u901a\u5e38\u4f7f\u7528 compareTo\uff0cequals \u540c\u65f6\u6bd4\u8f83 scale\u3002");
        JavaMaterials.add(linkedHashMap, "java-time", "import java.time.*;\npublic final class Practice {\n    public enum Status { PENDING, PAID, CANCELLED }\n    private final Clock clock;\n    public Practice(Clock clock) { this.clock = java.util.Objects.requireNonNull(clock); }\n    public boolean canPay(Status status, Instant expiresAt) {/*<implement>*/\n        return status == Status.PENDING && clock.instant().isBefore(expiresAt);\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Instant expiry = Instant.parse(\"2026-01-01T00:00:00Z\");\n        Practice service = new Practice(Clock.fixed(expiry, ZoneOffset.UTC));\n        if (service.canPay(Status.PENDING, expiry)) throw new AssertionError();\n    }\n}\n", "\u5b9a\u4e49\u5230\u671f\u77ac\u95f4\u4e0d\u53ef\u652f\u4ed8\uff0c\u4f7f\u7528 Instant \u6bd4\u8f83\u7edd\u5bf9\u65f6\u523b\uff0cClock \u53ef\u6ce8\u5165\u5e76\u51bb\u7ed3\u3002\u8865\u6d4b\u524d\u4e00\u7eb3\u79d2\u3001\u53d6\u6d88\u72b6\u6001\u548c\u65f6\u533a\u5c55\u793a\u3002");
        JavaMaterials.add(linkedHashMap, "java-list", "import java.util.*;\npublic final class Practice {\n    public record Todo(String id, boolean done) {}\n    private final List<Todo> tasks = new ArrayList<>();\n    public void add(String id) {/*<implement>*/\n        if (id == null || id.isBlank() || tasks.stream().anyMatch(t -> t.id().equals(id))) throw new IllegalArgumentException();\n        tasks.add(new Todo(id, false));\n    /*</implement>*/}\n    public boolean complete(String id) {/*<implement>*/\n        for (int i = 0; i < tasks.size(); i++) if (tasks.get(i).id().equals(id)) { tasks.set(i, new Todo(id, true)); return true; }\n        return false;\n    /*</implement>*/}\n    public void removeCompleted() {/*<implement>*/\n        tasks.removeIf(Todo::done);\n    /*</implement>*/}\n    public List<Todo> snapshot() { return List.copyOf(tasks); }\n    public static void main(String[] args) {\n        Practice p = new Practice(); p.add(\"a\"); p.add(\"b\"); p.complete(\"a\"); p.complete(\"b\"); p.removeCompleted();\n        if (!p.snapshot().isEmpty()) throw new AssertionError();\n    }\n}\n", "ArrayList \u4fdd\u5e8f\uff0crecord \u4e0d\u53ef\u53d8\uff0c\u6279\u91cf\u5220\u9664\u4f7f\u7528 removeIf \u907f\u514d foreach \u5185\u7ed3\u6784\u4fee\u6539\u3002\u91cd\u590d ID \u62d2\u7edd\uff0c\u4e0d\u5b58\u5728 ID \u8fd4\u56de false\u3002");
        JavaMaterials.add(linkedHashMap, "java-set", "import java.util.*;\npublic final class Practice {\n    public static List<String> normalize(List<String> values) {/*<implement>*/\n        Set<String> seen = new LinkedHashSet<>();\n        List<String> result = new ArrayList<>();\n        for (String raw : values) {\n            if (raw == null || raw.isBlank()) continue;\n            String tag = raw.trim();\n            if (seen.add(tag.toLowerCase(Locale.ROOT))) result.add(tag);\n        }\n        return List.copyOf(result);\n    /*</implement>*/}\n    public static void main(String[] args) {\n        if (!normalize(Arrays.asList(\" Java \", \"java\", null, \"C\")).equals(List.of(\"Java\", \"C\"))) throw new AssertionError();\n    }\n}\n", "\u53bb\u91cd\u952e\u7528 Locale.ROOT \u5c0f\u5199\uff0c\u5c55\u793a\u4fdd\u7559\u9996\u6b21\u5199\u6cd5\uff1b\u8df3\u8fc7 null/\u7a7a\u767d\u3002\u6b64\u89c4\u5219\u4e0d\u58f0\u79f0\u63d0\u4f9b\u6240\u6709 Unicode \u8bed\u8a00\u7684\u5927\u5c0f\u5199\u6298\u53e0\u3002");
        JavaMaterials.add(linkedHashMap, "java-map", "import java.math.BigDecimal;\nimport java.util.*;\npublic final class Practice {\n    public record Item(BigDecimal price, int count) {}\n    private final Map<String, Item> items = new LinkedHashMap<>();\n    public void add(String id, BigDecimal price, int count) {/*<implement>*/\n        if (id == null || id.isBlank() || price == null || price.signum() < 0 || count <= 0) throw new IllegalArgumentException();\n        Item previous = items.get(id);\n        if (previous != null && previous.price().compareTo(price) != 0) throw new IllegalArgumentException(\"\u540c\u5546\u54c1\u4ef7\u683c\u51b2\u7a81\");\n        int quantity = previous == null ? count : Math.addExact(previous.count(), count);\n        items.put(id, new Item(price, quantity));\n    /*</implement>*/}\n    public boolean remove(String id) {/*<implement>*/\n        return items.remove(id) != null;\n    /*</implement>*/}\n    public BigDecimal total() {/*<implement>*/\n        BigDecimal sum = BigDecimal.ZERO;\n        for (Item item : items.values()) sum = sum.add(item.price().multiply(BigDecimal.valueOf(item.count())));\n        return sum;\n    /*</implement>*/}\n    public static void main(String[] args) {\n        Practice cart = new Practice(); cart.add(\"a\", new BigDecimal(\"1.20\"), 2); cart.add(\"a\", new BigDecimal(\"1.2\"), 1);\n        if (cart.total().compareTo(new BigDecimal(\"3.60\")) != 0) throw new AssertionError();\n    }\n}\n", "\u4fee\u6539\u524d\u5b8c\u6210\u4ef7\u683c\u4e00\u81f4\u6027\u4e0e\u6570\u91cf\u6ea2\u51fa\u68c0\u67e5\uff0c\u5931\u8d25\u4e0d\u6539\u53d8\u8d2d\u7269\u8f66\u3002BigDecimal \u6570\u503c\u4ef7\u683c\u6bd4\u8f83\u7528 compareTo\u3002\u672c\u9898\u4e0d\u8981\u6c42\u591a\u7ebf\u7a0b\u5171\u4eab\u3002");
        JavaMaterials.add(linkedHashMap, "java-generics", "import java.util.*;\nimport java.util.function.Function;\npublic final class Practice {\n    public record Page<T>(List<T> items, long total, int number) {\n        public Page { items = List.copyOf(items); if (total < items.size() || number < 1) throw new IllegalArgumentException(); }\n        public <R> Page<R> map(Function<? super T, ? extends R> mapper) {/*<implement>*/\n            List<R> mapped = new ArrayList<>();\n            for (T item : items) mapped.add(mapper.apply(item));\n            return new Page<>(mapped, total, number);\n        /*</implement>*/}\n    }\n    public record User(String name) {}\n    public record UserView(String display) {}\n    public static void main(String[] args) {\n        List<User> source = new ArrayList<>(List.of(new User(\"A\")));\n        Page<User> page = new Page<>(source, 10, 1); source.clear();\n        Page<UserView> views = page.map(user -> new UserView(user.name()));\n        if (views.items().size() != 1 || views.total() != 10) throw new AssertionError();\n    }\n}\n", "\u53c2\u6570\u4f7f\u7528\u6d88\u8d39\u8005 super\u3001\u751f\u4ea7\u8005 extends\uff0c\u6620\u5c04\u4fdd\u6301\u5143\u6570\u636e\uff1bList.copyOf \u9694\u79bb\u5217\u8868\u4e14\u62d2\u7edd null \u5143\u7d20\uff0c\u4e0d\u5bf9\u5143\u7d20\u505a\u6df1\u590d\u5236\u3002");
        JavaMaterials.add(linkedHashMap, "java-exceptions", "import java.io.*;\nimport java.nio.file.*;\nimport java.nio.charset.StandardCharsets;\nimport java.util.*;\npublic final class Practice {\n    public record Problem(int line, String reason) {}\n    public record Report(List<String> names, List<Problem> problems) {}\n    public static final class ImportException extends IOException {\n        public ImportException(IOException cause) { super(\"\u5bfc\u5165\u6587\u4ef6\u5931\u8d25\", cause); }\n    }\n    /** \u7b80\u5316 CSV\uff1a\u6bcf\u884c id,name\uff1b\u672c\u7ec3\u4e60\u4e0d\u652f\u6301\u5e26\u5f15\u53f7/\u9017\u53f7\u7684\u5b57\u6bb5\u3002 */\n    public static Report load(Path file) throws ImportException {/*<implement>*/\n        List<String> names = new ArrayList<>(); List<Problem> problems = new ArrayList<>();\n        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {\n            String line; int number = 0;\n            while ((line = reader.readLine()) != null) {\n                number++; String[] parts = line.split(\",\", -1);\n                if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) problems.add(new Problem(number, \"\u9700\u8981 id,name \u4e24\u4e2a\u975e\u7a7a\u5b57\u6bb5\"));\n                else names.add(parts[1]);\n            }\n        } catch (IOException error) { throw new ImportException(error); }\n        return new Report(List.copyOf(names), List.copyOf(problems));\n    /*</implement>*/}\n    public static void main(String[] args) throws Exception {\n        if (args.length != 1) { System.out.println(\"\u7528\u6cd5: java Practice <csv\u8def\u5f84>\"); return; }\n        System.out.println(load(Path.of(args[0])));\n    }\n}\n", "IO \u5931\u8d25\u4fdd\u7559 cause \u5e76\u7ec8\u6b62\uff0c\u884c\u683c\u5f0f\u9519\u8bef\u6536\u96c6\u4e14\u7ee7\u7eed\u3002\u751f\u4ea7 CSV \u5e94\u4f7f\u7528\u652f\u6301\u5f15\u53f7\u8f6c\u4e49\u7684\u89e3\u6790\u5668\u3002\u672c\u4f8b\u4e0d\u8bb0\u5f55\u539f\u59cb\u654f\u611f\u884c\u3002");
        JavaMaterials.add(linkedHashMap, "java-io", "import java.nio.file.*;\nimport java.nio.charset.StandardCharsets;\nimport java.io.IOException;\npublic final class Practice {\n    /** \u53ea\u5141\u8bb8\u6839\u76ee\u5f55\u4e2d\u7684\u5355\u4e2a\u6587\u4ef6\u540d\uff1b\u4e0d\u652f\u6301\u5b50\u8def\u5f84\u3002\u539f\u5b50\u66ff\u6362\u4e0d\u652f\u6301\u5219\u660e\u786e\u5931\u8d25\u3002 */\n    public static void save(Path directory, String filename, String text) throws IOException {/*<implement>*/\n        if (filename == null || filename.isBlank() || filename.equals(\".\") || filename.equals(\"..\") || filename.contains(\"/\") || filename.contains(\"\\\\\") || filename.contains(\":\")) throw new IllegalArgumentException();\n        Path root = directory.toRealPath();\n        Path target = root.resolve(filename).normalize();\n        if (!target.getParent().equals(root) || Files.isSymbolicLink(target)) throw new IOException(\"\u62d2\u7edd\u4e0d\u5b89\u5168\u76ee\u6807\");\n        Path temporary = Files.createTempFile(root, \".coach-\", \".tmp\");\n        try {\n            Files.writeString(temporary, text, StandardCharsets.UTF_8);\n            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);\n        } finally { Files.deleteIfExists(temporary); }\n    /*</implement>*/}\n    public static void main(String[] args) throws Exception {\n        if (args.length != 2) { System.out.println(\"\u7528\u6cd5: java Practice <\u5df2\u5b58\u5728\u76ee\u5f55> <\u6587\u4ef6\u540d>\"); return; }\n        save(Path.of(args[0]), args[1], \"\u4e2d\u6587\u914d\u7f6e\");\n    }\n}\n", "\u5148\u5199\u540c\u76ee\u5f55\u4e34\u65f6\u6587\u4ef6\u518d\u539f\u5b50\u66ff\u6362\uff0c\u660e\u786e\u4e0d\u652f\u6301 ATOMIC_MOVE \u65f6\u5931\u8d25\uff0c\u4e0d\u964d\u7ea7\u4e3a\u5148\u5220\u539f\u6587\u4ef6\u3002\u672c\u4f8b\u9632\u4e00\u822c\u8f93\u5165\u7a7f\u8d8a\uff0c\u4e0d\u63d0\u4f9b\u62b5\u5fa1\u6076\u610f\u5e76\u53d1\u66ff\u6362\u76ee\u5f55\u7684\u5b89\u5168\u6c99\u7bb1\u3002");
        JavaMaterials.add(linkedHashMap, "java-stream", "import java.math.BigDecimal;\nimport java.util.*;\nimport java.util.function.Predicate;\nimport java.util.stream.Collectors;\npublic final class Practice {\n    public record Order(String category, boolean paid, BigDecimal amount) {}\n    public static Map<String, BigDecimal> report(List<Order> orders, Predicate<Order> selection) {/*<implement>*/\n        return orders.stream().filter(selection).collect(Collectors.groupingBy(Order::category,\n            TreeMap::new, Collectors.reducing(BigDecimal.ZERO, Order::amount, BigDecimal::add)));\n    /*</implement>*/}\n    public static void main(String[] args) {\n        var result = report(List.of(new Order(\"book\", true, BigDecimal.TEN), new Order(\"book\", false, BigDecimal.ONE)), Order::paid);\n        if (result.get(\"book\").compareTo(BigDecimal.TEN) != 0) throw new AssertionError();\n    }\n}\n", "Predicate \u62bd\u51fa\u7b5b\u9009\u884c\u4e3a\uff0cgroupingBy + reducing \u5f52\u7ea6\u91d1\u989d\uff0c\u4e0d\u4fee\u6539\u5916\u90e8\u72b6\u6001\u3002\u5047\u8bbe\u8ba2\u5355\u5b57\u6bb5\u5df2\u6821\u9a8c\u975e\u7a7a\uff0c\u91d1\u989d\u975e\u8d1f\uff1b\u8865\u6d4b\u7a7a\u8ba2\u5355\u4e0e\u591a\u4e2a\u5206\u7c7b\u3002");
        JavaMaterials.add(linkedHashMap, "java-reflection", "import java.lang.annotation.*;\nimport java.lang.reflect.*;\nimport java.util.*;\npublic final class Practice {\n    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)\n    public @interface Required {}\n    public static List<String> validate(Object object) {/*<implement>*/\n        Objects.requireNonNull(object); List<String> errors = new ArrayList<>();\n        for (Class<?> type = object.getClass(); type != Object.class; type = type.getSuperclass()) {\n            for (Field field : type.getDeclaredFields()) {\n                if (!field.isAnnotationPresent(Required.class) || Modifier.isStatic(field.getModifiers())) continue;\n                String name = type.getSimpleName() + \".\" + field.getName();\n                if (field.getType() != String.class) throw new IllegalArgumentException(name + \" \u53ea\u652f\u6301\u5b57\u7b26\u4e32\");\n                if (!field.trySetAccessible()) throw new IllegalStateException(name + \" \u4e0d\u53ef\u8bbf\u95ee\");\n                try { String value = (String) field.get(object); if (value == null || value.isBlank()) errors.add(name + \" \u4e0d\u80fd\u4e3a\u7a7a\"); }\n                catch (IllegalAccessException error) { throw new IllegalStateException(name, error); }\n            }\n        }\n        return List.copyOf(errors);\n    /*</implement>*/}\n    static final class User { @Required private String name = \" \"; }\n    public static void main(String[] args) { if (validate(new User()).size() != 1) throw new AssertionError(); }\n}\n", "\u663e\u5f0f\u626b\u63cf\u7ee7\u627f\u5b57\u6bb5\uff0c\u5ffd\u7565 static\uff1b\u4e0d\u652f\u6301\u7684\u7c7b\u578b\u4e0e\u6a21\u5757\u8bbf\u95ee\u9650\u5236\u660e\u786e\u62a5\u9519\uff0c\u4e0d\u5f53\u4f5c\u9a8c\u8bc1\u6210\u529f\u3002\u751f\u4ea7\u53ef\u4f18\u5148\u4f7f\u7528 Bean Validation\u3002");
        JavaMaterials.add(linkedHashMap, "java-network", "import java.net.*;\nimport java.net.http.*;\nimport java.time.Duration;\nimport java.io.IOException;\npublic final class Practice {\n    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();\n    public String fetch(URI uri, Duration timeout) throws IOException, InterruptedException {/*<implement>*/\n        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout).GET().build();\n        var response = client.send(request, HttpResponse.BodyHandlers.ofString());\n        if (response.statusCode() / 100 != 2) throw new IOException(\"HTTP \" + response.statusCode());\n        if (response.body().isBlank()) throw new IOException(\"\u7a7a\u54cd\u5e94\");\n        return response.body();\n    /*</implement>*/}\n    public static void main(String[] args) throws Exception {\n        if (args.length != 1) { System.out.println(\"\u63d0\u4f9b\u672c\u5730\u6d4b\u8bd5 HTTP URL\uff1b\u4e0d\u8981\u4f9d\u8d56\u516c\u5171\u7f51\u7ad9\"); return; }\n        System.out.println(new Practice().fetch(URI.create(args[0]), Duration.ofSeconds(1)));\n    }\n}\n", "\u533a\u5206\u7f51\u7edc/\u8d85\u65f6\u5f02\u5e38\u3001\u72b6\u6001\u7801\u5931\u8d25\u4e0e\u7a7a\u54cd\u5e94\uff1b\u4e0d\u81ea\u52a8\u91cd\u8bd5\u3002\u672c\u4f8b\u628a\u975e\u7a7a\u6587\u672c\u5f53\u6709\u6548\u54cd\u5e94\uff0c\u82e5\u4e1a\u52a1\u9700\u8981 JSON \u5e94\u6dfb\u52a0\u89e3\u6790\u9a8c\u8bc1\uff1b\u6d4b\u8bd5\u7528\u672c\u5730 HttpServer \u6a21\u62df 200/500/\u5ef6\u8fdf\uff0c\u4e0d\u9002\u5408\u65e0\u4e0a\u9650\u4e0b\u8f7d\u3002");
        linkedHashMap.put("legacy-0", new ExerciseMaterial("Inventory.java", "public final class Inventory {\n    private int stock = 100;\n    public synchronized boolean tryReserve(int count) {/*<implement>*/\n        if (count <= 0) throw new IllegalArgumentException();\n        if (stock < count) return false;\n        stock -= count; return true;\n    /*</implement>*/}\n    public synchronized int remaining() { return stock; }\n    public static void main(String[] args) throws Exception {\n        for (int round = 0; round < 100; round++) {\n            Inventory inventory = new Inventory();\n            var start = new java.util.concurrent.CountDownLatch(1);\n            var success = new java.util.concurrent.atomic.AtomicInteger();\n            Thread[] threads = new Thread[100];\n            for (int i = 0; i < threads.length; i++) {\n                threads[i] = new Thread(() -> { try { start.await(); if (inventory.tryReserve(2)) success.incrementAndGet(); }\n                    catch (InterruptedException error) { Thread.currentThread().interrupt(); } });\n                threads[i].start();\n            }\n            start.countDown(); for (Thread thread : threads) thread.join();\n            if (success.get() != 50 || inventory.remaining() != 0) throw new AssertionError();\n        }\n    }\n}\n", "\u540c\u6b65\u65b9\u6cd5\u4fdd\u62a4\u540c\u4e00\u5b9e\u4f8b\u68c0\u67e5\u4e0e\u6263\u51cf\uff0c\u8bfb\u53d6\u4e5f\u52a0\u9501\u4fdd\u8bc1\u53ef\u89c1\u6027\u3002\u5165\u53e3\u5305\u62ec\u591a\u8f6e\u5e76\u53d1\u65ad\u8a00\uff0c\u4f46\u4ecd\u5e94\u8865\u6d4b\u975e\u6cd5\u53c2\u6570\uff1b\u4e0d\u4fdd\u8bc1\u8de8 JVM \u6b63\u786e\u3002"));
        linkedHashMap.put("legacy-1", new ExerciseMaterial("RequestCounter.java", "import java.util.concurrent.atomic.AtomicInteger;\npublic final class RequestCounter {\n    private final AtomicInteger count = new AtomicInteger();\n    public void increment() {/*<implement>*/\n        count.incrementAndGet();\n    /*</implement>*/}\n    public long count() { return count.get(); }\n    public static void main(String[] args) throws Exception {\n        RequestCounter counter = new RequestCounter(); Thread[] threads = new Thread[32];\n        for (int i = 0; i < threads.length; i++) { threads[i] = new Thread(() -> { for (int n = 0; n < 10000; n++) counter.increment(); }); threads[i].start(); }\n        for (Thread thread : threads) thread.join();\n        if (counter.count() != 320000) throw new AssertionError();\n    }\n}\n", "AtomicInteger \u539f\u5b50\u81ea\u589e\u907f\u514d\u4e22\u5931\u66f4\u65b0\uff0cjoin \u540e\u6700\u7ec8\u65ad\u8a00\uff1bvolatile ++ \u4e0d\u4fdd\u8bc1\u539f\u5b50\u6027\u3002LongAdder \u9002\u5408\u9ad8\u7ade\u4e89\u7edf\u8ba1\u4f46 sum \u4e0d\u662f\u5e76\u53d1\u66f4\u65b0\u4e0b\u7684\u539f\u5b50\u5feb\u7167\uff0c\u53e6\u5199\u6bd4\u8f83\u5b9e\u9a8c\uff1bint \u8ba1\u6570\u5b58\u5728\u6ea2\u51fa\u8fb9\u754c\u3002"));
        linkedHashMap.put("java-adv-retry", new ExerciseMaterial("Practice.java", """
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Practice {
    public interface Action<T> {
        T run() throws Exception;
    }

    public interface Sleeper {
        void sleep(Duration duration) throws InterruptedException;
    }

    public static <T> T retry(Action<T> action, int attempts, Duration baseDelay, Sleeper sleeper) throws Exception {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(baseDelay, "baseDelay");
        Objects.requireNonNull(sleeper, "sleeper");
        if (attempts < 1) throw new IllegalArgumentException("attempts 至少为 1");
        if (baseDelay.isNegative()) throw new IllegalArgumentException("baseDelay 不能为负");
        /*<implement>*/
        List<Exception> failures = new ArrayList<>();
        Duration delay = baseDelay;
        for (int attempt = 1; ; attempt++) {
            try {
                return action.run();
            } catch (IOException retryable) {
                failures.add(retryable);
                if (attempt >= attempts) {
                    IOException last = (IOException) failures.get(failures.size() - 1);
                    failures.subList(0, failures.size() - 1).forEach(last::addSuppressed);
                    throw last;
                }
                try {
                    sleeper.sleep(delay);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw interrupted;
                }
                delay = delay.multipliedBy(2);
            }
        }
        /*</implement>*/
    }
}
""", "只重试 IOException：指数退避通过 Sleeper 注入，测试不必真的睡眠。最后一次异常保留 suppressed 记录全部失败；中断时恢复中断标志再抛出。不适用于需要幂等保证的写操作，重试本身不提供幂等。"));
        linkedHashMap.put("java-adv-ttl-cache", new ExerciseMaterial("Practice.java", """
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Objects;

public final class Practice {
    public record Entry<V>(V value, Instant expiresAt) {}

    public static final class Cache<K, V> {
        private final LinkedHashMap<K, Entry<V>> entries = new LinkedHashMap<>(16, 0.75f, true);
        private Clock clock;
        private Duration ttl;
        private int capacity;

        public Cache(Clock clock, Duration ttl, int capacity) {
            /*<implement>*/
            Objects.requireNonNull(clock, "clock");
            Objects.requireNonNull(ttl, "ttl");
            if (ttl.isZero() || ttl.isNegative()) throw new IllegalArgumentException("ttl 必须为正");
            if (capacity < 1) throw new IllegalArgumentException("capacity 至少为 1");
            this.clock = clock;
            this.ttl = ttl;
            this.capacity = capacity;
            /*</implement>*/
        }

        public synchronized V get(K key) {
            /*<implement>*/
            Objects.requireNonNull(key, "key");
            Entry<V> entry = entries.get(key);
            if (entry == null) return null;
            if (!clock.instant().isBefore(entry.expiresAt())) {
                entries.remove(key);
                return null;
            }
            return entry.value();
            /*</implement>*/
        }

        public synchronized void put(K key, V value) {
            /*<implement>*/
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(value, "value");
            entries.put(key, new Entry<>(value, clock.instant().plus(ttl)));
            Iterator<K> eldest = entries.keySet().iterator();
            while (entries.size() > capacity && eldest.hasNext()) {
                eldest.next();
                eldest.remove();
            }
            /*</implement>*/
        }

        public synchronized int size() {
            /*<implement>*/
            Instant now = clock.instant();
            entries.entrySet().removeIf(entry -> !now.isBefore(entry.getValue().expiresAt()));
            return entries.size();
            /*</implement>*/
        }
    }
}
""", "过期时刻用注入的 Clock 计算，便于测试；LinkedHashMap 的 accessOrder 实现 LRU，读写统一用监视器保护。过期条目只在 get/size 时惰性清理，不启后台线程。属于单 JVM 本地缓存，多实例之间不一致。"));
        linkedHashMap.put("java-adv-queue", new ExerciseMaterial("Practice.java", """
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class Practice {
    public static final class BoundedQueue<T> implements AutoCloseable {
        private final ArrayDeque<T> items;
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notEmpty = lock.newCondition();
        private final Condition notFull = lock.newCondition();
        private boolean closed;

        public BoundedQueue(int capacity) {
            /*<implement>*/
            if (capacity < 1) throw new IllegalArgumentException("capacity 至少为 1");
            this.capacity = capacity;
            this.items = new ArrayDeque<>(capacity);
            /*</implement>*/
        }

        public boolean offer(T item, Duration timeout) throws InterruptedException {
            /*<implement>*/
            Objects.requireNonNull(item, "item");
            long nanos = remaining(timeout);
            lock.lockInterruptibly();
            try {
                while (!closed && items.size() == capacity) {
                    if (nanos <= 0L) return false;
                    nanos = notFull.awaitNanos(nanos);
                }
                if (closed) return false;
                items.addLast(item);
                notEmpty.signal();
                return true;
            } finally {
                lock.unlock();
            }
            /*</implement>*/
        }

        public T poll(Duration timeout) throws InterruptedException {
            /*<implement>*/
            long nanos = remaining(timeout);
            lock.lockInterruptibly();
            try {
                while (items.isEmpty()) {
                    if (closed) return null;
                    if (nanos <= 0L) return null;
                    nanos = notEmpty.awaitNanos(nanos);
                }
                T item = items.removeFirst();
                notFull.signal();
                return item;
            } finally {
                lock.unlock();
            }
            /*</implement>*/
        }

        private static long remaining(Duration timeout) {
            Objects.requireNonNull(timeout, "timeout");
            if (timeout.isNegative()) throw new IllegalArgumentException("timeout 不能为负");
            return timeout.toNanos();
        }

        @Override
        public void close() {
            /*<implement>*/
            lock.lock();
            try {
                closed = true;
                notEmpty.signalAll();
                notFull.signalAll();
            } finally {
                lock.unlock();
            }
            /*</implement>*/
        }

        public int size() {
            /*<implement>*/
            lock.lock();
            try {
                return items.size();
            } finally {
                lock.unlock();
            }
            /*</implement>*/
        }
    }
}
""", "Condition 分别唤醒生产者与消费者，awaitNanos 处理批量唤醒后的剩余超时；close 只置标志并唤醒，不丢弃已入队元素。lockInterruptibly 保证等锁阶段可中断。不提供公平锁与持久化，不能跨进程。"));
        linkedHashMap.put("java-adv-index", new ExerciseMaterial("Practice.java", """
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Practice {
    public record Document(String id, String text) {}

    private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+");

    public static List<String> top(List<Document> documents, String term, int limit) {
        /*<implement>*/
        Objects.requireNonNull(documents, "documents");
        Objects.requireNonNull(term, "term");
        if (limit <= 0) return List.of();
        String needle = term.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) return List.of();
        Map<String, Integer> counts = new HashMap<>();
        Set<String> ids = new HashSet<>();
        for (Document document : documents) {
            Objects.requireNonNull(document, "document");
            if (document.id() == null || document.text() == null) throw new NullPointerException("document fields");
            if (!ids.add(document.id())) throw new IllegalArgumentException("duplicate id: " + document.id());
            Matcher matcher = TOKEN.matcher(document.text().toLowerCase(Locale.ROOT));
            int hits = 0;
            while (matcher.find()) {
                if (matcher.group().equals(needle)) hits++;
            }
            if (hits > 0) counts.put(document.id(), hits);
        }
        List<String> ranked = new ArrayList<>(counts.keySet());
        ranked.sort((left, right) -> {
            int byCount = Integer.compare(counts.get(right), counts.get(left));
            return byCount != 0 ? byCount : left.compareTo(right);
        });
        return List.copyOf(ranked.subList(0, Math.min(limit, ranked.size())));
        /*</implement>*/
    }
}
""", "分词只认 [a-z0-9]+ 并统一小写，中文与标点作为分隔符不计入词频。排序为次数降序、同次数按 id 升序，保证结果稳定。实现每次重建计数，未预建倒排索引。"));
        linkedHashMap.put("java-adv-rate-limiter", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice {
    private final int limit;
    private final long windowMillis;
    private final LongSupplier clock;
    private final java.util.ArrayDeque<Long> accepted = new java.util.ArrayDeque<>();

    public Practice(int limit, long windowMillis, LongSupplier clock) {
        /*<implement>*/
        if (limit <= 0 || windowMillis <= 0) {
            throw new IllegalArgumentException("limit and windowMillis must be positive");
        }
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.clock = clock;
        /*</implement>*/
    }

    public boolean tryAcquire(long timestamp) {
        /*<implement>*/
        synchronized (accepted) {
            while (!accepted.isEmpty() && accepted.peekFirst() <= timestamp - windowMillis) {
                accepted.pollFirst();
            }
            if (accepted.size() >= limit) {
                return false;
            }
            accepted.addLast(timestamp);
            return true;
        }
        /*</implement>*/
    }

    public int available(long timestamp) {
        /*<implement>*/
        synchronized (accepted) {
            while (!accepted.isEmpty() && accepted.peekFirst() <= timestamp - windowMillis) {
                accepted.pollFirst();
            }
            return limit - accepted.size();
        }
        /*</implement>*/
    }

    public boolean tryAcquire() {
        /*<implement>*/
        return tryAcquire(clock.getAsLong());
        /*</implement>*/
    }
}
""", "滑动窗口直接保存每个通过请求的时间戳，窗口边界用 `<= timestamp - windowMillis` 判定（右开左闭），因此正好等于窗口长度的旧请求会被淘汰。所有读取和修改都在同一把锁内完成，保证并发上限。`available` 会顺带清理过期记录，使内存随窗口规模有界。注意：被拒绝的请求不进入队列，否则会误占配额。"));
        linkedHashMap.put("java-adv-lru-cache", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice<K, V> {
    private final int capacity;
    private final java.util.LinkedHashMap<K, V> map;

    public Practice(int capacity) {
        /*<implement>*/
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.map = new java.util.LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(java.util.Map.Entry<K, V> eldest) {
                return size() > Practice.this.capacity;
            }
        };
        /*</implement>*/
    }

    public synchronized Optional<V> get(K key) {
        /*<implement>*/
        return Optional.ofNullable(map.get(key));
        /*</implement>*/
    }

    public synchronized void put(K key, V value) {
        /*<implement>*/
        java.util.Objects.requireNonNull(key, "key");
        java.util.Objects.requireNonNull(value, "value");
        map.put(key, value);
        /*</implement>*/
    }

    public synchronized java.util.List<K> snapshotKeys() {
        /*<implement>*/
        return new java.util.ArrayList<>(map.keySet()).reversed();
        /*</implement>*/
    }

    public synchronized int size() {
        /*<implement>*/
        return map.size();
        /*</implement>*/
    }
}
""", "使用 `accessOrder=true` 的 LinkedHashMap：get/put 会把条目移动到链表尾部，最久未使用的是头部，`removeEldestEntry` 返回 true 时自动删除头部。所有 public 方法加 `synchronized` 保证复合操作原子。`snapshotKeys` 通过 `new ArrayList<>(keySet())` 复制后反转，使最近使用的 key 排在最前。注意 `get` 本身会改写访问顺序，所以也必须在锁内执行。"));
        linkedHashMap.put("java-adv-job-scheduler", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice {
    public record Task(String id, java.util.List<String> dependsOn) {
        /*<implement>*/
        public Task {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("task id required");
            }
            dependsOn = dependsOn == null ? java.util.List.of() : java.util.List.copyOf(dependsOn);
        }
        /*</implement>*/
    }

    private final java.util.List<String> order;

    public Practice(java.util.List<Task> tasks) {
        /*<implement>*/
        if (tasks == null) {
            throw new IllegalArgumentException("tasks is null");
        }
        java.util.Map<String, Integer> index = new java.util.LinkedHashMap<>();
        for (int i = 0; i < tasks.size(); i++) {
            String id = tasks.get(i).id();
            if (index.put(id, i) != null) {
                throw new IllegalArgumentException("duplicate task " + id);
            }
        }
        java.util.Map<String, java.util.List<String>> dependents = new java.util.LinkedHashMap<>();
        int[] indegree = new int[tasks.size()];
        for (Task task : tasks) {
            indegree[index.get(task.id())] = task.dependsOn().size();
            for (String dep : task.dependsOn()) {
                if (!index.containsKey(dep)) {
                    throw new IllegalArgumentException("unknown dependency " + dep);
                }
                dependents.computeIfAbsent(dep, k -> new java.util.ArrayList<>()).add(task.id());
            }
        }
        java.util.ArrayDeque<String> ready = new java.util.ArrayDeque<>();
        for (Task task : tasks) {
            if (indegree[index.get(task.id())] == 0) {
                ready.add(task.id());
            }
        }
        java.util.List<String> result = new java.util.ArrayList<>();
        while (!ready.isEmpty()) {
            String id = ready.poll();
            result.add(id);
            for (String next : dependents.getOrDefault(id, java.util.List.of())) {
                int k = index.get(next);
                if (--indegree[k] == 0) {
                    ready.add(next);
                }
            }
        }
        if (result.size() != tasks.size()) {
            throw new IllegalArgumentException("cycle detected");
        }
        this.order = java.util.List.copyOf(result);
        /*</implement>*/
    }

    public java.util.List<String> order() {
        /*<implement>*/
        return order;
        /*</implement>*/
    }
}
""", "Kahn 算法：先统计每个任务的入度（在本题里是依赖数量），把入度为 0 的任务按输入顺序放入队列；每出队一个任务就把它的后继入度减一，减到 0 时入队。因为队列先进先出且初始入队按输入顺序，同层任务保持输入顺序。最终结果数量小于任务数说明有环。构造时同时校验重复 id 与未知依赖，避免后续 NPE。"));
        linkedHashMap.put("java-adv-nested-parse", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice {
    private int pos;

    public Object parse(String text) {
        /*<implement>*/
        if (text == null) {
            throw new NullPointerException("text");
        }
        this.pos = 0;
        Object value = parseValue(text);
        skipWhitespace(text);
        if (pos != text.length()) {
            throw new IllegalArgumentException("Trailing content at " + pos);
        }
        return value;
        /*</implement>*/
    }

    private Object parseValue(String text) {
        /*<implement>*/
        skipWhitespace(text);
        if (pos >= text.length()) {
            throw new IllegalArgumentException("Unexpected end");
        }
        char c = text.charAt(pos);
        return switch (c) {
            case '{' -> parseObject(text);
            case '[' -> parseArray(text);
            case '"' -> parseString(text);
            case 't' -> literal(text, "true", Boolean.TRUE);
            case 'f' -> literal(text, "false", Boolean.FALSE);
            case 'n' -> literal(text, "null", null);
            default -> parseNumber(text);
        };
    }

    private java.util.List<Object> parseArray(String text) {
        pos++;
        java.util.List<Object> list = new java.util.ArrayList<>();
        skipWhitespace(text);
        if (peek(text) == ']') {
            pos++;
            return list;
        }
        while (true) {
            list.add(parseValue(text));
            skipWhitespace(text);
            char c = next(text);
            if (c == ']') {
                return list;
            }
            if (c != ',') {
                throw new IllegalArgumentException("Expected , or ] at " + pos);
            }
        }
    }

    private java.util.Map<String, Object> parseObject(String text) {
        pos++;
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        skipWhitespace(text);
        if (peek(text) == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace(text);
            if (peek(text) != '"') {
                throw new IllegalArgumentException("Expected key at " + pos);
            }
            String key = parseString(text);
            skipWhitespace(text);
            if (next(text) != ':') {
                throw new IllegalArgumentException("Expected : at " + pos);
            }
            map.put(key, parseValue(text));
            skipWhitespace(text);
            char c = next(text);
            if (c == '}') {
                return map;
            }
            if (c != ',') {
                throw new IllegalArgumentException("Expected , or } at " + pos);
        /*</implement>*/
            }
        }
    }

    private String parseString(String text) {
        /*<implement>*/
        pos++;
        StringBuilder sb = new StringBuilder();
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\\\') {
                if (pos >= text.length()) {
                    throw new IllegalArgumentException("Bad escape");
                }
                char esc = text.charAt(pos++);
                switch (esc) {
                    case '"' -> sb.append('"');
                    case '\\\\' -> sb.append('\\\\');
                    case '/' -> sb.append('/');
                    case 'n' -> sb.append('\\n');
                    case 't' -> sb.append('\\t');
                    default -> throw new IllegalArgumentException("Bad escape \\\\" + esc);
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated string");
        /*</implement>*/
    }

    private Object literal(String text, String word, Object value) {
        /*<implement>*/
        if (!text.startsWith(word, pos)) {
            throw new IllegalArgumentException("Bad literal at " + pos);
        }
        pos += word.length();
        return value;
        /*</implement>*/
    }

    private Number parseNumber(String text) {
        /*<implement>*/
        int start = pos;
        if (pos < text.length() && text.charAt(pos) == '-') {
            pos++;
        }
        while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
            pos++;
        }
        boolean decimal = false;
        if (pos < text.length() && text.charAt(pos) == '.') {
            decimal = true;
            pos++;
            while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                pos++;
            }
        }
        if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
            decimal = true;
            pos++;
            if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
                pos++;
            }
            while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                pos++;
            }
        }
        if (start == pos) {
            throw new IllegalArgumentException("Expected value at " + start);
        }
        String number = text.substring(start, pos);
        if (!decimal) {
            try {
                return Long.parseLong(number);
            } catch (NumberFormatException ignored) {
                // 超出 long 范围时退回 double
            }
        }
        try {
            return decimal ? Double.parseDouble(number) : Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad number " + number, e);
        }
        /*</implement>*/
    }

    private void skipWhitespace(String text) {
        /*<implement>*/
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
        /*</implement>*/
    }

    private char peek(String text) {
        /*<implement>*/
        return pos < text.length() ? text.charAt(pos) : '\\0';
        /*</implement>*/
    }

    private char next(String text) {
        /*<implement>*/
        if (pos >= text.length()) {
            throw new IllegalArgumentException("Unexpected end");
        }
        return text.charAt(pos++);
        /*</implement>*/
    }
}
""", "手写递归下降解析器：`parseValue` 根据首字符分派到数组、对象、字符串、字面量和数字；游标 `pos` 共享在实例字段中（也可作为参数传递以避免实例状态）。每解析完一个值后 `parse` 检查游标到达末尾，拒绝 `1 2` 之类的尾随内容。字符串转义只接受题面列出的字符。对象键用 LinkedHashMap 保留插入顺序。空数组/对象在 peek 到 `]`/`}` 时直接返回。"));
        linkedHashMap.put("java-adv-text-split", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice {
    public String[] splitFields(String line, char delimiter) {
        /*<implement>*/
            if (line == null) {
                throw new NullPointerException("line");
            }
            java.util.List<String> fields = new java.util.ArrayList<>();
            StringBuilder current = new StringBuilder();
            boolean inQuotes = false;
            boolean fieldStart = true;
            boolean quotedField = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                            current.append('"');
                            i++;
                        } else {
                            inQuotes = false;
                        }
                    } else {
                        current.append(c);
                    }
                } else if (c == '"' && fieldStart) {
                    inQuotes = true;
                    quotedField = true;
                    fieldStart = false;
                } else if (c == delimiter) {
                    fields.add(current.toString());
                    current.setLength(0);
                    fieldStart = true;
                    quotedField = false;
                } else {
                    fieldStart = false;
                    current.append(c);
                }
            }
            if (inQuotes) {
                throw new IllegalArgumentException("Unterminated quote");
            }
            fields.add(current.toString());
        return fields.toArray(new String[0]);
        /*</implement>*/
    }
}
""", "状态机只区分「引号内」和「引号外」两种状态，字段起始位置决定 `\"` 是开启引号还是普通字符。连续两个双引号只在引号内视为转义；结束引号后若还有字符，按普通字符拼接到当前字段（宽松处理）。最后必须在扫描结束后检查未闭合的引号并抛异常。"));
        linkedHashMap.put("java-adv-merge-intervals", new ExerciseMaterial("Practice.java", """
import java.util.*; import java.util.concurrent.*; import java.util.function.*; import java.math.*; import java.util.regex.*; import java.io.*; import java.nio.file.*;
public class Practice {
    public int[][] mergeIntervals(int[][] intervals) {
        /*<implement>*/
        if (intervals == null) {
            throw new IllegalArgumentException("intervals");
        }
        int[][] copy = new int[intervals.length][];
        for (int i = 0; i < intervals.length; i++) {
            int[] iv = intervals[i];
            if (iv == null || iv.length != 2 || iv[0] > iv[1]) {
                throw new IllegalArgumentException("bad interval");
            }
            copy[i] = new int[]{iv[0], iv[1]};
        }
        Arrays.sort(copy, (a, b) -> Integer.compare(a[0], b[0]));
        java.util.List<int[]> merged = new java.util.ArrayList<>();
        for (int[] iv : copy) {
            if (merged.isEmpty() || (long) iv[0] > (long) merged.get(merged.size() - 1)[1] + 1) {
                merged.add(iv);
            } else {
                int[] last = merged.get(merged.size() - 1);
                last[1] = Math.max(last[1], iv[1]);
            }
        }
        return merged.toArray(new int[0][]);
    }

    public int gapCount(int[][] merged) {
        int gaps = 0;
        for (int i = 1; i < merged.length; i++) {
            if ((long) merged[i][0] > (long) merged[i - 1][1] + 1) {
                gaps++;
            }
        }
        return gaps;
        /*</implement>*/
    }
}
""", "先复制输入（避免排序副作用），校验每个区间长度为 2 且左端点不大于右端点，再按起点排序。合并时因为闭区间且相邻算连续（`interval[0] <= last[1] + 1`），所以 [1,2] 与 [3,4] 合并为 [1,4]。注意 `last[1] + 1` 在极端值下可能溢出，生产代码应使用 long 比较。"));




        linkedHashMap.put("java-adv-thread-pool", new ExerciseMaterial("Practice.java", """
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class Practice implements AutoCloseable {
    private final BlockingQueue<Task<?>> queue = new LinkedBlockingQueue<>();
    private final List<Thread> threads = new ArrayList<>();
    private volatile boolean closed;

    private record Task<T>(Callable<T> callable, CompletableFuture<T> future) {}

    public Practice(int workers) {
        /*<implement>*/
        if (workers < 1) throw new IllegalArgumentException("workers 至少为 1");
        for (int i = 0; i < workers; i++) {
            Thread t = new Thread(this::work, "pool-" + i);
            threads.add(t);
            t.start();
        }
        /*</implement>*/
    }

    public <T> Future<T> submit(Callable<T> task) {
        /*<implement>*/
        Objects.requireNonNull(task, "task");
        if (closed) throw new IllegalStateException("pool closed");
        CompletableFuture<T> future = new CompletableFuture<>();
        queue.offer(new Task<>(task, future));
        return future;
        /*</implement>*/
    }

    private void work() {
        /*<implement>*/
        while (true) {
            Task<?> task;
            try {
                task = queue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            if (task == STOP) {
                if (closed) return;
                continue;
            }
            run(task);
        }
        /*</implement>*/
    }

    private static final Task<Void> STOP = new Task<>(null, null);

    private <T> void run(Task<T> task) {
        /*<implement>*/
        try {
            T value = task.callable().call();
            task.future().complete(value);
        } catch (Throwable error) {
            task.future().completeExceptionally(error);
        }
        /*</implement>*/
    }

    @Override
    public void close() {
        /*<implement>*/
        closed = true;
        for (int i = 0; i < threads.size(); i++) queue.offer(STOP);
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        /*</implement>*/
    }
}
""", "用 LinkedBlockingQueue 存任务，工作线程 take 直到收到停止标记；CompletableFuture 把结果或异常传给调用方；close 先拒绝新提交，再投递与工作线程数量相同的停止标记并 join。"));
        linkedHashMap.put("java-adv-barrier", new ExerciseMaterial("Practice.java", """
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class Practice {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition trip = lock.newCondition();
    private final int parties;
    private int arrived;
    private int generation;

    public Practice(int parties) {
        /*<implement>*/
        if (parties < 1) throw new IllegalArgumentException("parties 至少为 1");
        this.parties = parties;
        /*</implement>*/
    }

    public boolean await(long timeoutMillis) throws InterruptedException {
        /*<implement>*/
        if (timeoutMillis < 0) throw new IllegalArgumentException("timeout 不能为负");
        lock.lockInterruptibly();
        try {
            int gen = generation;
            arrived++;
            if (arrived == parties) {
                generation++;
                arrived = 0;
                trip.signalAll();
                return true;
            }
            long nanos = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
            while (generation == gen) {
                if (nanos <= 0L) {
                    if (generation == gen) {
                        arrived--;
                        return false;
                    }
                    return true;
                }
                nanos = trip.awaitNanos(nanos);
            }
            return true;
        } finally {
            lock.unlock();
        }
        /*</implement>*/
    }
}
""", "用代数 generation 区分轮次，等待循环里必须重新检查代数；超时线程在离开时把 arrived 减回去，不影响其他轮次；signalAll 唤醒同一轮次的全部等待者。"));
        linkedHashMap.put("java-chal-atomic-queue", new ExerciseMaterial("Practice.java", """
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class Practice {
    private static final class Node {
        Object value;
        volatile Node next;
        Node(Object value) { this.value = value; }
    }

    private final int capacity;
    private final AtomicReference<Node> head = new AtomicReference<>();
    private final AtomicReference<Node> tail = new AtomicReference<>();
    private final AtomicInteger size = new AtomicInteger();

    public Practice(int capacity) {
        /*<implement>*/
        if (capacity < 1) throw new IllegalArgumentException("capacity 至少为 1");
        this.capacity = capacity;
        /*</implement>*/
    }

    public boolean offer(Object value) {
        /*<implement>*/
        Objects.requireNonNull(value, "value");
        if (!tryIncrement()) return false;
        Node node = new Node(value);
        while (true) {
            Node last = tail.get();
            if (last == null) {
                if (head.compareAndSet(null, node)) {
                    tail.compareAndSet(null, node);
                    return true;
                }
                tail.compareAndSet(null, head.get());
                continue;
            }
            if (last.next == null) {
                if (LAST_NEXT.compareAndSet(last, null, node)) {
                    tail.compareAndSet(last, node);
                    return true;
                }
            } else {
                tail.compareAndSet(last, last.next);
            }
        }
        /*</implement>*/
    }

    private static final java.util.concurrent.atomic.AtomicReferenceFieldUpdater<Node, Node> LAST_NEXT =
        java.util.concurrent.atomic.AtomicReferenceFieldUpdater.newUpdater(Node.class, Node.class, "next");

    private boolean tryIncrement() {
        /*<implement>*/
        while (true) {
            int current = size.get();
            if (current >= capacity) return false;
            if (size.compareAndSet(current, current + 1)) return true;
        }
        /*</implement>*/
    }

    public Object poll() {
        /*<implement>*/
        while (true) {
            Node first = head.get();
            if (first == null) return null;
            if (head.compareAndSet(first, first.next)) {
                size.decrementAndGet();
                return first.value;
            }
        }
        /*</implement>*/
    }

    public int size() {
        /*<implement>*/
        return Math.max(0, size.get());
        /*</implement>*/
    }
}
""", "尾指针采用 CAS 推进；入队前先用 CAS 占容量名额，失败则立即返回 false，保证满队时不阻塞；出队通过 CAS 更新 head，空队返回 null。"));
        linkedHashMap.put("java-chal-rwlock", new ExerciseMaterial("Practice.java", """
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class Practice {
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock(true);
    private final java.util.Map<String, String> data = new java.util.HashMap<>();
    private final java.util.concurrent.atomic.AtomicLong version = new java.util.concurrent.atomic.AtomicLong();

    public void readLock() {
        /*<implement>*/
        lock.readLock().lock();
        /*</implement>*/
    }

    public void readUnlock() {
        /*<implement>*/
        lock.readLock().unlock();
        /*</implement>*/
    }

    public void writeLock() {
        /*<implement>*/
        lock.writeLock().lock();
        /*</implement>*/
    }

    public void writeUnlock() {
        /*<implement>*/
        lock.writeLock().unlock();
        /*</implement>*/
    }

    public Optional<String> get(String key) {
        /*<implement>*/
        readLock();
        try {
            return Optional.ofNullable(data.get(key));
        } finally {
            readUnlock();
        }
        /*</implement>*/
    }

    public long put(String key, String value) {
        /*<implement>*/
        writeLock();
        try {
            data.put(key, value);
            return version.incrementAndGet();
        } finally {
            writeUnlock();
        }
        /*</implement>*/
    }
}
""", "直接封装公平模式的 ReentrantReadWriteLock 实现读并发与写独占；版本号用 AtomicLong 递增；get/put 内部成对加解锁，避免锁泄漏。"));
        return Map.copyOf(linkedHashMap);
    }
}

