package cn.projectcoach;

final class LanguageAcceptanceCases {
    static String python(String id) {
        String body=switch(id){
            case "python-types" -> "self.assertEqual(p.total('3','0.1'),Decimal('0.3'))\nfor q,v in [('0','1'),(True,'1'),('1','NaN'),('1','Infinity'),('x','1')]:\n    with self.assertRaises(ValueError): p.total(q,v)";
            case "python-flow" -> "source=['2','','bad','-1','0']\nr=p.import_rows(source)\nself.assertEqual(r.values,(2,0))\nself.assertEqual(tuple(x[0] for x in r.errors),(3,4))\nself.assertEqual(source,['2','','bad','-1','0'])\nself.assertEqual(p.import_rows([]).values,())";
            case "python-containers" -> "c=p.Cart();c.add('book',2);c.add('book',1)\ns=c.snapshot();s['book']['count']=999\nself.assertEqual(c.snapshot()['book']['count'],3)\nself.assertEqual(p.tags([' Java ','java','','C']),['Java','C'])\nwith self.assertRaises(ValueError): c.add('book',True)";
            case "python-functions" -> "self.assertEqual(p.add_task(' a '),['a'])\nself.assertEqual(p.add_task('b'),['b'])\ns=['old'];self.assertEqual(p.add_task('new',tasks=s),['old','new']);self.assertEqual(s,['old'])\nwith self.assertRaises(ValueError): p.add_task(' ')\nwith self.assertRaises(TypeError): p.add_task('x',[])";
            case "python-classes" -> "a=p.Notice('hello');b=p.Notice('world');a.recipients.append('a')\nself.assertEqual(b.recipients,[])\ns=['x'];n=p.Notice('hello',s);s.clear();self.assertEqual(n.recipients,['x'])\nself.assertEqual(p.notify(p.Email(),a),'email:hello')\nself.assertEqual(p.notify(p.Inbox(),a),'inbox:hello')\nwith self.assertRaises(ValueError): p.Notice(' ')";
            case "python-exceptions" -> "with tempfile.TemporaryDirectory() as d:\n    f=Path(d)/'data';f.write_text('1\\nbad\\n2\\n',encoding='utf-8')\n    self.assertEqual(p.load(f),([1,2],[2]))\n    with self.assertRaises(FileNotFoundError): p.load(Path(d)/'missing')\n    f.write_bytes(b'\\xff')\n    with self.assertRaises(p.ImportFailure) as e: p.load(f)\n    self.assertIsInstance(e.exception.__cause__,UnicodeError)";
            case "python-modules" -> "import parser,service,cli\nself.assertEqual(service.total(parser.parse_quantity('3')),597)\nwith self.assertRaises(ValueError): parser.parse_quantity('0')\nwith self.assertRaises(ValueError): service.total(True)\nwith contextlib.redirect_stdout(io.StringIO()) as out: self.assertEqual(cli.main(['2']),0)\nself.assertEqual(out.getvalue().strip(),'398')\nwith self.assertRaises(SystemExit): cli.main(['-1'])";
            case "python-files" -> "with tempfile.TemporaryDirectory() as d:\n    root=Path(d);f=p.save(root,'config',{'name':'中文'})\n    self.assertEqual(p.load(f),{'name':'中文'})\n    with self.assertRaises(ValueError): p.save(root,'../escape',{})\n    with self.assertRaises(ValueError): p.save(root,'config',{'x':float('nan')})\n    self.assertEqual(p.load(f),{'name':'中文'})\n    f.write_text('[]',encoding='utf-8')\n    with self.assertRaises(ValueError): p.load(f)";
            case "python-iterators" -> "with tempfile.TemporaryDirectory() as d:\n    f=Path(d)/'log';f.write_text('ok\\nERROR a\\nERROR b\\n',encoding='utf-8')\n    self.assertEqual(list(p.matching(f,'ERROR')),['ERROR a','ERROR b'])\n    self.assertEqual(list(p.matching(f,'none')),[])\n    with contextlib.closing(p.matching(f,'ERROR')) as g: self.assertEqual(next(g),'ERROR a')\n    self.assertEqual(list(g),[])";
            case "python-decorators" -> "events=[]\n@p.timed(lambda n,t:events.append((n,t)))\ndef divide(a,b=1):\n    'doc'\n    return a/b\nself.assertEqual(divide(6,b=2),3)\nwith self.assertRaises(ZeroDivisionError): divide(1,0)\nself.assertEqual(divide.__name__,'divide');self.assertEqual(divide.__doc__,'doc')\nself.assertEqual(len(events),2);self.assertTrue(all(t>=0 for _,t in events))\n@p.timed(lambda *x:1/0)\ndef good(): return 7\nself.assertEqual(good(),7)";
            case "python-typing" -> "s=p.MemoryStore();self.assertEqual(p.greeting(s,'u'),'missing')\ns.put('u','Ada');self.assertEqual(p.greeting(s,'u'),'hello Ada')\ns.put('u','');self.assertEqual(p.greeting(s,'u'),'hello ')\nwith self.assertRaises(ValueError): s.put(' ', 'x')\nwith self.assertRaises(ValueError): s.get('')";
            case "python-testing" -> "mail=Mock();s=p.OrderService(mail)\nself.assertEqual(s.create('a@test',10),1);mail.send.assert_called_once_with('a@test',10)\nmail.send.side_effect=OSError('offline')\nwith self.assertRaises(OSError): s.create('b@test',20)\nself.assertEqual(s.orders,[('a@test',10)])\nwith self.assertRaises(ValueError): s.create('a@test',True)\nself.assertEqual(p.OrderService(Mock()).orders,[])";
            case "python-concurrency" -> "from concurrent.futures import ThreadPoolExecutor\nfrom threading import Barrier\nstock=p.Inventory(100);barrier=Barrier(20)\ndef reserve(_):\n    barrier.wait(timeout=5)\n    return stock.reserve(10)\nwith ThreadPoolExecutor(max_workers=20) as pool: wins=list(pool.map(reserve,range(20)))\nself.assertEqual(sum(wins),10);self.assertEqual(stock.remaining(),0)\nwith self.assertRaises(ValueError): stock.reserve(True)\nwith self.assertRaises(ValueError): p.Inventory(-1)";
            case "python-asyncio" -> "async def check():\n    results,peak=await p.batch([0,.05,0],2,.01)\n    self.assertEqual(results[0],0);self.assertIsInstance(results[1],TimeoutError);self.assertLessEqual(peak,2)\n    with self.assertRaises(ValueError): await p.batch([],0,1)\n    task=asyncio.create_task(p.batch([10,10],1,20));await asyncio.sleep(0);task.cancel()\n    with self.assertRaises(asyncio.CancelledError): await task\n    self.assertEqual([t for t in asyncio.all_tasks() if t is not asyncio.current_task() and not t.done()],[])\nasyncio.run(check())";
            default -> throw new IllegalArgumentException(id);
        };
        return "import unittest, tempfile, asyncio, contextlib, io\nfrom pathlib import Path\nfrom decimal import Decimal\nfrom unittest.mock import Mock\nimport practice as p\nclass Acceptance(unittest.TestCase):\n    def test_business_and_boundaries(self):\n"+body.indent(8)+"\nif __name__=='__main__': unittest.main()\n";
    }

