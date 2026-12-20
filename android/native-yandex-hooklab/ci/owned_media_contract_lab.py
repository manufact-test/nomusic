#!/usr/bin/env python3
"""Offline owned-media contract lab. No vendor application, credentials or production I/O."""
import hashlib
import http.server
import json
import pathlib
import re
import struct
import subprocess
import tempfile
import threading
import wave
import math

RATE = 44100
DURATION = 16
FREQUENCIES = (330, 550, 770, 990)
POSITIONS = (0.5, 9.5, 5.5, 13.5, 1.5)


def run(*args):
    return subprocess.check_output(args, stderr=subprocess.PIPE, timeout=30)


def require(condition, reason):
    if not condition:
        raise AssertionError(reason)


def fixture(path):
    with wave.open(str(path), 'wb') as out:
        out.setparams((1, 2, RATE, 0, 'NONE', 'not compressed'))
        for freq in FREQUENCIES:
            out.writeframes(b''.join(struct.pack('<h', int(10000 * math.sin(2 * math.pi * freq * n / RATE)))
                                     for n in range(4 * RATE)))


def describe(path):
    data = json.loads(run('ffprobe', '-v', 'error', '-show_streams', '-show_format', '-of', 'json', str(path)))
    stream = data['streams'][0]
    return {'codec': stream['codec_name'], 'duration': float(data['format']['duration']),
            'container': data['format']['format_name'], 'length': path.stat().st_size,
            'sha256': hashlib.sha256(path.read_bytes()).hexdigest()}


def packet_anchor(path, seconds):
    data = json.loads(run('ffprobe', '-v', 'error', '-select_streams', 'a:0',
                          '-show_packets', '-show_entries', 'packet=pts_time,pos,size',
                          '-of', 'json', str(path)))
    eligible = [p for p in data['packets'] if all(k in p for k in ('pts_time','pos','size'))
                and float(p['pts_time']) <= seconds]
    require(bool(eligible), 'PACKET_INDEX_MISSING')
    packet = max(eligible, key=lambda p: float(p['pts_time']))
    require(seconds-float(packet['pts_time']) < 0.1, 'PACKET_TIMESTAMP_GAP')
    return int(packet['pos']), int(packet['size'])


