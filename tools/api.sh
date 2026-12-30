#!/bin/bash
# Oyun sınıflarının imzasını (SINIFLAR), adında ARA geçen sınıfları ve KAYNAK sınıfların kodunu yazar. .github/workflows/api.yml çağırır.
jarlar=$(find build/moddev "$HOME/.gradle/caches/modules-2" "$HOME/.gradle/caches/neoformruntime" "$HOME/.neoformruntime" -name '*.jar' 2>/dev/null)
# Önbellekte öteki sürümün dosyaları da durur; yalnız istenen sürümünkiler kalır.
neo=$(sed -n 's/^neo_version=//p' "surumler/${ORG_GRADLE_PROJECT_mc:-26.3}.properties")
jarlar=$(echo "$jarlar" | grep -vE '/neoforge/[0-9]' ; echo "$jarlar" | grep -F "/neoforge/$neo/")
kod=$(echo "$jarlar" | grep -v sources | grep -Ei 'moddev/artifacts|net.neoforged|com.mojang')
echo "$jarlar" | grep moddev
if [ -n "$ARA" ]; then
  for j in $kod; do unzip -Z1 "$j" 2>/dev/null | grep '\.class$' | grep -E "$ARA"; done | sort -u | head -400
fi
yol=$(echo "$kod" | tr '\n' ':')
for s in $SINIFLAR; do echo "=== $s"; javap -protected -cp "$yol" "$s"; done
set -f
for s in $KAYNAK; do
  # Yıldızlı ad: uyan ilk kırk dosya (veri dosyaları için).
  case "$s" in *'*'*)
    n=$(echo "$s" | sed 's/[.]/[.]/g; s/[*]/.*/g')
    for j in $jarlar; do for f in $(unzip -Z1 "$j" 2>/dev/null | grep -E "^$n$" | head -40); do echo "=== veri $f"; unzip -p "$j" "$f"; echo; done; done
    continue ;;
  esac
  # Eğik çizgili ad, jar içindeki dosyanın kendisidir (doku tanımı, gölgeleyici gibi).
  case "$s" in */*) f="$s" ;; *) f="${s//.//}.java" ;; esac
  echo "=== kaynak $s"
  for j in $jarlar; do
    if unzip -Z1 "$j" 2>/dev/null | grep -qx "$f"; then unzip -p "$j" "$f"; break; fi
  done
done
exit 0
