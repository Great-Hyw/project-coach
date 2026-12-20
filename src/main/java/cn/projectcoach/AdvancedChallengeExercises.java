package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.ArrayList;
import java.util.List;

public final class AdvancedChallengeExercises {
    private AdvancedChallengeExercises() {
    }

    private static void add(List<Curriculum.Entry> list, String id, String stack, String chapter, String point, String title,
            String requirement, String acceptance, String clues, String level) {
        ExerciseMaterial material = ExerciseMaterial.all().get(id);
        if (material == null) {
            throw new IllegalStateException("Missing authored material: " + id);
        }
        String fileName = switch (stack) {
            case "Java" -> ExerciseNames.javaClass(id) + ".java";
            case "C" -> "main.c";
            case "Vue" -> "Practice.vue";
            case "Python" -> "practice.py";
            case "Go" -> "main.go";
            case "Spring" -> "Practice.java";
            default -> throw new IllegalArgumentException("Unknown stack: " + stack);
        };
        String starter = switch (stack) {
            case "Java" -> "public final class Practice {\n    // TODO " + title + "\n    // 按 TASK.md 设计方法签名，实现业务行为并增加测试。\n}\n";
            case "C" -> "/* TODO " + point + " */\nint main(void) { return 0; }\n";
            case "Vue" -> "<script setup>\n// TODO " + point + "\n</script>\n<template><section>待实现</section></template>\n";
            case "Python" -> "# TODO " + point + "\n";
            case "Go" -> "package main\n\n// TODO " + point + "\nfunc main() {\n}\n";
            default -> "// 在现有 Spring 项目中实现：" + point + "\n// TODO 按 TASK.md 添加配置、业务实现和测试。\n";
        };
        List<String> items = new ArrayList<String>(List.of(acceptance.split("；")));
        items.add("提供可重复运行的自动化测试，记录输入、断言和实际结果");
        List<String> hints = new ArrayList<String>(List.of(clues.split("；")));
        list.add(new Curriculum.Entry(id, stack, chapter, point, fileName,
            new Exercises.Exercise(stack, point, title, requirement, items, hints, starter), level));
    }

