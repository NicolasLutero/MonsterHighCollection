#!/usr/bin/env python3
"""Install mobile dependencies, sync Capacitor, and build a debug Android APK."""

from __future__ import annotations

import os
import re
import shutil
import subprocess
import sys
from pathlib import Path


MOBILE_DIR = Path(__file__).resolve().parent
APK_PATH = Path("app") / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"


def find_executable(name: str, candidates: tuple[Path, ...] = ()) -> Path | None:
    found = shutil.which(name)
    if found:
        return Path(found)
    for candidate in candidates:
        if candidate.is_file():
            return candidate
    return None


def run(command: list[str], cwd: Path, env: dict[str, str]) -> None:
    printable = subprocess.list2cmdline(command) if os.name == "nt" else " ".join(command)
    print(f"\n> {printable}", flush=True)
    try:
        result = subprocess.run(
            command,
            cwd=cwd,
            env=env,
            check=False,
            shell=os.name == "nt" and command[0].lower().endswith((".cmd", ".bat")),
        )
    except OSError as error:
        raise RuntimeError(f"Não foi possível iniciar o comando: {error}") from error
    if result.returncode != 0:
        raise RuntimeError(f"Comando terminou com código {result.returncode}: {printable}")


def find_android_sdk() -> Path | None:
    candidates = [
        os.environ.get("ANDROID_HOME"),
        os.environ.get("ANDROID_SDK_ROOT"),
        str(Path.home() / "AppData" / "Local" / "Android" / "Sdk"),
    ]
    for candidate in candidates:
        if candidate and Path(candidate).is_dir():
            return Path(candidate).resolve()
    return None


def java_major(java: Path, env: dict[str, str]) -> int | None:
    result = subprocess.run(
        [str(java), "-version"],
        capture_output=True,
        text=True,
        check=False,
        env=env,
    )
    version_text = result.stderr + result.stdout
    match = re.search(r'version "(?:1\.)?(\d+)', version_text)
    return int(match.group(1)) if match else None


def java_candidates(env: dict[str, str]) -> list[Path]:
    executable_name = "java.exe" if os.name == "nt" else "java"
    candidates: list[Path] = []
    java_home = env.get("JAVA_HOME")
    if java_home:
        candidates.append(Path(java_home) / "bin" / executable_name)

    program_files = Path(os.environ.get("ProgramFiles", "C:/Program Files"))
    roots = (
        program_files / "Android" / "Android Studio" / "jbr",
        Path.home() / "AppData" / "Local" / "Programs" / "Android Studio" / "jbr",
        program_files / "Java",
        program_files / "Eclipse Adoptium",
        program_files / "Microsoft",
        program_files / "Zulu",
        program_files / "Amazon Corretto",
        Path.home() / "AppData" / "Local" / "Programs" / "Eclipse Adoptium",
    )
    for root in roots:
        if not root.is_dir():
            continue
        candidates.append(root / "bin" / executable_name)
        try:
            candidates.extend(
                child / "bin" / executable_name
                for child in root.iterdir()
                if child.is_dir()
            )
        except OSError:
            continue

    path_java = find_executable("java")
    if path_java:
        candidates.append(path_java)

    unique_candidates = list(dict.fromkeys(candidate.resolve() for candidate in candidates))
    return [candidate for candidate in unique_candidates if candidate.is_file()]


def main() -> int:
    node_dir = Path(os.environ.get("ProgramFiles", "C:/Program Files")) / "nodejs"
    node = find_executable("node", (node_dir / "node.exe",))
    npm = find_executable("npm.cmd", (node_dir / "npm.cmd",))
    if node is None or npm is None:
        print(
            "Node.js não encontrado. Instale Node.js LTS 22 ou superior em "
            "https://nodejs.org e execute este script novamente.",
            file=sys.stderr,
        )
        return 1

    version_result = subprocess.run(
        [str(node), "--version"], capture_output=True, text=True, check=False
    )
    version_match = re.search(r"v?(\d+)\.(\d+)\.(\d+)", version_result.stdout)
    node_version = tuple(map(int, version_match.groups())) if version_match else None
    if version_result.returncode != 0 or node_version is None or node_version < (22, 12, 0):
        print("Este app requer Node.js 22.12 ou superior.", file=sys.stderr)
        return 1

    sdk = find_android_sdk()
    if sdk is None:
        print(
            "Android SDK não encontrado. Instale o Android Studio e o Android SDK, "
            "ou defina ANDROID_HOME para a pasta do SDK.",
            file=sys.stderr,
        )
        return 1

    env = os.environ.copy()
    env["ANDROID_HOME"] = str(sdk)
    env["ANDROID_SDK_ROOT"] = str(sdk)
    env["PATH"] = str(node_dir) + os.pathsep + env.get("PATH", "")

    candidates = java_candidates(env)
    if not candidates:
        print("Java não encontrado. Instale um JDK 17 ou use o JDK do Android Studio.", file=sys.stderr)
        return 1
    compatible_java = [
        (candidate, version)
        for candidate in candidates
        if (version := java_major(candidate, env)) is not None and 17 <= version <= 24
    ]
    if not compatible_java:
        found_versions = ", ".join(
            f"Java {version} ({candidate})"
            for candidate in candidates
            if (version := java_major(candidate, env)) is not None
        )
        print(
            "O Gradle deste projeto requer JDK 17–24. "
            f"Versões encontradas: {found_versions or 'nenhuma versão reconhecida'}.",
            file=sys.stderr,
        )
        return 1
    java, version = compatible_java[0]
    env["JAVA_HOME"] = str(java.parent.parent)
    env["PATH"] = str(java.parent) + os.pathsep + env["PATH"]

    android_dir = MOBILE_DIR / "android"
    gradle_wrapper = android_dir / ("gradlew.bat" if os.name == "nt" else "gradlew")
    try:
        print(f"Node.js {version_result.stdout.strip()} | Android SDK: {sdk}")
        if version is not None:
            print(f"Java {version} | {java}")

        if (MOBILE_DIR / "package-lock.json").is_file():
            run([str(npm), "ci"], MOBILE_DIR, env)
        else:
            run([str(npm), "install"], MOBILE_DIR, env)

        if not android_dir.is_dir():
            run([str(npm), "run", "android:add"], MOBILE_DIR, env)

        run([str(npm), "run", "android:sync"], MOBILE_DIR, env)
        if not gradle_wrapper.is_file():
            raise RuntimeError(f"Gradle Wrapper Android não encontrado: {gradle_wrapper}")
        run([str(gradle_wrapper), "assembleDebug"], android_dir, env)

        apk = android_dir / APK_PATH
        if not apk.is_file():
            raise RuntimeError(f"O build terminou, mas o APK esperado não foi encontrado: {apk}")
        print(f"\nAPK gerado com sucesso:\n{apk}")
        return 0
    except RuntimeError as error:
        print(f"\nFalha ao gerar APK: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
