#!/bin/bash
APP_NAME="${1:-TakipEt}"
LOGO_PATH="${2:-$HOME/storage/downloads/logo.png}"

cat > agent-android-parental/app/src/main/res/values/strings.xml << XML
<resources>
    <string name="app_name">${APP_NAME}</string>
</resources>
XML

if [ -f "$LOGO_PATH" ]; then
  for dir in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
    mkdir -p "agent-android-parental/app/src/main/res/mipmap-${dir}"
    cp "$LOGO_PATH" "agent-android-parental/app/src/main/res/mipmap-${dir}/ic_launcher.png"
    cp "$LOGO_PATH" "agent-android-parental/app/src/main/res/mipmap-${dir}/ic_launcher_round.png"
  done
  echo "Logo guncellendi: $LOGO_PATH"
fi
echo "Uygulama adi guncellendi: $APP_NAME"
