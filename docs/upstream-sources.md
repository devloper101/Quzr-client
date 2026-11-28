# Upstream source references

The upstream projects are cloned under `upstream/`. Gradle assembles both clients and packages them as nested Fabric mods in the Quzr jar. The Quzr dashboard adapts their live module registries rather than copying their full module implementations into the addon package.

| Project | Local checkout | Reviewed revision | License |
|---|---|---|---|
| Meteor Client | `upstream/meteor-client` | `487c7fa8d` (`master`) | GPL-3.0 |
| Wurst7 | `upstream/Wurst7` | `2a070a6b` (`master`, version `v7.57-MC26.3`) | GPL-3.0-or-later |

The requested Wurst `v7.57` ref was not available as a branch/tag in the Wurst7 source repository. Its default branch identifies itself as `v7.57-MC26.3`, so that checkout was used.

If recreating the checkouts:

```text
git clone --single-branch https://github.com/MeteorDevelopment/meteor-client.git upstream/meteor-client
git clone --single-branch https://github.com/Wurst-Imperium/Wurst7.git upstream/Wurst7
```

Quzr is GPL-3.0. Preserve the upstream copyright and license notices when modifying or redistributing the nested clients. Meteor's license is in `upstream/meteor-client/LICENSE`; Wurst's is in `upstream/Wurst7/LICENSE.txt`.
