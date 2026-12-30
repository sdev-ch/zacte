<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte Icons — Form 2.0

**258 stable base IDs · 96 Form V2 drawings · 162 legacy V1 reference drawings · 96 small variants · 4 compatibility transport variants.**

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
| `up` | Haut | Up | legacy-v1-review-required |
| `down` | Bas | Down | legacy-v1-review-required |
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
| `sliders` | Paramètres fins | Sliders | legacy-v1-review-required |
| `filter` | Filtrer | Filter | form-v2 |
| `sort` | Trier | Sort | form-v2 |
| `grid` | Grille | Grid | form-v2 |
| `list` | Liste | List | form-v2 |
| `sidebar` | Panneau latéral | Sidebar | legacy-v1-review-required |
| `window` | Fenêtre | Window | legacy-v1-review-required |
| `minimize` | Réduire | Minimize | legacy-v1-review-required |
| `maximize` | Agrandir | Maximize | legacy-v1-review-required |
| `restore` | Restaurer | Restore | legacy-v1-review-required |
| `external-link` | Lien externe | External link | form-v2 |
| `refresh` | Actualiser | Refresh | form-v2 |
| `help` | Aide | Help | form-v2 |
| `info` | Information | Info | form-v2 |
| `language` | Langue | Language | legacy-v1-review-required |
| `theme-dark` | Thème sombre | Theme dark | legacy-v1-review-required |
| `theme-light` | Thème clair | Theme light | legacy-v1-review-required |
| `theme-intermediate` | Thème intermédiaire | Theme intermediate | legacy-v1-review-required |
| `accessibility` | Accessibilité | Accessibility | legacy-v1-review-required |
| `keyboard` | Clavier | Keyboard | legacy-v1-review-required |
| `user` | Profil | User | legacy-v1-review-required |
| `users` | Famille et profils | Users | legacy-v1-review-required |
| `history` | Historique | History | legacy-v1-review-required |
| `clock` | Heure | Clock | legacy-v1-review-required |
| `calendar` | Calendrier | Calendar | legacy-v1-review-required |
| `bell` | Notification | Bell | legacy-v1-review-required |
| `copy` | Copier | Copy | form-v2 |
| `share` | Partager | Share | legacy-v1-review-required |
| `download` | Télécharger | Download | form-v2 |
| `upload` | Importer | Upload | form-v2 |
| `trash` | Supprimer | Trash | legacy-v1-review-required |
| `edit` | Modifier | Edit | form-v2 |
| `save` | Enregistrer | Save | form-v2 |
| `folder` | Dossier | Folder | legacy-v1-review-required |
| `file` | Fichier | File | legacy-v1-review-required |
| `link` | Lien | Link | form-v2 |
| `unlink` | Rompre le lien | Unlink | form-v2 |
| `eye` | Afficher | Eye | legacy-v1-review-required |
| `eye-off` | Masquer | Eye off | legacy-v1-review-required |
| `lock` | Verrouiller | Lock | form-v2 |
| `unlock` | Déverrouiller | Unlock | form-v2 |
| `power` | Marche arrêt | Power | form-v2 |
| `play` | Lire | Play | form-v2 |
| `pause` | Pause | Pause | form-v2 |
| `stop` | Arrêter | Stop | form-v2 |
| `skip-next` | Suivant média | Skip next | form-v2 |
| `skip-previous` | Précédent média | Skip previous | form-v2 |
| `fast-forward` | Avance rapide | Fast forward | legacy-v1-review-required |
| `rewind` | Retour rapide | Rewind | legacy-v1-review-required |
| `seek-forward` | Avancer dans le temps | Seek forward | legacy-v1-review-required |
| `seek-back` | Reculer dans le temps | Seek back | legacy-v1-review-required |
| `replay` | Relire | Replay | legacy-v1-review-required |
| `repeat` | Répéter | Repeat | legacy-v1-review-required |
| `shuffle` | Aléatoire | Shuffle | legacy-v1-review-required |
| `zap-up` | Chaîne suivante | Zap up | form-v2 |
| `zap-down` | Chaîne précédente | Zap down | form-v2 |
| `live-tv` | TV en direct | Live tv | form-v2 |
| `tv-guide` | Guide TV EPG | Tv guide | form-v2 |
| `radio` | Radio | Radio | form-v2 |
| `vod` | Vidéo à la demande | Vod | legacy-v1-review-required |
| `film` | Films | Film | legacy-v1-review-required |
| `series` | Séries | Series | legacy-v1-review-required |
| `music` | Musique | Music | legacy-v1-review-required |
| `podcast` | Podcast | Podcast | legacy-v1-review-required |
| `local-media` | Média local | Local media | legacy-v1-review-required |
| `playlist` | Liste de lecture | Playlist | legacy-v1-review-required |
| `m3u` | Source M3U | M3u | legacy-v1-review-required |
| `xmltv` | Source XMLTV | Xmltv | legacy-v1-review-required |
| `favorite` | Favori | Favorite | form-v2 |
| `bookmark` | Marque-page | Bookmark | legacy-v1-review-required |
| `watch-later` | À regarder plus tard | Watch later | legacy-v1-review-required |
| `subtitles` | Sous-titres | Subtitles | form-v2 |
| `audio-track` | Piste audio | Audio track | legacy-v1-review-required |
| `volume` | Volume | Volume | form-v2 |
| `volume-low` | Volume faible | Volume low | form-v2 |
| `mute` | Muet | Mute | form-v2 |
| `fullscreen` | Plein écran | Fullscreen | form-v2 |
| `exit-fullscreen` | Quitter plein écran | Exit fullscreen | form-v2 |
| `aspect-ratio` | Format image | Aspect ratio | legacy-v1-review-required |
| `picture-in-picture` | Image dans image | Picture in picture | legacy-v1-review-required |
| `multiview-2` | Multiview deux écrans | Multiview 2 | form-v2 |
| `multiview-4` | Multiview quatre écrans | Multiview 4 | form-v2 |
| `multiview-audio` | Panneau audio actif | Multiview audio | form-v2 |
| `multiview-swap` | Échanger les écrans | Multiview swap | legacy-v1-review-required |
| `quality` | Qualité vidéo | Quality | legacy-v1-review-required |
| `speed` | Vitesse de lecture | Speed | legacy-v1-review-required |
| `sleep-timer` | Minuterie sommeil | Sleep timer | legacy-v1-review-required |
| `return-live` | Revenir au direct | Return live | legacy-v1-review-required |
| `buffering` | Mise en mémoire tampon | Buffering | legacy-v1-review-required |
| `record` | Enregistrer le média | Record | legacy-v1-review-required |
| `record-stop` | Arrêter enregistrement | Record stop | legacy-v1-review-required |
| `screenshot` | Capture image | Screenshot | legacy-v1-review-required |
| `audio-only` | Audio uniquement | Audio only | legacy-v1-review-required |
| `channel-list` | Liste des chaînes | Channel list | legacy-v1-review-required |
| `channel-number` | Numéro chaîne | Channel number | legacy-v1-review-required |
| `shuffle-off` | Aléatoire désactivé | Shuffle off | legacy-v1-review-required |
| `browser` | Navigateur | Browser | form-v2 |
| `globe` | Internet | Globe | legacy-v1-review-required |
| `address-bar` | Barre d’adresse | Address bar | legacy-v1-review-required |
| `tabs` | Onglets | Tabs | form-v2 |
| `new-tab` | Nouvel onglet | New tab | legacy-v1-review-required |
| `close-tab` | Fermer onglet | Close tab | legacy-v1-review-required |
| `tab-private` | Onglet privé | Tab private | legacy-v1-review-required |
| `desktop-mode` | Version ordinateur | Desktop mode | legacy-v1-review-required |
| `mobile-mode` | Version mobile | Mobile mode | legacy-v1-review-required |
| `shield` | Protection | Shield | form-v2 |
| `shield-active` | Protection active | Shield active | form-v2 |
| `shield-off` | Protection inactive | Shield off | form-v2 |
| `ad-block` | Bloquer publicité | Ad block | legacy-v1-review-required |
| `popup-block` | Bloquer pop-up | Popup block | legacy-v1-review-required |
| `privacy` | Confidentialité | Privacy | legacy-v1-review-required |
| `dns` | DNS sécurisé | Dns | legacy-v1-review-required |
| `cookie` | Cookies | Cookie | legacy-v1-review-required |
| `clear-data` | Effacer données | Clear data | legacy-v1-review-required |
| `media-detect` | Détecter un média | Media detect | form-v2 |
| `media-candidate` | Source candidate | Media candidate | form-v2 |
| `media-verified` | Média vérifié | Media verified | form-v2 |
| `source-link` | Lien du média | Source link | legacy-v1-review-required |
| `open-player` | Ouvrir dans Player | Open player | form-v2 |
| `media-library` | Bibliothèque média | Media library | legacy-v1-review-required |
| `source-quality` | Qualité de la source | Source quality | legacy-v1-review-required |
| `certificate` | Certificat | Certificate | legacy-v1-review-required |
| `site-permissions` | Permissions du site | Site permissions | legacy-v1-review-required |
| `reader-mode` | Mode lecture | Reader mode | legacy-v1-review-required |
| `find-page` | Chercher dans page | Find page | legacy-v1-review-required |
| `zoom-in` | Zoom avant | Zoom in | legacy-v1-review-required |
| `zoom-out` | Zoom arrière | Zoom out | legacy-v1-review-required |
| `download-manager` | Gestion téléchargements | Download manager | legacy-v1-review-required |
| `network-log` | Journal réseau | Network log | legacy-v1-review-required |
| `browser-error` | Erreur navigation | Browser error | legacy-v1-review-required |
| `translation` | Traduction | Translation | legacy-v1-review-required |
| `connect` | Connecter des écrans | Connect | form-v2 |
| `discover` | Découvrir des appareils | Discover | legacy-v1-review-required |
| `pair` | Appairer | Pair | form-v2 |
| `qr-code` | Code QR | Qr code | legacy-v1-review-required |
| `qr-scan` | Scanner QR | Qr scan | legacy-v1-review-required |
| `paired` | Appareil appairé | Paired | form-v2 |
| `connecting` | Connexion en cours | Connecting | form-v2 |
| `connected` | Appareil connecté | Connected | form-v2 |
| `disconnected` | Appareil déconnecté | Disconnected | form-v2 |
| `reconnect` | Reconnecter | Reconnect | form-v2 |
| `revoke` | Révoquer accès | Revoke | legacy-v1-review-required |
| `choose-screen` | Choisir un écran | Choose screen | legacy-v1-review-required |
| `send-media` | Envoyer le média | Send media | form-v2 |
| `screen-mirror` | Dupliquer écran entier | Screen mirror | form-v2 |
| `receiver-playing` | Lecture confirmée sur écran | Receiver playing | form-v2 |
| `receiver-unavailable` | Écran indisponible | Receiver unavailable | form-v2 |
| `wrong-receiver` | Mauvais destinataire | Wrong receiver | legacy-v1-review-required |
| `tv-device` | Téléviseur | Tv device | form-v2 |
| `desktop-device` | Ordinateur | Desktop device | legacy-v1-review-required |
| `laptop-device` | Portable | Laptop device | legacy-v1-review-required |
| `phone-device` | Téléphone | Phone device | form-v2 |
| `tablet-device` | Tablette | Tablet device | form-v2 |
| `box-device` | Boîtier TV | Box device | form-v2 |
| `speaker-device` | Enceinte | Speaker device | legacy-v1-review-required |
| `headphones` | Casque | Headphones | legacy-v1-review-required |
| `wifi` | Wi-Fi | Wifi | legacy-v1-review-required |
| `wifi-off` | Wi-Fi absent | Wifi off | legacy-v1-review-required |
| `ethernet` | Réseau filaire | Ethernet | legacy-v1-review-required |
| `bluetooth` | Bluetooth | Bluetooth | legacy-v1-review-required |
| `lan` | Réseau local | Lan | legacy-v1-review-required |
| `connection-secure` | Connexion sécurisée | Connection secure | legacy-v1-review-required |
| `sync` | Synchroniser | Sync | legacy-v1-review-required |
| `signal-strength` | Force du signal | Signal strength | legacy-v1-review-required |
| `offline` | Hors ligne | Offline | legacy-v1-review-required |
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
| `keypad` | Pavé numérique | Keypad | legacy-v1-review-required |
| `voice` | Commande vocale | Voice | legacy-v1-review-required |
| `touchpad` | Pavé tactile | Touchpad | legacy-v1-review-required |
| `remote-find` | Retrouver télécommande | Remote find | legacy-v1-review-required |
| `remote-battery` | Batterie télécommande | Remote battery | legacy-v1-review-required |
| `waveform` | Forme d’onde audio | Waveform | form-v2 |
| `audio-profile` | Profil audio | Audio profile | legacy-v1-review-required |
| `video-profile` | Profil vidéo | Video profile | legacy-v1-review-required |
| `latency` | Latence | Latency | form-v2 |
| `bitrate` | Débit | Bitrate | legacy-v1-review-required |
| `frame-rate` | Images par seconde | Frame rate | legacy-v1-review-required |
| `resolution` | Résolution | Resolution | legacy-v1-review-required |
| `packet-loss` | Pertes réseau | Packet loss | legacy-v1-review-required |
| `network-speed` | Vitesse réseau | Network speed | legacy-v1-review-required |
| `compare` | Comparer original et optimisé | Compare | legacy-v1-review-required |
| `original` | Source originale | Original | legacy-v1-review-required |
| `optimized` | Traitement optionnel | Optimized | legacy-v1-review-required |
| `diagnostics` | Diagnostics | Diagnostics | legacy-v1-review-required |
| `line-chart` | Graphique courbe | Line chart | form-v2 |
| `bar-chart` | Graphique barres | Bar chart | legacy-v1-review-required |
| `scatter-chart` | Graphique dispersion | Scatter chart | legacy-v1-review-required |
| `table` | Tableau de données | Table | legacy-v1-review-required |
| `export-data` | Exporter les données | Export data | legacy-v1-review-required |
| `reset` | Réinitialiser | Reset | legacy-v1-review-required |
| `cpu` | Processeur | Cpu | legacy-v1-review-required |
| `memory` | Mémoire | Memory | legacy-v1-review-required |
| `storage` | Stockage | Storage | legacy-v1-review-required |
| `temperature` | Température | Temperature | legacy-v1-review-required |
| `battery` | Batterie | Battery | legacy-v1-review-required |
| `battery-low` | Batterie faible | Battery low | legacy-v1-review-required |
| `charging` | En charge | Charging | legacy-v1-review-required |
| `log` | Journal technique | Log | legacy-v1-review-required |
| `bug` | Signaler problème | Bug | legacy-v1-review-required |
| `success` | Réussi | Success | form-v2 |
| `warning` | Avertissement | Warning | form-v2 |
| `error` | Erreur | Error | form-v2 |
| `pending` | En attente | Pending | legacy-v1-review-required |
| `loading` | Chargement | Loading | legacy-v1-review-required |
| `empty` | Aucun élément | Empty | legacy-v1-review-required |
| `blocked` | Bloqué | Blocked | legacy-v1-review-required |
| `not-available` | Indisponible | Not available | legacy-v1-review-required |
| `update` | Mettre à jour | Update | legacy-v1-review-required |
| `parental-control` | Préférences parentales | Parental control | legacy-v1-review-required |
| `pin` | Code PIN | Pin | legacy-v1-review-required |
| `family` | Espace familial | Family | legacy-v1-review-required |
| `time-limit` | Limite de temps | Time limit | legacy-v1-review-required |
| `visibility-filter` | Filtrer visibilité | Visibility filter | legacy-v1-review-required |
| `community` | Communauté | Community | legacy-v1-review-required |
| `invite` | Inviter | Invite | legacy-v1-review-required |
| `report` | Signaler contenu | Report | legacy-v1-review-required |
| `moderation` | Modération | Moderation | legacy-v1-review-required |
| `block-user` | Masquer utilisateur | Block user | legacy-v1-review-required |
| `recommendation` | Suggestion choisie | Recommendation | legacy-v1-review-required |
| `cloud` | Stockage distant | Cloud | legacy-v1-review-required |
| `backup` | Sauvegarde | Backup | legacy-v1-review-required |
| `restore-backup` | Restaurer sauvegarde | Restore backup | legacy-v1-review-required |
| `hardware` | Matériel Zacte | Hardware | legacy-v1-review-required |
| `usb` | USB | Usb | legacy-v1-review-required |
| `hdmi` | HDMI | Hdmi | legacy-v1-review-required |
| `storage-device` | Stockage externe | Storage device | legacy-v1-review-required |
| `microphone-off` | Microphone coupé | Microphone off | legacy-v1-review-required |
| `camera-off` | Caméra coupée | Camera off | legacy-v1-review-required |
| `favorite-remove` | Retirer favori | Favorite remove | legacy-v1-review-required |
| `connect-link` | Liaison réciproque | Reciprocal connection | form-v2 |

## Acceptance and maintenance
Run optical checks at 16/20/24/32/40 px, actual rendering at 1x/2x and on TV, all themes, accessibility, recognition, state differentiation, focus and RTL. Legacy geometry is not a new design reference. Extend only genuinely new semantics, keep IDs stable, update manifest/sprite/catalog/export checks together, retain license provenance. Never claim untested functionality. No third-party proprietary assets.

## Navigation refinement batch 2.0.1
Twenty existing symbols refined individually; same semantic IDs, outlines preserved in the pinned historical reference, new small variants. [Before/after comparison in three themes](navigation-comparison-2.0.1.svg). Geometry is a development candidate within the existing Form direction, not optical/device sign-off. No claim that every native control now uses these drawings.
