/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GoMaterials {
    private GoMaterials() {
    }

    private static void add(Map<String, ExerciseMaterial> map, String string, String string2, String string3) {
        map.put("go-" + string, new ExerciseMaterial("main.go", string2, string3));
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        GoMaterials.add(linkedHashMap, "types", "package main\nimport (\"fmt\"; \"strconv\"; \"math\")\nfunc Total(quantity, unit string) (int64, error) {/*<implement>*/\n    q, err := strconv.ParseInt(quantity, 10, 64)\n    if err != nil { return 0, fmt.Errorf(\"quantity: %w\", err) }\n    p, err := strconv.ParseInt(unit, 10, 64)\n    if err != nil { return 0, fmt.Errorf(\"unit: %w\", err) }\n    if q <= 0 || p < 0 { return 0, fmt.Errorf(\"invalid quantity or price\") }\n    if p != 0 && q > math.MaxInt64/p { return 0, fmt.Errorf(\"overflow\") }\n    return q*p, nil\n/*</implement>*/}\nfunc main() {\n    value, err := Total(\"3\", \"199\")\n    if err != nil || value != 597 { panic(\"total mismatch\") }\n    if _, err := Total(\"9223372036854775807\", \"2\"); err == nil { panic(\"missing overflow\") }\n}\n", "ParseInt 明确 64 位范围，非负数乘法前用除法检查溢出，不能先乘再比较；使用 %w 保留转换错误。");
        GoMaterials.add(linkedHashMap, "flow", "package main\nimport \"fmt\"\ntype Parcel struct { Zone string; Grams int64 }\n// 本题规则：local 每开始 1000g 收5元；remote收8元；重量1..100000g。\nfunc Shipping(parcels []Parcel) (int64, error) {/*<implement>*/\n    var total int64\n    for _, p := range parcels {\n        if p.Grams <= 0 || p.Grams > 100000 { return 0, fmt.Errorf(\"invalid weight\") }\n        var rate int64\n        switch p.Zone { case \"local\": rate=5; case \"remote\": rate=8; default: return 0, fmt.Errorf(\"unknown zone\") }\n        charge := ((p.Grams+999)/1000)*rate\n        if total > (1<<63-1)-charge { return 0, fmt.Errorf(\"overflow\") }\n        total += charge\n    }\n    return total,nil\n/*</implement>*/}\nfunc main() {\n    sum,err:=Shipping([]Parcel{{\"local\",1000},{\"remote\",1001}})\n    if err!=nil || sum!=21 {panic(\"fee mismatch\")}\n    if sum,err=Shipping(nil); err!=nil || sum!=0 {panic(\"empty\")}\n}\n", "明确计费规则避免题目歧义；switch 返回未知区域错误。只在整批成功时返回总额，重量上限使向上取整不会溢出。");
        GoMaterials.add(linkedHashMap, "functions", "package main\nimport (\"os\"; \"bufio\"; \"strconv\"; \"fmt\")\nfunc Parse(line string) (int64,error) {/*<implement>*/\n    value,err:=strconv.ParseInt(line,10,64)\n    if err!=nil {return 0,fmt.Errorf(\"parse record: %w\",err)}\n    if value<0 {return 0,fmt.Errorf(\"negative record\")}\n    return value,nil\n/*</implement>*/}\nfunc Import(path string) (total int64, err error) {/*<implement>*/\n    file,err:=os.Open(path)\n    if err!=nil {return 0,fmt.Errorf(\"open: %w\",err)}\n    defer func(){ if closeErr:=file.Close(); closeErr!=nil && err==nil {err=fmt.Errorf(\"close: %w\",closeErr)} }()\n    scanner:=bufio.NewScanner(file)\n    line:=0\n    for scanner.Scan() {\n        line++\n        value,parseErr:=Parse(scanner.Text())\n        if parseErr!=nil {return 0,fmt.Errorf(\"line %d: %w\",line,parseErr)}\n        if total>(1<<63-1)-value {return 0,fmt.Errorf(\"sum overflow\")}\n        total+=value\n    }\n    if scanErr:=scanner.Err();scanErr!=nil{return 0,fmt.Errorf(\"read: %w\",scanErr)}\n    return total,nil\n/*</implement>*/}\nfunc main(){ if len(os.Args)==2 {sum,err:=Import(os.Args[1]);fmt.Println(sum,err)} }\n", "命名 err 允许 defer 报告关闭错误；已有解析错误优先保留。Scanner 有默认 token 上限，超长行通过 Err 报告，普通输入错误不用 panic。");
        GoMaterials.add(linkedHashMap, "slices", "package main\ntype Batch struct { records []string }\nfunc (b *Batch) Add(record string) {/*<implement>*/\n    b.records=append(b.records,record)\n/*</implement>*/}\nfunc (b *Batch) Snapshot() []string {/*<implement>*/\n    result:=make([]string,len(b.records))\n    copy(result,b.records)\n    return result\n/*</implement>*/}\nfunc main(){\n    var b Batch\n    if len(b.Snapshot())!=0 {panic(\"empty\")}\n    b.Add(\"a\");s:=b.Snapshot();s[0]=\"x\"\n    for i:=0;i<100;i++ {b.Add(\"b\")}\n    if b.Snapshot()[0]!=\"a\" || len(b.Snapshot())!=101 {panic(\"alias\")}\n}\n", "slice 是底层数组视图，复制 slice 描述符不能隔离；make+copy 复制元素。string 不可变所以此模型不需深复制。不保证多 goroutine 共享安全。");
        GoMaterials.add(linkedHashMap, "maps", "package main\nimport (\"fmt\"; \"sort\")\ntype Cart struct{ items map[string]int }\ntype Line struct{ID string; Count int}\nfunc(c *Cart) Add(id string,count int)error{/*<implement>*/\n    if id==\"\" || count<=0 {return fmt.Errorf(\"invalid item\")}\n    if c.items==nil {c.items=make(map[string]int)}\n    old,ok:=c.items[id]\n    if !ok {old=0}\n    if old>int(^uint(0)>>1)-count {return fmt.Errorf(\"overflow\")}\n    c.items[id]=old+count\n    return nil\n/*</implement>*/}\nfunc(c *Cart) Lines()[]Line{/*<implement>*/\n    keys:=make([]string,0,len(c.items))\n    for key:=range c.items{keys=append(keys,key)}\n    sort.Strings(keys)\n    result:=make([]Line,0,len(keys))\n    for _,key:=range keys{result=append(result,Line{key,c.items[key]})}\n    return result\n/*</implement>*/}\nfunc main(){var c Cart;if c.Add(\"b\",2)!=nil || c.Add(\"a\",1)!=nil || c.Add(\"b\",3)!=nil {panic(\"add\")};lines:=c.Lines();if lines[0].ID!=\"a\" || lines[1].Count!=5 {panic(\"lines\")}}\n", "初始化 nil map 后才能写入；comma-ok 明确存在性；遍历 map 无稳定顺序，需要排序键。单线程购物车，未提供并发安全。");
        GoMaterials.add(linkedHashMap, "interfaces", "package main\nimport (\"errors\"; \"fmt\")\ntype Contact struct{ ID,Name string }\ntype Store interface{ Put(Contact)error; Get(string)(Contact,error) }\nvar ErrMissing=errors.New(\"not found\")\ntype MemoryStore struct{data map[string]Contact}\nfunc(s *MemoryStore)Put(c Contact)error{/*<implement>*/\n    if s==nil{return fmt.Errorf(\"nil store\")}\n    if c.ID==\"\" || c.Name==\"\" {return fmt.Errorf(\"invalid contact\")}\n    if s.data==nil{s.data=make(map[string]Contact)}\n    s.data[c.ID]=c;return nil\n/*</implement>*/}\nfunc(s *MemoryStore)Get(id string)(Contact,error){/*<implement>*/\n    if s==nil{return Contact{},fmt.Errorf(\"nil store\")}\n    c,ok:=s.data[id];if !ok{return Contact{},ErrMissing};return c,nil\n/*</implement>*/}\nfunc Rename(store Store,id,name string)error{c,err:=store.Get(id);if err!=nil{return err};c.Name=name;return store.Put(c)}\nfunc main(){var memory MemoryStore;var store Store=&memory;if err:=store.Put(Contact{\"1\",\"A\"});err!=nil{panic(err)};if err:=Rename(store,\"1\",\"B\");err!=nil{panic(err)};c,_:=store.Get(\"1\");if c.Name!=\"B\"{panic(\"update\")}}\n", "指针接收者修改实际实例；接口变量包含动态类型与值，因此含 (*MemoryStore)(nil) 的接口不等于 nil，方法需明确处理。本实现使用返回错误策略。");
        GoMaterials.add(linkedHashMap, "errors", "package main\nimport (\"errors\";\"fmt\")\nvar ErrNotFound=errors.New(\"not found\")\ntype Repository struct{ data map[string]string }\nfunc(r Repository)Get(id string)(string,error){/*<implement>*/\n    value,ok:=r.data[id];if !ok{return \"\",ErrNotFound};return value,nil\n/*</implement>*/}\nfunc Lookup(repo Repository,id string)(string,error){/*<implement>*/\n    value,err:=repo.Get(id)\n    if err!=nil{return \"\",fmt.Errorf(\"lookup contact: %w\",err)}\n    return value,nil\n/*</implement>*/}\nfunc main(){_,err:=Lookup(Repository{},\"1\");if !errors.Is(err,ErrNotFound){panic(\"lost cause\")};if errors.Is(errors.New(\"not found\"),ErrNotFound){panic(\"string comparison\")}}\n", "%w 保留可识别错误链，errors.Is 判断哨兵身份而非文本。错误上下文不带口令/完整用户数据。");
        GoMaterials.add(linkedHashMap, "packages", "package main\n// 单文件教学入口；完整 domain/store 包布局由多文件材料提供。\nimport \"fmt\"\ntype Contact struct{ID,Name string}\ntype Store interface{Put(Contact)error; Get(string)(Contact,error)}\ntype Memory struct{contacts map[string]Contact}\nfunc(m *Memory)Put(c Contact)error{/*<implement>*/\n    if c.ID==\"\"||c.Name==\"\"{return fmt.Errorf(\"invalid contact\")}\n    if m.contacts==nil{m.contacts=make(map[string]Contact)}\n    m.contacts[c.ID]=c;return nil\n/*</implement>*/}\nfunc(m *Memory)Get(id string)(Contact,error){/*<implement>*/\n    c,ok:=m.contacts[id];if !ok{return Contact{},fmt.Errorf(\"missing\")};return c,nil\n/*</implement>*/}\nfunc main(){var memory Memory;var store Store=&memory;if err:=store.Put(Contact{\"1\",\"A\"});err!=nil{panic(err)}}\n", "完整答案仍需 go.mod、domain/contact.go、store/memory.go 与测试，由多文件材料补齐；本段不冒充已经完成包拆分。依赖方向 store→domain，不能反向导入 store。");
        GoMaterials.add(linkedHashMap, "io", "package main\nimport(\"os\";\"io\";\"bytes\";\"encoding/json\";\"fmt\")\ntype Config struct{ Name string `json:\"name\"`; Port int `json:\"port\"` }\nfunc Load(path string)(config Config,err error){/*<implement>*/\n    file,err:=os.Open(path);if err!=nil{return config,err}\n    defer func(){if e:=file.Close();e!=nil && err==nil{err=e}}()\n    const maximum=65536\n    data,err:=io.ReadAll(io.LimitReader(file,maximum+1));if err!=nil{return config,err}\n    if len(data)>maximum{return config,fmt.Errorf(\"config too large\")}\n    decoder:=json.NewDecoder(bytes.NewReader(data));decoder.DisallowUnknownFields()\n    if err=decoder.Decode(&config);err!=nil{return config,err}\n    var extra any\n    if e:=decoder.Decode(&extra);e!=io.EOF{return config,fmt.Errorf(\"trailing JSON: %v\",e)}\n    if config.Name==\"\" || config.Port<1 || config.Port>65535{return config,fmt.Errorf(\"invalid config\")}\n    return config,nil\n/*</implement>*/}\nfunc main(){if len(os.Args)==2{c,err:=Load(os.Args[1]);fmt.Println(c,err)}}\n", "先限制字节数再解码，避免 LimitReader 截断恰好成为合法 JSON 而误接受；拒绝未知字段和第二个 JSON 值。重复同名键仍按标准库后者覆盖，如需拒绝重复键需额外 token 校验。");
        GoMaterials.add(linkedHashMap, "testing", "package main\nimport \"fmt\"\nfunc Fee(minutes int64)(int,error){/*<implement>*/\n    if minutes<0{return 0,fmt.Errorf(\"negative minutes\")}\n    if minutes<=30{return 0,nil}\n    extra:=minutes-30\n    hours:=extra/60;if extra%60!=0{hours++}\n    if hours>6{hours=6};return int(hours)*5,nil\n/*</implement>*/}\n// 运行入口便于 go run main.go；真正的表驱动 t.Run 测试另见 main_test.go。\nfunc main(){if fee,err:=Fee(91);err!=nil||fee!=10{panic(\"fee\")}}\n", "完整材料须包含 main_test.go 表驱动测试（正常/边界/负数），不能把 panic 冒充 testing 测试；多文件材料将提供该文件。计费同 Java 停车规则。");
        GoMaterials.add(linkedHashMap, "goroutines", "package main\nimport(\"fmt\";\"sync\")\ntype Job struct{Index,Value int}\ntype Result struct{Index,Value int}\nfunc Process(values []int,workers int)([]Result,error){/*<implement>*/\n    if workers<=0{return nil,fmt.Errorf(\"invalid worker count\")}\n    jobs:=make(chan Job);results:=make(chan Result)\n    var group sync.WaitGroup\n    for i:=0;i<workers;i++{group.Add(1);go func(){defer group.Done();for job:=range jobs{results<-Result{job.Index,job.Value*2}}}()}\n    go func(){defer close(jobs);for i,value:=range values{jobs<-Job{i,value}}}()\n    go func(){group.Wait();close(results)}()\n    output:=make([]Result,len(values))\n    for result:=range results{output[result.Index]=result}\n    return output,nil\n/*</implement>*/}\nfunc main(){out,err:=Process([]int{1,2,3},2);if err!=nil||len(out)!=3||out[2].Value!=6{panic(\"worker pool\")}}\n", "仅固定 workers 个处理协程，生产者关 jobs，等待所有消费者后关闭 results；主协程持续收集防死锁。假设输入值*2不溢出，业务应另加溢出检测；实际最大并发还需仪表化测试。");
        GoMaterials.add(linkedHashMap, "context", "package main\nimport(\"context\";\"sync\";\"time\";\"fmt\")\ntype Query func(context.Context)(string,error)\ntype Result struct{Value string;Err error}\nfunc All(ctx context.Context,queries []Query)[]Result{/*<implement>*/\n    results:=make([]Result,len(queries))\n    var group sync.WaitGroup\n    for i,query:=range queries{group.Add(1);go func(index int,q Query){defer group.Done();value,err:=q(ctx);results[index]=Result{value,err}}(i,query)}\n    group.Wait();return results\n/*</implement>*/}\nfunc Slow(ctx context.Context)(string,error){/*<implement>*/\n    timer:=time.NewTimer(time.Second);defer timer.Stop()\n    select{case <-ctx.Done():return \"\",ctx.Err();case <-timer.C:return \"ok\",nil}\n/*</implement>*/}\nfunc main(){ctx,cancel:=context.WithTimeout(context.Background(),time.Millisecond);defer cancel();results:=All(ctx,[]Query{Slow,Slow});for _,r:=range results{if r.Err==nil{panic(fmt.Sprint(results))}}}\n", "每个 goroutine 写独立索引，Wait 后读取；所有查询必须协作响应 context，无法强杀忽视取消的函数。失败按输入顺序汇总不短路；有限来源适用，更多来源需增加并发上限。go test -race 应由测试文件调用 All 验证。");
        GoMaterials.add(linkedHashMap, "http", "package main\nimport(\"net/http\";\"net/http/httptest\";\"time\";\"io\";\"fmt\")\nfunc Fetch(client *http.Client,url string)(body string,err error){/*<implement>*/\n    response,err:=client.Get(url);if err!=nil{return \"\",err}\n    defer func(){if e:=response.Body.Close();e!=nil&&err==nil{err=e}}()\n    if response.StatusCode<200||response.StatusCode>=300{return \"\",fmt.Errorf(\"HTTP %d\",response.StatusCode)}\n    data,err:=io.ReadAll(io.LimitReader(response.Body,65537));if err!=nil{return \"\",err}\n    if len(data)>65536{return \"\",fmt.Errorf(\"response too large\")}\n    return string(data),nil\n/*</implement>*/}\nfunc main(){\n    server:=httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter,r *http.Request){if r.URL.Path==\"/bad\"{http.Error(w,\"bad\",500);return};if r.URL.Path==\"/slow\"{time.Sleep(100*time.Millisecond)};fmt.Fprint(w,\"ok\")}));defer server.Close()\n    client:=&http.Client{Timeout:20*time.Millisecond}\n    if text,err:=Fetch(client,server.URL);err!=nil||text!=\"ok\"{panic(\"success\")}\n    if _,err:=Fetch(client,server.URL+\"/bad\");err==nil{panic(\"status\")}\n    if _,err:=Fetch(client,server.URL+\"/slow\");err==nil{panic(\"timeout\")}\n}\n", "总超时由 http.Client.Timeout 控制，成功和状态失败均 defer 关闭响应体，限定读取上限。离线 httptest 覆盖正常/500/延迟；测试超时留足裕量以避免慢机器误判正常请求。");
        linkedHashMap.put("go-adv-parse", new ExerciseMaterial("main.go", """
func CompareVersion(a, b string) (int, error) {
    pa, err := parseVersion(a)
    if err != nil {
        return 0, err
    }
    pb, err := parseVersion(b)
    if err != nil {
        return 0, err
    }
    /*<implement>*/
    for i := 0; i < 3; i++ {
        if pa[i] != pb[i] {
            if pa[i] > pb[i] {
                return 1, nil
            }
            return -1, nil
        }
    }
    return 0, nil
    /*</implement>*/
}

func parseVersion(s string) ([3]int, error) {
    var out [3]int
    if s == "" {
        return out, errors.New("empty version")
    }
    parts := strings.Split(s, ".")
    if len(parts) > 3 {
        return out, errors.New("too many parts: " + s)
    }
    for i, part := range parts {
        if part == "" || len(part) > 1 && part[0] == '0' {
            return out, errors.New("invalid part: " + part)
        }
        n, err := strconv.Atoi(part)
        if err != nil || n < 0 {
            return out, errors.New("invalid part: " + part)
        }
        out[i] = n
    }
    return out, nil
}
""", "先把版本号解析成固定长度 [3]int（缺省段为 0），再逐段比较。解析时拒绝空段、超过 3 段和前导零，`strconv.Atoi` 的错误直接转成带上下文的 error。"));
        linkedHashMap.put("go-adv-queue", new ExerciseMaterial("main.go", """
type Queue struct {
    mu       sync.Mutex
    cond     *sync.Cond
    items    []int
    capacity int
    closed   bool
}

func NewQueue(capacity int) (*Queue, error) {
    if capacity <= 0 {
        return nil, errors.New("capacity must be positive")
    }
    q := &Queue{capacity: capacity}
    q.cond = sync.NewCond(&q.mu)
    return q, nil
}

func (q *Queue) Enqueue(v int) error {
    /*<implement>*/
    q.mu.Lock()
    defer q.mu.Unlock()
    for len(q.items) >= q.capacity && !q.closed {
        q.cond.Wait()
    }
    if q.closed {
        return errors.New("closed")
    }
    q.items = append(q.items, v)
    q.cond.Broadcast()
    return nil
    /*</implement>*/
}

func (q *Queue) Close() {
    /*<implement>*/
    q.mu.Lock()
    q.closed = true
    q.cond.Broadcast()
    q.mu.Unlock()
    /*</implement>*/
}

func (q *Queue) Drain() []int {
    /*<implement>*/
    q.mu.Lock()
    defer q.mu.Unlock()
    out := append([]int(nil), q.items...)
    q.items = q.items[:0]
    q.cond.Broadcast()
    return out
    /*</implement>*/
}
""", "Enqueue 在满时通过 cond.Wait 阻塞，Drain 与 Close 都会 Broadcast 唤醒等待者；closed 标志必须在锁内读写，并在醒来后重新检查（spurious wakeup）。Drain 复制切片后清空原切片，返回给调用者的是独立副本。"));
        linkedHashMap.put("go-chal-matrix", new ExerciseMaterial("main.go", """
func Rotate(matrix [][]int) [][]int {
    /*<implement>*/
    n := len(matrix)
    if n == 0 {
        return nil
    }
    for _, row := range matrix {
        if len(row) != n {
            return nil
        }
    }
    result := make([][]int, n)
    for i := range result {
        result[i] = make([]int, n)
        for j := 0; j < n; j++ {
            result[i][j] = matrix[n-1-j][i]
        }
    }
    return result
    /*</implement>*/
}

func Spiral(matrix [][]int) []int {
    /*<implement>*/
    if len(matrix) == 0 {
        return nil
    }
    rows, cols := len(matrix), len(matrix[0])
    for _, row := range matrix {
        if len(row) != cols {
            return nil
        }
    }
    out := make([]int, 0, rows*cols)
    top, bottom, left, right := 0, rows-1, 0, cols-1
    for top <= bottom && left <= right {
        for c := left; c <= right; c++ {
            out = append(out, matrix[top][c])
        }
        top++
        for r := top; r <= bottom; r++ {
            out = append(out, matrix[r][right])
        }
        right--
        if top <= bottom {
            for c := right; c >= left; c-- {
                out = append(out, matrix[bottom][c])
            }
            bottom--
        }
        if left <= right {
            for r := bottom; r >= top; r-- {
                out = append(out, matrix[r][left])
            }
            left++
        }
    }
    return out
    /*</implement>*/
}
""", "旋转矩阵满足坐标映射 `result[i][j] = matrix[n-1-j][i]`，返回新矩阵避免副作用。螺旋遍历用四个边界变量收缩，每走完一行/列都要检查边界是否交叉，否则单行或单列矩阵会重复访问。"));
        linkedHashMap.put("go-chal-merge", new ExerciseMaterial("main.go", """
func MergeIntervals(intervals [][2]int) [][2]int {
    /*<implement>*/
    copyIn := make([][2]int, len(intervals))
    copy(copyIn, intervals)
    for _, iv := range copyIn {
        if iv[1] < iv[0] {
            return nil
        }
    }
    sort.Slice(copyIn, func(i, j int) bool { return copyIn[i][0] < copyIn[j][0] })
    merged := make([][2]int, 0, len(copyIn))
    for _, iv := range copyIn {
        if len(merged) > 0 && iv[0] <= merged[len(merged)-1][1]+1 {
            if iv[1] > merged[len(merged)-1][1] {
                merged[len(merged)-1][1] = iv[1]
            }
        } else {
            merged = append(merged, iv)
        }
    }
    return merged
    /*</implement>*/
}

func TotalCoverage(merged [][2]int) int {
    total := 0
    for _, iv := range merged {
        total += iv[1] - iv[0] + 1
    }
    return total
}
""", "复制输入后用 `sort.Slice` 按起点排序；合并条件 `iv[0] <= last[1]+1` 覆盖相邻闭区间。`TotalCoverage` 对闭区间使用 `end-start+1`。返回的合并结果是从输入复制出的元素，不会影响原切片内容。"));
        linkedHashMap.put("go-chal-ring", new ExerciseMaterial("main.go", """
type Ring[T any] struct {
    buf   []T
    head  int
    size  int
}

func NewRing[T any](capacity int) (*Ring[T], error) {
    if capacity <= 0 {
        return nil, errors.New("capacity must be positive")
    }
    return &Ring[T]{buf: make([]T, capacity)}, nil
}

func (r *Ring[T]) Push(v T) error {
    /*<implement>*/
    if r.size == len(r.buf) {
        return errors.New("ring is full")
    }
    r.buf[(r.head+r.size)%len(r.buf)] = v
    r.size++
    return nil
    /*</implement>*/
}

func (r *Ring[T]) Pop() (T, bool) {
    var zero T
    if r.size == 0 {
        return zero, false
    }
    v := r.buf[r.head]
    r.buf[r.head] = zero
    r.head = (r.head + 1) % len(r.buf)
    r.size--
    return v, true
}

func (r *Ring[T]) Len() int { return r.size }

func (r *Ring[T]) Clear() {
    var zero T
    for i := range r.buf {
        r.buf[i] = zero
    }
    r.head = 0
    r.size = 0
}
""", "环形缓冲区用 `head` 与 `size` 两个整数描述队列，写入下标为 `(head+size)%len(buf)`，Pop 后 head 前移并把旧位置清零避免持有对象引用。泛型方法使用类型参数 T，错误通过 error 返回而不是 panic。"));
        linkedHashMap.put("go-chal-lru", new ExerciseMaterial("main.go", """
type lruEntry[K comparable, V any] struct {
    key   K
    value V
}

type LRU[K comparable, V any] struct {
    mu       sync.Mutex
    capacity int
    items    map[K]*list.Element
    order    *list.List
}

func NewLRU[K comparable, V any](capacity int) (*LRU[K, V], error) {
    if capacity <= 0 {
        return nil, errors.New("capacity must be positive")
    }
    return &LRU[K, V]{capacity: capacity, items: map[K]*list.Element{}, order: list.New()}, nil
}

func (c *LRU[K, V]) Get(key K) (V, bool) {
    /*<implement>*/
    c.mu.Lock()
    defer c.mu.Unlock()
    var zero V
    el, ok := c.items[key]
    if !ok {
        return zero, false
    }
    c.order.MoveToFront(el)
    return el.Value.(*lruEntry[K, V]).value, true
    /*</implement>*/
}

func (c *LRU[K, V]) Put(key K, value V) {
    c.mu.Lock()
    defer c.mu.Unlock()
    if el, ok := c.items[key]; ok {
        e := el.Value.(*lruEntry[K, V])
        e.value = value
        c.order.MoveToFront(el)
        return
    }
    if c.order.Len() >= c.capacity {
        oldest := c.order.Back()
        if oldest != nil {
            entry := oldest.Value.(*lruEntry[K, V])
            delete(c.items, entry.key)
            c.order.Remove(oldest)
        }
    }
    el := c.order.PushFront(&lruEntry[K, V]{key: key, value: value})
    c.items[key] = el
}

func (c *LRU[K, V]) Len() int {
    c.mu.Lock()
    defer c.mu.Unlock()
    return c.order.Len()
}
""", "map 记录 key 到链表节点的索引，链表头部是最近使用、尾部是最久未使用。Get 命中时 RemoveAndMoveToFront，Put 先处理已存在 key 的更新，未命中时若达到容量删除尾部节点。锁保护所有对 map 和链表的访问。"));
        linkedHashMap.put("go-adv-workers", new ExerciseMaterial("main.go", """
package main
import ("errors"; "sync")
func Run(values []int, workers int, work func(int) (int, error)) ([]int, error) {/*<implement>*/
    if workers < 1 || work == nil {return nil, errors.New("invalid workers or work")}
    if len(values) == 0 {return []int{}, nil}
    jobs := make(chan int, len(values))
    results := make([]int, len(values))
    var wg sync.WaitGroup
    var mu sync.Mutex
    var firstErr error
    for w := 0; w < workers; w++ {
        wg.Add(1)
        go func() {
            defer wg.Done()
            for idx := range jobs {
                mu.Lock(); failed := firstErr != nil; mu.Unlock()
                if failed {continue}
                v, err := work(values[idx])
                if err != nil {mu.Lock(); if firstErr == nil {firstErr = err}; mu.Unlock(); continue}
                results[idx] = v
            }
        }()
    }
    for i := range values {jobs <- i}
    close(jobs)
    wg.Wait()
    if firstErr != nil {return nil, firstErr}
    return results, nil
/*</implement>*/}
func main() {if _, err := Run([]int{1, 2}, 2, func(v int) (int, error) {return v * 2, nil}); err != nil {panic(err)}}
""", "用带缓冲 channel 分发下标，结果按原始下标写回保证顺序；互斥锁保护 firstErr 保证只记录第一个错误，出错后其余 worker 跳过剩余任务；WaitGroup 等待全部 goroutine 结束避免泄漏。"));
        return Map.copyOf(linkedHashMap);
    }
}

