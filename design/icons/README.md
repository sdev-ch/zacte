<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte Icons — reference library 1.0.0

**257 base symbols + 4 filled transport variants.** Design revision 1.0. All geometry is directly authored as SVG for Zacte; conventional metaphors remain intentionally familiar. This is functional reference artwork, not proof of final optical or device acceptance. Reserved functions are design assets only, not shipped-feature claims.

[Permanent charter](../../DESIGN.md) · [Canonical colors](../tokens/colors.json) · [SVG sprite](zacte-icons.svg) · [Machine-readable inventory](manifest.json) · [Individual export utility](export_icons.py)

[Light catalog](catalog.svg) · [Dark catalog](catalog-dark.svg) · [Intermediate catalog](catalog-intermediate.svg)

![Zacte icon catalog](catalog.svg)

## Integration contract
Canonical ID: `z-<id>`. SVG viewBox 24×24, rounded caps and joins, 2-unit strokes, semantic currentColor. Do not recolor files; pass the theme's text/accent token at the rendering boundary. Use filled variants only for the four listed transport actions. Do not use green to communicate state alone. Use stable localized accessibility names and explicit selected/pressed/disabled states; symbols are decorative inside labeled controls. A filled transport symbol is not a substitute for an accessible playing state. Distinguish candidate, verified, sent and acknowledged playback. QR illustration is an icon, never a functional pairing code. For real pairing generate actual protocol QR data.

Web example:
```html
<button aria-label="Play"><svg aria-hidden="true" viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><use href="zacte-icons.svg#z-play-filled"/></svg></button>
```
For Android/TV convert supported SVG paths to VectorDrawable with correct viewport and tint; for Windows use vector paths or raster cache at device density. Do not assume a Web sprite can be used natively. Export standalone SVGs using `python3 design/icons/export_icons.py --out /tmp/zacte-icons`. The sprite is the source; never hand-edit generated copies. No external icon service, no font icon dependency, no third-party proprietary artwork. Keep required license notices.

RTL: mirror only marked navigation icons when the UI direction changes their meaning; transport, media direction, logos and physical remote keys are fixed. At 16 px test recognizable silhouettes; prefer 24 px UI and 32+ for TV. Ensure all icon-only controls have tooltips or labels where appropriate. Android targets at least 48dp; TV focusable target 56dp+; Web touch target aim 44 CSS px. Run contrast, focused/selected and real-device checks before product integration.

## Inventory
### Navigation et interface (60)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `home` | Home | Accueil | reference |
| `menu` | Menu | Menu | reference |
| `more` | More | Plus d’options | reference |
| `more-vertical` | More vertical | Plus vertical | reference |
| `back` | Back | Retour | reference |
| `forward` | Forward | Avancer | reference |
| `up` | Up | Haut | reference |
| `down` | Down | Bas | reference |
| `chevron-left` | Chevron left | Précédent | reference |
| `chevron-right` | Chevron right | Suivant | reference |
| `chevron-up` | Chevron up | Développer vers le haut | reference |
| `chevron-down` | Chevron down | Développer vers le bas | reference |
| `close` | Close | Fermer | reference |
| `add` | Add | Ajouter | reference |
| `remove` | Remove | Retirer | reference |
| `check` | Check | Valider | reference |
| `search` | Search | Rechercher | reference |
| `settings` | Settings | Réglages | reference |
| `sliders` | Sliders | Paramètres fins | reference |
| `filter` | Filter | Filtrer | reference |
| `sort` | Sort | Trier | reference |
| `grid` | Grid | Grille | reference |
| `list` | List | Liste | reference |
| `sidebar` | Sidebar | Panneau latéral | reference |
| `window` | Window | Fenêtre | reference |
| `minimize` | Minimize | Réduire | reference |
| `maximize` | Maximize | Agrandir | reference |
| `restore` | Restore | Restaurer | reference |
| `external-link` | External link | Lien externe | reference |
| `refresh` | Refresh | Actualiser | reference |
| `help` | Help | Aide | reference |
| `info` | Info | Information | reference |
| `language` | Language | Langue | reference |
| `theme-dark` | Theme dark | Thème sombre | reference |
| `theme-light` | Theme light | Thème clair | reference |
| `theme-intermediate` | Theme intermediate | Thème intermédiaire | reference |
| `accessibility` | Accessibility | Accessibilité | reference |
| `keyboard` | Keyboard | Clavier | reference |
| `user` | User | Profil | reference |
| `users` | Users | Famille et profils | reference |
| `history` | History | Historique | reference |
| `clock` | Clock | Heure | reference |
| `calendar` | Calendar | Calendrier | reference |
| `bell` | Bell | Notification | reference |
| `copy` | Copy | Copier | reference |
| `share` | Share | Partager | reference |
| `download` | Download | Télécharger | reference |
| `upload` | Upload | Importer | reference |
| `trash` | Trash | Supprimer | reference |
| `edit` | Edit | Modifier | reference |
| `save` | Save | Enregistrer | reference |
| `folder` | Folder | Dossier | reference |
| `file` | File | Fichier | reference |
| `link` | Link | Lien | reference |
| `unlink` | Unlink | Rompre le lien | reference |
| `eye` | Eye | Afficher | reference |
| `eye-off` | Eye off | Masquer | reference |
| `lock` | Lock | Verrouiller | reference |
| `unlock` | Unlock | Déverrouiller | reference |
| `power` | Power | Marche arrêt | reference |

