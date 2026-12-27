- JMAP: `JmapConnection.downloadStream` takes an optional `resume`, a `JmapResume(from, size,
  restart)`, to ask only for the rest of a blob after an earlier transfer broke off.