def tone(samples):
    values = struct.unpack('<' + 'h' * (len(samples) // 2), samples)
    require(len(values) >= RATE // 4, 'INSUFFICIENT_DECODED_SAMPLES')
    # Distinguish the generated segments by spectral power. A few MP3 priming
    # samples may be silent or distorted after a random-access seek.
    values = values[len(values)//4:3*len(values)//4]
    energy = sum(x*x for x in values)
    require(energy > len(values)*1000**2, 'DECODED_SILENCE')
    powers = []
    for hz in FREQUENCIES:
        cos = sum(x*math.cos(2*math.pi*hz*i/RATE) for i,x in enumerate(values))
        sin = sum(x*math.sin(2*math.pi*hz*i/RATE) for i,x in enumerate(values))
        powers.append(cos*cos+sin*sin)
    ranked = sorted(powers, reverse=True)
    require(ranked[0] > ranked[1]*10, 'AMBIGUOUS_TONE')
    require(ranked[0] > energy*len(values)*0.12, 'LOW_TONE_COHERENCE')
    return FREQUENCIES[powers.index(ranked[0])]


def decode(url, position):
    return run('ffmpeg', '-v', 'error', '-ss', str(position), '-i', url,
               '-t', '0.5', '-map', '0:a:0', '-ac', '1', '-ar', str(RATE), '-f', 's16le', '-')


def serve(assets):
    events = []
    class Handler(http.server.BaseHTTPRequestHandler):
        def log_message(self, *args):
            pass
        def do_GET(self):
            item = assets.get(self.path)
            if item is None:
                self.send_error(404)
                return
            data, mime = item
            size = len(data)
            header = self.headers.get('Range')
            start, end = 0, size - 1
            if header is not None:
                m = re.fullmatch(r'bytes=(\d+)-(\d*)', header)
                if m is None:
                    self.send_error(400)
                    return
                start = int(m[1])
                end = min(int(m[2]), size - 1) if m[2] else size - 1
                if start >= size or end < start:
                    self.send_response(416)
                    self.send_header('Content-Range', f'bytes */{size}')
                    self.send_header('Content-Length', '0')
                    self.end_headers()
                    return
            self.send_response(206 if header is not None else 200)
            self.send_header('Content-Type', mime)
            self.send_header('Accept-Ranges', 'bytes')
            self.send_header('Content-Length', str(end - start + 1))
            if header is not None:
                self.send_header('Content-Range', f'bytes {start}-{end}/{size}')
            self.end_headers()
            events.append((self.path, start, end, size))
            try:
                self.wfile.write(data[start:end + 1])
            except (BrokenPipeError, ConnectionResetError):
                pass
    server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Handler)
    thread = threading.Thread(target=server.serve_forever, daemon=True)
    thread.start()
    return server, thread, events


def check():
    from urllib.request import Request, urlopen
    from urllib.error import HTTPError
    with tempfile.TemporaryDirectory() as work:
        root = pathlib.Path(work)
        wav = root / 'owned.wav'
        fixture(wav)
        definitions = [('aac', 'm4a', 'aac', 'audio/mp4', ['-c:a', 'aac', '-b:a', '96k', '-movflags', '+faststart']),
                       ('mp3_cbr', 'mp3', 'mp3', 'audio/mpeg', ['-c:a', 'libmp3lame', '-b:a', '128k']),
                       ('mp3_vbr', 'mp3', 'mp3', 'audio/mpeg', ['-c:a', 'libmp3lame', '-q:a', '3'])]
        descriptions, assets, anchors = {}, {}, {}
        for name, ext, codec, mime, opts in definitions:
            path = root / (name + '.' + ext)
            run('ffmpeg', '-v', 'error', '-y', '-i', str(wav), *opts, str(path))
            info = describe(path)
            require(info['codec'] == codec, 'CODEC_MISMATCH')
            require(abs(info['duration'] - DURATION) < 0.15, 'DURATION_MISMATCH')
            descriptions[name] = info
            assets['/' + name] = (path.read_bytes(), mime)
            anchors[name] = packet_anchor(path, 9.5)
        require(len({x['sha256'] for x in descriptions.values()}) == 3, 'IDENTITY_COLLISION')
        require(len({x['length'] for x in descriptions.values()}) == 3, 'FIXTURES_NOT_DISTINCT')
        require(len({x[0] for x in anchors.values()}) == 3, 'PACKET_OFFSETS_NOT_DISTINCT')
        server, thread, events = serve(assets)
        base = 'http://127.0.0.1:' + str(server.server_port)
        report = {}
        try:
            for name, ext, codec, mime, opts in definitions:
                key = '/' + name
                url = base + key
                data = assets[key][0]
                with urlopen(Request(url, headers={'Range': 'bytes=17-83'}), timeout=5) as response:
                    require(response.status == 206 and response.headers['Content-Type'] == mime, 'RANGE_STATUS_MIME')
                    require(response.headers['Content-Range'] == f'bytes 17-83/{len(data)}', 'RANGE_TOTAL')
                    require(response.read() == data[17:84], 'RANGE_PAYLOAD')
                try:
                    urlopen(Request(url, headers={'Range': f'bytes={len(data)}-'}), timeout=5)
                    raise AssertionError('OUT_OF_RANGE_ACCEPTED')
                except HTTPError as error:
                    require(error.code == 416, 'OUT_OF_RANGE_STATUS')
                offset, size = anchors[name]
                with urlopen(Request(url, headers={'Range': f'bytes={offset}-{offset+size-1}'}), timeout=5) as response:
                    require(response.status == 206 and response.read() == data[offset:offset+size], 'INDEXED_PACKET_RANGE')
                observed = []
                for position in POSITIONS:
                    expected = FREQUENCIES[int(position // 4)]
                    before = len(events)
                    actual = tone(decode(url, position))
                    require(abs(actual - expected) < 15, f'SEEK_TONE_MISMATCH {name} {position} {actual}')
                    opens = events[before:]
                    require(opens and all(e[0] == key and e[3] == len(data) and 0 <= e[1] <= e[2] < e[3] for e in opens), 'CROSS_ASSET_OR_BAD_RANGE')
                    observed.append({'time_s': position, 'tone_hz': round(actual, 1), 'http_opens': len(opens),
                                     'nonzero_ranges': sum(e[1] > 0 for e in opens)})
                report[name] = {'descriptor': descriptions[name], 'packet_anchor_9_5_s': {'offset': offset, 'size': size}, 'seeks': observed}
        finally:
            server.shutdown()
            server.server_close()
            thread.join(timeout=5)
        return {'result': 'OWNED_MEDIA_LAB_PASS', 'engine': 'ffmpeg independent invocation per seek',
                'vendor_player_tested': False, 'same_player_lifecycle_tested': False,
                'fixtures': report}


if __name__ == '__main__':
    print(json.dumps(check(), indent=2, sort_keys=True))
