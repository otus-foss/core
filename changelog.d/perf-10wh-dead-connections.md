- JMAP: `JmapClient.closeIdleConnections()` closes the connections kept from earlier requests before
  the next request on Android, for an app to call when they may be dead, such as after the device
  changed network. Running requests keep theirs.
