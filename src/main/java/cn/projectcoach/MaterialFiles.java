/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MaterialFiles {
    private MaterialFiles() {
    }

    public static Map<String, String> answers(String string) {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        switch (string) {
            case "go-packages": {
                linkedHashMap.put("go.mod", "module example.com/practice\n\ngo 1.22\n");
                linkedHashMap.put("domain/contact.go", "package domain\ntype Contact struct { ID, Name string }\ntype Store interface {Put(Contact)error;Get(string)(Contact,error)}\n");
                linkedHashMap.put("store/memory.go", "package store\nimport(\"fmt\";\"example.com/practice/domain\")\ntype Memory struct {data map[string]domain.Contact}\nfunc(m *Memory)Put(c domain.Contact)error{\n  if c.ID==\"\"||c.Name==\"\"{return fmt.Errorf(\"invalid contact\")}\n  if m.data==nil{m.data=make(map[string]domain.Contact)}\n  m.data[c.ID]=c;return nil\n}\nfunc(m *Memory)Get(id string)(domain.Contact,error){c,ok:=m.data[id];if !ok{return domain.Contact{},fmt.Errorf(\"missing\")};return c,nil}\n");
                linkedHashMap.put("store/memory_test.go", "package store\nimport(\"testing\";\"example.com/practice/domain\")\nfunc TestMemory(t *testing.T){var memory Memory;var target domain.Store=&memory;if err:=target.Put(domain.Contact{\"1\",\"A\"});err!=nil{t.Fatal(err)};c,err:=target.Get(\"1\");if err!=nil||c.Name!=\"A\"{t.Fatal(c,err)}}\n");
                linkedHashMap.put("main_test.go", "package main\nimport \"testing\"\nfunc TestMemory(t *testing.T){var memory Memory;var store Store=&memory;if err:=store.Put(Contact{\"1\",\"A\"});err!=nil{t.Fatal(err)};got,err:=store.Get(\"1\");if err!=nil||got.Name!=\"A\"{t.Fatalf(\"got %+v, %v\",got,err)}}\n");
                break;
            }
            case "go-testing": {
                linkedHashMap.put("go.mod", "module example.com/practice\n\ngo 1.22\n");
                linkedHashMap.put("main_test.go", "package main\nimport \"testing\"\nfunc TestFee(t *testing.T){\n  cases:=[]struct{name string; minutes int64;want int;wantError bool}{\n    {\"zero\",0,0,false},{\"free\",30,0,false},{\"first\",31,5,false},{\"edge\",90,5,false},{\"next\",91,10,false},{\"cap\",9223372036854775807,30,false},{\"negative\",-1,0,true},\n  }\n  for _,tc:=range cases{t.Run(tc.name,func(t *testing.T){got,err:=Fee(tc.minutes);if (err!=nil)!=tc.wantError||got!=tc.want{t.Fatalf(\"Fee(%d)=%d,%v\",tc.minutes,got,err)}})}\n}\n");
                break;
            }
            case "go-context": {
                linkedHashMap.put("go.mod", "module example.com/practice\n\ngo 1.22\n");
                linkedHashMap.put("main_test.go", "package main\nimport(\"testing\";\"context\";\"errors\")\nfunc TestCancellation(t *testing.T){ctx,cancel:=context.WithCancel(context.Background());cancel();results:=All(ctx,[]Query{Slow,Slow});if len(results)!=2{t.Fatal(results)};for _,r:=range results{if !errors.Is(r.Err,context.Canceled){t.Fatal(r.Err)}}}\n");
                break;
            }
            case "python-modules": {
                linkedHashMap.put("parser.py", "def parse_quantity(text: str) -> int:\n    value = int(text)\n    if value <= 0:\n        raise ValueError(\"\u6570\u91cf\u5fc5\u987b\u4e3a\u6b63\")\n    return value\n");
                linkedHashMap.put("service.py", "def total(quantity: int) -> int:\n    if type(quantity) is not int or quantity <= 0:\n        raise ValueError(\"\u6570\u91cf\u5fc5\u987b\u4e3a\u6b63\u6574\u6570\")\n    return quantity * 199\n");
                linkedHashMap.put("cli.py", "import argparse\nfrom parser import parse_quantity\nfrom service import total\n\ndef main(argv=None):\n    parser = argparse.ArgumentParser()\n    parser.add_argument(\"quantity\", type=parse_quantity)\n    args = parser.parse_args(argv)\n    print(total(args.quantity))\n    return 0\n\nif __name__ == \"__main__\":\n    raise SystemExit(main())\n");
                linkedHashMap.put("test_modules.py", "import unittest\nfrom parser import parse_quantity\nfrom service import total\n\nclass Tests(unittest.TestCase):\n    def test_total(self):\n        self.assertEqual(total(parse_quantity(\"3\")), 597)\n    def test_invalid(self):\n        with self.assertRaises(ValueError):\n            parse_quantity(\"-1\")\nif __name__ == \"__main__\":\n    unittest.main()\n");
                break;
            }
            case "c-functions-basic": {
                linkedHashMap.put("parser.h", "#ifndef PRACTICE_PARSER_H\n#define PRACTICE_PARSER_H\n/* 0\u6210\u529f\uff0c1\u683c\u5f0f\uff0c2\u8303\u56f4\uff0c3\u53c2\u6570\uff1b\u5931\u8d25\u4e0d\u66f4\u65b0out\u3002 */\nint parse_int(const char *text,int *out);\n#endif\n");
                break;
            }
            case "c-preprocessor-basic": {
                linkedHashMap.put("fee.h", "#ifndef COACH_FEE_H\n#define COACH_FEE_H\nint fee(int minutes);\n#endif\n");
                linkedHashMap.put("fee.c", "#include \"fee.h\"\nint fee(int minutes){if(minutes<0)return -1;if(minutes<=30)return 0;int extra=minutes-30;int hours=extra/60+(extra%60!=0);return (hours>6?6:hours)*5;}\n");
                linkedHashMap.put("example.c", "#include \"fee.h\"\n#include \"fee.h\"\n#include <assert.h>\nint main(void){assert(fee(30)==0);assert(fee(91)==10);assert(fee(-1)==-1);return 0;}\n");
                break;
            }
            case "vue-testing": {
                linkedHashMap.put("Practice.spec.js", "// Vitest\u914d\u7f6eenvironment:'jsdom'\uff0c\u5e76\u542f\u7528@vitejs/plugin-vue\u3002\nimport { describe, it, expect } from 'vitest'\nimport { mount } from '@vue/test-utils'\nimport Practice from './Practice.vue'\ndescribe('\u6570\u91cf\u9009\u62e9\u5668', () => {\n  it('\u70b9\u51fb\u4e0e\u8f93\u5165\u4ea7\u751f\u4e8b\u4ef6', async () => {\n    const wrapper = mount(Practice, {props:{modelValue:1,max:3}})\n    await wrapper.get('button').trigger('click')\n    expect(wrapper.emitted('update:modelValue')[0]).toEqual([2])\n    await wrapper.get('input').setValue('3')\n    expect(wrapper.emitted('update:modelValue')[1]).toEqual([3])\n    wrapper.unmount()\n  })\n  it('\u8fb9\u754c\u4e0e\u975e\u6cd5\u8f93\u5165\u4e0d\u53d1\u4e8b\u4ef6', async () => {\n    const wrapper = mount(Practice, {props:{modelValue:3,max:3}})\n    expect(wrapper.get('button').element.disabled).toBe(true)\n    await wrapper.get('button').trigger('click')\n    await wrapper.get('input').setValue('99')\n    await wrapper.get('input').setValue('')\n    expect(wrapper.emitted('update:modelValue')).toBeUndefined()\n    wrapper.unmount()\n  })\n  it('\u5b9e\u4f8b\u72b6\u6001\u9694\u79bb', async () => {\n    const a=mount(Practice), b=mount(Practice)\n    await a.get('button').trigger('click')\n    expect(b.emitted('update:modelValue')).toBeUndefined()\n    a.unmount();b.unmount()\n  })\n})\n");
                break;
            }
            case "vue-engineering": {
                linkedHashMap.put("api.ts", "export interface User {id:number;name:string}\nexport function decode(value:unknown):User {\n  if(typeof value!=='object'||value===null||!('id' in value)||!('name' in value)||typeof value.id!=='number'||!Number.isSafeInteger(value.id)||typeof value.name!=='string')throw new Error('\u975e\u6cd5\u54cd\u5e94')\n  return {id:value.id,name:value.name}\n}\nexport async function loadUser(baseUrl:string):Promise<User>{\n  const response=await fetch(new URL('/api/user',baseUrl))\n  if(!response.ok)throw new Error('HTTP '+response.status)\n  return decode(await response.json())\n}\n");
                break;
            }
            case "vue-router": {
                linkedHashMap.put("router.js", "import {createRouter,createWebHistory} from 'vue-router'\nimport Practice from './Practice.vue'\n// \u7531\u5bbf\u4e3b\u63d0\u4f9b\u8ba4\u8bc1\u72b6\u6001\u4e0eload\uff1b\u5ba2\u6237\u7aef\u5b88\u536b\u4e0d\u66ff\u4ee3\u670d\u52a1\u7aef\u6388\u6743\u3002\nexport function makeRouter(isAuthenticated,load){\n  const router=createRouter({history:createWebHistory(),routes:[\n    {path:'/users/:id',component:Practice,props:{load},meta:{requiresAuth:true}},\n    {path:'/login',component:{template:'<p>\u8bf7\u901a\u8fc7\u5bbf\u4e3b\u767b\u5f55</p>'}}\n  ]})\n  router.beforeEach(to=>to.meta.requiresAuth&&!isAuthenticated()?{path:'/login'}:true)\n  return router\n}\n");
                break;
            }
            case "springall-nacos": {
                linkedHashMap.put("NacosAdapter.java", "package cn.practice;\nimport com.alibaba.nacos.api.config.ConfigService;\nimport com.alibaba.nacos.api.config.listener.Listener;\nimport org.springframework.stereotype.Component;\nimport org.springframework.beans.factory.DisposableBean;\nimport java.io.StringReader;\nimport java.util.Properties;\nimport java.util.concurrent.Executor;\n@Component\npublic class NacosAdapter implements DisposableBean {\n  private final ConfigService service;private final Practice practice;\n  private final String dataId=\"practice.properties\",group=\"PRACTICE\";\n  private final Listener listener=new Listener(){public Executor getExecutor(){return null;}public void receiveConfigInfo(String text){apply(text);}};\n  // ConfigService\u7531\u5bbf\u4e3b\u53ef\u4fe1\u914d\u7f6e\u521b\u5efa\uff0c\u51ed\u636e\u901a\u8fc7\u73af\u5883/\u51ed\u636e\u5e93\u6ce8\u5165\uff0c\u4e0d\u786c\u7f16\u7801\u3002\n  public NacosAdapter(ConfigService service,Practice practice)throws Exception{\n    this.service=service;this.practice=practice;\n    String text=service.getConfigAndSignListener(dataId,group,3000,listener);\n    if(text!=null)apply(text);\n  }\n  private void apply(String text){\n    try{\n      Properties p=new Properties();p.load(new StringReader(text));\n      String enabled=p.getProperty(\"enabled\");if(!\"true\".equals(enabled)&&!\"false\".equals(enabled))return;\n      practice.refresh(p.getProperty(\"version\"),Boolean.parseBoolean(enabled),Integer.parseInt(p.getProperty(\"limit\",\"\")));\n    }catch(java.io.IOException|IllegalArgumentException ignored){/* \u4fdd\u7559\u65e7\u5feb\u7167\uff1b\u63a5\u5165\u53d7\u63a7\u6307\u6807\u8bb0\u5f55\u62d2\u7edd\u6b21\u6570 */}\n  }\n  @Override public void destroy(){service.removeListener(dataId,group,listener);}\n}\n");
                break;
            }
            case "springall-batch": {
                linkedHashMap.put("BatchIO.java", "package cn.practice;\nimport org.springframework.context.annotation.*;\nimport org.springframework.beans.factory.annotation.Value;\nimport org.springframework.batch.core.configuration.annotation.StepScope;\nimport org.springframework.batch.item.file.FlatFileItemReader;\nimport org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;\nimport org.springframework.batch.item.ItemWriter;\nimport org.springframework.core.io.FileSystemResource;\nimport org.springframework.jdbc.core.JdbcTemplate;\n@Configuration\npublic class BatchIO {\n  @Bean @StepScope FlatFileItemReader<Practice.Row> reader(@Value(\"#{jobParameters['input']}\") String path){\n    return new FlatFileItemReaderBuilder<Practice.Row>().name(\"practiceReader\").saveState(true).strict(true)\n      .resource(new FileSystemResource(path)).encoding(\"UTF-8\")\n      .lineMapper((line,number)->{String[] parts=line.split(\",\",-1);if(parts.length!=2)throw new Practice.BadRow();try{return new Practice.Row(Long.parseLong(parts[0]),parts[1]);}catch(NumberFormatException e){throw new Practice.BadRow();}}).build();\n  }\n  @Bean ItemWriter<Practice.Row> writer(JdbcTemplate jdbc){return chunk->{\n    for(Practice.Row row:chunk){jdbc.update(\"INSERT INTO practice_imported(id,name) VALUES(?,?) ON CONFLICT(id) DO UPDATE SET name=EXCLUDED.name\",row.id(),row.name());}\n  };}\n}\n");
                break;
            }
            case "springall-websocket": {
                linkedHashMap.put("SocketConfig.java", "package cn.practice;\nimport org.springframework.context.annotation.*;\nimport org.springframework.web.socket.config.annotation.*;\n@Configuration @EnableWebSocket\npublic class SocketConfig implements WebSocketConfigurer {\n  private final Practice handler=new Practice();\n  @Bean public Practice practiceSocket(){return handler;}\n  @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){registry.addHandler(handler,\"/practice/notifications\").setAllowedOrigins(\"https://practice.example.test\");}\n}\n");
                break;
            }
            case "springall-testing": {
                linkedHashMap.put("PracticeTest.java", "package cn.practice;\nimport org.junit.jupiter.api.Test;\nimport static org.junit.jupiter.api.Assertions.*;\nimport static org.mockito.Mockito.*;\nimport org.springframework.test.web.servlet.setup.MockMvcBuilders;\nimport static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;\nimport static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;\nclass PracticeTest {\n  @Test void service(){var service=new Practice.Service(name->7L);assertEquals(7L,service.create(\" Ada \"));assertThrows(IllegalArgumentException.class,()->service.create(\" \"));}\n  @Test void web()throws Exception{\n    Practice.Registration service=mock(Practice.Registration.class);when(service.create(\"Ada\")).thenReturn(7L);\n    var mvc=MockMvcBuilders.standaloneSetup(new Practice(service)).build();\n    mvc.perform(post(\"/practice/register\").contentType(\"application/json\").content(\"{\\\"name\\\":\\\"Ada\\\"}\")).andExpect(status().isCreated()).andExpect(jsonPath(\"$.id\").value(7));\n    mvc.perform(post(\"/practice/register\").contentType(\"application/json\").content(\"{\\\"name\\\":\\\" \\\"}\")).andExpect(status().isBadRequest());\n    verify(service,times(1)).create(\"Ada\");\n  }\n}\n");
                break;
            }
        }
        return Map.copyOf(linkedHashMap);
    }

    public static Map<String, String> starters(String string3) {
        Map<String, String> map = MaterialFiles.answers(string3);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        map.forEach((string, string2) -> {
            if (string.endsWith(".h") || string.endsWith("_test.go") || string.endsWith("Test.java") || string.endsWith(".spec.js") || string.equals("go.mod") || string.startsWith("test_") || string.equals("example.c")) {
                linkedHashMap.put(string, string2);
            } else {
                linkedHashMap.put(string, switch (string) {
                    case "fee.c" -> "#include \"fee.h\"\nint fee(int minutes){ /* TODO \u8ba1\u8d39\u89c4\u5219 */ (void)minutes; return -1;}\n";
                    case "parser.py" -> "def parse_quantity(text: str) -> int:\n    raise NotImplementedError(\"TODO \u9a8c\u8bc1\u5e76\u8f6c\u6362\u6570\u91cf\")\n";
                    case "service.py" -> "def total(quantity: int) -> int:\n    raise NotImplementedError(\"TODO \u8ba1\u7b97\u603b\u4ef7\")\n";
                    case "cli.py" -> string2;
                    case "api.ts" -> "export interface User {id:number;name:string}\nexport function decode(value:unknown):User{throw new Error('TODO \u6821\u9a8c\u54cd\u5e94')}\nexport async function loadUser(baseUrl:string):Promise<User>{throw new Error('TODO \u8bf7\u6c42\u5e76\u6821\u9a8c')}\n";
                    case "store/memory.go" -> "package store\nimport (\"example.com/practice/domain\";\"fmt\")\nvar _ = fmt.Errorf\ntype Memory struct{data map[string]domain.Contact}\nfunc(m *Memory)Put(c domain.Contact)error{panic(\"TODO \u4fdd\u5b58\u8054\u7cfb\u4eba\")}\nfunc(m *Memory)Get(id string)(domain.Contact,error){panic(\"TODO \u67e5\u8be2\u8054\u7cfb\u4eba\")}\n";
                    case "router.js" -> string2;
                    default -> string2;
                });
            }
        });
        return Map.copyOf(linkedHashMap);
    }

    public static String markdown(String string3) {
        StringBuilder stringBuilder = new StringBuilder();
        MaterialFiles.answers(string3).forEach((string, string2) -> stringBuilder.append("\n## \u914d\u5957\u6587\u4ef6\uff1a").append((String)string).append("\n```\n").append((String)string2).append("\n```\n"));
        String text = stringBuilder.toString();
        return ExerciseMaterial.all().get(string3).fileName().endsWith(".java")
            ? ExerciseNames.rename(text, string3) : text;
    }
}
