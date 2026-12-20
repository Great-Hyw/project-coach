/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CMaterials {
    private CMaterials() {
    }

    private static void add(Map<String, ExerciseMaterial> map, String string, String string2, String string3) {
        map.put(string, new ExerciseMaterial("main.c", string2, string3));
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        CMaterials.add(linkedHashMap, "c-types-basic", "#include <stdio.h>\n#include <stdlib.h>\n#include <stdint.h>\n#include <inttypes.h>\n#include <errno.h>\n#include <ctype.h>\n#include <assert.h>\n/* \u6210\u529f\u8fd4\u56de0\uff1b\u683c\u5f0f/\u8303\u56f4\u9519\u8bef1\uff1b\u4e58\u6cd5\u6ea2\u51fa2\uff1b\u5931\u8d25\u4e0d\u5199\u8f93\u51fa\u3002 */\nint parse_nonnegative(const char *text, int64_t *out) {/*<implement>*/\n    if (!text || !out || !*text) return 1;\n    const char *p=text; while (isspace((unsigned char)*p)) p++;\n    if (*p=='-') return 1;\n    errno=0; char *end; intmax_t value=strtoimax(text,&end,10);\n    if (errno==ERANGE || end==text || *end || value<0 || value>INT64_MAX) return 1;\n    *out=(int64_t)value; return 0;\n/*</implement>*/}\nint total(const char *quantity,const char *unit,int64_t *out) {/*<implement>*/\n    int64_t q,p;\n    if (!out || parse_nonnegative(quantity,&q) || parse_nonnegative(unit,&p) || q==0) return 1;\n    if (p && q>INT64_MAX/p) return 2;\n    *out=q*p; return 0;\n/*</implement>*/}\nint main(void) {int64_t value=7;assert(total(\"3\",\"199\",&value)==0 && value==597);assert(total(\"9223372036854775807\",\"2\",&value)==2 && value==597);return 0;}\n", "C11: cc -std=c11 -Wall -Wextra main.c -o practice\u3002\u5148\u8f6c\u6362\u4e0e\u68c0\u67e5\u8303\u56f4\uff0c\u518d\u4e58\uff1b\u4e0d\u6df7\u7528\u8d1f\u6570\u4e0e\u65e0\u7b26\u53f7\u6bd4\u8f83\u3002\u63a5\u53d7\u524d\u5bfc\u7a7a\u683c/\u52a0\u53f7\uff0c\u4e0d\u63a5\u53d7\u5c3e\u968f\u5b57\u7b26\uff0c\u8f93\u51fa\u53ea\u5728\u6210\u529f\u65f6\u66f4\u65b0\u3002");
        CMaterials.add(linkedHashMap, "c-flow-basic", "#include <stddef.h>\n#include <stdint.h>\n#include <assert.h>\ntypedef struct {char type; int units;} Record;\n/* A\u6bcf\u5355\u4f4d5\u5206\uff0cB\u6bcf\u5355\u4f4d8\u5206\uff1b\u975e\u8d1f\u5355\u4f4d\u3002 */\nint subtotal(Record row,int64_t *out) {/*<implement>*/\n    if (!out || row.units<0) return 1;\n    int rate;\n    switch(row.type) {case 'A':rate=5;break;case 'B':rate=8;break;default:return 1;}\n    if ((int64_t)row.units>INT64_MAX/rate) return 2;\n    *out=(int64_t)row.units*rate;return 0;\n/*</implement>*/}\nint summarize(const Record *rows,size_t count,int64_t *out) {/*<implement>*/\n    if (!out || (!rows && count)) return 1;\n    int64_t sum=0;\n    for(size_t i=0;i<count;i++){int64_t value;int result=subtotal(rows[i],&value);if(result)return result;if(sum>INT64_MAX-value)return 2;sum+=value;}\n    *out=sum;return 0;\n/*</implement>*/}\nint main(void){Record rows[]={{'A',2},{'B',3}};int64_t value;assert(summarize(rows,2,&value)==0 && value==34);assert(summarize(NULL,0,&value)==0 && value==0);return 0;}\n", "\u7eaf\u51fd\u6570\u62c6\u5206\u5355\u6761\u89c4\u5219\u4e0e\u904d\u5386\uff0c\u5931\u8d25\u4e0d\u8986\u76d6\u8c03\u7528\u65b9\u8f93\u51fa\u3002\u8fd4\u56de\u78011\u8868\u793a\u53c2\u6570\u6216\u7c7b\u578b\u9519\u8bef\uff0c2\u8868\u793a\u8303\u56f4\u6ea2\u51fa\uff1b\u7a7a\u6279\u6b21\u5141\u8bb8 NULL\u3002");
        CMaterials.add(linkedHashMap, "c-arrays-basic", "#include <stddef.h>\n#include <string.h>\n#include <assert.h>\n/* \u8fd4\u56de0\u5b8c\u6574\u590d\u5236\uff0c1\u8d85\u957f\u4e14\u8f93\u51fa\u7a7a\u4e32\uff0c2\u53c2\u6570\u9519\u8bef\uff1bcapacity>0 \u65f6\u4fdd\u8bc1\u7ec8\u6b62\u3002 */\nint copy_field(char *target,size_t capacity,const char *source) {/*<implement>*/\n    if (!target || capacity==0) return 2;\n    target[0]='\\0';\n    if (!source) return 2;\n    size_t length=strlen(source);\n    if(length>=capacity)return 1;\n    memcpy(target,source,length+1);return 0;\n/*</implement>*/}\nint main(void){char buf[4];assert(copy_field(buf,sizeof buf,\"abc\")==0 && strcmp(buf,\"abc\")==0);assert(copy_field(buf,sizeof buf,\"abcd\")==1 && buf[0]=='\\0');assert(copy_field(buf,sizeof buf,\"\")==0);return 0;}\n", "\u660e\u786e\u62d2\u7edd\u800c\u975e\u9759\u9ed8\u622a\u65ad\uff0c\u5bb9\u91cf\u5305\u542b\u7ec8\u6b62\u7b26\uff1bsource \u5fc5\u987b\u662f\u6709\u6548\u7ec8\u6b62\u5b57\u7b26\u4e32\uff0c\u4e14\u4e0d\u4e0e target \u91cd\u53e0\u3002\u8be5\u51fd\u6570\u4e0d\u80fd\u68c0\u67e5\u4efb\u610f\u65e0\u6548\u6307\u9488\uff0c\u8c03\u7528\u65b9\u4ecd\u8d1f\u8d23\u5185\u5b58\u6709\u6548\u6027\u3002");
        CMaterials.add(linkedHashMap, "c-functions-basic", "#include <stdlib.h>\n#include <errno.h>\n#include <limits.h>\n#include <assert.h>\n/* \u5934\u6587\u4ef6\u5951\u7ea6\uff1a\u6210\u529f0\uff0c\u683c\u5f0f1\uff0c\u8303\u56f42\uff0c\u53c2\u65703\uff1b\u5931\u8d25\u4e0d\u66f4\u65b0out\u3002 */\nint parse_int(const char *text,int *out);\nint parse_int(const char *text,int *out) {/*<implement>*/\n    if(!text || !out)return 3;\n    char *end;errno=0;long value=strtol(text,&end,10);\n    if(end==text || *end)return 1;\n    if(errno==ERANGE || value<INT_MIN || value>INT_MAX)return 2;\n    *out=(int)value;return 0;\n/*</implement>*/}\nint main(void){int value=99;assert(parse_int(\"42\",&value)==0 && value==42);assert(parse_int(\"bad\",&value)==1 && value==42);assert(parse_int(NULL,&value)==3);return 0;}\n", "const \u8f93\u5165+\u8f93\u51fa\u53c2\u6570\u8868\u8fbe\u5951\u7ea6\uff0cstrtol \u7684 end \u4e0e errno \u90fd\u9700\u68c0\u67e5\u3002\u6b63\u5f0f\u591a\u6587\u4ef6\u7ec3\u4e60\u5e94\u628a\u58f0\u660e\u653e parser.h\uff0c\u672c\u6bb5\u4fdd\u7559\u58f0\u660e\u4f9b\u6bd4\u5bf9\u3002");
        CMaterials.add(linkedHashMap, "c-struct-basic", "#include <assert.h>\n#include <stddef.h>\ntypedef enum {PENDING,PAID,CANCELLED} Status;\ntypedef struct {int id;Status status;} Order;\n/* \u4ec5PENDING\u53ef\u8f6cPAID/CANCELLED\uff0c\u5176\u4ed6\u8f6c\u6362\u62d2\u7edd\u5e76\u4fdd\u7559\u72b6\u6001\u3002 */\nint transition(Order *order,Status target) {/*<implement>*/\n    if(!order || order->id<=0)return 1;\n    if(order->status!=PENDING && order->status!=PAID && order->status!=CANCELLED)return 2;\n    if(target!=PENDING && target!=PAID && target!=CANCELLED)return 2;\n    if(order->status!=PENDING || target==PENDING)return 3;\n    order->status=target;return 0;\n/*</implement>*/}\nint main(void){Order o={1,PENDING};assert(transition(&o,CANCELLED)==0);assert(transition(&o,PAID)==3 && o.status==CANCELLED);o.status=(Status)99;assert(transition(&o,PAID)==2);return 0;}\n", "\u679a\u4e3e\u5e76\u4e0d\u80fd\u963b\u6b62\u5f3a\u5236\u8f6c\u6362\u4ea7\u751f\u672a\u77e5\u503c\uff0c\u56e0\u6b64\u663e\u5f0f\u6821\u9a8c\uff1b\u9519\u8bef\u7801\u533a\u5206\u53c2\u6570/\u672a\u77e5\u72b6\u6001/\u975e\u6cd5\u8f6c\u6362\u3002\u4e0d\u628a\u91cd\u590d\u652f\u4ed8\u9ed8\u8ba4\u4e3a\u6210\u529f\u3002");
        CMaterials.add(linkedHashMap, "c-preprocessor-basic", "#include \"fee.h\"\n#include \"fee.h\"\n#include <assert.h>\nint main(void){/*<implement>*/\n    assert(fee(30)==0);assert(fee(91)==10);assert(fee(-1)==-1);return 0;\n/*</implement>*/}\n", "\u51fd\u6570\u907f\u514d\u5b8f\u53c2\u6570\u91cd\u590d\u6c42\u503c\u3002\u6b63\u5f0f\u9898\u76ee\u8fd8\u9700 fee.h/fee.c/main.c \u4e09\u4e2a\u6587\u4ef6\u5e76\u9a8c\u8bc1\u91cd\u590d\u5305\u542b\uff0c\u540e\u7eed\u591a\u6587\u4ef6\u6750\u6599\u8865\u9f50\uff0c\u4e0d\u80fd\u628a\u5355\u6587\u4ef6 guard \u5f53\u5b8c\u6574\u94fe\u63a5\u9a8c\u8bc1\u3002");
        CMaterials.add(linkedHashMap, "c-errors-basic", "#include <stdio.h>\n#include <assert.h>\ntypedef enum {READ_OK,OPEN_FAILED,READ_FAILED,CLOSE_FAILED,BAD_ARGUMENT} Result;\ntypedef struct {void *(*open)(const char*);int (*next)(void*);int (*failed)(void*);int (*close)(void*);} Reader;\n/* next \u8fd4\u56de\u5b57\u8282\u6216EOF\uff1bfailed\u533a\u5206EOF\u548c\u8bfb\u9519\uff0c\u4fbf\u4e8e\u79bb\u7ebf\u6545\u969c\u6ce8\u5165\u3002 */\nResult count_bytes(const Reader *io,const char *path,size_t *out) {/*<implement>*/\n    if(!io||!path||!out||!io->open||!io->next||!io->failed||!io->close)return BAD_ARGUMENT;\n    void *stream=io->open(path);if(!stream)return OPEN_FAILED;\n    size_t count=0;Result result=READ_OK;\n    while(io->next(stream)!=EOF){if(count==(size_t)-1){result=READ_FAILED;break;}count++;}\n    if(io->failed(stream))result=READ_FAILED;\n    if(io->close(stream)!=0 && result==READ_OK)result=CLOSE_FAILED;\n    if(result==READ_OK)*out=count;\n    return result;\n/*</implement>*/}\nstatic int opened,closed,bad;\nstatic void *fake_open(const char *p){(void)p;return opened?&opened:NULL;}\nstatic int fake_next(void *p){(void)p;return EOF;}\nstatic int fake_failed(void *p){(void)p;return bad;}\nstatic int fake_close(void *p){(void)p;closed++;return 0;}\nint main(void){Reader io={fake_open,fake_next,fake_failed,fake_close};size_t n=7;assert(count_bytes(&io,\"x\",&n)==OPEN_FAILED && n==7);opened=1;bad=1;assert(count_bytes(&io,\"x\",&n)==READ_FAILED && closed==1 && n==7);bad=0;assert(count_bytes(&io,\"x\",&n)==READ_OK && n==0 && closed==2);return 0;}\n", "\u4f9d\u8d56\u51fd\u6570\u6307\u9488\u6ce8\u5165\u6253\u5f00/\u8bfb\u53d6\u6545\u969c\uff0c\u83b7\u53d6\u8d44\u6e90\u540e\u59cb\u7ec8\u5173\u95ed\uff0c\u8bfb\u53d6\u9519\u8bef\u4f18\u5148\u4e8e\u5173\u95ed\u9519\u8bef\uff1b\u4e0d\u8c03\u7528 exit\u3002\u751f\u4ea7\u9002\u914d\u5668\u7528 fopen/fgetc/ferror/fclose\uff0c\u6d4b\u8bd5\u4e0d\u7528\u771f\u5b9e\u6743\u9650\u6545\u969c\u3002");
        CMaterials.add(linkedHashMap, "c-pointers", "#include <stdlib.h>\n#include <stdint.h>\n#include <string.h>\n#include <assert.h>\ntypedef struct{char name[64];} Contact;\ntypedef struct{Contact *data;size_t count,capacity;} Book;\nint add(Book *book,const char *name) {/*<implement>*/\n    if(!book||!name||!*name||strlen(name)>=64)return 1;\n    if(book->count==book->capacity){\n        size_t next=book->capacity?book->capacity:4;\n        if(book->capacity){if(next>SIZE_MAX/2)return 2;next*=2;}\n        if(next>SIZE_MAX/sizeof(Contact))return 2;\n        Contact *grown=realloc(book->data,next*sizeof(Contact));\n        if(!grown)return 2;\n        book->data=grown;book->capacity=next;\n    }\n    strcpy(book->data[book->count++].name,name);return 0;\n/*</implement>*/}\nvoid release(Book *book) {/*<implement>*/\n    if(book){free(book->data);book->data=NULL;book->count=book->capacity=0;}\n/*</implement>*/}\nint main(void){Book b={0};for(int i=0;i<100;i++)assert(add(&b,\"Alice\")==0);assert(b.count==100 && strcmp(b.data[0].name,\"Alice\")==0);release(&b);release(&b);return 0;}\n", "realloc \u7528\u4e34\u65f6\u6307\u9488\uff0c\u5931\u8d25\u4fdd\u7559\u539f\u6570\u636e\uff1b\u5bb9\u91cf\u52a0\u500d\u524d\u68c0\u67e5 size_t \u6ea2\u51fa\uff0cfree \u540e\u5f52\u96f6\u4f7f\u91cd\u590d release \u5b89\u5168\u3002Book \u5fc5\u987b\u96f6\u521d\u59cb\u5316\u4e14\u72ec\u5360 data\uff0c\u4e0d\u80fd\u6309\u503c\u590d\u5236\u540e\u5206\u522b\u91ca\u653e\uff1b\u5e94\u8ffd\u52a0\u5206\u914d\u5668\u6ce8\u5165\u6545\u969c\u6d4b\u8bd5\u3002");
        CMaterials.add(linkedHashMap, "c-files", "#include <stdio.h>\n#include <string.h>\n#include <assert.h>\ntypedef struct{char name[64];char phone[32];} Contact;\n/* \u5355\u884cname|phone\uff0c\u4e0d\u652f\u6301\u5b57\u6bb5\u5185\u6362\u884c\u6216\u7ad6\u7ebf\u3002\u8fd4\u56de0\u6210\u529f1\u683c\u5f0f2IO\u3002 */\nint save(const char *path,const Contact *contact) {/*<implement>*/\n    if(!path||!contact)return 1;\n    if(!memchr(contact->name,0,sizeof contact->name)||!memchr(contact->phone,0,sizeof contact->phone))return 1;\n    if(!contact->name[0]||!contact->phone[0]||strpbrk(contact->name,\"|\\r\\n\")||strpbrk(contact->phone,\"|\\r\\n\"))return 1;\n    FILE *file=fopen(path,\"w\");if(!file)return 2;\n    int result=fprintf(file,\"%s|%s\\n\",contact->name,contact->phone)<0?2:0;\n    if(fclose(file)!=0)result=2;return result;\n/*</implement>*/}\nint load(const char *path,Contact *out) {/*<implement>*/\n    if(!path||!out)return 1;\n    FILE *file=fopen(path,\"r\");if(!file)return 2;\n    char line[128];int result=0;Contact temp={0};\n    if(!fgets(line,sizeof line,file))result=ferror(file)?2:1;\n    else {\n        char *newline=strchr(line,'\\n');if(newline)*newline=0;\n        char *separator=strchr(line,'|');\n        if(!separator || strchr(separator+1,'|'))result=1;\n        else {*separator=0;size_t a=strlen(line),b=strlen(separator+1);if(!a||a>=sizeof temp.name||!b||b>=sizeof temp.phone)result=1;else {memcpy(temp.name,line,a+1);memcpy(temp.phone,separator+1,b+1);}}\n        if(fgetc(file)!=EOF)result=1;\n        if(ferror(file))result=2;\n    }\n    if(fclose(file)!=0)result=2;\n    if(!result)*out=temp;return result;\n/*</implement>*/}\nint main(int argc,char **argv){if(argc!=2){puts(\"\u63d0\u4f9b\u7ec3\u4e60\u4e34\u65f6\u6587\u4ef6\u8def\u5f84\u7528\u4e8e\u5f80\u8fd4\u6d4b\u8bd5\");return 0;}Contact a={\"Alice\",\"123\"},b;assert(save(argv[1],&a)==0);assert(load(argv[1],&b)==0 && strcmp(a.name,b.name)==0);return 0;}\n", "\u6587\u672c\u683c\u5f0f\u4e0d\u76f4\u63a5\u5e8f\u5217\u5316\u5185\u5b58\u7ed3\u6784\uff1b\u5148\u9a8c\u8bc1\u957f\u5ea6\uff0c\u518d\u590d\u5236\uff0c\u5931\u8d25\u4e0d\u66f4\u65b0\u8f93\u51fa\u3002\u6b64\u5355\u8054\u7cfb\u4eba\u793a\u4f8b\u62d2\u7edd\u989d\u5916\u884c\uff0c\u6279\u91cf\u5bfc\u5165\u5e94\u6269\u5c55\u4e3a\u9010\u884c\u9519\u8bef\u62a5\u544a\uff1b\u4fdd\u5b58\u76f4\u63a5\u8986\u76d6\uff0c\u4e0d\u627f\u8bfa\u539f\u5b50\u66ff\u6362\u3002");
        CMaterials.add(linkedHashMap, "legacy-2", "#include <pthread.h>\n#include <stdio.h>\n#include <assert.h>\nstatic pthread_mutex_t mutex=PTHREAD_MUTEX_INITIALIZER;\nstatic int stock=100;\ntypedef struct {int success,error;} Worker;\n/* 0\u6b63\u5e38\uff0c\u975e\u96f6pthread\u9519\u8bef\uff1b\u975e\u6cd5count\u8fd4\u56de-1\u3002 */\nint reserve(int count,int *success) {/*<implement>*/\n    if(count<=0||!success)return -1;\n    int rc=pthread_mutex_lock(&mutex);if(rc)return rc;\n    *success=stock>=count;\n    if(*success)stock-=count;\n    return pthread_mutex_unlock(&mutex);\n/*</implement>*/}\nstatic void *work(void *argument){Worker *w=argument;for(int i=0;i<10;i++){int ok=0;int rc=reserve(1,&ok);if(rc){w->error=rc;break;}w->success+=ok;}return NULL;}\nint main(void){\n    pthread_t threads[16];Worker results[16]={{0}};int made=0,failed=0;\n    for(int i=0;i<16;i++){int rc=pthread_create(&threads[i],NULL,work,&results[i]);if(rc){failed=1;break;}made++;}\n    for(int i=0;i<made;i++){if(pthread_join(threads[i],NULL)!=0){/* \u4e0d\u9500\u6bc1\u53ef\u80fd\u4ecd\u5728\u4f7f\u7528\u7684\u9501 */return 2;}}\n    int successes=0;for(int i=0;i<made;i++){successes+=results[i].success;if(results[i].error)failed=1;}\n    assert(stock>=0 && successes==100-stock);if(!failed)assert(successes==100);\n    if(pthread_mutex_destroy(&mutex)!=0)return 3;\n    return failed?1:0;\n}\n", "cc -std=c11 -Wall -Wextra -pthread main.c -o practice\uff1bTSan \u53e6\u52a0 -fsanitize=thread -g\u3002\u521b\u5efa\u5931\u8d25\u4ecd join \u5df2\u521b\u5efa\u7ebf\u7a0b\uff0c\u5168\u90e8\u5b8c\u6210\u624d\u8bfb\u7ed3\u679c/\u9500\u6bc1\u9501\u3002pthread \u8fd4\u56de\u9519\u8bef\u7801\u4e0d\u662f errno\uff1b\u4e0d\u80fd\u628a volatile \u4f5c\u4e3a\u4e92\u65a5\u3002");
        CMaterials.add(linkedHashMap, "legacy-3", "#include <stdatomic.h>\n#include <pthread.h>\n#include <assert.h>\nstatic atomic_int counter=ATOMIC_VAR_INIT(0);\nstatic void increment(void) {/*<implement>*/\n    atomic_fetch_add_explicit(&counter,1,memory_order_relaxed);\n/*</implement>*/}\nstatic void *worker(void *unused){(void)unused;for(int i=0;i<10000;i++)increment();return NULL;}\nint main(void){pthread_t threads[16];int count=0,failed=0;for(int i=0;i<16;i++){if(pthread_create(&threads[i],NULL,worker,NULL)!=0){failed=1;break;}count++;}for(int i=0;i<count;i++){if(pthread_join(threads[i],NULL)!=0)return 2;}assert(atomic_load_explicit(&counter,memory_order_relaxed)==count*10000);return failed?1:0;}\n", "relaxed \u4fdd\u8bc1\u8ba1\u6570\u539f\u5b50\u6027\u4f46\u4e0d\u53d1\u5e03\u5176\u4ed6\u5185\u5b58\uff0cjoin \u4e4b\u540e\u8bfb\u53d6\u6700\u7ec8\u8ba1\u6570\u3002cc -std=c11 -pthread main.c\uff1b\u67d0\u4e9b\u5e73\u53f0\u9700 -latomic\u3002\u5e94\u53e6\u5916\u8fd0\u884c TSan\uff0c\u4e0d\u80fd\u7528\u9759\u6001\u5173\u952e\u5b57\u5339\u914d\u66ff\u4ee3\u7ade\u4e89\u8bc1\u636e\u3002");
        linkedHashMap.put("c-adv-reverse", new ExerciseMaterial("main.c", """
static void reverse_range(char *s, int left, int right) {
    while (left < right) {
        char t = s[left];
        s[left++] = s[right];
        s[right--] = t;
    }
}

void reverse_words(char *s) {
    /*<implement>*/
    if (s == NULL) {
        return;
    }
    int len = (int)strlen(s);
    int start = 0;
    while (start < len && s[start] == ' ') {
        start++;
    }
    int end = len;
    while (end > start && s[end - 1] == ' ') {
        end--;
    }
    if (start > 0) {
        memmove(s, s + start, (size_t)(end - start));
    }
    len = end - start;
    s[len] = '\\0';
    reverse_range(s, 0, len - 1);
    int word = 0;
    for (int i = 0; i <= len; i++) {
        if (s[i] == ' ' || s[i] == '\\0') {
            reverse_range(s, word, i - 1);
            word = i + 1;
        }
    }
    /*</implement>*/
}

int rotate_left(int *a, int n, int k) {
    /*<implement>*/
    if (a == NULL || n <= 0) {
        return -1;
    }
    k %= n;
    if (k < 0) {
        k += n;
    }
    for (int i = 0; i < k / 2; i++) {
        int t = a[i];
        a[i] = a[k - 1 - i];
        a[k - 1 - i] = t;
    }
    for (int i = k, j = n - 1; i < j; i++, j--) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
    for (int i = 0, j = n - 1; i < j; i++, j--) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
    return 0;
    /*</implement>*/
}
""", "`reverse_words` 先去掉首尾空白，再整体反转字符串，然后逐个单词反转回来，全程原地操作。`rotate_left` 用三次逆序法：先反转前 k 个，再反转剩余部分，最后整体反转，空间 O(1)。k 先取模以处理 k>=n。"));
        linkedHashMap.put("c-adv-hash", new ExerciseMaterial("main.c", """
#include <stdlib.h>
#include <stdio.h>
#include <string.h>

typedef struct HM HashMap;
void hm_init(HashMap *m, int capacity);
int hm_put(HashMap *m, const char *key, int value);
int hm_get(HashMap *m, const char *key, int *out);
int hm_remove(HashMap *m, const char *key);
void hm_free(HashMap *m);

typedef struct { char *key; int value; int state; } HmEntry;
struct HM { HmEntry *entries; int size; int used; int live; };

static unsigned long hm_hash(const char *s) {
    unsigned long h = 1469598103934665603UL;
    while (*s) { h ^= (unsigned char)*s++; h *= 1099511628211UL; }
    return h;
}

void hm_init(HashMap *m, int capacity) {
    int size = 8;
    while (size < capacity) size <<= 1;
    m->entries = calloc((size_t)size, sizeof(HmEntry));
    m->size = size;
    m->used = 0;
    m->live = 0;
}

static int hm_find(HashMap *m, const char *key, int *found) {
    unsigned long mask = (unsigned long)(m->size - 1);
    unsigned long idx = hm_hash(key) & mask;
    int first_tomb = -1;
    for (int i = 0; i < m->size; i++) {
        int pos = (int)((idx + (unsigned long)i) & mask);
        HmEntry *e = &m->entries[pos];
        if (e->state == 0) {
            *found = 0;
            return first_tomb >= 0 ? first_tomb : pos;
        }
        if (e->state == 1 && strcmp(e->key, key) == 0) {
            *found = 1;
            return pos;
        }
        if (e->state == 2 && first_tomb < 0) {
            first_tomb = pos;
        }
    }
    *found = 0;
    return first_tomb;
}

static void hm_rehash(HashMap *m) {
    int old_size = m->size;
    HmEntry *old = m->entries;
    m->size = old_size * 2;
    m->entries = calloc((size_t)m->size, sizeof(HmEntry));
    m->used = 0;
    m->live = 0;
    for (int i = 0; i < old_size; i++) {
        if (old[i].state == 1) {
            int found = 0;
            int slot = hm_find(m, old[i].key, &found);
            m->entries[slot] = old[i];
            m->used++;
            m->live++;
        }
    }
    free(old);
}

int hm_put(HashMap *m, const char *key, int value) {
    if (m == NULL || key == NULL) {
        return -1;
    }
    if ((m->used + 1) * 2 >= m->size) {
        hm_rehash(m);
    }
    /*<implement>*/
    int found = 0;
    int slot = hm_find(m, key, &found);
    if (found) {
        m->entries[slot].value = value;
        return 0;
    }
    if (slot < 0) {
        return -1;
    }
    if (m->entries[slot].state == 0) {
        m->used++;
    }
    m->entries[slot].key = strdup(key);
    m->entries[slot].value = value;
    m->entries[slot].state = 1;
    m->live++;
    return 0;
    /*</implement>*/
}

int hm_get(HashMap *m, const char *key, int *out) {
    if (m == NULL || key == NULL || out == NULL) {
        return 0;
    }
    int found = 0;
    int slot = hm_find(m, key, &found);
    if (!found) {
        return 0;
    }
    *out = m->entries[slot].value;
    return 1;
}

int hm_remove(HashMap *m, const char *key) {
    if (m == NULL || key == NULL) {
        return 0;
    }
    int found = 0;
    int slot = hm_find(m, key, &found);
    if (!found) {
        return 0;
    }
    free(m->entries[slot].key);
    m->entries[slot].key = NULL;
    m->entries[slot].state = 2;
    m->live--;
    return 1;
}

void hm_free(HashMap *m) {
    if (m == NULL) {
        return;
    }
    for (int i = 0; i < m->size; i++) {
        if (m->entries[i].state == 1) {
            free(m->entries[i].key);
        }
    }
    free(m->entries);
    m->entries = NULL;
    m->size = 0;
}
""", "开放寻址线性探测：空槽结束探测，墓碑保存删除痕迹以保持探测链，插入时优先复用第一个墓碑位置；已存在 key 在原位置更新值。find 返回（位置，是否找到），负载超过一半时 rehash 扩容，删除时释放 key 内存并把 live 计数减一。"));
        linkedHashMap.put("c-chal-expr", new ExerciseMaterial("main.c", """
#include <stdlib.h>
#include <stdio.h>
#include <string.h>

/* 中缀表达式求值：支持 + - * /、括号、整数（strtol 解析），结果按 double 输出 */
double eval_expr(const char *expr, int *ok);

double apply_op(double a, double b, char op, int *ok) {
    switch (op) {
        case '+': return a + b;
        case '-': return a - b;
        case '*': return a * b;
        case '/':
            if (b == 0.0) { *ok = 0; return 0.0; }
            return a / b;
        default: *ok = 0; return 0.0;
    }
}

double eval_expr(const char *expr, int *ok) {
    /*<implement>*/
    if (ok != NULL) {
        *ok = 0;
    }
    if (expr == NULL) {
        return 0.0;
    }
    const char *p = expr;
    double values[256];
    char ops[256];
    int vtop = 0, otop = 0;
    int expect_value = 1;
    while (*p != '\\0') {
        if (*p == ' ') {
            p++;
            continue;
        }
        if (expect_value) {
            if (*p == '(') {
                ops[otop++] = *p;
                p++;
                continue;
            }
            if (*p == '+' || *p == '-') {
                /* 一元符号：压入 'u+'/'u-' 记号，等数值解析后立即取反 */
                if (otop >= 256) return 0.0;
                ops[otop++] = *p == '-' ? 'n' : 'p';
                p++;
                continue;
            }
            if ((*p >= '0' && *p <= '9')) {
                char *end = NULL;
                double v = strtod(p, &end);
                if (end == p || vtop >= 256) {
                    return 0.0;
                }
                if (otop > 0 && (ops[otop - 1] == 'n' || ops[otop - 1] == 'p')) {
                    char sign = ops[--otop];
                    if (sign == 'n') v = -v;
                }
                values[vtop++] = v;
                p = end;
                expect_value = 0;
                continue;
            }
            return 0.0;
        }
        if (*p == ')') {
            while (otop > 0 && ops[otop - 1] != '(') {
                double b = values[--vtop], a = values[--vtop];
                char op = ops[--otop];
                switch (op) {
                    case '+': values[vtop++] = a + b; break;
                    case '-': values[vtop++] = a - b; break;
                    case '*': values[vtop++] = a * b; break;
                    case '/': if (b == 0.0) return 0.0; values[vtop++] = a / b; break;
                }
            }
            if (otop == 0 || ops[otop - 1] != '(') {
                return 0.0;
            }
            otop--;
            p++;
            continue;
        }
        if (*p == '+' || *p == '-' || *p == '*' || *p == '/') {
            int prec = (*p == '+' || *p == '-') ? 1 : 2;
            while (otop > 0 && ops[otop - 1] != '(') {
                int top_prec = (ops[otop - 1] == '+' || ops[otop - 1] == '-') ? 1 : 2;
                if (top_prec < prec) {
                    break;
                }
                double b = values[--vtop], a = values[--vtop];
                char op = ops[--otop];
                switch (op) {
                    case '+': values[vtop++] = a + b; break;
                    case '-': values[vtop++] = a - b; break;
                    case '*': values[vtop++] = a * b; break;
                    case '/': if (b == 0.0) return 0.0; values[vtop++] = a / b; break;
                }
            }
            ops[otop++] = *p;
            p++;
            expect_value = 1;
            continue;
        }
        return 0.0;
    }
    if (expect_value) {
        return 0.0;
    }
    while (otop > 0) {
        if (ops[otop - 1] == '(') {
            return 0.0;
        }
        double b = values[--vtop], a = values[--vtop];
        char op = ops[--otop];
        switch (op) {
            case '+': values[vtop++] = a + b; break;
            case '-': values[vtop++] = a - b; break;
            case '*': values[vtop++] = a * b; break;
            case '/': if (b == 0.0) return 0.0; values[vtop++] = a / b; break;
        }
    }
    if (vtop != 1) {
        return 0.0;
    }
    if (ok != NULL) {
        *ok = 1;
    }
    return values[0];
    /*</implement>*/
}
""", "使用双栈（数值栈与运算符栈）实现即时的中缀求值：数字入数值栈；运算符入栈前处理优先级不低于它的栈顶运算符；右括号一路弹栈到左括号；扫描结束弹空运算符栈。除零与不配对括号直接让 ok=0。"));
        linkedHashMap.put("c-chal-bitset", new ExerciseMaterial("main.c", """
#include <stdlib.h>
#include <stdio.h>
#include <string.h>

typedef struct { unsigned long *bits; int nbits; } BitSet;

void bs_init(BitSet *b, int nbits);
void bs_set(BitSet *b, int i);
void bs_reset(BitSet *b, int i);
int bs_get(const BitSet *b, int i);
int bs_popcount(const BitSet *b);
int bs_and_count(const BitSet *a, const BitSet *b);
void bs_free(BitSet *b);

void bs_init(BitSet *b, int nbits) {
    b->nbits = nbits < 0 ? 0 : nbits;
    int words = (b->nbits + 63) / 64;
    b->bits = calloc((size_t)(words > 0 ? words : 1), sizeof(unsigned long));
}

void bs_set(BitSet *b, int i) {
    /*<implement>*/
    if (i < 0 || i >= b->nbits) {
        return;
    }
    b->bits[i / 64] |= 1UL << (i % 64);
    /*</implement>*/
}

void bs_reset(BitSet *b, int i) {
    if (i < 0 || i >= b->nbits) {
        return;
    }
    b->bits[i / 64] &= ~(1UL << (i % 64));
}

int bs_get(const BitSet *b, int i) {
    if (i < 0 || i >= b->nbits) {
        return 0;
    }
    return (int)((b->bits[i / 64] >> (i % 64)) & 1UL);
}

int bs_popcount(const BitSet *b) {
    int words = (b->nbits + 63) / 64;
    int count = 0;
    for (int w = 0; w < words; w++) {
        unsigned long word = b->bits[w];
        while (word) {
            word &= word - 1;
            count++;
        }
    }
    return count;
}

int bs_and_count(const BitSet *a, const BitSet *b) {
    int words = (a->nbits + 63) / 64;
    int count = 0;
    for (int w = 0; w < words; w++) {
        unsigned long word = a->bits[w] & b->bits[w];
        while (word) {
            word &= word - 1;
            count++;
        }
    }
    return count;
}

void bs_free(BitSet *b) {
    free(b->bits);
    b->bits = NULL;
    b->nbits = 0;
}

/* 链式哈希：桶内使用链表，扩容时重新分布 */
typedef struct HNode { char *key; int value; struct HNode *next; } HNode;
typedef struct { HNode **buckets; int nbuckets; } HMap;

static unsigned long hmap_hash(const char *s) {
    unsigned long h = 5381;
    while (*s) h = h * 33 + (unsigned char)*s++;
    return h;
}

void hmap_init(HMap *m, int nbuckets) {
    m->nbuckets = nbuckets > 0 ? nbuckets : 16;
    m->buckets = calloc((size_t)m->nbuckets, sizeof(HNode *));
}

static HNode **hmap_find(HMap *m, const char *key) {
    HNode **cur = &m->buckets[hmap_hash(key) % (unsigned long)m->nbuckets];
    while (*cur != NULL && strcmp((*cur)->key, key) != 0) {
        cur = &(*cur)->next;
    }
    return cur;
}

int hmap_put(HMap *m, const char *key, int value) {
    /*<implement>*/
    if (m == NULL || key == NULL) {
        return -1;
    }
    HNode **slot = hmap_find(m, key);
    if (*slot != NULL) {
        (*slot)->value = value;
        return 0;
    }
    HNode *node = malloc(sizeof(HNode));
    if (node == NULL) {
        return -1;
    }
    size_t len = strlen(key);
    node->key = malloc(len + 1);
    if (node->key == NULL) {
        free(node);
        return -1;
    }
    memcpy(node->key, key, len + 1);
    node->value = value;
    node->next = NULL;
    *slot = node;
    return 0;
    /*</implement>*/
}

int hmap_get(const HMap *m, const char *key, int *out) {
    if (m == NULL || key == NULL || out == NULL) {
        return 0;
    }
    HNode **cur = &m->buckets[hmap_hash(key) % (unsigned long)m->nbuckets];
    while (*cur != NULL && strcmp((*cur)->key, key) != 0) {
        cur = &(*cur)->next;
    }
    if (*cur == NULL) {
        return 0;
    }
    *out = (*cur)->value;
    return 1;
}

int hmap_remove(HMap *m, const char *key) {
    if (m == NULL || key == NULL) {
        return 0;
    }
    HNode **slot = hmap_find(m, key);
    if (*slot == NULL) {
        return 0;
    }
    HNode *node = *slot;
    *slot = node->next;
    free(node->key);
    free(node);
    return 1;
}

void hmap_free(HMap *m) {
    if (m == NULL) {
        return;
    }
    for (int i = 0; i < m->nbuckets; i++) {
        HNode *cur = m->buckets[i];
        while (cur != NULL) {
            HNode *next = cur->next;
            free(cur->key);
            free(cur);
            cur = next;
        }
    }
    free(m->buckets);
    m->buckets = NULL;
    m->nbuckets = 0;
}
""", "位图以 64 位字数组存储，下标 i 对应 `word[i/64]` 的第 `i%64` 位。popcount 用 `word &= word-1` 逐个清除最低置位；交集计数对两个字做按位与后再计数。边界检查避免越界读写。"));
        linkedHashMap.put("c-adv-thread-counter", new ExerciseMaterial("main.c", """
#include <pthread.h>
#include <stdlib.h>

#define TC_MAX_SHARDS 64

typedef struct ThreadCounter {
    /*<implement>*/
    int shards;
    pthread_mutex_t locks[TC_MAX_SHARDS];
    long long counts[TC_MAX_SHARDS];
    /*</implement>*/
} ThreadCounter;

int tc_init(ThreadCounter *c, int shards) {
    /*<implement>*/
    if (!c || shards <= 0 || shards > TC_MAX_SHARDS) return -1;
    c->shards = shards;
    for (int i = 0; i < shards; i++) {
        c->counts[i] = 0;
        pthread_mutex_init(&c->locks[i], NULL);
    }
    return 0;
    /*</implement>*/
}

void tc_add(ThreadCounter *c, int id, long long n) {
    /*<implement>*/
    if (!c || c->shards <= 0) return;
    int i = ((id % c->shards) + c->shards) % c->shards;
    pthread_mutex_lock(&c->locks[i]);
    c->counts[i] += n;
    pthread_mutex_unlock(&c->locks[i]);
    /*</implement>*/
}

long long tc_value(ThreadCounter *c) {
    /*<implement>*/
    long long total = 0;
    if (!c) return 0;
    for (int i = 0; i < c->shards; i++) {
        pthread_mutex_lock(&c->locks[i]);
        total += c->counts[i];
        pthread_mutex_unlock(&c->locks[i]);
    }
    return total;
    /*</implement>*/
}

void tc_destroy(ThreadCounter *c) {
    /*<implement>*/
    if (!c) return;
    for (int i = 0; i < c->shards; i++) pthread_mutex_destroy(&c->locks[i]);
    c->shards = 0;
    /*</implement>*/
}

int main(void) { return 0; }
""", "每个分片一把 pthread_mutex_t，tc_add 按 id 取模映射到分片；tc_value 逐分片加锁读取后求和；tc_destroy 销毁全部互斥锁并清零分片数，可安全重复销毁。"));
        linkedHashMap.put("c-chal-thread-queue", new ExerciseMaterial("main.c", """
#include <pthread.h>
#include <stdlib.h>

typedef struct ThreadQueue {
    /*<implement>*/
    pthread_mutex_t lock;
    pthread_cond_t not_empty;
    int *items;
    int capacity;
    int head;
    int count;
    int closed;
    /*</implement>*/
} ThreadQueue;

int tq_init(ThreadQueue *q, int capacity) {
    /*<implement>*/
    if (!q || capacity <= 0) return -1;
    q->items = malloc(sizeof(int) * (size_t)capacity);
    if (!q->items) return -1;
    q->capacity = capacity;
    q->head = q->count = 0;
    q->closed = 0;
    pthread_mutex_init(&q->lock, NULL);
    pthread_cond_init(&q->not_empty, NULL);
    return 0;
    /*</implement>*/
}

int tq_push(ThreadQueue *q, int value) {
    /*<implement>*/
    if (!q) return -1;
    pthread_mutex_lock(&q->lock);
    if (q->closed || q->count == q->capacity) {
        pthread_mutex_unlock(&q->lock);
        return q->closed ? -1 : 1;
    }
    int tail = (q->head + q->count) % q->capacity;
    q->items[tail] = value;
    q->count++;
    pthread_cond_signal(&q->not_empty);
    pthread_mutex_unlock(&q->lock);
    return 0;
    /*</implement>*/
}

int tq_pop(ThreadQueue *q, int *value) {
    /*<implement>*/
    if (!q || !value) return -1;
    pthread_mutex_lock(&q->lock);
    while (q->count == 0 && !q->closed) pthread_cond_wait(&q->not_empty, &q->lock);
    if (q->count == 0) {
        pthread_mutex_unlock(&q->lock);
        return 1;
    }
    *value = q->items[q->head];
    q->head = (q->head + 1) % q->capacity;
    q->count--;
    pthread_mutex_unlock(&q->lock);
    return 0;
    /*</implement>*/
}

void tq_close(ThreadQueue *q) {
    /*<implement>*/
    if (!q) return;
    pthread_mutex_lock(&q->lock);
    q->closed = 1;
    pthread_cond_broadcast(&q->not_empty);
    pthread_mutex_unlock(&q->lock);
    /*</implement>*/
}

void tq_destroy(ThreadQueue *q) {
    /*<implement>*/
    if (!q) return;
    pthread_cond_destroy(&q->not_empty);
    pthread_mutex_destroy(&q->lock);
    free(q->items);
    q->items = NULL;
    q->capacity = q->count = q->head = 0;
    /*</implement>*/
}

int main(void) { return 0; }
""", "环形缓冲 + 互斥锁 + 条件变量实现有界阻塞队列：tq_push 满时立即返回 1（不阻塞），关闭后返回 -1；tq_pop 空时等待，关闭后返回 1；tq_close 广播唤醒所有等待者。"));
        return Map.copyOf(linkedHashMap);
    }
}

