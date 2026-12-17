# Marine QA

Current-main CI wrapper for the existing native Ocean game tests and the independent actual ship visual/reload/loopback client suite. Native crew/cargo/parking and client moving chest/door/walking/jump, real reopen in a fresh integrated client. The host is integrated, not two TCP clients to a dedicated server. Full dedicated-server ship cargo/crew restart remains partial. Do not equate flight mortar with a sea ship.

`dedicated/` is separate from integrated visual suite: two TCP clients to a dedicated server, modular medium hull, actual client forward steering, guest denial, deck carry, chest block cargo and new dedicated process with same world and UUID. No forced remount or teleport on reload. Nine assertions, other ship variants still separate native tests.