### Player et contenus (54)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `play` | Play | Lire | reference |
| `pause` | Pause | Pause | reference |
| `stop` | Stop | Arrêter | reference |
| `skip-next` | Skip next | Suivant média | reference |
| `skip-previous` | Skip previous | Précédent média | reference |
| `fast-forward` | Fast forward | Avance rapide | reference |
| `rewind` | Rewind | Retour rapide | reference |
| `seek-forward` | Seek forward | Avancer dans le temps | reference |
| `seek-back` | Seek back | Reculer dans le temps | reference |
| `replay` | Replay | Relire | reference |
| `repeat` | Repeat | Répéter | reference |
| `shuffle` | Shuffle | Aléatoire | reference |
| `zap-up` | Zap up | Chaîne suivante | reference |
| `zap-down` | Zap down | Chaîne précédente | reference |
| `live-tv` | Live tv | TV en direct | reference |
| `tv-guide` | Tv guide | Guide TV EPG | reference |
| `radio` | Radio | Radio | reference |
| `vod` | Vod | Vidéo à la demande | reference |
| `film` | Film | Films | reference |
| `series` | Series | Séries | reference |
| `music` | Music | Musique | reference |
| `podcast` | Podcast | Podcast | reference |
| `local-media` | Local media | Média local | reference |
| `playlist` | Playlist | Liste de lecture | reference |
| `m3u` | M3u | Source M3U | reference |
| `xmltv` | Xmltv | Source XMLTV | reference |
| `favorite` | Favorite | Favori | reference |
| `bookmark` | Bookmark | Marque-page | reference |
| `watch-later` | Watch later | À regarder plus tard | reference |
| `subtitles` | Subtitles | Sous-titres | reference |
| `audio-track` | Audio track | Piste audio | reference |
| `volume` | Volume | Volume | reference |
| `volume-low` | Volume low | Volume faible | reference |
| `mute` | Mute | Muet | reference |
| `fullscreen` | Fullscreen | Plein écran | reference |
| `exit-fullscreen` | Exit fullscreen | Quitter plein écran | reference |
| `aspect-ratio` | Aspect ratio | Format image | reference |
| `picture-in-picture` | Picture in picture | Image dans image | reference |
| `multiview-2` | Multiview 2 | Multiview deux écrans | reference |
| `multiview-4` | Multiview 4 | Multiview quatre écrans | reference |
| `multiview-audio` | Multiview audio | Panneau audio actif | reference |
| `multiview-swap` | Multiview swap | Échanger les écrans | reference |
| `quality` | Quality | Qualité vidéo | reference |
| `speed` | Speed | Vitesse de lecture | reference |
| `sleep-timer` | Sleep timer | Minuterie sommeil | reference |
| `return-live` | Return live | Revenir au direct | reference |
| `buffering` | Buffering | Mise en mémoire tampon | reference |
| `record` | Record | Enregistrer le média | reference |
| `record-stop` | Record stop | Arrêter enregistrement | reference |
| `screenshot` | Screenshot | Capture image | reference |
| `audio-only` | Audio only | Audio uniquement | reference |
| `channel-list` | Channel list | Liste des chaînes | reference |
| `channel-number` | Channel number | Numéro chaîne | reference |
| `shuffle-off` | Shuffle off | Aléatoire désactivé | reference |