    public static List<Curriculum.Entry> entries() {
        List<Curriculum.Entry> list = new ArrayList<>();
        add(list, "java-adv-rate-limiter", "Java", "进阶专题", "并发与限流", "滑动窗口限流器",
            "实现一个线程安全的滑动窗口限流器 RateLimiter：构造函数接收 limit（窗口内允许的最大请求数，必须大于 0）与 windowMillis（窗口长度毫秒，必须大于 0），时间由构造时传入的 LongSupplier 提供（便于测试）。调用 tryAcquire(timestamp) 时，若 [timestamp - windowMillis, timestamp) 内已通过的请求数小于 limit，则记录本次请求并返回 true；否则返回 false。窗口内多个请求共享同一个计时器，窗口外的记录必须被淘汰，不得无限增长。",
            "窗口满后拒绝请求且不记录被拒绝的请求；时间推进超过窗口长度后重新允许请求；并发调用下通过请求数不超过 limit；拒绝与允许的判定使用调用方传入的时间戳而不是系统时钟",
            "使用双端队列保存通过请求的时间戳；先清理 timestamp - windowMillis 之前（含边界）的记录；考虑用 synchronized 或 ReentrantLock 保护队列", "进阶");
        add(list, "java-adv-text-split", "Java", "进阶专题", "文本与边界", "带引号与转义的字段拆分器",
            "实现 splitFields(String line, char delimiter)：按分隔符拆分字段，但双引号包裹的内容中的分隔符不拆分；连续两个双引号在引号内表示一个字面双引号；字段两端若有双引号则去掉外层引号。若引号不配对，抛 IllegalArgumentException。空行返回包含一个空字符串的数组；null 输入抛 NullPointerException。",
            "引号内的分隔符不被拆分；连续双引号还原为单个双引号字符；引号不配对时抛出 IllegalArgumentException；保留空字段且末尾空字段不丢失",
            "逐字符扫描并维护 inQuotes 状态；遇到引号时判断下一个字符是否也是引号；扫描结束时 inQuotes 仍为 true 表示引号不配对", "进阶");
        add(list, "java-adv-merge-intervals", "Java", "进阶专题", "排序与区间", "区间合并与缺口统计",
            "实现 mergeIntervals(int[][] intervals)：把重叠或首尾相接的闭区间合并，返回按起点升序且互不重叠的区间数组；输入为 null 时抛 IllegalArgumentException；每个区间长度必须为 2 且 start <= end，否则抛 IllegalArgumentException。另实现 gapCount(int[][] merged)：合并后相邻区间之间长度至少为 1 的空隙数量。",
            "重叠区间合并为一个；首尾相接的区间也会合并；乱序输入先排序再合并；非法区间或 null 抛 IllegalArgumentException",
            "按起点排序后一次遍历维护当前区间；合并条件为下一个起点 <= 当前终点 + 1；返回新数组，不要修改输入", "进阶");
        add(list, "java-adv-lru-cache", "Java", "挑战专题", "数据结构与并发", "并发安全的 LRU 缓存",
            "实现线程安全的 LRU 缓存，容量必须大于 0。get(key) 命中时返回 Optional，并把该项标记为最近使用；未命中返回 Optional.empty()。put(key, value) 插入或更新，若超过容量则淘汰最久未使用的项；key 或 value 为 null 时抛 NullPointerException。另提供 snapshotKeys() 返回从最近使用到最久未使用的 key 列表副本。",
            "超过容量时淘汰最久未使用的项；get 命中会刷新最近使用顺序；并发 put/get 后容量不超限且结果一致；update 已存在的 key 不增加容量",
            "LinkedHashMap 访问顺序模式实现最简单，或自建 HashMap + 双向链表；所有操作加锁保证原子性；snapshotKeys 返回副本避免外部修改", "挑战");
        add(list, "java-adv-job-scheduler", "Java", "挑战专题", "优先级与调度", "依赖感知的任务调度器",
            "实现一个任务调度器：任务用 Task(id, dependsOn) 表示，id 非空且唯一，dependsOn 是前置任务 id 列表。调度器构造时接收全部任务，必须检测重复 id、未知依赖以及循环依赖，三者都抛 IllegalArgumentException。order() 返回一个满足所有依赖先后顺序的任务 id 列表（同层之间保持输入顺序）；有环时构造即失败。",
            "依赖任务先于被依赖任务执行；同层任务保持输入顺序；重复 id、未知依赖和循环依赖在构造时被拒绝；空任务列表返回空顺序",
            "使用 Kahn 算法 + 入度数组；用队列保存入度为 0 的任务并按输入顺序入队；若最终输出数量少于任务数量则存在环", "挑战");
        add(list, "java-adv-nested-parse", "Java", "挑战专题", "递归解析", "嵌套 JSON 风格文本求值器",
            "实现 Object parse(String text)：解析由数字、字符串、布尔、null、数组(用方括号)和对象(用花括号、键必须用双引号)组成的文本表达式。数字用 Long 或 Double（有小数点或指数时返回 Double），字符串支持 \\\\ \\\" \\/ \\n \\t 转义；空白字符可忽略。语法错误、未闭合括号、非法转义或尾随内容时抛 IllegalArgumentException；null 输入抛 NullPointerException。",
            "正确解析数组与对象的嵌套结构；字符串转义按规则还原；空白可被忽略；语法错误与尾随内容抛 IllegalArgumentException",
            "递归下降解析：parseValue 根据首字符分派；维护一个位置游标；解析结束后必须到达文本末尾", "挑战");
        add(list, "python-adv-parser", "Python", "进阶专题", "解析与状态机", "CSV 引号字段解析器",
            "实现 parse_csv(line)：按逗号拆分字段，双引号包裹的字段中逗号和换行不拆分，连续两个双引号表示一个字面双引号；引号不闭合时抛 ValueError；line 为 None 时抛 TypeError。空字符串返回 ['']。",
            "引号内的逗号不会被拆分；连续双引号还原为单个双引号；引号不闭合抛 ValueError；None 抛 TypeError",
            "逐字符扫描并维护 in_quotes 状态；用 list 收集输出字符；结束时检查状态", "进阶");
        add(list, "python-adv-stat", "Python", "进阶专题", "统计与聚合", "订单金额分级统计",
            "实现 summary(rows)：rows 是 (category, amount) 二元组列表，amount 是十进制字符串。返回 dict：每个 category 对应 {'count': 订单数, 'total': Decimal 合计, 'max': 最大单笔}；amount 非法抛 ValueError，负金额抛 ValueError，category 为空字符串抛 ValueError。使用 Decimal 计算。",
            "相同分类合并统计；金额使用 Decimal 精确相加；非法金额或负金额抛 ValueError；空输入返回空字典",
            "用 dict.setdefault 初始化分类；Decimal 构造放在 try/except 中并 raise ... from；amount 比较用 Decimal", "进阶");
        add(list, "python-chal-interval", "Python", "挑战专题", "区间合并与缺口", "区间合并器",
            "实现 merge(intervals)：合并重叠或首尾相接（闭区间）的整数区间，返回按起点排序、互不重叠的列表；输入不是二元组或 start > end 时抛 ValueError。另实现 coverage(merged) 返回新区间覆盖的总长度。",
            "重叠与相邻区间都合并；乱序输入先排序；非法区间抛 ValueError；coverage 计算总覆盖长度",
            "sorted 配合 tuple 解析；维护 last_start/last_end；相邻判定 end + 1 >= start", "挑战");
        add(list, "python-chal-graph", "Python", "挑战专题", "图与依赖", "依赖环检测与拓扑排序",
            "实现 topo_order(graph)：graph 是 dict，key 为节点，value 为依赖节点列表（每个依赖必须先于 key）。返回满足依赖的节点顺序列表，同层节点按 dict 中 key 的插入顺序；未知依赖或存在循环时抛 ValueError。",
            "依赖先于被依赖节点；同层节点保持插入顺序；未知依赖与循环抛 ValueError；空图返回空列表",
            "Kahn 算法：先算入度，再用 list 作为队列；用 dict 维护依赖者的后继集合；比较输出长度与节点数判断环", "挑战");
        add(list, "python-chal-nested", "Python", "挑战专题", "递归与容器", "嵌套字典路径访问与扁平化",
            "实现 flatten(data, prefix='')：把嵌套 dict 扁平化为 {路径: 值}，路径用点号连接，叶子值为值本身；空 dict 不产生条目。实现 get_path(data, path, default=None)：按点号路径取值，缺失返回 default。path 为空字符串时视作根路径。",
            "多层嵌套按点号展开；空 dict 不产生条目；缺失路径返回 default；路径中间值不是 dict 时也返回 default",
            "递归处理 dict 与 list；用栈或递归收集键；get_path 用 split('.') 逐层下钻", "挑战");
        add(list, "python-chal-token", "Python", "挑战专题", "限流与时间", "令牌桶限流器",
            "实现 TokenBucket：构造参数 capacity（整数，>0）、refill_rate（每秒补充的令牌数，>0）、time_func（返回当前秒数的可调用对象，默认 time.monotonic）。try_acquire(tokens=1) 在当前令牌足够时扣减并返回 True，否则 False；tokens 必须为正整数，否则抛 ValueError。令牌数不超过容量。",
            "令牌按经过时间补充且不超过容量；令牌不足时拒绝且不扣减；构造参数非法抛 ValueError",
            "记录 last_refill 时间与 current_tokens；每次调用先按 (now - last_refill) * refill_rate 补充；用 min 限制上限", "挑战");
        add(list, "go-adv-parse", "Go", "进阶专题", "字符串与错误", "版本号比较",
            "实现 CompareVersion(a, b string) (int, error)：把 x.y.z 形式的版本号按数字段比较，缺省段视为 0，返回 -1/0/1；负数、非数字、空段或段数超过 3 时返回 error。空字符串视为错误；不允许前导零。",
            "1.2 与 1.2.0 相等；各数字段按数值比较；非法输入返回 error",
            "strings.Split 后用 strconv.Atoi；用 slice 填充缺省段；检查每段非空且不含符号", "进阶");
        add(list, "go-adv-queue", "Go", "进阶专题", "并发与 channel", "有界任务队列与关闭语义",
            "实现队列 Queue：NewQueue(capacity int) (*Queue, error)（capacity<=0 返回 error），Enqueue(v int) error 在满时阻塞直到有空位或被关闭，Close() 后 Enqueue 返回 errors.New(\"closed\")；Drain() []int 返回已入队且尚未取出的元素（按 FIFO）。所有方法可并发调用且不丢元素。",
            "Enqueue 阻塞并能被另一个 goroutine 取走（通过 Drain）唤醒；Close 后 Enqueue 返回 closed 错误；Drain 顺序为 FIFO 且不重复",
            "用 mutex 和 cond 或带缓冲 channel；Close 时关闭 channel 或 broadcast 唤醒等待者；Drain 复制队列内容", "进阶");
        add(list, "go-chal-matrix", "Go", "挑战专题", "图与矩阵", "旋转矩阵与螺旋遍历",
            "实现 Rotate(matrix [][]int) [][]int：将 N×N 矩阵顺时针旋转 90 度并返回新矩阵，不修改输入；输入不是方阵或为 nil 时返回 nil。实现 Spiral(matrix [][]int) []int：按顺时针螺旋顺序返回元素，非矩形矩阵返回 nil。实现 Spiral(matrix [][]int) []int：按顺时针螺旋顺序返回元素，非矩形矩阵返回 nil。",
            "3×3 矩阵旋转结果正确且原矩阵不变；螺旋顺序正确；非方阵或 nil 返回 nil；空矩阵行为明确",
            "Rotate：result[i][j] = matrix[n-1-j][i]；Spiral 用四边界 top/bottom/left/right 收缩", "挑战");
        add(list, "go-chal-merge", "Go", "挑战专题", "排序与贪心", "合并区间与缺口",
            "实现 MergeIntervals(intervals [][2]int) [][2]int：合并重叠或相邻（闭区间）的区间，返回按起点升序的结果；end<start 时返回 nil。实现 TotalCoverage(merged [][2]int) int 计算覆盖长度总和。不得修改输入切片。",
            "相邻区间合并；乱序输入先排序；不修改输入；非法区间返回 nil；空输入返回空切片",
            "复制输入到新切片后 sort.Slice；用 last[1]+1 >= start 判断相邻；覆盖长度为 end-start+1", "挑战");
        add(list, "go-chal-ring", "Go", "挑战专题", "环形缓冲与泛型", "泛型环形缓冲区",
            "实现泛型 Ring[T any]：NewRing[T any](capacity int) (*Ring[T], error)（capacity<=0 返回 error）；Push(v T) error 满时返回错误；Pop() (T, bool) 空时返回零值与 false；Len() int；Clear()。底层用固定长度切片与读写指针实现，不通过删除头部元素模拟。",
            "先进先出顺序正确；满时 Push 返回错误；空时 Pop 返回零值与 false；环形复用时元素不串位",
            "维护 head、size 与 [capacity]T；写入位置 (head+size)%cap；Pop 后 head 前移", "挑战");
        add(list, "go-chal-lru", "Go", "挑战专题", "并发与数据结构", "并发安全 LRU 缓存",
            "实现 LRU[K comparable, V any]：NewLRU[K, V](capacity int) (*LRU[K, V], error)（capacity<=0 返回 error）。Get(key) (V, bool) 命中时刷新为最近使用；Put(key, value) 更新或插入并在超容量时淘汰最久未使用的键；Len() int。必须并发安全。",
            "容量满后 Put 淘汰最久未使用项；Get 刷新顺序；并发 Put/Get 后长度不超过容量；更新已有 key 不增加长度",
            "用 map + container/list 实现；所有公开方法加 sync.Mutex；Get 时将元素移动到队首", "挑战");
        add(list, "c-adv-reverse", "C", "进阶专题", "数组与指针", "数组原地反转与旋转",
            "实现 void reverse_words(char *s) 与 int rotate_left(int *a, int n, int k)：前者原地反转字符串的单词顺序（单词以单个空格分隔，首尾空白先去除），后者把长度为 n 的数组左旋 k 位（k 可大于 n，n<=0 或 a==NULL 返回 -1，成功返回 0）。不要额外分配堆内存。",
            "单词顺序反转且单词内容不变；左旋 k 位结果正确且 k 超过 n 时取模；NULL 与 n<=0 返回 -1",
            "整体反转后逐个单词再反转；左旋可三次逆序实现；注意跳过空格", "进阶");
        add(list, "c-adv-hash", "C", "进阶专题", "哈希与字符串", "开放寻址哈希表",
            "实现字符串到整数的开放寻址哈希表：hm_init 初始化（容量向上取到 2 的幂），hm_put 插入或更新值（成功返回 0），hm_get 命中返回 1 并写出值、未命中返回 0，hm_remove 删除命中返回 1、未命中返回 0，hm_free 释放内存。删除必须写入墓碑以保持探测链；重复 put 更新值且不增加元素数；负载过高时重新哈希。",
            "插入后 get 能取回；重复 key 更新值且不增加元素数；删除后 get 返回 0 且不破坏后续探测；不存在时 remove 返回 0",
            "size 为 2 的幂，用 FNV 哈希与 size-1 取模；state 区分空(0)/已用(1)/墓碑(2)；删除只标记墓碑并释放 key", "进阶");
        add(list, "c-chal-expr", "C", "挑战专题", "解析与栈", "中缀表达式求值器",
            "实现 double eval_expr(const char *expr, int *ok)：支持加减乘除、圆括号和整数（可带空格），结果以 double 返回且 ok 置 1；表达式非法（残缺、括号不配对、除零、非法字符、NULL）时 ok 置 0 并返回 0.0。",
            "运算符优先级与括号正确；负数一元减号正确；非法表达式 ok 为 0；除零返回错误",
            "两个栈分别存数值与操作符：遇运算符时弹出优先级不小于当前的运算符；遇到右括号时弹出到左括号；结束后统一弹栈", "挑战");
        add(list, "c-chal-bitset", "C", "挑战专题", "位操作与内存", "位图集合与交集计数",
            "实现 BitSet：bs_init 初始化 nbits 位（<=0 时仍可安全释放），bs_set/bs_reset 设置或清除第 i 位（越界忽略），bs_get 返回 0/1（越界返回 0），bs_popcount 返回置位总数，bs_and_count 返回两个位图的交集置位总数，bs_free 释放内存。",
            "跨 64 位边界设置与读取正确；越界访问安全；popcount 与交集计数正确；空位图可安全释放；链式哈希 put/get/remove/free 正确",
            "用 unsigned long 数组按 i/64 与 i%64 定位；统计时用 word &= word-1 逐位清除；初始化保证 words 至少为 1 避免空指针", "挑战");
        add(list, "python-adv-thread-safe-counter", "Python", "进阶专题", "并发与线程", "线程安全的带分片计数器",
            "实现 ShardedCounter(parts=4)：parts<1 或 parts>64 抛 ValueError。add(n=1) 线程安全地累加，允许并发调用；value() 返回当前总和（内部对每个分片分别加锁，不使用单一全局锁）；snapshot() 返回 (min_part, max_part, total)。另实现 AtomicBool 开关 with_switch(initial=False)：set(True/False) 线程安全，wait_for(expected, timeout) 在超时时间内等到值变为 expected 返回 True，超时返回 False。",
            "多线程并发 add 后 value 精确等于总次数；parts 越界抛 ValueError；值变化后 wait_for 立即返回 True，未变化时在超时后返回 False；snapshot 返回各分片的最小/最大/总和",
            "用 threading.Lock 数组保护每个分片，按线程 id 或轮询选分片；用 threading.Condition 实现 wait_for；add 时只锁自己的分片", "进阶");
        add(list, "go-adv-workers", "Go", "进阶专题", "并发与 goroutine", "固定并发度的工作池",
            "实现 Run(values []int, workers int, work func(int) (int, error)) ([]int, error)：workers<1 或 work==nil 时返回 error；用不超过 workers 个 goroutine 并发处理全部输入，结果必须与输入顺序一一对应；任何一个任务返回错误时尽快取消其余任务并返回该错误；values 为空时返回空切片且不启动 goroutine。",
            "结果顺序与输入顺序一致；并发度不超过 workers（可用原子计数观测）；某任务报错后返回 error 且不泄漏 goroutine；空输入返回空切片",
            "用带缓冲 channel 分发任务或用 semaphore 限制并发；结果写入带下标的结构再排序；用 context 或 done channel 通知取消；WaitGroup 等待全部 goroutine", "进阶");
        add(list, "c-adv-thread-counter", "C", "进阶专题", "并发与线程", "分片线程安全计数器",
            "实现 ThreadCounter：tc_init(&c, shards) 初始化（shards<=0 或 >64 返回 -1），tc_add(&c, id, n) 线程安全累加（id 可正可负），tc_value(&c) 返回总和，tc_destroy(&c) 释放资源。需要支持多个 pthread 并发调用 tc_add，不得使用单一全局锁保护所有分片。",
            "tc_init/tc_add/tc_value/tc_destroy 基本语义正确；shards 越界返回 -1；多个 pthread 并发累加后总和精确；tc_destroy 可安全重复调用",
            "每个分片一个 pthread_mutex_t，按 (id%shards+shards)%shards 选择分片；tc_value 逐分片加锁累加；tc_destroy 销毁全部互斥锁", "进阶");
        add(list, "c-chal-thread-queue", "C", "挑战专题", "并发与线程", "线程安全有界阻塞队列",
            "实现 ThreadQueue（环形缓冲 + pthread_mutex + pthread_cond）：tq_init(&q, capacity) capacity<=0 返回 -1；tq_push(&q, value) 入队成功返回 0，队长已满返回 1 且不阻塞，队列已关闭返回 -1；tq_pop(&q, &out) 出队成功返回 0，队列为空时阻塞等待直到有元素或队列关闭，队列关闭且为空时返回 1；tq_close 关闭队列并唤醒所有等待中的线程，关闭不清空已有元素；tq_destroy 释放资源，可安全重复调用。允许多个消费者并发 tq_pop。",
            "容量满时 push 立即返回 1；空队列 pop 阻塞，push 后立即唤醒；close 后阻塞的 pop 返回 1；close 后 push 返回 -1；剩余元素仍可被 pop 取出；16 个线程并发 push/pop 不丢元素、不重复、不死锁",
            "用环形数组保存元素（head/count），push/pop 全程持锁；pop 在 count==0 && !closed 时 pthread_cond_wait；push 后 signal 一个消费者，close 用 broadcast；所有等待都要放在 while 循环里防虚假唤醒", "挑战");
        add(list, "vue-adv-debounce", "Vue", "进阶专题", "组合函数与副作用", "可取消的防抖搜索框",
            "实现组件 <Practice :search=\"fn\" :delay=\"ms\">：输入框内容变化后在 delay 毫秒（默认 300）无新输入时才调用 search(keyword)，返回最新内容；空输入不调用 search 且取消待执行的调用；快速连续输入只调用最后一次；组件卸载时清理定时器。展示 loading、error 与结果列表，search 抛错时显示错误并清空结果。",
            "连续输入只在停止后调用一次 search；空关键字不触发搜索；search 失败显示错误；组件卸载后不再触发 pending 回调",
            "用 setTimeout/clearTimeout 管理定时器；在 onUnmounted 中清理；用序号或 AbortController 忽略旧响应；error 与 results 在同一处重置", "进阶");
        add(list, "vue-adv-pagination", "Vue", "进阶专题", "状态与异步", "分页列表与请求竞态",
            "实现组件 <Practice :load=\"fn\">：load(page) 返回 { items, total } 或 Promise；组件展示当前页 items、总数与页码，提供上一页/下一页按钮；翻页时按钮禁用，快速翻页时较晚到达的旧响应不得覆盖新页数据；失败时显示错误并保留页码。load 抛错或返回非法数据时显示错误。",
            "翻页后展示对应页数据；旧请求晚到时不覆盖当前页；第一页和最后一页按钮禁用；加载失败显示错误",
            "用请求序号或 AbortController 丢弃过期响应；页码与总页数由 total 和 pageSize 计算；loading 状态在 finally 中复位", "进阶");
        add(list, "vue-chal-undo", "Vue", "挑战专题", "状态建模与列表", "可撤销编辑的待办列表",
            "实现组件 <Practice :initial=\"items\">：展示待办列表，支持新增、删除与切换完成状态；每次修改把操作压入历史，提供撤销（undo）与重做（redo）按钮，redo 栈在有新操作时清空；撤销/重做按钮在不可用时禁用；展示当前栈深度。初始 props 变化时重置历史。",
            "新增、删除、切换后撤销恢复到之前状态；撤销后可重做；新操作清空重做栈；不可用时按钮禁用；初始列表变化后历史清空",
            "用 past/future 两个数组保存不可变快照；用 structuredClone 或深拷贝防止共享引用；每次变更前 push 当前快照", "挑战");
        add(list, "vue-chal-form", "Vue", "挑战专题", "表单与校验", "可恢复草稿的多步表单",
            "实现组件 <Practice :save=\"fn\" :storage=\"storage\">：两步表单（第一步姓名必填、第二步邮箱格式校验），下一步只在当前步合法时可用；提交调用 save({name, email})，成功后显示成功并清空草稿，失败显示错误且保留草稿；每次输入把草稿写入 storage.setItem('draft', JSON)；挂载时从 storage 恢复草稿。storage 可能抛错，需要容错。",
            "姓名/邮箱校验控制步骤切换；保存成功清空草稿与存储；保存失败保留输入并显示错误；存储读写异常不导致组件崩溃；挂载恢复草稿",
            "步骤状态 step 为 0/1；校验结果用 computed；所有 storage 访问放 try/catch；save 防重复提交", "挑战");
        add(list, "spring-adv-ioc", "Spring", "进阶专题", "IoC 与条件装配", "按配置启用的通知服务",
            "实现 @Configuration 类 Practice：按配置项 notice.channel 注册对应通知渠道 Bean（email 或 sms，默认 email，未知值导致启动失败），并按 notice.retries 配置（默认 1，<=0 时启动失败）在 NoticeService 中重试发送。NoticeService.notify(String message) 返回 \"渠道:消息\"，NoticeService.retry(String message, String targetChannel) 仅当目标渠道与配置一致时发送成功，否则抛 IllegalStateException。使用 ApplicationContextRunner 测试各条件分支。",
            "配置 email 时返回 email:hi；sms 配置下返回 sms:hi；未知渠道与非法重试次数启动失败；配置缺失时使用默认值；空消息抛 IllegalArgumentException；渠道不匹配抛 IllegalStateException",
            "用 @Bean 方法配合 @ConditionalOnProperty 或 Environment 读取；构造器注入配置值；用 ApplicationContextRunner 验证启动失败", "进阶");
        add(list, "spring-adv-web", "Spring", "进阶专题", "Web 校验与异常", "带校验的事务订单接口",
            "实现 @RestController Practice：POST /practice/orders 接收 {customer, amount}，customer 不能为空白，amount 必须为正整数；合法时调用注入的 OrderRepository.save 并返回 201 与 {id, customer, amount}，非法时返回 400 与字段错误 JSON（含 customer 或 amount 键）。所有异常由 @RestControllerAdvice 统一返回一致的错误结构。",
            "合法请求返回 201 与订单 JSON；空白 customer 返回 400 且响应体包含 customer 键；非正 amount 返回 400 且包含 amount 键；仓储抛异常时返回 500 错误结构",
            "使用 @Validated/Jakarta 校验注解配合 MethodArgumentNotValidException 处理；用 MockMvc standaloneSetup 注入 mock 仓储；异常处理器返回 Map<String,String>", "进阶");
        add(list, "spring-chal-jdbc", "Spring", "挑战专题", "事务与并发", "高并发库存扣减与重试",
            "实现 Practice 服务：扣减库存接口 decorate(String orderKey, long productId, int quantity) 使用注入的 JdbcTemplate 在单事务中完成「检查库存并扣减 + 记录幂等键 + 写入流水」。同一 orderKey 重复调用必须幂等（返回首次结果，不重复扣减）；库存不足抛 IllegalStateException 并回滚；并发下不得超卖；遇到乐观锁冲突或死锁造成的 SQL 异常需要重试（最多 3 次）并保证重试不产生重复流水。",
            "并发扣减不超卖且最终库存正确；重复 orderKey 幂等返回首次结果；库存不足抛 IllegalStateException 且流水与库存都不变；SQL 异常重试后成功且无重复记录",
            "唯一约束 (order_key) 防重复；UPDATE ... WHERE stock >= ? 做原子扣减并检查影响行数；@Transactional + TransactionTemplate；重试逻辑放在事务外", "挑战");
        add(list, "spring-chal-security", "Spring", "挑战专题", "安全与缓存", "带权限与缓存的接口",
            "实现受保护接口：GET /practice/items/{id} 公开读取（命中缓存时不得调用 repository.findById），DELETE /practice/items/{id} 需要认证且角色 ADMIN 才能删除；未认证返回 401，权限不足（例如普通用户）返回 403；结果按 id 缓存在注入的 SimpleCache 中，删除时必须清除对应缓存，删除后读取返回 404。使用 MockMvc 与 Mockito 验证调用次数。",
            "未认证 DELETE 返回 401；普通认证用户 DELETE 返回 403；未认证 GET 可读且相同 id 二次读取只调用 repository 一次；删除后缓存被清除",
            "控制器接收 java.security.Principal；缓存用 ConcurrentHashMap；未认证/权限不足分别返回 401/403；删除时先删仓储再清缓存", "挑战");
        add(list, "java-chal-atomic-queue", "Java", "挑战专题", "并发与数据结构", "无锁有界队列：CAS 与内存序",
            "实现 LockFreeQueue<E>(int capacity)：capacity<1 抛 IllegalArgumentException。offer(E value) 使用无锁方式（禁止 synchronized / ReentrantLock / 阻塞队列）尝试入队，成功返回 true，满时立即返回 false；poll() 无锁取出队首，空时返回 null；size() 返回当前元素个数的近似或精确值（并发下允许延迟但不得为负）；所有方法并发安全，20 个生产者与 20 个消费者并发时不得丢元素、不得重复元素、不得死循环。",
            "多线程并发入队/出队后统计总数一致且无重复；满队时 offer 立即返回 false 且不阻塞；空队 poll 返回 null；源码中不得出现 synchronized、ReentrantLock、ArrayBlockingQueue 等锁或阻塞结构",
            "用 AtomicReference 的 CAS 循环维护 head/tail 指针；用 AtomicInteger 做环形槽位定位与容量计数；处理 ABA 时可引入版本号或采用 Vyukov 算法；失败时重读指针而不是重试固定次数", "挑战");
        add(list, "java-chal-rwlock", "Java", "挑战专题", "并发与数据结构", "读写锁：读并发与写独占",
            "实现 RWLock：readLock()/readUnlock() 允许多个读者同时持有，writeLock()/writeUnlock() 与其他读者和写者互斥，写者优先（有写者等待时新读者需等待）。同时实现带版本的 KV 缓存 VersionedCache<K,V>：get 返回 Optional；put 返回递增版本号；支持 read 期间并发读、write 期间阻塞其他读写，并且读锁可重入、写锁不可重入但重复加读锁计数正确。",
            "多个线程同时 read 可并行进入；write 期间其他线程不能进入读或写；有等待写者时新读者排队；版本号单调递增；readUnlock 与 readLock 配对后状态归零",
            "用 synchronized 维护 readers/waitingWriters/writer 计数，或直接封装 ReentrantReadWriteLock；写者优先需在 readLock 中等待 waitingWriters==0；版本号用 AtomicLong", "挑战");
        return List.copyOf(list);
    }
}
