# 运行环境和依赖

## 环境要求

Java8 

## 下载 openfire  

[openfire_4_0_3.zip](https://github.com/igniterealtime/Openfire/releases/download/v4.0.3/openfire_4_0_3.zip)



## 启动并配置 openfire

```
java -jar startup.jar
```



![image-20250621110105220](./img/image-20250621110105220.png)

Ps: 下面这样改名字不生效

![image-20250621110144649](./img/image-20250621110144649.png)

![image-20250621110157670](./img/image-20250621110157670.png)



![image-20250621110211600](./img/image-20250621110211600.png)

![image-20250621110235473](./img/image-20250621110235473.png)

![image-20250621110250521](./img/image-20250621110250521.png)



## 打开 admin console

### 添加用户

sniper
sniper

auction-item-54321
auction

auction-item-65432
auction

![image-20250621110412667](./img/image-20250621110412667.png)

![image-20250621110513272](./img/image-20250621110513272.png)

### 配置

1. under Server -> Server Settings -> Resource Policy, set Conflict Policy to Never kick
2. under Server -> Server Settings -> Offline Messages, select Drop



![image-20250621110913459](./img/image-20250621110913459.png)

![image-20250621111005781](./img/image-20250621111005781.png)

## 注意

第一次启动跳转的地址不是localhost 开头

![image-20250621165923266](./img/image-20250621165923266.png)



第二次启动的时候会自动提示

![image-20250621181849065](./img/image-20250621181849065.png)



![image-20250621181909170](./img/image-20250621181909170.png)

# 项目

## 使用内置的 Gradle  构建项目

![image-20250621181956222](./img/image-20250621181956222.png)

```
➜  growing-object-oriented-software git:(version1) ./gradlew clean check
:clean
:compileJava
:processResources UP-TO-DATE
:classes
:compileTestJavaNote: Some input files use or override a deprecated API.
:processTestResources UP-TO-DATE
:testClasses
:test
:check

BUILD SUCCESSFUL

Total time: 54.94 secs

This build could be faster, please consider using the Gradle Daemon: http://gradle.org/docs/2.4/userguide/gradle_daemon.html
➜  growing-object-oriented-software git:(version1) 

```

