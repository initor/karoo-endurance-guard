# Human-facing command facade. The Gradle Wrapper remains the canonical
# build system (docs/spec/04-build-toolchain.md).

default:
    @just --list

test:
    ./gradlew --no-daemon :engine:test

lint:
    ./gradlew --no-daemon :app:lintDebug

apk:
    ./gradlew --no-daemon :app:assembleDebug

check:
    ./gradlew --no-daemon :engine:test :app:lintDebug :app:assembleDebug

clean:
    ./gradlew --no-daemon clean
