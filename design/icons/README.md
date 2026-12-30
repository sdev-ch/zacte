<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte Icons — Form 2.0

**258 stable base IDs · 258 Form V2 drawings · 0 unrefined legacy V1 reference drawings · 258 small variants · 4 compatibility transport variants.**

Design direction approved; optical and physical acceptance is pending. Legacy assets remain available for compatibility and must be individually reviewed before new UI use. No wholesale redraw or runtime integration is claimed. Official logos remain separate.

[Permanent charter](../../DESIGN.md) · [Palette](../tokens/colors.json) · [SVG sprite](zacte-icons.svg) · [Manifest](manifest.json) · [Exporter](export_icons.py)

[Light](catalog.svg) · [Dark](catalog-dark.svg) · [Intermediate](catalog-intermediate.svg)

## Form grammar
24×24 viewport; round ends and joins; 1.7 nominal stroke for standard V2 glyphs, 2 for small sizes (16–20px). Optical exceptions: filled play/stop, round-ended pause. Test actual rasterization; a heavier small stroke is not proof of small-size optimization. Use semantic currentColor, not hard-coded tint. No color-only state, no redundant marks or decorative containers around every icon. Zapping: simple up/down chevrons in clearly labeled channel controls. Volume +/- in separate labeled group. The same conventional shape may intentionally serve multiple labeled actions; do not infer meaning from a bare symbol.

**Connect:** two screens (TV and mobile) with two opposing arrows; compact variant and `z-connect-link` use curved chain links. Connection and pairing represent a relationship, not a one-way transfer. `z-send-media` alone uses directional transfer; `z-screen-mirror` represents screen duplication. Distinguish discovery, pending, paired, connected, disconnected and confirmed playback. A confirmed receiver requires actual acknowledgment. QR icons are illustrations, not actual pairing QR codes.

## Integration
Use `z-<id>` for standard sizes; `z-<id>-small` when available at 16–20 px; `z-play-filled`, `z-pause-filled`, `z-stop-filled`, `z-record-filled` remain compatibility IDs. Use original stable IDs from the manifest. For Web use SVG use; for Android/TV convert supported paths to VectorDrawable or native vector resources, preserving strokes, caps and tint; for Desktop use vector paths or density-aware raster cache. Export individually with `python3 design/icons/export_icons.py --out /tmp/zacte-icons`. Use accessible localized names and state, visible focus, 48dp Android touch targets, 56dp+ TV key targets and 44 CSS px target on touch Web. Do not mirror physical media/remote directions in RTL. Mirror navigation when context requires.

