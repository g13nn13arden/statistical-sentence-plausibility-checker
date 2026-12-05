#!/usr/bin/env python3
"""Compile the recovered listings without changing their Java source."""
from pathlib import Path
import shutil
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def main():
    javac = shutil.which('javac')
    java = shutil.which('java')
    if javac:
        compiler = [javac]
    elif java:
        compiler = [java, 'com.sun.tools.javac.Main']
    else:
        raise SystemExit('Install a Java Development Kit (JDK 8 or later) first.')
    for system, main_class in [('full', 'Application'), ('lite', 'Main')]:
        classes = ROOT / 'build' / system
        if classes.exists():
            shutil.rmtree(classes)
        classes.mkdir(parents=True)
        sources = sorted((ROOT / 'src' / system).glob('*.java'))
        subprocess.run(compiler + ['-encoding', 'UTF-8', '-source', '8', '-target', '8',
                                   '-Xlint:-options', '-d', str(classes)] + [str(p) for p in sources],
                       check=True, cwd=ROOT)
        jar = ROOT / 'docs' / 'app' / ('ProjectFull.jar' if system == 'full' else 'ProjectLite.jar')
        jar.parent.mkdir(parents=True, exist_ok=True)
        entries = {'META-INF/MANIFEST.MF': f'Manifest-Version: 1.0\r\nMain-Class: {main_class}\r\n\r\n'.encode()}
        for path in sorted(classes.rglob('*.class')):
            entries[path.relative_to(classes).as_posix()] = path.read_bytes()
        # Original classpath icons can be added here if they are recovered.
        resources = ROOT / 'resources' / system
        if resources.exists():
            for path in sorted(resources.rglob('*')):
                if path.is_file() and path.suffix.lower() in ('.png', '.gif'):
                    entries[path.relative_to(resources).as_posix()] = path.read_bytes()
        with zipfile.ZipFile(jar, 'w', compression=zipfile.ZIP_DEFLATED) as archive:
            for name, data in sorted(entries.items()):
                info = zipfile.ZipInfo(name, (2010, 4, 26, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                info.external_attr = 0o100644 << 16
                archive.writestr(info, data)
        print(f'Built {jar.relative_to(ROOT)} ({jar.stat().st_size:,} bytes)')


if __name__ == '__main__':
    main()
