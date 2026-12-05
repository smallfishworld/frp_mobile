#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
cache="${FRPC_BUILD_CACHE:-$HOME/.cache/frpc-mobile}"
sdk="${FRPC_ANDROID_SDK:-$cache/sdk35}"
tools="${FRPC_ANDROID_BUILD_TOOLS:-$sdk/android-15}"
platform="$sdk/android-35/android.jar"
export JAVA_HOME="${JAVA_HOME:-$HOME/.homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home}"
test -x "$JAVA_HOME/bin/javac"
test -f "$platform"
test -x "$tools/aapt2"

mkdir -p "$cache" dist
chmod 700 "$cache"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
abi="${1:-arm64}"
case "$abi" in
  arm64) android_abi=arm64-v8a ;;
  x86_64) android_abi=x86_64 ;;
  *) echo "Unsupported architecture: $abi (arm64, x86_64)" >&2; exit 2 ;;
esac
mkdir -p "$work/generated" "$work/classes" "$work/dex" "$work/lib/$android_abi"
if [[ "$abi" == arm64 ]]; then

frp="$cache/frp_0.72.0_android_arm64.tar.gz"
if [[ ! -f "$frp" ]]; then
  curl -fLsS --max-time 60 \
    https://github.com/fatedier/frp/releases/download/v0.72.0/frp_0.72.0_android_arm64.tar.gz \
    -o "$work/frp.tar.gz"
  mv "$work/frp.tar.gz" "$frp"
fi
printf '%s  %s\n' '096ef4ab7c89ce8893713eaad644fa1b6462ac97d2ae97b5a47890e0780ba3d4' "$frp" | shasum -a 256 -c
tar -xOf "$frp" frp_0.72.0_android_arm64/frpc > "$work/lib/$android_abi/libfrpc.so"
else
  # Upstream publishes Android ARM64 only. Build x86_64 from its pinned source.
  source="$work/frp-source"
  git init -q "$source"
  git -C "$source" fetch -q --depth 1 https://github.com/fatedier/frp.git bafec21abce5f91ae4a05b4bd19c55543c263128
  git -C "$source" checkout -q --detach FETCH_HEAD
  test "$(git -C "$source" rev-parse HEAD)" = bafec21abce5f91ae4a05b4bd19c55543c263128
  ndk="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"
  test -n "$ndk" || { echo "Set ANDROID_NDK_HOME for x86_64" >&2; exit 2; }
  host=linux-x86_64
  if [[ "$(uname -s)" == Darwin ]]; then host=darwin-x86_64; fi
  cc="$ndk/toolchains/llvm/prebuilt/$host/bin/x86_64-linux-android26-clang"
  test -x "$cc"
  (cd "$source" && CC="$cc" CGO_ENABLED=1 GOOS=android GOARCH=amd64 go build -trimpath -ldflags "-s -w -extldflags=-Wl,-z,max-page-size=16384" -tags "frpc,noweb" -o "$work/lib/$android_abi/libfrpc.so" ./cmd/frpc)
fi
mkdir -p "$work/assets/licenses"
curl -fLsS --max-time 15 https://raw.githubusercontent.com/fatedier/frp/v0.72.0/LICENSE \
  -o "$work/assets/licenses/frp-Apache-2.0.txt"

"$tools/aapt2" compile --dir app/res -o "$work/resources.zip"
"$tools/aapt2" link --manifest app/AndroidManifest.xml -I "$platform" \
  --java "$work/generated" -o "$work/unsigned.apk" "$work/resources.zip"
"$JAVA_HOME/bin/javac" --release 8 -classpath "$platform" -d "$work/classes" \
  app/src/*.java "$work/generated/dev/local/frpcmobile/R.java"
"$JAVA_HOME/bin/jar" cf "$work/classes.jar" -C "$work/classes" .
"$tools/d8" --min-api 26 --lib "$platform" --output "$work/dex" "$work/classes.jar"
(cd "$work/dex" && zip -q "$work/unsigned.apk" classes.dex)
(cd "$work" && zip -q "$work/unsigned.apk" lib/$android_abi/libfrpc.so assets/licenses/frp-Apache-2.0.txt)
"$tools/zipalign" -P 16 -f 4 "$work/unsigned.apk" "$work/aligned.apk"

sign="$cache/signing"
mkdir -p "$sign"
chmod 700 "$sign"
if [[ ! -f "$sign/local.p12" ]]; then
  (umask 077; openssl rand -hex 24 > "$sign/password")
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$sign/local.p12" -storetype PKCS12 \
    -storepass:file "$sign/password" -alias frp-mobile -keyalg RSA -keysize 2048 \
    -validity 10000 -dname 'CN=FRP Mobile Local Build' >/dev/null
  chmod 600 "$sign/local.p12"
fi
"$tools/apksigner" sign --ks "$sign/local.p12" --ks-pass "file:$sign/password" \
  --ks-key-alias frp-mobile --out dist/FRP-Mobile-$abi.apk "$work/aligned.apk"
"$tools/apksigner" verify --verbose dist/FRP-Mobile-$abi.apk
"$tools/zipalign" -c -P 16 4 dist/FRP-Mobile-$abi.apk
shasum -a 256 dist/FRP-Mobile-$abi.apk