## Inventory
| ID | Français | English | Artwork |
|---|---|---|---|
| `home` | Accueil | Home | form-v2 |
| `menu` | Menu | Menu | form-v2 |
| `more` | Plus d’options | More | form-v2 |
| `more-vertical` | Plus vertical | More vertical | form-v2 |
| `back` | Retour | Back | form-v2 |
| `forward` | Avancer | Forward | form-v2 |
| `up` | Haut | Up | form-v2 |
| `down` | Bas | Down | form-v2 |
| `chevron-left` | Précédent | Chevron left | form-v2 |
| `chevron-right` | Suivant | Chevron right | form-v2 |
| `chevron-up` | Développer vers le haut | Chevron up | form-v2 |
| `chevron-down` | Développer vers le bas | Chevron down | form-v2 |
| `close` | Fermer | Close | form-v2 |
| `add` | Ajouter | Add | form-v2 |
| `remove` | Retirer | Remove | form-v2 |
| `check` | Valider | Check | form-v2 |
| `search` | Rechercher | Search | form-v2 |
| `settings` | Réglages | Settings | form-v2 |
| `sliders` | Paramètres fins | Sliders | form-v2 |
| `filter` | Filtrer | Filter | form-v2 |
| `sort` | Trier | Sort | form-v2 |
| `grid` | Grille | Grid | form-v2 |
| `list` | Liste | List | form-v2 |
| `sidebar` | Panneau latéral | Sidebar | form-v2 |
| `window` | Fenêtre | Window | form-v2 |
| `minimize` | Réduire | Minimize | form-v2 |
| `maximize` | Agrandir | Maximize | form-v2 |
| `restore` | Restaurer | Restore | form-v2 |
| `external-link` | Lien externe | External link | form-v2 |
| `refresh` | Actualiser | Refresh | form-v2 |
| `help` | Aide | Help | form-v2 |
| `info` | Information | Info | form-v2 |
| `language` | Langue | Language | form-v2 |
| `theme-dark` | Thème sombre | Theme dark | form-v2 |
| `theme-light` | Thème clair | Theme light | form-v2 |
| `theme-intermediate` | Thème intermédiaire | Theme intermediate | form-v2 |
| `accessibility` | Accessibilité | Accessibility | form-v2 |
| `keyboard` | Clavier | Keyboard | form-v2 |
| `user` | Profil | User | form-v2 |
| `users` | Famille et profils | Users | form-v2 |
| `history` | Historique | History | form-v2 |
| `clock` | Heure | Clock | form-v2 |
| `calendar` | Calendrier | Calendar | form-v2 |
| `bell` | Notification | Bell | form-v2 |
| `copy` | Copier | Copy | form-v2 |
| `share` | Partager | Share | form-v2 |
| `download` | Télécharger | Download | form-v2 |
| `upload` | Importer | Upload | form-v2 |
| `trash` | Supprimer | Trash | form-v2 |
| `edit` | Modifier | Edit | form-v2 |
| `save` | Enregistrer | Save | form-v2 |
| `folder` | Dossier | Folder | form-v2 |
| `file` | Fichier | File | form-v2 |
| `link` | Lien | Link | form-v2 |
| `unlink` | Rompre le lien | Unlink | form-v2 |
| `eye` | Afficher | Eye | form-v2 |
| `eye-off` | Masquer | Eye off | form-v2 |
| `lock` | Verrouiller | Lock | form-v2 |
| `unlock` | Déverrouiller | Unlock | form-v2 |
| `power` | Marche arrêt | Power | form-v2 |
| `play` | Lire | Play | form-v2 |
| `pause` | Pause | Pause | form-v2 |
| `stop` | Arrêter | Stop | form-v2 |
| `skip-next` | Suivant média | Skip next | form-v2 |
| `skip-previous` | Précédent média | Skip previous | form-v2 |
| `fast-forward` | Avance rapide | Fast forward | form-v2 |
| `rewind` | Retour rapide | Rewind | form-v2 |
| `seek-forward` | Avancer dans le temps | Seek forward | form-v2 |
| `seek-back` | Reculer dans le temps | Seek back | form-v2 |
| `replay` | Relire | Replay | form-v2 |
| `repeat` | Répéter | Repeat | form-v2 |
| `shuffle` | Aléatoire | Shuffle | form-v2 |
| `zap-up` | Chaîne suivante | Zap up | form-v2 |
| `zap-down` | Chaîne précédente | Zap down | form-v2 |
| `live-tv` | TV en direct | Live tv | form-v2 |
| `tv-guide` | Guide TV EPG | Tv guide | form-v2 |
| `radio` | Radio | Radio | form-v2 |
| `vod` | Vidéo à la demande | Vod | form-v2 |
| `film` | Films | Film | form-v2 |
| `series` | Séries | Series | form-v2 |
| `music` | Musique | Music | form-v2 |
| `podcast` | Podcast | Podcast | form-v2 |
| `local-media` | Média local | Local media | form-v2 |
| `playlist` | Liste de lecture | Playlist | form-v2 |
| `m3u` | Source M3U | M3u | form-v2 |
| `xmltv` | Source XMLTV | Xmltv | form-v2 |
| `favorite` | Favori | Favorite | form-v2 |
| `bookmark` | Marque-page | Bookmark | form-v2 |
| `watch-later` | À regarder plus tard | Watch later | form-v2 |
| `subtitles` | Sous-titres | Subtitles | form-v2 |
| `audio-track` | Piste audio | Audio track | form-v2 |
| `volume` | Volume | Volume | form-v2 |
| `volume-low` | Volume faible | Volume low | form-v2 |
| `mute` | Muet | Mute | form-v2 |
| `fullscreen` | Plein écran | Fullscreen | form-v2 |
| `exit-fullscreen` | Quitter plein écran | Exit fullscreen | form-v2 |
| `aspect-ratio` | Format image | Aspect ratio | form-v2 |
| `picture-in-picture` | Image dans image | Picture in picture | form-v2 |
| `multiview-2` | Multiview deux écrans | Multiview 2 | form-v2 |
| `multiview-4` | Multiview quatre écrans | Multiview 4 | form-v2 |
| `multiview-audio` | Panneau audio actif | Multiview audio | form-v2 |
| `multiview-swap` | Échanger les écrans | Multiview swap | form-v2 |
| `quality` | Qualité vidéo | Quality | form-v2 |
| `speed` | Vitesse de lecture | Speed | form-v2 |
| `sleep-timer` | Minuterie sommeil | Sleep timer | form-v2 |
| `return-live` | Revenir au direct | Return live | form-v2 |
| `buffering` | Mise en mémoire tampon | Buffering | form-v2 |
| `record` | Enregistrer le média | Record | form-v2 |
| `record-stop` | Arrêter enregistrement | Record stop | form-v2 |
| `screenshot` | Capture image | Screenshot | form-v2 |
| `audio-only` | Audio uniquement | Audio only | form-v2 |
| `channel-list` | Liste des chaînes | Channel list | form-v2 |
| `channel-number` | Numéro chaîne | Channel number | form-v2 |
| `shuffle-off` | Aléatoire désactivé | Shuffle off | form-v2 |
| `browser` | Navigateur | Browser | form-v2 |
| `globe` | Internet | Globe | form-v2 |
| `address-bar` | Barre d’adresse | Address bar | form-v2 |
| `tabs` | Onglets | Tabs | form-v2 |
| `new-tab` | Nouvel onglet | New tab | form-v2 |
| `close-tab` | Fermer onglet | Close tab | form-v2 |
| `tab-private` | Onglet privé | Tab private | form-v2 |
| `desktop-mode` | Version ordinateur | Desktop mode | form-v2 |
| `mobile-mode` | Version mobile | Mobile mode | form-v2 |
| `shield` | Protection | Shield | form-v2 |
| `shield-active` | Protection active | Shield active | form-v2 |
| `shield-off` | Protection inactive | Shield off | form-v2 |
| `ad-block` | Bloquer publicité | Ad block | form-v2 |
| `popup-block` | Bloquer pop-up | Popup block | form-v2 |
| `privacy` | Confidentialité | Privacy | form-v2 |
| `dns` | DNS sécurisé | Dns | form-v2 |
| `cookie` | Cookies | Cookie | form-v2 |
| `clear-data` | Effacer données | Clear data | form-v2 |
| `media-detect` | Détecter un média | Media detect | form-v2 |
| `media-candidate` | Source candidate | Media candidate | form-v2 |
| `media-verified` | Média vérifié | Media verified | form-v2 |
| `source-link` | Lien du média | Source link | form-v2 |
| `open-player` | Ouvrir dans Player | Open player | form-v2 |
| `media-library` | Bibliothèque média | Media library | form-v2 |
| `source-quality` | Qualité de la source | Source quality | form-v2 |
| `certificate` | Certificat | Certificate | form-v2 |
| `site-permissions` | Permissions du site | Site permissions | form-v2 |
| `reader-mode` | Mode lecture | Reader mode | form-v2 |
| `find-page` | Chercher dans page | Find page | form-v2 |
| `zoom-in` | Zoom avant | Zoom in | form-v2 |
| `zoom-out` | Zoom arrière | Zoom out | form-v2 |
| `download-manager` | Gestion téléchargements | Download manager | form-v2 |
| `network-log` | Journal réseau | Network log | form-v2 |
| `browser-error` | Erreur navigation | Browser error | form-v2 |
| `translation` | Traduction | Translation | form-v2 |
| `connect` | Connecter des écrans | Connect | form-v2 |
| `discover` | Découvrir des appareils | Discover | form-v2 |
| `pair` | Appairer | Pair | form-v2 |
| `qr-code` | Code QR | Qr code | form-v2 |
| `qr-scan` | Scanner QR | Qr scan | form-v2 |
| `paired` | Appareil appairé | Paired | form-v2 |
| `connecting` | Connexion en cours | Connecting | form-v2 |
| `connected` | Appareil connecté | Connected | form-v2 |
| `disconnected` | Appareil déconnecté | Disconnected | form-v2 |
| `reconnect` | Reconnecter | Reconnect | form-v2 |
| `revoke` | Révoquer accès | Revoke | form-v2 |
| `choose-screen` | Choisir un écran | Choose screen | form-v2 |
| `send-media` | Envoyer le média | Send media | form-v2 |
| `screen-mirror` | Dupliquer écran entier | Screen mirror | form-v2 |
| `receiver-playing` | Lecture confirmée sur écran | Receiver playing | form-v2 |
| `receiver-unavailable` | Écran indisponible | Receiver unavailable | form-v2 |
| `wrong-receiver` | Mauvais destinataire | Wrong receiver | form-v2 |
| `tv-device` | Téléviseur | Tv device | form-v2 |
| `desktop-device` | Ordinateur | Desktop device | form-v2 |
| `laptop-device` | Portable | Laptop device | form-v2 |
| `phone-device` | Téléphone | Phone device | form-v2 |
| `tablet-device` | Tablette | Tablet device | form-v2 |
| `box-device` | Boîtier TV | Box device | form-v2 |
| `speaker-device` | Enceinte | Speaker device | form-v2 |
| `headphones` | Casque | Headphones | form-v2 |
| `wifi` | Wi-Fi | Wifi | form-v2 |
| `wifi-off` | Wi-Fi absent | Wifi off | form-v2 |
| `ethernet` | Réseau filaire | Ethernet | form-v2 |
| `bluetooth` | Bluetooth | Bluetooth | form-v2 |
| `lan` | Réseau local | Lan | form-v2 |
| `connection-secure` | Connexion sécurisée | Connection secure | form-v2 |
| `sync` | Synchroniser | Sync | form-v2 |
| `signal-strength` | Force du signal | Signal strength | form-v2 |
| `offline` | Hors ligne | Offline | form-v2 |
| `remote` | Télécommande | Remote | form-v2 |
| `dpad` | Navigation directionnelle | Dpad | form-v2 |
| `dpad-up` | Direction haut | Dpad up | form-v2 |
| `dpad-down` | Direction bas | Dpad down | form-v2 |
| `dpad-left` | Direction gauche | Dpad left | form-v2 |
| `dpad-right` | Direction droite | Dpad right | form-v2 |
| `dpad-ok` | Confirmer sélection | Dpad ok | form-v2 |
| `channel-plus` | Chaîne plus | Channel plus | form-v2 |
| `channel-minus` | Chaîne moins | Channel minus | form-v2 |
| `volume-plus` | Volume plus | Volume plus | form-v2 |
| `volume-minus` | Volume moins | Volume minus | form-v2 |
| `keypad` | Pavé numérique | Keypad | form-v2 |
| `voice` | Commande vocale | Voice | form-v2 |
| `touchpad` | Pavé tactile | Touchpad | form-v2 |
| `remote-find` | Retrouver télécommande | Remote find | form-v2 |
| `remote-battery` | Batterie télécommande | Remote battery | form-v2 |
| `waveform` | Forme d’onde audio | Waveform | form-v2 |
| `audio-profile` | Profil audio | Audio profile | form-v2 |
| `video-profile` | Profil vidéo | Video profile | form-v2 |
| `latency` | Latence | Latency | form-v2 |
| `bitrate` | Débit | Bitrate | form-v2 |
| `frame-rate` | Images par seconde | Frame rate | form-v2 |
| `resolution` | Résolution | Resolution | form-v2 |
| `packet-loss` | Pertes réseau | Packet loss | form-v2 |
| `network-speed` | Vitesse réseau | Network speed | form-v2 |
| `compare` | Comparer original et optimisé | Compare | form-v2 |
| `original` | Source originale | Original | form-v2 |
| `optimized` | Traitement optionnel | Optimized | form-v2 |
| `diagnostics` | Diagnostics | Diagnostics | form-v2 |
| `line-chart` | Graphique courbe | Line chart | form-v2 |
| `bar-chart` | Graphique barres | Bar chart | form-v2 |
| `scatter-chart` | Graphique dispersion | Scatter chart | form-v2 |
| `table` | Tableau de données | Table | form-v2 |
| `export-data` | Exporter les données | Export data | form-v2 |
| `reset` | Réinitialiser | Reset | form-v2 |
| `cpu` | Processeur | Cpu | form-v2 |
| `memory` | Mémoire | Memory | form-v2 |
| `storage` | Stockage | Storage | form-v2 |
| `temperature` | Température | Temperature | form-v2 |
| `battery` | Batterie | Battery | form-v2 |
| `battery-low` | Batterie faible | Battery low | form-v2 |
| `charging` | En charge | Charging | form-v2 |
| `log` | Journal technique | Log | form-v2 |
| `bug` | Signaler problème | Bug | form-v2 |
| `success` | Réussi | Success | form-v2 |
| `warning` | Avertissement | Warning | form-v2 |
| `error` | Erreur | Error | form-v2 |
| `pending` | En attente | Pending | form-v2 |
| `loading` | Chargement | Loading | form-v2 |
| `empty` | Aucun élément | Empty | form-v2 |
| `blocked` | Bloqué | Blocked | form-v2 |
| `not-available` | Indisponible | Not available | form-v2 |
| `update` | Mettre à jour | Update | form-v2 |
| `parental-control` | Préférences parentales | Parental control | form-v2 |
| `pin` | Code PIN | Pin | form-v2 |
| `family` | Espace familial | Family | form-v2 |
| `time-limit` | Limite de temps | Time limit | form-v2 |
| `visibility-filter` | Filtrer visibilité | Visibility filter | form-v2 |
| `community` | Communauté | Community | form-v2 |
| `invite` | Inviter | Invite | form-v2 |
| `report` | Signaler contenu | Report | form-v2 |
| `moderation` | Modération | Moderation | form-v2 |
| `block-user` | Masquer utilisateur | Block user | form-v2 |
| `recommendation` | Suggestion choisie | Recommendation | form-v2 |
| `cloud` | Stockage distant | Cloud | form-v2 |
| `backup` | Sauvegarde | Backup | form-v2 |
| `restore-backup` | Restaurer sauvegarde | Restore backup | form-v2 |
| `hardware` | Matériel Zacte | Hardware | form-v2 |
| `usb` | USB | Usb | form-v2 |
| `hdmi` | HDMI | Hdmi | form-v2 |
| `storage-device` | Stockage externe | Storage device | form-v2 |
| `microphone-off` | Microphone coupé | Microphone off | form-v2 |
| `camera-off` | Caméra coupée | Camera off | form-v2 |
| `favorite-remove` | Retirer favori | Favorite remove | form-v2 |
| `connect-link` | Liaison réciproque | Reciprocal connection | form-v2 |

