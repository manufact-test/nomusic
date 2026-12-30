import unittest

from a1_private_fileinfo_duration_source import (
    DURATION_FIELD_LABELS, DURATION_GETTER_LABELS, MODELS,
    duration_field_label, duration_getter_label,
)


class FileInfoDurationSourceTest(unittest.TestCase):
    def test_scope_is_exact_known_response_models(self):
        self.assertEqual(set(MODELS), {
            "fileinfo_result_wrapper", "fileinfo_dto",
            "downloadinfo_dto", "fileinfo_aux_4",
        })
        self.assertIn("GetFileInfoDto", MODELS["fileinfo_result_wrapper"])
        self.assertIn("FileInfoDto", MODELS["fileinfo_dto"])
        self.assertIn("DownloadInfoDto", MODELS["downloadinfo_dto"])
        self.assertEqual("Lsw7;", MODELS["fileinfo_aux_4"])

    def test_explicit_duration_fields_only(self):
        self.assertEqual("duration_ms", duration_field_label("durationMs"))
        self.assertEqual("duration_ms", duration_field_label("duration_ms"))
        self.assertEqual("duration_us", duration_field_label("durationUs"))
        self.assertEqual("duration", duration_field_label("length"))
        self.assertIsNone(duration_field_label("numericField"))

    def test_explicit_duration_getters_only(self):
        self.assertEqual("duration_ms", duration_getter_label("getDurationMs"))
        self.assertEqual("duration", duration_getter_label("getDuration"))
        self.assertIsNone(duration_getter_label("getValue"))
        self.assertIsNone(duration_getter_label("toString"))

    def test_no_numeric_type_inference(self):
        self.assertIn("durationms", DURATION_FIELD_LABELS)
        self.assertIn("getDurationMs", DURATION_GETTER_LABELS)
        self.assertIsNone(duration_field_label("longField"))


if __name__ == "__main__":
    unittest.main()
