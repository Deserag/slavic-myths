# Legacy port regression fixture

`yaga-hut-plan.json` is the original 0.9.3 Yaga hut blueprint, used by `PortDataHeadless` via `verifyPortData` (also part of `verifyPortCore`). It is a test input, not a generated report or production resource.

- Original: [hut-plan.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/verification/yaga-0.9.3/hut-plan.json)
- Original Git blob SHA: `fbf7864edad6069218ef7fe40bb03b9a54a2c914`
- 2,303 unique coordinates; restored byte-for-byte from Git history.

Do not regenerate this fixture from the current implementation to make the regression pass. An intentional blueprint change requires a separately reviewed change to the expected data and test contract.

The optional `portRuntimeCompanions` profile uses local, gitignored `.tools/test-pack-0.9.4` JARs; it is not a tracked fixture directory.
