/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PythonMaterials {
    private PythonMaterials() {
    }

    private static void add(Map<String, ExerciseMaterial> map, String string, String string2, String string3) {
        map.put("python-" + string, new ExerciseMaterial("practice.py", string2, string3));
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        PythonMaterials.add(linkedHashMap, "types", "from decimal import Decimal, InvalidOperation\n\ndef total(quantity: str, price: str) -> Decimal:\n    # \u5951\u7ea6\uff1a\u53ea\u63a5\u53d7\u5b57\u7b26\u4e32\uff0c\u6570\u91cf\u4e3a\u6b63\u6574\u6570\uff0c\u4ef7\u683c\u4e3a\u6709\u9650\u975e\u8d1f\u5341\u8fdb\u5236\u6570\u3002\n    # \u6279\u91cf\u8c03\u7528\u65b9\u53ef\u6355\u83b7 ValueError \u7ee7\u7eed\u5904\u7406\u4e0b\u4e00\u6761\u3002\n    # /*<implement>*/\n    if not isinstance(quantity, str) or not isinstance(price, str):\n        raise ValueError(\"\u53ea\u63a5\u53d7\u6587\u672c\uff0c\u4e0d\u63a5\u53d7 bool/int\")\n    try:\n        count = int(quantity)\n        unit = Decimal(price)\n    except (ValueError, InvalidOperation) as exc:\n        raise ValueError(\"\u683c\u5f0f\u9519\u8bef\") from exc\n    if count <= 0 or not unit.is_finite() or unit < 0:\n        raise ValueError(\"\u6570\u91cf\u6216\u91d1\u989d\u975e\u6cd5\")\n    return unit * count\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    assert total(\"3\", \"0.1\") == Decimal(\"0.3\")\n    for q, p in [(True, \"1\"), (\"-1\", \"1\"), (\"x\", \"1\"), (\"1\", \"NaN\")]:\n        try:\n            total(q, p)\n        except ValueError:\n            pass\n        else:\n            raise AssertionError((q, p))\n", "\u62d2\u7edd bool \u53ca\u975e\u6587\u672c\u8f93\u5165\uff1bDecimal \u8fd8\u9700\u62d2\u7edd NaN/Infinity\u3002Decimal \u8fd0\u7b97\u53d7\u5f53\u524d\u7cbe\u5ea6\u4e0a\u4e0b\u6587\u9650\u5236\uff0c\u672c\u4f8b\u7528\u4e8e\u4e00\u822c\u91d1\u989d\uff0c\u4e0d\u5ba3\u79f0\u4efb\u610f\u4f4d\u6570\u7cbe\u786e\u3002");
        PythonMaterials.add(linkedHashMap, "flow", "from dataclasses import dataclass\n\n@dataclass(frozen=True)\nclass Report:\n    values: tuple[int, ...]\n    errors: tuple[tuple[int, str], ...]\n\ndef import_rows(rows: list[str]) -> Report:\n    # /*<implement>*/\n    values, errors = [], []\n    for number, row in enumerate(rows, 1):\n        if not row.strip():\n            continue\n        try:\n            value = int(row)\n            if value < 0:\n                raise ValueError(\"\u4e0d\u53ef\u4e3a\u8d1f\")\n        except ValueError:\n            errors.append((number, \"\u9700\u8981\u975e\u8d1f\u6574\u6570\"))\n        else:\n            values.append(value)\n    return Report(tuple(values), tuple(errors))\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    source = [\"2\", \"\", \"bad\", \"-1\", \"0\"]\n    assert import_rows(source) == Report((2, 0), ((3, \"\u9700\u8981\u975e\u8d1f\u6574\u6570\"), (4, \"\u9700\u8981\u975e\u8d1f\u6574\u6570\")))\n    assert source == [\"2\", \"\", \"bad\", \"-1\", \"0\"]\n    assert import_rows([]) == Report((), ())\n", "\u53ea\u6355\u83b7\u8f93\u5165\u8f6c\u6362\u5bf9\u5e94\u7684 ValueError\uff0c\u884c\u53f7\u4ece 1 \u5f00\u59cb\uff1b\u4e0d\u4fee\u6539\u8f93\u5165\u3002\u8fd4\u56de\u4e0d\u53ef\u53d8\u62a5\u544a\uff0c\u4fbf\u4e8e\u6bd4\u8f83\u4e0e\u6d4b\u8bd5\u3002");
        PythonMaterials.add(linkedHashMap, "containers", "from copy import deepcopy\n\nclass Cart:\n    def __init__(self):\n        self._items: dict[str, dict[str, int]] = {}\n\n    def add(self, product: str, count: int):\n        # /*<implement>*/\n        if not isinstance(product, str) or not product.strip() or type(count) is not int or count <= 0:\n            raise ValueError(\"\u975e\u6cd5\u5546\u54c1\u6216\u6570\u91cf\")\n        item = self._items.setdefault(product, {\"count\": 0})\n        item[\"count\"] += count\n        # /*</implement>*/\n\n    def snapshot(self) -> dict[str, dict[str, int]]:\n        # /*<implement>*/\n        return deepcopy(self._items)\n        # /*</implement>*/\n\ndef tags(values: list[str]) -> list[str]:\n    # /*<implement>*/\n    seen, result = set(), []\n    for value in values:\n        display = value.strip()\n        key = display.casefold()\n        if key and key not in seen:\n            seen.add(key)\n            result.append(display)\n    return result\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    c = Cart(); c.add(\"book\", 2); c.add(\"book\", 1)\n    copy = c.snapshot(); copy[\"book\"][\"count\"] = 999\n    assert c.snapshot()[\"book\"][\"count\"] == 3\n    assert tags([\" Java \", \"java\", \"C\", \"\"]) == [\"Java\", \"C\"]\n", "dict \u4fdd\u7559\u63d2\u5165\u987a\u5e8f\uff1b\u5d4c\u5957\u5b57\u5178\u9700\u6df1\u590d\u5236\uff0c\u6d45 copy \u4ecd\u5171\u4eab\u6761\u76ee\u3002\u6807\u7b7e\u663e\u793a\u4fdd\u7559\u9996\u6b21\u5199\u6cd5\uff0ccasefold \u7528\u4f5c\u53bb\u91cd\u952e\u3002");
        PythonMaterials.add(linkedHashMap, "functions", "def add_task(title: str, *, tasks: list[str] | None = None) -> list[str]:\n    # \u5951\u7ea6\uff1a\u4e0d\u4fee\u6539\u663e\u5f0f\u4f20\u5165\u7684\u5217\u8868\uff0c\u8fd4\u56de\u65b0\u6279\u6b21\uff1btasks \u4e3a\u4ec5\u5173\u952e\u5b57\u53c2\u6570\u3002\n    # /*<implement>*/\n    if not isinstance(title, str) or not title.strip():\n        raise ValueError(\"\u4efb\u52a1\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a\")\n    result = [] if tasks is None else list(tasks)\n    result.append(title.strip())\n    return result\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    assert add_task(\"a\") == [\"a\"]\n    assert add_task(\"b\") == [\"b\"]\n    source = [\"old\"]\n    assert add_task(\"new\", tasks=source) == [\"old\", \"new\"]\n    assert source == [\"old\"]\n", "\u9ed8\u8ba4\u53c2\u6570\u5728\u51fd\u6570\u5b9a\u4e49\u65f6\u521b\u5efa\uff0c\u4e0d\u80fd\u7528 [] \u4fdd\u5b58\u6bcf\u6b21\u8c03\u7528\u72b6\u6001\u3002None \u54e8\u5175\u548c\u663e\u5f0f\u590d\u5236\u540c\u65f6\u907f\u514d\u9ed8\u8ba4\u5171\u4eab\u4e0e\u8c03\u7528\u65b9\u522b\u540d\u6c61\u67d3\u3002");
        PythonMaterials.add(linkedHashMap, "classes", "from dataclasses import dataclass, field\nfrom typing import Protocol\n\n@dataclass\nclass Notice:\n    text: str\n    recipients: list[str] = field(default_factory=list)\n\n    def __post_init__(self):\n        # /*<implement>*/\n        if not isinstance(self.text, str) or not self.text.strip():\n            raise ValueError(\"\u6d88\u606f\u4e0d\u80fd\u4e3a\u7a7a\")\n        if any(not isinstance(r, str) or not r.strip() for r in self.recipients):\n            raise ValueError(\"\u6536\u4ef6\u4eba\u4e0d\u80fd\u4e3a\u7a7a\")\n        self.recipients = list(self.recipients)\n        # /*</implement>*/\n\nclass Channel(Protocol):\n    def send(self, notice: Notice) -> str: ...\n\nclass Email:\n    def send(self, notice: Notice) -> str:\n        # /*<implement>*/\n        return \"email:\" + notice.text\n        # /*</implement>*/\n\nclass Inbox:\n    def send(self, notice: Notice) -> str:\n        # /*<implement>*/\n        return \"inbox:\" + notice.text\n        # /*</implement>*/\n\ndef notify(channel: Channel, notice: Notice) -> str:\n    return channel.send(notice)\n\nif __name__ == \"__main__\":\n    a, b = Notice(\"hello\"), Notice(\"world\")\n    a.recipients.append(\"a@example.test\")\n    assert not b.recipients\n    assert notify(Email(), a) == \"email:hello\"\n    assert notify(Inbox(), a) == \"inbox:hello\"\n", "\u7528\u7ec4\u5408\u66ff\u6362\u6e20\u9053\uff0c\u8fd4\u56de\u503c\u662f\u79bb\u7ebf\u4f20\u8f93\u793a\u610f\u800c\u975e\u5b9e\u9645\u53d1\u4fe1\u3002default_factory \u9694\u79bb\u9ed8\u8ba4\u5217\u8868\uff0c\u6784\u9020\u65f6\u590d\u5236\u5916\u90e8\u5217\u8868\uff1b\u516c\u5f00\u53ef\u53d8\u5b57\u6bb5\u540e\u7eed\u4ecd\u53ef\u88ab\u4fee\u6539\uff0c\u751f\u4ea7\u53ef\u6539\u4e0d\u53ef\u53d8\u6a21\u578b\u3002");
        PythonMaterials.add(linkedHashMap, "exceptions", "from pathlib import Path\n\nclass ImportFailure(Exception):\n    pass\n\ndef load(path: Path) -> tuple[list[int], list[int]]:\n    # \u8fd4\u56de\u5408\u6cd5\u6570\u5b57\u4e0e\u975e\u6cd5\u884c\u53f7\uff1b\u4e0d\u5b58\u5728\u3001\u6743\u9650\u4e0d\u8db3\u4ecd\u4fdd\u7559\u539f\u5f02\u5e38\u7c7b\u578b\u3002\n    # /*<implement>*/\n    values, bad = [], []\n    try:\n        with path.open(encoding=\"utf-8\") as stream:\n            for number, line in enumerate(stream, 1):\n                try:\n                    values.append(int(line))\n                except ValueError:\n                    bad.append(number)\n    except (FileNotFoundError, PermissionError):\n        raise\n    except (OSError, UnicodeError) as exc:\n        raise ImportFailure(\"\u8bfb\u53d6\u5931\u8d25\") from exc\n    return values, bad\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    import tempfile\n    with tempfile.TemporaryDirectory() as directory:\n        p = Path(directory) / \"data.txt\"\n        p.write_text(\"1\\nbad\\n2\\n\", encoding=\"utf-8\")\n        assert load(p) == ([1, 2], [2])\n        try:\n            load(p.parent / \"missing\")\n        except FileNotFoundError:\n            pass\n        else:\n            raise AssertionError(\"\u5e94\u62a5\u544a\u4e0d\u5b58\u5728\")\n", "with \u4fdd\u8bc1\u6240\u6709\u5f02\u5e38\u8def\u5f84\u5173\u95ed\u6587\u4ef6\u3002\u884c\u9519\u8bef\u7ee7\u7eed\uff0c\u6587\u4ef6\u4e0d\u5b58\u5728\u548c\u6743\u9650\u4e0d\u8db3\u72ec\u7acb\u66b4\u9732\uff1b\u5176\u4ed6\u8bfb\u53d6/\u7f16\u7801\u5931\u8d25\u901a\u8fc7\u81ea\u5b9a\u4e49\u5f02\u5e38\u4fdd\u7559\u539f\u56e0\u94fe\u3002\u6743\u9650\u5931\u8d25\u5b9c\u7528 mock\uff0c\u907f\u514d\u4f9d\u8d56\u7ba1\u7406\u5458\u6743\u9650\u3002");
        PythonMaterials.add(linkedHashMap, "modules", "# \u6587\u4ef6\u8fb9\u754c\u89c1\u4e0b\u65b9\u89e3\u91ca\uff1b\u6b64\u5355\u6587\u4ef6\u4fdd\u7559\u53ef\u76f4\u63a5\u8fd0\u884c\u7684\u6559\u5b66\u5165\u53e3\u3002\nimport argparse\n\ndef parse_quantity(text: str) -> int:\n    # /*<implement>*/\n    count = int(text)\n    if count <= 0:\n        raise ValueError(\"\u6570\u91cf\u5fc5\u987b\u4e3a\u6b63\")\n    return count\n    # /*</implement>*/\n\ndef run(argv: list[str] | None = None) -> int:\n    # /*<implement>*/\n    parser = argparse.ArgumentParser()\n    parser.add_argument(\"quantity\", type=parse_quantity)\n    args = parser.parse_args(argv)\n    print(args.quantity * 199)\n    return 0\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    raise SystemExit(run())\n", "\u5355\u6587\u4ef6\u5165\u53e3\u7b54\u6848\u5c55\u793a\u4e86\u89e3\u6790/\u4e1a\u52a1\u8fb9\u754c\uff1b\u5b8c\u6574\u5305\u62c6\u5206\u8fd8\u9700\u751f\u6210 parser.py\u3001service.py\u3001__main__.py\uff0c\u540e\u7eed\u7531\u591a\u6587\u4ef6\u6750\u6599\u8865\u9f50\u3002venv: python -m venv .venv\uff1b\u65e0\u7b2c\u4e09\u65b9\u4f9d\u8d56\u3002\u6a21\u5757\u5bfc\u5165\u4ec5\u5b9a\u4e49\u51fd\u6570\uff0c\u4e0d\u6267\u884c\u4efb\u52a1\u3002");
        PythonMaterials.add(linkedHashMap, "files", "import json\nimport os\nimport tempfile\nfrom pathlib import Path\n\ndef save(root: Path, name: str, data: dict) -> Path:\n    # /*<implement>*/\n    if not name or name in (\".\", \"..\") or any(c in name for c in (\"/\", \"\\\\\", \":\")):\n        raise ValueError(\"\u53ea\u5141\u8bb8\u666e\u901a\u6587\u4ef6\u540d\")\n    root = root.resolve(strict=True)\n    target = root / name\n    if target.is_symlink() or target.is_dir():\n        raise ValueError(\"\u62d2\u7edd\u94fe\u63a5\u6216\u76ee\u5f55\")\n    payload = json.dumps(data, ensure_ascii=False, allow_nan=False)\n    temporary = None\n    try:\n        with tempfile.NamedTemporaryFile(mode=\"w\", encoding=\"utf-8\", dir=root, delete=False) as stream:\n            temporary = Path(stream.name)\n            stream.write(payload)\n            stream.flush()\n            os.fsync(stream.fileno())\n        os.replace(temporary, target)\n    finally:\n        if temporary is not None:\n            temporary.unlink(missing_ok=True)\n    return target\n    # /*</implement>*/\n\ndef load(path: Path) -> dict:\n    # /*<implement>*/\n    with path.open(encoding=\"utf-8\") as stream:\n        value = json.load(stream)\n    if not isinstance(value, dict):\n        raise ValueError(\"\u914d\u7f6e\u5fc5\u987b\u4e3a\u5bf9\u8c61\")\n    return value\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    with tempfile.TemporaryDirectory() as d:\n        assert load(save(Path(d), \"config.json\", {\"\u540d\u79f0\": \"\u4e2d\u6587\"})) == {\"\u540d\u79f0\": \"\u4e2d\u6587\"}\n        try:\n            save(Path(d), \"../escape\", {})\n        except ValueError:\n            pass\n        else:\n            raise AssertionError(\"\u5fc5\u987b\u62d2\u7edd\u7a7f\u8d8a\")\n", "\u5e8f\u5217\u5316\u5148\u4e8e\u66ff\u6362\uff0c\u5931\u8d25\u4e0d\u4f1a\u5148\u6e05\u7a7a\u65e7\u914d\u7f6e\uff1b\u4e34\u65f6\u6587\u4ef6\u540c\u76ee\u5f55\u3001\u5173\u95ed\u540e os.replace\uff0cfinally \u6e05\u7406\u3002\u6b64\u4f8b\u4e0d\u9632\u6076\u610f\u5e76\u53d1\u76ee\u5f55\u66ff\u6362\uff0c\u4e5f\u4e0d\u627f\u8bfa\u65ad\u7535\u6301\u4e45\u6027\uff1bJSONDecodeError \u643a\u5e26\u4f4d\u7f6e\u4f9b\u8c03\u7528\u65b9\u8bca\u65ad\u3002");
        PythonMaterials.add(linkedHashMap, "iterators", "from pathlib import Path\nfrom contextlib import closing\nfrom collections.abc import Iterator\n\ndef matching(path: Path, keyword: str) -> Iterator[str]:\n    # /*<implement>*/\n    with path.open(encoding=\"utf-8\") as stream:\n        for line in stream:\n            if keyword in line:\n                yield line.rstrip(\"\\n\")\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    import tempfile\n    with tempfile.TemporaryDirectory() as d:\n        p = Path(d) / \"log\"\n        p.write_text(\"ok\\nERROR first\\nERROR second\\n\", encoding=\"utf-8\")\n        with closing(matching(p, \"ERROR\")) as lines:\n            assert next(lines) == \"ERROR first\"\n        assert list(matching(p, \"missing\")) == []\n", "\u751f\u6210\u5668\u9010\u884c\u8bfb\u53d6\uff0c\u6587\u4ef6\u7531\u751f\u6210\u5668\u62e5\u6709\uff1b\u63d0\u524d\u505c\u6b62\u5fc5\u987b close\uff0c\u793a\u4f8b\u7528 closing \u4fdd\u8bc1\u3002\u60f0\u6027\u8bfb\u53d6\u610f\u5473\u7740 IO \u5f02\u5e38\u5728\u8fed\u4ee3\u65f6\u51fa\u73b0\uff0c\u4e0d\u5728\u521b\u5efa\u751f\u6210\u5668\u65f6\u51fa\u73b0\u3002");
        PythonMaterials.add(linkedHashMap, "decorators", "from functools import wraps\nfrom time import perf_counter\n\ndef timed(record):\n    def decorate(function):\n        @wraps(function)\n        def wrapper(*args, **kwargs):\n            # /*<implement>*/\n            start = perf_counter()\n            try:\n                return function(*args, **kwargs)\n            finally:\n                elapsed = perf_counter() - start\n                try:\n                    record(function.__name__, elapsed)\n                except Exception:\n                    pass  # \u89c2\u6d4b\u5931\u8d25\u4e0d\u80fd\u66ff\u6362\u4e1a\u52a1\u7ed3\u679c/\u539f\u5f02\u5e38\uff1b\u751f\u4ea7\u5e94\u63a5\u72ec\u7acb\u8bca\u65ad\n            # /*</implement>*/\n        return wrapper\n    return decorate\n\nif __name__ == \"__main__\":\n    events = []\n    @timed(lambda name, duration: events.append((name, duration)))\n    def divide(a, b):\n        \"\u9664\u6cd5\u793a\u4f8b\"\n        return a / b\n    assert divide(6, b=2) == 3\n    assert divide.__name__ == \"divide\" and divide.__doc__ == \"\u9664\u6cd5\u793a\u4f8b\"\n    try:\n        divide(1, 0)\n    except ZeroDivisionError:\n        pass\n    else:\n        raise AssertionError()\n    assert len(events) == 2 and all(t >= 0 for _, t in events)\n", "wraps \u4fdd\u7559\u5143\u6570\u636e\uff1bfinally \u540c\u65f6\u8986\u76d6\u6210\u529f/\u5931\u8d25\uff0c\u53ea\u8bb0\u5f55\u51fd\u6570\u540d\u548c\u8017\u65f6\uff0c\u4e0d\u8bb0\u5f55\u53c2\u6570\u3002\u53ea\u5728\u72ec\u7acb\u89c2\u6d4b\u8fb9\u754c\u541e\u6389\u8bb0\u5f55\u5668\u5f02\u5e38\uff0c\u4e1a\u52a1\u5f02\u5e38\u539f\u6837\u4f20\u64ad\u3002");
        PythonMaterials.add(linkedHashMap, "typing", "from typing import Protocol\n\nclass Store(Protocol):\n    def put(self, key: str, value: str) -> None: ...\n    def get(self, key: str) -> str | None: ...\n\nclass MemoryStore:\n    def __init__(self):\n        self._data: dict[str, str] = {}\n\n    def put(self, key: str, value: str) -> None:\n        # /*<implement>*/\n        if not isinstance(key, str) or not key.strip() or not isinstance(value, str):\n            raise ValueError(\"\u975e\u6cd5\u952e\u503c\")\n        self._data[key] = value\n        # /*</implement>*/\n\n    def get(self, key: str) -> str | None:\n        # /*<implement>*/\n        if not isinstance(key, str) or not key.strip():\n            raise ValueError(\"\u975e\u6cd5\u952e\")\n        return self._data.get(key)\n        # /*</implement>*/\n\ndef greeting(store: Store, key: str) -> str:\n    value = store.get(key)\n    return \"missing\" if value is None else \"hello \" + value\n\nif __name__ == \"__main__\":\n    store = MemoryStore()\n    assert greeting(store, \"user\") == \"missing\"\n    store.put(\"user\", \"Ada\")\n    assert greeting(store, \"user\") == \"hello Ada\"\n", "\u7ed3\u6784\u5316\u534f\u8bae\u65e0\u9700\u7ee7\u627f\uff1bNone \u8868\u793a\u4e0d\u5b58\u5728\uff0c\u7a7a\u5b57\u7b26\u4e32\u662f\u5408\u6cd5\u5df2\u5b58\u503c\u3002\u53ef\u9009\u5b89\u88c5 mypy \u540e\u6267\u884c python -m mypy practice.py\uff1b\u7c7b\u578b\u63d0\u793a\u4e0d\u66ff\u4ee3\u5916\u90e8\u8f93\u5165\u8fd0\u884c\u65f6\u6821\u9a8c\u3002");
        PythonMaterials.add(linkedHashMap, "testing", "import unittest\nfrom unittest.mock import Mock\n\nclass OrderService:\n    def __init__(self, mailer):\n        self.mailer = mailer\n        self.orders = []\n\n    def create(self, email: str, amount: int) -> int:\n        # /*<implement>*/\n        if not email or type(amount) is not int or amount <= 0:\n            raise ValueError(\"\u975e\u6cd5\u8ba2\u5355\")\n        self.mailer.send(email, amount)\n        self.orders.append((email, amount))\n        return len(self.orders)\n        # /*</implement>*/\n\nclass ServiceTests(unittest.TestCase):\n    def setUp(self):\n        self.mailer = Mock()\n        self.service = OrderService(self.mailer)\n\n    def test_success(self):\n        # /*<implement>*/\n        self.assertEqual(self.service.create(\"a@example.test\", 100), 1)\n        self.mailer.send.assert_called_once_with(\"a@example.test\", 100)\n        self.assertEqual(self.service.orders, [(\"a@example.test\", 100)])\n        # /*</implement>*/\n\n    def test_failure(self):\n        # /*<implement>*/\n        self.mailer.send.side_effect = OSError(\"offline\")\n        with self.assertRaises(OSError):\n            self.service.create(\"a@example.test\", 100)\n        self.assertEqual(self.service.orders, [])\n        # /*</implement>*/\n\n    def test_invalid(self):\n        # /*<implement>*/\n        with self.assertRaises(ValueError):\n            self.service.create(\"\", -1)\n        self.mailer.send.assert_not_called()\n        # /*</implement>*/\n\nif __name__ == \"__main__\":\n    unittest.main()\n", "\u6bcf\u6b21 setUp \u521b\u5efa\u72ec\u7acb\u72b6\u6001\uff1b\u53ea mock \u5916\u90e8\u90ae\u4ef6\uff0c\u4e0d\u66ff\u6362\u88ab\u6d4b\u4e1a\u52a1\u65b9\u6cd5\u3002\u5b9a\u4e49\u53d1\u9001\u5931\u8d25\u4e0d\u5199\u5165\u8ba2\u5355\u7684\u6559\u5b66\u7b56\u7565\uff0c\u751f\u4ea7\u9700\u6301\u4e45\u5316\u4e8b\u52a1/outbox\uff0c\u4e0d\u80fd\u8ba4\u4e3a\u90ae\u4ef6\u4e0e\u6570\u636e\u5e93\u5177\u5907\u539f\u5b50\u6027\u3002");
        PythonMaterials.add(linkedHashMap, "concurrency", "from threading import Lock, Thread, Barrier\n\nclass Inventory:\n    def __init__(self, stock: int):\n        if type(stock) is not int or stock < 0:\n            raise ValueError(\"\u975e\u6cd5\u5e93\u5b58\")\n        self._stock = stock\n        self._lock = Lock()\n\n    def reserve(self, count: int) -> bool:\n        # /*<implement>*/\n        if type(count) is not int or count <= 0:\n            raise ValueError(\"\u975e\u6cd5\u6570\u91cf\")\n        with self._lock:\n            if self._stock < count:\n                return False\n            self._stock -= count\n            return True\n        # /*</implement>*/\n\n    def remaining(self) -> int:\n        with self._lock:\n            return self._stock\n\ndef stress(rounds=20):\n    # /*<implement>*/\n    for _ in range(rounds):\n        inventory = Inventory(100)\n        start = Barrier(20)\n        results = [False] * 20\n        def worker(index):\n            start.wait()\n            results[index] = inventory.reserve(10)\n        threads = [Thread(target=worker, args=(i,)) for i in range(20)]\n        for thread in threads:\n            thread.start()\n        for thread in threads:\n            thread.join()\n        assert sum(results) == 10 and inventory.remaining() == 0\n    # /*</implement>*/\n\nif __name__ == \"__main__\":\n    stress()\n", "\u68c0\u67e5\u548c\u6263\u51cf\u5728\u540c\u4e00\u4e34\u754c\u533a\uff0cwith \u5373\u4f7f\u5f02\u5e38\u4e5f\u91ca\u653e\u9501\uff1b\u7ed3\u679c\u5404\u5199\u72ec\u7acb\u69fd\u4f4d\u5e76\u5728 join \u540e\u7edf\u8ba1\u3002\u6d4b\u8bd5\u4e0d\u662f\u5f62\u5f0f\u5316\u8bc1\u660e\uff0cGIL \u4e0d\u80fd\u4ee3\u66ff\u4e1a\u52a1\u9501\uff0c\u4e5f\u4e0d\u652f\u6301\u591a\u8fdb\u7a0b\u5e93\u5b58\u3002");
        PythonMaterials.add(linkedHashMap, "asyncio", "import asyncio\n\nasync def batch(values, limit: int, timeout: float):\n    # \u5951\u7ea6\uff1a\u5931\u8d25\u4f5c\u4e3a\u7ed3\u679c\u8fd4\u56de\uff1b\u5916\u90e8\u53d6\u6d88\u5219\u4f20\u64ad\uff0c\u5e76\u7b49\u5f85\u5168\u90e8\u5b50\u4efb\u52a1\u9000\u51fa\u3002\n    # /*<implement>*/\n    if type(limit) is not int or limit <= 0 or timeout <= 0:\n        raise ValueError(\"\u975e\u6cd5\u5e76\u53d1\u6570\u6216\u8d85\u65f6\")\n    gate = asyncio.Semaphore(limit)\n    active, peak = 0, 0\n    async def worker(value):\n        nonlocal active, peak\n        async with gate:\n            active += 1\n            peak = max(peak, active)\n            try:\n                async with asyncio.timeout(timeout):\n                    await asyncio.sleep(value)\n                    return value\n            finally:\n                active -= 1\n    tasks = [asyncio.create_task(worker(value)) for value in values]\n    try:\n        return await asyncio.gather(*tasks, return_exceptions=True), peak\n    finally:\n        for task in tasks:\n            if not task.done():\n                task.cancel()\n        await asyncio.gather(*tasks, return_exceptions=True)\n    # /*</implement>*/\n\nasync def check():\n    results, peak = await batch([0.001, 0.1, 0.001], 2, 0.02)\n    assert peak <= 2 and isinstance(results[1], TimeoutError)\n    task = asyncio.create_task(batch([10, 10], 1, 20))\n    await asyncio.sleep(0)\n    task.cancel()\n    try:\n        await task\n    except asyncio.CancelledError:\n        pass\n    else:\n        raise AssertionError(\"\u5e94\u4f20\u64ad\u53d6\u6d88\")\n    assert not [t for t in asyncio.all_tasks() if t is not asyncio.current_task() and not t.done()]\n\nif __name__ == \"__main__\":\n    asyncio.run(check())\n", "\u4fe1\u53f7\u91cf\u9650\u5236\u8fd0\u884c\u4e2d\u7684\u64cd\u4f5c\uff0c\u8d85\u65f6\u4ece\u83b7\u53d6\u8bb8\u53ef\u540e\u5f00\u59cb\uff0cfinally \u64a4\u9500\u5e76\u7b49\u5f85\u5b50\u4efb\u52a1\u3002\u6240\u6709\u8f93\u5165\u4ecd\u5404\u521b\u5efa\u4e00\u4e2a Task\uff0c\u53ea\u9002\u5408\u6709\u9650\u6279\u6b21\uff1b\u5927\u89c4\u6a21\u8f93\u5165\u5e94\u6539\u56fa\u5b9a worker+\u6709\u754c Queue\uff0c\u907f\u514d\u628a\u5e76\u53d1\u4e0a\u9650\u8bef\u8ba4\u4e3a\u5185\u5b58\u4e0a\u9650\u3002");
        linkedHashMap.put("python-adv-parser", new ExerciseMaterial("practice.py", """
def parse_csv(line: str) -> list[str]:
    # /*<implement>*/
    if line is None:
        raise TypeError("line must be str")
    fields: list[str] = []
    current: list[str] = []
    in_quotes = False
    field_start = True
    for ch in line:
        if in_quotes:
            if ch == '"':
                in_quotes = False
            else:
                current.append(ch)
        elif ch == '"' and field_start:
            in_quotes = True
            field_start = False
        elif ch == ",":
            fields.append("".join(current))
            current = []
            field_start = True
        else:
            field_start = False
            current.append(ch)
    if in_quotes:
        raise ValueError("unterminated quote")
    fields.append("".join(current))
    return fields
    # /*</implement>*/
""", "状态机用 in_quotes 区分引号内外；字段起始位置决定引号是开启还是普通字符。Python 中空字符串迭代不会执行循环，末尾统一 append 当前缓冲即可返回 ['']。"));
        linkedHashMap.put("python-adv-stat", new ExerciseMaterial("practice.py", """
from decimal import Decimal, InvalidOperation


def summary(rows):
    # /*<implement>*/
    result = {}
    for category, amount in rows:
        if not category or not str(category).strip():
            raise ValueError("category required")
        try:
            value = Decimal(str(amount))
        except (InvalidOperation, TypeError) as exc:
            raise ValueError(f"invalid amount: {amount!r}") from exc
        if value < 0:
            raise ValueError("amount must be non-negative")
        entry = result.setdefault(category, {"count": 0, "total": Decimal("0"), "max": Decimal("0")})
        entry["count"] += 1
        entry["total"] += value
        if value > entry["max"]:
            entry["max"] = value
    return result
    # /*</implement>*/
""", "用 setdefault 初始化每个分类的统计项；Decimal 从字符串构造避免 float 二进制误差；非法输入用 `raise ... from` 保留原因。空 rows 返回 {}。"));
        linkedHashMap.put("python-chal-interval", new ExerciseMaterial("practice.py", """
def merge(intervals):
    # /*<implement>*/
    parsed = []
    for interval in intervals:
        if len(interval) != 2:
            raise ValueError("each interval must have two elements")
        start, end = interval
        if start > end:
            raise ValueError("start must not exceed end")
        parsed.append((start, end))
    parsed.sort()
    merged = []
    for start, end in parsed:
        if merged and start <= merged[-1][1] + 1:
            merged[-1] = (merged[-1][0], max(merged[-1][1], end))
        else:
            merged.append((start, end))
    return merged
    # /*</implement>*/


def coverage(merged):
    # /*<implement>*/
    return sum(end - start + 1 for start, end in merged)
    # /*</implement>*/
""", "先把输入规范成 tuple 列表再排序，避免修改调用方数据；合并时判断 `start <= last_end + 1` 即可把相邻闭区间合并。coverage 利用闭区间长度 end-start+1 求和。"));
        linkedHashMap.put("python-chal-graph", new ExerciseMaterial("practice.py", """
from collections import deque


def topo_order(graph):
    # /*<implement>*/
    indegree = {node: 0 for node in graph}
    dependents = {node: [] for node in graph}
    for node, deps in graph.items():
        for dep in deps:
            if dep not in graph:
                raise ValueError(f"unknown dependency: {dep}")
            indegree[node] += 1
            dependents[dep].append(node)
    ready = deque(node for node in graph if indegree[node] == 0)
    order = []
    while ready:
        node = ready.popleft()
        order.append(node)
        for nxt in dependents[node]:
            indegree[nxt] -= 1
            if indegree[nxt] == 0:
                ready.append(nxt)
    if len(order) != len(graph):
        raise ValueError("cycle detected")
    return order
    # /*</implement>*/
""", "Kahn 算法：入度是每个节点的依赖数量，初始入度为 0 的节点按插入顺序进入 deque，保证同层稳定。若处理完的节点数少于节点总数说明存在环。未知依赖必须在计数前校验。"));
        linkedHashMap.put("python-chal-nested", new ExerciseMaterial("practice.py", """
def flatten(data, prefix=""):
    # /*<implement>*/
    flattened = {}
    if not isinstance(data, dict):
        return {prefix: data} if prefix else {}
    for key, value in data.items():
        path = f"{prefix}.{key}" if prefix else str(key)
        if isinstance(value, dict):
            if value:
                flattened.update(flatten(value, path))
        else:
            flattened[path] = value
    return flattened
    # /*</implement>*/


def get_path(data, path, default=None):
    # /*<implement>*/
    if not path:
        return data
    current = data
    for part in path.split("."):
        if not isinstance(current, dict) or part not in current:
            return default
        current = current[part]
    return current
    # /*</implement>*/
""", "flatten 递归处理嵌套 dict，空 dict 直接跳过（不产生条目），非 dict 叶子写入结果。get_path 逐层 split 下钻，任何一层缺失或不是 dict 就返回 default，路径为空返回整个 data。"));
        linkedHashMap.put("python-chal-token", new ExerciseMaterial("practice.py", """
import time


class TokenBucket:
    def __init__(self, capacity, refill_rate, time_func=None):
        # /*<implement>*/
        if capacity <= 0 or refill_rate <= 0:
            raise ValueError("capacity and refill_rate must be positive")
        self.capacity = capacity
        self.refill_rate = refill_rate
        self.time_func = time_func or time.monotonic
        self.tokens = float(capacity)
        self.last = self.time_func()
        # /*</implement>*/

    def _refill(self):
        # /*<implement>*/
        now = self.time_func()
        elapsed = max(0.0, now - self.last)
        self.tokens = min(float(self.capacity), self.tokens + elapsed * self.refill_rate)
        self.last = now
        # /*</implement>*/

    def try_acquire(self, tokens=1):
        # /*<implement>*/
        if not isinstance(tokens, int) or isinstance(tokens, bool) or tokens <= 0:
            raise ValueError("tokens must be a positive int")
        self._refill()
        if self.tokens >= tokens:
            self.tokens -= tokens
            return True
        return False
        # /*</implement>*/
""", "令牌桶按时间线性补充令牌，上限为 capacity。`_refill` 用注入的 time_func 计算经过时间，避免时间倒退时出现负补充（max(0.0, ...)）。被拒绝的请求不扣令牌。"));
        linkedHashMap.put("python-adv-thread-safe-counter", new ExerciseMaterial("practice.py", """
import itertools
import threading


class ShardedCounter:
    def __init__(self, parts=4):
        # /*<implement>*/
        if not isinstance(parts, int) or isinstance(parts, bool) or parts < 1 or parts > 64:
            raise ValueError("parts must be 1..64")
        self._parts = parts
        self._locks = [threading.Lock() for _ in range(parts)]
        self._counts = [0] * parts
        self._next = itertools.count()
        # /*</implement>*/

    def add(self, n=1):
        # /*<implement>*/
        i = next(self._next) % self._parts
        with self._locks[i]:
            self._counts[i] += n
        # /*</implement>*/

    def value(self):
        # /*<implement>*/
        total = 0
        for lock, count in zip(self._locks, self._counts):
            with lock:
                total += count
        return total
        # /*</implement>*/

    def snapshot(self):
        # /*<implement>*/
        vals = []
        for lock, count in zip(self._locks, self._counts):
            with lock:
                vals.append(count)
        return (min(vals), max(vals), sum(vals))
        # /*</implement>*/


class AtomicBool:
    def __init__(self, initial=False):
        # /*<implement>*/
        self._value = bool(initial)
        self._cond = threading.Condition()
        # /*</implement>*/

    def set(self, value):
        # /*<implement>*/
        with self._cond:
            self._value = bool(value)
            self._cond.notify_all()
        # /*</implement>*/

    def value(self):
        # /*<implement>*/
        with self._cond:
            return self._value
        # /*</implement>*/

    def wait_for(self, expected, timeout):
        # /*<implement>*/
        with self._cond:
            return self._cond.wait_for(lambda: self._value == bool(expected), timeout=timeout)
        # /*</implement>*/
""", "每个分片独立加锁，累加时按轮询选择分片，避免所有线程争用同一把锁；value 求和无需加锁即可读到近似一致的值。AtomicBool 用 Condition.wait_for 实现带超时的等待。"));
        return Map.copyOf(linkedHashMap);
    }
}

