"""A1-417: hard fail if read-only diagnostic crosses audio or UI boundaries."""
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
PACKAGE = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"

class A1417DiagnosticOnly(unittest.TestCase):
    def test_exact_publisher_continuation_receiver_only(self):
        src = (PACKAGE / "ExitCallsiteWitness.java").read_text()
        assert 'observeA1417FileInfoContinuation(' in src
        assert 'A1417FileInfoDeliveryAudit.takeFileInfoContinuation(' in src
        assert 'A1417FileInfoDeliveryAudit.rememberPatchedBody(body);' not in src
        assert 'A1417FileInfoDeliveryAudit.constructorDelivery(responseInstance)' not in src
        assert 'return chain.proceed(); // original exactly once, no modifications' in src
        assert 'A1_417_SOURCE_RELATION' in src
        assert 'SAME_SETTER_TRACK_ID' in src
        assert 'DIFFERENT_SETTER_TRACK_ID' in src
        assert 'A1_415_DEFERRED_MODE' in src

    def test_weak_reference_only_and_bounded_traversal(self):
        src = (PACKAGE / "A1417FileInfoDeliveryAudit.java").read_text()
        assert 'WeakReference<Object>' in src
        assert 'MAX_PINS = 16' in src
        assert 'MAX_VISITED = 96' in src
        assert 'field.get(value)' in src
        assert 'field.set(value' not in src
        assert 'getMethod(' not in src
        assert 'api.celikom.com' not in src
        assert 'System.identityHashCode' not in src
        assert 'Log.' not in src

    def test_no_dangerous_runtime_controls(self):
        audit = (PACKAGE / "A1417FileInfoDeliveryAudit.java").read_text()
        assert all(s not in audit for s in (
            'stop(', 'seekTo(', 'prepare(', 'setMediaSource(', 'clearCache',
            'DataSource', 'ExoPlayer', 'AudioTrack', 'Cipher',
            'grantForFileInfoResponse(', 'download(', 'delete('
        ))

if __name__ == "__main__":
    unittest.main()