## Acceptance and maintenance
Run optical checks at 16/20/24/32/40 px, actual rendering at 1x/2x and on TV, all themes, accessibility, recognition, state differentiation, focus and RTL. Legacy geometry is not a new design reference. Extend only genuinely new semantics, keep IDs stable, update manifest/sprite/catalog/export checks together, retain license provenance. Never claim untested functionality. No third-party proprietary assets.

## Navigation refinement batch 2.0.1
Twenty existing symbols refined individually; same semantic IDs, outlines preserved in the pinned historical reference, new small variants. [Before/after comparison in three themes](navigation-comparison-2.0.1.svg). Geometry is a development candidate within the existing Form direction, not optical/device sign-off. No claim that every native control now uses these drawings.

## Navigation refinement batch 2.0.2
Remaining 26 navigation drawings refined, including appearance, accessibility, window, file and visibility controls. [Before/after comparison in three themes](navigation-comparison-2.0.2.svg). Small keyboard, calendar and intermediate theme simplify internal geometry. All 60 navigation IDs now have Form V2 candidates, not physical approval. Prior geometry remains in the reference JSON and history.

## Player refinement batch 2.0.3
All 34 remaining Player outlines refined with stable IDs and small variants; filled recording compatibility symbol remains unchanged. [Before/after comparison in three themes](player-comparison-2.0.3.svg). All 54 Player IDs now have Form V2 candidates, not optical/device approval. Existing symbols do not establish whether corresponding features are implemented; do not add controls for unimplemented capabilities. Prior geometry remains in the reference JSON and history.

## Browser refinement batch 2.0.4
Refine 26 remaining Browser outlines, preserve original IDs and exact V1 reference geometry. [Three-theme comparison](browser-comparison-2.0.4.svg). All 35 Browser symbols have Form V2 candidates. No implementation of a feature is implied by a symbol. Native toolbar uses selected canonical drawings; full adoption and physical acceptance remain open.

## Connect and Remote refinement batch 2.0.5
Remaining 24 Connect/Remote outlines refined with unchanged IDs, new small variants and exact historical reference geometry. [Three-theme comparison](connect-remote-comparison-2.0.5.svg). QR artwork is symbolic only and is not an actual pairing payload. Do not treat icon availability as feature availability. Reciprocal Connect and directional media transfer remain distinct. Full optical/device acceptance and native adoption are open.

## Signal and status refinement batch 2.0.6
Remaining 52 Signal/status outlines refined, including compact variants. [Three-theme comparison](signal-status-comparison-2.0.6.svg). All 258 base IDs have V2 development candidates; the historical geometry is preserved in the six batch references and repository history. State labels and actual measured values remain necessary; no icon certifies playback, improvement, security or feature availability. Optical, runtime integration and physical acceptance are still pending.
