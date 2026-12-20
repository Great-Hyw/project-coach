package cn.projectcoach;

import java.util.ArrayList;
import java.util.List;

/** 进阶题库：同一技术栈内更难的独立题目，难度下拉切到「进阶」时可见。 */
public final class AdvancedExercises {
    private AdvancedExercises() {
    }

    private static void add(List<Curriculum.Entry> list, String id, String stack, String chapter, String point,
                            String title, String requirement, String acceptance, String clues) {
        String fileName = switch (stack) {
            case "Java", "Spring" -> stack.equals("Java") ? "Practice.java" : "IMPLEMENTATION.txt";
            case "C" -> "main.c";
            case "Vue" -> "Practice.vue";
            case "Python" -> "practice.py";
            default -> stack.equals("Go") ? "main.go" : "IMPLEMENTATION.txt";
        };
        String starter = switch (stack) {
            case "Java" -> "public final class Practice {\n    // TODO " + title + "：" + requirement + "\n    // 参考答案说明了接口契约；按 TASK.md 自行设计并补齐测试。\n}\n";
            case "C" -> "/* TODO " + title + " */\nint main(void) { return 0; }\n";
            case "Vue" -> "<script setup>\n// TODO " + title + "\n</script>\n<template><section>待实现</section></template>\n";
            case "Python" -> "\"\"\"" + title + "：按 TASK.md 实现并自测。\"\"\"\n\n\ndef main() -> None:\n    raise NotImplementedError(\"待实现\")\n\n\nif __name__ == \"__main__\":\n    main()\n";
            case "Go" -> "package main\n\n// TODO " + title + "\nfunc main() {\n}\n";
            default -> "// 在自己的 Spring 工程中实现：" + title + "\n// TODO 按 TASK.md 添加配置、业务实现和测试。\n";
        };
        List<String> items = new ArrayList<>(List.of(acceptance.split("；")));
        items.add("提供可重复运行的自动化测试，记录输入、断言和实际结果");
        list.add(new Curriculum.Entry(id, stack, chapter, point, fileName,
            new Exercises.Exercise(stack, point, title, requirement, items, List.of(clues.split("；")), starter), "进阶"));
    }

    public static List<Curriculum.Entry> entries() {
        List<Curriculum.Entry> list = new ArrayList<>();
        add(list, "java-adv-retry", "Java", "进阶专题", "异常与重试",
            "可重试调用器：只在可恢复失败上重试",
            "实现 retry(Action<T> action, int attempts, Duration baseDelay, Sleeper sleeper)。只重试 IOException，参数错误等不可恢复异常立即抛出；总尝试次数为 attempts，第 n 次重试前等待 baseDelay×2^(n-1)，每次等待都交给 sleeper 注入以便测试；最终失败要抛出最后一次异常，并把之前失败的异常挂到 suppressed；等待被中断时恢复中断标志并抛出 InterruptedException。",
            "失败两次后成功时共调用三次，等待依次为 baseDelay、2×baseDelay；IOException 连续失败时抛出最后一次并在 suppressed 里保留前面次数；IllegalArgumentException 只调用一次；attempts<1 抛 IllegalArgumentException",
            "IOException；suppressed；awaitNanos；interrupt");
        add(list, "java-adv-ttl-cache", "Java", "进阶专题", "泛型与时钟",
            "带过期与容量上限的本地缓存",
            "实现 Cache<K,V>(Clock clock, Duration ttl, int capacity)：put 写入并以注入时钟计算过期时刻，get 过期即删除并返回 null，容量超限按最近最少使用淘汰（get 也算访问）。读写必须线程安全；key/value 为 null、capacity<1、ttl 非正或 clock 为 null 时明确拒绝。",
            "时钟推进超过 ttl 后读取为 null 且 size 归零；容量 2 时访问过的键不被淘汰；多线程并发读写不抛异常且 size 不超过容量；null 键抛 NullPointerException",
            "Clock；LinkedHashMap；synchronized；Instant");
        add(list, "java-adv-queue", "Java", "进阶专题", "并发与阻塞队列",
            "有界阻塞队列与关闭语义",
            "实现 BoundedQueue<T>(int capacity)：offer 在队列满时最多等待给定超时，成功返回 true，超时或队列已关闭返回 false；poll 在空队列上等待，超时返回 null；close 必须唤醒所有等待者，之后 offer 返回 false，poll 取完剩余元素后返回 null。超时为负数或为 null、容量小于 1 时明确拒绝；等待被中断时抛出 InterruptedException 且不丢失元素。",
            "容量 1 时第二个 offer 超时返回 false；阻塞的 poll 被 offer 唤醒取得元素；close 后阻塞中的 poll 立即返回 null、offer 返回 false；非法超时抛 IllegalArgumentException",
            "ReentrantLock；Condition；awaitNanos；signalAll");
        add(list, "java-adv-index", "Java", "进阶专题", "集合与检索",
            "文档检索：词频排序与并列规则",
            "实现 Document(id, text) 与 top(List<Document> documents, String term, int limit)：按非字母数字分隔切词并统一小写，统计 term 在各文档中的出现次数，只返回次数大于 0 的文档；按次数降序、次数相同按 id 升序，取前 limit 个。term 前后空白忽略，limit<=0 返回空列表；documents 或 term 为 null 抛 NullPointerException，重复 id 抛 IllegalArgumentException。",
            "词频不同时按次数降序；次数相同时按 id 升序；没有命中的词返回空列表；limit 截断且 limit<=0 为空；重复文档 id 被拒绝",
            "Pattern；Matcher；HashMap；Comparator");
        add(list, "java-adv-thread-pool", "Java", "进阶专题", "并发与多线程",
            "固定大小线程池：执行、等待与关闭",
            "实现 ThreadPool(int workers)：workers<1 时抛 IllegalArgumentException。submit(Callable<T> task) 把任务排入队列并返回结果句柄，句柄带 get(timeoutMillis)（超时抛 TimeoutException）；工作线程按提交顺序取出任务执行，最多同时执行 workers 个任务；任务抛出的异常必须通过句柄传给调用方；close() 等待已提交任务完成后结束线程，并拒绝之后的新提交（抛 IllegalRejectedExecutionException 或 IllegalStateException）；等待线程被中断时恢复中断标志并抛出异常。",
            "任务结果与异常能通过句柄拿到；最多只有 workers 个任务同时运行；队列中的任务按 FIFO 执行；关闭后提交被拒绝；关闭前已提交的任务全部完成",
            "用 ArrayBlockingQueue 或 LinkedBlockingQueue 存任务；每个工作线程循环 take 直到收到停止标记；结果用 CompletableFuture 或 FutureTask 保存；close 先置停止标志再 join");
        add(list, "java-adv-barrier", "Java", "进阶专题", "并发与多线程",
            "倒计时栅栏：所有参与者到齐才继续",
            "实现 CountdownBarrier(int parties)：parties<1 抛 IllegalArgumentException。await(timeoutMillis) 阻塞直到正好 parties 个线程同时到达，此时所有线程一起放行并返回 true；等待超过 timeoutMillis 返回 false 且不参与放行，其他线程仍能按剩余人数完成等待或超时；达到 parties 次等待后栅栏可重复使用；等待被中断时抛出 InterruptedException 并恢复中断标志。",
            "N 个线程全部到达后才同时继续；少于 parties 个线程超时返回 false；一轮结束后栅栏可再次使用；超时线程不减少其他轮次计数",
            "用 ReentrantLock + Condition 或 Phaser；用代数 generation 区分轮次，避免旧线程误唤醒；等待循环里检查 generation 与已到达计数");
        return list;
    }
}
