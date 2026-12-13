# Triage Labels

The skills speak in terms of five canonical triage roles. This file maps those roles to the actual label strings used in this repo's issue tracker.

| Role                       | Label in our tracker | Meaning                                  |
| -------------------------- | -------------------- | ---------------------------------------- |
| `needs-triage`             | `needs-triage`       | Maintainer needs to evaluate this issue  |
| `needs-info`               | `needs-info`         | Waiting on reporter for more information |
| `ready-for-agent`          | `ready-for-agent`    | Fully specified, ready for an AFK agent  |
| `ready-for-human`          | `ready-for-human`    | Requires human implementation            |
| `wontfix`                  | `wontfix`            | Will not be actioned                     |

When a skill mentions a role (e.g. "apply the AFK-ready triage label"), use the corresponding label string from this table.

Edit the "Label in our tracker" column if the tracker ends up using a different vocabulary.

## Label creation status

The labels above are **not created yet**: the GitHub repo `hfdzhr/otonota-native` doesn't exist and this clone has no remote, so `gh label create` has nowhere to run. Once the repo is pushed, create them with:

```bash
for l in needs-triage needs-info ready-for-agent ready-for-human wontfix; do
  gh label create "$l" --force
done
```

Until then, `gh` commands from the skills will fail with "no git remotes found". Local `.scratch/<feature>/` markdown is the fallback if work has to start before the repo exists.
