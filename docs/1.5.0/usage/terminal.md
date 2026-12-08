# SDK terminal usage

## Commands

| Command | Purpose |
|---------|---------|
| `$ infrastructure-stats`, `$ infr-stats` | Show infrastructure configuration and colored module integration statuses |
| `$ load-infr-secrets` | Reload infrastructure secrets according to environment/Vault configuration |
| `$ all-stats` | Show core status sections plus infrastructure status |

## Output format

L1 operator output uses core strict output blocks. The first block is normally a module-integration summary using `[MODULE] => [STATUS]`, followed by detailed configuration blocks.

## Non-interactive commands

L1 help and status commands implement `LxNonInteractiveCommandInt`, so they can run while an interactive core command is active. Long-running secret loading remains an exclusive/interruptible operation where core requires it.
