#!/usr/bin/env bash
# Ganti placeholder "username" dengan username Anda (package, artifact, nama aplikasi).
# Pemakaian:  ./rename.sh ifs18005      (lalu ubah nama folder proyek ke ifs18005-p6-pbo2026-springboot-cashflow)
set -euo pipefail
U="${1:?pemakaian: ./rename.sh <username-anda>}"
cd "$(dirname "$0")"
for d in $(find src -type d -name 'usernamespringbootcashflow'); do
  mv "$d" "$(dirname "$d")/${U}springbootcashflow"
done
grep -rIl --exclude-dir=.git --exclude=rename.sh -e 'usernamespringbootcashflow' -e 'username-p6-pbo2026' . \
  | xargs sed -i "s/usernamespringbootcashflow/${U}springbootcashflow/g; s/username-p6-pbo2026/${U}-p6-pbo2026/g"
echo "Selesai. Ubah nama folder ini menjadi ${U}-p6-pbo2026-springboot-cashflow"