### Browser, navigation et protection (35)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `browser` | Browser | Navigateur | reference |
| `globe` | Globe | Internet | reference |
| `address-bar` | Address bar | Barre d’adresse | reference |
| `tabs` | Tabs | Onglets | reference |
| `new-tab` | New tab | Nouvel onglet | reference |
| `close-tab` | Close tab | Fermer onglet | reference |
| `tab-private` | Tab private | Onglet privé | reference |
| `desktop-mode` | Desktop mode | Version ordinateur | reference |
| `mobile-mode` | Mobile mode | Version mobile | reference |
| `shield` | Shield | Protection | reference |
| `shield-active` | Shield active | Protection active | reference |
| `shield-off` | Shield off | Protection inactive | reference |
| `ad-block` | Ad block | Bloquer publicité | reference |
| `popup-block` | Popup block | Bloquer pop-up | reference |
| `privacy` | Privacy | Confidentialité | reference |
| `dns` | Dns | DNS sécurisé | reference |
| `cookie` | Cookie | Cookies | reference |
| `clear-data` | Clear data | Effacer données | reference |
| `media-detect` | Media detect | Détecter un média | reference |
| `media-candidate` | Media candidate | Source candidate | reference |
| `media-verified` | Media verified | Média vérifié | reference |
| `source-link` | Source link | Lien du média | reference |
| `open-player` | Open player | Ouvrir dans Player | reference |
| `media-library` | Media library | Bibliothèque média | reference |
| `source-quality` | Source quality | Qualité de la source | reference |
| `certificate` | Certificate | Certificat | reference |
| `site-permissions` | Site permissions | Permissions du site | reference |
| `reader-mode` | Reader mode | Mode lecture | reference |
| `find-page` | Find page | Chercher dans page | reference |
| `zoom-in` | Zoom in | Zoom avant | reference |
| `zoom-out` | Zoom out | Zoom arrière | reference |
| `download-manager` | Download manager | Gestion téléchargements | reference |
| `network-log` | Network log | Journal réseau | reference |
| `browser-error` | Browser error | Erreur navigation | reference |
| `translation` | Translation | Traduction | reference |

### Connect, appareils et réseau (34)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `connect` | Connect | Connecter des écrans | reference |
| `discover` | Discover | Découvrir des appareils | reference |
| `pair` | Pair | Appairer | reference |
| `qr-code` | Qr code | Code QR | reference |
| `qr-scan` | Qr scan | Scanner QR | reference |
| `paired` | Paired | Appareil appairé | reference |
| `connecting` | Connecting | Connexion en cours | reference |
| `connected` | Connected | Appareil connecté | reference |
| `disconnected` | Disconnected | Appareil déconnecté | reference |
| `reconnect` | Reconnect | Reconnecter | reference |
| `revoke` | Revoke | Révoquer accès | reference |
| `choose-screen` | Choose screen | Choisir un écran | reference |
| `send-media` | Send media | Envoyer le média | reference |
| `screen-mirror` | Screen mirror | Dupliquer écran entier | reference |
| `receiver-playing` | Receiver playing | Lecture confirmée sur écran | reference |
| `receiver-unavailable` | Receiver unavailable | Écran indisponible | reference |
| `wrong-receiver` | Wrong receiver | Mauvais destinataire | reference |
| `tv-device` | Tv device | Téléviseur | reference |
| `desktop-device` | Desktop device | Ordinateur | reference |
| `laptop-device` | Laptop device | Portable | reference |
| `phone-device` | Phone device | Téléphone | reference |
| `tablet-device` | Tablet device | Tablette | reference |
| `box-device` | Box device | Boîtier TV | reference |
| `speaker-device` | Speaker device | Enceinte | reference |
| `headphones` | Headphones | Casque | reference |
| `wifi` | Wifi | Wi-Fi | reference |
| `wifi-off` | Wifi off | Wi-Fi absent | reference |
| `ethernet` | Ethernet | Réseau filaire | reference |
| `bluetooth` | Bluetooth | Bluetooth | reference |
| `lan` | Lan | Réseau local | reference |
| `connection-secure` | Connection secure | Connexion sécurisée | reference |
| `sync` | Sync | Synchroniser | reference |
| `signal-strength` | Signal strength | Force du signal | reference |
| `offline` | Offline | Hors ligne | reference |

### Télécommande (16)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `remote` | Remote | Télécommande | reference |
| `dpad` | Dpad | Navigation directionnelle | reference |
| `dpad-up` | Dpad up | Direction haut | reference |
| `dpad-down` | Dpad down | Direction bas | reference |
| `dpad-left` | Dpad left | Direction gauche | reference |
| `dpad-right` | Dpad right | Direction droite | reference |
| `dpad-ok` | Dpad ok | Confirmer sélection | reference |
| `channel-plus` | Channel plus | Chaîne plus | reference |
| `channel-minus` | Channel minus | Chaîne moins | reference |
| `volume-plus` | Volume plus | Volume plus | reference |
| `volume-minus` | Volume minus | Volume moins | reference |
| `keypad` | Keypad | Pavé numérique | reference |
| `voice` | Voice | Commande vocale | reference |
| `touchpad` | Touchpad | Pavé tactile | reference |
| `remote-find` | Remote find | Retrouver télécommande | reference |
| `remote-battery` | Remote battery | Batterie télécommande | reference |

