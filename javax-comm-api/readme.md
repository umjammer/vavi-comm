# javax.comm API

### version

- 3.0.1 ... based on
- 4.0.0 ... after 3.0-u1 vavi original

## Usage

`CommPortIdentifier` class is entry point.

```java
  // list all autmatically detected ports (not includes pseudo ports usually)
  CommPortIdentifier.getPortIdentifiers().asIterator().forEachRemaining(ci -> {
    System.err.println(ci.getName());
  });

  // for using like test port that not defined automatically (since version 4.0.0)
  CommPortIdentifier.addPortName("/tmp/vsp1", CommPortIdentifier.PORT_SERIAL);

  // open the serial port
  CommPortIdentifier cpi = CommPortIdentifier.getPortIdentifier("/tmp/vsp1");
  SerialPort sp = (SerialPort) cpi.open("MyCommApp", 1000);

  OutputStream os = sp.getOutputStream();
  InputStream is = sp.getInputStream();
   ⋮
```

## References

* https://docs.oracle.com/cd/E17802_01/products/products/javacomm/reference/api/javax/comm/package-summary.html (api javadoc)
* https://github.com/csdl/wattdepot/tree/master/repository/javax/comm/comm/3.0-u1
* https://github.com/IanDarwin/javasrc/blob/5777df07a11cd9bbc36ab38077c91b213e7e9695/desktop/src/main/java/javacomm/JMModel.java#L13

## TODO
