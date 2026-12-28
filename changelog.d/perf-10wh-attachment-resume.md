- JMAP: `JmapConnection.downloadStream` takes an optional `resume`, a `JmapResume(from, size,
  restart)`, to ask only for the rest of a blob after an earlier transfer broke off.
- JMAP: `downloadStream` fails when the connection breaks in every case. Before, a break could count
  as the end of the blob, so a part of it looked whole.