### Signal, diagnostics et graphiques (28)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `waveform` | Waveform | Forme d’onde audio | reference |
| `audio-profile` | Audio profile | Profil audio | reference |
| `video-profile` | Video profile | Profil vidéo | reference |
| `latency` | Latency | Latence | reference |
| `bitrate` | Bitrate | Débit | reference |
| `frame-rate` | Frame rate | Images par seconde | reference |
| `resolution` | Resolution | Résolution | reference |
| `packet-loss` | Packet loss | Pertes réseau | reference |
| `network-speed` | Network speed | Vitesse réseau | reference |
| `compare` | Compare | Comparer original et optimisé | reference |
| `original` | Original | Source originale | reference |
| `optimized` | Optimized | Traitement optionnel | reference |
| `diagnostics` | Diagnostics | Diagnostics | reference |
| `line-chart` | Line chart | Graphique courbe | reference |
| `bar-chart` | Bar chart | Graphique barres | reference |
| `scatter-chart` | Scatter chart | Graphique dispersion | reference |
| `table` | Table | Tableau de données | reference |
| `export-data` | Export data | Exporter les données | reference |
| `reset` | Reset | Réinitialiser | reference |
| `cpu` | Cpu | Processeur | reference |
| `memory` | Memory | Mémoire | reference |
| `storage` | Storage | Stockage | reference |
| `temperature` | Temperature | Température | reference |
| `battery` | Battery | Batterie | reference |
| `battery-low` | Battery low | Batterie faible | reference |
| `charging` | Charging | En charge | reference |
| `log` | Log | Journal technique | reference |
| `bug` | Bug | Signaler problème | reference |

### États, sécurité et évolutions (30)

| Stable ID | English | Français | Status |
|---|---|---|---|
| `success` | Success | Réussi | reference |
| `warning` | Warning | Avertissement | reference |
| `error` | Error | Erreur | reference |
| `pending` | Pending | En attente | reference |
| `loading` | Loading | Chargement | reference |
| `empty` | Empty | Aucun élément | reference |
| `blocked` | Blocked | Bloqué | reference |
| `not-available` | Not available | Indisponible | reference |
| `update` | Update | Mettre à jour | reference |
| `parental-control` | Parental control | Préférences parentales | reference |
| `pin` | Pin | Code PIN | reference |
| `family` | Family | Espace familial | reference |
| `time-limit` | Time limit | Limite de temps | reference |
| `visibility-filter` | Visibility filter | Filtrer visibilité | reference |
| `community` | Community | Communauté | reserved |
| `invite` | Invite | Inviter | reserved |
| `report` | Report | Signaler contenu | reserved |
| `moderation` | Moderation | Modération | reserved |
| `block-user` | Block user | Masquer utilisateur | reserved |
| `recommendation` | Recommendation | Suggestion choisie | reference |
| `cloud` | Cloud | Stockage distant | reserved |
| `backup` | Backup | Sauvegarde | reserved |
| `restore-backup` | Restore backup | Restaurer sauvegarde | reserved |
| `hardware` | Hardware | Matériel Zacte | reserved |
| `usb` | Usb | USB | reserved |
| `hdmi` | Hdmi | HDMI | reserved |
| `storage-device` | Storage device | Stockage externe | reserved |
| `microphone-off` | Microphone off | Microphone coupé | reference |
| `camera-off` | Camera off | Caméra coupée | reference |
| `favorite-remove` | Favorite remove | Retirer favori | reference |

## Governance
Never generate a replacement for an existing icon just to change the style. Search the manifest first. Extend with a new unique semantic ID only when the function is distinct; update sprite, manifest and catalog together. Identical metaphors for the same function should reuse an existing ID. Different states require different labels and shape/outline where meaningful. Keep existing IDs backwards compatible. New logo or app launcher artwork still requires owner approval; the official Zacte and AIO logos are not recreated here. Visual review at 16/24/32 px, light/intermediate/dark, keyboard, touch, TV focus, RTL and disabled states is required. Not a release certification.

SPDX-License-Identifier: GPL-3.0-or-later
