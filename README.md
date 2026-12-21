# atlas-adapters

Bridges between [atlas](https://github.com/semantic-namespace/atlas) registries
and other libraries and formats, kept out of atlas core so a project only
pulls in the ones it uses.

> **Experimental.** Interfaces may change.

| Namespace | Bridges to |
|---|---|
| `atlas.adapter.integrant` | Integrant system configs: register a config's components, start and stop them, or only the subsystem an entity needs |
| `atlas.adapter.tilakone` | tilakone FSMs ↔ atlas workflows |
| `atlas.adapter.port-workflow` | `port.workflow/producer`-style multimethods as `:atlas/impl` |
| `atlas.adapter.spec-qualifier` | clojure.spec → qualified map keys |
| `atlas.adapter.overarch` | Overarch C4/UML/GraphViz export ([docs](docs/adapter-overarch.md)) |
| `atlas.adapter.yaml-ld` | W3C YAML-LD / JSON-LD export ([docs](docs/adapter-yaml-ld.md)) |
| `atlas.adapter.allium` | JUXT Allium `.allium` specs, scaffolded or projected from `:atlas/allium-rule` ([docs](docs/adapter-allium-emit.md)) |
| `atlas.adapter.claude-code` | An `:atlas/llm-profile` as Claude Code settings |

None of the bridged libraries is a dependency: an adapter reads their data,
or resolves them lazily when your project has them.

## Use

```clojure
;; deps.edn
{:deps {io.github.semantic-namespace/atlas-adapters
        {:git/url "https://github.com/semantic-namespace/atlas-adapters"
         :git/sha "<sha>"}}}
```

It brings the atlas core it is tested against (pinned in `deps.edn`);
pin atlas yourself to use another.

atlas's test runner (`atlas.test.runner`) starts an integrant subsystem for
a test case given `:test/ig-config`; it needs this library on the classpath
for that.

## Develop

```sh
clojure -M:test          # against the pinned atlas core
clojure -M:local:test    # against a sibling ../atlas checkout
```

These adapters lived in atlas's `core/src/atlas/adapter/` until
atlas 1dc2ce2; this repo keeps their history.
