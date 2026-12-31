set -x
mkdir -p shots
A=de.ricodessau.countdown/.MainActivity
adb install -r Countdown.apk
adb logcat -c
adb shell am start -W -n $A --ei test 90000; sleep 3; adb exec-out screencap -p > shots/1.png
adb shell am force-stop de.ricodessau.countdown
adb shell am start -W -n $A --ei test 14; sleep 7; adb exec-out screencap -p > shots/2.png
sleep 12; adb exec-out screencap -p > shots/3.png
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1; sleep 4; adb exec-out screencap -p > shots/4.png
adb logcat -d -s AndroidRuntime:E > shots/crash.txt
adb shell settings put system user_rotation 0
adb shell am force-stop de.ricodessau.countdown; adb shell settings put system user_rotation 1
adb shell am start -W -n $A --ei test 90000; sleep 3; adb exec-out screencap -p > shots/6.png
adb logcat -d -s AndroidRuntime:E > shots/crash.txt
adb shell settings put system user_rotation 0; adb shell input keyevent HOME; sleep 3
adb shell input swipe 500 1800 500 400 200; sleep 4; adb exec-out screencap -p > shots/7.png
