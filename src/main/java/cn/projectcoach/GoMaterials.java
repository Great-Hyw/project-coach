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
        GoMaterials.add(linkedHashMap, "types", "package main\nimport (\"fmt\"; \"strconv\"; \"math\")\nfunc Total(quantity, unit string) (int64, error) {/*<implement>*/\n    q, err := strconv.ParseInt(quantity, 10, 64)\n    if err != nil { return 0, fmt.Errorf(\"quantity: %w\", err) }\n    p, err := strconv.ParseInt(unit, 10, 64)\n    if err != nil { return 0, fmt.Errorf(\"unit: %w\", err) }\n    if q <= 0 || p < 0 { return 0, fmt.Errorf(\"invalid quantity or price\") }\n    if p != 0 && q > math.MaxInt64/p { return 0, fmt.Errorf(\"overflow\") }\n    return q*p, nil\n/*</implement>*/}\nfunc main() {\n    value, err := Total(\"3\", \"199\")\n    if err != nil || value != 597 { panic(\"total mismatch\") }\n    if _, err := Total(\"9223372036854775807\", \"2\"); err == nil { panic(\"missing overflow\") }\n}\n", "ParseInt \u660e\u786e 64 \u4f4d\u8303\u56f4\uff0c\u975e\u8d1f\u6570\u4e58\u6cd5\u524d\u7528\u9664\u6cd5\u68c0\u67e5\u6ea2\u51fa\uff0c\u4e0d\u80fd\u5148\u4e58\u518d\u6bd4\u8f83\uff1b\u4f7f\u7528 %w \u4fdd\u7559\u8f6c\u6362\u9519\u8bef\u3002");
        GoMaterials.add(linkedHashMap, "flow", "package main\nimport \"fmt\"\ntype Parcel struct { Zone string; Grams int64 }\n// \u672c\u9898\u89c4\u5219\uff1alocal \u6bcf\u5f00\u59cb 1000g \u65365\u5143\uff1bremote\u65368\u5143\uff1b\u91cd\u91cf1..100000g\u3002\nfunc Shipping(parcels []Parcel) (int64, error) {/*<implement>*/\n    var total int64\n    for _, p := range parcels {\n        if p.Grams <= 0 || p.Grams > 100000 { return 0, fmt.Errorf(\"invalid weight\") }\n        var rate int64\n        switch p.Zone { case \"local\": rate=5; case \"remote\": rate=8; default: return 0, fmt.Errorf(\"unknown zone\") }\n        charge := ((p.Grams+999)/1000)*rate\n        if total > (1<<63-1)-charge { return 0, fmt.Errorf(\"overflow\") }\n        total += charge\n    }\n    return total,nil\n/*</implement>*/}\nfunc main() {\n    sum,err:=Shipping([]Parcel{{\"local\",1000},{\"remote\",1001}})\n    if err!=nil || sum!=21 {panic(\"fee mismatch\")}\n    if sum,err=Shipping(nil); err!=nil || sum!=0 {panic(\"empty\")}\n}\n", "\u660e\u786e\u8ba1\u8d39\u89c4\u5219\u907f\u514d\u9898\u76ee\u6b67\u4e49\uff1bswitch \u8fd4\u56de\u672a\u77e5\u533a\u57df\u9519\u8bef\u3002\u53ea\u5728\u6574\u6279\u6210\u529f\u65f6\u8fd4\u56de\u603b\u989d\uff0c\u91cd\u91cf\u4e0a\u9650\u4f7f\u5411\u4e0a\u53d6\u6574\u4e0d\u4f1a\u6ea2\u51fa\u3002");
        GoMaterials.add(linkedHashMap, "functions", "package main\nimport (\"os\"; \"bufio\"; \"strconv\"; \"fmt\")\nfunc Parse(line string) (int64,error) {/*<implement>*/\n    value,err:=strconv.ParseInt(line,10,64)\n    if err!=nil {return 0,fmt.Errorf(\"parse record: %w\",err)}\n    if value<0 {return 0,fmt.Errorf(\"negative record\")}\n    return value,nil\n/*</implement>*/}\nfunc Import(path string) (total int64, err error) {/*<implement>*/\n    file,err:=os.Open(path)\n    if err!=nil {return 0,fmt.Errorf(\"open: %w\",err)}\n    defer func(){ if closeErr:=file.Close(); closeErr!=nil && err==nil {err=fmt.Errorf(\"close: %w\",closeErr)} }()\n    scanner:=bufio.NewScanner(file)\n    line:=0\n    for scanner.Scan() {\n        line++\n        value,parseErr:=Parse(scanner.Text())\n        if parseErr!=nil {return 0,fmt.Errorf(\"line %d: %w\",line,parseErr)}\n        if total>(1<<63-1)-value {return 0,fmt.Errorf(\"sum overflow\")}\n        total+=value\n    }\n    if scanErr:=scanner.Err();scanErr!=nil{return 0,fmt.Errorf(\"read: %w\",scanErr)}\n    return total,nil\n/*</implement>*/}\nfunc main(){ if len(os.Args)==2 {sum,err:=Import(os.Args[1]);fmt.Println(sum,err)} }\n", "\u547d\u540d err \u5141\u8bb8 defer \u62a5\u544a\u5173\u95ed\u9519\u8bef\uff1b\u5df2\u6709\u89e3\u6790\u9519\u8bef\u4f18\u5148\u4fdd\u7559\u3002Scanner \u6709\u9ed8\u8ba4 token \u4e0a\u9650\uff0c\u8d85\u957f\u884c\u901a\u8fc7 Err \u62a5\u544a\uff0c\u666e\u901a\u8f93\u5165\u9519\u8bef\u4e0d\u7528 panic\u3002");
        GoMaterials.add(linkedHashMap, "slices", "package main\ntype Batch struct { records []string }\nfunc (b *Batch) Add(record string) {/*<implement>*/\n    b.records=append(b.records,record)\n/*</implement>*/}\nfunc (b *Batch) Snapshot() []string {/*<implement>*/\n    result:=make([]string,len(b.records))\n    copy(result,b.records)\n    return result\n/*</implement>*/}\nfunc main(){\n    var b Batch\n    if len(b.Snapshot())!=0 {panic(\"empty\")}\n    b.Add(\"a\");s:=b.Snapshot();s[0]=\"x\"\n    for i:=0;i<100;i++ {b.Add(\"b\")}\n    if b.Snapshot()[0]!=\"a\" || len(b.Snapshot())!=101 {panic(\"alias\")}\n}\n", "slice \u662f\u5e95\u5c42\u6570\u7ec4\u89c6\u56fe\uff0c\u590d\u5236 slice \u63cf\u8ff0\u7b26\u4e0d\u80fd\u9694\u79bb\uff1bmake+copy \u590d\u5236\u5143\u7d20\u3002string \u4e0d\u53ef\u53d8\u6240\u4ee5\u6b64\u6a21\u578b\u4e0d\u9700\u6df1\u590d\u5236\u3002\u4e0d\u4fdd\u8bc1\u591a goroutine \u5171\u4eab\u5b89\u5168\u3002");
        GoMaterials.add(linkedHashMap, "maps", "package main\nimport (\"fmt\"; \"sort\")\ntype Cart struct{ items map[string]int }\ntype Line struct{ID string; Count int}\nfunc(c *Cart) Add(id string,count int)error{/*<implement>*/\n    if id==\"\" || count<=0 {return fmt.Errorf(\"invalid item\")}\n    if c.items==nil {c.items=make(map[string]int)}\n    old,ok:=c.items[id]\n    if !ok {old=0}\n    if old>int(^uint(0)>>1)-count {return fmt.Errorf(\"overflow\")}\n    c.items[id]=old+count\n    return nil\n/*</implement>*/}\nfunc(c *Cart) Lines()[]Line{/*<implement>*/\n    keys:=make([]string,0,len(c.items))\n    for key:=range c.items{keys=append(keys,key)}\n    sort.Strings(keys)\n    result:=make([]Line,0,len(keys))\n    for _,key:=range keys{result=append(result,Line{key,c.items[key]})}\n    return result\n/*</implement>*/}\nfunc main(){var c Cart;if c.Add(\"b\",2)!=nil || c.Add(\"a\",1)!=nil || c.Add(\"b\",3)!=nil {panic(\"add\")};lines:=c.Lines();if lines[0].ID!=\"a\" || lines[1].Count!=5 {panic(\"lines\")}}\n", "\u521d\u59cb\u5316 nil map \u540e\u624d\u80fd\u5199\u5165\uff1bcomma-ok \u660e\u786e\u5b58\u5728\u6027\uff1b\u904d\u5386 map \u65e0\u7a33\u5b9a\u987a\u5e8f\uff0c\u9700\u8981\u6392\u5e8f\u952e\u3002\u5355\u7ebf\u7a0b\u8d2d\u7269\u8f66\uff0c\u672a\u63d0\u4f9b\u5e76\u53d1\u5b89\u5168\u3002");
        GoMaterials.add(linkedHashMap, "interfaces", "package main\nimport (\"errors\"; \"fmt\")\ntype Contact struct{ ID,Name string }\ntype Store interface{ Put(Contact)error; Get(string)(Contact,error) }\nvar ErrMissing=errors.New(\"not found\")\ntype MemoryStore struct{data map[string]Contact}\nfunc(s *MemoryStore)Put(c Contact)error{/*<implement>*/\n    if s==nil{return fmt.Errorf(\"nil store\")}\n    if c.ID==\"\" || c.Name==\"\" {return fmt.Errorf(\"invalid contact\")}\n    if s.data==nil{s.data=make(map[string]Contact)}\n    s.data[c.ID]=c;return nil\n/*</implement>*/}\nfunc(s *MemoryStore)Get(id string)(Contact,error){/*<implement>*/\n    if s==nil{return Contact{},fmt.Errorf(\"nil store\")}\n    c,ok:=s.data[id];if !ok{return Contact{},ErrMissing};return c,nil\n/*</implement>*/}\nfunc Rename(store Store,id,name string)error{c,err:=store.Get(id);if err!=nil{return err};c.Name=name;return store.Put(c)}\nfunc main(){var memory MemoryStore;var store Store=&memory;if err:=store.Put(Contact{\"1\",\"A\"});err!=nil{panic(err)};if err:=Rename(store,\"1\",\"B\");err!=nil{panic(err)};c,_:=store.Get(\"1\");if c.Name!=\"B\"{panic(\"update\")}}\n", "\u6307\u9488\u63a5\u6536\u8005\u4fee\u6539\u5b9e\u9645\u5b9e\u4f8b\uff1b\u63a5\u53e3\u53d8\u91cf\u5305\u542b\u52a8\u6001\u7c7b\u578b\u4e0e\u503c\uff0c\u56e0\u6b64\u542b (*MemoryStore)(nil) \u7684\u63a5\u53e3\u4e0d\u7b49\u4e8e nil\uff0c\u65b9\u6cd5\u9700\u660e\u786e\u5904\u7406\u3002\u672c\u5b9e\u73b0\u4f7f\u7528\u8fd4\u56de\u9519\u8bef\u7b56\u7565\u3002");
        GoMaterials.add(linkedHashMap, "errors", "package main\nimport (\"errors\";\"fmt\")\nvar ErrNotFound=errors.New(\"not found\")\ntype Repository struct{ data map[string]string }\nfunc(r Repository)Get(id string)(string,error){/*<implement>*/\n    value,ok:=r.data[id];if !ok{return \"\",ErrNotFound};return value,nil\n/*</implement>*/}\nfunc Lookup(repo Repository,id string)(string,error){/*<implement>*/\n    value,err:=repo.Get(id)\n    if err!=nil{return \"\",fmt.Errorf(\"lookup contact: %w\",err)}\n    return value,nil\n/*</implement>*/}\nfunc main(){_,err:=Lookup(Repository{},\"1\");if !errors.Is(err,ErrNotFound){panic(\"lost cause\")};if errors.Is(errors.New(\"not found\"),ErrNotFound){panic(\"string comparison\")}}\n", "%w \u4fdd\u7559\u53ef\u8bc6\u522b\u9519\u8bef\u94fe\uff0cerrors.Is \u5224\u65ad\u54e8\u5175\u8eab\u4efd\u800c\u975e\u6587\u672c\u3002\u9519\u8bef\u4e0a\u4e0b\u6587\u4e0d\u5e26\u53e3\u4ee4/\u5b8c\u6574\u7528\u6237\u6570\u636e\u3002");
        GoMaterials.add(linkedHashMap, "packages", "package main\n// \u5355\u6587\u4ef6\u6559\u5b66\u5165\u53e3\uff1b\u5b8c\u6574 domain/store \u5305\u5e03\u5c40\u7531\u591a\u6587\u4ef6\u6750\u6599\u63d0\u4f9b\u3002\nimport \"fmt\"\ntype Contact struct{ID,Name string}\ntype Store interface{Put(Contact)error; Get(string)(Contact,error)}\ntype Memory struct{contacts map[string]Contact}\nfunc(m *Memory)Put(c Contact)error{/*<implement>*/\n    if c.ID==\"\"||c.Name==\"\"{return fmt.Errorf(\"invalid contact\")}\n    if m.contacts==nil{m.contacts=make(map[string]Contact)}\n    m.contacts[c.ID]=c;return nil\n/*</implement>*/}\nfunc(m *Memory)Get(id string)(Contact,error){/*<implement>*/\n    c,ok:=m.contacts[id];if !ok{return Contact{},fmt.Errorf(\"missing\")};return c,nil\n/*</implement>*/}\nfunc main(){var memory Memory;var store Store=&memory;if err:=store.Put(Contact{\"1\",\"A\"});err!=nil{panic(err)}}\n", "\u5b8c\u6574\u7b54\u6848\u4ecd\u9700 go.mod\u3001domain/contact.go\u3001store/memory.go \u4e0e\u6d4b\u8bd5\uff0c\u7531\u591a\u6587\u4ef6\u6750\u6599\u8865\u9f50\uff1b\u672c\u6bb5\u4e0d\u5192\u5145\u5df2\u7ecf\u5b8c\u6210\u5305\u62c6\u5206\u3002\u4f9d\u8d56\u65b9\u5411 store\u2192domain\uff0c\u4e0d\u80fd\u53cd\u5411\u5bfc\u5165 store\u3002");
        GoMaterials.add(linkedHashMap, "io", "package main\nimport(\"os\";\"io\";\"bytes\";\"encoding/json\";\"fmt\")\ntype Config struct{ Name string `json:\"name\"`; Port int `json:\"port\"` }\nfunc Load(path string)(config Config,err error){/*<implement>*/\n    file,err:=os.Open(path);if err!=nil{return config,err}\n    defer func(){if e:=file.Close();e!=nil && err==nil{err=e}}()\n    const maximum=65536\n    data,err:=io.ReadAll(io.LimitReader(file,maximum+1));if err!=nil{return config,err}\n    if len(data)>maximum{return config,fmt.Errorf(\"config too large\")}\n    decoder:=json.NewDecoder(bytes.NewReader(data));decoder.DisallowUnknownFields()\n    if err=decoder.Decode(&config);err!=nil{return config,err}\n    var extra any\n    if e:=decoder.Decode(&extra);e!=io.EOF{return config,fmt.Errorf(\"trailing JSON: %v\",e)}\n    if config.Name==\"\" || config.Port<1 || config.Port>65535{return config,fmt.Errorf(\"invalid config\")}\n    return config,nil\n/*</implement>*/}\nfunc main(){if len(os.Args)==2{c,err:=Load(os.Args[1]);fmt.Println(c,err)}}\n", "\u5148\u9650\u5236\u5b57\u8282\u6570\u518d\u89e3\u7801\uff0c\u907f\u514d LimitReader \u622a\u65ad\u6070\u597d\u6210\u4e3a\u5408\u6cd5 JSON \u800c\u8bef\u63a5\u53d7\uff1b\u62d2\u7edd\u672a\u77e5\u5b57\u6bb5\u548c\u7b2c\u4e8c\u4e2a JSON \u503c\u3002\u91cd\u590d\u540c\u540d\u952e\u4ecd\u6309\u6807\u51c6\u5e93\u540e\u8005\u8986\u76d6\uff0c\u5982\u9700\u62d2\u7edd\u91cd\u590d\u952e\u9700\u989d\u5916 token \u6821\u9a8c\u3002");
        GoMaterials.add(linkedHashMap, "testing", "package main\nimport \"fmt\"\nfunc Fee(minutes int64)(int,error){/*<implement>*/\n    if minutes<0{return 0,fmt.Errorf(\"negative minutes\")}\n    if minutes<=30{return 0,nil}\n    extra:=minutes-30\n    hours:=extra/60;if extra%60!=0{hours++}\n    if hours>6{hours=6};return int(hours)*5,nil\n/*</implement>*/}\n// \u8fd0\u884c\u5165\u53e3\u4fbf\u4e8e go run main.go\uff1b\u771f\u6b63\u7684\u8868\u9a71\u52a8 t.Run \u6d4b\u8bd5\u53e6\u89c1 main_test.go\u3002\nfunc main(){if fee,err:=Fee(91);err!=nil||fee!=10{panic(\"fee\")}}\n", "\u5b8c\u6574\u6750\u6599\u987b\u5305\u542b main_test.go \u8868\u9a71\u52a8\u6d4b\u8bd5\uff08\u6b63\u5e38/\u8fb9\u754c/\u8d1f\u6570\uff09\uff0c\u4e0d\u80fd\u628a panic \u5192\u5145 testing \u6d4b\u8bd5\uff1b\u591a\u6587\u4ef6\u6750\u6599\u5c06\u63d0\u4f9b\u8be5\u6587\u4ef6\u3002\u8ba1\u8d39\u540c Java \u505c\u8f66\u89c4\u5219\u3002");
        GoMaterials.add(linkedHashMap, "goroutines", "package main\nimport(\"fmt\";\"sync\")\ntype Job struct{Index,Value int}\ntype Result struct{Index,Value int}\nfunc Process(values []int,workers int)([]Result,error){/*<implement>*/\n    if workers<=0{return nil,fmt.Errorf(\"invalid worker count\")}\n    jobs:=make(chan Job);results:=make(chan Result)\n    var group sync.WaitGroup\n    for i:=0;i<workers;i++{group.Add(1);go func(){defer group.Done();for job:=range jobs{results<-Result{job.Index,job.Value*2}}}()}\n    go func(){defer close(jobs);for i,value:=range values{jobs<-Job{i,value}}}()\n    go func(){group.Wait();close(results)}()\n    output:=make([]Result,len(values))\n    for result:=range results{output[result.Index]=result}\n    return output,nil\n/*</implement>*/}\nfunc main(){out,err:=Process([]int{1,2,3},2);if err!=nil||len(out)!=3||out[2].Value!=6{panic(\"worker pool\")}}\n", "\u4ec5\u56fa\u5b9a workers \u4e2a\u5904\u7406\u534f\u7a0b\uff0c\u751f\u4ea7\u8005\u5173 jobs\uff0c\u7b49\u5f85\u6240\u6709\u6d88\u8d39\u8005\u540e\u5173\u95ed results\uff1b\u4e3b\u534f\u7a0b\u6301\u7eed\u6536\u96c6\u9632\u6b7b\u9501\u3002\u5047\u8bbe\u8f93\u5165\u503c*2\u4e0d\u6ea2\u51fa\uff0c\u4e1a\u52a1\u5e94\u53e6\u52a0\u6ea2\u51fa\u68c0\u6d4b\uff1b\u5b9e\u9645\u6700\u5927\u5e76\u53d1\u8fd8\u9700\u4eea\u8868\u5316\u6d4b\u8bd5\u3002");
        GoMaterials.add(linkedHashMap, "context", "package main\nimport(\"context\";\"sync\";\"time\";\"fmt\")\ntype Query func(context.Context)(string,error)\ntype Result struct{Value string;Err error}\nfunc All(ctx context.Context,queries []Query)[]Result{/*<implement>*/\n    results:=make([]Result,len(queries))\n    var group sync.WaitGroup\n    for i,query:=range queries{group.Add(1);go func(index int,q Query){defer group.Done();value,err:=q(ctx);results[index]=Result{value,err}}(i,query)}\n    group.Wait();return results\n/*</implement>*/}\nfunc Slow(ctx context.Context)(string,error){/*<implement>*/\n    timer:=time.NewTimer(time.Second);defer timer.Stop()\n    select{case <-ctx.Done():return \"\",ctx.Err();case <-timer.C:return \"ok\",nil}\n/*</implement>*/}\nfunc main(){ctx,cancel:=context.WithTimeout(context.Background(),time.Millisecond);defer cancel();results:=All(ctx,[]Query{Slow,Slow});for _,r:=range results{if r.Err==nil{panic(fmt.Sprint(results))}}}\n", "\u6bcf\u4e2a goroutine \u5199\u72ec\u7acb\u7d22\u5f15\uff0cWait \u540e\u8bfb\u53d6\uff1b\u6240\u6709\u67e5\u8be2\u5fc5\u987b\u534f\u4f5c\u54cd\u5e94 context\uff0c\u65e0\u6cd5\u5f3a\u6740\u5ffd\u89c6\u53d6\u6d88\u7684\u51fd\u6570\u3002\u5931\u8d25\u6309\u8f93\u5165\u987a\u5e8f\u6c47\u603b\u4e0d\u77ed\u8def\uff1b\u6709\u9650\u6765\u6e90\u9002\u7528\uff0c\u66f4\u591a\u6765\u6e90\u9700\u589e\u52a0\u5e76\u53d1\u4e0a\u9650\u3002go test -race \u5e94\u7531\u6d4b\u8bd5\u6587\u4ef6\u8c03\u7528 All \u9a8c\u8bc1\u3002");
        GoMaterials.add(linkedHashMap, "http", "package main\nimport(\"net/http\";\"net/http/httptest\";\"time\";\"io\";\"fmt\")\nfunc Fetch(client *http.Client,url string)(body string,err error){/*<implement>*/\n    response,err:=client.Get(url);if err!=nil{return \"\",err}\n    defer func(){if e:=response.Body.Close();e!=nil&&err==nil{err=e}}()\n    if response.StatusCode<200||response.StatusCode>=300{return \"\",fmt.Errorf(\"HTTP %d\",response.StatusCode)}\n    data,err:=io.ReadAll(io.LimitReader(response.Body,65537));if err!=nil{return \"\",err}\n    if len(data)>65536{return \"\",fmt.Errorf(\"response too large\")}\n    return string(data),nil\n/*</implement>*/}\nfunc main(){\n    server:=httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter,r *http.Request){if r.URL.Path==\"/bad\"{http.Error(w,\"bad\",500);return};if r.URL.Path==\"/slow\"{time.Sleep(100*time.Millisecond)};fmt.Fprint(w,\"ok\")}));defer server.Close()\n    client:=&http.Client{Timeout:20*time.Millisecond}\n    if text,err:=Fetch(client,server.URL);err!=nil||text!=\"ok\"{panic(\"success\")}\n    if _,err:=Fetch(client,server.URL+\"/bad\");err==nil{panic(\"status\")}\n    if _,err:=Fetch(client,server.URL+\"/slow\");err==nil{panic(\"timeout\")}\n}\n", "\u603b\u8d85\u65f6\u7531 http.Client.Timeout \u63a7\u5236\uff0c\u6210\u529f\u548c\u72b6\u6001\u5931\u8d25\u5747 defer \u5173\u95ed\u54cd\u5e94\u4f53\uff0c\u9650\u5b9a\u8bfb\u53d6\u4e0a\u9650\u3002\u79bb\u7ebf httptest \u8986\u76d6\u6b63\u5e38/500/\u5ef6\u8fdf\uff1b\u6d4b\u8bd5\u8d85\u65f6\u7559\u8db3\u88d5\u91cf\u4ee5\u907f\u514d\u6162\u673a\u5668\u8bef\u5224\u6b63\u5e38\u8bf7\u6c42\u3002");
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
        return Map.copyOf(linkedHashMap);
    }
}

