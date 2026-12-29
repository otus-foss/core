- JMAP: requests that wait while a session fetch times out now fail with it instead of fetching one
  after another, so a server that never answers holds them for one time limit and not one each.
