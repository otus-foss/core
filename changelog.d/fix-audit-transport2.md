- JMAP: on Android, `JmapClient()` turns off OkHttp's automatic retry, so a failed request that may
  change state, such as a send, is never sent twice. A failed session fetch or request of only
  `/get`, `/changes`, `/query`, or `/queryChanges` calls is sent once more.
