"""Runs the encryption tests on this computer, without Android Studio and without a phone.

It uses the Kotlin compiler inside a downloaded Gradle 8.9 (run `gradlew` once to get it) and Java 17.
Android's Parcelable is replaced by an empty stand-in, because it plays no part in the encryption.
AndroidSecretStore.kt is not covered: it needs a real phone.
"""
import glob
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "app", "src")
MAIN = os.path.join(SRC, "main", "java", "com", "example", "meshchat")
STAND_INS = {
    "Parcelable.kt": "package android.os\ninterface Parcelable\n",
    "Parcelize.kt": "package kotlinx.parcelize\nannotation class Parcelize\n",
}


def main():
    home = os.environ.get("GRADLE_USER_HOME") or os.path.join(os.path.expanduser("~"), ".gradle")
    found = glob.glob(os.path.join(home, "wrapper", "dists", "gradle-8.9-*", "*", "gradle-8.9", "lib"))
    if not found:
        sys.exit("Gradle 8.9 was not found. Run gradlew once, then try again.")

    def jars(*names):
        return os.pathsep.join(j for n in names for j in glob.glob(os.path.join(found[0], n + "-[0-9]*.jar")))

    compiler = jars("kotlin-compiler-embeddable", "kotlin-stdlib", "kotlin-reflect", "kotlin-script-runtime",
                    "kotlin-daemon-embeddable", "trove4j", "annotations")
    libraries = jars("kotlin-stdlib", "junit", "hamcrest-core")
    with tempfile.TemporaryDirectory() as tmp:
        for name, text in STAND_INS.items():
            with open(os.path.join(tmp, name), "w", encoding="utf-8") as f:
                f.write(text)
        out = os.path.join(tmp, "out")
        sources = [os.path.join(tmp, n) for n in STAND_INS] + [
            os.path.join(MAIN, "model", "MeshMessage.kt"),
            os.path.join(MAIN, "crypto", "CryptoManager.kt"),
            os.path.join(MAIN, "crypto", "KeyManager.kt"),
            os.path.join(SRC, "test", "java"),
        ]
        print("Compiling the encryption code and its tests ...", flush=True)
        build = subprocess.run(["java", "-cp", compiler, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler", "-no-stdlib",
                                "-no-reflect", "-jvm-target", "17", "-cp", libraries, "-d", out, *sources],
                               capture_output=True, text=True, encoding="utf-8", errors="replace")
        if build.returncode:
            sys.exit(build.stdout + build.stderr)
        tests = subprocess.run(["java", "-cp", out + os.pathsep + libraries, "org.junit.runner.JUnitCore",
                                "com.example.meshchat.EncryptionTest"])
        return tests.returncode


if __name__ == "__main__":
    sys.exit(main())
