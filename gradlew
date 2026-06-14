#!/usr/bin/env sh
set -eu

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
GRADLE_VERSION="8.14.3"
GRADLE_HOME="$APP_HOME/.gradle/local-gradle/gradle-$GRADLE_VERSION"
GRADLE_ZIP="$APP_HOME/.gradle/local-gradle/gradle-$GRADLE_VERSION-bin.zip"
GRADLE_URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
LOCAL_JAVA_HOME="$APP_HOME/.gradle/local-jdk/Contents/Home"
LOCAL_ANDROID_HOME="$APP_HOME/.gradle/android-sdk"

if [ -x "$LOCAL_JAVA_HOME/bin/java" ] && [ -z "${JAVA_HOME:-}" ]; then
  export JAVA_HOME="$LOCAL_JAVA_HOME"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

if [ -d "$LOCAL_ANDROID_HOME/platforms" ] && [ -z "${ANDROID_HOME:-}" ]; then
  export ANDROID_HOME="$LOCAL_ANDROID_HOME"
  export ANDROID_SDK_ROOT="$LOCAL_ANDROID_HOME"
fi

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$APP_HOME/.gradle/local-gradle"
  if [ ! -f "$GRADLE_ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -L "$GRADLE_URL" -o "$GRADLE_ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$GRADLE_ZIP" "$GRADLE_URL"
    else
      echo "需要 curl 或 wget 下载 Gradle $GRADLE_VERSION" >&2
      exit 1
    fi
  fi
  unzip -q "$GRADLE_ZIP" -d "$APP_HOME/.gradle/local-gradle"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