    static String go(String id) {
        String imports="\"testing\"";
        String body=switch(id){
            case "go-types" -> "v,e:=Total(\"3\",\"199\");if e!=nil||v!=597{t.Fatal(v,e)};for _,q:=range []string{\"0\",\"-1\",\"x\"}{if _,e=Total(q,\"1\");e==nil{t.Fatal(q)}};if _,e=Total(\"9223372036854775807\",\"2\");e==nil{t.Fatal(\"overflow\")}";
            case "go-flow" -> "v,e:=Shipping([]Parcel{{\"local\",1000},{\"remote\",1001}});if e!=nil||v!=21{t.Fatal(v,e)};v,e=Shipping(nil);if e!=nil||v!=0{t.Fatal(v,e)};for _,p:=range []Parcel{{\"other\",1},{\"local\",0},{\"local\",100001}}{if _,e:=Shipping([]Parcel{p});e==nil{t.Fatal(p)}}";
            case "go-functions" -> "if v,e:=Parse(\"42\");e!=nil||v!=42{t.Fatal(v,e)};if _,e:=Parse(\"-1\");e==nil{t.Fatal(\"negative\")};f:=t.TempDir()+\"/data\";if e:=os.WriteFile(f,[]byte(\"1\\n2\\n\"),0600);e!=nil{t.Fatal(e)};if v,e:=Import(f);e!=nil||v!=3{t.Fatal(v,e)};os.WriteFile(f,[]byte(\"1\\nx\\n\"),0600);if _,e:=Import(f);e==nil{t.Fatal(\"bad line\")};if _,e:=Import(f+\"missing\");e==nil{t.Fatal(\"missing\")}";
            case "go-slices" -> "var b Batch;if len(b.Snapshot())!=0{t.Fatal(\"empty\")};b.Add(\"a\");s:=b.Snapshot();s[0]=\"x\";for i:=0;i<100;i++{b.Add(\"b\")};if b.Snapshot()[0]!=\"a\"||len(b.Snapshot())!=101{t.Fatal(\"alias/growth\")}";
            case "go-maps" -> "var c Cart;if len(c.Lines())!=0{t.Fatal(\"empty\")};for _,x:=range []Line{{\"b\",2},{\"a\",1},{\"b\",3}}{if e:=c.Add(x.ID,x.Count);e!=nil{t.Fatal(e)}};s:=c.Lines();if len(s)!=2||s[0].ID!=\"a\"||s[1].Count!=5{t.Fatal(s)};if c.Add(\"\",1)==nil||c.Add(\"a\",0)==nil{t.Fatal(\"invalid\")}";
            case "go-interfaces" -> "var s MemoryStore;var store Store=&s;if e:=store.Put(Contact{\"1\",\"A\"});e!=nil{t.Fatal(e)};if e:=Rename(store,\"1\",\"B\");e!=nil{t.Fatal(e)};c,e:=store.Get(\"1\");if e!=nil||c.Name!=\"B\"{t.Fatal(c,e)};if _,e=store.Get(\"missing\");!errors.Is(e,ErrMissing){t.Fatal(e)};var pointer *MemoryStore;var typed Store=pointer;if typed.Put(Contact{\"1\",\"A\"})==nil{t.Fatal(\"typed nil\")}";
            case "go-errors" -> "if _,e:=Lookup(Repository{},\"x\");!errors.Is(e,ErrNotFound){t.Fatal(e)};v,e:=Lookup(Repository{data:map[string]string{\"x\":\"ok\"}},\"x\");if e!=nil||v!=\"ok\"{t.Fatal(v,e)};if errors.Is(errors.New(\"not found\"),ErrNotFound){t.Fatal(\"sentinel identity\")}";
            case "go-packages" -> "var s Memory;var store Store=&s;if e:=store.Put(Contact{\"1\",\"A\"});e!=nil{t.Fatal(e)};v,e:=store.Get(\"1\");if e!=nil||v.Name!=\"A\"{t.Fatal(v,e)};if store.Put(Contact{})==nil{t.Fatal(\"invalid\")};if _,e=store.Get(\"missing\");e==nil{t.Fatal(\"missing\")}";
            case "go-io" -> "f:=t.TempDir()+\"/config\";for _,tc:=range []struct{json string;bad bool}{{`{\"name\":\"ok\",\"port\":80}`,false},{`{\"name\":\"\",\"port\":80}`,true},{`{\"name\":\"ok\",\"port\":0}`,true},{`{\"name\":\"ok\",\"port\":80,\"extra\":1}`,true},{`{\"name\":\"ok\",\"port\":80} {}`,true}}{os.WriteFile(f,[]byte(tc.json),0600);v,e:=Load(f);if (e!=nil)!=tc.bad{t.Fatal(tc,v,e)}};if _,e:=Load(f+\"missing\");e==nil{t.Fatal(\"missing\")}";
            case "go-testing" -> "for _,tc:=range []struct{x int64;y int}{{0,0},{30,0},{31,5},{90,5},{91,10},{9223372036854775807,30}}{v,e:=Fee(tc.x);if e!=nil||v!=tc.y{t.Fatal(tc,v,e)}};if _,e:=Fee(-1);e==nil{t.Fatal(\"negative\")}";
            case "go-goroutines" -> "v,e:=Process([]int{3,1,5},2);if e!=nil||len(v)!=3{t.Fatal(v,e)};for i,w:=range []int{6,2,10}{if v[i].Index!=i||v[i].Value!=w{t.Fatal(v)}};v,e=Process(nil,2);if e!=nil||len(v)!=0{t.Fatal(v,e)};if _,e:=Process(nil,0);e==nil{t.Fatal(\"workers\")}";
            case "go-context" -> "ctx,cancel:=context.WithCancel(context.Background());cancel();v:=All(ctx,[]Query{Slow,Slow});if len(v)!=2{t.Fatal(v)};for _,r:=range v{if !errors.Is(r.Err,context.Canceled){t.Fatal(r.Err)}};if len(All(ctx,nil))!=0{t.Fatal(\"empty\")};v=All(context.Background(),[]Query{func(context.Context)(string,error){return \"ok\",nil}});if v[0].Value!=\"ok\"||v[0].Err!=nil{t.Fatal(v)}";
            case "go-http" -> "s:=httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter,r *http.Request){if r.URL.Path==\"/bad\"{w.WriteHeader(500);return};if r.URL.Path==\"/large\"{w.Write(make([]byte,65537));return};w.Write([]byte(\"ok\"))}));defer s.Close();c:=s.Client();v,e:=Fetch(c,s.URL);if e!=nil||v!=\"ok\"{t.Fatal(v,e)};for _,path:=range []string{\"/bad\",\"/large\"}{if _,e:=Fetch(c,s.URL+path);e==nil{t.Fatal(path)}}";
            default -> throw new IllegalArgumentException(id);
        };
        if(id.equals("go-functions")||id.equals("go-io"))imports+=";\"os\"";
        if(id.equals("go-interfaces")||id.equals("go-errors")||id.equals("go-context"))imports+=";\"errors\"";
        if(id.equals("go-context"))imports+=";\"context\"";
        if(id.equals("go-http"))imports+=";\"net/http\";\"net/http/httptest\"";
        return "package main\nimport ("+imports+")\nfunc TestAcceptance(t *testing.T){"+body+"}\n";
    }

