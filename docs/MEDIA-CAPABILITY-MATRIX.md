# Zacte multimedia interoperability contract (0.1.4)

Detection, demux, decode, local playback and receiver playback are independent capabilities. No claim of universal support or first-in-market status. Hardware first; no second full browser or decoder stack by default.

| Family | Target implementation | Evidence / gap |
|---|---|---|
| HTTPS progressive MP4, MPEG-TS, MP3 | Media3 + MediaCodec | native synthetic loopback playback passed 52513982554 |
| HLS and DASH, including extensionless generic MIME | Media3 adaptive modules | native synthetic loopback playback passed 52513982554; receiver WebM/MP4/MP3/HLS/DASH passed 52449277988 on controlled URLs, not extensionless receiver |
| Smooth Streaming | Media3 SmoothStreaming module 1.6.1 | dependency and dispatch added; native fixture still needed |
| FLV, MPEG-PS, MOV, Matroska, WebM, Ogg, WAV, FLAC, ADTS AAC, AMR, 3GP, fMP4 | Media3 progressive extractors, device codecs | MIME/signature classification expanded; individual runtime cases pending |
| AVI, ASF/WMV, unusual codecs | optional libavformat/libVLC evaluation | detection is not decoding; no new native library bundled |
| LL-HLS, LL-DASH, CMAF | adaptive modules; live profile tests | finite fixtures do not validate latency/live adaptation |
| Video H264, HEVC, AV1, VP8/9, MPEG2/4, H266, Theora, MJPEG | hardware capability query; optional software decoder evaluation | per-codec/profile/resolution testing pending; no universal device claim |
| Audio AAC/HE-AAC, MP1/2/3, Opus, Vorbis, FLAC, ALAC, PCM, AC3/EAC3/AC4, DTS, TrueHD, AMR | hardware first, selective Media3 extensions if justified | actual decoder tests required |
| HDR10/10+, HLG, Dolby Vision, multichannel, captions WebVTT/TTML/CEA608/708/SRT/ASS | hardware/display and renderer dependent | separate acceptance tests |
| RTSP/RTP | Media3 RTSP module candidate | separate transport and explicit source policy; not installed |
| RTMP, SRT, RIST, raw UDP | optional specialized transport or desktop gateway | not implemented |
| WebRTC, MSE, WebSocket, WebTransport | Gecko/native web runtime | session-bound playback is distinct from transferable direct source; no reconstruction or credential extraction |
| M3U, PLS, XSPF | playlist importer candidate | not a media codec; no auto-follow of untrusted playlists |

Resource constraints: 4096-byte bounded probe, existing 32-player observation cap, hardware decode default. Measure APK size, first frame, sustained playback, peak PSS, CPU, dropped frames, battery and receiver confirmation independently. Avoid transcoding on mobile by default. Test media remain bundled in current preview; separate fixture assets before consumer release. Prefer modular optional libraries; evaluate size, maintenance, security, ABI, licenses before enabling. Official references: https://developer.android.com/media/media3/exoplayer/supported-formats ; https://developer.android.com/media/media3/exoplayer/smoothstreaming ; https://ffmpeg.org/general.html ; https://ffmpeg.org/ffmpeg-protocols.html .

This change adds SmoothStreaming module and additional MIME/signature rules only. No version bump. Latest native baseline was successful, this commit requires fresh validation.