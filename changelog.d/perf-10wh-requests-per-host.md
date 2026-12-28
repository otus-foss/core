- JMAP: on Android, all logins on one host share 8 running requests instead of OkHttp's 5, so
  several logins on one server refresh sooner.
