import tempfile
import unittest
from pathlib import Path

import a1_private_track_id_api_provenance as target


class PrivateTrackIdFieldTargetTests(unittest.TestCase):
    def test_selects_one_exact_track_string_field(self):
        field=(target.TRACK,"id","Ljava/lang/String;")
        self.assertEqual(field,target.select_track_field_target({field}))

    def test_rejects_multiple_track_string_fields(self):
        fields={
            (target.TRACK,"id","Ljava/lang/String;"),
            (target.TRACK,"other","Ljava/lang/String;"),
        }
        self.assertIsNone(target.select_track_field_target(fields))

    def test_rejects_non_track_or_non_string_field(self):
        self.assertIsNone(target.select_track_field_target({
            ("Lx/y/Other;","id","Ljava/lang/String;")
        }))
        self.assertIsNone(target.select_track_field_target({
            (target.TRACK,"id","I")
        }))

    def test_generated_target_contains_only_exact_field_accessor(self):
        field=(target.TRACK,"id","Ljava/lang/String;")
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/"PrivateFileInfoTrackIdSourceTarget.java"
            target.write_private_track_field_target(path,field)
            source=path.read_text(encoding="utf-8")
        self.assertIn("AVAILABLE = true",source)
        self.assertIn("readTrackId(Object track)",source)
        self.assertIn("FIELD_NAME",source)
        self.assertIn("FIELD_OWNER",source)

    def test_missing_target_generates_fail_closed_accessor(self):
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/"PrivateFileInfoTrackIdSourceTarget.java"
            target.write_private_track_field_target(path,None)
            source=path.read_text(encoding="utf-8")
        self.assertIn("AVAILABLE = false",source)
        self.assertIn('FIELD_NAME = ""',source)
        self.assertIn("return null;",source)


if __name__ == "__main__":
    unittest.main()
