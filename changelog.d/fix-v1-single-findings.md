- Breaking, design system: `HoldMenu` and `HeldRow` take the `item` their actions belong to, such as an
  event's key. Their menu closes when another item takes its place, and no longer acts on that one.
- JMAP: `JmapLogin.accountId` tells logins apart where the server gives no username. Two people whose
  accounts have the same name no longer replace each other's login.
- Storage: `SealedMapStore.commit` returns false and changes nothing while its key lasts for this process
  only. It said that values were stored that a restart would lose.
- Design system: `RichTextImages.replace` swaps every copy of an image that a text shows more than once. A
  second copy kept a source whose file was gone.
