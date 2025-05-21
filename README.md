[![Release](https://jitpack.io/v/umjammer/vavi-comm.svg)](https://jitpack.io/#umjammer/vavi-comm)
[![Java CI](https://github.com/umjammer/vavi-comm/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/vavi-comm/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/vavi-comm/actions/workflows/codeql.yml/badge.svg)](https://github.com/umjammer/vavi-comm/actions/workflows/codeql.yml)
![Java](https://img.shields.io/badge/Java-17-b07219)

# vavi-comm

## Install

## Usage

## References

 * https://docs.oracle.com/cd/E17802_01/products/products/javacomm/reference/api/javax/comm/package-summary.html (api javadoc)
 * https://github.com/csdl/wattdepot/tree/master/repository/javax/comm/comm/3.0-u1

## TODO


---

# [Original](https://github.com/nyholku/purejavacomm)

PureJavaComm is an Application Programmin Interface (API) for accessing serial ports from Java, so this is a library aimed at programmers, not end users.

PureJavaComm aims to be a drop-in replacement for Sun's (now Oracle) abandoned JavaComm and an easier to deploy alternative to RXTX.

PJC is written 100% in Java so it is easy for Java programmers to develop and debug and it requires no native libraries. Native access to the underlaying operating system's serial port programming interface is provided by the wonderful JNA library which takes away all the pain of compiling and deploying native code.

PJC is BSD licensed but please note it depends on JNA which is LGPL/ASL dual licensed.

## Obtaining a Copy

PureJavaComm is deployed to Maven Central. Here are a few examples using popular build frameworks.

Using Gradle:
```groovy
repositories {
    mavenCentral()
}

dependencies {
    compile "com.github.purejavacomm:purejavacomm:1.0.4"
}
```
Using Maven:
```xml
<dependency>
    <groupId>com.github.purejavacomm</groupId>
    <artifactId>purejavacomm</artifactId>
    <version>1.0.4</version>
</dependency>
```
