# Credits

Mesh Chat exists thanks to other free software projects.

## Freedom Mesh

The mesh networking, cryptography and relay client live in the
[Freedom Mesh SDK](https://github.com/NeoMambiOrg/freedom-mesh)
(GPL-3.0-or-later), from the same authors. Its
[CREDITS.md](https://github.com/NeoMambiOrg/freedom-mesh/blob/main/CREDITS.md)
details what it takes from bitchat and bitchat-android.

## bitchat

- Project: **bitchat** — <https://github.com/permissionlesstech/bitchat>
- Licence: The Unlicense —
  [`third_party_licenses/bitchat-Unlicense.txt`](third_party_licenses/bitchat-Unlicense.txt)
- The idea of a Bluetooth mesh messenger without servers or accounts, its
  architecture and its packet format come from bitchat.

## bitchat-android

- Project: **bitchat-android** — <https://github.com/permissionlesstech/bitchat-android>
- Licence: GNU General Public License version 3 —
  [`third_party_licenses/bitchat-android-GPL-3.0.txt`](third_party_licenses/bitchat-android-GPL-3.0.txt)
- The bitchat-android source was a reference while the app was first written.
  Besides the changes adapted in Freedom Mesh, these app-level upstream changes
  were adapted:

  | Upstream commit | Upstream subject | Adapted in |
  | --- | --- | --- |
  | `6ca225eb`, `49aadcfa` | Exclude app data from extraction / backup rules | `composeApp/src/androidMain/res/xml/*.xml` |

bitchat and bitchat-android are independent projects. They are not affiliated
with Neo Mambi, LLC and do not endorse this app. Mesh Chat deliberately uses
its own BLE service UUID and does not join the bitchat network.

## Icons

Some icons adapt the geometry of [Lucide](https://lucide.dev) (ISC) and
[Feather](https://feathericons.com) (MIT); see
`composeApp/src/commonMain/kotlin/com/neomambi/meshchat/ui/icons/LICENSE.txt`.

## Libraries

See [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
