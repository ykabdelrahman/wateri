#!/usr/bin/env bash
# Synthesises Wateri's eight reminder notification sounds (own work, same licence as the repo: MIT).
#
# Run from the repo root:  bash tools/notifications/gen_notification_sounds.sh
# Output: core/notifications/src/main/res/raw/notif_{droplet,two_drops,bubbles,stream,glass_bell,chime,marimba,ping}.ogg
#
# Every sound is pure maths (ffmpeg lavfi aevalsrc) or seeded noise (anoisesrc seed=7), rendered at 44.1 kHz mono,
# loudness-matched (mean volume to TARGET_MEAN dB, peaks held at -1.5 dBFS by a limiter) and encoded as OGG Vorbis
# with bit-exact muxing, so re-running the script gives the same files. Fundamentals sit between ~700 Hz and 4 kHz
# because phone speakers reproduce little below ~500 Hz. Nothing here comes from research/ or any third party.
#
# The script checks every output (duration 0.6-2.0 s, mono, 44.1 kHz, peak <= -0.5 dB) and the 300 KB total budget,
# and exits non-zero if a check fails. Requires ffmpeg/ffprobe with libvorbis.
set -euo pipefail

OUT="core/notifications/src/main/res/raw"
RATE=44100
TARGET_MEAN=-16   # dB, volumedetect mean over the whole clip
LIMIT=0.84        # linear, about -1.5 dBFS
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$OUT"

# drop T0 F0 F1 K DECAY AMP: a sine whose pitch rises from F0 towards F1 (rate K), starting at T0 s, decaying.
drop() {
  local t="(t-$1)"
  echo "gte(t,$1)*$6*sin(2*PI*($3*$t-($3-$2)*(1-exp(-$4*$t))/$4))*exp(-$5*$t)*min(1,$t*500)"
}
# tone T0 FREQ DECAY AMP: a plain decaying partial starting at T0 s with a 3 ms attack.
tone() {
  local t="(t-$1)"
  echo "gte(t,$1)*$4*sin(2*PI*$2*$t)*exp(-$3*$t)*min(1,$t*330)"
}

# render NAME DURATION FILTERS SOURCE: renders SOURCE (a full lavfi source spec) to a float WAV.
render() {
  ffmpeg -nostdin -hide_banner -loglevel error -f lavfi -i "$4" -af "$3" -t "$2" \
    -ac 1 -ar "$RATE" -c:a pcm_f32le -y "$TMP/$1.wav"
}
eval_src() { echo "aevalsrc='$1':s=$RATE:d=$2"; }

mean_of() { ffmpeg -nostdin -hide_banner -i "$1" -af volumedetect -f null - 2>&1 | sed -n 's/.*mean_volume: \(-\?[0-9.]*\) dB/\1/p'; }
peak_of() { ffmpeg -nostdin -hide_banner -i "$1" -af volumedetect -f null - 2>&1 | sed -n 's/.*max_volume: \(-\?[0-9.]*\) dB/\1/p'; }

# encode NAME: loudness-matches the WAV and writes the OGG.
encode() {
  local mean gain
  mean="$(mean_of "$TMP/$1.wav")"
  gain="$(awk -v m="$mean" -v t="$TARGET_MEAN" 'BEGIN { printf "%.2f", t - m }')"
  ffmpeg -nostdin -hide_banner -loglevel error -i "$TMP/$1.wav" \
    -af "volume=${gain}dB,alimiter=limit=$LIMIT:level=0:latency=1:attack=2:release=40,volume=0.97" \
    -ac 1 -ar "$RATE" -c:a libvorbis -q:a 4 -map_metadata -1 \
    -fflags +bitexact -flags:a +bitexact -y "$OUT/notif_$1.ogg"
}

# 1. Droplet: one rising "plip" with a quieter, higher echo.
render droplet 0.9 "afade=t=out:st=0.7:d=0.2" \
  "$(eval_src "$(drop 0 900 2300 28 9 0.8)+$(drop 0.12 1300 2700 32 12 0.25)" 0.9)"

