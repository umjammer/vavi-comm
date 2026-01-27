[![Release](https://jitpack.io/v/umjammer/vavi-comm.svg)](https://jitpack.io/#umjammer/vavi-comm)
[![Java CI](https://github.com/umjammer/vavi-comm/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/vavi-comm/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/vavi-comm/actions/workflows/codeql.yml/badge.svg)](https://github.com/umjammer/vavi-comm/actions/workflows/codeql.yml)
![Java](https://img.shields.io/badge/Java-17-b07219)

# vavi-comm

<img alt="logo" src="duke_rs232c.png" width="160" />

Java Comm API and Implementations

| name          | status | normal | event | driver                                    | comment      |
|---------------|:------:|:------:|:-----:|-------------------------------------------|--------------|
| javax-comm-ri |   ✅️   |   ✅️   |  ✅️   | `com.sun.comm.JTermIOsDriver`             | use jtermios |
| purejavacomm  |   ✅️   |   ✅️   |  ✅️   | `purejavacomm.PureJavaCommDriver`         |              |
| jseialcomm    |   ✅️   |   ✅️   |  ✅️   | `vavi.comm.jserialcomm.JSerialCommDriver` |              |

## Install

 * [maven](https://jitpack.io/#umjammer/vavi-comm) 

## Usage

### make pseudo tty ports

```shell
 $ socat -d -d pty,raw,echo=0,link=/tmp/vsp1,crnl,hupcl=0,clocal=1 pty,raw,echo=0,link=/tmp/vsp2,crnl,hupcl=0,clocal=1
```

### api

```java
  // specify the prioritized driver
  System.setProperty("javax.comm.CommDriver", "vavi.comm.jserialcomm.JSerialCommDriver");

  CommPortIdentifier cpi = CommPortIdentifier.getPortIdentifier("/dev/ttys1");
  SerialPort sp = (SerialPort) cpi.open("MyCommApp", 1000);

  OutputStream os = sp.getOutputStream();
  InputStream is = sp.getInputStream();
   ⋮
```

## References

 * https://docs.oracle.com/cd/E17802_01/products/products/javacomm/reference/api/javax/comm/package-summary.html (api javadoc)
 * https://github.com/csdl/wattdepot/tree/master/repository/javax/comm/comm/3.0-u1
 * https://github.com/fracturedsoftware/Virtual-Serial-Port-for-OSX/tree/master/Virtual%20Serial%20Port%20for%20OSX
 * https://github.com/nyholku/purejavacomm
 * https://github.com/Fazecast/jSerialComm
 * https://github.com/thibautd/JSerial
 * https://github.com/java-native/jssc
 * https://github.com/mkhudyakov/dosbox-serial-rs232
 * https://github.com/StanleyAtFiServ/SimEcrTcp (rs232c ↔ tcp/ip)
 * terminal
    * https://github.com/jline/jline3
    * https://github.com/JetBrains/jediterm

## TODO

 * terminal mode for emulators
 * build test environment automatically
 * ~~\[jtermios] poll crashes (j80)~~
 * \[jsc] event type else data available
 * \[pjc] make basic test case pass
 * \[ri] ~~make event test case~~

---

# [Original](https://github.com/nyholku/purejavacomm)

PureJavaComm is an Application Programmin Interface (API) for accessing serial ports from Java, so this is a library aimed at programmers, not end users.

PureJavaComm aims to be a drop-in replacement for Sun's (now Oracle) abandoned JavaComm and an easier to deploy alternative to RXTX.

PJC is written 100% in Java so it is easy for Java programmers to develop and debug and it requires no native libraries. Native access to the underlaying operating system's serial port programming interface is provided by the wonderful JNA library which takes away all the pain of compiling and deploying native code.

PJC is BSD licensed but please note it depends on JNA which is LGPL/ASL dual licensed.

---

<sub>image designed by @umjammer, drawn by nano banana</sub>
