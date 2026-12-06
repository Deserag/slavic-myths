# Badlands launch gate

Every push and pull request to feature/badlands-biome-20261127 runs the existing Java 21 build, Badlands GameTests and packaged resource checks, followed by two independent normal-runtime smoke jobs. The aggregate check **Badlands launch gate** succeeds only if all three jobs succeed on the same commit.

- Dedicated server must reach Minecraft's Done message, remain alive for 10 seconds, and produce no detected critical startup error or crash report.
- Client runs with Xvfb/Mesa and explicitly enables a diagnostic-only title-screen probe. It must reach the title screen without a loading overlay for 100 consecutive client ticks, remain alive for 10 seconds, and produce a screenshot. Logs and crash reports are uploaded even on failure. The probe is inert during ordinary play.
- Resource audit checks the packaged JAR for the 15 reward weapons, referenced local models and textures, OBJ faces, recipes and all 32 skill icons.
- These checks do not certify every combat animation, visual transform, gameplay feature, network condition or GPU driver. Review screenshots and perform in-world testing separately.
- A failed or pending gate means the commit is not cleared for distribution. Do not instruct users to pull it as a tested build.
- GitHub repository administrator: Settings → Rules → Rulesets (or Branches → Branch protection). Target feature/badlands-biome-20261127; require status check **Badlands launch gate**, require pull requests, block force pushes, and avoid bypasses. This workflow does not itself enforce branch protection. With a protected target, proposed changes must be tested on a separate source ref before merge. Until protection is configured, direct pushes can still expose unverified commits.

Evidence is attached to each Actions run for the exact commit; use the gate conclusion, not just the presence of a commit.
