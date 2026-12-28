# 0026: An optional model finds more dates in mail

Status: accepted on 2026-12-23. The user asked for it that day, on the condition that it is
optional. Part of [mail#28](https://github.com/otus-foss/mail/issues/28). Mail runs it.

[Decision 0027](0027-model-releases.md) revises point 3 and the release process.

Changes point 1 of [decision 0025](0025-dates-in-mail.md), which said that no language model takes
part, and the line in mail#28 that leaves one out of the first version.

## Problem

Decision 0025 lets a date show only beside words the finder knows. That works for companies, which
write alike: on mail nobody tuned it for, the finder read 58 of 70 dates. In mail from people it
read 6 of 30, because people write a date into any sentence. More phrases would not close that gap.
Each one catches a few mails and adds a way to be wrong.

A wrong date is still worse than none, and mail still must not leave the device.

## Decision

1. **A small model judges the days a mail names.** The finder reads the days, by its own rules, and
   hides each behind the same mark. The model says what a marked day is for, or that it is nothing.
   It cannot write a date, so it cannot make one up, and the user still sees the sentence it came
   from.
2. **The user turns it on.** The switch is off by default. On downloads the model, off deletes it
   and hides what it found, and so does turning off dates in mail as a whole. Nobody else pays for it
   in size, time or traffic.
3. **It runs on the device.** The download is the only thing that goes over the network, and it
   carries nothing about the user. The app keeps and reads only the file whose SHA-256 it was built
   with.
4. **The rules go first.** The model gets only mail in which the finder found nothing, and none from
   mailing lists, unverified senders, or with booking data. Its answer stands in for the known phrase
   of decision 0025, point 2. A day must still read only one way, and points 3 to 8 hold for its
   dates too. One thing differs: in a conversation, a date the user set stays when the model finds
   another in a newer mail.
5. **Nobody waits for it.** It runs in quiet moments while the app is on screen, never while a mail
   opens.
6. **No runtime is added.** The model is an encoder of 13 million weights, one byte each, and plain
   Kotlin runs it on both platforms.
7. **It learns from made-up mail only.** No real mail trains or tests it in the repository.
8. **A new model has to pass.** On mail that neither it nor its makers have seen, it finds at least
   half of the dates the finder misses, and gives a wrong date to fewer than 4 in 100 mails without
   one.

## Rejected options

- **A language model that writes its answer**, on the device or in a cloud. It can invent a date, it
  needs hundreds of megabytes or somebody else's computer, and its answers change from run to run.
- **The model the phone already has**, such as Gemini Nano. Few phones have one, each answers in its
  own way, and Android phones without Google services have none.
- **A ready-made runtime.** LiteRT adds about 8 MB and ONNX Runtime about 15 MB to an app of 6 MB,
  for everyone, and both bring native code for each processor.
- **The model inside the app.** It would make the app three times as large for a switch that is off.
- **The model for every mail.** Where the finder knows the words it is right more often, and it takes
  no time worth naming.

## Consequences

- Dates in mail now come from rules one can read and from weights one cannot. A wrong date from the
  model is fixed with more made-up mail and a new model, not with an edit.
- The model is published as a release of the Mail repository, with the mails it learned from, and
  comes from GitHub. This adds a host for those who turn it on.
- What the model reads is made by the finder's code. A change to how it finds days or marks them
  needs a new model.
- Each version of the app names one model. A new one is downloaded again, on an unmetered network.
