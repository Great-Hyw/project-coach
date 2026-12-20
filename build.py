"""Build the restored IDEA plugin without Gradle or downloaded dependencies."""
import argparse
from pathlib import Path
import shutil
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parent
NAME = "project-coach-0.9.17-restored"


def archive(target, entries):
    """Use fixed metadata and sorted names for repeatable ZIP/JAR packaging."""
    with zipfile.ZipFile(target, "w", compression=zipfile.ZIP_DEFLATED) as output:
        for name, data in sorted(entries):
            info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.create_system = 3
            info.external_attr = 0o100644 << 16
            output.writestr(info, data)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--idea", type=Path,
                        default=Path("C:/Program Files/JetBrains/IntelliJ IDEA 2026.3.1"))
    parser.add_argument("--java-home", type=Path,
                        help="JDK 25 home (defaults to IDEA/jbr)")
    args = parser.parse_args()
    idea = args.idea.resolve()
    java_home = (args.java_home or idea / "jbr").resolve()
    javac = java_home / "bin" / ("javac.exe" if (java_home / "bin/javac.exe").exists() else "javac")
    sources = sorted((ROOT / "src/main/java").rglob("*.java"))
    resources = ROOT / "src/main/resources"
    if not javac.is_file():
        parser.error(f"javac not found: {javac}")
    if not (idea / "lib").is_dir():
        parser.error(f"IDEA platform libraries not found: {idea / 'lib'}")
    if not sources:
        parser.error("No Java sources found under src/main/java")
    if not (resources / "META-INF/plugin.xml").is_file():
        parser.error("Missing src/main/resources/META-INF/plugin.xml")

    classes = ROOT / "build/classes"
    dist = ROOT / "dist"
    # Only this script's fixed build/classes output is replaced, never source files.
    if classes.is_symlink():
        raise RuntimeError(f"Refusing to clear a symlink: {classes}")
    if classes.exists():
        shutil.rmtree(classes)
    classes.mkdir(parents=True)
    dist.mkdir(exist_ok=True)
    command = [str(javac), "-J-Duser.language=en", "--release", "21", "-encoding", "UTF-8",
               "-classpath", str(idea / "lib/*"), "-d", str(classes)]
    command.extend(str(source) for source in sources)
    subprocess.run(command, cwd=ROOT, check=True)
    shutil.copytree(resources, classes, dirs_exist_ok=True)

    jar = dist / f"{NAME}.jar"
    archive(jar, [(path.relative_to(classes).as_posix(), path.read_bytes())
                  for path in classes.rglob("*") if path.is_file()])
    install_zip = dist / f"{NAME}.zip"
    archive(install_zip, [(f"project-coach/lib/{jar.name}", jar.read_bytes())])

    # Explicit source-only allowlist: no build, dist, tools, IDE caches or local secrets.
    source_files = [path for path in (ROOT / "src").rglob("*") if path.is_file()]
    source_files.append(ROOT / "build.py")
    source_files.extend(path for path in ROOT.iterdir()
                        if path.is_file() and (path.name.lower().startswith("readme")
                                               or path.name.lower().startswith("license")))
    source_zip = dist / f"{NAME}-sources.zip"
    archive(source_zip, [(f"{NAME}/{path.relative_to(ROOT).as_posix()}", path.read_bytes())
                         for path in source_files])
    print(f"Compiled {len(sources)} Java source files")
    for path in (jar, install_zip, source_zip):
        print(path)


if __name__ == "__main__":
    main()
