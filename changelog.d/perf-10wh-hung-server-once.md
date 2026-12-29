- JMAP: requests that wait while a server leaves a session fetch unanswered now fail with it instead
  of fetching one after another, so they wait one time limit and not one each.