# 2. Two drops: two plips a quarter second apart, the second one higher.
render two_drops 1.1 "afade=t=out:st=0.9:d=0.2" \
  "$(eval_src "$(drop 0 800 1900 26 10 0.75)+$(drop 0.28 1100 2600 30 9 0.75)" 1.1)"

# 3. Bubbles: four quick rising chirps, low-passed so they stay soft on small speakers.
render bubbles 0.8 "lowpass=f=3500,afade=t=out:st=0.65:d=0.15" \
  "$(eval_src "$(drop 0 700 1500 60 22 0.7)+$(drop 0.13 850 1800 60 22 0.6)+$(drop 0.24 1000 2100 60 22 0.65)+$(drop 0.37 900 2400 60 18 0.7)" 0.8)"

# 4. Stream: band-passed pink noise with a fluttering trickle, fading in and out.
render stream 1.6 \
  "highpass=f=700,bandpass=f=1800:width_type=o:w=1.4,tremolo=f=11:d=0.5,afade=t=in:d=0.25,afade=t=out:st=1.05:d=0.55" \
  "anoisesrc=color=pink:amplitude=0.8:seed=7:d=1.6:r=$RATE"

# 5. Glass bell: inharmonic partials (1 : 2.32 : 4.25) that ring out slowly.
render glass_bell 1.8 "afade=t=out:st=1.5:d=0.3" \
  "$(eval_src "$(tone 0 1175 2.4 0.6)+$(tone 0 2726 4.5 0.25)+$(tone 0 4994 9 0.1)" 1.8)"

# 6. Chime: a rising C6-E6-G6 arpeggio with a bright octave partial on each note.
render chime 1.6 "afade=t=out:st=1.3:d=0.3" \
  "$(eval_src "$(tone 0 1047 4 0.45)+$(tone 0 2094 9 0.12)+$(tone 0.15 1319 4 0.45)+$(tone 0.15 2638 9 0.12)+$(tone 0.3 1568 3.2 0.5)+$(tone 0.3 3136 9 0.12)" 1.6)"

# 7. Marimba: two short wooden notes (A5 then E6), each with a quickly dying 4th partial.
render marimba 0.9 "afade=t=out:st=0.75:d=0.15" \
  "$(eval_src "$(tone 0 880 9 0.6)+$(tone 0 3520 30 0.3)+$(tone 0.16 1319 8 0.6)+$(tone 0.16 5276 30 0.2)" 0.9)"

# 8. Ping: a single clean D6 tone with a soft second harmonic.
render ping 1.2 "afade=t=out:st=0.95:d=0.25" \
  "$(eval_src "$(tone 0 1175 3.5 0.7)+$(tone 0 2350 7 0.15)" 1.2)"

for name in droplet two_drops bubbles stream glass_bell chime marimba ping; do encode "$name"; done

# Checks.
fail=0
total=0
for f in "$OUT"/notif_*.ogg; do
  ch="$(ffprobe -v error -select_streams a:0 -show_entries stream=channels -of default=nw=1:nk=1 "$f")"
  sr="$(ffprobe -v error -select_streams a:0 -show_entries stream=sample_rate -of default=nw=1:nk=1 "$f")"
  dur="$(ffprobe -v error -show_entries format=duration -of default=nw=1:nk=1 "$f")"
  size="$(stat -c %s "$f")"
  total=$((total + size))
  mean="$(mean_of "$f")"
  peak="$(peak_of "$f")"
  printf '%-22s %5.2f s  %s ch  %s Hz  %6d B  mean %6s dB  peak %5s dB\n' "$(basename "$f")" "$dur" "$ch" "$sr" "$size" "$mean" "$peak"
  awk -v d="$dur" 'BEGIN { exit !(d >= 0.6 && d <= 2.0) }' || { echo "  duration out of range" >&2; fail=1; }
  [ "$ch" = 1 ] || { echo "  not mono" >&2; fail=1; }
  [ "$sr" = "$RATE" ] || { echo "  wrong sample rate" >&2; fail=1; }
  awk -v p="$peak" 'BEGIN { exit !(p <= -0.5) }' || { echo "  peak too hot" >&2; fail=1; }
done
echo "total ${total} B"
[ "$total" -lt 307200 ] || { echo "total over 300 KB" >&2; fail=1; }
exit "$fail"
