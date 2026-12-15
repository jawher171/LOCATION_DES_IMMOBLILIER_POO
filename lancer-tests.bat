@echo off
chcp 65001 > nul
java -Dstdout.encoding=UTF-8 -jar lib\junit-platform-console-standalone-1.11.4.jar execute --class-path out\main;out\test --scan-class-path --details=tree
