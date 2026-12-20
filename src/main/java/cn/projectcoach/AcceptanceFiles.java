package cn.projectcoach;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tests contain expectations only; implementations always come from the learner's current files. */
public final class AcceptanceFiles {
    private AcceptanceFiles() {}

    public static Map<String,String> files(String id) {
        Curriculum.Entry entry = Curriculum.builtin().entries().stream().filter(e -> e.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown exercise: " + id));
        Map<String,String> files = new LinkedHashMap<>();
        switch (entry.stack()) {
            case "Java" -> files.put("Acceptance.java", JavaAcceptanceCases.source(id));
            case "Python" -> files.put("acceptance_test.py", LanguageAcceptanceCases.python(id));
            case "Go" -> files.put("acceptance_test.go", LanguageAcceptanceCases.go(id));
            case "C" -> files.put("acceptance.c", LanguageAcceptanceCases.c(id));
            case "Spring" -> files.putAll(SpringAcceptanceCases.files(id));
            case "Vue" -> files.putAll(VueAcceptanceCases.files(id));
            default -> throw new IllegalArgumentException("Unsupported stack: " + entry.stack());
        }
        if (id.equals("go-packages")) files.put("store/acceptance_test.go", LanguageAcceptanceCases.goStore());
        files.put("run_acceptance.py", runner(entry.stack(), entry.fileName(), id));
        files.put("ACCEPTANCE.md", "# 独立断言验收\n\n状态：生成，尚未执行。打开本题源码，点击插件“运行本题独立断言验收”，自动定位目录与工具链。Java/Spring/C/Go/Vue 均使用各自原生工具链，仅 Python 题使用 Python。报告固定保存到本题目录 ACCEPTANCE-REPORT.md，再次验收更新同一文件。\n命令行备用方式：`python run_acceptance.py`（仅此备用方式需要 Python 3.11+）。\n"
            + "测试只读取当前实现，不读取 ANSWER.md、不复制参考答案。任一断言、编译、依赖或工具缺失均非通过。\n"
            + "Java/Spring 需 JDK21；C需 C11 cc 与 pthread；Go需Go1.22（race需本机C工具链）；Spring需Maven与首次下载网络；Vue需Node20.19+/npm与首次下载网络。\n"
            + "测试在临时目录构建；原实现不覆盖。框架使用隔离测试依赖，不修改宿主pom/package。\n"
            + "绿色表示本文件所列业务/边界断言通过，不表示生产安全证明；Kafka/Nacos/Batch适配、真实服务交付/恢复仍需独立集成证据。\n");
        return Map.copyOf(files);
    }

    private static String runner(String stack,String filename,String id) {
        return "STACK=" + quote(stack) + "\nSOURCE=" + quote(filename) + "\nID=" + quote(id) + "\n" + """
import os, pathlib, re, shutil, subprocess, sys, tempfile
root = pathlib.Path(__file__).resolve().parent
package_match = re.search(r'(?m)^\\s*package\\s+([\\w.]+)\\s*;', (root/SOURCE).read_text(encoding='utf-8')) if SOURCE.endswith('.java') else None
java_package = package_match.group(1) if package_match else ''

def java_tool(name):
    home = os.environ.get('JAVA_HOME')
    return str(pathlib.Path(home)/'bin'/(name+'.exe' if os.name=='nt' else name)) if home else name

def run(args, cwd, env=None):
    print('+ ' + ' '.join(args), flush=True)
    subprocess.run(args, cwd=cwd, env=env, check=True, timeout=300)

def copy(name, target):
    source = root / name
    if not source.is_file():
        raise FileNotFoundError('Required current implementation/test is missing: ' + name)
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, target)
    if STACK == 'Spring' and name.endswith('.java') and java_package:
        text = target.read_text(encoding='utf-8')
        text = re.sub(r'(?m)^\\s*package\\s+[\\w.]+\\s*;', 'package '+java_package+';', text)
        target.write_text(text, encoding='utf-8')

class CleanTemp:
    # Windows keeps npm/vitest files open briefly; a locked temp dir must not turn a passing run into failure.
    def __enter__(self):
        self.path = pathlib.Path(tempfile.mkdtemp(prefix='coach-acceptance-'))
        return self.path
    def __exit__(self, *error):
        shutil.rmtree(self.path, ignore_errors=True)
        return False

try:
    with CleanTemp() as directory:
        work = pathlib.Path(directory)
        copy(SOURCE, work / SOURCE)
        if STACK == 'Java':
            copy('Acceptance.java', work / 'Acceptance.java')
            run([java_tool('javac'),'-encoding','UTF-8','-d','.',SOURCE,'Acceptance.java'], work)
            run([java_tool('java'),'-ea',(java_package+'.' if java_package else '')+'Acceptance'], work)
        elif STACK == 'Python':
            for name in ['acceptance_test.py'] + (['parser.py','service.py','cli.py'] if ID == 'python-modules' else []):
                copy(name,work/name)
            run([sys.executable,'-m','unittest','-v','acceptance_test'],work)
        elif STACK == 'Go':
            copy('acceptance_test.go',work/'acceptance_test.go')
            if ID == 'go-packages':
                for name in ['go.mod','domain/contact.go','store/memory.go','store/acceptance_test.go']:
                    copy(name,work/name)
                run(['go','test','-race','-count=1','-timeout=45s','./...'],work)
            else:
                (work/'go.mod').write_text('module example.com/acceptance\\n\\ngo 1.22\\n',encoding='utf-8')
                run(['go','test','-race','-count=1','-timeout=45s','.'],work)
        elif STACK == 'C':
            copy('acceptance.c',work/'acceptance.c')
            if ID == 'c-functions-basic' and (root/'parser.h').is_file(): copy('parser.h',work/'parser.h')
            extra=[]
            if ID == 'c-preprocessor-basic':
                for name in ['fee.h','fee.c']: copy(name,work/name)
                extra=['fee.c']
            exe='acceptance.exe' if os.name=='nt' else './acceptance'
            run([os.environ.get('CC','cc'),'-std=c11','-Wall','-Wextra','-pthread','acceptance.c',*extra,'-o','acceptance.exe' if os.name=='nt' else 'acceptance'],work)
            run([str(work/'acceptance.exe')] if os.name=='nt' else [exe],work)
        elif STACK == 'Spring':
            copy('acceptance-pom.xml',work/'pom.xml')
            # Inline mocks need JVM self-attach, which JDK 24+ and locked-down CI refuse; subclass mocks always work.
            maker = work/'src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker'
            maker.parent.mkdir(parents=True, exist_ok=True)
            maker.write_text('mock-maker-subclass\\n', encoding='utf-8')
            copy('AcceptanceTest.java',work/'src/test/java/cn/practice/AcceptanceTest.java')
            copy(SOURCE,work/'src/main/java/cn/practice/Practice.java')
            for name in {'springall-nacos':['NacosAdapter.java'],'springall-batch':['BatchIO.java'],'springall-websocket':['SocketConfig.java']}.get(ID,[]):
                copy(name,work/'src/main/java/cn/practice'/name)
            run(['mvn.cmd' if os.name=='nt' else 'mvn','-B','-q','test'],work)
        elif STACK == 'Vue':
            for name,target in [('acceptance-package.json','package.json'),('acceptance-vite.config.js','vite.config.js'),('Acceptance.spec.js','Acceptance.spec.js')]: copy(name,work/target)
            if ID=='vue-engineering': copy('api.ts',work/'api.ts')
            if ID=='vue-router': copy('router.js',work/'router.js')
            npm='npm.cmd' if os.name=='nt' else 'npm'
            run([npm,'install','--ignore-scripts','--no-audit','--no-fund'],work)
            run([npm,'test'],work)
        print('PASS: independent business and boundary assertions completed.',flush=True)
except (OSError,subprocess.SubprocessError) as failure:
    print('NOT PASSED: '+str(failure),file=sys.stderr)
    sys.exit(1)
""";
    }
    private static String quote(String value) { return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'"; }
}