    static String goStore() {
        return """
package store_test
import (
    "testing"
    "example.com/practice/domain"
    "example.com/practice/store"
)
func TestAcceptanceStore(t *testing.T) {
    var memory store.Memory
    var target domain.Store = &memory
    if err := target.Put(domain.Contact{ID:"1", Name:"Ada"}); err != nil { t.Fatal(err) }
    value, err := target.Get("1")
    if err != nil || value.ID != "1" || value.Name != "Ada" { t.Fatal(value, err) }
    if err := target.Put(domain.Contact{ID:"1", Name:"Grace"}); err != nil { t.Fatal(err) }
    value, err = target.Get("1")
    if err != nil || value.Name != "Grace" { t.Fatal(value, err) }
    for _, invalid := range []domain.Contact{{}, {ID:"2"}, {Name:"missing ID"}} {
        if err := target.Put(invalid); err == nil { t.Fatal("invalid contact accepted", invalid) }
    }
    if _, err := target.Get("missing"); err == nil { t.Fatal("missing contact accepted") }
}
""";
    }

    static String c(String id) {
        String body=switch(id){
            case "c-types-basic" -> "int64_t v=7;assert(total(\"3\",\"199\",&v)==0&&v==597);assert(total(\"0\",\"1\",&v)==1&&v==597);assert(total(\"9223372036854775807\",\"2\",&v)==2&&v==597);assert(total(\"1x\",\"1\",&v)==1);assert(total(\"1\",\"1\",NULL)==1);";
            case "c-flow-basic" -> "Record r[]={{'A',2},{'B',3}};int64_t v=7;assert(summarize(r,2,&v)==0&&v==34);assert(summarize(NULL,0,&v)==0&&v==0);v=9;Record bad[]={{'X',1}};assert(summarize(bad,1,&v)==1&&v==9);assert(summarize(NULL,1,&v)==1);";
            case "c-arrays-basic" -> "char s[4]={0};assert(copy_field(s,4,\"abc\")==0&&!strcmp(s,\"abc\"));assert(copy_field(s,4,\"abcd\")==1&&s[0]==0);assert(copy_field(s,1,\"\")==0);assert(copy_field(s,0,\"a\")==2);assert(copy_field(s,4,NULL)==2&&s[0]==0);";
            case "c-functions-basic" -> "int v=99;assert(parse_int(\"42\",&v)==0&&v==42);assert(parse_int(\"bad\",&v)==1&&v==42);assert(parse_int(\"99999999999999999999999\",&v)==2&&v==42);assert(parse_int(NULL,&v)==3);assert(parse_int(\"1\",NULL)==3);";
            case "c-struct-basic" -> "Order o={1,PENDING};assert(transition(&o,PAID)==0&&o.status==PAID);assert(transition(&o,CANCELLED)==3&&o.status==PAID);o.status=PENDING;assert(transition(&o,CANCELLED)==0);o.status=(Status)99;assert(transition(&o,PAID)==2);assert(transition(NULL,PAID)==1);";
            case "c-preprocessor-basic" -> "int a=30;assert(fee(a++)==0&&a==31);assert(fee(31)==5);assert(fee(90)==5);assert(fee(91)==10);assert(fee(2147483647)==30);assert(fee(-1)==-1);";
            case "c-errors-basic" -> "Reader io={fake_open,fake_next,fake_failed,fake_close};size_t v=8;opened=0;assert(count_bytes(&io,\"x\",&v)==OPEN_FAILED&&v==8);opened=1;closed=0;bad=1;assert(count_bytes(&io,\"x\",&v)==READ_FAILED&&closed==1&&v==8);bad=0;assert(count_bytes(&io,\"x\",&v)==READ_OK&&v==0&&closed==2);assert(count_bytes(NULL,\"x\",&v)==BAD_ARGUMENT);";
            case "c-pointers" -> "Book b={0};for(int i=0;i<100;i++)assert(add(&b,\"Alice\")==0);assert(b.count==100&&!strcmp(b.data[0].name,\"Alice\"));assert(add(&b,\"\")==1&&b.count==100);char big[65];memset(big,'x',64);big[64]=0;assert(add(&b,big)==1);release(&b);assert(!b.data&&!b.count&&!b.capacity);release(&b);release(NULL);";
            case "c-files" -> "Contact a={\"Alice\",\"123\"},b={0};assert(save(\"roundtrip.tmp\",&a)==0);assert(load(\"roundtrip.tmp\",&b)==0&&!strcmp(b.name,\"Alice\")&&!strcmp(b.phone,\"123\"));a.name[0]='|';assert(save(\"roundtrip.tmp\",&a)==1);assert(load(\"nonexistent-coach-file\",&b)==2);FILE *f=fopen(\"roundtrip.tmp\",\"w\");assert(f);fputs(\"bad\\n\",f);fclose(f);assert(load(\"roundtrip.tmp\",&b)==1&&!strcmp(b.name,\"Alice\"));remove(\"roundtrip.tmp\");";
            case "legacy-2" -> "int ok=7;assert(reserve(0,&ok)==-1);assert(reserve(1,NULL)==-1);pthread_t t[16];Worker w[16]={{0}};for(int i=0;i<16;i++)assert(pthread_create(&t[i],NULL,work,&w[i])==0);int sum=0;for(int i=0;i<16;i++){assert(pthread_join(t[i],NULL)==0);assert(w[i].error==0);sum+=w[i].success;}assert(sum==100&&stock==0);assert(reserve(1,&ok)==0&&!ok);";
            case "legacy-3" -> "assert(atomic_load(&counter)==0);pthread_t t[16];for(int i=0;i<16;i++)assert(pthread_create(&t[i],NULL,worker,NULL)==0);for(int i=0;i<16;i++)assert(pthread_join(t[i],NULL)==0);assert(atomic_load(&counter)==160000);increment();assert(atomic_load(&counter)==160001);";
            default -> throw new IllegalArgumentException(id);
        };
        String include=id.equals("c-preprocessor-basic")?"#include \"fee.h\"\n#include \"fee.h\"\n":"#define main learner_main\n#include \"main.c\"\n#undef main\n";
        return "#include <assert.h>\n#include <stddef.h>\n#include <string.h>\n"+include+"int main(void){"+body+"return 0;}\n";
    }
}
