"""Host-only counterexample: compressed read/close trace is not decoded PCM.
Requires Python 3 and ffmpeg. Generates only synthetic AAC; no Android or vendor app.
"""
import hashlib, subprocess, tempfile, pathlib, struct, math


def ff(*args, data=None):
    return subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y',*args],input=data,stdout=subprocess.PIPE,stderr=subprocess.PIPE,check=True).stdout


def fixture(hz,p):
    ff('-f','lavfi','-i',f'sine=frequency={hz}:sample_rate=48000:duration=2','-ac','1','-c:a','aac','-b:a','96k','-f','adts',str(p))


def decode(blob):
    pcm=ff('-f','aac','-i','pipe:0','-ac','1','-ar','48000','-f','s16le','pipe:1',data=blob)
    samples=struct.unpack('<'+'h'*(len(pcm)//2),pcm)
    middle=samples[24000:72000]
    assert len(middle)==48000
    rms=math.sqrt(sum(x*x for x in middle)/len(middle))
    assert rms>1000
    hz=sum(a<=0<b for a,b in zip(middle,middle[1:]))
    return hz, len(samples), hashlib.sha256(pcm).hexdigest()


def scenario(original,alternate,consume_prefetch,read_eof):
    # This is a deliberately lossy event projection, not a Media3 trace.
    trace=['PREFETCH_STARTED','AUDIO_OPEN'];buf=bytearray();n=0
    with alternate.open('rb') as f:
        while len(buf)<alternate.stat().st_size:
            block=f.read(64);assert block;buf.extend(block);n+=1
        if read_eof:
            assert f.read(64)==b''
    trace.extend([f'AUDIO_READ_POSITIVE={n}','ALT_CLOSE','SETTER_CONFIRMED','CODEC_CONFIG_AAC','CODEC_AUDIO_START'])
    source=bytes(buf) if consume_prefetch else original.read_bytes()
    hz, samples, digest=decode(source)
    return trace, hz, samples, digest, len(buf), read_eof


def main():
    with tempfile.TemporaryDirectory() as d:
        a,b=pathlib.Path(d)/'a.aac',pathlib.Path(d)/'b.aac'
        fixture(440,a);fixture(1000,b)
        results=[]
        for consume in (False,True):
            for eof in (False,True):
                r=scenario(a,b,consume,eof);assert abs(r[1]-(1000 if consume else 440))<=2
                results.append(r)
                print(f'consume_prefetch={consume} observed_eof={eof} positive_reads={r[0][2]} bytes={r[4]} PCM_Hz={r[1]} samples={r[2]} pcm_sha256={r[3]}')
        assert all(r[0]==results[0][0] for r in results)
        assert results[0][3]==results[1][3] and results[2][3]==results[3][3] and results[0][3]!=results[2][3]
        print('PASS: identical projected trace, two distinct decoded PCM outputs; observed EOF also indistinguishable')
        print('TRACE: '+' -> '.join(results[0][0]))


if __name__ == '__main__':
    main()
