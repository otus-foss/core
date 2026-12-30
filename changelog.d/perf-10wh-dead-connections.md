- JMAP: on Android a request that comes more than a minute after the last one opens a new
  connection, since the kept ones may be dead. `JmapClient.closeIdleConnections()` does the same for
  the next request, for an app to call after the device changed network. Running requests keep theirs.
